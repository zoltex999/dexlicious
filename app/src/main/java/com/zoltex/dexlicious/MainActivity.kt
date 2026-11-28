package com.zoltex.dexlicious

import android.content.Context
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.zoltex.dexlicious.collection.CollectionScreen
import com.zoltex.dexlicious.collection.CollectionViewModel
import com.zoltex.dexlicious.data.ThemeMode
import com.zoltex.dexlicious.onboarding.OnboardingScreen
import com.zoltex.dexlicious.product.ManualEntryScreen
import com.zoltex.dexlicious.product.PhotoCaptureScreen
import com.zoltex.dexlicious.product.ProductScreen
import com.zoltex.dexlicious.scan.Milestone
import com.zoltex.dexlicious.scan.ScanEvent
import com.zoltex.dexlicious.scan.ScanScreen
import com.zoltex.dexlicious.scan.ScanViewModel
import com.zoltex.dexlicious.settings.SettingsScreen
import com.zoltex.dexlicious.ui.components.DeletedBanner
import com.zoltex.dexlicious.ui.components.DexModal
import com.zoltex.dexlicious.ui.components.FullButton
import com.zoltex.dexlicious.ui.components.ProductPhoto
import com.zoltex.dexlicious.ui.theme.LocalReduceMotion
import com.zoltex.dexlicious.ui.theme.Palette
import com.zoltex.dexlicious.ui.theme.Tokens
import com.zoltex.dexlicious.ui.theme.Type
import com.zoltex.dexlicious.widget.DexWidgets
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

sealed interface PhotoTarget {
    data object Sheet : PhotoTarget
    data object Manual : PhotoTarget
    data class Existing(val id: Long) : PhotoTarget
}

sealed interface Route {
    data class Product(val id: Long, val edit: Boolean, val duplicate: Boolean) : Route
    data object Manual : Route
    data object Settings : Route
    data class Capture(val target: PhotoTarget) : Route
}

class NavViewModel : ViewModel() {
    val stack = mutableStateListOf<Route>()
    var startPage by mutableStateOf<Int?>(null)

    fun push(route: Route) {
        if (stack.lastOrNull() != route) stack.add(route)
    }

    fun remove(predicate: (Route) -> Boolean) {
        stack.removeAll(predicate)
    }
}

class MainActivity : ComponentActivity() {
    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(AppLocale.wrap(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
        )
        super.onCreate(savedInstanceState)
        container.appScope.launch { DexWidgets.refresh(this@MainActivity) }
        val reduceMotion = Settings.Global.getFloat(contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f
        setContent {
            CompositionLocalProvider(LocalReduceMotion provides reduceMotion) {
                DexRoot()
            }
        }
    }
}

@Composable
private fun DexRoot() {
    val context = LocalContext.current
    val nav: NavViewModel = viewModel()
    val scanViewModel: ScanViewModel = viewModel(factory = ScanViewModel.Factory)
    val collectionViewModel: CollectionViewModel = viewModel(factory = CollectionViewModel.Factory)

    val settings by context.container.settingsStore.settings.collectAsStateWithLifecycle(initialValue = null)
    val systemDark = isSystemInDarkTheme()
    val current = settings
    val dark = when (current?.themeMode) {
        ThemeMode.LIGHT -> false
        ThemeMode.SYSTEM -> systemDark
        else -> true
    }
    if (current != null) {
        val palette = remember(current.accent, dark) { Palette.of(current.accent, dark) }
        SideEffect { Tokens.palette = palette }
        LaunchedEffect(dark) {
            val bars = if (dark) {
                SystemBarStyle.dark(Color.TRANSPARENT)
            } else {
                SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
            }
            (context as? ComponentActivity)?.enableEdgeToEdge(statusBarStyle = bars, navigationBarStyle = bars)
        }
    }
    var languageChosen by rememberSaveable { mutableStateOf(AppLocale.chosen(context) != null) }

    LaunchedEffect(Unit) {
        if (nav.startPage == null) {
            nav.startPage = when ((context as? ComponentActivity)?.intent?.action) {
                DexWidgets.ACTION_SCAN -> 0
                DexWidgets.ACTION_COLLECTION -> 1
                else -> if (context.container.settingsStore.settings.first().openOnCamera) 0 else 1
            }
        }
    }
    val startPage = nav.startPage
    Box(
        Modifier
            .fillMaxSize()
            .background(Tokens.Bg),
    ) {
        when {
            current == null || Tokens.palette.dark != dark -> Unit
            !languageChosen -> OnboardingScreen { tag ->
                AppLocale.choose(context, tag)
                languageChosen = true
                if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) (context as? ComponentActivity)?.recreate()
            }
            startPage != null -> DexContent(nav, scanViewModel, collectionViewModel, startPage)
        }
    }
}

@Composable
private fun DexContent(
    nav: NavViewModel,
    scanViewModel: ScanViewModel,
    collectionViewModel: CollectionViewModel,
    startPage: Int,
) {
    val scope = rememberCoroutineScope()
    val pager = rememberPagerState(initialPage = startPage) { 2 }
    val scanState by scanViewModel.state.collectAsStateWithLifecycle()
    val deleted by collectionViewModel.deleted.collectAsStateWithLifecycle()

    fun goTo(page: Int) {
        scope.launch { pager.animateScrollToPage(page) }
    }

    BackHandler(enabled = nav.stack.isEmpty() && pager.currentPage == 1) { goTo(0) }

    LaunchedEffect(Unit) {
        scanViewModel.events.collect { event ->
            when (event) {
                is ScanEvent.OpenProduct -> nav.push(Route.Product(event.id, edit = false, duplicate = true))
                ScanEvent.OpenManual -> nav.push(Route.Manual)
                ScanEvent.ManualSaved -> {
                    nav.remove { it == Route.Manual || (it is Route.Capture && it.target == PhotoTarget.Manual) }
                    pager.scrollToPage(0)
                }
            }
        }
    }

    VerticalPager(
        state = pager,
        beyondViewportPageCount = 1,
        userScrollEnabled = nav.stack.isEmpty(),
        modifier = Modifier.fillMaxSize(),
    ) { page ->
        if (page == 0) {
            ScanScreen(
                viewModel = scanViewModel,
                visible = nav.stack.isEmpty() && pager.currentPage == 0 && !pager.isScrollInProgress,
                onOpenCollection = { goTo(1) },
                onOpenSettings = { nav.push(Route.Settings) },
                onCapturePhoto = { nav.push(Route.Capture(PhotoTarget.Sheet)) },
            )
        } else {
            CollectionScreen(
                viewModel = collectionViewModel,
                onScan = { goTo(0) },
                onOpenSettings = { nav.push(Route.Settings) },
                onOpenProduct = { id, edit -> nav.push(Route.Product(id, edit, duplicate = false)) },
                onChangePhoto = { id -> nav.push(Route.Capture(PhotoTarget.Existing(id))) },
            )
        }
    }

    nav.stack.forEach { route ->
        key(route) {
            when (route) {
                is Route.Product -> ProductScreen(
                    viewModel = collectionViewModel,
                    id = route.id,
                    startEditing = route.edit,
                    duplicate = route.duplicate,
                    onBack = { nav.remove { it == route } },
                    onChangePhoto = { nav.push(Route.Capture(PhotoTarget.Existing(route.id))) },
                )
                Route.Manual -> ManualEntryScreen(
                    viewModel = scanViewModel,
                    onBack = {
                        scanViewModel.closeManual()
                        nav.remove { it == Route.Manual }
                    },
                    onCapturePhoto = { nav.push(Route.Capture(PhotoTarget.Manual)) },
                )
                Route.Settings -> SettingsScreen(
                    viewModel = collectionViewModel,
                    onBack = { nav.remove { it == Route.Settings } },
                    onCleared = scanViewModel::onCollectionCleared,
                )
                is Route.Capture -> PhotoCaptureScreen(
                    onCaptured = { bitmap ->
                        when (val target = route.target) {
                            PhotoTarget.Sheet -> scanViewModel.onPhotoForSheet(bitmap)
                            PhotoTarget.Manual -> scanViewModel.onPhotoForManual(bitmap)
                            is PhotoTarget.Existing -> collectionViewModel.replacePhoto(target.id, bitmap)
                        }
                        nav.remove { it == route }
                    },
                    onBack = { nav.remove { it == route } },
                )
            }
        }
    }

    val removed = deleted
    if (removed != null) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.BottomCenter) {
            DeletedBanner(
                dexNumber = removed.dexNumber,
                onUndo = collectionViewModel::undoDelete,
                modifier = Modifier
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 22.dp),
            )
        }
    }

    val milestone = scanState.milestone
    MilestoneModal(
        milestone = milestone.takeIf { scanState.sheet == null && nav.stack.isEmpty() },
        onDismiss = scanViewModel::dismissMilestone,
    )
}

@Composable
private fun MilestoneModal(milestone: Milestone?, onDismiss: () -> Unit) {
    DexModal(visible = milestone != null, onDismiss = onDismiss) {
        val current = milestone ?: return@DexModal
        Box(Modifier.size(width = (58 + 42 * (current.photos.size - 1).coerceAtLeast(0)).dp, height = 58.dp)) {
            current.photos.forEachIndexed { index, path ->
                val shape = RoundedCornerShape(14.dp)
                ProductPhoto(
                    path,
                    Modifier
                        .offset(x = (42 * index).dp)
                        .size(58.dp)
                        .border(2.dp, Tokens.Surface1, shape)
                        .clip(shape),
                )
            }
        }
        BasicText(current.value.toString(), style = Type.Medal)
        BasicText(stringResource(R.string.milestone_reached), style = Type.Heading.copy(fontSize = 18.sp, fontWeight = FontWeight.ExtraBold))
        BasicText(stringResource(R.string.next_milestone, current.next), style = Type.Body.copy(color = Tokens.Muted))
        FullButton(stringResource(R.string.continue_label), onDismiss)
    }
}
