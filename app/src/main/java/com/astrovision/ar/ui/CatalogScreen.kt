package com.astrovision.ar.ui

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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Navigation
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.astrovision.ar.astro.AstronomyEngine
import com.astrovision.ar.astro.CelestialBody
import com.astrovision.ar.astro.CelestialCategory
import kotlin.math.roundToInt

@Composable
fun CatalogScreen(
    state: AstroUiState,
    onGuideBody: (String) -> Unit
) {
    var query by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf<CelestialCategory?>(null) }

    val filtered = remember(state.sky.bodies, query, selectedCategory) {
        state.sky.bodies
            .filter { b ->
                val matchesCat = selectedCategory == null || b.category == selectedCategory
                val matchesQ = query.isBlank() ||
                    b.nameEs.contains(query, ignoreCase = true) ||
                    b.subtitleEs.contains(query, ignoreCase = true) ||
                    b.constellationEs.contains(query, ignoreCase = true)
                matchesCat && matchesQ
            }
            .sortedWith(
                compareByDescending<CelestialBody> { it.isVisibleAboveHorizon }
                    .thenBy { it.category.ordinal }
                    .thenBy { it.magnitude }
            )
    }

    Column(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 12.dp)) {
        Text("Catálogo y Posiciones en Vivo", fontWeight = FontWeight.Bold, fontSize = 22.sp)
        Text(
            "Ubicación: ${state.observer.name} · Luna: ${state.sky.moonPhaseNameEs} (${state.sky.moonPhasePercent}%)",
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(10.dp))

        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            placeholder = { Text("Buscar planeta, estrella o galaxia…") },
            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
            singleLine = true,
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(8.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(selected = selectedCategory == null, onClick = { selectedCategory = null }, label = { Text("Todos") })
            CelestialCategory.entries.forEach { cat ->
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
            items(filtered, key = { it.id }) { body ->
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.fillMaxWidth().clickable { onGuideBody(body.id) }
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(Color(body.colorHex).copy(alpha = 0.25f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(16.dp)
                                    .clip(CircleShape)
                                    .background(Color(body.colorHex))
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(body.nameEs, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                            Text(
                                "${body.subtitleEs} · Az ${body.azimuthDeg.roundToInt()}° ${AstronomyEngine.cardinalDirectionEs(body.azimuthDeg)} · Alt ${body.altitudeDeg.roundToInt()}°",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                if (body.isVisibleAboveHorizon) "Visible sobre el horizonte" else "Bajo el horizonte",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (body.isVisibleAboveHorizon) Color(0xFF4ADE80) else Color(0xFFFCA5A5)
                            )
                        }
                        OutlinedButton(onClick = { onGuideBody(body.id) }) {
                            Icon(Icons.Rounded.Navigation, contentDescription = null, modifier = Modifier.size(15.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Ver AR", fontSize = 12.sp)
                        }
                    }
                }
            }
        }
    }
}
