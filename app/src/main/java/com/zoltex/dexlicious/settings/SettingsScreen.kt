package com.zoltex.dexlicious.settings

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.zoltex.dexlicious.AppLocale
import com.zoltex.dexlicious.R
import com.zoltex.dexlicious.collection.CollectionViewModel
import com.zoltex.dexlicious.data.AccentColor
import com.zoltex.dexlicious.data.CardSize
import com.zoltex.dexlicious.data.Layout
import com.zoltex.dexlicious.data.ThemeMode
import com.zoltex.dexlicious.ui.components.ButtonStyle
import com.zoltex.dexlicious.ui.components.DexIcons
import com.zoltex.dexlicious.ui.components.DexModal
import com.zoltex.dexlicious.ui.components.FullButton
import com.zoltex.dexlicious.ui.components.IconSquare
import com.zoltex.dexlicious.ui.components.LabeledGroup
import com.zoltex.dexlicious.ui.components.SegmentOption
import com.zoltex.dexlicious.ui.components.SlidingSegment
import com.zoltex.dexlicious.ui.components.SwitchRow
import com.zoltex.dexlicious.ui.components.pressable
import com.zoltex.dexlicious.ui.theme.Tokens
import com.zoltex.dexlicious.ui.theme.Type

@Composable
fun SettingsScreen(viewModel: CollectionViewModel, onBack: () -> Unit, onCleared: () -> Unit) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val settings = state.settings
    var confirm by rememberSaveable { mutableStateOf(false) }
    val context = LocalContext.current
    BackHandler(onBack = onBack)

    Box(
        Modifier
            .fillMaxSize()
            .background(Tokens.Bg),
    ) {
        Column(
            Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = Tokens.ScreenPadding),
        ) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                IconSquare(DexIcons.Back, stringResource(R.string.cd_back), onBack)
                BasicText(stringResource(R.string.settings), style = Type.Header)
            }
            Column(
                Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(top = 6.dp, bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(Tokens.Gap),
            ) {
                LabeledGroup(stringResource(R.string.appearance_mode)) {
                    val modes = listOf(ThemeMode.DARK, ThemeMode.LIGHT, ThemeMode.SYSTEM)
                    SlidingSegment(
                        listOf(
                            SegmentOption(stringResource(R.string.mode_dark), DexIcons.Moon),
                            SegmentOption(stringResource(R.string.mode_light), DexIcons.Sun),
                            SegmentOption(stringResource(R.string.mode_system), DexIcons.Auto),
                        ),
                        selected = modes.indexOf(settings.themeMode),
                        onSelect = { viewModel.setThemeMode(modes[it]) },
                    )
                }
                LabeledGroup(stringResource(R.string.appearance_color)) {
                    AccentPicker(settings.accent, viewModel::setAccent)
                }
                LabeledGroup(stringResource(R.string.language)) {
                    val current = LocalConfiguration.current.locales[0].language
                    SlidingSegment(
                        AppLocale.supported.map { tag -> SegmentOption(languageName(tag), flag = tag) },
                        selected = AppLocale.supported.indexOf(current).coerceAtLeast(0),
                        onSelect = { switchLanguage(context, AppLocale.supported[it]) },
                    )
                }
                LabeledGroup(stringResource(R.string.layout)) {
                    val layouts = listOf(Layout.GRID, Layout.LIST)
                    SlidingSegment(
                        listOf(
                            SegmentOption(stringResource(R.string.layout_grid), DexIcons.Grid),
                            SegmentOption(stringResource(R.string.layout_list), DexIcons.Rows),
                        ),
                        selected = layouts.indexOf(settings.layout),
                        onSelect = { viewModel.setLayout(layouts[it]) },
                    )
                }
                LabeledGroup(stringResource(R.string.card_size)) {
                    val sizes = listOf(CardSize.SMALL, CardSize.MEDIUM, CardSize.LARGE)
                    SlidingSegment(
                        listOf(
                            SegmentOption(stringResource(R.string.size_small), DexIcons.CardsSmall),
                            SegmentOption(stringResource(R.string.size_medium), DexIcons.CardsMedium),
                            SegmentOption(stringResource(R.string.size_large), DexIcons.CardsLarge),
                        ),
                        selected = sizes.indexOf(settings.cardSize),
                        onSelect = { viewModel.setCardSize(sizes[it]) },
                    )
                }
                val shape = RoundedCornerShape(Tokens.RadiusCard)
                Column(
                    Modifier
                        .fillMaxWidth()
                        .background(Tokens.Surface1, shape)
                        .border(1.dp, Tokens.Line, shape)
                        .padding(horizontal = 14.dp, vertical = 4.dp),
                ) {
                    SwitchRow(stringResource(R.string.vibration), settings.vibration, { viewModel.setVibration(!settings.vibration) }, divider = true)
                    SwitchRow(stringResource(R.string.sound), settings.sound, { viewModel.setSound(!settings.sound) }, divider = true)
                    SwitchRow(
                        stringResource(R.string.open_on_camera),
                        settings.openOnCamera,
                        { viewModel.setOpenOnCamera(!settings.openOnCamera) },
                        divider = false,
                    )
                }
                FullButton(stringResource(R.string.clear_collection), { confirm = true }, ButtonStyle.Danger)
            }
            Spacer(Modifier.padding(top = 4.dp))
            BasicText(
                stringResource(R.string.source),
                style = Type.BodySmall.copy(color = Tokens.Muted, fontSize = 11.sp, textAlign = TextAlign.Center),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
            )
        }

        DexModal(visible = confirm, onDismiss = { confirm = false }) {
            BasicText(stringResource(R.string.clear_collection), style = Type.Heading)
            FullButton(
                stringResource(R.string.clear_confirm),
                {
                    confirm = false
                    viewModel.clearAll(onCleared)
                },
                ButtonStyle.Danger,
            )
            FullButton(stringResource(R.string.cancel), { confirm = false }, ButtonStyle.Ghost)
        }
    }
}

@Composable
private fun AccentPicker(selected: AccentColor, onSelect: (AccentColor) -> Unit) {
    val names = mapOf(
        AccentColor.APRICOT to R.string.accent_apricot,
        AccentColor.MINT to R.string.accent_mint,
        AccentColor.RASPBERRY to R.string.accent_raspberry,
        AccentColor.BLUEBERRY to R.string.accent_blueberry,
    )
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            AccentColor.entries.forEach { accent ->
                val color = Color(if (Tokens.palette.dark) accent.dark else accent.light)
                val label = stringResource(names.getValue(accent))
                Box(
                    Modifier
                        .size(40.dp)
                        .border(2.dp, if (accent == selected) Tokens.Ink else Color.Transparent, CircleShape)
                        .padding(5.dp)
                        .background(color, CircleShape)
                        .semantics { this.selected = accent == selected }
                        .pressable(role = Role.RadioButton, label = label) { onSelect(accent) },
                )
            }
        }
        BasicText(stringResource(names.getValue(selected)), style = Type.Label)
    }
}

@Composable
private fun languageName(tag: String): String = stringResource(
    when (tag) {
        "en" -> R.string.lang_en
        "de" -> R.string.lang_de
        else -> R.string.lang_fr
    },
)

private fun switchLanguage(context: Context, tag: String) {
    AppLocale.choose(context, tag)
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) context.findActivity()?.recreate()
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
