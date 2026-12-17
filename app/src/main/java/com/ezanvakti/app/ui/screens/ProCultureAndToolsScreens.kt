package com.ezanvakti.app.ui.screens

import android.Manifest
import android.annotation.SuppressLint
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.hardware.camera2.CameraCaptureSession
import android.hardware.camera2.CameraDevice
import android.hardware.camera2.CameraManager
import android.net.Uri
import android.speech.RecognizerIntent
import android.view.SurfaceHolder
import android.view.SurfaceView
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.ezanvakti.app.data.local.*
import com.ezanvakti.app.domain.calc.HijriCalendarHelper
import com.ezanvakti.app.domain.calc.QiblaCalculator
import com.ezanvakti.app.ui.theme.NavyDark
import com.ezanvakti.app.ui.theme.OrangePrimary
import com.ezanvakti.app.ui.theme.SuccessGreen
import com.ezanvakti.app.ui.viewmodel.MainViewModel
import com.ezanvakti.app.ui.viewmodel.ProViewModel
import kotlinx.coroutines.delay
import java.time.Duration
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.math.sqrt

@Composable
fun QuizScreen(proVm: ProViewModel, onBack: () -> Unit) {
    val scores by proVm.quizScores.collectAsState()
    var selectedCategory by remember { mutableStateOf("Tümü") }
    var selectedDifficulty by remember { mutableStateOf("Kolay") }
    var timedMode by remember { mutableStateOf(false) }
    var started by remember { mutableStateOf(false) }

    var questions by remember { mutableStateOf<List<QuizQuestion>>(emptyList()) }
    var qIndex by remember { mutableIntStateOf(0) }
    var selectedOption by remember { mutableStateOf<Int?>(null) }
    var correctCount by remember { mutableIntStateOf(0) }
    var secondsLeft by remember { mutableIntStateOf(20) }
    var finished by remember { mutableStateOf(false) }

    LaunchedEffect(started, qIndex, selectedOption, timedMode, finished) {
        if (started && !finished && timedMode && selectedOption == null) {
            secondsLeft = 20
            while (secondsLeft > 0 && selectedOption == null) {
                delay(1000L)
                secondsLeft--
            }
            if (secondsLeft == 0 && selectedOption == null) {
                selectedOption = -1 // time up
            }
        }
    }

    val totalPoints = remember(scores) { scores.sumOf { it.points } }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.Rounded.ArrowBack, contentDescription = "Geri") }
            Text("İslami Bilgi Yarışması", style = MaterialTheme.typography.headlineMedium)
        }

        if (!started) {
            Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = NavyDark)) {
                Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                    Text("Toplam Puan: $totalPoints", color = OrangePrimary, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    val badge = when {
                        totalPoints >= 500 -> "Rozet: İlim Talibi Üstadı"
                        totalPoints >= 200 -> "Rozet: Gayretli Öğrenci"
                        else -> "Rozet: Başlangıç"
                    }
                    Text(badge, color = Color.White, style = MaterialTheme.typography.bodyMedium)
                }
            }

            Text("Kategori", fontWeight = FontWeight.Bold)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(ProIslamicCatalogs.quizCategories) { cat ->
                    FilterChip(selected = selectedCategory == cat, onClick = { selectedCategory = cat }, label = { Text(cat) })
                }
            }

            Text("Seviye", fontWeight = FontWeight.Bold)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Kolay", "Orta", "Zor").forEach { d ->
                    FilterChip(selected = selectedDifficulty == d, onClick = { selectedDifficulty = d }, label = { Text(d) })
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                Text("Süreli Yarışma Modu (20 sn/soru)")
                Switch(checked = timedMode, onCheckedChange = { timedMode = it })
            }

            Button(
                onClick = {
                    val pool = ProIslamicCatalogs.quizQuestions.filter {
                        (selectedCategory == "Tümü" || it.category == selectedCategory)
                    }.shuffled().take(6)
                    questions = if (pool.isNotEmpty()) pool else ProIslamicCatalogs.quizQuestions.shuffled().take(6)
                    qIndex = 0; correctCount = 0; selectedOption = null; finished = false; started = true
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Yarışmaya Başla")
            }

            if (scores.isNotEmpty()) {
                Text("Son Skorlar", style = MaterialTheme.typography.titleMedium)
                LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(scores.take(10)) { s ->
                        Card(shape = RoundedCornerShape(12.dp)) {
                            ListItem(
                                headlineContent = { Text("${s.category} (${s.difficulty})") },
                                supportingContent = { Text("${s.correctCount}/${s.totalCount} Doğru") },
                                trailingContent = { Text("+${s.points} Puan", color = OrangePrimary, fontWeight = FontWeight.Bold) }
                            )
                        }
                    }
                }
            }
        } else if (finished) {
            Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
                Column(modifier = Modifier.fillMaxWidth().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Icon(Icons.Rounded.EmojiEvents, contentDescription = null, tint = OrangePrimary, modifier = Modifier.size(56.dp))
                    Text("Yarışma Tamamlandı!", style = MaterialTheme.typography.headlineMedium)
                    Text("$correctCount / ${questions.size} Doğru", style = MaterialTheme.typography.titleLarge, color = OrangePrimary)
                    Button(onClick = { started = false }) { Text("Menüye Dön") }
                }
            }
        } else {
            val q = questions[qIndex]
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Soru ${qIndex + 1} / ${questions.size} • ${q.category}", style = MaterialTheme.typography.labelMedium, color = OrangePrimary)
                if (timedMode) Text("${secondsLeft} sn", fontWeight = FontWeight.Bold, color = if (secondsLeft <= 5) Color.Red else OrangePrimary)
            }
            Card(shape = RoundedCornerShape(18.dp)) {
                Text(q.question, style = MaterialTheme.typography.titleLarge, modifier = Modifier.padding(18.dp))
            }
            q.options.forEachIndexed { idx, opt ->
                val isSelected = selectedOption == idx
                val isCorrect = idx == q.correctIndex
                val bgColor = when {
                    selectedOption == null -> MaterialTheme.colorScheme.surface
                    isCorrect -> SuccessGreen.copy(alpha = 0.2f)
                    isSelected -> Color.Red.copy(alpha = 0.2f)
                    else -> MaterialTheme.colorScheme.surface
                }
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = bgColor),
                    modifier = Modifier.fillMaxWidth().clickable(enabled = selectedOption == null) {
                        selectedOption = idx
                        if (idx == q.correctIndex) correctCount++
                    }
                ) {
                    Text(opt, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.padding(14.dp))
                }
            }
            if (selectedOption != null) {
                Card(shape = RoundedCornerShape(14.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(if (selectedOption == q.correctIndex) "Doğru!" else "Açıklama:", fontWeight = FontWeight.Bold)
                        Text(q.explanation, style = MaterialTheme.typography.bodyMedium)
                        Text("Kaynak: ${q.source}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                    }
                }
                Button(
                    onClick = {
                        if (qIndex < questions.lastIndex) {
                            qIndex++; selectedOption = null
                        } else {
                            proVm.saveQuizScore(selectedCategory, selectedDifficulty, correctCount, questions.size)
                            finished = true
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(if (qIndex < questions.lastIndex) "Sonraki Soru" else "Sonucu Gör")
                }
            }
        }
    }
}

@Composable
fun IslamicHistoryScreen(proVm: ProViewModel, onBack: () -> Unit) {
    val favs by proVm.historyFavorites.collectAsState()
    val favSet = remember(favs) { favs.map { it.itemId }.toSet() }
    var category by remember { mutableStateOf("Tümü") }
    var query by remember { mutableStateOf("") }
    var selected by remember { mutableStateOf<HistoryEntry?>(null) }

    val filtered = remember(category, query) {
        ProIslamicCatalogs.historyEntries.filter {
            (category == "Tümü" || it.category == category) &&
                (it.title.contains(query, ignoreCase = true) || it.summary.contains(query, ignoreCase = true))
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.Rounded.ArrowBack, contentDescription = "Geri") }
            Text("İslam Tarihi & Peygamberler", style = MaterialTheme.typography.titleLarge)
        }
        OutlinedTextField(
            value = query, onValueChange = { query = it },
            placeholder = { Text("Konu veya isim ara...") },
            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
            singleLine = true, modifier = Modifier.fillMaxWidth()
        )
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            items(listOf("Tümü", "Peygamberler", "Sahabeler", "Olaylar", "Medeniyet")) { c ->
                FilterChip(selected = category == c, onClick = { category = c }, label = { Text(c) })
            }
        }
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(filtered) { item ->
                val isFav = item.id in favSet
                Card(shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth().clickable { selected = item }) {
                    ListItem(
                        headlineContent = { Text(item.title, fontWeight = FontWeight.SemiBold) },
                        supportingContent = { Text("${item.period} • ${item.certaintyLabel}\n${item.summary}") },
                        trailingContent = {
                            IconButton(onClick = { proVm.toggleHistoryFavorite(item, isFav) }) {
                                Icon(
                                    if (isFav) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                    contentDescription = "Favori",
                                    tint = if (isFav) OrangePrimary else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    )
                }
            }
        }
    }

    selected?.let { item ->
        AlertDialog(
            onDismissRequest = { selected = null },
            title = { Text(item.title) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Dönem: ${item.period}", style = MaterialTheme.typography.labelMedium, color = OrangePrimary)
                    Text("Güvenilirlik: ${item.certaintyLabel}", style = MaterialTheme.typography.labelMedium)
                    Text(item.detail, style = MaterialTheme.typography.bodyMedium)
                    Text("Kaynak: ${item.source}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                }
            },
            confirmButton = { Button(onClick = { selected = null }) { Text("Kapat") } }
        )
    }
}

@SuppressLint("MissingPermission")
@Composable
fun QiblaArScreen(mainVm: MainViewModel, onBack: () -> Unit) {
    val context = LocalContext.current
    val prefs by mainVm.prefs.collectAsState()
    val qiblaBearing = remember(prefs.latitude, prefs.longitude) {
        QiblaCalculator.calculateQiblaBearing(prefs.latitude, prefs.longitude).toFloat()
    }
    var hasCameraPerm by remember {
        mutableStateOf(ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED)
    }
    val camLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { hasCameraPerm = it }

    val sensorManager = remember { context.getSystemService(Context.SENSOR_SERVICE) as SensorManager }
    var azimuth by remember { mutableFloatStateOf(0f) }
    var magneticWarning by remember { mutableStateOf(false) }

    DisposableEffect(Unit) {
        val gravity = FloatArray(3)
        val geomagnetic = FloatArray(3)
        var hasG = false; var hasM = false
        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                if (event.sensor.type == Sensor.TYPE_ACCELEROMETER) {
                    System.arraycopy(event.values, 0, gravity, 0, 3); hasG = true
                } else if (event.sensor.type == Sensor.TYPE_MAGNETIC_FIELD) {
                    System.arraycopy(event.values, 0, geomagnetic, 0, 3); hasM = true
                    val fieldStrength = sqrt(event.values[0] * event.values[0] + event.values[1] * event.values[1] + event.values[2] * event.values[2])
                    magneticWarning = fieldStrength > 70f || fieldStrength < 20f
                }
                if (hasG && hasM) {
                    val r = FloatArray(9); val iMat = FloatArray(9)
                    if (SensorManager.getRotationMatrix(r, iMat, gravity, geomagnetic)) {
                        val ori = FloatArray(3)
                        SensorManager.getOrientation(r, ori)
                        azimuth = (Math.toDegrees(ori[0].toDouble()).toFloat() + 360f) % 360f
                    }
                }
            }
            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
        }
        sensorManager.registerListener(listener, sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER), SensorManager.SENSOR_DELAY_UI)
        sensorManager.registerListener(listener, sensorManager.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD), SensorManager.SENSOR_DELAY_UI)
        onDispose { sensorManager.unregisterListener(listener) }
    }

    val diff = ((qiblaBearing - azimuth + 540f) % 360f) - 180f
    val smoothDiff by animateFloatAsState(targetValue = diff, label = "arDiff")
    val aligned = abs(diff) <= 6f

    Box(modifier = Modifier.fillMaxSize().background(Color.Black)) {
        if (hasCameraPerm) {
            AndroidView(
                factory = { ctx ->
                    SurfaceView(ctx).apply {
                        holder.addCallback(object : SurfaceHolder.Callback {
                            private var cameraDevice: CameraDevice? = null
                            override fun surfaceCreated(holder: SurfaceHolder) {
                                runCatching {
                                    val cm = ctx.getSystemService(Context.CAMERA_SERVICE) as CameraManager
                                    val camId = cm.cameraIdList.firstOrNull() ?: return
                                    cm.openCamera(camId, object : CameraDevice.StateCallback() {
                                        override fun onOpened(camera: CameraDevice) {
                                            cameraDevice = camera
                                            val req = camera.createCaptureRequest(CameraDevice.TEMPLATE_PREVIEW).apply {
                                                addTarget(holder.surface)
                                            }
                                            @Suppress("DEPRECATION")
                                            camera.createCaptureSession(listOf(holder.surface), object : CameraCaptureSession.StateCallback() {
                                                override fun onConfigured(session: CameraCaptureSession) {
                                                    runCatching { session.setRepeatingRequest(req.build(), null, null) }
                                                }
                                                override fun onConfigureFailed(session: CameraCaptureSession) {}
                                            }, null)
                                        }
                                        override fun onDisconnected(camera: CameraDevice) { camera.close() }
                                        override fun onError(camera: CameraDevice, error: Int) { camera.close() }
                                    }, null)
                                }
                            }
                            override fun surfaceChanged(holder: SurfaceHolder, format: Int, width: Int, height: Int) {}
                            override fun surfaceDestroyed(holder: SurfaceHolder) {
                                runCatching { cameraDevice?.close(); cameraDevice = null }
                            }
                        })
                    }
                },
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Column(
                modifier = Modifier.align(Alignment.Center).padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("AR Kıble görünümü için kamera izni gereklidir.", color = Color.White, textAlign = TextAlign.Center)
                Button(onClick = { camLauncher.launch(Manifest.permission.CAMERA) }) { Text("Kamera İzni Ver") }
            }
        }

        // Top Bar
        Row(
            modifier = Modifier.fillMaxWidth().padding(12.dp).align(Alignment.TopCenter),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) { Icon(Icons.Rounded.ArrowBack, contentDescription = "Geri", tint = Color.White) }
            Surface(shape = RoundedCornerShape(12.dp), color = NavyDark.copy(alpha = 0.8f)) {
                Text(
                    "Kıble: ${qiblaBearing.roundToInt()}° | Pusula: ${azimuth.roundToInt()}°",
                    color = Color.White, modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }
        }

        // AR Directional Marker
        Column(
            modifier = Modifier.align(Alignment.Center).offset(x = (smoothDiff * 2.2f).coerceIn(-130f, 130f).dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = if (aligned) SuccessGreen.copy(alpha = 0.9f) else OrangePrimary.copy(alpha = 0.9f)
            ) {
                Column(modifier = Modifier.padding(14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("🕋", fontSize = 32.sp)
                    Text(
                        if (aligned) "KIBLE YÖNÜ" else if (diff > 0) "SAĞA DÖNÜN →" else "← SOLA DÖNÜN",
                        color = Color.White, fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // Bottom warning/calibration bar
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = NavyDark.copy(alpha = 0.85f),
            modifier = Modifier.align(Alignment.BottomCenter).padding(16.dp).fillMaxWidth()
        ) {
            Text(
                text = if (magneticWarning) "⚠ Manyetik parazit algılandı! Telefonu metal/elektronik eşyalardan uzaklaştırıp 8 çizin."
                else "Kalibrasyon: Telefonu dik tutun ve Kâbe işaretini ortalayın (${prefs.cityName}).",
                color = if (magneticWarning) OrangePrimary else Color.White,
                modifier = Modifier.padding(12.dp),
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun FamilyCalendarScreen(proVm: ProViewModel, onBack: () -> Unit) {
    val profiles by proVm.familyProfiles.collectAsState()
    val weekLogs by proVm.familyLogsWeek.collectAsState()
    var showAdd by remember { mutableStateOf(false) }
    val todayIso = remember { LocalDate.now().toString() }

    Column(
        modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) { Icon(Icons.Rounded.ArrowBack, contentDescription = "Geri") }
                Text("Aile İbadet Takvimi", style = MaterialTheme.typography.headlineMedium)
            }
            FloatingActionButton(onClick = { showAdd = true }, modifier = Modifier.size(44.dp)) {
                Icon(Icons.Rounded.PersonAdd, contentDescription = "Profil Ekle")
            }
        }

        Text(
            "Gizlilik: Tüm aile profilleri yalnızca bu cihazda (Room) saklanır; izniniz olmadan dışarıya gönderilmez.",
            style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            if (profiles.isEmpty()) {
                item { Text("Henüz aile profili oluşturulmadı. + butonuyla yetişkin veya çocuk profili ekleyin.", color = MaterialTheme.colorScheme.onSurfaceVariant) }
            }
            items(profiles) { p ->
                val todayLog = weekLogs.firstOrNull { it.profileId == p.id && it.dateIso == todayIso }
                    ?: FamilyDailyLogEntity(p.id, todayIso)
                val weeklyPrayers = weekLogs.filter { it.profileId == p.id }.sumOf { it.prayersDone }
                Card(shape = RoundedCornerShape(16.dp)) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("${p.name} ${if (p.isChild) "(Çocuk)" else ""}", style = MaterialTheme.typography.titleMedium, color = OrangePrimary)
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("Haftalık: $weeklyPrayers vakit", style = MaterialTheme.typography.labelMedium)
                                IconButton(onClick = { proVm.deleteFamilyProfile(p) }) { Icon(Icons.Rounded.DeleteOutline, contentDescription = "Sil") }
                            }
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("Bugünkü Namaz: ${todayLog.prayersDone}/${p.dailyPrayerGoal}")
                            Row {
                                IconButton(onClick = { if (todayLog.prayersDone > 0) proVm.upsertFamilyLog(todayLog.copy(prayersDone = todayLog.prayersDone - 1)) }) { Icon(Icons.Rounded.Remove, contentDescription = null) }
                                IconButton(onClick = { if (todayLog.prayersDone < 5) proVm.upsertFamilyLog(todayLog.copy(prayersDone = todayLog.prayersDone + 1)) }) { Icon(Icons.Rounded.Add, contentDescription = null) }
                            }
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("Oruç")
                            Switch(checked = todayLog.fasted, onCheckedChange = { proVm.upsertFamilyLog(todayLog.copy(fasted = it)) })
                        }
                    }
                }
            }
        }
    }

    if (showAdd) {
        var name by remember { mutableStateOf("") }
        var isChild by remember { mutableStateOf(false) }
        AlertDialog(
            onDismissRequest = { showAdd = false },
            title = { Text("Aile Profili Ekle") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("İsim") })
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = isChild, onCheckedChange = { isChild = it })
                        Text("Çocuk Profili (Sade Hedefler)")
                    }
                }
            },
            confirmButton = {
                Button(enabled = name.isNotBlank(), onClick = { proVm.addFamilyProfile(name, isChild); showAdd = false }) { Text("Ekle") }
            },
            dismissButton = { TextButton(onClick = { showAdd = false }) { Text("İptal") } }
        )
    }
}

@Composable
fun RamadanCenterScreen(mainVm: MainViewModel, proVm: ProViewModel, onBack: () -> Unit) {
    val todayPrayers by mainVm.todayPrayers.collectAsState()
    val cuzList by proVm.mukabeleCuz.collectAsState()
    val mergedCuz = remember(cuzList) {
        val map = cuzList.associateBy { it.cuzNumber }
        (1..30).map { map[it] ?: MukabeleCuzEntity(it) }
    }
    val completedCount = mergedCuz.count { it.completed }
    val progress = completedCount / 30f
    val kadir = HijriCalendarHelper.getReligiousDays().firstOrNull { it.name.contains("Kadir") }
    val daysToKadir = kadir?.let { ChronoUnit.DAYS.between(LocalDate.now(), it.date) } ?: 0L

    Column(
        modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.Rounded.ArrowBack, contentDescription = "Geri") }
            Text("Ramazan & Mukabele", style = MaterialTheme.typography.headlineMedium)
        }
        Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = NavyDark)) {
            Column(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Hatim İlerlemesi: $completedCount / 30 Cüz (%${(progress * 100).toInt()})", color = OrangePrimary, style = MaterialTheme.typography.titleMedium)
                LinearProgressIndicator(progress = { progress }, color = OrangePrimary, modifier = Modifier.fillMaxWidth())
                val fmt = DateTimeFormatter.ofPattern("HH:mm")
                todayPrayers?.let {
                    Text("İmsak: ${it.imsak.format(fmt)} • İftar: ${it.aksam.format(fmt)}", color = Color.White)
                }
                if (daysToKadir >= 0) Text("Kadir Gecesi'ne Kalan: $daysToKadir Gün", color = Color(0xFFB8C4D4))
            }
        }

        Text("Mukabele Cüz Takibi (Dokunarak İşaretleyin)", style = MaterialTheme.typography.titleMedium)
        LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            items(mergedCuz.chunked(3)) { rowItems ->
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    rowItems.forEach { cuz ->
                        FilterChip(
                            selected = cuz.completed,
                            onClick = { proVm.toggleMukabeleCuz(cuz) },
                            label = { Text("${cuz.cuzNumber}. Cüz") },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun HalalPlacesScreen(mainVm: MainViewModel, proVm: ProViewModel, onBack: () -> Unit) {
    val context = LocalContext.current
    val prefs by mainVm.prefs.collectAsState()
    val mosquesRes by proVm.mosques.collectAsState()
    val restRes by proVm.restaurants.collectAsState()
    val favPlaces by proVm.favoritePlaces.collectAsState()
    val loading by proVm.placesLoading.collectAsState()
    var tab by remember { mutableIntStateOf(0) } // 0: Restoranlar, 1: Camiler, 2: Favoriler

    LaunchedEffect(prefs.latitude, prefs.longitude) {
        proVm.loadPlaces(prefs.latitude, prefs.longitude)
    }

    Column(
        modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) { Icon(Icons.Rounded.ArrowBack, contentDescription = "Geri") }
                Text("Cami & Helal Mekanlar", style = MaterialTheme.typography.titleLarge)
            }
            IconButton(onClick = { proVm.loadPlaces(prefs.latitude, prefs.longitude) }) { Icon(Icons.Rounded.Refresh, contentDescription = "Yenile") }
        }
        TabRow(selectedTabIndex = tab) {
            Tab(selected = tab == 0, onClick = { tab = 0 }, text = { Text("Restoranlar") })
            Tab(selected = tab == 1, onClick = { tab = 1 }, text = { Text("Camiler") })
            Tab(selected = tab == 2, onClick = { tab = 2 }, text = { Text("Favoriler (${favPlaces.size})") })
        }
        if (loading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
        } else when (tab) {
            0 -> {
                val list = restRes?.getOrNull()
                if (list.isNullOrEmpty()) {
                    Text("Restoran verisi yüklenemedi veya bölgede kayıt bulunamadı.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                } else {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(list) { r ->
                            val pid = "R_${r.name}_${r.latitude}"
                            val isFav = favPlaces.any { it.placeId == pid }
                            Card(shape = RoundedCornerShape(14.dp)) {
                                ListItem(
                                    headlineContent = { Text(r.name, fontWeight = FontWeight.SemiBold) },
                                    supportingContent = {
                                        Text("${r.halalLabel}\n${r.address} • ${r.distanceMeters.toInt()} m${if (r.phone.isNotBlank()) " • ${r.phone}" else ""}")
                                    },
                                    trailingContent = {
                                        Row {
                                            IconButton(onClick = {
                                                proVm.toggleFavoritePlace(SavedPlaceFavoriteEntity(pid, r.name, "RESTORAN", r.address, r.latitude, r.longitude, r.halalLabel), isFav)
                                            }) {
                                                Icon(if (isFav) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder, contentDescription = "Favori", tint = OrangePrimary)
                                            }
                                            IconButton(onClick = {
                                                val uri = Uri.parse("https://www.google.com/maps/dir/?api=1&destination=${r.latitude},${r.longitude}")
                                                context.startActivity(Intent(Intent.ACTION_VIEW, uri))
                                            }) { Icon(Icons.Rounded.Directions, contentDescription = "Yol Tarifi", tint = OrangePrimary) }
                                        }
                                    }
                                )
                            }
                        }
                    }
                }
            }
            1 -> {
                val list = mosquesRes?.getOrNull()
                if (list.isNullOrEmpty()) {
                    Text("Cami verisi yüklenemedi veya bölgede kayıt bulunamadı.")
                } else {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(list) { m ->
                            val pid = "M_${m.name}_${m.latitude}"
                            val isFav = favPlaces.any { it.placeId == pid }
                            Card(shape = RoundedCornerShape(14.dp)) {
                                ListItem(
                                    headlineContent = { Text(m.name, fontWeight = FontWeight.SemiBold) },
                                    supportingContent = { Text("${m.address} • ${m.distanceMeters.toInt()} m") },
                                    trailingContent = {
                                        Row {
                                            IconButton(onClick = {
                                                proVm.toggleFavoritePlace(SavedPlaceFavoriteEntity(pid, m.name, "CAMI", m.address, m.latitude, m.longitude, ""), isFav)
                                            }) { Icon(if (isFav) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder, contentDescription = "Favori", tint = OrangePrimary) }
                                            IconButton(onClick = {
                                                val uri = Uri.parse("https://www.google.com/maps/dir/?api=1&destination=${m.latitude},${m.longitude}")
                                                context.startActivity(Intent(Intent.ACTION_VIEW, uri))
                                            }) { Icon(Icons.Rounded.Directions, contentDescription = "Yol Tarifi", tint = OrangePrimary) }
                                        }
                                    }
                                )
                            }
                        }
                    }
                }
            }
            2 -> {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(favPlaces) { fp ->
                        Card(shape = RoundedCornerShape(14.dp)) {
                            ListItem(
                                headlineContent = { Text("${fp.name} (${fp.placeType})") },
                                supportingContent = { Text(fp.address) },
                                trailingContent = {
                                    IconButton(onClick = { proVm.toggleFavoritePlace(fp, true) }) {
                                        Icon(Icons.Rounded.DeleteOutline, contentDescription = "Kaldır")
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun VoiceDuaScreen(proVm: ProViewModel, onBack: () -> Unit) {
    val logs by proVm.voiceDuaLogs.collectAsState()
    var lang by remember { mutableStateOf("tr-TR") }
    var text by remember { mutableStateOf("") }

    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { res ->
        if (res.resultCode == Activity.RESULT_OK) {
            val spoken = res.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull()
            if (!spoken.isNullOrBlank()) text = spoken
        }
    }

    val matchedDuas = remember(text) {
        if (text.length < 3) emptyList()
        else StaticIslamicData.duas.filter {
            it.title.contains(text, ignoreCase = true) ||
                it.meaning.contains(text, ignoreCase = true) ||
                it.transliteration.contains(text, ignoreCase = true)
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.Rounded.ArrowBack, contentDescription = "Geri") }
            Text("Sesli Dua Tanıma", style = MaterialTheme.typography.headlineMedium)
        }
        Text(
            "Mikrofon izni yalnızca dinleme başlatıldığında kullanılır. Ses kayıtları izniniz olmadan saklanmaz.",
            style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(selected = lang == "tr-TR", onClick = { lang = "tr-TR" }, label = { Text("Türkçe") })
            FilterChip(selected = lang == "ar-SA", onClick = { lang = "ar-SA" }, label = { Text("Arapça") })
        }
        Button(
            onClick = {
                val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                    putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                    putExtra(RecognizerIntent.EXTRA_LANGUAGE, lang)
                    putExtra(RecognizerIntent.EXTRA_PROMPT, "Duanızı okuyun...")
                }
                runCatching { launcher.launch(intent) }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(Icons.Rounded.Mic, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text("Sesli Okumayı Başlat")
        }
        OutlinedTextField(
            value = text, onValueChange = { text = it },
            label = { Text("Tanınan Dua Metni (Düzenleyebilirsiniz)") },
            modifier = Modifier.fillMaxWidth()
        )
        Button(
            enabled = text.isNotBlank(),
            onClick = { proVm.saveVoiceDuaLog(text, lang); text = "" }
        ) { Text("Kaydı Sakla") }

        if (matchedDuas.isNotEmpty()) {
            Text("Dua Kütüphanesinde Eşleşenler", style = MaterialTheme.typography.titleMedium, color = OrangePrimary)
            matchedDuas.forEach { d ->
                Card(shape = RoundedCornerShape(12.dp)) {
                    ListItem(headlineContent = { Text(d.title) }, supportingContent = { Text(d.meaning, maxLines = 2) })
                }
            }
        }
        Text("Kayıtlı Sesli Dualar", style = MaterialTheme.typography.titleMedium)
        LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            items(logs) { log ->
                Card(shape = RoundedCornerShape(12.dp)) {
                    ListItem(
                        headlineContent = { Text(log.text) },
                        supportingContent = { Text("Dil: ${log.languageCode}") },
                        trailingContent = { IconButton(onClick = { proVm.deleteVoiceDuaLog(log) }) { Icon(Icons.Rounded.DeleteOutline, contentDescription = "Sil") } }
                    )
                }
            }
        }
    }
}

@Composable
fun StatisticsExportScreen(mainVm: MainViewModel, proVm: ProViewModel, onBack: () -> Unit) {
    val context = LocalContext.current
    val recentAmel by mainVm.recentAmel.collectAsState()
    val zikirRecords by mainVm.zikirRecords.collectAsState()
    val kazaDebts by proVm.kazaDebts.collectAsState()
    val memItems by proVm.memorizationItems.collectAsState()

    val last7Days = remember(recentAmel) {
        (6 downTo 0).map { offset ->
            val iso = LocalDate.now().minusDays(offset.toLong()).toString()
            val rec = recentAmel.firstOrNull { it.dateIso == iso }
            val count = rec?.let { listOf(it.sabahDone, it.ogleDone, it.ikindiDone, it.aksamDone, it.yatsiDone).count { d -> d } } ?: 0
            iso.takeLast(2) to count
        }
    }
    val totalZikir = zikirRecords.sumOf { it.count }
    val totalFasts = recentAmel.count { it.fastingDone }
    val totalPages = recentAmel.sumOf { it.quranPagesRead }
    val memorized = memItems.count { it.isMemorized }
    val kazaRemaining = kazaDebts.sumOf { (it.totalDebt - it.completedCount).coerceAtLeast(0) }

    Column(
        modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.Rounded.ArrowBack, contentDescription = "Geri") }
            Text("İbadet İstatistikleri", style = MaterialTheme.typography.headlineMedium)
        }

        Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = NavyDark)) {
            Column(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Son 7 Gün Namaz Grafiği (0–5 Vakit)", color = OrangePrimary, style = MaterialTheme.typography.titleMedium)
                Canvas(modifier = Modifier.fillMaxWidth().height(120.dp)) {
                    val barW = size.width / (last7Days.size * 1.8f)
                    last7Days.forEachIndexed { idx, (_, count) ->
                        val h = (count / 5f) * size.height
                        val x = idx * (size.width / last7Days.size) + barW * 0.4f
                        drawRect(color = OrangePrimary, topLeft = Offset(x, size.height - h), size = Size(barW, h))
                    }
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
                    last7Days.forEach { (day, cnt) -> Text("$day ($cnt)", color = Color.White, style = MaterialTheme.typography.labelMedium) }
                }
            }
        }

        Card(shape = RoundedCornerShape(16.dp)) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Toplam Zikir: $totalZikir", style = MaterialTheme.typography.titleMedium)
                Text("Aylık Okunan Kur'an: $totalPages sayfa", style = MaterialTheme.typography.titleMedium)
                Text("Tutulan Oruç: $totalFasts gün", style = MaterialTheme.typography.titleMedium)
                Text("Ezberlenen Ayet: $memorized", style = MaterialTheme.typography.titleMedium)
                Text("Kalan Kaza Namazı: $kazaRemaining", style = MaterialTheme.typography.titleMedium, color = OrangePrimary)
            }
        }

        Button(
            onClick = {
                val csv = buildString {
                    appendLine("Metrik,Deger")
                    appendLine("Toplam Zikir,$totalZikir")
                    appendLine("Okunan Kuran Sayfasi,$totalPages")
                    appendLine("Tutulan Oruc,$totalFasts")
                    appendLine("Ezberlenen Ayet,$memorized")
                    appendLine("Kalan Kaza Namazi,$kazaRemaining")
                }
                val share = Intent(Intent.ACTION_SEND).apply {
                    type = "text/csv"
                    putExtra(Intent.EXTRA_SUBJECT, "Ezan Vakti İbadet İstatistikleri")
                    putExtra(Intent.EXTRA_TEXT, csv)
                }
                context.startActivity(Intent.createChooser(share, "İstatistikleri Dışa Aktar (CSV)"))
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(Icons.Rounded.FileDownload, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text("Verileri CSV Olarak Dışa Aktar")
        }
    }
}
