/*
 * LumaNest — All-in-One Offline Baby Companion
 * Copyright (c) Official Melock (https://officialmelock.github.io/)
 */
package io.github.officialmelock.lumanest.ui.screens

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.AddAPhoto
import androidx.compose.material.icons.outlined.Bookmark
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Upload
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.officialmelock.lumanest.BuildConfig
import io.github.officialmelock.lumanest.core.AppLanguage
import io.github.officialmelock.lumanest.core.BackupManager
import io.github.officialmelock.lumanest.core.BrandIdentity
import io.github.officialmelock.lumanest.core.ChildPhotoStore
import io.github.officialmelock.lumanest.core.DateTimeUtils
import io.github.officialmelock.lumanest.core.LocalAppLanguage
import io.github.officialmelock.lumanest.core.tr
import io.github.officialmelock.lumanest.data.knowledge.TipCategory
import io.github.officialmelock.lumanest.data.knowledge.TipsCatalog
import io.github.officialmelock.lumanest.data.local.ChildEntity
import io.github.officialmelock.lumanest.data.local.LumaNestDatabase
import io.github.officialmelock.lumanest.ui.LumaNestUiState
import io.github.officialmelock.lumanest.ui.components.ChildAvatar
import io.github.officialmelock.lumanest.ui.components.IconCircle
import io.github.officialmelock.lumanest.ui.components.KofiSupportStrip
import io.github.officialmelock.lumanest.ui.components.LuxuryCard
import io.github.officialmelock.lumanest.ui.components.OfficialMelockFooter
import io.github.officialmelock.lumanest.ui.components.PastelBadge
import io.github.officialmelock.lumanest.ui.components.SectionHeader
import io.github.officialmelock.lumanest.ui.theme.LocalPastelPalette
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

@Composable
fun TipsAndProfileScreen(
    state: LumaNestUiState,
    bottomPadding: Dp,
    db: LumaNestDatabase,
    onToggleTipBookmark: (String) -> Unit,
    onToggleCheckedEssential: (String) -> Unit,
    onSelectChild: (Long) -> Unit,
    onSaveChild: (ChildEntity) -> Unit,
    onLanguageChange: (AppLanguage) -> Unit,
    onDarkModeChange: (Boolean) -> Unit,
    onSetPin: (String) -> Unit
) {
    val palette = LocalPastelPalette.current
    var subTab by remember { mutableIntStateOf(0) } // 0 = Tips, 1 = Gear & Clothes, 2 = Profile & Settings

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.background)
    ) {
        Column(modifier = Modifier.padding(start = 18.dp, end = 18.dp, top = 12.dp, bottom = 6.dp)) {
            Text(
                text = when (subTab) {
                    0 -> tr("Tipps & Wissen", "Parent Tips & Guides")
                    1 -> tr("Kauf, Nahrung & Kleidung", "Gear, Food & Clothes")
                    else -> tr("Profil & Einstellungen", "Profile & Settings")
                },
                style = MaterialTheme.typography.headlineMedium,
                color = palette.inkPrimary
            )
            Text(
                text = tr("Offline-Handbuch, Erstausstattung, Saisons & Sicherheit", "Offline handbook, baby essentials, seasons & privacy"),
                style = MaterialTheme.typography.bodySmall,
                color = palette.inkSecondary
            )
        }

        // Clean 3-pill switcher (zero broken words!)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 6.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(palette.linen)
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            listOf(
                0 to tr("Tipps", "Tips"),
                1 to tr("Kauf & Mode", "Gear & Food"),
                2 to tr("Profil", "Profile")
            ).forEach { (idx, label) ->
                val selected = subTab == idx
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(16.dp))
                        .background(if (selected) palette.card else Color.Transparent)
                        .clickable { subTab = idx }
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelLarge,
                        color = if (selected) palette.inkPrimary else palette.inkSecondary,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
        }

        when (subTab) {
            0 -> TipsLibraryView(
                state = state,
                bottomPadding = bottomPadding,
                onToggleBookmark = onToggleTipBookmark
            )
            1 -> BabyEssentialsAndClothingGuide(
                checkedEssentialIds = state.prefs.checkedEssentialIds,
                bottomPadding = bottomPadding,
                onToggleEssential = onToggleCheckedEssential
            )
            else -> ProfileAndSettingsView(
                state = state,
                bottomPadding = bottomPadding,
                db = db,
                onSelectChild = onSelectChild,
                onSaveChild = onSaveChild,
                onLanguageChange = onLanguageChange,
                onDarkModeChange = onDarkModeChange,
                onSetPin = onSetPin
            )
        }
    }
}

@Composable
private fun TipsLibraryView(
    state: LumaNestUiState,
    bottomPadding: Dp,
    onToggleBookmark: (String) -> Unit
) {
    val palette = LocalPastelPalette.current
    val lang = LocalAppLanguage.current
    var search by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf<TipCategory?>(null) }
    var onlyBookmarks by remember { mutableStateOf(false) }
    var expandedTipId by remember { mutableStateOf<String?>(TipsCatalog.tips.first().id) }

    val filtered = remember(search, selectedCategory, onlyBookmarks, state.bookmarkedTipIds, lang) {
        TipsCatalog.tips.filter { tip ->
            val catOk = selectedCategory == null || tip.category == selectedCategory
            val favOk = !onlyBookmarks || state.bookmarkedTipIds.contains(tip.id)
            val q = search.trim()
            val qOk = q.isBlank() ||
                tip.title.get(lang).contains(q, ignoreCase = true) ||
                tip.body.get(lang).contains(q, ignoreCase = true) ||
                tip.shortHighlight.get(lang).contains(q, ignoreCase = true)
            catOk && favOk && qOk
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 8.dp, bottom = bottomPadding),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null, tint = palette.inkMuted) },
                placeholder = { Text(tr("Tipps durchsuchen (z. B. Baden, Fieber, Schlaf …)", "Search tips (e.g. bath, fever, sleep…)")) },
                singleLine = true,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth()
            )
        }

        item {
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                FilterChip(
                    selected = selectedCategory == null && !onlyBookmarks,
                    onClick = { selectedCategory = null; onlyBookmarks = false },
                    label = { Text(tr("Alle", "All")) }
                )
                FilterChip(
                    selected = onlyBookmarks,
                    onClick = { onlyBookmarks = !onlyBookmarks },
                    label = { Text(tr("Gemerkt", "Saved")) },
                    leadingIcon = { Icon(Icons.Outlined.Bookmark, contentDescription = null, modifier = Modifier.size(15.dp)) }
                )
                TipCategory.entries.forEach { cat ->
                    FilterChip(
                        selected = selectedCategory == cat,
                        onClick = { selectedCategory = if (selectedCategory == cat) null else cat },
                        label = { Text(cat.label.get(lang)) }
                    )
                }
            }
        }

        items(filtered, key = { it.id }) { tip ->
            val expanded = expandedTipId == tip.id
            val bookmarked = state.bookmarkedTipIds.contains(tip.id)
            val accentKey = when (tip.category) {
                TipCategory.BATH_CARE -> "SAGE"
                TipCategory.SLEEP -> "LAVENDER"
                TipCategory.FEEDING -> "OAT"
                TipCategory.HEALTH -> "PEACH"
                TipCategory.SOOTHING -> "LAVENDER"
                TipCategory.DEVELOPMENT -> "SAGE"
            }
            val (accent, soft) = palette.accentPair(accentKey)

            LuxuryCard(
                onClick = { expandedTipId = if (expanded) null else tip.id },
                borderColor = if (expanded) accent.copy(alpha = 0.45f) else palette.hairline
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    PastelBadge(text = tip.category.label.get(lang), accentColor = accent, softBg = soft)
                    IconButton(onClick = { onToggleBookmark(tip.id) }, modifier = Modifier.size(32.dp)) {
                        Icon(
                            imageVector = if (bookmarked) Icons.Outlined.Bookmark else Icons.Outlined.BookmarkBorder,
                            contentDescription = null,
                            tint = if (bookmarked) palette.peach else palette.inkMuted
                        )
                    }
                }
                Spacer(Modifier.height(6.dp))
                Text(text = tip.title.get(lang), style = MaterialTheme.typography.titleMedium, color = palette.inkPrimary)
                Spacer(Modifier.height(3.dp))
                Text(text = tip.shortHighlight.get(lang), style = MaterialTheme.typography.bodySmall, color = accent)

                if (expanded) {
                    Spacer(Modifier.height(10.dp))
                    Text(text = tip.body.get(lang), style = MaterialTheme.typography.bodyMedium, color = palette.inkPrimary)
                    Spacer(Modifier.height(10.dp))
                    Surface(shape = RoundedCornerShape(14.dp), color = soft) {
                        Text(
                            text = "★ ${tip.keyTakeaway.get(lang)}",
                            style = MaterialTheme.typography.labelLarge,
                            color = accent,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
            }
        }

        item {
            OfficialMelockFooter()
        }
    }
}

@Composable
private fun ProfileAndSettingsView(
    state: LumaNestUiState,
    bottomPadding: Dp,
    db: LumaNestDatabase,
    onSelectChild: (Long) -> Unit,
    onSaveChild: (ChildEntity) -> Unit,
    onLanguageChange: (AppLanguage) -> Unit,
    onDarkModeChange: (Boolean) -> Unit,
    onSetPin: (String) -> Unit
) {
    val palette = LocalPastelPalette.current
    val lang = LocalAppLanguage.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var editingChild by remember { mutableStateOf<ChildEntity?>(null) }
    var showPinDialog by remember { mutableStateOf(false) }

    val exportBackupLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val res = BackupManager.exportToUri(context, db, uri)
                Toast.makeText(
                    context,
                    if (res.isSuccess) {
                        if (lang == AppLanguage.DE) "Offline-Backup erfolgreich gespeichert" else "Offline backup exported successfully"
                    } else {
                        if (lang == AppLanguage.DE) "Backup fehlgeschlagen" else "Backup export failed"
                    },
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    val importBackupLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val res = BackupManager.importFromUri(context, db, uri)
                Toast.makeText(
                    context,
                    if (res.isSuccess) {
                        if (lang == AppLanguage.DE) "Backup erfolgreich wiederhergestellt" else "Backup restored successfully"
                    } else {
                        if (lang == AppLanguage.DE) "Ungültige Backup-Datei" else "Invalid backup file"
                    },
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 8.dp, bottom = bottomPadding),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Children Profiles Section
        item {
            SectionHeader(
                title = tr("Kinderprofile", "Baby Profiles"),
                actionLabel = tr("+ Kind", "+ Add Child"),
                onAction = {
                    editingChild = ChildEntity(
                        name = "",
                        birthDateEpochDay = LocalDate.now().minusMonths(1).toEpochDay()
                    )
                }
            )
        }

        items(state.children, key = { "ch_${it.id}" }) { child ->
            val active = child.id == state.activeChild?.id
            val (accent, soft) = palette.accentPair(child.accentStyle)
            LuxuryCard(
                containerColor = if (active) soft.copy(alpha = if (palette.isDark) 0.48f else 0.72f) else palette.card,
                borderColor = if (active) accent.copy(alpha = 0.5f) else palette.hairline,
                onClick = { onSelectChild(child.id) }
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ChildAvatar(
                        name = child.name,
                        photoPath = child.photoPath,
                        accentColor = accent,
                        size = 48.dp,
                        initialStyle = MaterialTheme.typography.titleLarge
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(child.name, style = MaterialTheme.typography.titleMedium, color = palette.inkPrimary)
                        Text(
                            text = "${DateTimeUtils.formatDate(child.birthDateEpochDay, lang)} · ${DateTimeUtils.formatBabyAge(child.birthDateEpochDay, lang)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.inkSecondary
                        )
                        if (child.allergies.isNotBlank()) {
                            Text(
                                text = "${tr("Allergien", "Allergies")}: ${child.allergies}",
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.coralAlert
                            )
                        }
                    }
                    IconButton(onClick = { editingChild = child }) {
                        Icon(Icons.Outlined.Edit, contentDescription = "Edit", tint = palette.inkSecondary)
                    }
                }
            }
        }

        // 2. Language & Theme Card
        item {
            LuxuryCard {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    IconCircle(icon = Icons.Outlined.Language, tint = palette.sageDeep, background = palette.sageSoft, size = 38.dp)
                    Text(tr("Sprache / Language", "Language / Sprache"), style = MaterialTheme.typography.titleMedium, color = palette.inkPrimary)
                }
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AppLanguage.entries.forEach { option ->
                        FilterChip(
                            selected = state.prefs.language == option,
                            onClick = { onLanguageChange(option) },
                            label = { Text(option.displayName) }
                        )
                    }
                }
                Spacer(Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.weight(1f)) {
                        IconCircle(icon = Icons.Outlined.DarkMode, tint = palette.lavenderDeep, background = palette.lavenderSoft, size = 38.dp)
                        Column {
                            Text(tr("Sanfter Nacht-Modus", "Soft Night Theme"), style = MaterialTheme.typography.titleSmall, color = palette.inkPrimary)
                            Text(tr("Warmes Cocoa-Dark für nachts", "Warm cocoa dark for night checks"), style = MaterialTheme.typography.bodySmall, color = palette.inkSecondary)
                        }
                    }
                    Switch(checked = state.prefs.softDarkMode, onCheckedChange = onDarkModeChange)
                }
            }
        }

        // 3. Offline Security (PIN Lock & Local JSON Backup)
        item {
            LuxuryCard {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    IconCircle(icon = Icons.Outlined.Lock, tint = palette.peachDeep, background = palette.peachSoft, size = 38.dp)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(tr("Privatsphäre & Offline-Backup", "Privacy & Local Backup"), style = MaterialTheme.typography.titleMedium, color = palette.inkPrimary)
                        Text(
                            text = if (state.prefs.isPinEnabled) tr("4-stelliger App-PIN aktiv", "4-digit App PIN active")
                            else tr("Kein App-PIN aktiv (optional einrichtbar)", "No App PIN set (optional)"),
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.inkSecondary
                        )
                    }
                    TextButton(onClick = { showPinDialog = true }) {
                        Text(if (state.prefs.isPinEnabled) tr("Ändern", "Change") else tr("PIN setzen", "Set PIN"), color = palette.peachDeep)
                    }
                }

                Spacer(Modifier.height(12.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = { exportBackupLauncher.launch("AllinOneBaby_Backup_${LocalDate.now()}.json") },
                        shape = RoundedCornerShape(14.dp),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Outlined.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(5.dp))
                        Text(tr("Exportieren", "Export"), style = MaterialTheme.typography.labelMedium, maxLines = 1, softWrap = false)
                    }
                    OutlinedButton(
                        onClick = { importBackupLauncher.launch(arrayOf("application/json", "*/*")) },
                        shape = RoundedCornerShape(14.dp),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Outlined.Upload, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(5.dp))
                        Text(tr("Importieren", "Restore"), style = MaterialTheme.typography.labelMedium, maxLines = 1, softWrap = false)
                    }
                }
            }
        }

        // 4. Ko-fi Voluntary Support Card
        item {
            KofiSupportStrip()
        }

        // 5. Hard-Baked Official Melock Copyright & Offline Architecture Card
        item {
            LuxuryCard(
                containerColor = palette.sageSoft.copy(alpha = if (palette.isDark) 0.42f else 0.58f),
                borderColor = palette.sage.copy(alpha = 0.35f)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    IconCircle(icon = Icons.Outlined.VerifiedUser, tint = palette.sageDeep, background = palette.card, size = 42.dp)
                    Column {
                        Text("${BrandIdentity.APP_NAME} v${BuildConfig.VERSION_NAME}", style = MaterialTheme.typography.titleLarge, color = palette.inkPrimary)
                        Text(BrandIdentity.COPYRIGHT_FULL, style = MaterialTheme.typography.labelLarge, color = palette.sageDeep)
                    }
                }
                Spacer(Modifier.height(10.dp))
                Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Outlined.CloudOff, contentDescription = null, tint = palette.sageDeep, modifier = Modifier.size(18.dp))
                    Text(
                        text = tr(
                            "100 % Offline-Garantie: Diese App besitzt keinerlei Internet-Berechtigung im Android-System. Alle Daten deines Kindes verlassen dein Gerät niemals.",
                            "100% Offline Guarantee: This app declares zero internet permission in Android. Your child's data never leaves your device."
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.inkPrimary
                    )
                }
                Spacer(Modifier.height(10.dp))
                OutlinedButton(
                    onClick = { BrandIdentity.openExternalUrl(context, BrandIdentity.GITHUB_URL) },
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, palette.sage),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Outlined.Public, contentDescription = null, tint = palette.sageDeep, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("officialmelock.github.io", color = palette.sageDeep)
                }
            }
        }

        item {
            OfficialMelockFooter()
        }
    }

    // Edit / Create Child Profile Dialog
    editingChild?.let { target ->
        EditChildProfileDialog(
            initial = target,
            onDismiss = { editingChild = null },
            onSave = { updated ->
                onSaveChild(updated)
                editingChild = null
            }
        )
    }

    // PIN Setup / Disable Dialog
    if (showPinDialog) {
        var newPin by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showPinDialog = false },
            containerColor = palette.card,
            shape = RoundedCornerShape(28.dp),
            title = { Text(tr("Offline App-PIN", "Offline App PIN"), style = MaterialTheme.typography.headlineSmall) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = tr(
                            "Schütze die sensiblen Baby-Daten lokal mit einem 4-stelligen PIN.",
                            "Protect your baby's local records with a 4-digit PIN."
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.inkSecondary
                    )
                    OutlinedTextField(
                        value = newPin,
                        onValueChange = { if (it.length <= 4) newPin = it.filter { c -> c.isDigit() } },
                        label = { Text(tr("Neuer 4-stelliger PIN", "New 4-digit PIN")) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    enabled = newPin.length == 4,
                    onClick = {
                        onSetPin(newPin)
                        showPinDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = palette.sage)
                ) { Text(tr("Aktivieren", "Enable")) }
            },
            dismissButton = {
                Row {
                    if (state.prefs.isPinEnabled) {
                        TextButton(onClick = {
                            onSetPin("")
                            showPinDialog = false
                        }) { Text(tr("PIN entfernen", "Disable PIN"), color = palette.coralAlert) }
                    }
                    TextButton(onClick = { showPinDialog = false }) { Text(tr("Abbrechen", "Cancel")) }
                }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditChildProfileDialog(
    initial: ChildEntity,
    onDismiss: () -> Unit,
    onSave: (ChildEntity) -> Unit
) {
    val palette = LocalPastelPalette.current
    val lang = LocalAppLanguage.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var name by remember { mutableStateOf(initial.name) }
    var birthEpochDay by remember { mutableLongStateOf(initial.birthDateEpochDay) }
    var gender by remember { mutableStateOf(initial.gender) }
    var weight by remember { mutableStateOf(initial.birthWeightGrams.toString()) }
    var height by remember { mutableStateOf(initial.birthHeightCm.toString()) }
    var head by remember { mutableStateOf(initial.birthHeadCm.toString()) }
    var bloodType by remember { mutableStateOf(initial.bloodType) }
    var allergies by remember { mutableStateOf(initial.allergies) }
    var pedName by remember { mutableStateOf(initial.pediatricianName) }
    var pedPhone by remember { mutableStateOf(initial.pediatricianPhone) }
    var accent by remember { mutableStateOf(initial.accentStyle) }
    var photoPath by remember { mutableStateOf(initial.photoPath) }
    var newlyImportedPhotos by remember { mutableStateOf<List<String>>(emptyList()) }
    var isImportingPhoto by remember { mutableStateOf(false) }
    var showDatePicker by remember { mutableStateOf(false) }

    val (previewAccent, _) = palette.accentPair(accent)

    val photoPickerLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            isImportingPhoto = true
            scope.launch {
                val res = ChildPhotoStore.importProfilePhoto(context, uri)
                isImportingPhoto = false
                res.onSuccess { savedPath ->
                    photoPath = savedPath
                    newlyImportedPhotos = newlyImportedPhotos + savedPath
                }.onFailure {
                    Toast.makeText(
                        context,
                        if (lang == AppLanguage.DE) "Foto konnte nicht geladen werden" else "Could not load selected photo",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
    }

    fun cleanupOnCancel() {
        newlyImportedPhotos.forEach { ChildPhotoStore.deleteIfOwned(context, it) }
        onDismiss()
    }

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

    AlertDialog(
        onDismissRequest = { cleanupOnCancel() },
        containerColor = palette.card,
        shape = RoundedCornerShape(28.dp),
        title = {
            Text(
                text = if (initial.id == 0L) tr("Kind anlegen", "Add Child") else tr("Kind-Daten bearbeiten", "Edit Baby Profile"),
                style = MaterialTheme.typography.headlineSmall
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(9.dp)
            ) {
                // Baby Profile Photo Picker (shown on Home, Profile & Pediatrician PDF!)
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = palette.linen,
                    border = BorderStroke(1.dp, palette.hairline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .clickable { photoPickerLauncher.launch("image/*") }
                        ) {
                            ChildAvatar(
                                name = name.ifBlank { initial.name },
                                photoPath = photoPath,
                                accentColor = previewAccent,
                                size = 68.dp,
                                initialStyle = MaterialTheme.typography.headlineMedium
                            )
                        }
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = tr("Profilbild (auch im Arzt-PDF)", "Profile Photo (also in Doctor PDF)"),
                                style = MaterialTheme.typography.labelLarge,
                                color = palette.inkPrimary
                            )
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OutlinedButton(
                                    onClick = { photoPickerLauncher.launch("image/*") },
                                    enabled = !isImportingPhoto,
                                    shape = RoundedCornerShape(12.dp),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                                ) {
                                    Icon(Icons.Outlined.AddAPhoto, contentDescription = null, modifier = Modifier.size(15.dp))
                                    Spacer(Modifier.width(5.dp))
                                    Text(
                                        text = when {
                                            isImportingPhoto -> tr("Lädt…", "Loading…")
                                            photoPath.isBlank() -> tr("Foto laden", "Pick photo")
                                            else -> tr("Ändern", "Change")
                                        },
                                        style = MaterialTheme.typography.labelMedium,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                                if (photoPath.isNotBlank()) {
                                    IconButton(
                                        onClick = { photoPath = "" },
                                        modifier = Modifier.size(34.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.DeleteOutline,
                                            contentDescription = tr("Profilbild entfernen", "Remove photo"),
                                            tint = palette.coralAlert,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text(tr("Name deines Kindes", "Baby's name")) },
                    placeholder = { Text(tr("z. B. Mia, Noah, Emilia …", "e.g. Mia, Noah, Emilia…")) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                // Prominent Birth Date Selector with Calendar Icon
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { showDatePicker = true },
                    shape = RoundedCornerShape(14.dp),
                    color = palette.linen,
                    border = BorderStroke(1.dp, palette.sage.copy(alpha = 0.45f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = tr("Geburtsdatum (Antippen zum Ändern)", "Date of birth (Tap to change)"),
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.inkSecondary
                            )
                            Text(
                                text = "${DateTimeUtils.formatDate(birthEpochDay, lang)} · ${DateTimeUtils.formatBabyAge(birthEpochDay, lang)}",
                                style = MaterialTheme.typography.titleSmall,
                                color = palette.inkPrimary
                            )
                        }
                        Icon(
                            imageVector = Icons.Outlined.CalendarMonth,
                            contentDescription = null,
                            tint = palette.sageDeep
                        )
                    }
                }

                // Gender chips
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(
                        "GIRL" to tr("Mädchen", "Girl"),
                        "BOY" to tr("Junge", "Boy"),
                        "NEUTRAL" to tr("Neutral", "Neutral")
                    ).forEach { (key, label) ->
                        FilterChip(
                            selected = gender == key,
                            onClick = { gender = key },
                            label = { Text(label) }
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = weight,
                        onValueChange = { weight = it.filter { c -> c.isDigit() } },
                        label = { Text("g") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = height,
                        onValueChange = { height = it.filter { c -> c.isDigit() || c == '.' || c == ',' } },
                        label = { Text("cm") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = head,
                        onValueChange = { head = it.filter { c -> c.isDigit() || c == '.' || c == ',' } },
                        label = { Text(tr("Kopf", "Head")) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f)
                    )
                }
                OutlinedTextField(
                    value = bloodType,
                    onValueChange = { bloodType = it },
                    label = { Text(tr("Blutgruppe (optional)", "Blood Type (optional)")) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = allergies,
                    onValueChange = { allergies = it },
                    label = { Text(tr("Allergien / Besonderheiten", "Allergies / Notes")) },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = pedName,
                    onValueChange = { pedName = it },
                    label = { Text(tr("Kinderarzt / Praxis", "Pediatrician Name")) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = pedPhone,
                    onValueChange = { pedPhone = it },
                    label = { Text(tr("Kinderarzt Telefonnummer", "Pediatrician Phone")) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("SAGE" to palette.sage, "PEACH" to palette.peach, "LAVENDER" to palette.lavender, "OAT" to palette.oat).forEach { (k, c) ->
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(CircleShape)
                                .background(c)
                                .clickable { accent = k },
                            contentAlignment = Alignment.Center
                        ) {
                            if (accent == k) {
                                Box(modifier = Modifier.size(10.dp).clip(CircleShape).background(Color.White))
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            val defaultBabyName = tr("Mein Baby", "My Baby")
            Button(
                onClick = {
                    // Clean up replaced or unused newly imported avatars
                    if (initial.photoPath.isNotBlank() && initial.photoPath != photoPath) {
                        ChildPhotoStore.deleteIfOwned(context, initial.photoPath)
                    }
                    newlyImportedPhotos
                        .filter { it != photoPath }
                        .forEach { ChildPhotoStore.deleteIfOwned(context, it) }

                    onSave(
                        initial.copy(
                            name = name.trim().ifBlank { defaultBabyName },
                            birthDateEpochDay = birthEpochDay,
                            gender = gender,
                            birthWeightGrams = weight.toIntOrNull()?.coerceIn(400, 7500) ?: initial.birthWeightGrams,
                            birthHeightCm = height.replace(',', '.').toFloatOrNull()?.coerceIn(25f, 75f) ?: initial.birthHeightCm,
                            birthHeadCm = head.replace(',', '.').toFloatOrNull()?.coerceIn(20f, 50f) ?: initial.birthHeadCm,
                            bloodType = bloodType.trim(),
                            allergies = allergies.trim(),
                            pediatricianName = pedName.trim(),
                            pediatricianPhone = pedPhone.trim(),
                            accentStyle = accent,
                            photoPath = photoPath
                        )
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = palette.sage)
            ) { Text(tr("Speichern", "Save")) }
        },
        dismissButton = {
            TextButton(onClick = { cleanupOnCancel() }) { Text(tr("Abbrechen", "Cancel")) }
        }
    )
}
