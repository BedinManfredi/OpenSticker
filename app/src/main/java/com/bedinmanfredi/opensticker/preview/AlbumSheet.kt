package com.bedinmanfredi.opensticker.preview

import android.os.Environment
import android.provider.DocumentsContract
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.DrawableRes
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.bedinmanfredi.opensticker.R
import com.bedinmanfredi.opensticker.data.GalleryAlbum
import com.bedinmanfredi.opensticker.ui.components.PrimaryButton
import com.bedinmanfredi.opensticker.ui.components.SectionHeader
import com.bedinmanfredi.opensticker.ui.components.TextFieldDialog
import com.bedinmanfredi.opensticker.ui.theme.AppShapes
import com.bedinmanfredi.opensticker.ui.theme.AppTheme
import com.bedinmanfredi.opensticker.ui.theme.AppType
import com.bedinmanfredi.opensticker.ui.theme.Sizes
import com.bedinmanfredi.opensticker.ui.theme.Spacing

/** The storage of the phone, as Android's page for picking a folder calls it. */
private const val PHONE_STORAGE = "com.android.externalstorage.documents"

/**
 * Everything that asks in which album a recording is saved: the sheet, the name of a new album
 * and Android's page to pick a folder. The app cannot list the albums of the phone by itself: it
 * would need the permission to read every photo, which Google Play keeps for gallery apps.
 */
@Composable
internal fun AlbumSheet(state: PreviewUiState, viewModel: PreviewViewModel) {
    var naming by remember { mutableStateOf(false) }
    // Outside the sheet, so it is still here when Android's page comes back.
    val folderPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocumentTree()) { folder ->
        if (folder != null) viewModel.saveToPickedFolder(folder)
    }
    val choices = state.albums ?: return

    if (naming) {
        TextFieldDialog(
            title = stringResource(R.string.album_new),
            text = stringResource(R.string.album_new_text),
            initialValue = "",
            placeholder = stringResource(R.string.album_name_hint),
            maxLength = GalleryAlbum.MAX_NAME_LENGTH,
            confirmLabel = stringResource(R.string.album_create),
            onConfirm = { name ->
                naming = false
                viewModel.saveToNewAlbum(name)
            },
            dismissLabel = stringResource(R.string.common_cancel),
            onDismiss = { naming = false }
        )
    } else {
        AlbumChooser(
            choices = choices,
            isPhoto = state.isPhoto,
            onSelect = viewModel::selectAlbum,
            onNewAlbum = { naming = true },
            onPickFolder = {
                folderPicker.launch(
                    DocumentsContract.buildDocumentUri(PHONE_STORAGE, "primary:" + Environment.DIRECTORY_PICTURES)
                )
            },
            onConfirm = viewModel::saveToSelectedAlbum,
            onDismiss = viewModel::dismissAlbums
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AlbumChooser(
    choices: AlbumChoices,
    isPhoto: Boolean,
    onSelect: (GalleryAlbum) -> Unit,
    onNewAlbum: () -> Unit,
    onPickFolder: () -> Unit,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    val colors = AppTheme.colors
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        // Opened whole: at half height the button that saves would be out of sight.
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        shape = AppShapes.card,
        containerColor = colors.surface,
        contentColor = colors.onBackground,
        tonalElevation = 0.dp,
        dragHandle = null
    ) {
        Column(
            Modifier
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(Spacing.l),
            verticalArrangement = Arrangement.spacedBy(Spacing.s)
        ) {
            SectionHeader(title = stringResource(R.string.album_title))
            choices.albums.forEach { album ->
                ChoiceRow(
                    title = album.name,
                    detail = when (album) {
                        choices.lastUsed -> stringResource(R.string.album_last_used)
                        GalleryAlbum.DEFAULT -> stringResource(R.string.album_default)
                        else -> null
                    },
                    selected = album == choices.selected,
                    onClick = { onSelect(album) }
                )
            }
            ActionRow(icon = R.drawable.ic_add, title = stringResource(R.string.album_new), onClick = onNewAlbum)
            ActionRow(
                icon = R.drawable.ic_folder,
                title = stringResource(R.string.album_from_phone),
                detail = stringResource(R.string.album_from_phone_text),
                onClick = onPickFolder
            )
            PrimaryButton(
                text = stringResource(if (isPhoto) R.string.preview_save_photo else R.string.preview_save_video),
                onClick = onConfirm
            )
        }
    }
}

@Composable
private fun ActionRow(@DrawableRes icon: Int, title: String, onClick: () -> Unit, detail: String? = null) {
    val colors = AppTheme.colors
    Row(
        Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = Sizes.minTouchTarget)
            .clip(AppShapes.button)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = Spacing.m, vertical = Spacing.xs),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(
            painter = painterResource(icon),
            contentDescription = null,
            modifier = Modifier.size(Sizes.icon),
            tint = colors.accent
        )
        Column(Modifier.weight(1f)) {
            Text(title, style = AppType.body.copy(fontWeight = FontWeight.Bold), color = colors.accent)
            if (detail != null) Text(detail, style = AppType.bodySmall, color = colors.onSurfaceVariant)
        }
    }
}
