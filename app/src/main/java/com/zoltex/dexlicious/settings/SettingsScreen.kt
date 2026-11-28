package com.zoltex.dexlicious.settings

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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.zoltex.dexlicious.R
import com.zoltex.dexlicious.collection.CollectionViewModel
import com.zoltex.dexlicious.data.CardSize
import com.zoltex.dexlicious.data.Layout
import com.zoltex.dexlicious.ui.components.ButtonStyle
import com.zoltex.dexlicious.ui.components.DexIcons
import com.zoltex.dexlicious.ui.components.DexModal
import com.zoltex.dexlicious.ui.components.FullButton
import com.zoltex.dexlicious.ui.components.IconSquare
import com.zoltex.dexlicious.ui.components.LabeledGroup
import com.zoltex.dexlicious.ui.components.SwitchRow
import com.zoltex.dexlicious.ui.components.ToggleGrid
import com.zoltex.dexlicious.ui.components.ToggleItem
import com.zoltex.dexlicious.ui.theme.Tokens
import com.zoltex.dexlicious.ui.theme.Type

@Composable
fun SettingsScreen(viewModel: CollectionViewModel, onBack: () -> Unit, onCleared: () -> Unit) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val settings = state.settings
    var confirm by rememberSaveable { mutableStateOf(false) }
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
                LabeledGroup(stringResource(R.string.layout)) {
                    ToggleGrid(
                        listOf(
                            ToggleItem(stringResource(R.string.layout_grid), settings.layout == Layout.GRID) {
                                viewModel.setLayout(Layout.GRID)
                            },
                            ToggleItem(stringResource(R.string.layout_list), settings.layout == Layout.LIST) {
                                viewModel.setLayout(Layout.LIST)
                            },
                        ),
                    )
                }
                LabeledGroup(stringResource(R.string.card_size)) {
                    ToggleGrid(
                        listOf(
                            ToggleItem(stringResource(R.string.size_small), settings.cardSize == CardSize.SMALL) {
                                viewModel.setCardSize(CardSize.SMALL)
                            },
                            ToggleItem(stringResource(R.string.size_medium), settings.cardSize == CardSize.MEDIUM) {
                                viewModel.setCardSize(CardSize.MEDIUM)
                            },
                            ToggleItem(stringResource(R.string.size_large), settings.cardSize == CardSize.LARGE) {
                                viewModel.setCardSize(CardSize.LARGE)
                            },
                        ),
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
