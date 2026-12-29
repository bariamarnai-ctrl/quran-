package com.example.utilities.ui

import android.content.Context
import android.hardware.GeomagneticField
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.hardware.display.DisplayManager
import android.view.Display
import android.view.Surface
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.AdaptiveContentContainer
import com.example.ui.components.IqrafulBrandingFooter
import com.example.ui.theme.LocalBrandTokens
import com.example.ui.theme.NotoSansBengaliFontFamily
import com.example.utilities.data.SavedLocationEntity
import com.example.utilities.domain.QiblaCalculator
import kotlin.math.cos
import kotlin.math.sin

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QiblaCompassScreen(
    locations: List<SavedLocationEntity>,
    selectedLocation: SavedLocationEntity,
    onSelectLocation: (String) -> Unit,
    onRequestGpsFix: () -> Unit,
    onAddCustomCity: (name: String, country: String, lat: Double, lon: Double, tzId: String) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val tokens = LocalBrandTokens.current

    var showLocationSheet by rememberSaveable { mutableStateOf(false) }
    var showCalibrationDialog by rememberSaveable { mutableStateOf(false) }

    var hasLiveSensor by remember { mutableStateOf(false) }
    var trueHeadingDeg by remember { mutableDoubleStateOf(0.0) }
    var sensorAccuracy by remember { mutableIntStateOf(SensorManager.SENSOR_STATUS_UNRELIABLE) }

    val qiblaBearing = remember(selectedLocation.latitude, selectedLocation.longitude) {
        QiblaCalculator.bearingToKaabaDegrees(selectedLocation.latitude, selectedLocation.longitude)
    }
    val distanceKm = remember(selectedLocation.latitude, selectedLocation.longitude) {
        QiblaCalculator.distanceToKaabaKm(selectedLocation.latitude, selectedLocation.longitude)
    }
    val cardinal = remember(qiblaBearing) { QiblaCalculator.cardinalDirection(qiblaBearing) }
    val declination = remember(selectedLocation.latitude, selectedLocation.longitude) {
        runCatching {
            GeomagneticField(
                selectedLocation.latitude.toFloat(),
                selectedLocation.longitude.toFloat(),
                0f,
                System.currentTimeMillis()
            ).declination.toDouble()
        }.getOrDefault(0.0)
    }

    DisposableEffect(context, declination) {
        val sensorManager = context.getSystemService(SensorManager::class.java)
        val displayManager = context.getSystemService(DisplayManager::class.java)
        val rotationVector = sensorManager?.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
        val accel = sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        val mag = sensorManager?.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)

        if (sensorManager == null || (rotationVector == null && (accel == null || mag == null))) {
            hasLiveSensor = false
            onDispose { }
        } else {
            hasLiveSensor = true
            val gravity = FloatArray(3)
            val geomagnetic = FloatArray(3)
            var hasGravity = false
            var hasMag = false
            val rotMatrix = FloatArray(9)
            val remappedMatrix = FloatArray(9)
            val orientation = FloatArray(3)

            fun updateAzimuth(rawMatrix: FloatArray) {
                val rotation = displayManager?.getDisplay(Display.DEFAULT_DISPLAY)?.rotation ?: Surface.ROTATION_0
                val (axisX, axisY) = when (rotation) {
                    Surface.ROTATION_90 -> SensorManager.AXIS_Y to SensorManager.AXIS_MINUS_X
                    Surface.ROTATION_180 -> SensorManager.AXIS_MINUS_X to SensorManager.AXIS_MINUS_Y
                    Surface.ROTATION_270 -> SensorManager.AXIS_MINUS_Y to SensorManager.AXIS_X
                    else -> SensorManager.AXIS_X to SensorManager.AXIS_Y
                }
                SensorManager.remapCoordinateSystem(rawMatrix, axisX, axisY, remappedMatrix)
                SensorManager.getOrientation(remappedMatrix, orientation)
                val magneticDeg = Math.toDegrees(orientation[0].toDouble())
                trueHeadingDeg = QiblaCalculator.applyMagneticDeclination(magneticDeg, declination)
            }

            val listener = object : SensorEventListener {
                override fun onSensorChanged(event: SensorEvent) {
                    when (event.sensor.type) {
                        Sensor.TYPE_ROTATION_VECTOR -> {
                            SensorManager.getRotationMatrixFromVector(rotMatrix, event.values)
                            updateAzimuth(rotMatrix)
                        }
                        Sensor.TYPE_ACCELEROMETER -> {
                            System.arraycopy(event.values, 0, gravity, 0, 3)
                            hasGravity = true
                            if (hasMag && SensorManager.getRotationMatrix(rotMatrix, null, gravity, geomagnetic)) {
                                updateAzimuth(rotMatrix)
                            }
                        }
                        Sensor.TYPE_MAGNETIC_FIELD -> {
                            System.arraycopy(event.values, 0, geomagnetic, 0, 3)
                            hasMag = true
                            if (hasGravity && SensorManager.getRotationMatrix(rotMatrix, null, gravity, geomagnetic)) {
                                updateAzimuth(rotMatrix)
                            }
                        }
                    }
                }

                override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
                    sensorAccuracy = accuracy
                }
            }

            if (rotationVector != null) {
                sensorManager.registerListener(listener, rotationVector, SensorManager.SENSOR_DELAY_UI)
            } else {
                sensorManager.registerListener(listener, accel, SensorManager.SENSOR_DELAY_UI)
                sensorManager.registerListener(listener, mag, SensorManager.SENSOR_DELAY_UI)
            }

            onDispose {
                sensorManager.unregisterListener(listener)
            }
        }
    }

    val relativeArrowAngle = if (hasLiveSensor) {
        QiblaCalculator.relativeQiblaAngle(qiblaBearing, trueHeadingDeg)
    } else {
        qiblaBearing
    }
    val accuracyLabel = when (sensorAccuracy) {
        SensorManager.SENSOR_STATUS_ACCURACY_HIGH -> "HIGH (উচ্চ)"
        SensorManager.SENSOR_STATUS_ACCURACY_MEDIUM -> "MEDIUM (মাঝারি)"
        SensorManager.SENSOR_STATUS_ACCURACY_LOW -> "LOW (কম — ক্যালিব্রেট করুন)"
        else -> if (hasLiveSensor) "UNRELIABLE (ক্যালিব্রেট করুন)" else "NO SENSOR (স্ট্যাটিক দিক)"
    }
    val isLowAccuracy = !hasLiveSensor || sensorAccuracy <= SensorManager.SENSOR_STATUS_ACCURACY_LOW

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "কিবলা কম্পাস",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = NotoSansBengaliFontFamily,
                                fontWeight = FontWeight.Bold
                            )
                        )
                        Text(
                            text = "Qibla Direction · Kaaba (21.4225° N, 39.8262° E)",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { showCalibrationDialog = true }, modifier = Modifier.testTag("qibla_calibration_btn")) {
                        Icon(Icons.Outlined.Explore, contentDescription = "Calibration guide")
                    }
                }
            )
        }
    ) { innerPadding ->
        AdaptiveContentContainer(modifier = Modifier.padding(innerPadding)) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background)
                    .testTag("qibla_compass_screen"),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                item {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showLocationSheet = true }
                            .testTag("qibla_location_card"),
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, tokens.cardBorder)
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                Icon(Icons.Outlined.LocationOn, contentDescription = null, tint = tokens.goldAccent)
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(selectedLocation.name, fontWeight = FontWeight.Bold)
                                    Text(
                                        "%.4f° N, %.4f° E · %.0f km to Kaaba".format(selectedLocation.latitude, selectedLocation.longitude, distanceKm),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Text("Change", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }

                // Dial
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(24.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, tokens.cardBorder)
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = "%.1f° %s (${cardinal.second})".format(qiblaBearing, cardinal.first),
                                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                                color = if (tokens.isPremiumIslamic) tokens.goldAccent else MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = if (hasLiveSensor) {
                                    "True Heading: %.1f° · Magnetic Declination: %+.1f°".format(trueHeadingDeg, declination)
                                } else {
                                    "Static bearing from True North (no compass sensor on this device)"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            Box(
                                modifier = Modifier.size(250.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                QiblaDialCanvas(
                                    dialRotationDeg = if (hasLiveSensor) -trueHeadingDeg.toFloat() else 0f,
                                    qiblaArrowDeg = relativeArrowAngle.toFloat(),
                                    goldAccent = tokens.goldAccent,
                                    primaryColor = MaterialTheme.colorScheme.primary,
                                    ringColor = tokens.cardBorder
                                )
                            }

                            Text(
                                text = "সেন্সর নির্ভুলতা: $accuracyLabel",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontFamily = NotoSansBengaliFontFamily,
                                    fontWeight = FontWeight.SemiBold
                                ),
                                color = if (isLowAccuracy) MaterialTheme.colorScheme.error else tokens.statusSuccess
                            )
                        }
                    }
                }

                // Honest warning & interference notice
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = if (isLowAccuracy) MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.35f) else tokens.goldSoftContainer.copy(alpha = 0.5f),
                        border = BorderStroke(1.dp, if (isLowAccuracy) MaterialTheme.colorScheme.error.copy(alpha = 0.35f) else tokens.goldAccent.copy(alpha = 0.35f))
                    ) {
                        Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.Top) {
                            Icon(
                                imageVector = if (isLowAccuracy) Icons.Outlined.WarningAmber else Icons.Outlined.Info,
                                contentDescription = null,
                                tint = if (isLowAccuracy) MaterialTheme.colorScheme.error else tokens.goldAccent,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = if (!hasLiveSensor) {
                                    "এই ডিভাইসে কম্পাস সেন্সর নেই। প্রদর্শিত তীরটি কেবল উত্তর দিক (True North) থেকে গণনাকৃত স্থির দিক নির্দেশ করছে।"
                                } else {
                                    "সতর্কতা: আশেপাশের লোহা, চুম্বক, ম্যাগনেটিক কভার ও ইলেকট্রনিক ডিভাইস কম্পাসের নির্ভুলতা নষ্ট করতে পারে। নির্ভুল ফলাফলের জন্য ফোনটি ৮-আকৃতিতে ঘুরিয়ে ক্যালিব্রেট করুন।"
                                },
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontFamily = NotoSansBengaliFontFamily,
                                    lineHeight = 19.sp
                                ),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }

                item {
                    OutlinedButton(
                        onClick = { showCalibrationDialog = true },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.Outlined.Explore, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Figure-8 Calibration Guide", style = MaterialTheme.typography.labelLarge)
                    }
                }

                item { IqrafulBrandingFooter(showDeveloper = false) }
            }
        }
    }

    if (showLocationSheet) {
        LocationPickerSheet(
            locations = locations,
            selectedLocationId = selectedLocation.id,
            onSelectLocation = onSelectLocation,
            onRequestGpsFix = onRequestGpsFix,
            onAddCustomCity = onAddCustomCity,
            onDismiss = { showLocationSheet = false }
        )
    }

    if (showCalibrationDialog) {
        AlertDialog(
            onDismissRequest = { showCalibrationDialog = false },
            title = { Text("Figure-8 Calibration Guide") },
            text = {
                Text(
                    "1. Hold your phone away from laptops, speakers, metal tables, and magnetic phone cases.\n" +
                        "2. Slowly wave the phone in a wide figure-8 (∞) motion 3–4 times while tilting it.\n" +
                        "3. Re-check the accuracy badge. If it remains LOW or UNRELIABLE, verify True North using the sun or a trusted mosque reference.",
                    style = MaterialTheme.typography.bodySmall
                )
            },
            confirmButton = {
                TextButton(onClick = { showCalibrationDialog = false }) { Text("Done") }
            }
        )
    }
}

@Composable
private fun QiblaDialCanvas(
    dialRotationDeg: Float,
    qiblaArrowDeg: Float,
    goldAccent: Color,
    primaryColor: Color,
    ringColor: Color
) {
    Canvas(modifier = Modifier.fillMaxSize()) {
        val radius = size.minDimension / 2f - 12f
        val center = Offset(size.width / 2f, size.height / 2f)

        // Outer ring
        drawCircle(color = ringColor, radius = radius, center = center, style = Stroke(width = 4f))
        drawCircle(color = goldAccent.copy(alpha = 0.25f), radius = radius - 14f, center = center, style = Stroke(width = 2f))

        // Tick marks rotating with dial
        rotate(degrees = dialRotationDeg, pivot = center) {
            for (deg in 0 until 360 step 15) {
                val rad = Math.toRadians(deg.toDouble() - 90.0)
                val isMajor = deg % 90 == 0
                val inner = if (isMajor) radius - 26f else radius - 14f
                val start = Offset(center.x + (inner * cos(rad)).toFloat(), center.y + (inner * sin(rad)).toFloat())
                val end = Offset(center.x + (radius * cos(rad)).toFloat(), center.y + (radius * sin(rad)).toFloat())
                drawLine(
                    color = if (deg == 0) Color(0xFFD32F2F) else if (isMajor) primaryColor else ringColor,
                    start = start,
                    end = end,
                    strokeWidth = if (isMajor) 5f else 2f,
                    cap = StrokeCap.Round
                )
            }
        }

        // Qibla Arrow
        rotate(degrees = qiblaArrowDeg, pivot = center) {
            val tip = Offset(center.x, center.y - radius + 34f)
            val tail = Offset(center.x, center.y + 42f)
            val path = Path().apply {
                moveTo(tip.x, tip.y)
                lineTo(center.x - 18f, center.y - radius + 76f)
                lineTo(center.x, center.y - radius + 64f)
                lineTo(center.x + 18f, center.y - radius + 76f)
                close()
            }
            drawLine(color = goldAccent, start = tail, end = tip, strokeWidth = 8f, cap = StrokeCap.Round)
            drawPath(path = path, color = goldAccent)
        }

        drawCircle(color = primaryColor, radius = 10f, center = center)
    }
}
