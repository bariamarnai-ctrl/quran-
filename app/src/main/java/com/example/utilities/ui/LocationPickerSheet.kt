package com.example.utilities.ui

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AddLocationAlt
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.GpsFixed
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.ui.theme.LocalBrandTokens
import com.example.ui.theme.NotoSansBengaliFontFamily
import com.example.utilities.data.SavedLocationEntity
import java.util.TimeZone

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LocationPickerSheet(
    locations: List<SavedLocationEntity>,
    selectedLocationId: String,
    onSelectLocation: (String) -> Unit,
    onRequestGpsFix: () -> Unit,
    onAddCustomCity: (name: String, country: String, lat: Double, lon: Double, tzId: String) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val tokens = LocalBrandTokens.current
    var showCustomDialog by rememberSaveable { mutableStateOf(false) }
    var permissionDeniedNote by rememberSaveable { mutableStateOf(false) }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        val granted = grants[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            grants[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) {
            permissionDeniedNote = false
            onRequestGpsFix()
            onDismiss()
        } else {
            permissionDeniedNote = true
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 8.dp)
                .testTag("location_picker_sheet"),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "অবস্থান নির্বাচন করুন · Select Location",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontFamily = NotoSansBengaliFontFamily,
                    fontWeight = FontWeight.Bold
                )
            )
            Text(
                text = "GPS permission is requested only once when tapped — never in the background. You can always choose a city manually.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = {
                        val hasFine = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
                        val hasCoarse = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
                        if (hasFine || hasCoarse) {
                            onRequestGpsFix()
                            onDismiss()
                        } else {
                            permissionLauncher.launch(
                                arrayOf(
                                    Manifest.permission.ACCESS_COARSE_LOCATION,
                                    Manifest.permission.ACCESS_FINE_LOCATION
                                )
                            )
                        }
                    },
                    modifier = Modifier.weight(1f).testTag("use_gps_button"),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Outlined.GpsFixed, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Use GPS", style = MaterialTheme.typography.labelLarge)
                }
                OutlinedButton(
                    onClick = { showCustomDialog = true },
                    modifier = Modifier.weight(1f).testTag("add_custom_city_button"),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Outlined.AddLocationAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Custom City", style = MaterialTheme.typography.labelLarge)
                }
            }

            if (permissionDeniedNote) {
                Text(
                    text = "Location permission denied. Choose any city below or add custom coordinates manually.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 360.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(locations, key = { it.id }) { loc ->
                    val isSelected = loc.id == selectedLocationId
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable {
                                onSelectLocation(loc.id)
                                onDismiss()
                            },
                        shape = RoundedCornerShape(14.dp),
                        color = if (isSelected) tokens.goldSoftContainer.copy(alpha = 0.6f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                        border = BorderStroke(1.dp, if (isSelected) tokens.goldAccent else tokens.cardBorder)
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = if (loc.isGps) Icons.Outlined.GpsFixed else Icons.Outlined.LocationOn,
                                contentDescription = null,
                                tint = if (isSelected) tokens.goldAccent else MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = loc.name,
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontFamily = NotoSansBengaliFontFamily,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                                Text(
                                    text = "${loc.country} · %.2f°, %.2f° · ${loc.timeZoneId}".format(loc.latitude, loc.longitude),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (isSelected) {
                                Icon(Icons.Outlined.CheckCircle, contentDescription = "Selected", tint = tokens.statusSuccess)
                            }
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
        }
    }

    if (showCustomDialog) {
        var name by remember { mutableStateOf("") }
        var country by remember { mutableStateOf("Bangladesh") }
        var latText by remember { mutableStateOf("") }
        var lonText by remember { mutableStateOf("") }
        var tzText by remember { mutableStateOf(TimeZone.getDefault().id) }

        AlertDialog(
            onDismissRequest = { showCustomDialog = false },
            title = { Text("Add Custom City") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("City Name") }, singleLine = true)
                    OutlinedTextField(value = country, onValueChange = { country = it }, label = { Text("Country") }, singleLine = true)
                    OutlinedTextField(value = latText, onValueChange = { latText = it }, label = { Text("Latitude (-90..90)") }, singleLine = true)
                    OutlinedTextField(value = lonText, onValueChange = { lonText = it }, label = { Text("Longitude (-180..180)") }, singleLine = true)
                    OutlinedTextField(value = tzText, onValueChange = { tzText = it }, label = { Text("TimeZone ID (e.g. Asia/Dhaka)") }, singleLine = true)
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val lat = latText.toDoubleOrNull()
                    val lon = lonText.toDoubleOrNull()
                    if (name.isNotBlank() && lat != null && lon != null) {
                        onAddCustomCity(name, country, lat, lon, tzText)
                        showCustomDialog = false
                        onDismiss()
                    }
                }) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { showCustomDialog = false }) { Text("Cancel") }
            }
        )
    }
}
