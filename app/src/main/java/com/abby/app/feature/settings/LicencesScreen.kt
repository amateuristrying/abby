package com.abby.app.feature.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.abby.app.R
import com.abby.app.core.design.component.AbbyCard
import com.abby.app.core.design.component.AbbyIconButton
import com.abby.app.core.design.component.AbbyTopBar
import com.abby.app.core.design.theme.AbbyTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private sealed interface Licence {
    val name: String
    /** Bundled font: full OFL text in assets/licenses. */
    data class Font(override val name: String, val asset: String) : Licence
    /** Library under Apache 2.0: the standard notice. */
    data class Apache(override val name: String) : Licence
}

private val Licences = listOf(
    Licence.Font("Instrument Serif", "licenses/InstrumentSerif-OFL.txt"),
    Licence.Font("Inter", "licenses/Inter-OFL.txt"),
    Licence.Apache("Android Jetpack (AndroidX): Compose, Activity, Lifecycle, Navigation, DataStore, Core, Splash Screen"),
    Licence.Apache("Kotlin, kotlinx.coroutines, kotlinx.serialization"),
    Licence.Apache("Dagger Hilt"),
)

/** Open-source licences for everything bundled in the app. */
@Composable
fun LicencesScreen(onBack: () -> Unit) {
    val spacing = AbbyTheme.spacing
    Column(Modifier.fillMaxSize().background(AbbyTheme.colors.canvas).statusBarsPadding()) {
        AbbyTopBar(
            title = stringResource(R.string.licences_title),
            modifier = Modifier.padding(horizontal = spacing.xs).padding(top = spacing.sm),
            navigationIcon = {
                AbbyIconButton(painterResource(R.drawable.ic_back), stringResource(R.string.cd_back), onClick = onBack)
            },
        )
        val bottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
        LazyColumn(
            contentPadding = PaddingValues(start = spacing.screen, end = spacing.screen, top = spacing.sm, bottom = bottom + spacing.xl),
            verticalArrangement = Arrangement.spacedBy(spacing.sm),
        ) {
            items(Licences, key = { it.name }) { LicenceCard(it) }
        }
    }
}

@Composable
private fun LicenceCard(licence: Licence) {
    val colors = AbbyTheme.colors
    var expanded by rememberSaveable(licence.name) { mutableStateOf(false) }
    AbbyCard(modifier = Modifier.fillMaxWidth()) {
        Text(licence.name, style = AbbyTheme.type.label, color = colors.textPrimary)
        when (licence) {
            is Licence.Apache -> {
                Text(stringResource(R.string.licences_apache), style = AbbyTheme.type.labelSmall, color = colors.textSecondary)
                Text(
                    stringResource(R.string.licences_apache_notice),
                    style = AbbyTheme.type.bodySmall,
                    color = colors.textSecondary,
                    modifier = Modifier.padding(top = AbbyTheme.spacing.xs),
                )
            }
            is Licence.Font -> {
                Text(stringResource(R.string.licences_fonts_ofl), style = AbbyTheme.type.labelSmall, color = colors.textSecondary)
                Text(
                    stringResource(if (expanded) R.string.licences_hide else R.string.licences_show),
                    style = AbbyTheme.type.label,
                    color = colors.accentText,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .clickable(role = Role.Button) { expanded = !expanded }
                        .padding(vertical = 14.dp),
                )
                if (expanded) {
                    val context = LocalContext.current
                    val text by produceState("", licence.asset) {
                        value = withContext(Dispatchers.IO) {
                            runCatching { context.assets.open(licence.asset).bufferedReader().use { it.readText() } }.getOrDefault("")
                        }
                    }
                    Text(text, style = AbbyTheme.type.bodySmall, color = colors.textSecondary)
                }
            }
        }
    }
}
