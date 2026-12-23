package com.bedinmanfredi.opensticker.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import com.bedinmanfredi.opensticker.R
import com.bedinmanfredi.opensticker.ui.theme.AppShapes
import com.bedinmanfredi.opensticker.ui.theme.AppTheme
import com.bedinmanfredi.opensticker.ui.theme.Sizes
import com.bedinmanfredi.opensticker.ui.theme.Spacing

/** Round mark over the thumbnail of a sticker that has a sound. */
@Composable
fun SoundBadge(modifier: Modifier = Modifier) {
    val colors = AppTheme.colors
    Icon(
        painter = painterResource(R.drawable.ic_sound_on),
        contentDescription = stringResource(R.string.pack_sticker_has_sound),
        modifier = modifier
            .size(Sizes.icon)
            .background(colors.surface, AppShapes.round)
            .padding(Spacing.xs),
        tint = colors.onBackground
    )
}
