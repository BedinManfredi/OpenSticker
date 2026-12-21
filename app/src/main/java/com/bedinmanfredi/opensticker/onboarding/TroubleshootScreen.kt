package com.bedinmanfredi.opensticker.onboarding

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import com.bedinmanfredi.opensticker.R
import com.bedinmanfredi.opensticker.ui.components.PrimaryButton
import com.bedinmanfredi.opensticker.ui.theme.AppTheme
import com.bedinmanfredi.opensticker.ui.theme.AppType
import com.bedinmanfredi.opensticker.ui.theme.Spacing

/** Last tour step: the questions everybody asks, each with its answer, and the way to see the tour again. */
@Composable
fun TroubleshootScreen(counter: String, onDone: () -> Unit) {
    val colors = AppTheme.colors
    Scaffold(containerColor = colors.background) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).padding(Spacing.l)) {
            Column(
                Modifier.weight(1f).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(Spacing.l)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(Spacing.s)) {
                    Text(
                        stringResource(R.string.tour_label, counter),
                        style = AppType.bodySmall.copy(fontWeight = FontWeight.Bold),
                        color = colors.onSurfaceVariant
                    )
                    Text(
                        stringResource(R.string.tour_help_title),
                        style = AppType.headline,
                        color = colors.onBackground
                    )
                    Text(
                        stringResource(R.string.tour_help_intro),
                        style = AppType.body,
                        color = colors.onSurfaceVariant
                    )
                }
                Column(verticalArrangement = Arrangement.spacedBy(Spacing.m)) {
                    Explanation(
                        icon = { ChipIcon(R.drawable.ic_black_screen) },
                        title = stringResource(R.string.tour_help_black_title),
                        text = stringResource(R.string.tour_help_black_text)
                    )
                    Explanation(
                        icon = { ChipIcon(R.drawable.ic_sound_off) },
                        title = stringResource(R.string.tour_help_sound_title),
                        text = stringResource(R.string.tour_help_sound_text)
                    )
                    Explanation(
                        icon = { ChipIcon(R.drawable.ic_quick_panel) },
                        title = stringResource(R.string.tour_help_tile_title),
                        text = stringResource(R.string.tour_help_tile_text)
                    )
                    Explanation(
                        icon = { ChipIcon(R.drawable.ic_file) },
                        title = stringResource(R.string.tour_help_files_title),
                        text = stringResource(R.string.tour_help_files_text)
                    )
                }
                Text(
                    stringResource(
                        R.string.tour_help_again,
                        stringResource(R.string.settings_title),
                        stringResource(R.string.settings_tour_title)
                    ),
                    style = AppType.bodySmall,
                    color = colors.onSurfaceVariant
                )
            }
            Spacer(Modifier.height(Spacing.m))
            PrimaryButton(text = stringResource(R.string.tour_done), onClick = onDone)
        }
    }
}
