package com.ezanvakti.app.ui.screens

import android.content.Context
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.ezanvakti.app.data.local.ZikirItemEntity
import com.ezanvakti.app.ui.theme.NavyDark
import com.ezanvakti.app.ui.theme.OrangePrimary
import com.ezanvakti.app.ui.viewmodel.MainViewModel
import java.time.LocalDate

@Composable
fun ZikirmatikScreen(
    viewModel: MainViewModel,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val zikirItems by viewModel.zikirItems.collectAsState()
    val records by viewModel.zikirRecords.collectAsState()

    var selectedZikir by remember(zikirItems) {
        mutableStateOf(zikirItems.firstOrNull() ?: ZikirItemEntity(title = "Sübhanallah", arabicText = "سُبْحَانَ اللَّهِ", meaning = "Allah noksanlıklardan münezzehtir", defaultTarget = 33))
    }
    var count by remember { mutableIntStateOf(0) }
    var target by remember(selectedZikir) { mutableIntStateOf(selectedZikir.defaultTarget) }
    var vibrateEnabled by remember { mutableStateOf(true) }
    var soundEnabled by remember { mutableStateOf(false) }
    var isScreenActive by remember { mutableStateOf(true) }
    var showResetConfirm by remember { mutableStateOf(false) }
    var showCustomDialog by remember { mutableStateOf(false) }
    var showCustomTargetDialog by remember { mutableStateOf(false) }

    // Prevent accidental taps when lifecycle is not RESUMED (e.g., screen off / background)
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            isScreenActive = event == Lifecycle.Event.ON_RESUME
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val toneGenerator = remember {
        runCatching { ToneGenerator(AudioManager.STREAM_NOTIFICATION, 45) }.getOrNull()
    }
    DisposableEffect(Unit) {
        onDispose { runCatching { toneGenerator?.release() } }
    }

    val todayStr = remember { LocalDate.now().toString() }
    val weekStartStr = remember { LocalDate.now().minusDays(7).toString() }
    val dailyTotal = remember(records, count) {
        records.filter { it.dateIso == todayStr }.sumOf { it.count } + count
    }
    val weeklyTotal = remember(records, count) {
        records.filter { it.dateIso >= weekStartStr }.sumOf { it.count } + count
    }
    val allTimeTotal = remember(records, count) {
        records.sumOf { it.count } + count
    }

    fun triggerFeedback(reachedTarget: Boolean) {
        if (vibrateEnabled) {
            val vib = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                (context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager).defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
            }
            val duration = if (reachedTarget) 180L else 30L
            vib.vibrate(VibrationEffect.createOneShot(duration, VibrationEffect.DEFAULT_AMPLITUDE))
        }
        if (soundEnabled) {
            runCatching {
                toneGenerator?.startTone(ToneGenerator.TONE_PROP_BEEP, 40)
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) { Icon(Icons.Rounded.ArrowBack, contentDescription = "Geri") }
                Text("Zikirmatik", style = MaterialTheme.typography.headlineMedium)
            }
            Row {
                IconButton(onClick = { vibrateEnabled = !vibrateEnabled }) {
                    Icon(
                        if (vibrateEnabled) Icons.Rounded.Vibration else Icons.Rounded.Smartphone,
                        contentDescription = "Titreşim",
                        tint = if (vibrateEnabled) OrangePrimary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = { soundEnabled = !soundEnabled }) {
                    Icon(
                        if (soundEnabled) Icons.Rounded.VolumeUp else Icons.Rounded.VolumeOff,
                        contentDescription = "Ses",
                        tint = if (soundEnabled) OrangePrimary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = { showCustomDialog = true }) {
                    Icon(Icons.Rounded.Add, contentDescription = "Zikir Ekle")
                }
            }
        }

        // Preset & Custom Zikir Chips
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(zikirItems) { item ->
                FilterChip(
                    selected = selectedZikir.title == item.title,
                    onClick = {
                        if (count > 0) viewModel.saveZikirSession(selectedZikir.title, count)
                        selectedZikir = item
                        count = 0
                        target = item.defaultTarget
                    },
                    label = { Text(item.title) }
                )
            }
        }

        // Selected Zikir Text
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(selectedZikir.arabicText, fontSize = 26.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                Spacer(Modifier.height(4.dp))
                Text(selectedZikir.meaning, style = MaterialTheme.typography.bodyMedium, textAlign = TextAlign.Center, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }

        // Target selector (33, 99, Custom)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            listOf(33, 99).forEach { t ->
                FilterChip(
                    selected = target == t,
                    onClick = { target = t },
                    label = { Text("Hedef: $t") },
                    modifier = Modifier.padding(horizontal = 4.dp)
                )
            }
            FilterChip(
                selected = target != 33 && target != 99,
                onClick = { showCustomTargetDialog = true },
                label = { Text(if (target != 33 && target != 99) "Özel: $target" else "Özel Hedef") },
                modifier = Modifier.padding(horizontal = 4.dp)
            )
        }

        // Main Tap Area
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(220.dp)
                    .clip(CircleShape)
                    .background(NavyDark)
                    .clickable(enabled = isScreenActive) {
                        count += 1
                        triggerFeedback(count % target == 0)
                    },
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "$count",
                        fontSize = 54.sp,
                        fontWeight = FontWeight.Bold,
                        color = OrangePrimary
                    )
                    Text(
                        text = "/ $target",
                        color = Color.White,
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "Zikir çekmek için dokunun",
                        color = Color(0xFFB8C4D4),
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            }
        }

        // Controls & Stats
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            OutlinedButton(onClick = { showResetConfirm = true }) {
                Icon(Icons.Rounded.RestartAlt, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text("Sıfırla")
            }
            Button(onClick = {
                if (count > 0) {
                    viewModel.saveZikirSession(selectedZikir.title, count)
                    count = 0
                }
            }) {
                Icon(Icons.Rounded.Save, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text("Kaydet")
            }
        }

        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(14.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Bugün", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("$dailyTotal", style = MaterialTheme.typography.titleLarge, color = OrangePrimary)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Haftalık", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("$weeklyTotal", style = MaterialTheme.typography.titleLarge)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Toplam", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("$allTimeTotal", style = MaterialTheme.typography.titleLarge)
                }
            }
        }
    }

    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            title = { Text("Sayacı Sıfırla") },
            text = { Text("Mevcut $count zikir sayısını kaydetmeden sıfırlamak istiyor musunuz?") },
            confirmButton = {
                Button(onClick = {
                    count = 0
                    showResetConfirm = false
                }) { Text("Sıfırla") }
            },
            dismissButton = { TextButton(onClick = { showResetConfirm = false }) { Text("İptal") } }
        )
    }

    if (showCustomTargetDialog) {
        var input by remember { mutableStateOf(target.toString()) }
        AlertDialog(
            onDismissRequest = { showCustomTargetDialog = false },
            title = { Text("Özel Hedef Belirle") },
            text = {
                OutlinedTextField(
                    value = input,
                    onValueChange = { input = it.filter { ch -> ch.isDigit() } },
                    label = { Text("Hedef Sayı") },
                    singleLine = true
                )
            },
            confirmButton = {
                Button(onClick = {
                    target = input.toIntOrNull()?.coerceAtLeast(1) ?: 33
                    showCustomTargetDialog = false
                }) { Text("Tamam") }
            },
            dismissButton = { TextButton(onClick = { showCustomTargetDialog = false }) { Text("İptal") } }
        )
    }

    if (showCustomDialog) {
        var title by remember { mutableStateOf("") }
        var arabic by remember { mutableStateOf("") }
        var meaning by remember { mutableStateOf("") }
        var zTarget by remember { mutableStateOf("33") }
        AlertDialog(
            onDismissRequest = { showCustomDialog = false },
            title = { Text("Özel Zikir Oluştur") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Zikir Adı") })
                    OutlinedTextField(value = arabic, onValueChange = { arabic = it }, label = { Text("Arapça Metin (İsteğe bağlı)") })
                    OutlinedTextField(value = meaning, onValueChange = { meaning = it }, label = { Text("Anlamı") })
                    OutlinedTextField(
                        value = zTarget,
                        onValueChange = { zTarget = it.filter { c -> c.isDigit() } },
                        label = { Text("Hedef") }
                    )
                }
            },
            confirmButton = {
                Button(
                    enabled = title.isNotBlank(),
                    onClick = {
                        viewModel.addCustomZikir(
                            title.trim(),
                            arabic.ifBlank { title.trim() },
                            meaning.ifBlank { "Özel Zikir" },
                            zTarget.toIntOrNull()?.coerceAtLeast(1) ?: 33
                        )
                        showCustomDialog = false
                    }
                ) { Text("Ekle") }
            },
            dismissButton = { TextButton(onClick = { showCustomDialog = false }) { Text("İptal") } }
        )
    }
}
