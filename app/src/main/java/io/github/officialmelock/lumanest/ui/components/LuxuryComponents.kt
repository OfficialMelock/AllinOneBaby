/*
 * LumaNest — All-in-One Offline Baby Companion
 * Copyright (c) Official Melock (https://officialmelock.github.io/)
 */
package io.github.officialmelock.lumanest.ui.components

import android.graphics.Bitmap
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Coffee
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material.icons.outlined.Stop
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.officialmelock.lumanest.audio.SoundPlaybackState
import io.github.officialmelock.lumanest.audio.StoryPlaybackUiState
import io.github.officialmelock.lumanest.core.AppLanguage
import io.github.officialmelock.lumanest.BuildConfig
import io.github.officialmelock.lumanest.core.BrandIdentity
import io.github.officialmelock.lumanest.core.ChildPhotoStore
import io.github.officialmelock.lumanest.core.LocalAppLanguage
import io.github.officialmelock.lumanest.core.SecurityUtils
import io.github.officialmelock.lumanest.core.tr
import io.github.officialmelock.lumanest.ui.theme.LocalPastelPalette
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.PI
import kotlin.math.sin

/**
 * Circular child avatar that renders the locally stored profile photo when available,
 * or falls back seamlessly to a warm pastel initial monogram.
 */
@Composable
fun ChildAvatar(
    name: String,
    photoPath: String,
    accentColor: Color,
    size: Dp = 56.dp,
    modifier: Modifier = Modifier,
    ringWidth: Dp = 2.dp,
    initialStyle: TextStyle = MaterialTheme.typography.headlineMedium
) {
    val bitmap by produceState<Bitmap?>(initialValue = null, key1 = photoPath) {
        value = if (photoPath.isBlank()) {
            null
        } else {
            withContext(Dispatchers.IO) {
                ChildPhotoStore.loadAvatarBitmap(photoPath, maxSide = 512)
            }
        }
    }

    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(accentColor)
            .then(
                if (bitmap != null && ringWidth > 0.dp) {
                    Modifier.border(ringWidth, accentColor.copy(alpha = 0.75f), CircleShape)
                } else Modifier
            ),
        contentAlignment = Alignment.Center
    ) {
        val loaded = bitmap
        if (loaded != null) {
            Image(
                bitmap = loaded.asImageBitmap(),
                contentDescription = name,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape)
            )
        } else {
            Text(
                text = name.trim().take(1).uppercase().ifBlank { "B" },
                style = initialStyle,
                color = Color.White
            )
        }
    }
}

@Composable
fun LuxuryCard(
    modifier: Modifier = Modifier,
    containerColor: Color? = null,
    borderColor: Color? = null,
    cornerRadius: Dp = 24.dp,
    contentPadding: PaddingValues = PaddingValues(18.dp),
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val palette = LocalPastelPalette.current
    val shape = RoundedCornerShape(cornerRadius)
    val bg = containerColor ?: palette.card
    val stroke = borderColor ?: palette.hairline

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        shape = shape,
        color = bg,
        border = BorderStroke(1.dp, stroke),
        shadowElevation = if (palette.isDark || bg.alpha < 0.99f) 0.dp else 1.5.dp
    ) {
        Column(modifier = Modifier.padding(contentPadding), content = content)
    }
}

@Composable
fun PastelBadge(
    text: String,
    accentColor: Color,
    softBg: Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(softBg)
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            color = accentColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun SectionHeader(
    title: String,
    subtitle: String? = null,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val palette = LocalPastelPalette.current
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = palette.inkPrimary
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.inkSecondary
                )
            }
        }
        if (actionLabel != null && onAction != null) {
            TextButton(onClick = onAction) {
                Text(
                    text = actionLabel,
                    style = MaterialTheme.typography.labelLarge,
                    color = palette.sage
                )
            }
        }
    }
}

@Composable
fun IconCircle(
    icon: ImageVector,
    tint: Color,
    background: Color,
    size: Dp = 44.dp,
    iconSize: Dp = 22.dp
) {
    Box(
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .background(background),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(iconSize)
        )
    }
}

/**
 * Unobtrusive, Play-Store-compliant Ko-fi support strip (warm peach pastel luxury).
 */
@Composable
fun KofiSupportStrip(
    modifier: Modifier = Modifier,
    compact: Boolean = false
) {
    if (!BuildConfig.ENABLE_EXTERNAL_DONATIONS) return
    val palette = LocalPastelPalette.current
    val context = LocalContext.current

    LuxuryCard(
        modifier = modifier,
        containerColor = palette.peachSoft.copy(alpha = if (palette.isDark) 0.55f else 0.72f),
        borderColor = palette.peach.copy(alpha = 0.35f),
        cornerRadius = 22.dp,
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = if (compact) 12.dp else 14.dp),
        onClick = { BrandIdentity.openExternalUrl(context, BrandIdentity.KOFI_URL) }
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            IconCircle(
                icon = Icons.Outlined.Coffee,
                tint = palette.peachDeep,
                background = palette.card,
                size = 40.dp,
                iconSize = 20.dp
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = tr("Gefällt dir AllinOneBaby?", "Enjoying AllinOneBaby?"),
                    style = MaterialTheme.typography.titleSmall,
                    color = palette.inkPrimary
                )
                Text(
                    text = tr(
                        "100 % kostenlos & offline · Freiwillig unterstützen auf Ko-fi",
                        "100% free & offline · Voluntarily support on Ko-fi"
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.inkSecondary
                )
            }
            PastelBadge(
                text = "Ko-fi",
                accentColor = palette.card,
                softBg = palette.peach
            )
        }
    }
}

/**
 * Gentle, permanently dismissible Ko-fi appreciation dialog shown only after extended happy use.
 */
@Composable
fun GentleKofiSupportDialog(
    onOpenKofi: () -> Unit,
    onLater: () -> Unit,
    onDismissForever: () -> Unit
) {
    val palette = LocalPastelPalette.current
    androidx.compose.material3.AlertDialog(
        onDismissRequest = onLater,
        containerColor = palette.card,
        shape = RoundedCornerShape(28.dp),
        icon = {
            IconCircle(
                icon = Icons.Outlined.Coffee,
                tint = palette.peachDeep,
                background = palette.peachSoft,
                size = 52.dp,
                iconSize = 26.dp
            )
        },
        title = {
            Text(
                text = tr("Danke, dass du AllinOneBaby nutzt", "Thank you for using AllinOneBaby"),
                style = MaterialTheme.typography.headlineSmall,
                color = palette.inkPrimary,
                textAlign = TextAlign.Center
            )
        },
        text = {
            Text(
                text = tr(
                    "AllinOneBaby von ${BrandIdentity.OWNER_NAME} bleibt für immer 100 % offline, werbefrei und vollständig kostenlos. Wenn dir die App den Baby-Alltag erleichtert, kannst du das Projekt ganz freiwillig mit einem Kaffee auf Ko-fi unterstützen.",
                    "AllinOneBaby by ${BrandIdentity.OWNER_NAME} stays 100% offline, ad-free, and completely free forever. If it helps your family's daily routine, you can voluntarily buy a coffee on Ko-fi."
                ),
                style = MaterialTheme.typography.bodyMedium,
                color = palette.inkSecondary,
                textAlign = TextAlign.Center
            )
        },
        confirmButton = {
            Button(
                onClick = onOpenKofi,
                colors = ButtonDefaults.buttonColors(containerColor = palette.peach)
            ) {
                Text(tr("Auf Ko-fi unterstützen", "Support on Ko-fi"))
            }
        },
        dismissButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                TextButton(onClick = onDismissForever) {
                    Text(tr("Nicht mehr zeigen", "Don't show again"), color = palette.inkMuted)
                }
                TextButton(onClick = onLater) {
                    Text(tr("Später", "Later"), color = palette.inkSecondary)
                }
            }
        }
    )
}

/**
 * Hard-baked Official Melock copyright footer displayed cleanly across screens.
 */
@Composable
fun OfficialMelockFooter(modifier: Modifier = Modifier) {
    val palette = LocalPastelPalette.current
    val lang = LocalAppLanguage.current
    val context = LocalContext.current

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = Icons.Outlined.VerifiedUser,
                contentDescription = null,
                tint = palette.sage,
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = BrandIdentity.copyrightFooter(lang),
                style = MaterialTheme.typography.labelMedium,
                color = palette.inkMuted
            )
        }
        Text(
            text = "officialmelock.github.io",
            style = MaterialTheme.typography.labelSmall,
            color = palette.sage,
            modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .clickable { BrandIdentity.openExternalUrl(context, BrandIdentity.GITHUB_URL) }
                .padding(horizontal = 8.dp, vertical = 2.dp)
        )
    }
}

/**
 * Floating live mini-player shown seamlessly whenever HQ lullabies, sleep sounds,
 * or 30-minute studio audiobooks are playing in the background.
 */
@Composable
fun ActiveSoundMiniBar(
    soundState: SoundPlaybackState,
    storyState: StoryPlaybackUiState,
    onOpenSoundPlayer: () -> Unit,
    onOpenAudiobooks: () -> Unit,
    onStopSound: () -> Unit,
    onPauseAudiobook: () -> Unit,
    modifier: Modifier = Modifier
) {
    val playingSound = soundState.isPlaying
    val playingStory = storyState.isPlayingAudiobook && storyState.activeAudiobook != null
    if (!playingSound && !playingStory) return

    val palette = LocalPastelPalette.current
    val lang = LocalAppLanguage.current
    val isBook = playingStory && !playingSound
    val barColor = if (isBook) palette.lavenderDeep else palette.sageDeep
    val title = if (isBook) {
        storyState.activeAudiobook!!.title.get(lang)
    } else {
        if (lang == AppLanguage.DE) soundState.activeTrackTitleDe else soundState.activeTrackTitleEn
    }
    val sub = if (isBook) {
        tr("Studio-Hörbuch läuft", "Studio audiobook playing")
    } else {
        tr("HQ Audio läuft", "HQ audio playing")
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp)
            .clip(RoundedCornerShape(20.dp))
            .clickable { if (isBook) onOpenAudiobooks() else onOpenSoundPlayer() },
        shape = RoundedCornerShape(20.dp),
        color = barColor,
        shadowElevation = 4.dp
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = Icons.Outlined.MusicNote,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(18.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = sub,
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.78f)
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelLarge,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            AnimatedSoundBars(
                isPlaying = true,
                barColor = Color.White.copy(alpha = 0.9f),
                modifier = Modifier
                    .width(26.dp)
                    .height(18.dp)
            )
            IconButton(
                onClick = { if (isBook) onPauseAudiobook() else onStopSound() },
                modifier = Modifier.size(32.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.Stop,
                    contentDescription = "Stop",
                    tint = Color.White
                )
            }
        }
    }
}

@Composable
fun AnimatedSoundBars(
    isPlaying: Boolean,
    barColor: Color,
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "soundBars")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(1300, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "barPhase"
    )

    Canvas(modifier = modifier) {
        val barCount = 5
        val spacing = size.width / (barCount + 1)
        for (i in 0 until barCount) {
            val hFrac = if (isPlaying) {
                0.28f + 0.65f * ((sin(phase + i * 1.15f) + 1f) * 0.5f)
            } else {
                0.22f
            }
            val barH = size.height * hFrac
            val x = spacing * (i + 1)
            val top = (size.height - barH) / 2f
            drawLine(
                color = barColor,
                start = Offset(x, top),
                end = Offset(x, top + barH),
                strokeWidth = 3.dp.toPx(),
                cap = StrokeCap.Round
            )
        }
    }
}

/**
 * Full-screen offline 4-digit PIN privacy lock gate.
 */
@Composable
fun PinLockGateScreen(
    expectedHash: String,
    onUnlocked: () -> Unit
) {
    val palette = LocalPastelPalette.current
    var entered by remember { mutableStateOf("") }
    var wrongAttempt by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(palette.background, palette.sageSoft.copy(alpha = 0.35f), palette.background)
                )
            )
            .padding(28.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            IconCircle(
                icon = Icons.Outlined.Lock,
                tint = palette.sageDeep,
                background = palette.sageSoft,
                size = 64.dp,
                iconSize = 30.dp
            )
            Text(
                text = BrandIdentity.APP_NAME,
                style = MaterialTheme.typography.headlineMedium,
                color = palette.inkPrimary
            )
            Text(
                text = if (wrongAttempt) tr("Falscher PIN — bitte erneut versuchen", "Incorrect PIN — try again")
                else tr("Gib deinen 4-stelligen Schutz-PIN ein", "Enter your 4-digit privacy PIN"),
                style = MaterialTheme.typography.bodyMedium,
                color = if (wrongAttempt) palette.coralAlert else palette.inkSecondary
            )

            // 4 PIN dots
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                repeat(4) { idx ->
                    val filled = idx < entered.length
                    Box(
                        modifier = Modifier
                            .size(16.dp)
                            .clip(CircleShape)
                            .background(if (filled) palette.sage else Color.Transparent)
                            .border(1.5.dp, if (filled) palette.sage else palette.inkMuted, CircleShape)
                    )
                }
            }

            Spacer(Modifier.height(8.dp))

            val rows = listOf(
                listOf("1", "2", "3"),
                listOf("4", "5", "6"),
                listOf("7", "8", "9"),
                listOf("C", "0", "⌫")
            )
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                rows.forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(18.dp)) {
                        row.forEach { key ->
                            Surface(
                                modifier = Modifier
                                    .size(68.dp)
                                    .clip(CircleShape)
                                    .clickable {
                                        wrongAttempt = false
                                        when (key) {
                                            "C" -> entered = ""
                                            "⌫" -> if (entered.isNotEmpty()) entered = entered.dropLast(1)
                                            else -> if (entered.length < 4) {
                                                entered += key
                                                if (entered.length == 4) {
                                                    if (SecurityUtils.verifyPin(entered, expectedHash)) {
                                                        onUnlocked()
                                                    } else {
                                                        wrongAttempt = true
                                                        entered = ""
                                                    }
                                                }
                                            }
                                        }
                                    },
                                shape = CircleShape,
                                color = palette.card,
                                border = BorderStroke(1.dp, palette.hairline)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = key,
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.Medium,
                                        color = palette.inkPrimary
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(12.dp))
            Text(
                text = BrandIdentity.COPYRIGHT_SHORT,
                style = MaterialTheme.typography.labelMedium,
                color = palette.inkMuted
            )
        }
    }
}
