package com.astrovision.ar.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.astrovision.ar.astro.AstronomyEngine
import com.astrovision.ar.astro.CelestialBody
import com.astrovision.ar.astro.ObserverLocation
import com.astrovision.ar.astro.SkySnapshot
import com.astrovision.ar.events.AstronomicalEvent
import com.astrovision.ar.events.AstronomicalEventsEngine
import com.astrovision.ar.notifications.AstroNotificationHelper
import com.astrovision.ar.sensors.CompassAccuracy
import com.astrovision.ar.sensors.CompassOrientation
import com.astrovision.ar.sensors.ObserverLocationProvider
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

enum class AstroTab { AR_SKY, CATALOG, EVENTS }

data class AstroUiState(
    val activeTab: AstroTab = AstroTab.AR_SKY,
    val observer: ObserverLocation = ObserverLocation.DEFAULT,
    val sky: SkySnapshot = AstronomyEngine.computeFullSkySnapshot(System.currentTimeMillis(), ObserverLocation.DEFAULT),
    val compass: CompassOrientation = CompassOrientation(),
    val useCompassSensors: Boolean = true,
    val manualAzimuthDeg: Double = 180.0,
    val manualAltitudeDeg: Double = 32.0,
    val horizontalFovDeg: Double = 58.0,
    val cameraArEnabled: Boolean = true,
    val nightVisionRed: Boolean = false,
    val showConstellations: Boolean = true,
    val showGrid: Boolean = true,
    val selectedBodyId: String? = null,
    val guidedBodyId: String? = null,
    val events: List<AstronomicalEvent> = emptyList(),
    val subscribedEventIds: Set<String> = emptySet(),
    val toastMessage: String? = null
) {
    val activeAzimuthDeg: Double
        get() = if (useCompassSensors && compass.hasLiveSensor) compass.azimuthDeg else manualAzimuthDeg

    val activeAltitudeDeg: Double
        get() = if (useCompassSensors && compass.hasLiveSensor) compass.altitudeDeg else manualAltitudeDeg

    val selectedBody: CelestialBody?
        get() = selectedBodyId?.let { sky.findBody(it) }

    val guidedBody: CelestialBody?
        get() = guidedBodyId?.let { sky.findBody(it) }
}

class AstroViewModel(application: Application) : AndroidViewModel(application) {
    private val locationProvider = ObserverLocationProvider(application)
    private val _uiState = MutableStateFlow(AstroUiState())
    val uiState: StateFlow<AstroUiState> = _uiState.asStateFlow()

    init {
        val savedLoc = locationProvider.loadSavedLocation()
        val now = System.currentTimeMillis()
        val events = AstronomicalEventsEngine.generateUpcomingEvents(now)
        val subscribed = AstroNotificationHelper.getSubscribedEventIds(application)
        _uiState.update {
            it.copy(
                observer = savedLoc,
                sky = AstronomyEngine.computeFullSkySnapshot(now, savedLoc),
                events = events,
                subscribedEventIds = subscribed
            )
        }

        // Refresh ephemeris smoothly every 2 seconds
        viewModelScope.launch {
            while (isActive) {
                delay(2000L)
                val obs = _uiState.value.observer
                val snap = AstronomyEngine.computeFullSkySnapshot(System.currentTimeMillis(), obs)
                _uiState.update { it.copy(sky = snap) }
            }
        }
    }

    fun consumeToast() {
        _uiState.update { it.copy(toastMessage = null) }
    }

    fun showToast(msg: String) {
        _uiState.update { it.copy(toastMessage = msg) }
    }

    fun selectTab(tab: AstroTab) {
        _uiState.update { it.copy(activeTab = tab) }
    }

    fun onCompassUpdate(orientation: CompassOrientation) {
        _uiState.update { it.copy(compass = orientation) }
    }

    fun toggleUseCompass() {
        _uiState.update { state ->
            val next = !state.useCompassSensors
            if (!next) {
                state.copy(
                    useCompassSensors = false,
                    manualAzimuthDeg = state.activeAzimuthDeg,
                    manualAltitudeDeg = state.activeAltitudeDeg
                )
            } else {
                state.copy(useCompassSensors = true)
            }
        }
    }

    fun panManual(deltaScreenX: Float, deltaScreenY: Float) {
        _uiState.update { state ->
            val dAz = -deltaScreenX * (state.horizontalFovDeg / 900.0)
            val dAlt = deltaScreenY * (state.horizontalFovDeg / 900.0)
            state.copy(
                useCompassSensors = false,
                manualAzimuthDeg = AstronomyEngine.normalize360(state.manualAzimuthDeg + dAz),
                manualAltitudeDeg = (state.manualAltitudeDeg + dAlt).coerceIn(-85.0, 88.0)
            )
        }
    }

    fun zoomFov(scaleFactor: Float) {
        _uiState.update { state ->
            val nextFov = (state.horizontalFovDeg / scaleFactor).coerceIn(28.0, 95.0)
            state.copy(horizontalFovDeg = nextFov)
        }
    }

    fun toggleCameraAr() {
        _uiState.update { it.copy(cameraArEnabled = !it.cameraArEnabled) }
    }

    fun toggleNightVision() {
        _uiState.update { it.copy(nightVisionRed = !it.nightVisionRed) }
    }

    fun toggleConstellations() {
        _uiState.update { it.copy(showConstellations = !it.showConstellations) }
    }

    fun toggleGrid() {
        _uiState.update { it.copy(showGrid = !it.showGrid) }
    }

    fun selectBody(bodyId: String?) {
        _uiState.update { it.copy(selectedBodyId = bodyId) }
    }

    fun guideToBody(bodyId: String?) {
        _uiState.update {
            it.copy(
                guidedBodyId = bodyId,
                selectedBodyId = bodyId,
                activeTab = if (bodyId != null) AstroTab.AR_SKY else it.activeTab
            )
        }
        if (bodyId != null) {
            val body = _uiState.value.sky.findBody(bodyId)
            if (body != null) {
                showToast("Sigue la flecha de la brújula hacia ${body.nameEs}")
            }
        }
    }

    fun setObserverLocation(location: ObserverLocation) {
        locationProvider.saveLocation(location)
        val snap = AstronomyEngine.computeFullSkySnapshot(System.currentTimeMillis(), location)
        _uiState.update { it.copy(observer = location, sky = snap) }
        showToast("Ubicación actualizada: ${location.name}")
    }

    fun tryUpdateFromGps() {
        val gps = locationProvider.fetchLastKnownGpsLocation()
        if (gps != null) {
            setObserverLocation(gps)
        } else {
            showToast("No hay lectura GPS disponible aún. Puedes elegir una ciudad manualmente.")
        }
    }

    fun toggleEventReminder(event: AstronomicalEvent, enabled: Boolean) {
        AstroNotificationHelper.setEventReminderEnabled(getApplication(), event, enabled)
        val updated = AstroNotificationHelper.getSubscribedEventIds(getApplication())
        _uiState.update { it.copy(subscribedEventIds = updated) }
        showToast(if (enabled) "Recordatorio activado para ${event.titleEs}" else "Recordatorio cancelado")
    }

    fun sendTestNotification() {
        val next = _uiState.value.events.firstOrNull()
        val ok = AstroNotificationHelper.sendTestNotification(getApplication(), next)
        showToast(if (ok) "Notificación enviada. Revisa la barra de estado." else "Concede permiso de notificaciones en Android.")
    }

    fun locateEventInAr(event: AstronomicalEvent) {
        val bodyId = event.targetBodyId
        if (bodyId != null && _uiState.value.sky.findBody(bodyId) != null) {
            guideToBody(bodyId)
        } else {
            _uiState.update { it.copy(activeTab = AstroTab.AR_SKY) }
            showToast("Abre la cámara AR mirando al cielo para ver ${event.titleEs}")
        }
    }

    val compassStatusText: String
        get() = when {
            !_uiState.value.useCompassSensors -> "Modo manual (arrastra)"
            _uiState.value.compass.accuracy == CompassAccuracy.LOW -> "Calibra brújula (8)"
            _uiState.value.compass.hasLiveSensor -> "Brújula activa"
            else -> "Sin sensor brújula"
        }
}
