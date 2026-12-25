package com.astrovision.ar.astro

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Pure-Kotlin real astronomical ephemeris engine computing:
 * - Julian Date & Local Sidereal Time
 * - Sun & Moon (with illuminated phase percentage & Spanish phase name)
 * - Keplerian positions for Mercury, Venus, Mars, Jupiter, Saturn, Uranus, and Neptune
 * - Equatorial (RA/Dec) -> Horizontal (Azimuth 0–360°, Altitude -90..+90°) conversion
 */
object AstronomyEngine {

    private const val DEG_TO_RAD = PI / 180.0
    private const val RAD_TO_DEG = 180.0 / PI

    fun normalize360(deg: Double): Double {
        var x = deg % 360.0
        if (x < 0.0) x += 360.0
        return x
    }

    fun toJulianDate(epochMillis: Long): Double = epochMillis / 86_400_000.0 + 2440587.5

    fun localSiderealTimeDeg(jd: Double, longitudeDeg: Double): Double {
        val d = jd - 2451545.0
        val gmst = normalize360(280.46061837 + 360.98564736629 * d)
        return normalize360(gmst + longitudeDeg)
    }

    /**
     * Converts Equatorial `(raDeg, decDeg)` to Horizontal `(azimuthDeg, altitudeDeg)`
     * where Azimuth `0° = Norte, 90° = Este, 180° = Sur, 270° = Oeste`.
     */
    fun equatorialToHorizontal(
        raDeg: Double,
        decDeg: Double,
        latDeg: Double,
        lstDeg: Double
    ): Pair<Double, Double> {
        val haRad = normalize360(lstDeg - raDeg) * DEG_TO_RAD
        val decRad = decDeg * DEG_TO_RAD
        val latRad = latDeg * DEG_TO_RAD

        val sinAlt = (sin(decRad) * sin(latRad) + cos(decRad) * cos(latRad) * cos(haRad)).coerceIn(-1.0, 1.0)
        val altRad = asin(sinAlt)

        val y = -cos(decRad) * sin(haRad)
        val x = sin(decRad) * cos(latRad) - cos(decRad) * sin(latRad) * cos(haRad)
        val azDeg = normalize360(atan2(y, x) * RAD_TO_DEG)
        return azDeg to (altRad * RAD_TO_DEG)
    }

    private fun eclipticToEquatorial(lonDeg: Double, latDeg: Double, obliquityDeg: Double): Pair<Double, Double> {
        val l = lonDeg * DEG_TO_RAD
        val b = latDeg * DEG_TO_RAD
        val eps = obliquityDeg * DEG_TO_RAD

        val ra = atan2(sin(l) * cos(eps) - (sin(b) / cos(b).coerceAtLeast(1e-6)) * sin(eps), cos(l))
        val dec = asin((sin(b) * cos(eps) + cos(b) * sin(eps) * sin(l)).coerceIn(-1.0, 1.0))
        return normalize360(ra * RAD_TO_DEG) to (dec * RAD_TO_DEG)
    }

    data class SunPosition(val raDeg: Double, val decDeg: Double, val eclipticLonDeg: Double, val distanceAu: Double)

    fun computeSun(jd: Double): SunPosition {
        val d = jd - 2451545.0
        val g = normalize360(357.529 + 0.98560028 * d)
        val q = normalize360(280.459 + 0.98564736 * d)
        val lon = normalize360(q + 1.915 * sin(g * DEG_TO_RAD) + 0.020 * sin(2.0 * g * DEG_TO_RAD))
        val eps = 23.439 - 0.00000036 * d
        val distAu = 1.00014 - 0.01671 * cos(g * DEG_TO_RAD) - 0.00014 * cos(2.0 * g * DEG_TO_RAD)
        val (ra, dec) = eclipticToEquatorial(lon, 0.0, eps)
        return SunPosition(ra, dec, lon, distAu)
    }

    data class MoonPosition(
        val raDeg: Double,
        val decDeg: Double,
        val eclipticLonDeg: Double,
        val phasePercent: Int,
        val phaseNameEs: String,
        val elongationDeg: Double
    )

    fun computeMoon(jd: Double, sunEclipticLonDeg: Double): MoonPosition {
        val d = jd - 2451545.0
        val l = normalize360(218.316 + 13.176396 * d)
        val m = normalize360(134.963 + 13.064993 * d)
        val f = normalize360(93.272 + 13.229350 * d)
        val sunM = normalize360(357.529 + 0.98560028 * d)

        val elong = normalize360(l - sunEclipticLonDeg)
        val lon = normalize360(
            l + 6.289 * sin(m * DEG_TO_RAD) +
                1.274 * sin((2 * elong - m) * DEG_TO_RAD) +
                0.658 * sin(2 * elong * DEG_TO_RAD) -
                0.186 * sin(sunM * DEG_TO_RAD)
        )
        val lat = 5.128 * sin(f * DEG_TO_RAD) + 0.280 * sin((m + f) * DEG_TO_RAD)
        val eps = 23.439 - 0.00000036 * d
        val (ra, dec) = eclipticToEquatorial(lon, lat, eps)

        val moonElong = normalize360(lon - sunEclipticLonDeg)
        val illumFraction = (1.0 - cos(moonElong * DEG_TO_RAD)) / 2.0
        val phasePercent = (illumFraction * 100.0).roundToInt().coerceIn(0, 100)
        val phaseName = when {
            moonElong < 22.5 || moonElong >= 337.5 -> "Luna Nueva"
            moonElong < 67.5 -> "Creciente Iluminada"
            moonElong < 112.5 -> "Cuarto Creciente"
            moonElong < 157.5 -> "Gibosa Creciente"
            moonElong < 202.5 -> "Luna Llena"
            moonElong < 247.5 -> "Gibosa Menguante"
            moonElong < 292.5 -> "Cuarto Menguante"
            else -> "Menguante"
        }
        return MoonPosition(ra, dec, lon, phasePercent, phaseName, moonElong)
    }

    private data class PlanetElements(
        val id: String,
        val nameEs: String,
        val n0: Double, val nDot: Double,
        val i0: Double, val iDot: Double,
        val w0: Double, val wDot: Double,
        val a: Double,
        val e0: Double, val eDot: Double,
        val m0: Double, val mDot: Double,
        val baseMag: Double,
        val colorHex: Long,
        val descriptionEs: String
    )

    private val PLANETS = listOf(
        PlanetElements("mercury", "Mercurio", 48.3313, 3.24587e-5, 7.0047, 5.0e-8, 29.1241, 1.01444e-5, 0.387098, 0.205635, 5.59e-10, 168.6562, 4.0923344368, -0.4, 0xFFCBD5E1, "El planeta más cercano al Sol; visible cerca del horizonte al alba o anochecer."),
        PlanetElements("venus", "Venus", 76.6799, 2.46590e-5, 3.3946, 2.75e-8, 54.8910, 1.38374e-5, 0.723330, 0.006773, -1.302e-9, 48.0052, 1.6021302244, -4.4, 0xFFFFFBEB, "El lucero más brillante del cielo después del Sol y la Luna."),
        PlanetElements("mars", "Marte", 49.5574, 2.11081e-5, 1.8497, -1.78e-8, 286.5016, 2.92961e-5, 1.523688, 0.093405, 2.516e-9, 18.6021, 0.5240207766, -1.2, 0xFFF97316, "El Planeta Rojo, con reflejo anaranjado inconfundible."),
        PlanetElements("jupiter", "Júpiter", 100.4542, 2.76854e-5, 1.3030, -1.557e-7, 273.8777, 1.64505e-5, 5.20256, 0.048498, 4.469e-9, 19.8950, 0.0830853001, -2.5, 0xFFFDE68A, "El gigante gaseoso mayor; sus 4 lunas galileanas se ven con prismáticos."),
        PlanetElements("saturn", "Saturno", 113.6634, 2.38980e-5, 2.4886, -1.081e-7, 339.3939, 2.97661e-5, 9.55475, 0.055546, -9.499e-9, 316.9670, 0.0334442282, 0.5, 0xFFE9D5A1, "Célebre por su majestuoso sistema de anillos."),
        PlanetElements("uranus", "Urano", 74.0005, 1.3978e-5, 0.7733, 1.9e-8, 96.6612, 3.0565e-5, 19.18171, 0.047318, 7.45e-9, 142.5905, 0.011725806, 5.7, 0xFF67E8F9, "Gigante helado de tono aguamarina."),
        PlanetElements("neptune", "Neptuno", 131.7806, 3.0173e-5, 1.7700, -2.55e-7, 272.8461, -6.027e-6, 30.05826, 0.008606, 2.15e-9, 260.2471, 0.005995147, 7.8, 0xFF60A5FA, "El planeta más lejano del Sistema Solar.")
    )

    private fun heliocentricXYZ(el: PlanetElements, d: Double): Triple<Double, Double, Double> {
        val N = normalize360(el.n0 + el.nDot * d) * DEG_TO_RAD
        val i = (el.i0 + el.iDot * d) * DEG_TO_RAD
        val w = normalize360(el.w0 + el.wDot * d) * DEG_TO_RAD
        val e = el.e0 + el.eDot * d
        val M = normalize360(el.m0 + el.mDot * d) * DEG_TO_RAD

        // Solve Kepler's equation iteratively: E - e*sin(E) = M
        var E = M + e * sin(M) * (1.0 + e * cos(M))
        repeat(4) {
            val delta = (E - e * sin(E) - M) / (1.0 - e * cos(E))
            E -= delta
        }

        val xv = el.a * (cos(E) - e)
        val yv = el.a * (sqrt((1.0 - e * e).coerceAtLeast(0.0)) * sin(E))
        val v = atan2(yv, xv)
        val r = sqrt(xv * xv + yv * yv)

        val xh = r * (cos(N) * cos(v + w) - sin(N) * sin(v + w) * cos(i))
        val yh = r * (sin(N) * cos(v + w) + cos(N) * sin(v + w) * cos(i))
        val zh = r * (sin(v + w) * sin(i))
        return Triple(xh, yh, zh)
    }

    fun computeFullSkySnapshot(epochMillis: Long, observer: ObserverLocation): SkySnapshot {
        val jd = toJulianDate(epochMillis)
        val d = jd - 2451543.5 // epoch for Schlyter orbital elements (1999 Dec 31)
        val lst = localSiderealTimeDeg(jd, observer.longitudeDeg)
        val eps = 23.439 - 0.00000036 * (jd - 2451545.0)
        val sun = computeSun(jd)
        val moon = computeMoon(jd, sun.eclipticLonDeg)

        val bodies = mutableListOf<CelestialBody>()

        // Sun
        val (sunAz, sunAlt) = equatorialToHorizontal(sun.raDeg, sun.decDeg, observer.latitudeDeg, lst)
        bodies.add(
            CelestialBody(
                id = "sun",
                nameEs = "Sol",
                subtitleEs = "Estrella",
                category = CelestialCategory.SOLAR_SYSTEM,
                raDeg = sun.raDeg,
                decDeg = sun.decDeg,
                azimuthDeg = sunAz,
                altitudeDeg = sunAlt,
                magnitude = -26.7,
                colorHex = 0xFFFDE047,
                distanceLabel = String.format("%.3f UA", sun.distanceAu),
                descriptionEs = "Nuestra estrella. Nunca mires al Sol directamente sin filtro solar certificado."
            )
        )

        // Moon
        val (moonAz, moonAlt) = equatorialToHorizontal(moon.raDeg, moon.decDeg, observer.latitudeDeg, lst)
        bodies.add(
            CelestialBody(
                id = "moon",
                nameEs = "Luna",
                subtitleEs = "${moon.phaseNameEs} (${moon.phasePercent}%)",
                category = CelestialCategory.SOLAR_SYSTEM,
                raDeg = moon.raDeg,
                decDeg = moon.decDeg,
                azimuthDeg = moonAz,
                altitudeDeg = moonAlt,
                magnitude = -12.6 * (moon.phasePercent / 100.0).coerceAtLeast(0.15),
                colorHex = 0xFFE2E8F0,
                distanceLabel = "384.400 km",
                phasePercent = moon.phasePercent,
                descriptionEs = "Fase actual: ${moon.phaseNameEs} con ${moon.phasePercent}% de iluminación."
            )
        )

        // Earth heliocentric coordinates from Sun longitude
        val earthLonRad = normalize360(sun.eclipticLonDeg + 180.0) * DEG_TO_RAD
        val ex = sun.distanceAu * cos(earthLonRad)
        val ey = sun.distanceAu * sin(earthLonRad)

        for (p in PLANETS) {
            val (px, py, pz) = heliocentricXYZ(p, d)
            val xg = px - ex
            val yg = py - ey
            val zg = pz
            val distAu = sqrt(xg * xg + yg * yg + zg * zg)
            val lon = normalize360(atan2(yg, xg) * RAD_TO_DEG)
            val lat = atan2(zg, sqrt(xg * xg + yg * yg)) * RAD_TO_DEG
            val (ra, dec) = eclipticToEquatorial(lon, lat, eps)
            val (az, alt) = equatorialToHorizontal(ra, dec, observer.latitudeDeg, lst)
            bodies.add(
                CelestialBody(
                    id = p.id,
                    nameEs = p.nameEs,
                    subtitleEs = "Planeta",
                    category = CelestialCategory.SOLAR_SYSTEM,
                    raDeg = ra,
                    decDeg = dec,
                    azimuthDeg = az,
                    altitudeDeg = alt,
                    magnitude = p.baseMag,
                    colorHex = p.colorHex,
                    distanceLabel = String.format("%.2f UA", distAu),
                    descriptionEs = p.descriptionEs
                )
            )
        }

        // Bright stars
        for (s in CelestialCatalog.STARS) {
            val raDeg = s.raHours * 15.0
            val (az, alt) = equatorialToHorizontal(raDeg, s.decDeg, observer.latitudeDeg, lst)
            bodies.add(
                CelestialBody(
                    id = s.id,
                    nameEs = s.nameEs,
                    subtitleEs = s.constellationEs,
                    category = CelestialCategory.STAR,
                    raDeg = raDeg,
                    decDeg = s.decDeg,
                    azimuthDeg = az,
                    altitudeDeg = alt,
                    magnitude = s.magnitude,
                    colorHex = s.colorHex,
                    distanceLabel = s.distanceLabel,
                    constellationEs = s.constellationEs,
                    descriptionEs = s.descriptionEs
                )
            )
        }

        // Deep-sky Messier targets
        for (ds in CelestialCatalog.DEEP_SKY) {
            val raDeg = ds.raHours * 15.0
            val (az, alt) = equatorialToHorizontal(raDeg, ds.decDeg, observer.latitudeDeg, lst)
            bodies.add(
                CelestialBody(
                    id = ds.id,
                    nameEs = ds.nameEs,
                    subtitleEs = ds.subtitleEs,
                    category = CelestialCategory.DEEP_SKY,
                    raDeg = raDeg,
                    decDeg = ds.decDeg,
                    azimuthDeg = az,
                    altitudeDeg = alt,
                    magnitude = ds.magnitude,
                    colorHex = ds.colorHex,
                    distanceLabel = ds.distanceLabel,
                    constellationEs = ds.constellationEs,
                    descriptionEs = ds.descriptionEs
                )
            )
        }

        return SkySnapshot(
            timestampMillis = epochMillis,
            julianDate = jd,
            localSiderealTimeDeg = lst,
            observer = observer,
            bodies = bodies,
            moonPhaseNameEs = moon.phaseNameEs,
            moonPhasePercent = moon.phasePercent
        )
    }

    fun angularSeparationDeg(az1: Double, alt1: Double, az2: Double, alt2: Double): Double {
        val a1 = alt1 * DEG_TO_RAD
        val a2 = alt2 * DEG_TO_RAD
        val dz = (az2 - az1) * DEG_TO_RAD
        val c = (sin(a1) * sin(a2) + cos(a1) * cos(a2) * cos(dz)).coerceIn(-1.0, 1.0)
        return acos(c) * RAD_TO_DEG
    }

    fun cardinalDirectionEs(azDeg: Double): String {
        val dirs = arrayOf("N", "NNE", "NE", "ENE", "E", "ESE", "SE", "SSE", "S", "SSO", "SO", "OSO", "O", "ONO", "NO", "NNO")
        val idx = floor(((normalize360(azDeg) + 11.25) % 360.0) / 22.5).toInt()
        return dirs[idx.coerceIn(0, 15)]
    }
}
