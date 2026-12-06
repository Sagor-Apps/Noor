package com.example.presentation.common

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.designsystem.NoorThemeTokens
import com.example.domain.model.AdhanSoundOption
import com.example.domain.model.AppLanguage
import com.example.domain.model.AsrMethodOption
import com.example.domain.model.CalculationMethodOption
import com.example.domain.model.City
import com.example.domain.model.PrayerName
import com.example.domain.model.PrayerNotificationMode

@Composable
fun prayerLabel(prayer: PrayerName): String = when (prayer) {
    PrayerName.FAJR -> stringResource(R.string.prayer_fajr)
    PrayerName.SUNRISE -> stringResource(R.string.prayer_sunrise)
    PrayerName.DHUHR -> stringResource(R.string.prayer_dhuhr)
    PrayerName.ASR -> stringResource(R.string.prayer_asr)
    PrayerName.MAGHRIB -> stringResource(R.string.prayer_maghrib)
    PrayerName.ISHA -> stringResource(R.string.prayer_isha)
}

@Composable
fun calculationMethodLabel(method: CalculationMethodOption): String = when (method) {
    CalculationMethodOption.KARACHI -> stringResource(R.string.method_karachi)
    CalculationMethodOption.MWL -> stringResource(R.string.method_mwl)
    CalculationMethodOption.UMM_AL_QURA -> stringResource(R.string.method_umm_al_qura)
    CalculationMethodOption.EGYPTIAN -> stringResource(R.string.method_egyptian)
    CalculationMethodOption.ISNA -> stringResource(R.string.method_isna)
    CalculationMethodOption.SINGAPORE -> stringResource(R.string.method_singapore)
    CalculationMethodOption.KUWAIT -> stringResource(R.string.method_kuwait)
    CalculationMethodOption.QATAR -> stringResource(R.string.method_qatar)
}

@Composable
fun asrMethodLabel(asr: AsrMethodOption): String = when (asr) {
    AsrMethodOption.HANAFI -> stringResource(R.string.asr_hanafi)
    AsrMethodOption.SHAFI -> stringResource(R.string.asr_shafi)
}

@Composable
fun notifModeLabel(mode: PrayerNotificationMode): String = when (mode) {
    PrayerNotificationMode.ADHAN -> stringResource(R.string.notif_mode_adhan)
    PrayerNotificationMode.SILENT -> stringResource(R.string.notif_mode_silent)
    PrayerNotificationMode.OFF -> stringResource(R.string.notif_mode_off)
}

@Composable
fun adhanSoundLabel(sound: AdhanSoundOption): String = when (sound) {
    AdhanSoundOption.MAKKAH -> stringResource(R.string.sound_makkah)
    AdhanSoundOption.MADINAH -> stringResource(R.string.sound_madinah)
    AdhanSoundOption.SOFT_CHIME -> stringResource(R.string.sound_soft)
    AdhanSoundOption.SYSTEM_DEFAULT -> stringResource(R.string.sound_system)
}

@Composable
fun CityPickerDialog(
    cities: List<City>,
    selectedCityId: String,
    language: AppLanguage,
    onSelect: (City) -> Unit,
    onDismiss: () -> Unit,
) {
    var query by remember { mutableStateOf("") }
    val filtered = remember(query, cities) {
        val q = query.trim().lowercase()
        if (q.isEmpty()) cities else cities.filter {
            it.nameEnglish.lowercase().contains(q) ||
                it.nameBangla.contains(q) ||
                it.countryEnglish.lowercase().contains(q) ||
                it.countryBangla.contains(q)
        }
    }
    val ext = NoorThemeTokens.colors

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.settings_select_city)) },
        text = {
            Column {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text(stringResource(R.string.settings_search_city_hint)) },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(modifier = Modifier.height(10.dp))
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 320.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    items(filtered, key = { it.id }) { city ->
                        val isSelected = city.id == selectedCityId
                        val cityName = if (language == AppLanguage.BANGLA) {
                            "${city.nameBangla}, ${city.countryBangla}"
                        } else {
                            "${city.nameEnglish}, ${city.countryEnglish}"
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable {
                                    onSelect(city)
                                    onDismiss()
                                }
                                .padding(horizontal = 10.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = cityName,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                color = if (isSelected) ext.goldAccent else MaterialTheme.colorScheme.onSurface,
                            )
                            if (isSelected) {
                                Icon(
                                    Icons.Rounded.Check,
                                    contentDescription = null,
                                    tint = ext.goldAccent,
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.close_action))
            }
        },
    )
}
