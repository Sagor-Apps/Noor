package com.example.presentation.settings

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Backup
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Slider
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.BuildConfig
import com.example.R
import com.example.core.designsystem.GlassCard
import com.example.core.designsystem.GoldBadge
import com.example.core.designsystem.NoorThemeTokens
import com.example.core.designsystem.PermissionRationaleCard
import com.example.core.designsystem.SectionHeader
import com.example.domain.model.AdhanSoundOption
import com.example.domain.model.AppLanguage
import com.example.domain.model.AsrMethodOption
import com.example.domain.model.CalculationMethodOption
import com.example.domain.model.PrayerName
import com.example.domain.model.PrayerNotificationMode
import com.example.domain.model.ThemeMode
import com.example.presentation.common.CityPickerDialog
import com.example.presentation.common.adhanSoundLabel
import com.example.presentation.common.calculationMethodLabel
import com.example.presentation.common.notifModeLabel
import com.example.presentation.common.prayerLabel
import com.example.util.DigitFormatter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun SettingsScreen(
    modifier: Modifier = Modifier,
    onOpenAbout: () -> Unit,
    viewModel: SettingsViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val ext = NoorThemeTokens.colors
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val s = state.settings
    val isBn = s.language == AppLanguage.BANGLA
    val useBnDigits = s.useBanglaDigits

    var showCityDialog by remember { mutableStateOf(false) }
    var showCalcMethodDialog by remember { mutableStateOf(false) }
    var showAdhanSoundDialog by remember { mutableStateOf(false) }

    val backupSuccessMsg = stringResource(R.string.backup_success)
    val restoreSuccessMsg = stringResource(R.string.restore_success)
    val restoreFailedMsg = stringResource(R.string.restore_failed)

    LaunchedEffect(state.statusMessage) {
        val msg = state.statusMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.setStatusMessage(null)
        }
    }

    val hasPostNotifPerm = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
            PackageManager.PERMISSION_GRANTED
    } else true

    val notifPermLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { viewModel.refreshPermissions() }

    val gpsPermLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { granted ->
        if (granted) viewModel.refreshAutoLocation()
    }

    val exportBackupLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json"),
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val jsonText = viewModel.exportBackupJson()
                withContext(Dispatchers.IO) {
                    context.contentResolver.openOutputStream(uri)?.use { out ->
                        out.write(jsonText.toByteArray(Charsets.UTF_8))
                    }
                }
                viewModel.setStatusMessage(backupSuccessMsg)
            }
        }
    }

    val importBackupLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val raw = withContext(Dispatchers.IO) {
                    context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
                }
                if (raw != null) {
                    viewModel.importBackupJson(raw, restoreSuccessMsg, restoreFailedMsg)
                } else {
                    viewModel.setStatusMessage(restoreFailedMsg)
                }
            }
        }
    }

    if (showCityDialog) {
        CityPickerDialog(
            cities = state.cities,
            selectedCityId = s.selectedCityId,
            language = s.language,
            onSelect = { viewModel.selectCity(it) },
            onDismiss = { showCityDialog = false },
        )
    }

    if (showCalcMethodDialog) {
        AlertDialog(
            onDismissRequest = { showCalcMethodDialog = false },
            title = { Text(stringResource(R.string.settings_calc_method)) },
            text = {
                Column {
                    CalculationMethodOption.entries.forEach { method ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    viewModel.setCalculationMethod(method)
                                    showCalcMethodDialog = false
                                }
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            RadioButton(
                                selected = s.calculationMethod == method,
                                onClick = {
                                    viewModel.setCalculationMethod(method)
                                    showCalcMethodDialog = false
                                },
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(calculationMethodLabel(method), style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showCalcMethodDialog = false }) {
                    Text(stringResource(R.string.close_action))
                }
            },
        )
    }

    if (showAdhanSoundDialog) {
        AlertDialog(
            onDismissRequest = { showAdhanSoundDialog = false },
            title = { Text(stringResource(R.string.settings_adhan_sound)) },
            text = {
                Column {
                    AdhanSoundOption.entries.forEach { sound ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    viewModel.setAdhanSound(sound)
                                    showAdhanSoundDialog = false
                                }
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            RadioButton(
                                selected = s.adhanSound == sound,
                                onClick = {
                                    viewModel.setAdhanSound(sound)
                                    showAdhanSoundDialog = false
                                },
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(adhanSoundLabel(sound), style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showAdhanSoundDialog = false }) {
                    Text(stringResource(R.string.close_action))
                }
            },
        )
    }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 680.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                Text(
                    text = stringResource(R.string.settings_title),
                    style = MaterialTheme.typography.headlineSmall,
                    color = ext.textPrimary,
                    fontWeight = FontWeight.Bold,
                )
            }

            // General: Language, Bangla Digits, Theme
            item {
                SectionHeader(title = stringResource(R.string.settings_section_general))
                Spacer(modifier = Modifier.height(6.dp))
                GlassCard(cornerRadius = 22.dp, modifier = Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(stringResource(R.string.settings_language), style = MaterialTheme.typography.titleSmall, color = ext.textPrimary)
                        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                            listOf(
                                AppLanguage.BANGLA to stringResource(R.string.lang_bangla),
                                AppLanguage.ENGLISH to stringResource(R.string.lang_english),
                            ).forEachIndexed { idx, (lang, lbl) ->
                                SegmentedButton(
                                    selected = s.language == lang,
                                    onClick = { viewModel.setLanguage(lang) },
                                    shape = SegmentedButtonDefaults.itemShape(idx, 2),
                                    modifier = Modifier.testTag("settings_lang_${lang.code}"),
                                ) { Text(lbl) }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(stringResource(R.string.settings_bangla_digits), style = MaterialTheme.typography.bodyMedium, color = ext.textPrimary)
                            Switch(
                                checked = s.useBanglaDigits,
                                onCheckedChange = viewModel::setUseBanglaDigits,
                            )
                        }

                        Text(stringResource(R.string.settings_theme), style = MaterialTheme.typography.titleSmall, color = ext.textPrimary)
                        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                            listOf(
                                ThemeMode.SYSTEM to stringResource(R.string.theme_system),
                                ThemeMode.LIGHT to stringResource(R.string.theme_light),
                                ThemeMode.DARK to stringResource(R.string.theme_dark),
                            ).forEachIndexed { idx, (mode, lbl) ->
                                SegmentedButton(
                                    selected = s.themeMode == mode,
                                    onClick = { viewModel.setThemeMode(mode) },
                                    shape = SegmentedButtonDefaults.itemShape(idx, 3),
                                    modifier = Modifier.testTag("settings_theme_${mode.name}"),
                                ) { Text(lbl) }
                            }
                        }

                        Text("${stringResource(R.string.arabic_font_size)}: ${s.arabicFontSizeSp.toInt()}sp", style = MaterialTheme.typography.bodySmall, color = ext.textSecondary)
                        Slider(value = s.arabicFontSizeSp, onValueChange = viewModel::setArabicFontSize, valueRange = 20f..42f)

                        Text("${stringResource(R.string.translation_font_size)}: ${s.translationFontSizeSp.toInt()}sp", style = MaterialTheme.typography.bodySmall, color = ext.textSecondary)
                        Slider(value = s.translationFontSizeSp, onValueChange = viewModel::setTranslationFontSize, valueRange = 12f..22f)
                    }
                }
            }

            // Location & Calculation Method
            item {
                SectionHeader(title = stringResource(R.string.settings_section_location))
                Spacer(modifier = Modifier.height(6.dp))
                GlassCard(cornerRadius = 22.dp, modifier = Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(stringResource(R.string.settings_select_city), style = MaterialTheme.typography.titleSmall, color = ext.textPrimary)
                                Text(
                                    text = if (isBn) s.cachedLocationNameBn else s.cachedLocationNameEn,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ext.goldAccent,
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                IconButton(
                                    onClick = {
                                        if (ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
                                            viewModel.refreshAutoLocation()
                                        } else {
                                            gpsPermLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
                                        }
                                    },
                                ) {
                                    Icon(Icons.Rounded.MyLocation, contentDescription = stringResource(R.string.settings_refresh_gps), tint = ext.goldAccent)
                                }
                                IconButton(onClick = { showCityDialog = true }) {
                                    Icon(Icons.Rounded.LocationOn, contentDescription = stringResource(R.string.settings_select_city), tint = ext.textPrimary)
                                }
                            }
                        }

                        HorizontalDivider(color = ext.glassBorder)

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { showCalcMethodDialog = true }
                                .padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(stringResource(R.string.settings_calc_method), style = MaterialTheme.typography.titleSmall, color = ext.textPrimary)
                                Text(calculationMethodLabel(s.calculationMethod), style = MaterialTheme.typography.bodySmall, color = ext.textSecondary)
                            }
                            Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null, tint = ext.textSecondary)
                        }

                        Text(stringResource(R.string.settings_asr_method), style = MaterialTheme.typography.titleSmall, color = ext.textPrimary)
                        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                            listOf(
                                AsrMethodOption.HANAFI to stringResource(R.string.asr_hanafi),
                                AsrMethodOption.SHAFI to stringResource(R.string.asr_shafi),
                            ).forEachIndexed { idx, (asr, lbl) ->
                                SegmentedButton(
                                    selected = s.asrMethod == asr,
                                    onClick = { viewModel.setAsrMethod(asr) },
                                    shape = SegmentedButtonDefaults.itemShape(idx, 2),
                                ) { Text(lbl) }
                            }
                        }

                        // Hijri offset
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(stringResource(R.string.hijri_offset_label), style = MaterialTheme.typography.bodyMedium, color = ext.textPrimary)
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(
                                    onClick = { viewModel.setHijriAdjustment((s.hijriAdjustmentDays - 1).coerceIn(-2, 2)) },
                                    enabled = s.hijriAdjustmentDays > -2,
                                ) { Icon(Icons.Rounded.Remove, contentDescription = null, tint = ext.textPrimary) }
                                GoldBadge((if (s.hijriAdjustmentDays > 0) "+" else "") + DigitFormatter.formatNumber(s.hijriAdjustmentDays, useBnDigits))
                                IconButton(
                                    onClick = { viewModel.setHijriAdjustment((s.hijriAdjustmentDays + 1).coerceIn(-2, 2)) },
                                    enabled = s.hijriAdjustmentDays < 2,
                                ) { Icon(Icons.Rounded.Add, contentDescription = null, tint = ext.textPrimary) }
                            }
                        }

                        // Minute Adjustments (+/-)
                        Text(stringResource(R.string.settings_minute_adjustments), style = MaterialTheme.typography.titleSmall, color = ext.textPrimary)
                        PrayerName.entries.forEach { prayer ->
                            val currentAdj = s.adjustments.forPrayer(prayer)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(prayerLabel(prayer), style = MaterialTheme.typography.bodyMedium, color = ext.textPrimary)
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    IconButton(onClick = { viewModel.setPrayerAdjustment(prayer, currentAdj - 1) }) {
                                        Icon(Icons.Rounded.Remove, contentDescription = null, tint = ext.textPrimary)
                                    }
                                    Text(
                                        text = (if (currentAdj > 0) "+" else "") + DigitFormatter.formatNumber(currentAdj, useBnDigits),
                                        style = MaterialTheme.typography.labelLarge,
                                        color = ext.goldAccent,
                                    )
                                    IconButton(onClick = { viewModel.setPrayerAdjustment(prayer, currentAdj + 1) }) {
                                        Icon(Icons.Rounded.Add, contentDescription = null, tint = ext.textPrimary)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Notifications & Adhan
            item {
                SectionHeader(title = stringResource(R.string.settings_section_notifications))
                Spacer(modifier = Modifier.height(6.dp))

                if (!hasPostNotifPerm && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    PermissionRationaleCard(
                        icon = Icons.Rounded.Notifications,
                        title = stringResource(R.string.perm_notif_title),
                        rationale = stringResource(R.string.perm_notif_rationale),
                        allowLabel = stringResource(R.string.allow_action),
                        onAllow = { notifPermLauncher.launch(Manifest.permission.POST_NOTIFICATIONS) },
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                }

                GlassCard(cornerRadius = 22.dp, modifier = Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !state.canScheduleExactAlarms) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = stringResource(R.string.settings_exact_alarm_hint),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ext.dangerTint,
                                    modifier = Modifier.weight(1f),
                                )
                                TextButton(
                                    onClick = {
                                        val intent = Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM).apply {
                                            data = Uri.parse("package:${context.packageName}")
                                        }
                                        context.startActivity(intent)
                                    },
                                ) {
                                    Text(stringResource(R.string.settings_grant_exact_alarm))
                                }
                            }
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { showAdhanSoundDialog = true }
                                .padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column {
                                Text(stringResource(R.string.settings_adhan_sound), style = MaterialTheme.typography.titleSmall, color = ext.textPrimary)
                                Text(adhanSoundLabel(s.adhanSound), style = MaterialTheme.typography.bodySmall, color = ext.goldAccent)
                            }
                            Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null, tint = ext.textSecondary)
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = stringResource(R.string.settings_silent_reminder),
                                style = MaterialTheme.typography.bodyMedium,
                                color = ext.textPrimary,
                                modifier = Modifier.weight(1f),
                            )
                            Switch(checked = s.silentModeReminder, onCheckedChange = viewModel::setSilentModeReminder)
                        }

                        HorizontalDivider(color = ext.glassBorder)

                        PrayerName.entries.forEach { prayer ->
                            val currentMode = s.notifications.forPrayer(prayer)
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(prayerLabel(prayer), style = MaterialTheme.typography.labelLarge, color = ext.textPrimary)
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    PrayerNotificationMode.entries.forEach { mode ->
                                        FilterChip(
                                            selected = currentMode == mode,
                                            onClick = { viewModel.setPrayerNotification(prayer, mode) },
                                            label = { Text(notifModeLabel(mode)) },
                                        )
                                    }
                                }
                            }
                        }

                        HorizontalDivider(color = ext.glassBorder)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                Icon(Icons.Rounded.BatteryChargingFull, contentDescription = null, tint = ext.goldAccent, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(stringResource(R.string.settings_battery_guidance), style = MaterialTheme.typography.bodySmall, color = ext.textSecondary)
                            }
                            TextButton(onClick = {
                                runCatching {
                                    context.startActivity(Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS))
                                }
                            }) {
                                Text(stringResource(R.string.settings_battery_action))
                            }
                        }
                    }
                }
            }

            // Local Backup & Restore
            item {
                SectionHeader(title = stringResource(R.string.settings_section_backup))
                Spacer(modifier = Modifier.height(6.dp))
                GlassCard(cornerRadius = 22.dp, modifier = Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = { exportBackupLauncher.launch("noor_backup.json") },
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Icon(Icons.Rounded.Backup, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(stringResource(R.string.settings_export_backup))
                        }
                        OutlinedButton(
                            onClick = { importBackupLauncher.launch(arrayOf("application/json", "*/*")) },
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Icon(Icons.Rounded.Restore, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(stringResource(R.string.settings_import_backup))
                        }
                    }
                }
            }

            // About & Verified Sources
            item {
                GlassCard(
                    cornerRadius = 22.dp,
                    onClick = onOpenAbout,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("settings_about_card"),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Info, contentDescription = null, tint = ext.goldAccent)
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(stringResource(R.string.settings_about), style = MaterialTheme.typography.titleMedium, color = ext.textPrimary)
                                Text(
                                    text = stringResource(R.string.about_version_label, BuildConfig.VERSION_NAME),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ext.textSecondary,
                                )
                            }
                        }
                        Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null, tint = ext.textSecondary)
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier.align(Alignment.BottomCenter),
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AboutScreen(
    onBack: () -> Unit,
) {
    val ext = NoorThemeTokens.colors
    Column(modifier = Modifier.fillMaxSize()) {
        TopAppBar(
            title = { Text(stringResource(R.string.about_title), color = ext.textPrimary) },
            navigationIcon = {
                IconButton(onClick = onBack, modifier = Modifier.testTag("about_back_button")) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = stringResource(R.string.close_action), tint = ext.textPrimary)
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent),
        )
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            LazyColumn(
                modifier = Modifier
                    .widthIn(max = 640.dp)
                    .fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                item {
                    GlassCard(cornerRadius = 24.dp, highlighted = true, modifier = Modifier.fillMaxWidth()) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Rounded.VerifiedUser, contentDescription = null, tint = ext.goldAccent)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(stringResource(R.string.about_privacy_title), style = MaterialTheme.typography.titleMedium, color = ext.goldAccent)
                                }
                                GoldBadge(text = stringResource(R.string.about_version_label, BuildConfig.VERSION_NAME))
                            }
                            Text(stringResource(R.string.about_privacy_desc), style = MaterialTheme.typography.bodyMedium, color = ext.textPrimary)
                        }
                    }
                }
                item {
                    GlassCard(cornerRadius = 22.dp, modifier = Modifier.fillMaxWidth()) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(stringResource(R.string.about_sources_title), style = MaterialTheme.typography.titleMedium, color = ext.textPrimary)
                            Text(stringResource(R.string.about_source_quran), style = MaterialTheme.typography.bodyMedium, color = ext.textSecondary)
                        }
                    }
                }
            }
        }
    }
}
