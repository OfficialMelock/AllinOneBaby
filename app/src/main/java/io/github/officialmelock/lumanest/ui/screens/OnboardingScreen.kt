/*
 * LumaNest — All-in-One Offline Baby Companion
 * Copyright (c) Official Melock (https://officialmelock.github.io/)
 */
package io.github.officialmelock.lumanest.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.ChildCare
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.NightsStay
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import io.github.officialmelock.lumanest.core.AppLanguage
import io.github.officialmelock.lumanest.core.BrandIdentity
import io.github.officialmelock.lumanest.core.DateTimeUtils
import io.github.officialmelock.lumanest.core.LocalAppLanguage
import io.github.officialmelock.lumanest.core.tr
import io.github.officialmelock.lumanest.data.local.ChildEntity
import io.github.officialmelock.lumanest.ui.components.IconCircle
import io.github.officialmelock.lumanest.ui.components.LuxuryCard
import io.github.officialmelock.lumanest.ui.components.OfficialMelockFooter
import io.github.officialmelock.lumanest.ui.components.PastelBadge
import io.github.officialmelock.lumanest.ui.theme.LocalPastelPalette
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OnboardingScreen(
    onLanguageChange: (AppLanguage) -> Unit,
    onCreateChild: (ChildEntity) -> Unit
) {
    val palette = LocalPastelPalette.current
    val lang = LocalAppLanguage.current

    var name by remember { mutableStateOf("") }
    var birthEpochDay by remember { mutableLongStateOf(LocalDate.now().minusMonths(2).toEpochDay()) }
    var gender by remember { mutableStateOf("NEUTRAL") }
    var weightText by remember { mutableStateOf("3450") }
    var heightText by remember { mutableStateOf("51.0") }
    var accentStyle by remember { mutableStateOf("SAGE") }
    var showDatePicker by remember { mutableStateOf(false) }

    if (showDatePicker) {
        val initialMs = LocalDate.ofEpochDay(birthEpochDay)
            .atStartOfDay(ZoneOffset.UTC)
            .toInstant()
            .toEpochMilli()
        val pickerState = rememberDatePickerState(initialSelectedDateMillis = initialMs)
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    pickerState.selectedDateMillis?.let { ms ->
                        birthEpochDay = Instant.ofEpochMilli(ms).atZone(ZoneOffset.UTC).toLocalDate().toEpochDay()
                    }
                    showDatePicker = false
                }) { Text(tr("Übernehmen", "Confirm")) }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text(tr("Abbrechen", "Cancel")) }
            }
        ) {
            DatePicker(state = pickerState)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        palette.sageSoft.copy(alpha = 0.5f),
                        palette.background,
                        palette.peachSoft.copy(alpha = 0.35f)
                    )
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Language pill toggle top right
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                PastelBadge(
                    text = tr("100 % Offline & Privat", "100% Offline & Private"),
                    accentColor = palette.sageDeep,
                    softBg = palette.sageSoft
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    AppLanguage.entries.forEach { option ->
                        val selected = option == lang
                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .clickable { onLanguageChange(option) },
                            shape = RoundedCornerShape(50),
                            color = if (selected) palette.sage else palette.card,
                            border = BorderStroke(1.dp, if (selected) palette.sage else palette.hairline)
                        ) {
                            Text(
                                text = option.code.uppercase(),
                                style = MaterialTheme.typography.labelMedium,
                                color = if (selected) Color.White else palette.inkSecondary,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(4.dp))

            // Hero emblem
            Box(
                modifier = Modifier
                    .size(76.dp)
                    .clip(CircleShape)
                    .background(palette.card)
                    .padding(6.dp),
                contentAlignment = Alignment.Center
            ) {
                IconCircle(
                    icon = Icons.Outlined.NightsStay,
                    tint = palette.sageDeep,
                    background = palette.sageSoft,
                    size = 64.dp,
                    iconSize = 32.dp
                )
            }

            Text(
                text = BrandIdentity.APP_NAME,
                style = MaterialTheme.typography.displaySmall,
                color = palette.inkPrimary
            )
            Text(
                text = tr(
                    "Dein stilvoller All-in-One Baby-Begleiter — Gesundheit, Ernährung, U-Heft & Schlaf-Tools komplett lokal auf deinem Gerät.",
                    "Your ultra-clean all-in-one baby companion — health, feeding, checkups & soothing tools stored 100% privately on your device."
                ),
                style = MaterialTheme.typography.bodyMedium,
                color = palette.inkSecondary,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 8.dp)
            )

            // First Child Setup Card
            LuxuryCard {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    IconCircle(
                        icon = Icons.Outlined.ChildCare,
                        tint = palette.peachDeep,
                        background = palette.peachSoft,
                        size = 40.dp,
                        iconSize = 20.dp
                    )
                    Column {
                        Text(
                            text = tr("Erstes Kinderprofil anlegen", "Create your baby's profile"),
                            style = MaterialTheme.typography.titleLarge,
                            color = palette.inkPrimary
                        )
                        Text(
                            text = tr(
                                "Für automatische U-Untersuchungs- & Impfempfehlungen",
                                "Unlocks tailored U-checkup, vaccine & wake-window schedules"
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.inkSecondary
                        )
                    }
                }

                Spacer(Modifier.height(14.dp))

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text(tr("Name deines Kindes", "Baby's name")) },
                    placeholder = { Text(tr("z. B. Mia, Noah, Emilia …", "e.g. Mia, Noah, Emilia…")) },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(Modifier.height(12.dp))

                // Birthdate selector button
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { showDatePicker = true },
                    shape = RoundedCornerShape(16.dp),
                    color = palette.linen,
                    border = BorderStroke(1.dp, palette.hairline)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = tr("Geburtsdatum", "Date of birth"),
                                style = MaterialTheme.typography.labelMedium,
                                color = palette.inkSecondary
                            )
                            Text(
                                text = "${DateTimeUtils.formatDate(birthEpochDay, lang)}  ·  ${DateTimeUtils.formatBabyAge(birthEpochDay, lang)}",
                                style = MaterialTheme.typography.titleMedium,
                                color = palette.inkPrimary
                            )
                        }
                        Icon(
                            imageVector = Icons.Outlined.CalendarMonth,
                            contentDescription = null,
                            tint = palette.sage
                        )
                    }
                }

                Spacer(Modifier.height(12.dp))

                // Gender chips
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(
                        "GIRL" to tr("Mädchen", "Girl"),
                        "BOY" to tr("Junge", "Boy"),
                        "NEUTRAL" to tr("Neutral", "Neutral")
                    ).forEach { (key, label) ->
                        FilterChip(
                            selected = gender == key,
                            onClick = { gender = key },
                            label = { Text(label, maxLines = 1, softWrap = false) }
                        )
                    }
                }

                Spacer(Modifier.height(10.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = weightText,
                        onValueChange = { weightText = it.filter { c -> c.isDigit() } },
                        label = { Text(tr("Geburtsgewicht (g)", "Birth weight (g)")) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = heightText,
                        onValueChange = { heightText = it.filter { c -> c.isDigit() || c == '.' || c == ',' } },
                        label = { Text(tr("Größe (cm)", "Height (cm)")) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(Modifier.height(12.dp))

                // Accent theme dots for baby's avatar card
                Text(
                    text = tr("Pastell-Farbakzent", "Pastel accent"),
                    style = MaterialTheme.typography.labelMedium,
                    color = palette.inkSecondary
                )
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    listOf(
                        "SAGE" to palette.sage,
                        "PEACH" to palette.peach,
                        "LAVENDER" to palette.lavender,
                        "OAT" to palette.oat
                    ).forEach { (key, color) ->
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(color)
                                .clickable { accentStyle = key },
                            contentAlignment = Alignment.Center
                        ) {
                            if (accentStyle == key) {
                                Box(
                                    modifier = Modifier
                                        .size(12.dp)
                                        .clip(CircleShape)
                                        .background(Color.White)
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.height(18.dp))

                val defaultBabyName = tr("Mein Baby", "My Baby")
                Button(
                    onClick = {
                        val trimmed = name.trim().ifBlank { defaultBabyName }
                        val w = weightText.toIntOrNull()?.coerceIn(400, 7500) ?: 3400
                        val h = heightText.replace(',', '.').toFloatOrNull()?.coerceIn(25f, 70f) ?: 51.0f
                        onCreateChild(
                            ChildEntity(
                                name = trimmed,
                                birthDateEpochDay = birthEpochDay,
                                gender = gender,
                                birthWeightGrams = w,
                                birthHeightCm = h,
                                accentStyle = accentStyle
                            )
                        )
                    },
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = palette.sage),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                ) {
                    Text(
                        text = tr("AllinOneBaby starten", "Start AllinOneBaby"),
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White
                    )
                }
            }

            // Offline guarantee note
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(horizontal = 10.dp)
            ) {
                Icon(Icons.Outlined.Lock, contentDescription = null, tint = palette.sage, modifier = Modifier.size(16.dp))
                Text(
                    text = tr(
                        "Keine Cloud, kein Konto, keine Tracking-SDKs — null Internet-Berechtigung.",
                        "No cloud, no account, no tracking SDKs — zero internet permission."
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.inkSecondary
                )
            }

            OfficialMelockFooter()
        }
    }
}
