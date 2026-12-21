package com.bedinmanfredi.opensticker.onboarding

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.bedinmanfredi.opensticker.R
import com.bedinmanfredi.opensticker.sticker.StickerPackRepository
import com.bedinmanfredi.opensticker.ui.components.IconAction
import com.bedinmanfredi.opensticker.ui.components.PrimaryButton
import com.bedinmanfredi.opensticker.ui.components.ScreenHeader
import com.bedinmanfredi.opensticker.ui.components.SectionHeader
import com.bedinmanfredi.opensticker.ui.components.SpotlightOverlay
import com.bedinmanfredi.opensticker.ui.theme.AppShapes
import com.bedinmanfredi.opensticker.ui.theme.AppTheme
import com.bedinmanfredi.opensticker.ui.theme.Sizes
import com.bedinmanfredi.opensticker.ui.theme.Spacing

// Stand-ins for the stickers of the example pack.
private val FakeStickers = listOf(
    Color(0xFF2B2B33),
    Color(0xFF4A3560),
    Color(0xFF2C4A40),
    Color(0xFF5A3B2E)
)

/**
 * Tour step on adding a pack to WhatsApp: a page like the one of a real pack, with four example
 * stickers, and the spotlight on its button. A drawing, because a new user has no pack yet.
 */
@Composable
fun PackDemoScreen(counter: String, onNext: () -> Unit, onSkip: () -> Unit) {
    val colors = AppTheme.colors
    var button by remember { mutableStateOf<Rect?>(null) }
    Box(Modifier.fillMaxSize()) {
        Scaffold(containerColor = colors.background) { padding ->
            Column(
                Modifier.fillMaxSize().padding(padding).padding(Spacing.l),
                verticalArrangement = Arrangement.spacedBy(Spacing.m)
            ) {
                ScreenHeader(title = stringResource(R.string.tour_whatsapp_example_pack), onBack = {}) {
                    IconAction(
                        painter = painterResource(R.drawable.ic_edit),
                        contentDescription = stringResource(R.string.pack_rename),
                        onClick = {}
                    )
                }
                SectionHeader(
                    title = pluralStringResource(R.plurals.pack_sticker_count, FakeStickers.size, FakeStickers.size),
                    trailing = stringResource(R.string.pack_max, StickerPackRepository.MAX_PER_PACK)
                )
                FakeStickers.withIndex().chunked(3).forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(Spacing.s)) {
                        row.forEach { (index, color) ->
                            Box(
                                Modifier
                                    .weight(1f)
                                    .aspectRatio(1f)
                                    .background(color, AppShapes.card)
                            ) {
                                // The second one has sound, as the text says.
                                if (index == 1) {
                                    Icon(
                                        painter = painterResource(R.drawable.ic_sound_on),
                                        contentDescription = null,
                                        modifier = Modifier
                                            .align(Alignment.BottomStart)
                                            .padding(Spacing.s)
                                            .size(Sizes.icon)
                                            .background(colors.surface, CircleShape)
                                            .padding(4.dp),
                                        tint = colors.onBackground
                                    )
                                }
                            }
                        }
                        repeat(3 - row.size) { Spacer(Modifier.weight(1f)) }
                    }
                }
                Spacer(Modifier.weight(1f))
                PrimaryButton(
                    text = stringResource(R.string.common_add_to_whatsapp),
                    onClick = {},
                    modifier = Modifier.fillMaxWidth().onGloballyPositioned { button = it.boundsInRoot() }
                )
            }
        }
        SpotlightOverlay(
            target = button,
            title = stringResource(R.string.tour_whatsapp_title),
            text = stringResource(R.string.tour_whatsapp_text) + "\n\n" +
                stringResource(R.string.tour_whatsapp_sound),
            counter = counter,
            nextLabel = stringResource(R.string.tour_next),
            onNext = onNext,
            skipLabel = stringResource(R.string.tour_skip),
            onSkip = onSkip
        )
    }
}
