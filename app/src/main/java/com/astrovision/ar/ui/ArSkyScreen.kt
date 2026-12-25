package com.astrovision.ar.ui

import android.graphics.Paint
import android.graphics.Typeface
import androidx.camera.core.CameraSelector
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.GridOn
import androidx.compose.material.icons.rounded.Navigation
import androidx.compose.material.icons.rounded.Nightlight
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material.icons.rounded.Polyline
import androidx.compose.material.icons.rounded.VideocamOff
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.astrovision.ar.astro.AstronomyEngine
import com.astrovision.ar.astro.CelestialBody
import com.astrovision.ar.astro.CelestialCatalog
import com.astrovision.ar.astro.CelestialCategory
import com.astrovision.ar.astro.ScreenPoint
import com.astrovision.ar.astro.SkyProjector
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun ArSkyScreen(
    state: AstroUiState,
    hasCameraPermission: Boolean,
    onRequestCameraPermission: () -> Unit,
    onPanManual: (Float, Float) -> Unit,
    onZoomFov: (Float) -> Unit,
    onToggleCompass: () -> Unit,
    onToggleCameraAr: () -> Unit,
    onToggleNightVision: () -> Unit,
    onToggleConstellations: () -> Unit,
    onToggleGrid: () -> Unit,
    onSelectBody: (String?) -> Unit,
    onGuideBody: (String?) -> Unit
) {
    val camAz = state.activeAzimuthDeg
    val camAlt = state.activeAltitudeDeg
    val redMode = state.nightVisionRed
    val accentColor = if (redMode) Color(0xFFEF4444) else Color(0xFF38BDF8)

    val projectedCache = remember { mutableMapOf<String, Pair<CelestialBody, ScreenPoint>>() }

    Box(modifier = Modifier.fillMaxSize()) {
        // 1. Live CameraX Background OR Deep Starry Night Sky
        if (state.cameraArEnabled && hasCameraPermission) {
            CameraPreviewBackground(modifier = Modifier.fillMaxSize())
            // Subtle dark tint so faint stars remain crisp over camera view
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        if (redMode) Color(0x88200404) else Color(0x5504081A)
                    )
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            if (redMode) listOf(Color(0xFF0A0202), Color(0xFF200606), Color(0xFF100303))
                            else listOf(Color(0xFF020617), Color(0xFF0C1A3A), Color(0xFF0F2847))
                        )
                    )
            )
        }

        // 2. Interactive 3D Pinhole-Projected AR Celestial Canvas
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    detectTransformGestures { _, pan, zoom, _ ->
                        if (kotlin.math.abs(pan.x) > 1f || kotlin.math.abs(pan.y) > 1f) {
                            onPanManual(pan.x, pan.y)
                        }
                        if (kotlin.math.abs(zoom - 1f) > 0.01f) {
                            onZoomFov(zoom)
                        }
                    }
                }
                .pointerInput(state.sky, camAz, camAlt, state.horizontalFovDeg) {
                    detectTapGestures { tapOffset ->
                        val nearest = projectedCache.values.minByOrNull { (_, sp) ->
                            hypot((sp.x - tapOffset.x).toDouble(), (sp.y - tapOffset.y).toDouble())
                        }
                        if (nearest != null) {
                            val dist = hypot(
                                (nearest.second.x - tapOffset.x).toDouble(),
                                (nearest.second.y - tapOffset.y).toDouble()
                            )
                            if (dist < 64.0) {
                                onSelectBody(nearest.first.id)
                            } else {
                                onSelectBody(null)
                            }
                        } else {
                            onSelectBody(null)
                        }
                    }
                }
        ) {
            val w = size.width
            val h = size.height
            projectedCache.clear()

            val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                textSize = 28f
                color = if (redMode) Color(0xFFFCA5A5).toArgb() else Color.White.toArgb()
                setShadowLayer(6f, 0f, 0f, Color.Black.toArgb())
            }
            val cardinalPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                textSize = 38f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                color = accentColor.toArgb()
                textAlign = Paint.Align.CENTER
                setShadowLayer(8f, 0f, 0f, Color.Black.toArgb())
            }

            // Alt/Az sky grid
            if (state.showGrid) {
                val gridColor = if (redMode) Color(0x44DC2626) else Color(0x3094A3B8)
                for (alt in listOf(-30.0, 0.0, 30.0, 60.0)) {
                    var prev: ScreenPoint? = null
                    for (az in 0..360 step 6) {
                        val pt = SkyProjector.projectToScreen(az.toDouble(), alt, camAz, camAlt, state.horizontalFovDeg, w, h)
                        if (prev != null && pt != null && hypot(pt.x - prev.x, pt.y - prev.y) < w * 0.7f) {
                            drawLine(
                                color = if (alt == 0.0) accentColor.copy(alpha = 0.75f) else gridColor,
                                start = Offset(prev.x, prev.y),
                                end = Offset(pt.x, pt.y),
                                strokeWidth = if (alt == 0.0) 3.5f else 1.5f
                            )
                        }
                        prev = pt
                    }
                }
                for (az in 0 until 360 step 45) {
                    var prev: ScreenPoint? = null
                    for (alt in -30..85 step 5) {
                        val pt = SkyProjector.projectToScreen(az.toDouble(), alt.toDouble(), camAz, camAlt, state.horizontalFovDeg, w, h)
                        if (prev != null && pt != null && hypot(pt.x - prev.x, pt.y - prev.y) < h * 0.7f) {
                            drawLine(gridColor, Offset(prev.x, prev.y), Offset(pt.x, pt.y), strokeWidth = 1.4f)
                        }
                        prev = pt
                    }
                }
            }

            // Horizon cardinal points (N, NE, E, SE, S, SO, O, NO)
            val cardinals = listOf(0.0 to "N", 45.0 to "NE", 90.0 to "E", 135.0 to "SE", 180.0 to "S", 225.0 to "SO", 270.0 to "O", 315.0 to "NO")
            cardinals.forEach { (az, label) ->
                val pt = SkyProjector.projectToScreen(az, 0.0, camAz, camAlt, state.horizontalFovDeg, w, h)
                if (pt != null && pt.x in -60f..(w + 60f) && pt.y in -60f..(h + 60f)) {
                    drawCircle(accentColor, radius = 6f, center = Offset(pt.x, pt.y))
                    drawContext.canvas.nativeCanvas.drawText(label, pt.x, pt.y + 44f, cardinalPaint)
                }
            }

            // Project all celestial bodies
            val bodyScreen = mutableMapOf<String, ScreenPoint>()
            state.sky.bodies.forEach { body ->
                val sp = SkyProjector.projectToScreen(
                    body.azimuthDeg, body.altitudeDeg, camAz, camAlt, state.horizontalFovDeg, w, h
                )
                if (sp != null) {
                    bodyScreen[body.id] = sp
                    if (sp.x in -40f..(w + 40f) && sp.y in -40f..(h + 40f)) {
                        projectedCache[body.id] = body to sp
                    }
                }
            }

            // Constellation stick lines
            if (state.showConstellations) {
                val lineColor = if (redMode) Color(0x88EF4444) else Color(0x667DD3FC)
                CelestialCatalog.CONSTELLATION_LINES.forEach { cl ->
                    val a = bodyScreen[cl.starIdA]
                    val b = bodyScreen[cl.starIdB]
                    if (a != null && b != null && hypot(a.x - b.x, a.y - b.y) < w * 0.9f) {
                        drawLine(lineColor, Offset(a.x, a.y), Offset(b.x, b.y), strokeWidth = 2.2f)
                    }
                }
            }

            // Draw celestial bodies
            state.sky.bodies.forEach { body ->
                val sp = bodyScreen[body.id] ?: return@forEach
                if (sp.x !in -60f..(w + 60f) || sp.y !in -60f..(h + 60f)) return@forEach

                val rawColor = Color(body.colorHex)
                val c = if (redMode) Color(0xFFEF4444) else rawColor
                val isSelected = state.selectedBodyId == body.id || state.guidedBodyId == body.id

                when (body.id) {
                    "sun" -> {
                        drawCircle(c.copy(alpha = 0.28f), radius = 56f, center = Offset(sp.x, sp.y))
                        drawCircle(c, radius = 26f, center = Offset(sp.x, sp.y))
                    }
                    "moon" -> {
                        drawCircle(c.copy(alpha = 0.25f), radius = 40f, center = Offset(sp.x, sp.y))
                        drawCircle(c, radius = 20f, center = Offset(sp.x, sp.y))
                    }
                    "saturn" -> {
                        drawCircle(c.copy(alpha = 0.25f), radius = 24f, center = Offset(sp.x, sp.y))
                        drawOval(
                            color = c,
                            topLeft = Offset(sp.x - 22f, sp.y - 6f),
                            size = androidx.compose.ui.geometry.Size(44f, 12f),
                            style = Stroke(width = 3f)
                        )
                        drawCircle(c, radius = 10f, center = Offset(sp.x, sp.y))
                    }
                    else -> {
                        val r = when (body.category) {
                            CelestialCategory.SOLAR_SYSTEM -> 12f
                            CelestialCategory.DEEP_SKY -> 11f
                            CelestialCategory.STAR -> ((3.8 - body.magnitude).coerceIn(1.5, 5.5) * 2.2).toFloat()
                        }
                        if (body.category == CelestialCategory.DEEP_SKY) {
                            drawCircle(c, radius = r, center = Offset(sp.x, sp.y), style = Stroke(width = 2.6f))
                        } else {
                            drawCircle(c.copy(alpha = 0.25f), radius = r * 2.2f, center = Offset(sp.x, sp.y))
                            drawCircle(c, radius = r, center = Offset(sp.x, sp.y))
                        }
                    }
                }

                if (isSelected) {
                    drawCircle(accentColor, radius = 34f, center = Offset(sp.x, sp.y), style = Stroke(width = 3.5f))
                }

                val showLabel = body.category != CelestialCategory.STAR || body.magnitude <= 1.7 || isSelected
                if (showLabel) {
                    labelPaint.textSize = if (body.category == CelestialCategory.SOLAR_SYSTEM) 30f else 24f
                    drawContext.canvas.nativeCanvas.drawText(body.nameEs, sp.x + 18f, sp.y + 8f, labelPaint)
                }
            }

            // Target Finder Compass Arrow if user selected a guided body
            state.guidedBody?.let { target ->
                val g = SkyProjector.computeTargetGuidance(target.azimuthDeg, target.altitudeDeg, camAz, camAlt)
                if (!g.isInFrontAndVisible) {
                    val cx = w / 2f
                    val cy = h / 2f
                    val ringR = minOf(w, h) * 0.30f
                    val ax = cx + ringR * cos(g.screenAngleRad)
                    val ay = cy + ringR * sin(g.screenAngleRad)
                    val dirX = cos(g.screenAngleRad)
                    val dirY = sin(g.screenAngleRad)
                    val perpX = -dirY
                    val perpY = dirX
                    val arrow = Path().apply {
                        moveTo(ax + dirX * 26f, ay + dirY * 26f)
                        lineTo(ax - dirX * 14f + perpX * 16f, ay - dirY * 14f + perpY * 16f)
                        lineTo(ax - dirX * 14f - perpX * 16f, ay - dirY * 14f - perpY * 16f)
                        close()
                    }
                    drawPath(arrow, color = Color(0xFFFDE047))
                    cardinalPaint.textSize = 28f
                    cardinalPaint.color = Color(0xFFFDE047).toArgb()
                    drawContext.canvas.nativeCanvas.drawText(
                        "${target.nameEs} (${g.angularDistanceDeg.roundToInt()}°)",
                        ax,
                        ay + 42f,
                        cardinalPaint
                    )
                }
            }

            // Center aiming reticle
            drawCircle(accentColor.copy(alpha = 0.55f), radius = 14f, center = Offset(w / 2f, h / 2f), style = Stroke(width = 2f))
        }

        // 3. Top Compass & Camera Controls HUD
        Column(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Surface(
                color = Color.Black.copy(alpha = 0.58f),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Explore, contentDescription = null, tint = accentColor, modifier = Modifier.size(22.dp))
                        Spacer(Modifier.width(8.dp))
                        Column {
                            Text(
                                "${AstronomyEngine.cardinalDirectionEs(camAz)}  ${camAz.roundToInt()}°  ·  Alt ${camAlt.roundToInt()}°",
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                fontSize = 15.sp
                            )
                            Text(
                                "${state.observer.name} · Luna ${state.sky.moonPhasePercent}%",
                                fontSize = 11.sp,
                                color = Color(0xFFCBD5E1)
                            )
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = accentColor.copy(alpha = 0.2f)
                    ) {
                        Text(
                            if (state.useCompassSensors && state.compass.hasLiveSensor) "BRÚJULA" else "MANUAL",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = accentColor,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                FilterChip(
                    selected = state.cameraArEnabled && hasCameraPermission,
                    onClick = {
                        if (!hasCameraPermission) onRequestCameraPermission() else onToggleCameraAr()
                    },
                    label = { Text("Cámara AR", fontSize = 12.sp) },
                    leadingIcon = {
                        Icon(
                            if (state.cameraArEnabled && hasCameraPermission) Icons.Rounded.PhotoCamera else Icons.Rounded.VideocamOff,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                )
                FilterChip(
                    selected = state.useCompassSensors,
                    onClick = onToggleCompass,
                    label = { Text("Brújula", fontSize = 12.sp) },
                    leadingIcon = { Icon(Icons.Rounded.Explore, contentDescription = null, modifier = Modifier.size(16.dp)) }
                )
                FilterChip(
                    selected = state.showConstellations,
                    onClick = onToggleConstellations,
                    label = { Text("Líneas", fontSize = 12.sp) },
                    leadingIcon = { Icon(Icons.Rounded.Polyline, contentDescription = null, modifier = Modifier.size(16.dp)) }
                )
                FilterChip(
                    selected = state.showGrid,
                    onClick = onToggleGrid,
                    label = { Text("Red", fontSize = 12.sp) },
                    leadingIcon = { Icon(Icons.Rounded.GridOn, contentDescription = null, modifier = Modifier.size(16.dp)) }
                )
                FilterChip(
                    selected = state.nightVisionRed,
                    onClick = onToggleNightVision,
                    label = { Text("Rojo", fontSize = 12.sp) },
                    leadingIcon = { Icon(Icons.Rounded.Nightlight, contentDescription = null, modifier = Modifier.size(16.dp)) }
                )
            }

            if (state.cameraArEnabled && !hasCameraPermission) {
                Surface(
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.clickable(onClick = onRequestCameraPermission)
                ) {
                    Text(
                        "Pulsa aquí para activar el permiso de cámara y superponer los astros sobre tu entorno real.",
                        fontSize = 12.sp,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }
        }

        // 4. Selected Celestial Body Detail Card
        state.selectedBody?.let { body ->
            Surface(
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
                shape = RoundedCornerShape(22.dp),
                shadowElevation = 8.dp,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(12.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(body.nameEs, fontWeight = FontWeight.Bold, fontSize = 19.sp)
                            Text(
                                "${body.subtitleEs} · Mag ${String.format("%.1f", body.magnitude)} · ${body.distanceLabel}",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(onClick = { onSelectBody(null) }) {
                            Icon(Icons.Rounded.Close, contentDescription = "Cerrar")
                        }
                    }
                    Text(
                        "Azimut: ${body.azimuthDeg.roundToInt()}° (${AstronomyEngine.cardinalDirectionEs(body.azimuthDeg)})  ·  Altitud: ${body.altitudeDeg.roundToInt()}°  ·  " +
                            if (body.isVisibleAboveHorizon) "Sobre el horizonte ✓" else "Bajo el horizonte",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (body.isVisibleAboveHorizon) Color(0xFF4ADE80) else Color(0xFFFCA5A5)
                    )
                    Text(body.descriptionEs, fontSize = 13.sp)
                    Spacer(Modifier.height(4.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        val isGuided = state.guidedBodyId == body.id
                        Button(
                            onClick = { onGuideBody(if (isGuided) null else body.id) },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Rounded.Navigation, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(if (isGuided) "Quitar guía" else "Guiar con brújula")
                        }
                        if (state.guidedBodyId != null) {
                            OutlinedButton(onClick = { onGuideBody(null) }) { Text("Limpiar") }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CameraPreviewBackground(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val previewView = remember { PreviewView(context) }

    DisposableEffect(lifecycleOwner) {
        val future = ProcessCameraProvider.getInstance(context)
        val listener = Runnable {
            runCatching {
                val cameraProvider = future.get()
                val preview = Preview.Builder().build().also {
                    it.setSurfaceProvider(previewView.surfaceProvider)
                }
                cameraProvider.unbindAll()
                val selector = if (cameraProvider.hasCamera(CameraSelector.DEFAULT_BACK_CAMERA)) {
                    CameraSelector.DEFAULT_BACK_CAMERA
                } else {
                    CameraSelector.DEFAULT_FRONT_CAMERA
                }
                cameraProvider.bindToLifecycle(lifecycleOwner, selector, preview)
            }
        }
        future.addListener(listener, ContextCompat.getMainExecutor(context))
        onDispose {
            runCatching { future.get().unbindAll() }
        }
    }

    AndroidView(factory = { previewView }, modifier = modifier)
}
