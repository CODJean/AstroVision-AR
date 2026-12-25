# AstroVision AR — Mapa Estelar en Realidad Aumentada para Android

Aplicación nativa Android (**Kotlin + Jetpack Compose + CameraX + Sensor Fusion + WorkManager**) para ver en tiempo real la posición de astros sobre tu entorno real mediante la **cámara y la brújula**, con **notificaciones de eventos astronómicos**.

## Descargar APK

- **[Descargar AstroVision-AR.apk (v1.0.0)](https://github.com/CODJean/AstroVision-AR/releases/download/v1.0.0/AstroVision-AR.apk)**

## Funciones principales

- **Cámara en vivo en Realidad Aumentada (`CameraX`)**:
  - Superpone el cielo real directamente sobre la imagen de la cámara trasera (con alternativa de modo nocturno oscuro si desactivas la cámara o falta permiso).
  - Incluye **Modo Visión Nocturna Roja** para no deslumbrar tus ojos al observar estrellas.
- **Brújula 3D y orientación en tiempo real**:
  - Fusión de sensores `TYPE_ROTATION_VECTOR` (con fallback a acelerómetro + magnetómetro) remapeada automáticamente para móvil/tablet en vertical u horizontal.
  - Cinta de orientación cardinal (`N, NE, E, SE, S, SO, O, NO`), cuadrícula Alt/Az y **flecha guía** en pantalla para apuntar hacia cualquier astro seleccionado.
  - También permite **arrastrar y hacer zoom (FOV)** manualmente en el mapa estelar.
- **Motor astronómico real (`AstronomyEngine`)**:
  - Fecha Juliana, Tiempo Sideral Local y conversión Ecuatorial → Horizontal (`Azimut 0°–360°`, `Altitud -90°..+90°`).
  - **Sol, Luna (con fase e iluminación %), los 7 planetas** (Mercurio, Venus, Marte, Júpiter, Saturno con anillos, Urano y Neptuno), **~45 estrellas brillantes** con 9 constelaciones (*Orión, Osa Mayor, Casiopea, Cruz del Sur, Escorpio, Leo, Tauro, Cisne, Géminis*) y objetos de cielo profundo **Messier** (`M31`, `M42`, `M45`, `M8`, `M13`).
- **Eventos astronómicos y notificaciones (`WorkManager`)**:
  - Calendario automático de **fases lunares calculadas**, **lluvias de estrellas** (Cuadrántidas, Líridas, Perseidas, Oriónidas, Leónidas, Gemínidas, etc.), **eclipses (2026–2028)**, **solsticios/equinoccios** y **oposiciones planetarias**.
  - Recordatorios por evento con **`OneTimeWorkRequest`** + verificación periódica en segundo plano (`PeriodicWorkRequest`) + botón **"Probar alerta"** para verificar las notificaciones al instante.
  - Selector de ubicación por **GPS** o lista de ciudades.

## Instalación

1. Descarga **[AstroVision-AR.apk](https://github.com/CODJean/AstroVision-AR/releases/download/v1.0.0/AstroVision-AR.apk)** y ábrelo en tu Android (permite *"Instalar apps desconocidas"* si te lo pide).
2. O instálalo por ADB:
   ```powershell
   adb install -r AstroVision-AR.apk
   ```

## Compilar desde código fuente

```powershell
$env:JAVA_HOME = "$env:LOCALAPPDATA\Android\jdk-17"
$env:ANDROID_HOME = "$env:LOCALAPPDATA\Android\Sdk"
.\gradlew.bat testDebugUnitTest assembleDebug
```
