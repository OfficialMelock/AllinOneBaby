/*
 * LumaNest — All-in-One Offline Baby Companion
 * Copyright (c) Official Melock (https://officialmelock.github.io/)
 */
package io.github.officialmelock.lumanest.ui.screens

import android.app.Activity
import android.view.WindowManager
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.gestures.detectVerticalDragGestures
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.LockOpen
import androidx.compose.material.icons.outlined.Waves
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import io.github.officialmelock.lumanest.core.DateTimeUtils
import io.github.officialmelock.lumanest.core.tr
import kotlinx.coroutines.delay

private data class LampColorPreset(
    val nameDe: String,
    val nameEn: String,
    val coreColor: Color,
    val glowColor: Color
)

private val LampPresets = listOf(
    LampColorPreset("Still-Rot", "Nursing Red", Color(0xFFB3261E), Color(0xFF4A0C08)),
    LampColorPreset("Bernstein", "Warm Amber", Color(0xFFD97724), Color(0xFF4D2306)),
    LampColorPreset("Kerzenlicht", "Candle Peach", Color(0xFFE3936B), Color(0xFF4A2516)),
    LampColorPreset("Mond-Lavendel", "Moon Lavender", Color(0xFF8B79B8), Color(0xFF261E3D))
)

/**
 * Full-screen Melatonin-Friendly Nightlight & Nursing Lamp.
 * Features vertical swipe dimming, gentle breathing glow animation, wake-lock, and touch-lock!
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun FullscreenNightlightOverlay(
    onClose: () -> Unit
) {
    val context = LocalContext.current
    val activity = context as? Activity

    var selectedPresetIdx by remember { mutableIntStateOf(0) }
    var brightness by remember { mutableFloatStateOf(0.45f) } // 0.08..1.0
    var breathingPulse by remember { mutableStateOf(true) }
    var touchLocked by remember { mutableStateOf(false) }
    var clockText by remember { mutableStateOf(DateTimeUtils.formatTime(System.currentTimeMillis())) }

    LaunchedEffect(Unit) {
        while (true) {
            clockText = DateTimeUtils.formatTime(System.currentTimeMillis())
            delay(15_000L)
        }
    }

    // Keep screen gently awake & regulate window brightness cleanly while nightlight is open
    DisposableEffect(activity) {
        val window = activity?.window
        val originalBrightness = window?.attributes?.screenBrightness ?: WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE
        window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        onDispose {
            window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            window?.attributes = window?.attributes?.apply {
                screenBrightness = originalBrightness
            }
        }
    }

    LaunchedEffect(brightness, activity) {
        activity?.window?.let { win ->
            win.attributes = win.attributes.apply {
                screenBrightness = brightness.coerceIn(0.05f, 1.0f)
            }
        }
    }

    val preset = LampPresets[selectedPresetIdx]
    val inf = rememberInfiniteTransition(label = "nightlightPulse")
    val pulse by inf.animateFloat(
        initialValue = 0.88f,
        targetValue = 1.06f,
        animationSpec = infiniteRepeatable(
            animation = tween(3800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "lampPulse"
    )
    val effectivePulse = if (breathingPulse) pulse else 1f

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0A0605))
            .pointerInput(touchLocked) {
                if (!touchLocked) {
                    detectVerticalDragGestures { _, dragAmount ->
                        brightness = (brightness - dragAmount / 900f).coerceIn(0.06f, 1f)
                    }
                }
            }
    ) {
        // Warm organic breathing radial glow
        Canvas(modifier = Modifier.fillMaxSize()) {
            val radius = (size.maxDimension * 0.62f) * (0.55f + 0.45f * brightness) * effectivePulse
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        preset.coreColor.copy(alpha = (0.35f + 0.65f * brightness).coerceIn(0.2f, 1f)),
                        preset.glowColor.copy(alpha = (0.28f + 0.55f * brightness).coerceIn(0.15f, 0.9f)),
                        Color.Transparent
                    ),
                    center = center,
                    radius = radius.coerceAtLeast(100f)
                ),
                radius = radius,
                center = center
            )
            // Soft warm crescent moon halo in center
            drawCircle(
                color = preset.coreColor.copy(alpha = 0.25f * brightness),
                radius = 74.dp.toPx() * effectivePulse,
                center = Offset(center.x, center.y - 30.dp.toPx())
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top controls row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color.Black.copy(alpha = 0.35f),
                    border = BorderStroke(1.dp, preset.coreColor.copy(alpha = 0.35f))
                ) {
                    Text(
                        text = "$clockText · ${(brightness * 100).toInt()}%",
                        style = MaterialTheme.typography.labelLarge,
                        color = Color.White.copy(alpha = 0.72f),
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Surface(
                        modifier = Modifier
                            .clip(CircleShape)
                            .combinedClickable(
                                onClick = { if (!touchLocked) touchLocked = true },
                                onLongClick = { touchLocked = !touchLocked }
                            ),
                        shape = CircleShape,
                        color = Color.Black.copy(alpha = 0.38f),
                        border = BorderStroke(1.dp, preset.coreColor.copy(alpha = 0.4f))
                    ) {
                        Box(modifier = Modifier.padding(10.dp)) {
                            Icon(
                                imageVector = if (touchLocked) Icons.Outlined.Lock else Icons.Outlined.LockOpen,
                                contentDescription = null,
                                tint = Color.White.copy(alpha = 0.8f),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    if (!touchLocked) {
                        Surface(
                            shape = CircleShape,
                            color = Color.Black.copy(alpha = 0.38f),
                            border = BorderStroke(1.dp, preset.coreColor.copy(alpha = 0.4f))
                        ) {
                            IconButton(onClick = onClose, modifier = Modifier.size(40.dp)) {
                                Icon(Icons.Outlined.Close, contentDescription = "Close", tint = Color.White.copy(alpha = 0.85f))
                            }
                        }
                    }
                }
            }

            // Center subtle hint
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = clockText,
                    style = MaterialTheme.typography.displaySmall,
                    fontWeight = FontWeight.Light,
                    color = Color.White.copy(alpha = (0.35f + 0.45f * brightness).coerceIn(0.3f, 0.82f))
                )
                Text(
                    text = if (touchLocked) tr("Gesperrt — Schloss lange drücken zum Entsperren", "Locked — long-press lock icon to unlock")
                    else tr("Hoch / runter wischen zum Dimmen", "Swipe up / down to dim gently"),
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.55f)
                )
            }

            // Bottom Lamp Color Presets & Breathing Toggle (hidden when touchLocked)
            if (!touchLocked) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        LampPresets.forEachIndexed { idx, p ->
                            val selected = idx == selectedPresetIdx
                            Surface(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .clickable { selectedPresetIdx = idx },
                                shape = RoundedCornerShape(50),
                                color = if (selected) p.coreColor.copy(alpha = 0.85f) else Color.Black.copy(alpha = 0.4f),
                                border = BorderStroke(1.dp, p.coreColor.copy(alpha = if (selected) 1f else 0.45f))
                            ) {
                                Text(
                                    text = tr(p.nameDe, p.nameEn),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color.White.copy(alpha = 0.9f),
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                )
                            }
                        }
                    }

                    Surface(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .clickable { breathingPulse = !breathingPulse },
                        shape = RoundedCornerShape(50),
                        color = Color.Black.copy(alpha = 0.35f),
                        border = BorderStroke(1.dp, preset.coreColor.copy(alpha = if (breathingPulse) 0.8f else 0.3f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Outlined.Waves, contentDescription = null, tint = Color.White.copy(alpha = 0.8f), modifier = Modifier.size(16.dp))
                            Text(
                                text = if (breathingPulse) tr("Sanftes Atmen: An", "Breathing glow: On") else tr("Sanftes Atmen: Aus", "Breathing glow: Off"),
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White.copy(alpha = 0.8f)
                            )
                        }
                    }
                }
            } else {
                Spacer(Modifier.height(16.dp))
            }
        }
    }
}
