package com.ezanvakti.app.ui.screens

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ezanvakti.app.data.local.StaticIslamicData
import com.ezanvakti.app.domain.calc.HijriCalendarHelper
import com.ezanvakti.app.ui.navigation.Screen
import com.ezanvakti.app.ui.theme.NavyDark
import com.ezanvakti.app.ui.theme.NavyMedium
import com.ezanvakti.app.ui.theme.OrangeLight
import com.ezanvakti.app.ui.theme.OrangePrimary
import com.ezanvakti.app.ui.viewmodel.MainViewModel
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun HomeScreen(
    viewModel: MainViewModel,
    onNavigate: (String) -> Unit
) {
    val prefs by viewModel.prefs.collectAsState()
    val todayPrayers by viewModel.todayPrayers.collectAsState()
    val nextPrayer by viewModel.nextPrayerInfo.collectAsState()
    val weatherResult by viewModel.weatherState.collectAsState()

    var showCustomizeDialog by remember { mutableStateOf(false) }

    val today = remember { LocalDate.now() }
    val hijri = remember(today) { HijriCalendarHelper.toHijri(today) }
    val gregorianText = remember(today) {
        today.format(DateTimeFormatter.ofPattern("d MMMM yyyy, EEEE", Locale("tr", "TR")))
    }

    val dayIndex = today.dayOfYear
    val dailyVerse = StaticIslamicData.dailyVerses[dayIndex % StaticIslamicData.dailyVerses.size]
    val dailyHadith = StaticIslamicData.hadiths[dayIndex % StaticIslamicData.hadiths.size]
    val dailyDua = StaticIslamicData.duas[dayIndex % StaticIslamicData.duas.size]
    val dailyZikir = StaticIslamicData.defaultZikirs[dayIndex % StaticIslamicData.defaultZikirs.size]
    val nextReligious = remember(today) { HijriCalendarHelper.nextReligiousDay(today) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Header: City, Date, Search & Customize
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onNavigate(Screen.PrayerTimes.route) }
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Rounded.LocationOn,
                            contentDescription = "Konum",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = "${prefs.cityName}, ${prefs.districtName}",
                            style = MaterialTheme.typography.titleLarge,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Text(
                        text = "$gregorianText • ${hijri.formatted}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Row {
                    IconButton(onClick = { onNavigate(Screen.GlobalSearch.route) }) {
                        Icon(Icons.Rounded.Search, contentDescription = "Ara")
                    }
                    IconButton(onClick = { showCustomizeDialog = true }) {
                        Icon(Icons.Rounded.Tune, contentDescription = "Kartları Düzenle")
                    }
                }
            }
        }

        // Hero Card: Circular Prayer Clock + Countdown
        item {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = NavyDark),
                elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(
                                colors = listOf(NavyDark, NavyMedium)
                            )
                        )
                        .padding(20.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Şu An: ${nextPrayer?.currentPrayerName ?: "-"}",
                                color = OrangeLight,
                                style = MaterialTheme.typography.labelMedium
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "${nextPrayer?.nextPrayerName ?: "..."} Vaktine",
                                color = Color.White,
                                style = MaterialTheme.typography.titleMedium
                            )
                            Spacer(Modifier.height(6.dp))
                            val rem = nextPrayer?.remainingDuration
                            val countdownStr = if (rem != null) {
                                val h = rem.toHours()
                                val m = rem.toMinutes() % 60
                                val s = rem.seconds % 60
                                String.format("%02d:%02d:%02d", h, m, s)
                            } else "--:--:--"

                            Text(
                                text = countdownStr,
                                color = OrangePrimary,
                                fontSize = 32.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = nextPrayer?.let {
                                    "Vakit Saati: ${it.nextPrayerTime.format(DateTimeFormatter.ofPattern("HH:mm"))}"
                                } ?: "",
                                color = Color(0xFFB8C4D4),
                                style = MaterialTheme.typography.labelMedium
                            )
                        }

                        // Circular Prayer Dial
                        CircularPrayerClock(
                            progress = nextPrayer?.progressFraction ?: 0.5f,
                            nextLabel = nextPrayer?.nextPrayerName ?: "",
                            modifier = Modifier.size(116.dp)
                        )
                    }
                }
            }
        }

        // Daily Prayer Times Colored Cards (Active Highlighted)
        item {
            val times = todayPrayers
            val activeName = nextPrayer?.currentPrayerName
            val fmt = remember { DateTimeFormatter.ofPattern("HH:mm") }
            if (times != null) {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(times.asOrderedList()) { (name, time) ->
                        val isActive = name == activeName
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (isActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface
                            ),
                            elevation = CardDefaults.cardElevation(defaultElevation = if (isActive) 4.dp else 1.dp),
                            modifier = Modifier
                                .width(84.dp)
                                .clickable { onNavigate(Screen.PrayerTimes.route) }
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 12.dp, horizontal = 8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = name,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (isActive) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontWeight = if (isActive) FontWeight.Bold else FontWeight.Medium
                                )
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = time.format(fmt),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = if (isActive) Color.White else MaterialTheme.colorScheme.onSurface,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }

        // Customizable Cards
        prefs.homeCardOrder.filterNot { it in prefs.hiddenHomeCards }.forEach { cardId ->
            when (cardId) {
                "QUICK_ACTIONS" -> item(key = cardId) {
                    QuickActionsRow(onNavigate = onNavigate)
                }
                "WEATHER" -> item(key = cardId) {
                    val weather = weatherResult?.getOrNull()
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onNavigate(Screen.Weather.route) }
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    Icons.Rounded.WbSunny,
                                    contentDescription = "Hava Durumu",
                                    tint = OrangePrimary,
                                    modifier = Modifier.size(32.dp)
                                )
                                Spacer(Modifier.width(12.dp))
                                Column {
                                    Text("Hava Durumu • ${prefs.cityName}", style = MaterialTheme.typography.titleMedium)
                                    Text(
                                        text = weather?.let { "${it.conditionText} • Nem %${it.humidityPercent}" }
                                            ?: "Detaylı tahmin için dokunun",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Text(
                                text = weather?.let { "${it.temperatureC.toInt()}°C" } ?: "--°C",
                                style = MaterialTheme.typography.headlineMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
                "RELIGIOUS_DAYS" -> item(key = cardId) {
                    nextReligious?.let { (rel, daysLeft) ->
                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onNavigate(Screen.CalendarRamadan.route) }
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Yaklaşan Dini Gün", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                                    Text(rel.name, style = MaterialTheme.typography.titleMedium)
                                    Text(rel.hijriText, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = MaterialTheme.colorScheme.primary
                                ) {
                                    Text(
                                        text = if (daysLeft == 0L) "Bugün" else "$daysLeft Gün",
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                    )
                                }
                            }
                        }
                    }
                }
                "DAILY_VERSE" -> item(key = cardId) {
                    DailyContentCard(
                        badge = "Günün Ayeti • ${dailyVerse.surahName}, ${dailyVerse.ayahNumber}",
                        arabic = dailyVerse.arabic,
                        turkish = dailyVerse.turkish,
                        onClick = { onNavigate(Screen.Quran.route) }
                    )
                }
                "DAILY_HADITH" -> item(key = cardId) {
                    DailyContentCard(
                        badge = "Günün Hadisi • ${dailyHadith.source}",
                        arabic = dailyHadith.arabic,
                        turkish = dailyHadith.turkish,
                        onClick = { onNavigate(Screen.DuasHadiths.route) }
                    )
                }
                "DAILY_DUA" -> item(key = cardId) {
                    DailyContentCard(
                        badge = "Günün Duası • ${dailyDua.title}",
                        arabic = dailyDua.arabic,
                        turkish = dailyDua.meaning,
                        onClick = { onNavigate(Screen.DuasHadiths.route) }
                    )
                }
                "DAILY_ZIKIR" -> item(key = cardId) {
                    DailyContentCard(
                        badge = "Günün Zikri • ${dailyZikir.title}",
                        arabic = dailyZikir.arabicText,
                        turkish = "${dailyZikir.meaning} (Hedef: ${dailyZikir.defaultTarget})",
                        onClick = { onNavigate(Screen.Zikirmatik.route) }
                    )
                }
            }
        }
    }

    if (showCustomizeDialog) {
        HomeCustomizeDialog(
            order = prefs.homeCardOrder,
            hidden = prefs.hiddenHomeCards,
            onSave = { newOrder, newHidden ->
                viewModel.updateHomeCards(newOrder, newHidden)
                showCustomizeDialog = false
            },
            onDismiss = { showCustomizeDialog = false }
        )
    }
}

@Composable
private fun CircularPrayerClock(
    progress: Float,
    nextLabel: String,
    modifier: Modifier = Modifier
) {
    val now = LocalTime.now()
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokeWidth = 10.dp.toPx()
            val diameter = size.minDimension - strokeWidth
            val topLeft = Offset(strokeWidth / 2f, strokeWidth / 2f)

            drawArc(
                color = Color(0xFF28384F),
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = topLeft,
                size = Size(diameter, diameter),
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )

            drawArc(
                color = OrangePrimary,
                startAngle = -90f,
                sweepAngle = 360f * progress,
                useCenter = false,
                topLeft = topLeft,
                size = Size(diameter, diameter),
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )

            // Hour/minute hand indicator
            val angleRad = Math.toRadians((progress * 360.0) - 90.0)
            val radius = diameter / 2f
            val center = Offset(size.width / 2f, size.height / 2f)
            val dotPos = Offset(
                center.x + (radius * cos(angleRad)).toFloat(),
                center.y + (radius * sin(angleRad)).toFloat()
            )
            drawCircle(color = Color.White, radius = 5.dp.toPx(), center = dotPos)
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = now.format(DateTimeFormatter.ofPattern("HH:mm")),
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp
            )
            Text(
                text = nextLabel,
                color = OrangeLight,
                fontSize = 11.sp
            )
        }
    }
}

@Composable
private fun QuickActionsRow(onNavigate: (String) -> Unit) {
    data class QuickItem(val title: String, val icon: ImageVector, val route: String)
    val itemsList = listOf(
        QuickItem("Zikirmatik", Icons.Rounded.TouchApp, Screen.Zikirmatik.route),
        QuickItem("Dualar", Icons.Rounded.MenuBook, Screen.DuasHadiths.route),
        QuickItem("99 İsim", Icons.Rounded.AutoAwesome, Screen.Esma.route),
        QuickItem("Ramazan", Icons.Rounded.NightsStay, Screen.CalendarRamadan.route),
        QuickItem("Amel Defteri", Icons.Rounded.CheckCircle, Screen.AmelDefteri.route),
        QuickItem("Camiler", Icons.Rounded.Mosque, Screen.NearbyMosques.route),
        QuickItem("Zekât", Icons.Rounded.Calculate, Screen.Zakat.route),
        QuickItem("Kâbe Canlı", Icons.Rounded.LiveTv, Screen.KaabaLive.route)
    )

    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        items(itemsList) { item ->
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .width(74.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .clickable { onNavigate(item.route) }
                    .padding(vertical = 8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(item.icon, contentDescription = item.title, tint = MaterialTheme.colorScheme.primary)
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.labelMedium,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun DailyContentCard(
    badge: String,
    arabic: String,
    turkish: String,
    onClick: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize()
            .clickable(onClick = onClick)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = badge,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = arabic,
                fontSize = 19.sp,
                lineHeight = 30.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.End
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = turkish,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun HomeCustomizeDialog(
    order: List<String>,
    hidden: Set<String>,
    onSave: (List<String>, Set<String>) -> Unit,
    onDismiss: () -> Unit
) {
    val labels = mapOf(
        "QUICK_ACTIONS" to "Hızlı Erişim Butonları",
        "WEATHER" to "Hava Durumu Kartı",
        "RELIGIOUS_DAYS" to "Dini Günlere Kalan Süre",
        "DAILY_VERSE" to "Günün Ayeti",
        "DAILY_HADITH" to "Günün Hadisi",
        "DAILY_DUA" to "Günün Duası",
        "DAILY_ZIKIR" to "Günün Zikri"
    )
    var currentOrder by remember { mutableStateOf(order) }
    var currentHidden by remember { mutableStateOf(hidden) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Ana Ekran Kartlarını Düzenle") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                currentOrder.forEachIndexed { idx, key ->
                    val visible = key !in currentHidden
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Checkbox(
                                checked = visible,
                                onCheckedChange = { checked ->
                                    currentHidden = if (checked) currentHidden - key else currentHidden + key
                                }
                            )
                            Text(labels[key] ?: key, style = MaterialTheme.typography.bodyMedium)
                        }
                        Row {
                            IconButton(
                                enabled = idx > 0,
                                onClick = {
                                    val mutable = currentOrder.toMutableList()
                                    val tmp = mutable[idx - 1]
                                    mutable[idx - 1] = mutable[idx]
                                    mutable[idx] = tmp
                                    currentOrder = mutable
                                }
                            ) { Icon(Icons.Rounded.KeyboardArrowUp, contentDescription = "Yukarı") }
                            IconButton(
                                enabled = idx < currentOrder.lastIndex,
                                onClick = {
                                    val mutable = currentOrder.toMutableList()
                                    val tmp = mutable[idx + 1]
                                    mutable[idx + 1] = mutable[idx]
                                    mutable[idx] = tmp
                                    currentOrder = mutable
                                }
                            ) { Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = "Aşağı") }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = { onSave(currentOrder, currentHidden) }) { Text("Kaydet") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("İptal") }
        }
    )
}
