package com.ezanvakti.app.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.ezanvakti.app.data.local.AmelRecordEntity
import com.ezanvakti.app.data.local.ReminderEntity
import com.ezanvakti.app.data.local.StaticIslamicData
import com.ezanvakti.app.domain.calc.ZakatCalculator
import com.ezanvakti.app.domain.calc.ZakatInput
import com.ezanvakti.app.ui.theme.NavyDark
import com.ezanvakti.app.ui.theme.OrangePrimary
import com.ezanvakti.app.ui.theme.SuccessGreen
import com.ezanvakti.app.ui.viewmodel.MainViewModel
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun WeatherScreen(viewModel: MainViewModel, onBack: () -> Unit) {
    val prefs by viewModel.prefs.collectAsState()
    val weatherState by viewModel.weatherState.collectAsState()
    val loading by viewModel.weatherLoading.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) { Icon(Icons.Rounded.ArrowBack, contentDescription = "Geri") }
                Text("Hava Durumu • ${prefs.cityName}", style = MaterialTheme.typography.titleLarge)
            }
            IconButton(onClick = { viewModel.loadWeather(forceRefresh = true) }) {
                Icon(Icons.Rounded.Refresh, contentDescription = "Yenile")
            }
        }

        if (loading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
        } else {
            val info = weatherState?.getOrNull()
            if (info == null) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Hava durumu verisi alınamadı.")
                        Button(onClick = { viewModel.loadWeather(forceRefresh = true) }) { Text("Tekrar Dene") }
                    }
                }
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    item {
                        Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = NavyDark)) {
                            Column(modifier = Modifier.fillMaxWidth().padding(20.dp)) {
                                Text(info.conditionText, color = OrangePrimary, style = MaterialTheme.typography.titleMedium)
                                Text("${info.temperatureC}°C", color = Color.White, style = MaterialTheme.typography.displaySmall)
                                Text("Hissedilen: ${info.apparentTempC}°C", color = Color(0xFFB8C4D4))
                                Spacer(Modifier.height(12.dp))
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("Nem: %${info.humidityPercent}", color = Color.White)
                                    Text("Rüzgâr: ${info.windSpeedKmh} km/s", color = Color.White)
                                    Text("Yağış: %${info.precipitationProbPercent}", color = Color.White)
                                }
                            }
                        }
                    }
                    item { Text("5 Günlük Tahmin", style = MaterialTheme.typography.titleMedium) }
                    items(info.dailyForecast) { day ->
                        Card(shape = RoundedCornerShape(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(day.dateIso, fontWeight = FontWeight.SemiBold)
                                    Text(day.conditionText, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Text("Yağış %${day.precipProb}", style = MaterialTheme.typography.labelMedium)
                                Text("${day.minTemp.toInt()}° / ${day.maxTemp.toInt()}°", fontWeight = FontWeight.Bold, color = OrangePrimary)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ZakatScreen(onBack: () -> Unit) {
    var goldGrams by remember { mutableStateOf("0") }
    var goldPrice by remember { mutableStateOf("3100") }
    var silverGrams by remember { mutableStateOf("0") }
    var silverPrice by remember { mutableStateOf("38") }
    var cashTry by remember { mutableStateOf("0") }
    var forexTry by remember { mutableStateOf("0") }
    var tradeTry by remember { mutableStateOf("0") }
    var debtsTry by remember { mutableStateOf("0") }
    var useGoldNisab by remember { mutableStateOf(true) }

    val result = remember(goldGrams, goldPrice, silverGrams, silverPrice, cashTry, forexTry, tradeTry, debtsTry, useGoldNisab) {
        ZakatCalculator.calculate(
            ZakatInput(
                goldGrams = goldGrams.toDoubleOrNull() ?: 0.0,
                goldPricePerGramTry = goldPrice.toDoubleOrNull() ?: 3100.0,
                silverGrams = silverGrams.toDoubleOrNull() ?: 0.0,
                silverPricePerGramTry = silverPrice.toDoubleOrNull() ?: 38.0,
                cashTry = cashTry.toDoubleOrNull() ?: 0.0,
                foreignCurrencyTry = forexTry.toDoubleOrNull() ?: 0.0,
                tradeGoodsTry = tradeTry.toDoubleOrNull() ?: 0.0,
                debtsTry = debtsTry.toDoubleOrNull() ?: 0.0,
                useGoldNisab = useGoldNisab
            )
        )
    }

    val todayStr = remember { LocalDate.now().format(DateTimeFormatter.ofPattern("d MMMM yyyy", Locale("tr", "TR"))) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.Rounded.ArrowBack, contentDescription = "Geri") }
            Text("Zekât Hesaplayıcı", style = MaterialTheme.typography.headlineMedium)
        }

        Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = NavyDark)) {
            Column(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Hesaplama Tarihi: $todayStr • Oran: %2.5 (1/40)", color = Color(0xFFB8C4D4), style = MaterialTheme.typography.labelMedium)
                Text(
                    text = if (result.isEligible) "Verilecek Zekât: ${String.format("%,.2f", result.zakatAmountTry)} TL"
                    else "Nisap sınırının altında (Zekât gerekmiyor)",
                    color = OrangePrimary,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Text("Net Varlık: ${String.format("%,.2f", result.netZakatableTry)} TL", color = Color.White)
                Text("Nisap Eşiği: ${String.format("%,.2f", result.nisabThresholdTry)} TL", color = Color(0xFFB8C4D4))
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(selected = useGoldNisab, onClick = { useGoldNisab = true }, label = { Text("Altın Nisabı (80.18 gr)") })
            FilterChip(selected = !useGoldNisab, onClick = { useGoldNisab = false }, label = { Text("Gümüş Nisabı (561.2 gr)") })
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(value = goldGrams, onValueChange = { goldGrams = it }, label = { Text("Altın (gr)") }, modifier = Modifier.weight(1f))
            OutlinedTextField(value = goldPrice, onValueChange = { goldPrice = it }, label = { Text("Gram Altın (TL)") }, modifier = Modifier.weight(1f))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(value = silverGrams, onValueChange = { silverGrams = it }, label = { Text("Gümüş (gr)") }, modifier = Modifier.weight(1f))
            OutlinedTextField(value = silverPrice, onValueChange = { silverPrice = it }, label = { Text("Gram Gümüş (TL)") }, modifier = Modifier.weight(1f))
        }
        OutlinedTextField(value = cashTry, onValueChange = { cashTry = it }, label = { Text("Nakit Para (TL)") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = forexTry, onValueChange = { forexTry = it }, label = { Text("Döviz Karşılığı (TL)") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = tradeTry, onValueChange = { tradeTry = it }, label = { Text("Ticaret Malları & Alacaklar (TL)") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = debtsTry, onValueChange = { debtsTry = it }, label = { Text("Borçlar (TL)") }, modifier = Modifier.fillMaxWidth())

        Text(
            text = "Not: Zekât, temel ihtiyaçlar ve borçlar düşüldükten sonra nisap miktarına ulaşan ve üzerinden bir kamerî yıl geçen malın %2,5'i (kırkta biri) olarak hesaplanır. Güncel altın/gümüş gram fiyatlarını yukarıdan manuel düzenleyebilirsiniz.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
fun NearbyMosquesScreen(viewModel: MainViewModel, onBack: () -> Unit) {
    val context = LocalContext.current
    val prefs by viewModel.prefs.collectAsState()
    val mosquesState by viewModel.mosquesState.collectAsState()
    val loading by viewModel.mosquesLoading.collectAsState()

    LaunchedEffect(prefs.latitude, prefs.longitude) {
        viewModel.loadNearbyMosques(prefs.latitude, prefs.longitude)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) { Icon(Icons.Rounded.ArrowBack, contentDescription = "Geri") }
                Text("Yakın Camiler", style = MaterialTheme.typography.headlineMedium)
            }
            IconButton(onClick = { viewModel.loadNearbyMosques(prefs.latitude, prefs.longitude) }) {
                Icon(Icons.Rounded.Refresh, contentDescription = "Yenile")
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "Konum: ${prefs.cityName}, ${prefs.districtName} (4 km)",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.weight(1f)
            )
            TextButton(onClick = {
                val uri = Uri.parse("geo:${prefs.latitude},${prefs.longitude}?q=cami")
                context.startActivity(Intent(Intent.ACTION_VIEW, uri))
            }) {
                Icon(Icons.Rounded.Map, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("Haritada Aç")
            }
        }

        if (loading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
        } else {
            val list = mosquesState?.getOrNull()
            if (list == null) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Yakın camiler yüklenemedi. İnternet bağlantınızı kontrol edin.")
                        Button(onClick = { viewModel.loadNearbyMosques(prefs.latitude, prefs.longitude) }) { Text("Tekrar Dene") }
                    }
                }
            } else if (list.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Bu bölgede kayıtlı cami bulunamadı.")
                }
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(list) { mosque ->
                        Card(shape = RoundedCornerShape(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(mosque.name, style = MaterialTheme.typography.titleMedium)
                                    Text(mosque.address, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text("${mosque.distanceMeters.toInt()} m mesafede", style = MaterialTheme.typography.labelMedium, color = OrangePrimary)
                                }
                                IconButton(onClick = {
                                    val uri = Uri.parse("https://www.google.com/maps/dir/?api=1&destination=${mosque.latitude},${mosque.longitude}")
                                    context.startActivity(Intent(Intent.ACTION_VIEW, uri))
                                }) {
                                    Icon(Icons.Rounded.Directions, contentDescription = "Yol Tarifi", tint = OrangePrimary)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun KaabaLiveScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.Rounded.ArrowBack, contentDescription = "Geri") }
            Text("Kâbe Canlı İzleme", style = MaterialTheme.typography.headlineMedium)
        }

        Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = NavyDark)) {
            Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Mescid-i Haram & Mescid-i Nebevî Resmi Yayınları", color = Color.White, style = MaterialTheme.typography.titleLarge)
                Text(
                    "Telif hakları ve yayın güvenliği nedeniyle canlı yayınlar sahte oynatıcı yerine doğrudan resmi ve yetkili yayın kanalları üzerinden açılır.",
                    color = Color(0xFFB8C4D4),
                    style = MaterialTheme.typography.bodyMedium
                )
                Button(
                    onClick = {
                        val uri = Uri.parse("https://www.youtube.com/@MakkahLive/live")
                        context.startActivity(Intent(Intent.ACTION_VIEW, uri))
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Rounded.LiveTv, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Mekke / Kâbe Resmi Canlı Yayını Aç")
                }
                OutlinedButton(
                    onClick = {
                        val uri = Uri.parse("https://www.youtube.com/@MadinahLive/live")
                        context.startActivity(Intent(Intent.ACTION_VIEW, uri))
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Medine / Mescid-i Nebevî Yayınını Aç")
                }
            }
        }
    }
}

@Composable
fun AmelDefteriScreen(viewModel: MainViewModel, onBack: () -> Unit) {
    val todayAmel by viewModel.todayAmel.collectAsState()
    val recentAmel by viewModel.recentAmel.collectAsState()
    val todayIso = remember { LocalDate.now().toString() }
    val current = todayAmel ?: AmelRecordEntity(dateIso = todayIso)

    val dailyPrayersDone = listOf(
        current.sabahDone, current.ogleDone, current.ikindiDone, current.aksamDone, current.yatsiDone
    ).count { it }
    val weeklyPrayersDone = remember(recentAmel) {
        recentAmel.take(7).sumOf { r ->
            listOf(r.sabahDone, r.ogleDone, r.ikindiDone, r.aksamDone, r.yatsiDone).count { it }
        }
    }
    val monthlyPrayersDone = remember(recentAmel) {
        recentAmel.sumOf { r ->
            listOf(r.sabahDone, r.ogleDone, r.ikindiDone, r.aksamDone, r.yatsiDone).count { it }
        }
    }
    val monthlyPages = remember(recentAmel) { recentAmel.sumOf { it.quranPagesRead } }
    val monthlyFasts = remember(recentAmel) { recentAmel.count { it.fastingDone } }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.Rounded.ArrowBack, contentDescription = "Geri") }
            Text("Amel Defteri", style = MaterialTheme.typography.headlineMedium)
        }

        Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
            Column(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Bugün", style = MaterialTheme.typography.labelMedium)
                        Text("$dailyPrayersDone / 5", style = MaterialTheme.typography.titleLarge, color = OrangePrimary)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Haftalık", style = MaterialTheme.typography.labelMedium)
                        Text("$weeklyPrayersDone / 35", style = MaterialTheme.typography.titleLarge)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Aylık", style = MaterialTheme.typography.labelMedium)
                        Text("$monthlyPrayersDone / 150", style = MaterialTheme.typography.titleLarge)
                    }
                }
                HorizontalDivider()
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    Text("Aylık Kur'an: $monthlyPages Sayfa", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                    Text("Oruç: $monthlyFasts Gün", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                }
            }
        }

        Card(shape = RoundedCornerShape(16.dp)) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Bugünkü Namazlarım", style = MaterialTheme.typography.titleMedium)
                val prayers = listOf(
                    "Sabah" to current.sabahDone,
                    "Öğle" to current.ogleDone,
                    "İkindi" to current.ikindiDone,
                    "Akşam" to current.aksamDone,
                    "Yatsı" to current.yatsiDone
                )
                prayers.forEachIndexed { idx, (label, checked) ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(label)
                        Checkbox(checked = checked, onCheckedChange = { c ->
                            val updated = when (idx) {
                                0 -> current.copy(sabahDone = c)
                                1 -> current.copy(ogleDone = c)
                                2 -> current.copy(ikindiDone = c)
                                3 -> current.copy(aksamDone = c)
                                else -> current.copy(yatsiDone = c)
                            }
                            viewModel.saveAmel(updated)
                        })
                    }
                }
            }
        }

        Card(shape = RoundedCornerShape(16.dp)) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Günlük Kur'an & Oruç", style = MaterialTheme.typography.titleMedium)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Okunan Sayfa: ${current.quranPagesRead}")
                    Row {
                        IconButton(onClick = {
                            if (current.quranPagesRead > 0) viewModel.saveAmel(current.copy(quranPagesRead = current.quranPagesRead - 1))
                        }) { Icon(Icons.Rounded.Remove, contentDescription = "Azalt") }
                        IconButton(onClick = {
                            viewModel.saveAmel(current.copy(quranPagesRead = current.quranPagesRead + 1))
                        }) { Icon(Icons.Rounded.Add, contentDescription = "Artır") }
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Bugün Oruç Tuttum")
                    Switch(checked = current.fastingDone, onCheckedChange = { viewModel.saveAmel(current.copy(fastingDone = it)) })
                }
            }
        }
    }
}

@Composable
fun RemindersScreen(viewModel: MainViewModel, onBack: () -> Unit) {
    val reminders by viewModel.reminders.collectAsState()
    var showAdd by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) { Icon(Icons.Rounded.ArrowBack, contentDescription = "Geri") }
                Text("Hatırlatıcılar", style = MaterialTheme.typography.headlineMedium)
            }
            FloatingActionButton(onClick = { showAdd = true }, modifier = Modifier.size(44.dp)) {
                Icon(Icons.Rounded.Add, contentDescription = "Ekle")
            }
        }

        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(reminders) { r ->
                Card(shape = RoundedCornerShape(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(r.title, style = MaterialTheme.typography.titleMedium)
                            Text(
                                "${r.category} • ${String.format("%02d:%02d", r.hour, r.minute)}",
                                style = MaterialTheme.typography.labelMedium,
                                color = OrangePrimary
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Switch(
                                checked = r.enabled,
                                onCheckedChange = { viewModel.saveReminder(r.copy(enabled = it)) }
                            )
                            IconButton(onClick = { viewModel.deleteReminder(r) }) {
                                Icon(Icons.Rounded.DeleteOutline, contentDescription = "Sil")
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAdd) {
        var title by remember { mutableStateOf("") }
        var hour by remember { mutableStateOf("08") }
        var minute by remember { mutableStateOf("00") }
        AlertDialog(
            onDismissRequest = { showAdd = false },
            title = { Text("Yeni Hatırlatıcı") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Başlık") })
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = hour, onValueChange = { hour = it.filter { c -> c.isDigit() } }, label = { Text("Saat (0-23)") }, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = minute, onValueChange = { minute = it.filter { c -> c.isDigit() } }, label = { Text("Dakika") }, modifier = Modifier.weight(1f))
                    }
                }
            },
            confirmButton = {
                Button(
                    enabled = title.isNotBlank(),
                    onClick = {
                        viewModel.saveReminder(
                            ReminderEntity(
                                title = title.trim(),
                                category = "Özel",
                                hour = (hour.toIntOrNull() ?: 8).coerceIn(0, 23),
                                minute = (minute.toIntOrNull() ?: 0).coerceIn(0, 59),
                                enabled = true
                            )
                        )
                        showAdd = false
                    }
                ) { Text("Kaydet") }
            },
            dismissButton = { TextButton(onClick = { showAdd = false }) { Text("İptal") } }
        )
    }
}

@Composable
fun CommunityFeaturesScreen(onBack: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.Rounded.ArrowBack, contentDescription = "Geri") }
            Text("Dua Kardeşliği ve Online Hatim", style = MaterialTheme.typography.titleLarge)
        }

        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(Icons.Rounded.CloudOff, contentDescription = null, tint = OrangePrimary, modifier = Modifier.size(48.dp))
                Text("Sunucu Altyapısı Gerekli (Devre Dışı)", style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center)
                Text(
                    text = "Dua Kardeşliği (dua isteği paylaşma, şikâyet ve moderasyon) ile Online Hatim (çok kullanıcılı cüz paylaşımı ve gerçek zamanlı senkronizasyon) özellikleri güvenli bir sunucu (backend) gerektirir.\n\nSahte çevrimdışı demo sunmamak adına bu modüller şu an devre dışı bırakılmıştır. Uygulamaya kendi Firebase/REST sunucunuzu bağladığınızda aktif edilebilir.",
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}
