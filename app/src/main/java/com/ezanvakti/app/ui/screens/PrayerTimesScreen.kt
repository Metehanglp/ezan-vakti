package com.ezanvakti.app.ui.screens

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.ezanvakti.app.data.local.AdhanSoundType
import com.ezanvakti.app.data.local.CityOption
import com.ezanvakti.app.data.local.PrayerNotificationSetting
import com.ezanvakti.app.data.local.StaticIslamicData
import com.ezanvakti.app.domain.calc.AsrMadhhab
import com.ezanvakti.app.domain.calc.CalculationMethod
import com.ezanvakti.app.service.PrayerAlarmScheduler
import com.ezanvakti.app.ui.viewmodel.MainViewModel
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun PrayerTimesScreen(viewModel: MainViewModel) {
    val context = LocalContext.current
    val prefs by viewModel.prefs.collectAsState()
    val todayPrayers by viewModel.todayPrayers.collectAsState()
    val calendarPrayers by viewModel.calendarPrayers.collectAsState()
    val savedCities by viewModel.savedCities.collectAsState()
    val loading by viewModel.prayerLoading.collectAsState()
    val gpsMessage by viewModel.gpsMessage.collectAsState()

    var selectedTab by remember { mutableIntStateOf(0) } // 0: Günlük, 1: Haftalık, 2: Aylık
    var showCityPicker by remember { mutableStateOf(false) }
    var showMethodPicker by remember { mutableStateOf(false) }
    var editingNotificationFor by remember { mutableStateOf<PrayerNotificationSetting?>(null) }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { perms ->
        val granted = perms[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            perms[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) viewModel.detectLocationWithGps()
    }

    val notifPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { }

    LaunchedEffect(selectedTab) {
        when (selectedTab) {
            1 -> viewModel.loadCalendarRange(7)
            2 -> viewModel.loadCalendarRange(30)
        }
    }

    val timeFmt = remember { DateTimeFormatter.ofPattern("HH:mm") }
    val dateFmt = remember { DateTimeFormatter.ofPattern("d MMM E", Locale("tr", "TR")) }
    val updatedFmt = remember { DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm") }

    val batteryOptimized = remember { !PrayerAlarmScheduler.isIgnoringBatteryOptimizations(context) }
    val exactAlarmAllowed = remember { PrayerAlarmScheduler.canScheduleExactAlarms(context) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // City & Controls Header
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("${prefs.cityName}, ${prefs.districtName}", style = MaterialTheme.typography.titleLarge)
                            Text(
                                text = prefs.calculationMethod.displayName,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        IconButton(onClick = { viewModel.loadTodayPrayers(forceRefresh = true) }) {
                            Icon(Icons.Rounded.Refresh, contentDescription = "Yenile")
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilledTonalButton(
                            onClick = {
                                locationPermissionLauncher.launch(
                                    arrayOf(
                                        Manifest.permission.ACCESS_FINE_LOCATION,
                                        Manifest.permission.ACCESS_COARSE_LOCATION
                                    )
                                )
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Rounded.MyLocation, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("GPS Bul")
                        }
                        OutlinedButton(
                            onClick = { showCityPicker = true },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Rounded.LocationCity, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Şehir Seç")
                        }
                        OutlinedButton(onClick = { showMethodPicker = true }) {
                            Icon(Icons.Rounded.Settings, contentDescription = "Yöntem")
                        }
                    }

                    if (gpsMessage != null) {
                        AssistChip(
                            onClick = { viewModel.clearGpsMessage() },
                            label = { Text(gpsMessage ?: "") },
                            trailingIcon = { Icon(Icons.Rounded.Close, contentDescription = null, modifier = Modifier.size(16.dp)) }
                        )
                    }

                    if (savedCities.isNotEmpty()) {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(savedCities) { city ->
                                val selected = city.cityName == prefs.cityName && city.districtName == prefs.districtName
                                FilterChip(
                                    selected = selected,
                                    onClick = {
                                        viewModel.selectCity(
                                            CityOption(city.cityName, city.districtName, city.latitude, city.longitude)
                                        )
                                    },
                                    label = { Text("${city.cityName} (${city.districtName})") },
                                    trailingIcon = if (!selected) {
                                        {
                                            Icon(
                                                Icons.Rounded.Close,
                                                contentDescription = "Sil",
                                                modifier = Modifier
                                                    .size(16.dp)
                                                    .clickable { viewModel.deleteSavedCity(city) }
                                            )
                                        }
                                    } else null
                                )
                            }
                        }
                    }
                }
            }
        }

        // Battery / Exact Alarm Warning Banner
        if (batteryOptimized || !exactAlarmAllowed) {
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.BatteryAlert, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.width(8.dp))
                            Text("Bildirim Güvenilirliği", style = MaterialTheme.typography.titleMedium)
                        }
                        Text(
                            text = "Ezan bildirimlerinin uygulama kapalıyken gecikmemesi için pil optimizasyonunu kapatmanız ve kesin alarm izni vermeniz önerilir.",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                TextButton(onClick = { notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS) }) {
                                    Text("Bildirim İzni")
                                }
                            }
                            TextButton(onClick = {
                                val intent = Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS)
                                context.startActivity(intent)
                            }) {
                                Text("Pil Ayarları")
                            }
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !exactAlarmAllowed) {
                                TextButton(onClick = {
                                    val intent = Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM).apply {
                                        data = Uri.parse("package:${context.packageName}")
                                    }
                                    context.startActivity(intent)
                                }) {
                                    Text("Alarm İzni")
                                }
                            }
                        }
                    }
                }
            }
        }

        // Daily / Weekly / Monthly Tabs
        item {
            TabRow(selectedTabIndex = selectedTab) {
                Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }, text = { Text("Günlük") })
                Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }, text = { Text("Haftalık") })
                Tab(selected = selectedTab == 2, onClick = { selectedTab = 2 }, text = { Text("Aylık") })
            }
        }

        if (loading) {
            item {
                Box(modifier = Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }
        }

        if (selectedTab == 0) {
            val times = todayPrayers
            if (times != null) {
                items(times.asOrderedList()) { (name, time) ->
                    val setting = prefs.prayerNotifications[name] ?: PrayerNotificationSetting(name)
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { editingNotificationFor = setting }
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(name, style = MaterialTheme.typography.titleMedium)
                                Text(
                                    text = if (setting.enabled) {
                                        "${setting.soundType.displayName} • ${if (setting.preReminderMinutes > 0) "${setting.preReminderMinutes} dk önce uyarı" else "Tam vaktinde"}"
                                    } else "Bildirim kapalı",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = time.format(timeFmt),
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(Modifier.width(10.dp))
                                Icon(
                                    if (setting.enabled) Icons.Rounded.NotificationsActive else Icons.Rounded.NotificationsOff,
                                    contentDescription = "Bildirim Ayarı",
                                    tint = if (setting.enabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                item {
                    val updatedAt = Instant.ofEpochMilli(times.updatedAtMillis)
                        .atZone(ZoneId.systemDefault())
                        .format(updatedFmt)
                    Text(
                        text = "Kaynak: ${times.source}\nSon Güncelleme: $updatedAt",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 4.dp)
                    )
                }
            }
        } else {
            items(calendarPrayers) { day ->
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = day.date.format(dateFmt),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            day.asOrderedList().forEach { (n, t) ->
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(n, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text(t.format(timeFmt), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCityPicker) {
        CityPickerDialog(
            onSelect = {
                viewModel.selectCity(it)
                showCityPicker = false
            },
            onDismiss = { showCityPicker = false }
        )
    }

    if (showMethodPicker) {
        CalculationMethodDialog(
            currentMethod = prefs.calculationMethod,
            currentMadhhab = prefs.asrMadhhab,
            onSave = { m, a ->
                viewModel.updateCalculationSettings(m, a)
                showMethodPicker = false
            },
            onDismiss = { showMethodPicker = false }
        )
    }

    editingNotificationFor?.let { setting ->
        NotificationSettingDialog(
            setting = setting,
            onSave = { updated ->
                viewModel.updatePrayerNotification(updated)
                editingNotificationFor = null
            },
            onDismiss = { editingNotificationFor = null }
        )
    }
}

@Composable
private fun CityPickerDialog(
    onSelect: (CityOption) -> Unit,
    onDismiss: () -> Unit
) {
    var query by remember { mutableStateOf("") }
    val filtered = remember(query) {
        StaticIslamicData.turkeyCities.filter {
            it.cityName.contains(query, ignoreCase = true) ||
                it.districtName.contains(query, ignoreCase = true)
        }
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Şehir ve İlçe Seçin") },
        text = {
            Column(modifier = Modifier.heightIn(max = 380.dp)) {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    label = { Text("İl veya ilçe ara...") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                LazyColumn {
                    items(filtered) { item ->
                        ListItem(
                            headlineContent = { Text("${item.cityName} - ${item.districtName}") },
                            modifier = Modifier.clickable { onSelect(item) }
                        )
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Kapat") } }
    )
}

@Composable
private fun CalculationMethodDialog(
    currentMethod: CalculationMethod,
    currentMadhhab: AsrMadhhab,
    onSave: (CalculationMethod, AsrMadhhab) -> Unit,
    onDismiss: () -> Unit
) {
    var selectedMethod by remember { mutableStateOf(currentMethod) }
    var selectedMadhhab by remember { mutableStateOf(currentMadhhab) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Hesaplama Yöntemi ve Mezhep") },
        text = {
            LazyColumn(modifier = Modifier.heightIn(max = 400.dp)) {
                item { Text("Hesaplama Yöntemi", fontWeight = FontWeight.Bold) }
                items(CalculationMethod.entries) { m ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth().clickable { selectedMethod = m }
                    ) {
                        RadioButton(selected = selectedMethod == m, onClick = { selectedMethod = m })
                        Text(m.displayName, style = MaterialTheme.typography.bodyMedium)
                    }
                }
                item {
                    Spacer(Modifier.height(10.dp))
                    Text("İkindi Mezhep Tercihi", fontWeight = FontWeight.Bold)
                }
                items(AsrMadhhab.entries) { a ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth().clickable { selectedMadhhab = a }
                    ) {
                        RadioButton(selected = selectedMadhhab == a, onClick = { selectedMadhhab = a })
                        Text(a.displayName, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = { onSave(selectedMethod, selectedMadhhab) }) { Text("Uygula") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("İptal") } }
    )
}

@Composable
private fun NotificationSettingDialog(
    setting: PrayerNotificationSetting,
    onSave: (PrayerNotificationSetting) -> Unit,
    onDismiss: () -> Unit
) {
    var enabled by remember { mutableStateOf(setting.enabled) }
    var sound by remember { mutableStateOf(setting.soundType) }
    var preMin by remember { mutableIntStateOf(setting.preReminderMinutes) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("${setting.prayerName} Bildirim Ayarı") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Bildirim Aktif")
                    Switch(checked = enabled, onCheckedChange = { enabled = it })
                }

                Text("Ses Seçeneği", fontWeight = FontWeight.SemiBold)
                AdhanSoundType.entries.forEach { st ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth().clickable { sound = st }
                    ) {
                        RadioButton(selected = sound == st, onClick = { sound = st })
                        Text(st.displayName)
                    }
                }

                Text("Vakit Öncesi Hatırlatma", fontWeight = FontWeight.SemiBold)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(listOf(0, 5, 10, 15, 30)) { min ->
                        FilterChip(
                            selected = preMin == min,
                            onClick = { preMin = min },
                            label = { Text(if (min == 0) "Kapalı" else "$min dk") }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = { onSave(setting.copy(enabled = enabled, soundType = sound, preReminderMinutes = preMin)) }) {
                Text("Kaydet")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("İptal") } }
    )
}
