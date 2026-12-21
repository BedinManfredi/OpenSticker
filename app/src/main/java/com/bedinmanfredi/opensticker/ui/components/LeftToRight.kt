package com.bedinmanfredi.opensticker.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection

/**
 * Lays out [content] from left to right, also in right-to-left languages (Arabic, Urdu).
 * For what runs in time, like the strip of frames, the sound tracks and the playback cursor:
 * time flows from left to right in every language, the same as in video players.
 */
@Composable
fun LeftToRight(content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr, content = content)
}
