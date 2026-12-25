package com.astrovision.ar.events

import com.astrovision.ar.astro.AstronomyEngine
import java.util.Calendar
import java.util.TimeZone

enum class AstroEventCategory(val labelEs: String) {
    MOON_PHASE("Fase Lunar"),
    METEOR_SHOWER("Lluvia de Estrellas"),
    ECLIPSE("Eclipse"),
    PLANET_EVENT("Planetas"),
    SEASON("Estación")
}

data class AstronomicalEvent(
    val id: String,
    val titleEs: String,
    val descriptionEs: String,
    val category: AstroEventCategory,
    val timestampMillis: Long,
    val targetBodyId: String? = null,
    val targetRaHours: Double? = null,
    val targetDecDeg: Double? = null,
    val highlightBadge: String = ""
)

/**
 * Generates chronological upcoming astronomical events over the next 365 days:
 * - Dynamically calculated Moon phases (New, First Quarter, Full, Last Quarter)
 * - Major annual meteor showers with radiant coordinates for AR camera guidance
 * - Solar & Lunar eclipses (2026–2028)
 * - Equinoxes & Solstices
 * - Planetary observation peaks
 */
object AstronomicalEventsEngine {

    private fun utcMillis(year: Int, month1Based: Int, day: Int, hour: Int = 21, min: Int = 0): Long {
        val cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"))
        cal.set(year, month1Based - 1, day, hour, min, 0)
        cal.set(Calendar.MILLISECOND, 0)
        return cal.timeInMillis
    }

    fun generateUpcomingEvents(nowMillis: Long, daysAhead: Int = 365): List<AstronomicalEvent> {
        val endMillis = nowMillis + daysAhead.toLong() * 86_400_000L
        val events = mutableListOf<AstronomicalEvent>()

        // 1. Dynamically compute exact Moon phase crossings every 6 hours
        events.addAll(computeMoonPhases(nowMillis, endMillis))

        // 2. Annual Meteor Showers (this year and next year)
        val cal = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply { timeInMillis = nowMillis }
        val startYear = cal.get(Calendar.YEAR)
        for (year in startYear..(startYear + 1)) {
            events.addAll(annualMeteorShowers(year))
            events.addAll(annualSeasons(year))
        }

        // 3. Featured Solar & Lunar Eclipses (2026–2028)
        events.addAll(featuredEclipses())

        // 4. Featured planetary events (2026–2028)
        events.addAll(featuredPlanetaryEvents())

        return events
            .filter { it.timestampMillis in nowMillis..endMillis }
            .distinctBy { it.id }
            .sortedBy { it.timestampMillis }
    }

    private fun computeMoonPhases(startMillis: Long, endMillis: Long): List<AstronomicalEvent> {
        val out = mutableListOf<AstronomicalEvent>()
        val targets = listOf(
            0.0 to Triple("new_moon", "Luna Nueva", "Noche ideal para observar galaxias y estrellas débiles sin brillo lunar."),
            90.0 to Triple("first_q", "Cuarto Creciente", "Excelente contraste en los cráteres del terminador lunar."),
            180.0 to Triple("full_moon", "Luna Llena", "Disco lunar iluminado al 100%, visible toda la noche."),
            270.0 to Triple("last_q", "Cuarto Menguante", "Visible en la madrugada y primeras horas de la mañana.")
        )

        val stepMs = 6L * 3_600_000L
        var prevTime = startMillis
        var prevElong = currentElongation(prevTime)
        var t = startMillis + stepMs

        while (t <= endMillis) {
            val elong = currentElongation(t)
            for ((targetDeg, info) in targets) {
                val crossed = if (targetDeg == 0.0) {
                    prevElong > 300.0 && elong < 60.0
                } else {
                    prevElong < targetDeg && elong >= targetDeg
                }
                if (crossed) {
                    out.add(
                        AstronomicalEvent(
                            id = "${info.first}_${t / 86_400_000L}",
                            titleEs = info.second,
                            descriptionEs = info.third,
                            category = AstroEventCategory.MOON_PHASE,
                            timestampMillis = t,
                            targetBodyId = "moon",
                            highlightBadge = "Luna"
                        )
                    )
                }
            }
            prevElong = elong
            prevTime = t
            t += stepMs
        }
        return out
    }

    private fun currentElongation(epochMillis: Long): Double {
        val jd = AstronomyEngine.toJulianDate(epochMillis)
        val sun = AstronomyEngine.computeSun(jd)
        return AstronomyEngine.computeMoon(jd, sun.eclipticLonDeg).elongationDeg
    }

    private fun annualMeteorShowers(year: Int): List<AstronomicalEvent> = listOf(
        AstronomicalEvent("quadrantids_$year", "Lluvia de Cuadrántidas", "Hasta 120 meteoros/hora en cielo oscuro. Radiante en el noreste.", AstroEventCategory.METEOR_SHOWER, utcMillis(year, 1, 3, 22), targetRaHours = 15.3, targetDecDeg = 49.0, highlightBadge = "ZHR ~120"),
        AstronomicalEvent("lyrids_$year", "Lluvia de Líridas", "Hasta 18 meteoros/hora rápidos y brillantes cerca de Vega.", AstroEventCategory.METEOR_SHOWER, utcMillis(year, 4, 22, 23), targetBodyId = "vega", highlightBadge = "ZHR ~18"),
        AstronomicalEvent("eta_aquariids_$year", "Eta Acuáridas", "Restos del cometa Halley, hasta 50 meteoros/hora antes del alba.", AstroEventCategory.METEOR_SHOWER, utcMillis(year, 5, 6, 4), targetRaHours = 22.5, targetDecDeg = -1.0, highlightBadge = "ZHR ~50"),
        AstronomicalEvent("delta_aquariids_$year", "Delta Acuáridas", "Hasta 25 meteoros/hora visibles mejor desde latitudes medias y sur.", AstroEventCategory.METEOR_SHOWER, utcMillis(year, 7, 30, 23), targetRaHours = 22.7, targetDecDeg = -16.0, highlightBadge = "ZHR ~25"),
        AstronomicalEvent("perseids_$year", "Lluvia de Perseidas", "La lluvia de verano más popular: hasta 100 meteoros/hora.", AstroEventCategory.METEOR_SHOWER, utcMillis(year, 8, 12, 22), targetRaHours = 3.1, targetDecDeg = 58.0, highlightBadge = "ZHR ~100"),
        AstronomicalEvent("orionids_$year", "Lluvia de Oriónidas", "Restos del cometa Halley cerca de Betelgeuse en Orión.", AstroEventCategory.METEOR_SHOWER, utcMillis(year, 10, 21, 23), targetBodyId = "betelgeuse", highlightBadge = "ZHR ~20"),
        AstronomicalEvent("leonids_$year", "Lluvia de Leónidas", "Meteoros veloces con estelas persistentes en Leo.", AstroEventCategory.METEOR_SHOWER, utcMillis(year, 11, 17, 23), targetBodyId = "regulus", highlightBadge = "ZHR ~15"),
        AstronomicalEvent("geminids_$year", "Lluvia de Gemínidas", "La mejor lluvia del año: hasta 150 meteoros/hora multicolores.", AstroEventCategory.METEOR_SHOWER, utcMillis(year, 12, 14, 22), targetBodyId = "castor", highlightBadge = "ZHR ~150"),
        AstronomicalEvent("ursids_$year", "Lluvia de Úrsidas", "Actividad modesta cerca de la Osa Menor durante el solsticio.", AstroEventCategory.METEOR_SHOWER, utcMillis(year, 12, 22, 23), targetBodyId = "polaris", highlightBadge = "ZHR ~10")
    )

    private fun annualSeasons(year: Int): List<AstronomicalEvent> = listOf(
        AstronomicalEvent("eq_mar_$year", "Equinoccio de Marzo", "El día y la noche duran prácticamente igual en todo el planeta.", AstroEventCategory.SEASON, utcMillis(year, 3, 20, 14), targetBodyId = "sun", highlightBadge = "Equinoccio"),
        AstronomicalEvent("sol_jun_$year", "Solsticio de Junio", "Día más largo en el Hemisferio Norte e inicio del invierno en el Sur.", AstroEventCategory.SEASON, utcMillis(year, 6, 21, 8), targetBodyId = "sun", highlightBadge = "Solsticio"),
        AstronomicalEvent("eq_sep_$year", "Equinoccio de Septiembre", "Inicio del otoño en el Norte y primavera en el Hemisferio Sur.", AstroEventCategory.SEASON, utcMillis(year, 9, 22, 20), targetBodyId = "sun", highlightBadge = "Equinoccio"),
        AstronomicalEvent("sol_dec_$year", "Solsticio de Diciembre", "Noche más larga en el Norte y verano en el Hemisferio Sur.", AstroEventCategory.SEASON, utcMillis(year, 12, 21, 16), targetBodyId = "sun", highlightBadge = "Solsticio")
    )

    private fun featuredEclipses(): List<AstronomicalEvent> = listOf(
        AstronomicalEvent("ecl_lunar_2026_08", "Eclipse Lunar Parcial", "Sombra terrestre cubriendo gran parte de la Luna llena.", AstroEventCategory.ECLIPSE, utcMillis(2026, 8, 28, 4), targetBodyId = "moon", highlightBadge = "Eclipse"),
        AstronomicalEvent("ecl_solar_2026_08", "Eclipse Solar Total", "Totalidad visible en Groenlandia, Islandia y España. Usa filtros solares.", AstroEventCategory.ECLIPSE, utcMillis(2026, 8, 12, 17), targetBodyId = "sun", highlightBadge = "TOTAL"),
        AstronomicalEvent("ecl_solar_2027_02", "Eclipse Solar Anular", "Anillo de fuego visible en partes de Sudamérica y África.", AstroEventCategory.ECLIPSE, utcMillis(2027, 2, 6, 16), targetBodyId = "sun", highlightBadge = "ANULAR"),
        AstronomicalEvent("ecl_solar_2027_08", "Eclipse Solar Total", "Gran eclipse total visible en el sur de España, Norte de África y Medio Oriente.", AstroEventCategory.ECLIPSE, utcMillis(2027, 8, 2, 10), targetBodyId = "sun", highlightBadge = "TOTAL"),
        AstronomicalEvent("ecl_lunar_2028_01", "Eclipse Lunar Parcial", "Luna llena atravesando parcialmente la umbra terrestre.", AstroEventCategory.ECLIPSE, utcMillis(2028, 1, 12, 4), targetBodyId = "moon", highlightBadge = "Eclipse")
    )

    private fun featuredPlanetaryEvents(): List<AstronomicalEvent> = listOf(
        AstronomicalEvent("saturn_opp_2026", "Saturno en Oposición", "Saturno alcanza su máximo brillo y tamaño aparente del año.", AstroEventCategory.PLANET_EVENT, utcMillis(2026, 10, 4, 21), targetBodyId = "saturn", highlightBadge = "Oposición"),
        AstronomicalEvent("jupiter_opp_2027", "Júpiter en Oposición", "Condiciones óptimas para ver las franjas y lunas de Júpiter toda la noche.", AstroEventCategory.PLANET_EVENT, utcMillis(2027, 2, 10, 22), targetBodyId = "jupiter", highlightBadge = "Oposición"),
        AstronomicalEvent("mars_opp_2027", "Marte en Oposición", "Marte brilla intensamente con tono rojizo opuesto al Sol.", AstroEventCategory.PLANET_EVENT, utcMillis(2027, 2, 19, 22), targetBodyId = "mars", highlightBadge = "Oposición"),
        AstronomicalEvent("saturn_opp_2027", "Saturno en Oposición", "Mejor momento del año para observar los anillos de Saturno.", AstroEventCategory.PLANET_EVENT, utcMillis(2027, 10, 18, 21), targetBodyId = "saturn", highlightBadge = "Oposición")
    )
}
