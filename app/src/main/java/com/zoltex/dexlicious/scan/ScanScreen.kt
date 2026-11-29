package com.zoltex.dexlicious.scan

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import android.util.Size
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.Camera
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.core.resolutionselector.ResolutionSelector
import androidx.camera.core.resolutionselector.ResolutionStrategy
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.lifecycle.awaitInstance
import androidx.camera.view.PreviewView
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.compose.currentStateAsState
import com.zoltex.dexlicious.R
import com.zoltex.dexlicious.findActivity
import com.zoltex.dexlicious.hasCameraPermission
import com.zoltex.dexlicious.ui.components.AddedBanner
import com.zoltex.dexlicious.ui.components.ButtonStyle
import com.zoltex.dexlicious.ui.components.DexIcon
import com.zoltex.dexlicious.ui.components.DexIcons
import com.zoltex.dexlicious.ui.components.DexSheet
import com.zoltex.dexlicious.ui.components.FullButton
import com.zoltex.dexlicious.ui.components.OverlayIconButton
import com.zoltex.dexlicious.ui.components.pressable
import com.zoltex.dexlicious.ui.theme.LocalReduceMotion
import com.zoltex.dexlicious.ui.theme.Tokens
import com.zoltex.dexlicious.ui.theme.Type
import java.util.concurrent.Executors
import kotlinx.coroutines.awaitCancellation

@Composable
fun ScanScreen(
    viewModel: ScanViewModel,
    visible: Boolean,
    onOpenCollection: () -> Unit,
    onOpenSettings: () -> Unit,
    onCapturePhoto: () -> Unit,
) {
    val context = LocalContext.current
    val state by viewModel.state.collectAsStateWithLifecycle()
    val lifecycle by LocalLifecycleOwner.current.lifecycle.currentStateAsState()
    var granted by remember { mutableStateOf(context.hasCameraPermission()) }
    var asked by rememberSaveable { mutableStateOf(false) }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        granted = it
        asked = true
    }

    LifecycleResumeEffect(Unit) {
        granted = context.hasCameraPermission()
        onPauseOrDispose { }
    }
    LaunchedEffect(visible, granted) {
        if (visible && !granted && !asked) launcher.launch(Manifest.permission.CAMERA)
    }

    val active = visible && granted && lifecycle.isAtLeast(Lifecycle.State.RESUMED)
    LaunchedEffect(active) { viewModel.setActive(active) }

    Box(
        Modifier
            .fillMaxSize()
            .background(Color.Black),
    ) {
        if (!granted) {
            CameraBlocked(
                onAllow = {
                    val activity = context.findActivity()
                    val rationale = activity?.shouldShowRequestPermissionRationale(Manifest.permission.CAMERA) == true
                    if (asked && !rationale) {
                        context.startActivity(
                            Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", context.packageName, null))
                                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
                        )
                    } else {
                        launcher.launch(Manifest.permission.CAMERA)
                    }
                },
                onOpenCollection = onOpenCollection,
            )
            return@Box
        }

        val analyzer = remember { BarcodeAnalyzer(isEnabled = { viewModel.analyzing }, onCode = viewModel::onBarcode) }
        DisposableEffect(analyzer) { onDispose { analyzer.close() } }
        ScannerCamera(active = active, torch = state.torch, analyzer = analyzer)

        Viewfinder(unreadable = state.unreadable, animate = active)

        Row(
            Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.End,
        ) {
            OverlayIconButton(DexIcons.Gear, stringResource(R.string.cd_settings), onOpenSettings, round = true)
        }

        val banner = state.banner
        if (banner != null) {
            AddedBanner(
                dexNumber = banner.dexNumber,
                rating = banner.rating,
                onUndo = viewModel::undoAdd,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 24.dp),
            )
        } else {
            Column(
                Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(bottom = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OverlayIconButton(
                        DexIcons.Flash,
                        stringResource(R.string.cd_torch),
                        viewModel::toggleTorch,
                        size = 56.dp,
                        highlighted = state.unreadable || state.torch,
                    )
                    OverlayIconButton(
                        DexIcons.Keyboard,
                        stringResource(R.string.cd_keyboard),
                        viewModel::manualFromKeyboard,
                        size = 56.dp,
                    )
                }
                Box(
                    Modifier
                        .size(48.dp)
                        .pressable(label = stringResource(R.string.cd_collection), onClick = onOpenCollection),
                    contentAlignment = Alignment.Center,
                ) {
                    DexIcon(DexIcons.Up, Color.White.copy(alpha = 0.85f), size = 22.dp, contentDescription = stringResource(R.string.cd_collection))
                }
            }
        }

        DexSheet(
            state = state.sheet as? ScanSheet.Found,
            onDismiss = viewModel::dismissSheet,
            heightFraction = 0.76f,
        ) { sheet ->
            FoundSheetContent(sheet.draft, onRate = viewModel::rateFound, onChangePhoto = onCapturePhoto)
        }
        DexSheet(state = state.sheet as? ScanSheet.NoConnection, onDismiss = viewModel::dismissSheet) {
            MessageSheetContent(
                icon = DexIcons.WifiOff,
                title = stringResource(R.string.no_connection),
                primary = stringResource(R.string.manual_entry),
                onPrimary = viewModel::manualFromSheet,
                secondary = stringResource(R.string.cancel),
                onSecondary = viewModel::dismissSheet,
            )
        }
        DexSheet(state = state.sheet as? ScanSheet.NotFound, onDismiss = viewModel::dismissSheet) {
            MessageSheetContent(
                icon = DexIcons.Search,
                title = stringResource(R.string.unknown_product),
                primary = stringResource(R.string.manual_entry),
                onPrimary = viewModel::manualFromSheet,
                secondary = stringResource(R.string.rescan),
                onSecondary = viewModel::dismissSheet,
            )
        }
    }
}

@Composable
private fun ScannerCamera(active: Boolean, torch: Boolean, analyzer: BarcodeAnalyzer) {
    val context = LocalContext.current
    val owner = LocalLifecycleOwner.current
    val previewView = remember {
        PreviewView(context).apply {
            implementationMode = PreviewView.ImplementationMode.COMPATIBLE
            scaleType = PreviewView.ScaleType.FILL_CENTER
        }
    }
    val executor = remember { Executors.newSingleThreadExecutor() }
    DisposableEffect(Unit) { onDispose { executor.shutdown() } }
    var camera by remember { mutableStateOf<Camera?>(null) }

    LaunchedEffect(active) {
        if (!active) return@LaunchedEffect
        val provider = ProcessCameraProvider.awaitInstance(context)
        val selector = ResolutionSelector.Builder()
            .setResolutionStrategy(
                ResolutionStrategy(Size(1280, 720), ResolutionStrategy.FALLBACK_RULE_CLOSEST_HIGHER_THEN_LOWER),
            )
            .build()
        val preview = Preview.Builder().build().also { it.surfaceProvider = previewView.surfaceProvider }
        val analysis = ImageAnalysis.Builder()
            .setResolutionSelector(selector)
            .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
            .build()
            .also { it.setAnalyzer(executor, analyzer) }
        try {
            camera = runCatching {
                provider.bindToLifecycle(owner, CameraSelector.DEFAULT_BACK_CAMERA, preview, analysis)
            }.getOrNull()
            awaitCancellation()
        } finally {
            camera = null
            analysis.clearAnalyzer()
            provider.unbind(preview, analysis)
        }
    }
    LaunchedEffect(camera, torch) {
        val current = camera ?: return@LaunchedEffect
        if (current.cameraInfo.hasFlashUnit()) current.cameraControl.enableTorch(torch)
    }

    AndroidView(factory = { previewView }, modifier = Modifier.fillMaxSize())
    Box(
        Modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                awaitPointerEventScope {
                    while (true) awaitPointerEvent()
                }
            },
    )
}

@Composable
private fun Viewfinder(unreadable: Boolean, animate: Boolean) {
    val reduceMotion = LocalReduceMotion.current
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val top = maxHeight * 0.44f - 70.dp
        Box(
            Modifier
                .align(Alignment.TopCenter)
                .offset(y = top)
                .size(width = 220.dp, height = 140.dp),
        ) {
            val color = if (unreadable) Tokens.Danger else Tokens.Accent
            val still = remember { mutableFloatStateOf(0.5f) }
            val progress = if (!animate || reduceMotion || unreadable) {
                still
            } else {
                rememberInfiniteTransition(label = "scan").animateFloat(
                    initialValue = 0.12f,
                    targetValue = 0.88f,
                    animationSpec = infiniteRepeatable(tween(2200, easing = LinearEasing), RepeatMode.Reverse),
                    label = "scanLine",
                )
            }
            Spacer(
                Modifier
                    .fillMaxSize()
                    .drawWithCache {
                        val stroke = 3.dp.toPx()
                        val half = stroke / 2f
                        val radius = 20.dp.toPx()
                        val arm = 44.dp.toPx()
                        val inset = 14.dp.toPx()
                        val w = size.width
                        val h = size.height
                        val corners = Path().apply {
                            moveTo(half, arm)
                            lineTo(half, radius)
                            quadraticTo(half, half, radius, half)
                            lineTo(arm, half)
                            moveTo(w - arm, half)
                            lineTo(w - radius, half)
                            quadraticTo(w - half, half, w - half, radius)
                            lineTo(w - half, arm)
                            moveTo(w - half, h - arm)
                            lineTo(w - half, h - radius)
                            quadraticTo(w - half, h - half, w - radius, h - half)
                            lineTo(w - arm, h - half)
                            moveTo(arm, h - half)
                            lineTo(radius, h - half)
                            quadraticTo(half, h - half, half, h - radius)
                            lineTo(half, h - arm)
                        }
                        onDrawBehind {
                            drawPath(corners, color, style = Stroke(width = stroke, cap = StrokeCap.Round))
                            if (!unreadable) {
                                val y = h * progress.value
                                drawLine(Tokens.Accent.copy(alpha = 0.22f), Offset(inset, y), Offset(w - inset, y), 10.dp.toPx(), StrokeCap.Round)
                                drawLine(Tokens.Accent, Offset(inset, y), Offset(w - inset, y), 2.dp.toPx(), StrokeCap.Round)
                            }
                        }
                    },
            )
        }
        if (unreadable) {
            BasicText(
                stringResource(R.string.code_unreadable),
                style = Type.BodySmall.copy(
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    shadow = Shadow(Color.Black.copy(alpha = 0.7f), blurRadius = 12f),
                ),
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .offset(y = top + 140.dp + 28.dp),
            )
        }
    }
}

@Composable
private fun CameraBlocked(onAllow: () -> Unit, onOpenCollection: () -> Unit) {
    Column(
        Modifier
            .fillMaxSize()
            .background(Tokens.Bg)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(Tokens.Gap, Alignment.CenterVertically),
    ) {
        val shape = RoundedCornerShape(22.dp)
        Box(
            Modifier
                .size(72.dp)
                .background(Tokens.Surface1, shape)
                .border(1.dp, Tokens.Line, shape),
            contentAlignment = Alignment.Center,
        ) {
            DexIcon(DexIcons.Camera, Tokens.Accent, size = 32.dp)
        }
        BasicText(stringResource(R.string.camera_blocked), style = Type.Heading)
        FullButton(stringResource(R.string.allow_camera), onAllow)
        FullButton(stringResource(R.string.see_collection), onOpenCollection, ButtonStyle.Ghost)
    }
}
