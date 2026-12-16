package com.ezanvakti.app.ui.screens

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.ezanvakti.app.domain.calc.QiblaCalculator
import com.ezanvakti.app.ui.theme.NavyDark
import com.ezanvakti.app.ui.theme.OrangePrimary
import com.ezanvakti.app.ui.theme.SuccessGreen
import com.ezanvakti.app.ui.viewmodel.MainViewModel
import kotlin.math.abs
import kotlin.math.roundToInt

@Composable
fun QiblaScreen(viewModel: MainViewModel) {
    val context = LocalContext.current
    val prefs by viewModel.prefs.collectAsState()

    val qiblaBearing = remember(prefs.latitude, prefs.longitude) {
        QiblaCalculator.calculateQiblaBearing(prefs.latitude, prefs.longitude).toFloat()
    }
    val distanceKm = remember(prefs.latitude, prefs.longitude) {
        QiblaCalculator.distanceToKaabaKm(prefs.latitude, prefs.longitude).roundToInt()
    }

    var hasLocationPerm by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED ||
                ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
        )
    }

    val permLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { perms ->
        hasLocationPerm = perms.values.any { it }
        if (hasLocationPerm) viewModel.detectLocationWithGps()
    }

    val sensorManager = remember { context.getSystemService(Context.SENSOR_SERVICE) as SensorManager }
    val hasMagSensor = remember { sensorManager.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD) != null }
    val hasAccelSensor = remember { sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER) != null }
    val sensorAvailable = hasMagSensor && hasAccelSensor

    var azimuth by remember { mutableFloatStateOf(0f) }

    DisposableEffect(sensorAvailable) {
        if (!sensorAvailable) {
            onDispose { }
        } else {
            val gravity = FloatArray(3)
            val geomagnetic = FloatArray(3)
            var hasG = false
            var hasM = false

            val listener = object : SensorEventListener {
                override fun onSensorChanged(event: SensorEvent) {
                    val alpha = 0.85f
                    if (event.sensor.type == Sensor.TYPE_ACCELEROMETER) {
                        for (i in 0..2) gravity[i] = alpha * gravity[i] + (1 - alpha) * event.values[i]
                        hasG = true
                    } else if (event.sensor.type == Sensor.TYPE_MAGNETIC_FIELD) {
                        for (i in 0..2) geomagnetic[i] = alpha * geomagnetic[i] + (1 - alpha) * event.values[i]
                        hasM = true
                    }
                    if (hasG && hasM) {
                        val r = FloatArray(9)
                        val iMat = FloatArray(9)
                        if (SensorManager.getRotationMatrix(r, iMat, gravity, geomagnetic)) {
                            val orientation = FloatArray(3)
                            SensorManager.getOrientation(r, orientation)
                            val deg = (Math.toDegrees(orientation[0].toDouble()).toFloat() + 360f) % 360f
                            azimuth = deg
                        }
                    }
                }

                override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
            }

            val accel = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
            val mag = sensorManager.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)
            sensorManager.registerListener(listener, accel, SensorManager.SENSOR_DELAY_UI)
            sensorManager.registerListener(listener, mag, SensorManager.SENSOR_DELAY_UI)

            onDispose {
                sensorManager.unregisterListener(listener)
            }
        }
    }

    val smoothAzimuth by animateFloatAsState(targetValue = azimuth, label = "azimuth")
    val diffToQibla = ((qiblaBearing - smoothAzimuth + 540f) % 360f) - 180f
    val isAligned = sensorAvailable && abs(diffToQibla) <= 5f

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text("Kıble Pusulası", style = MaterialTheme.typography.headlineMedium)
        Text(
            text = "${prefs.cityName}, ${prefs.districtName} • Kâbe'ye $distanceKm km",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        if (!hasLocationPerm) {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        "Konum izni olmadan otomatik GPS hesaplaması yapılamaz; şu an seçili şehir (${prefs.cityName}) koordinatları kullanılıyor.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Button(onClick = {
                        permLauncher.launch(
                            arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION)
                        )
                    }) {
                        Text("Konum İzni Ver")
                    }
                }
            }
        }

        if (sensorAvailable) {
            // Compass Dial
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(modifier = Modifier.size(260.dp), contentAlignment = Alignment.Center) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val center = Offset(size.width / 2f, size.height / 2f)
                            val radius = size.minDimension / 2f - 16.dp.toPx()

                            drawCircle(
                                color = if (isAligned) SuccessGreen.copy(alpha = 0.12f) else NavyDark.copy(alpha = 0.06f),
                                radius = radius,
                                center = center
                            )
                            drawCircle(
                                color = if (isAligned) SuccessGreen else OrangePrimary,
                                radius = radius,
                                center = center,
                                style = Stroke(width = 4.dp.toPx())
                            )

                            // Rotate dial opposite to azimuth
                            rotate(-smoothAzimuth, pivot = center) {
                                // North marker
                                drawCircle(
                                    color = Color.Red,
                                    radius = 6.dp.toPx(),
                                    center = Offset(center.x, center.y - radius + 12.dp.toPx())
                                )
                                // Qibla arrow pointing to qiblaBearing
                                rotate(qiblaBearing, pivot = center) {
                                    val arrowPath = Path().apply {
                                        moveTo(center.x, center.y - radius + 24.dp.toPx())
                                        lineTo(center.x - 14.dp.toPx(), center.y + 12.dp.toPx())
                                        lineTo(center.x, center.y - 4.dp.toPx())
                                        lineTo(center.x + 14.dp.toPx(), center.y + 12.dp.toPx())
                                        close()
                                    }
                                    drawPath(
                                        path = arrowPath,
                                        color = if (isAligned) SuccessGreen else OrangePrimary
                                    )
                                }
                            }
                        }

                        // Direction labels around dial
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "🕋",
                                fontSize = 26.sp
                            )
                            Text(
                                text = "${qiblaBearing.roundToInt()}°",
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (isAligned) SuccessGreen else MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = if (isAligned) "Kıble Yönündesiniz" else "Pusula: ${smoothAzimuth.roundToInt()}°",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (isAligned) SuccessGreen else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Spacer(Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        Text("K (Kuzey): 0°", style = MaterialTheme.typography.labelMedium)
                        Text("D (Doğu): 90°", style = MaterialTheme.typography.labelMedium)
                        Text("G (Güney): 180°", style = MaterialTheme.typography.labelMedium)
                        Text("B (Batı): 270°", style = MaterialTheme.typography.labelMedium)
                    }
                }
            }

            // Calibration Note
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.ScreenRotation, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.width(12.dp))
                    Text(
                        text = "Kalibrasyon: Telefonu yere paralel tutun ve manyetik parazitlerden uzaklaşmak için havada 8 çizer gibi hareket ettirin.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        } else {
            // Fallback when magnetic sensor is absent
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(Icons.Rounded.ExploreOff, contentDescription = null, tint = OrangePrimary, modifier = Modifier.size(48.dp))
                    Text("Manyetik Pusula Sensörü Bulunamadı", style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = "Cihazınızda manyetik sensör bulunmadığı için canlı pusula kullanılamıyor. Bulunduğunuz konumdan Kâbe yönü kuzeye göre saat yönünde ${qiblaBearing.roundToInt()}° açısındadır.",
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = TextAlign.Center
                    )
                    Button(onClick = {
                        val uri = Uri.parse("https://www.google.com/maps/dir/?api=1&origin=${prefs.latitude},${prefs.longitude}&destination=21.4225,39.8262")
                        context.startActivity(Intent(Intent.ACTION_VIEW, uri))
                    }) {
                        Icon(Icons.Rounded.Map, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("Harita Üzerinde Kâbe Yönünü Aç")
                    }
                }
            }
        }
    }
}
