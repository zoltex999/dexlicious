package com.zoltex.dexlicious.onboarding

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zoltex.dexlicious.AppLocale
import com.zoltex.dexlicious.R
import com.zoltex.dexlicious.ui.components.DexIcon
import com.zoltex.dexlicious.ui.components.DexIcons
import com.zoltex.dexlicious.ui.components.FullButton
import com.zoltex.dexlicious.ui.components.pressable
import com.zoltex.dexlicious.ui.theme.Tokens
import com.zoltex.dexlicious.ui.theme.Type
import java.util.Locale

@Composable
fun OnboardingScreen(onDone: (String) -> Unit) {
    val context = LocalContext.current
    var selected by rememberSaveable {
        mutableStateOf(Locale.getDefault().language.takeIf { it in AppLocale.supported } ?: "fr")
    }
    val configuration = LocalConfiguration.current
    val localized = remember(selected, configuration) {
        val config = Configuration(configuration).apply { setLocale(Locale.forLanguageTag(selected)) }
        context.createConfigurationContext(config).resources
    }

    Column(
        Modifier
            .fillMaxSize()
            .background(Tokens.Bg)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 24.dp, vertical = 20.dp),
    ) {
        Spacer(Modifier.weight(1f))
        Box(
            Modifier
                .size(60.dp)
                .background(Tokens.Accent, RoundedCornerShape(18.dp)),
            contentAlignment = Alignment.Center,
        ) {
            BasicText("D", style = Type.ScreenTitle.copy(color = Tokens.AccentInk, fontSize = 28.sp, lineHeight = 30.sp))
        }
        Spacer(Modifier.height(20.dp))
        BasicText(stringResource(R.string.app_name), style = Type.ScreenTitle.copy(fontSize = 30.sp, lineHeight = 34.sp))
        Spacer(Modifier.height(8.dp))
        BasicText(localized.getString(R.string.onboarding_title), style = Type.Body.copy(color = Tokens.Muted))
        Spacer(Modifier.weight(1f))
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            AppLocale.supported.forEach { tag ->
                LanguageRow(tag, tag == selected) { selected = tag }
            }
        }
        Spacer(Modifier.height(16.dp))
        FullButton(localized.getString(R.string.continue_label), { onDone(selected) })
    }
}

@Composable
private fun LanguageRow(tag: String, selected: Boolean, onSelect: () -> Unit) {
    val name = stringResource(
        when (tag) {
            "en" -> R.string.lang_en
            "de" -> R.string.lang_de
            else -> R.string.lang_fr
        },
    )
    val shape = RoundedCornerShape(Tokens.RadiusToggle)
    Row(
        Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(if (selected) Tokens.Surface2 else Tokens.Surface1)
            .border(1.5.dp, if (selected) Tokens.Accent else Tokens.Line, shape)
            .semantics { this.selected = selected }
            .pressable(role = Role.RadioButton, label = name, onClick = onSelect)
            .padding(horizontal = 14.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        BasicText(
            tag.uppercase(Locale.ROOT),
            style = Type.Label.copy(color = if (selected) Tokens.Accent else Tokens.Muted, fontWeight = FontWeight.Bold),
            modifier = Modifier.width(34.dp),
        )
        BasicText(name, style = Type.Toggle.copy(fontSize = 14.sp), modifier = Modifier.weight(1f))
        if (selected) DexIcon(DexIcons.Check, Tokens.Accent)
    }
}
