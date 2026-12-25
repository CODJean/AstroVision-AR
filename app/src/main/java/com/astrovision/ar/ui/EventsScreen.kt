package com.astrovision.ar.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.astrovision.ar.astro.ObserverLocation
import com.astrovision.ar.events.AstroEventCategory
import com.astrovision.ar.events.AstronomicalEvent
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun EventsScreen(
    state: AstroUiState,
    hasNotificationPermission: Boolean,
    onRequestNotificationPermission: () -> Unit,
    onRequestGpsLocation: () -> Unit,
    onSelectPresetLocation: (ObserverLocation) -> Unit,
    onToggleReminder: (AstronomicalEvent, Boolean) -> Unit,
    onSendTestNotification: () -> Unit,
    onLocateEventInAr: (AstronomicalEvent) -> Unit
) {
    var selectedCategory by remember { mutableStateOf<AstroEventCategory?>(null) }
    var showLocationDialog by remember { mutableStateOf(false) }
    val dateFormat = remember { SimpleDateFormat("EEE d MMM yyyy · HH:mm", Locale("es", "ES")) }

    val filtered = remember(state.events, selectedCategory) {
        state.events.filter { selectedCategory == null || it.category == selectedCategory }
    }

    Column(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 12.dp)) {
        Text("Eventos Astronómicos y Alertas", fontWeight = FontWeight.Bold, fontSize = 22.sp)
        Spacer(Modifier.height(6.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedButton(onClick = { showLocationDialog = true }, modifier = Modifier.weight(1f)) {
                Icon(Icons.Rounded.LocationOn, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text(state.observer.name, maxLines = 1, fontSize = 12.sp)
            }
            Button(
                onClick = {
                    if (!hasNotificationPermission) onRequestNotificationPermission()
                    else onSendTestNotification()
                }
            ) {
                Icon(Icons.Rounded.NotificationsActive, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("Probar alerta", fontSize = 12.sp)
            }
        }

        Spacer(Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            FilterChip(selected = selectedCategory == null, onClick = { selectedCategory = null }, label = { Text("Todos") })
            AstroEventCategory.entries.forEach { cat ->
                FilterChip(
                    selected = selectedCategory == cat,
                    onClick = { selectedCategory = cat },
                    label = { Text(cat.labelEs) }
                )
            }
        }

        Spacer(Modifier.height(8.dp))
        LazyColumn(
            contentPadding = PaddingValues(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.weight(1f)
        ) {
            items(filtered, key = { it.id }) { event ->
                val isSubscribed = state.subscribedEventIds.contains(event.id)
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text(event.titleEs, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                    if (event.highlightBadge.isNotBlank()) {
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)
                                        ) {
                                            Text(
                                                event.highlightBadge,
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                }
                                Text(
                                    dateFormat.format(Date(event.timestampMillis)),
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            Switch(
                                checked = isSubscribed,
                                onCheckedChange = { enable ->
                                    if (enable && !hasNotificationPermission) {
                                        onRequestNotificationPermission()
                                    }
                                    onToggleReminder(event, enable)
                                }
                            )
                        }
                        Text(event.descriptionEs, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        if (event.targetBodyId != null) {
                            TextButton(onClick = { onLocateEventInAr(event) }) {
                                Icon(Icons.Rounded.Explore, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Apuntar en Cámara AR con brújula")
                            }
                        }
                    }
                }
            }
        }
    }

    if (showLocationDialog) {
        AlertDialog(
            onDismissRequest = { showLocationDialog = false },
            title = { Text("Ubicación del observador") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = { showLocationDialog = false; onRequestGpsLocation() },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Rounded.LocationOn, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Usar mi ubicación GPS")
                    }
                    HorizontalDivider()
                    Text("O elige una ciudad:", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    ObserverLocation.PRESETS.forEach { preset ->
                        Text(
                            "${preset.name} (${String.format("%.1f°, %.1f°", preset.latitudeDeg, preset.longitudeDeg)})",
                            fontWeight = if (preset.name == state.observer.name) FontWeight.Bold else FontWeight.Normal,
                            color = if (preset.name == state.observer.name) MaterialTheme.colorScheme.primary else Color.Unspecified,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onSelectPresetLocation(preset)
                                    showLocationDialog = false
                                }
                                .padding(vertical = 6.dp)
                        )
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showLocationDialog = false }) { Text("Cerrar") } }
        )
    }
}
