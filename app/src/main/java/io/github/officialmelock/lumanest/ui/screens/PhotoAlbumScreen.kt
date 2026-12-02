/*
 * AllinOneBaby — All-in-One Offline Baby Companion
 * Copyright (c) Official Melock (https://officialmelock.github.io/)
 */
package io.github.officialmelock.lumanest.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.AutoAwesomeMotion
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.Cameraswitch
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.FaceRetouchingNatural
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.Movie
import androidx.compose.material.icons.outlined.Pause
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import io.github.officialmelock.lumanest.core.AppLanguage
import io.github.officialmelock.lumanest.core.DateTimeUtils
import io.github.officialmelock.lumanest.core.LocalAppLanguage
import io.github.officialmelock.lumanest.core.TimelapseVideoEncoder
import io.github.officialmelock.lumanest.core.tr
import io.github.officialmelock.lumanest.data.local.BabyPhotoEntity
import io.github.officialmelock.lumanest.data.local.PhotoAlbumEntity
import io.github.officialmelock.lumanest.ui.LumaNestUiState
import io.github.officialmelock.lumanest.ui.components.IconCircle
import io.github.officialmelock.lumanest.ui.components.LuxuryCard
import io.github.officialmelock.lumanest.ui.components.PastelBadge
import io.github.officialmelock.lumanest.ui.components.SectionHeader
import io.github.officialmelock.lumanest.ui.theme.LocalPastelPalette
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

/**
 * 100% Offline Baby Growth Photo Vault, Custom Albums, Live Head-Alignment Close-Up Camera
 * (with optional previous-day ghost overlay!) & Native Hardware MP4 Time-Lapse Generator.
 */
@Composable
fun PhotoAlbumToolView(
    state: LumaNestUiState,
    bottomPadding: Dp,
    onEnsureDefaultAlbums: () -> Unit,
    onCreateAlbum: (String, String, String) -> Unit,
    onDeleteAlbum: (PhotoAlbumEntity) -> Unit,
    onAddPhoto: (Long, String, String, Boolean) -> Unit,
    onDeletePhoto: (BabyPhotoEntity) -> Unit,
    onBack: () -> Unit
) {
    val palette = LocalPastelPalette.current
    val lang = LocalAppLanguage.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    LaunchedEffect(state.activeChild?.id) {
        onEnsureDefaultAlbums()
    }

    var selectedAlbumId by remember { mutableStateOf<Long?>(null) }
    var showCreateAlbumDialog by remember { mutableStateOf(false) }
    var cameraTargetAlbum by remember { mutableStateOf<PhotoAlbumEntity?>(null) }
    var showTimelapsePlayer by remember { mutableStateOf(false) }
    var viewingPhoto by remember { mutableStateOf<BabyPhotoEntity?>(null) }
    var galleryImportAlbum by remember { mutableStateOf<PhotoAlbumEntity?>(null) }

    val timelapseAlbum = remember(state.photoAlbums) {
        state.photoAlbums.firstOrNull { it.isTimelapseAlbum }
    }
    val timelapsePhotosAsc = remember(state.babyPhotos, timelapseAlbum) {
        val aid = timelapseAlbum?.id ?: -1L
        state.babyPhotos
            .filter { it.isTimelapseFrame || it.albumId == aid }
            .sortedBy { it.takenAtMillis }
    }
    val selectedAlbum = remember(state.photoAlbums, selectedAlbumId) {
        state.photoAlbums.firstOrNull { it.id == selectedAlbumId }
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (!granted) {
            cameraTargetAlbum = null
            Toast.makeText(
                context,
                if (lang == AppLanguage.DE) "Kamera-Berechtigung benötigt" else "Camera permission required",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    val galleryPickerLauncher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        val album = galleryImportAlbum ?: return@rememberLauncherForActivityResult
        if (uri != null) {
            scope.launch {
                val bytes = withContext(Dispatchers.IO) {
                    runCatching { context.contentResolver.openInputStream(uri)?.use { it.readBytes() } }.getOrNull()
                }
                if (bytes != null) {
                    TimelapseVideoEncoder.copyAndNormalizePhoto(context, bytes).onSuccess { file ->
                        onAddPhoto(album.id, file.absolutePath, "", album.isTimelapseAlbum)
                        Toast.makeText(
                            context,
                            if (lang == AppLanguage.DE) "Foto lokal im Album gespeichert" else "Photo saved offline to album",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            }
        }
    }

    fun launchGuidedCameraFor(album: PhotoAlbumEntity) {
        val granted = ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
        cameraTargetAlbum = album
        if (!granted) {
            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    Column(modifier = Modifier.fillMaxSize().background(palette.background)) {
        // Top Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = {
                    if (selectedAlbum != null) selectedAlbumId = null else onBack()
                }
            ) {
                Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "Back", tint = palette.inkPrimary)
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = selectedAlbum?.title ?: tr("Fotoalbum & Zeitraffer", "Photo Vault & Time-Lapse"),
                    style = MaterialTheme.typography.headlineSmall,
                    color = palette.inkPrimary,
                    maxLines = 1
                )
                Text(
                    text = selectedAlbum?.description?.ifBlank { null }
                        ?: tr("100 % lokal auf deinem Gerät · Eigene Kataloge & Video", "100% private offline vault · Custom albums & MP4 video"),
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.inkSecondary,
                    maxLines = 1
                )
            }
            if (selectedAlbum == null) {
                Surface(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .clickable { showCreateAlbumDialog = true },
                    shape = RoundedCornerShape(50),
                    color = palette.sageSoft,
                    border = BorderStroke(1.dp, palette.sage.copy(alpha = 0.35f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(Icons.Outlined.Add, contentDescription = null, tint = palette.sageDeep, modifier = Modifier.size(16.dp))
                        Text(tr("Katalog", "Album"), style = MaterialTheme.typography.labelMedium, color = palette.sageDeep, maxLines = 1, softWrap = false)
                    }
                }
            }
        }

        if (selectedAlbum == null) {
            // --- ALBUM HUB & DAILY GROWTH TIME-LAPSE STUDIO ---
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 4.dp, bottom = bottomPadding),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // HERO: Daily Close-Up Head-Guide Camera & Time-Lapse Movie Studio
                item {
                    LuxuryCard(
                        containerColor = palette.peachSoft.copy(alpha = if (palette.isDark) 0.48f else 0.78f),
                        borderColor = palette.peach.copy(alpha = 0.42f)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            PastelBadge(
                                text = tr("Kopf-Schablone + Zeitraffer-MP4", "Face-Guide + Time-Lapse MP4"),
                                accentColor = palette.peachDeep,
                                softBg = palette.card
                            )
                            Text(
                                text = "${timelapsePhotosAsc.size} ${tr("Fotos", "photos")}",
                                style = MaterialTheme.typography.labelLarge,
                                color = palette.peachDeep
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = tr("Tägliches Wachstums-Selfie & Raffer-Video", "Daily Baby Close-Up & Time-Lapse"),
                            style = MaterialTheme.typography.titleLarge,
                            color = palette.inkPrimary
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = tr(
                                "Mach jeden Tag ein Close-up mit eingeblendeter Kopf-Markierung & Geisterbild vom Vortag — und erstelle ein echtes Zeitraffer-Video, wie dein Baby heranwächst!",
                                "Snap a daily close-up with our on-screen head silhouette & ghost alignment overlay — then play or export a real HD time-lapse MP4 watching your baby grow!"
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.inkSecondary
                        )
                        Spacer(Modifier.height(12.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = {
                                    timelapseAlbum?.let { launchGuidedCameraFor(it) }
                                },
                                shape = RoundedCornerShape(16.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = palette.peach),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 12.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Outlined.CameraAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(5.dp))
                                Text(tr("Tages-Foto", "Daily Photo"), maxLines = 1, softWrap = false)
                            }
                            OutlinedButton(
                                onClick = {
                                    if (timelapsePhotosAsc.size < 2) {
                                        Toast.makeText(
                                            context,
                                            if (lang == AppLanguage.DE) "Nimm zuerst mind. 2 Fotos auf (oder importiere sie)" else "Add at least 2 photos first (camera or gallery)",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    } else {
                                        showTimelapsePlayer = true
                                    }
                                },
                                shape = RoundedCornerShape(16.dp),
                                border = BorderStroke(1.dp, palette.peachDeep),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 12.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Outlined.Movie, contentDescription = null, tint = palette.peachDeep, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(5.dp))
                                Text(tr("Zeitraffer", "Time-Lapse"), color = palette.peachDeep, maxLines = 1, softWrap = false)
                            }
                        }
                    }
                }

                item {
                    SectionHeader(
                        title = tr("Deine Foto-Kataloge", "Your Photo Albums"),
                        subtitle = tr("Lege beliebig viele eigene Alben für Meilensteine & Erinnerungen an", "Create unlimited custom albums for milestones & memories")
                    )
                }

                items(state.photoAlbums, key = { it.id }) { album ->
                    val albumPhotos = state.babyPhotos.filter { it.albumId == album.id }
                    val coverPhoto = albumPhotos.firstOrNull()
                    val (accent, soft) = palette.accentPair(album.accentStyle)

                    LuxuryCard(
                        borderColor = accent.copy(alpha = 0.30f),
                        onClick = { selectedAlbumId = album.id }
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            if (coverPhoto != null) {
                                LocalPhotoThumbnail(
                                    filePath = coverPhoto.filePath,
                                    modifier = Modifier
                                        .size(64.dp)
                                        .clip(RoundedCornerShape(16.dp))
                                )
                            } else {
                                IconCircle(
                                    icon = if (album.isTimelapseAlbum) Icons.Outlined.AutoAwesomeMotion else Icons.Outlined.Folder,
                                    tint = accent,
                                    background = soft,
                                    size = 64.dp,
                                    iconSize = 28.dp
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    PastelBadge(
                                        text = "${albumPhotos.size} ${tr("Fotos", "photos")}",
                                        accentColor = accent,
                                        softBg = soft
                                    )
                                    if (album.isTimelapseAlbum) {
                                        PastelBadge(
                                            text = tr("Zeitraffer", "Time-Lapse"),
                                            accentColor = palette.peachDeep,
                                            softBg = palette.peachSoft
                                        )
                                    }
                                }
                                Spacer(Modifier.height(5.dp))
                                Text(album.title, style = MaterialTheme.typography.titleMedium, color = palette.inkPrimary)
                                if (album.description.isNotBlank()) {
                                    Text(album.description, style = MaterialTheme.typography.bodySmall, color = palette.inkSecondary, maxLines = 2)
                                }
                            }
                            if (!album.isTimelapseAlbum) {
                                IconButton(onClick = { onDeleteAlbum(album) }) {
                                    Icon(Icons.Outlined.DeleteOutline, contentDescription = "Delete", tint = palette.inkMuted)
                                }
                            }
                        }
                    }
                }
            }
        } else {
            // --- INSIDE SELECTED ALBUM ---
            val albumPhotos = state.babyPhotos.filter { it.albumId == selectedAlbum.id }
            val (accent, soft) = palette.accentPair(selectedAlbum.accentStyle)

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 4.dp, bottom = bottomPadding),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = { launchGuidedCameraFor(selectedAlbum) },
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = accent),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Outlined.CameraAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(5.dp))
                            Text(
                                text = if (selectedAlbum.isTimelapseAlbum) tr("Kopf-Kamera", "Face Cam") else tr("Foto machen", "Camera"),
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                        OutlinedButton(
                            onClick = {
                                galleryImportAlbum = selectedAlbum
                                galleryPickerLauncher.launch("image/*")
                            },
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, accent),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Outlined.PhotoLibrary, contentDescription = null, tint = accent, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(5.dp))
                            Text(tr("Galerie", "Gallery"), color = accent, maxLines = 1, softWrap = false)
                        }
                    }
                }

                if (selectedAlbum.isTimelapseAlbum && albumPhotos.size >= 2) {
                    item {
                        Button(
                            onClick = { showTimelapsePlayer = true },
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = palette.peach),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Outlined.Movie, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(tr("Zeitraffer-Video abspielen & als MP4 exportieren", "Play Time-Lapse & Export MP4"), maxLines = 1, softWrap = false)
                        }
                    }
                }

                if (albumPhotos.isEmpty()) {
                    item {
                        LuxuryCard(containerColor = soft.copy(alpha = if (palette.isDark) 0.3f else 0.55f)) {
                            Text(
                                text = tr(
                                    "Noch keine Fotos in diesem Katalog — tippe oben auf Kamera (mit Kopf-Ausrichtung!) oder importiere Fotos aus deiner Galerie.",
                                    "No photos in this album yet — tap Camera above (with head-alignment guide!) or import photos from your gallery."
                                ),
                                style = MaterialTheme.typography.bodyMedium,
                                color = palette.inkSecondary
                            )
                        }
                    }
                } else {
                    val rows = albumPhotos.chunked(2)
                    items(rows, key = { it.first().id }) { pair ->
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            pair.forEach { photo ->
                                LuxuryCard(
                                    modifier = Modifier.weight(1f),
                                    contentPadding = PaddingValues(8.dp),
                                    onClick = { viewingPhoto = photo }
                                ) {
                                    LocalPhotoThumbnail(
                                        filePath = photo.filePath,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .aspectRatio(0.85f)
                                            .clip(RoundedCornerShape(16.dp))
                                    )
                                    Spacer(Modifier.height(6.dp))
                                    Text(
                                        text = photo.ageLabelSnapshot.ifBlank { DateTimeUtils.formatDateTime(photo.takenAtMillis, lang).substringBefore(" ·") },
                                        style = MaterialTheme.typography.labelMedium,
                                        color = palette.inkPrimary,
                                        maxLines = 1
                                    )
                                    Text(
                                        text = DateTimeUtils.formatDateTime(photo.takenAtMillis, lang).substringBefore(" ·"),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = palette.inkMuted,
                                        maxLines = 1
                                    )
                                }
                            }
                            if (pair.size == 1) Spacer(Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }

    // --- CREATE CUSTOM ALBUM DIALOG ---
    if (showCreateAlbumDialog) {
        var title by remember { mutableStateOf("") }
        var desc by remember { mutableStateOf("") }
        var accent by remember { mutableStateOf("SAGE") }

        AlertDialog(
            onDismissRequest = { showCreateAlbumDialog = false },
            title = { Text(tr("Neuen Foto-Katalog anlegen", "Create Custom Photo Album"), style = MaterialTheme.typography.headlineSmall) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text(tr("Name (z. B. Urlaub, 1. Geburtstag, Baden)", "Name (e.g. Vacation, 1st Birthday, Bath)")) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = desc,
                        onValueChange = { desc = it },
                        label = { Text(tr("Beschreibung (optional)", "Description (optional)")) },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        listOf("SAGE" to palette.sage, "PEACH" to palette.peach, "LAVENDER" to palette.lavender, "OAT" to palette.oat).forEach { (k, col) ->
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(col)
                                    .clickable { accent = k },
                                contentAlignment = Alignment.Center
                            ) {
                                if (accent == k) {
                                    Box(Modifier.size(11.dp).clip(CircleShape).background(Color.White))
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (title.isNotBlank()) {
                            onCreateAlbum(title, desc, accent)
                            showCreateAlbumDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = palette.sage)
                ) { Text(tr("Anlegen", "Create")) }
            },
            dismissButton = {
                TextButton(onClick = { showCreateAlbumDialog = false }) { Text(tr("Abbrechen", "Cancel")) }
            }
        )
    }

    // --- FULL-SCREEN PHOTO VIEWER DIALOG ---
    viewingPhoto?.let { photo ->
        AlertDialog(
            onDismissRequest = { viewingPhoto = null },
            title = {
                Text(
                    text = photo.ageLabelSnapshot.ifBlank { tr("Erinnerungsfoto", "Memory Photo") },
                    style = MaterialTheme.typography.titleLarge
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    LocalPhotoThumbnail(
                        filePath = photo.filePath,
                        maxSide = 1080,
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(0.8f)
                            .clip(RoundedCornerShape(18.dp))
                    )
                    Text(
                        text = DateTimeUtils.formatDateTime(photo.takenAtMillis, lang),
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.inkSecondary
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { viewingPhoto = null }) { Text(tr("Schließen", "Close")) }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        onDeletePhoto(photo)
                        viewingPhoto = null
                    }
                ) { Text(tr("Löschen", "Delete"), color = palette.coralAlert) }
            }
        )
    }

    // --- LIVE CAMERAX CLOSE-UP HEAD-ALIGNMENT OVERLAY CAMERA ---
    val targetCamAlbum = cameraTargetAlbum
    val hasCamPerm = ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
    if (targetCamAlbum != null && hasCamPerm) {
        val lastGhostPhoto = timelapsePhotosAsc.lastOrNull()?.filePath
        GuidedHeadCameraDialog(
            isTimelapseMode = targetCamAlbum.isTimelapseAlbum,
            ghostPhotoPath = if (targetCamAlbum.isTimelapseAlbum) lastGhostPhoto else null,
            onPhotoCaptured = { savedFile ->
                onAddPhoto(targetCamAlbum.id, savedFile.absolutePath, "", targetCamAlbum.isTimelapseAlbum)
                cameraTargetAlbum = null
                Toast.makeText(
                    context,
                    if (lang == AppLanguage.DE) "Perfekt! Foto gespeichert" else "Saved! Looking adorable",
                    Toast.LENGTH_SHORT
                ).show()
            },
            onClose = { cameraTargetAlbum = null }
        )
    }

    // --- IN-APP TIME-LAPSE PLAYER + HD MP4 VIDEO EXPORTER ---
    if (showTimelapsePlayer && timelapsePhotosAsc.size >= 2) {
        TimelapsePlayerAndExportDialog(
            childName = state.activeChild?.name ?: "Baby",
            photosAsc = timelapsePhotosAsc,
            onClose = { showTimelapsePlayer = false }
        )
    }
}

@Composable
private fun LocalPhotoThumbnail(
    filePath: String,
    modifier: Modifier = Modifier,
    maxSide: Int = 520
) {
    val bmp by produceState<Bitmap?>(initialValue = null, key1 = filePath, key2 = maxSide) {
        value = withContext(Dispatchers.IO) {
            TimelapseVideoEncoder.decodeOrientedBitmap(filePath, maxSide = maxSide)
        }
    }
    val palette = LocalPastelPalette.current
    if (bmp != null) {
        Image(
            bitmap = bmp!!.asImageBitmap(),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = modifier
        )
    } else {
        Box(
            modifier = modifier.background(palette.linen),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Outlined.PhotoLibrary, contentDescription = null, tint = palette.inkMuted)
        }
    }
}

/**
 * Full-Screen Live CameraX Viewfinder with precision glowing Head & Eye-Line Alignment Silhouette
 * plus optional Previous-Day Ghost Overlay so daily close-up photos line up effortlessly!
 */
@Composable
private fun GuidedHeadCameraDialog(
    isTimelapseMode: Boolean,
    ghostPhotoPath: String?,
    onPhotoCaptured: (File) -> Unit,
    onClose: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val lang = LocalAppLanguage.current
    val scope = rememberCoroutineScope()

    var useFrontCamera by remember { mutableStateOf(false) }
    var showHeadGuide by remember { mutableStateOf(true) }
    var showGhostOverlay by remember { mutableStateOf(ghostPhotoPath != null) }
    var isCapturing by remember { mutableStateOf(false) }
    var imageCapture by remember { mutableStateOf<ImageCapture?>(null) }

    val previewView = remember { PreviewView(context) }

    LaunchedEffect(useFrontCamera) {
        val future = ProcessCameraProvider.getInstance(context)
        future.addListener({
            runCatching {
                val provider = future.get()
                val preview = Preview.Builder().build().also {
                    it.surfaceProvider = previewView.surfaceProvider
                }
                val capture = ImageCapture.Builder()
                    .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
                    .build()
                val selector = if (useFrontCamera) CameraSelector.DEFAULT_FRONT_CAMERA else CameraSelector.DEFAULT_BACK_CAMERA
                provider.unbindAll()
                provider.bindToLifecycle(lifecycleOwner, selector, preview, capture)
                imageCapture = capture
            }
        }, ContextCompat.getMainExecutor(context))
    }

    DisposableEffect(Unit) {
        onDispose {
            runCatching { ProcessCameraProvider.getInstance(context).get().unbindAll() }
        }
    }

    Dialog(
        onDismissRequest = onClose,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(modifier = Modifier.fillMaxSize().background(Color.Black)) {
            AndroidView(
                factory = { previewView },
                modifier = Modifier.fillMaxSize()
            )

            // Optional semi-transparent Ghost Overlay of the previous day's baby face!
            if (showGhostOverlay && ghostPhotoPath != null) {
                LocalPhotoThumbnail(
                    filePath = ghostPhotoPath,
                    maxSide = 720,
                    modifier = Modifier
                        .fillMaxSize()
                        .alpha(0.28f)
                )
            }

            // Glowing Head & Eye-Line Alignment Silhouette Overlay
            if (showHeadGuide) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val cx = size.width / 2f
                    val cy = size.height * 0.44f
                    val ovalW = size.width * 0.62f
                    val ovalH = ovalW * 1.24f
                    val topLeft = Offset(cx - ovalW / 2f, cy - ovalH / 2f)

                    // Outer soft dark vignette hint via hairline guide
                    drawOval(
                        color = Color(0xFFFAF6F0).copy(alpha = 0.88f),
                        topLeft = topLeft,
                        size = Size(ovalW, ovalH),
                        style = Stroke(
                            width = 3.dp.toPx(),
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(18f, 12f), 0f)
                        )
                    )
                    // Eye-level horizontal alignment guide
                    val eyeY = cy - ovalH * 0.06f
                    drawLine(
                        color = Color(0xFFDC8B6B).copy(alpha = 0.90f),
                        start = Offset(cx - ovalW * 0.34f, eyeY),
                        end = Offset(cx + ovalW * 0.34f, eyeY),
                        strokeWidth = 2.dp.toPx()
                    )
                    // Subtle eye target circles
                    drawCircle(
                        color = Color(0xFFDC8B6B).copy(alpha = 0.85f),
                        radius = 12.dp.toPx(),
                        center = Offset(cx - ovalW * 0.17f, eyeY),
                        style = Stroke(2.dp.toPx())
                    )
                    drawCircle(
                        color = Color(0xFFDC8B6B).copy(alpha = 0.85f),
                        radius = 12.dp.toPx(),
                        center = Offset(cx + ovalW * 0.17f, eyeY),
                        style = Stroke(2.dp.toPx())
                    )
                    // Center nose/chin vertical line
                    drawLine(
                        color = Color.White.copy(alpha = 0.45f),
                        start = Offset(cx, cy - ovalH * 0.42f),
                        end = Offset(cx, cy + ovalH * 0.42f),
                        strokeWidth = 1.5.dp.toPx()
                    )
                }
            }

            // Top Instruction Banner + Close
            Column(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = CircleShape,
                        color = Color.Black.copy(alpha = 0.55f),
                        modifier = Modifier.clickable(onClick = onClose)
                    ) {
                        Icon(Icons.Outlined.Close, contentDescription = "Close", tint = Color.White, modifier = Modifier.padding(10.dp))
                    }
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color.Black.copy(alpha = 0.55f)
                    ) {
                        Text(
                            text = if (isTimelapseMode) {
                                tr("Kopf ins Oval · Augen auf die Linie", "Align head in oval · Eyes on line")
                            } else tr("Erinnerungsfoto aufnehmen", "Take memory photo"),
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                        )
                    }
                    Surface(
                        shape = CircleShape,
                        color = Color.Black.copy(alpha = 0.55f),
                        modifier = Modifier.clickable { useFrontCamera = !useFrontCamera }
                    ) {
                        Icon(Icons.Outlined.Cameraswitch, contentDescription = "Switch", tint = Color.White, modifier = Modifier.padding(10.dp))
                    }
                }
            }

            // Bottom Controls (Guide toggle, Shutter, Ghost toggle)
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(bottom = 26.dp, start = 24.dp, end = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (showHeadGuide) Color(0xFFDC8B6B) else Color.Black.copy(alpha = 0.55f),
                        modifier = Modifier.clip(RoundedCornerShape(50)).clickable { showHeadGuide = !showHeadGuide }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(Icons.Outlined.FaceRetouchingNatural, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                            Text(tr("Kopf-Rahmen", "Head Guide"), style = MaterialTheme.typography.labelMedium, color = Color.White, maxLines = 1, softWrap = false)
                        }
                    }
                    if (ghostPhotoPath != null) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (showGhostOverlay) Color(0xFF8A7ABA) else Color.Black.copy(alpha = 0.55f),
                            modifier = Modifier.clip(RoundedCornerShape(50)).clickable { showGhostOverlay = !showGhostOverlay }
                        ) {
                            Text(
                                text = tr("Vortages-Schatten", "Ghost Overlay"),
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White,
                                maxLines = 1,
                                softWrap = false,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                            )
                        }
                    }
                }

                // Shutter Button
                Surface(
                    modifier = Modifier
                        .size(76.dp)
                        .clip(CircleShape)
                        .clickable(enabled = !isCapturing) {
                            val cap = imageCapture ?: return@clickable
                            isCapturing = true
                            val tmpFile = File(context.cacheDir, "capture_${System.currentTimeMillis()}.jpg")
                            val outOpts = ImageCapture.OutputFileOptions.Builder(tmpFile).build()
                            cap.takePicture(
                                outOpts,
                                ContextCompat.getMainExecutor(context),
                                object : ImageCapture.OnImageSavedCallback {
                                    override fun onImageSaved(outputFileResults: ImageCapture.OutputFileResults) {
                                        scope.launch {
                                            val saved = withContext(Dispatchers.IO) {
                                                val dir = File(context.filesDir, "baby_photos").apply { mkdirs() }
                                                val dst = File(dir, "baby_${System.currentTimeMillis()}.jpg")
                                                val bmp = TimelapseVideoEncoder.decodeOrientedBitmap(tmpFile.absolutePath, maxSide = 1440)
                                                tmpFile.delete()
                                                if (bmp != null) {
                                                    dst.outputStream().use { bmp.compress(Bitmap.CompressFormat.JPEG, 90, it) }
                                                    bmp.recycle()
                                                    dst
                                                } else null
                                            }
                                            isCapturing = false
                                            if (saved != null) onPhotoCaptured(saved)
                                        }
                                    }

                                    override fun onError(exception: ImageCaptureException) {
                                        isCapturing = false
                                        Toast.makeText(
                                            context,
                                            if (lang == AppLanguage.DE) "Aufnahme fehlgeschlagen" else "Capture failed",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    }
                                }
                            )
                        },
                    shape = CircleShape,
                    color = Color.White,
                    border = BorderStroke(4.dp, Color(0xFFDC8B6B))
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Box(
                            modifier = Modifier
                                .size(58.dp)
                                .clip(CircleShape)
                                .background(if (isCapturing) Color.Gray else Color.White)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TimelapsePlayerAndExportDialog(
    childName: String,
    photosAsc: List<BabyPhotoEntity>,
    onClose: () -> Unit
) {
    val palette = LocalPastelPalette.current
    val lang = LocalAppLanguage.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var isPlaying by remember { mutableStateOf(true) }
    var currentIndex by remember { mutableIntStateOf(0) }
    var secondsPerFrame by remember { mutableFloatStateOf(0.40f) }
    var showOverlay by remember { mutableStateOf(true) }
    var isExporting by remember { mutableStateOf(false) }
    var exportProgress by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(isPlaying, secondsPerFrame, photosAsc.size) {
        while (isPlaying && photosAsc.isNotEmpty()) {
            delay((secondsPerFrame * 1000L).toLong().coerceAtLeast(150L))
            currentIndex = (currentIndex + 1) % photosAsc.size
        }
    }

    val activePhoto = photosAsc[currentIndex.coerceIn(0, photosAsc.lastIndex)]

    AlertDialog(
        onDismissRequest = { if (!isExporting) onClose() },
        title = {
            Text(
                text = tr("Wachstums-Zeitraffer · $childName", "Growth Time-Lapse · $childName"),
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(0.82f)
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color.Black)
                ) {
                    LocalPhotoThumbnail(
                        filePath = activePhoto.filePath,
                        maxSide = 720,
                        modifier = Modifier.fillMaxSize()
                    )
                    if (showOverlay) {
                        Surface(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(10.dp),
                            shape = RoundedCornerShape(14.dp),
                            color = Color.Black.copy(alpha = 0.65f)
                        ) {
                            Column(Modifier.padding(horizontal = 10.dp, vertical = 6.dp)) {
                                Text(
                                    text = "${tr("Foto", "Photo")} ${currentIndex + 1}/${photosAsc.size} · ${activePhoto.ageLabelSnapshot}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = Color.White
                                )
                                Text(
                                    text = DateTimeUtils.formatDateTime(activePhoto.takenAtMillis, lang).substringBefore(" ·"),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White.copy(alpha = 0.8f)
                                )
                            }
                        }
                    }
                }

                // Scrubber + Play/Pause
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    IconButton(onClick = { isPlaying = !isPlaying }) {
                        Icon(
                            imageVector = if (isPlaying) Icons.Outlined.Pause else Icons.Outlined.PlayArrow,
                            contentDescription = null,
                            tint = palette.peachDeep
                        )
                    }
                    Slider(
                        value = currentIndex.toFloat(),
                        onValueChange = {
                            isPlaying = false
                            currentIndex = it.toInt().coerceIn(0, photosAsc.lastIndex)
                        },
                        valueRange = 0f..(photosAsc.lastIndex.coerceAtLeast(1).toFloat()),
                        colors = SliderDefaults.colors(thumbColor = palette.peach, activeTrackColor = palette.peach),
                        modifier = Modifier.weight(1f)
                    )
                }

                // Speed Selector
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf(0.20f to tr("Schnell", "Fast"), 0.40f to tr("Normal", "Normal"), 0.70f to tr("Langsam", "Slow")).forEach { (sec, lbl) ->
                        FilterChip(
                            selected = kotlin.math.abs(secondsPerFrame - sec) < 0.05f,
                            onClick = { secondsPerFrame = sec },
                            label = { Text(lbl, maxLines = 1, softWrap = false) }
                        )
                    }
                    FilterChip(
                        selected = showOverlay,
                        onClick = { showOverlay = !showOverlay },
                        label = { Text(tr("Datum", "Date"), maxLines = 1, softWrap = false) }
                    )
                }

                if (isExporting) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = tr("Rendere HD-MP4-Video offline… ${(exportProgress * 100).toInt()} %", "Encoding HD MP4 offline… ${(exportProgress * 100).toInt()}%"),
                            style = MaterialTheme.typography.labelMedium,
                            color = palette.peachDeep
                        )
                        LinearProgressIndicator(
                            progress = { exportProgress },
                            modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(50)),
                            color = palette.peach
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                enabled = !isExporting,
                onClick = {
                    isPlaying = false
                    isExporting = true
                    exportProgress = 0.05f
                    scope.launch {
                        val res = TimelapseVideoEncoder.exportTimelapseMp4(
                            context = context,
                            childName = childName,
                            photosAsc = photosAsc,
                            secondsPerPhoto = secondsPerFrame,
                            showDateOverlay = showOverlay,
                            lang = lang,
                            onProgress = { exportProgress = it }
                        )
                        isExporting = false
                        res.onSuccess { mp4 ->
                            TimelapseVideoEncoder.shareMp4(context, mp4, childName, lang)
                        }.onFailure {
                            Toast.makeText(
                                context,
                                if (lang == AppLanguage.DE) "MP4-Export fehlgeschlagen" else "MP4 export failed",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = palette.peach)
            ) {
                Icon(Icons.Outlined.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(5.dp))
                Text(tr("Als MP4 teilen", "Export MP4"), maxLines = 1, softWrap = false)
            }
        },
        dismissButton = {
            TextButton(enabled = !isExporting, onClick = onClose) {
                Text(tr("Schließen", "Close"))
            }
        }
    )
}
