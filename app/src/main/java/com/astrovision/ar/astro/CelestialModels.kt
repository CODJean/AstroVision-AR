package com.astrovision.ar.astro

enum class CelestialCategory(val labelEs: String) {
    SOLAR_SYSTEM("Sistema Solar"),
    STAR("Estrellas"),
    DEEP_SKY("Cielo Profundo")
}

data class ObserverLocation(
    val name: String,
    val latitudeDeg: Double,
    val longitudeDeg: Double
) {
    companion object {
        val DEFAULT = ObserverLocation("Madrid, ES", 40.4168, -3.7038)
        val PRESETS = listOf(
            ObserverLocation("Madrid, ES", 40.4168, -3.7038),
            ObserverLocation("Barcelona, ES", 41.3874, 2.1686),
            ObserverLocation("Ciudad de México, MX", 19.4326, -99.1332),
            ObserverLocation("Buenos Aires, AR", -34.6037, -58.3816),
            ObserverLocation("Bogotá, CO", 4.7110, -74.0721),
            ObserverLocation("Lima, PE", -12.0464, -77.0428),
            ObserverLocation("Santiago, CL", -33.4489, -70.6693),
            ObserverLocation("Quito, EC", -0.1807, -78.4678),
            ObserverLocation("Caracas, VE", 10.4806, -66.9036),
            ObserverLocation("Miami, US", 25.7617, -80.1918)
        )
    }
}

data class StarCatalogEntry(
    val id: String,
    val nameEs: String,
    val raHours: Double,
    val decDeg: Double,
    val magnitude: Double,
    val colorHex: Long,
    val constellationEs: String,
    val distanceLabel: String,
    val descriptionEs: String
)

data class DeepSkyEntry(
    val id: String,
    val nameEs: String,
    val subtitleEs: String,
    val raHours: Double,
    val decDeg: Double,
    val magnitude: Double,
    val colorHex: Long,
    val constellationEs: String,
    val distanceLabel: String,
    val descriptionEs: String
)

data class ConstellationLine(
    val constellationEs: String,
    val starIdA: String,
    val starIdB: String
)

data class CelestialBody(
    val id: String,
    val nameEs: String,
    val subtitleEs: String,
    val category: CelestialCategory,
    val raDeg: Double,
    val decDeg: Double,
    val azimuthDeg: Double,
    val altitudeDeg: Double,
    val magnitude: Double,
    val colorHex: Long,
    val distanceLabel: String,
    val phasePercent: Int? = null,
    val constellationEs: String = "",
    val descriptionEs: String = ""
) {
    val isVisibleAboveHorizon: Boolean get() = altitudeDeg >= 0.0
}

data class SkySnapshot(
    val timestampMillis: Long,
    val julianDate: Double,
    val localSiderealTimeDeg: Double,
    val observer: ObserverLocation,
    val bodies: List<CelestialBody>,
    val moonPhaseNameEs: String,
    val moonPhasePercent: Int
) {
    fun findBody(id: String): CelestialBody? = bodies.firstOrNull { it.id == id }
}
