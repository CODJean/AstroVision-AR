package com.astrovision.ar

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.core.content.ContextCompat
import com.astrovision.ar.sensors.CompassSensorController
import com.astrovision.ar.ui.ArSkyScreen
import com.astrovision.ar.ui.AstroTab
import com.astrovision.ar.ui.AstroViewModel
import com.astrovision.ar.ui.CatalogScreen
import com.astrovision.ar.ui.EventsScreen
import com.astrovision.ar.ui.theme.AstroVisionTheme

class MainActivity : ComponentActivity() {

    private val viewModel: AstroViewModel by viewModels()
    private lateinit var compassController: CompassSensorController

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        compassController = CompassSensorController(this) { orientation ->
            viewModel.onCompassUpdate(orientation)
        }

        setContent {
            val state by viewModel.uiState.collectAsState()
            val snackbarHostState = remember { SnackbarHostState() }

            var hasCameraPerm by remember {
                mutableStateOf(
                    ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
                )
            }
            var hasNotifPerm by remember {
                mutableStateOf(
                    Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
                        ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
                )
            }

            val cameraPermLauncher = rememberLauncherForActivityResult(
                ActivityResultContracts.RequestPermission()
            ) { granted ->
                hasCameraPerm = granted
                if (!granted) viewModel.showToast("Cámara desactivada: usando modo mapa nocturno.")
            }

            val locationPermLauncher = rememberLauncherForActivityResult(
                ActivityResultContracts.RequestMultiplePermissions()
            ) { map ->
                val ok = map[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                    map[Manifest.permission.ACCESS_COARSE_LOCATION] == true
                if (ok) viewModel.tryUpdateFromGps()
                else viewModel.showToast("Puedes elegir tu ciudad manualmente en Ubicación.")
            }

            val notifPermLauncher = rememberLauncherForActivityResult(
                ActivityResultContracts.RequestPermission()
            ) { granted ->
                hasNotifPerm = granted
                if (granted) viewModel.sendTestNotification()
            }

            LaunchedEffect(Unit) {
                if (!hasCameraPerm) {
                    cameraPermLauncher.launch(Manifest.permission.CAMERA)
                }
            }

            LaunchedEffect(state.toastMessage) {
                val msg = state.toastMessage
                if (!msg.isNullOrBlank()) {
                    snackbarHostState.showSnackbar(msg)
                    viewModel.consumeToast()
                }
            }

            AstroVisionTheme(nightVisionRed = state.nightVisionRed) {
                Scaffold(
                    snackbarHost = { SnackbarHost(snackbarHostState) },
                    bottomBar = {
                        NavigationBar {
                            NavigationBarItem(
                                selected = state.activeTab == AstroTab.AR_SKY,
                                onClick = { viewModel.selectTab(AstroTab.AR_SKY) },
                                icon = { Icon(Icons.Rounded.Explore, contentDescription = "Cámara AR") },
                                label = { Text("Cámara AR") }
                            )
                            NavigationBarItem(
                                selected = state.activeTab == AstroTab.CATALOG,
                                onClick = { viewModel.selectTab(AstroTab.CATALOG) },
                                icon = { Icon(Icons.Rounded.AutoAwesome, contentDescription = "Astros") },
                                label = { Text("Astros") }
                            )
                            NavigationBarItem(
                                selected = state.activeTab == AstroTab.EVENTS,
                                onClick = { viewModel.selectTab(AstroTab.EVENTS) },
                                icon = { Icon(Icons.Rounded.Notifications, contentDescription = "Eventos") },
                                label = { Text("Eventos") }
                            )
                        }
                    }
                ) { innerPadding ->
                    Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
                        when (state.activeTab) {
                            AstroTab.AR_SKY -> ArSkyScreen(
                                state = state,
                                hasCameraPermission = hasCameraPerm,
                                onRequestCameraPermission = { cameraPermLauncher.launch(Manifest.permission.CAMERA) },
                                onPanManual = viewModel::panManual,
                                onZoomFov = viewModel::zoomFov,
                                onToggleCompass = viewModel::toggleUseCompass,
                                onToggleCameraAr = viewModel::toggleCameraAr,
                                onToggleNightVision = viewModel::toggleNightVision,
                                onToggleConstellations = viewModel::toggleConstellations,
                                onToggleGrid = viewModel::toggleGrid,
                                onSelectBody = viewModel::selectBody,
                                onGuideBody = viewModel::guideToBody
                            )
                            AstroTab.CATALOG -> CatalogScreen(
                                state = state,
                                onGuideBody = viewModel::guideToBody
                            )
                            AstroTab.EVENTS -> EventsScreen(
                                state = state,
                                hasNotificationPermission = hasNotifPerm,
                                onRequestNotificationPermission = {
                                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                        notifPermLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                    } else {
                                        viewModel.sendTestNotification()
                                    }
                                },
                                onRequestGpsLocation = {
                                    locationPermLauncher.launch(
                                        arrayOf(
                                            Manifest.permission.ACCESS_FINE_LOCATION,
                                            Manifest.permission.ACCESS_COARSE_LOCATION
                                        )
                                    )
                                },
                                onSelectPresetLocation = viewModel::setObserverLocation,
                                onToggleReminder = viewModel::toggleEventReminder,
                                onSendTestNotification = viewModel::sendTestNotification,
                                onLocateEventInAr = viewModel::locateEventInAr
                            )
                        }
                    }
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        compassController.start()
    }

    override fun onPause() {
        super.onPause()
        compassController.stop()
    }
}
