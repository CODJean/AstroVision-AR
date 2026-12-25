package com.astrovision.ar

import com.astrovision.ar.astro.AstronomyEngine
import com.astrovision.ar.astro.ObserverLocation
import com.astrovision.ar.astro.SkyProjector
import com.astrovision.ar.events.AstronomicalEventsEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar
import java.util.TimeZone

class AstronomyEngineTest {

    @Test
    fun j2000EpochMatchesExpectedJulianDate() {
        val cal = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            set(2000, Calendar.JANUARY, 1, 12, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }
        assertEquals(2451545.0, AstronomyEngine.toJulianDate(cal.timeInMillis), 0.0001)
    }

    @Test
    fun polarisAppearsDueNorthAtObserversLatitude() {
        val now = 1_798_200_000_000L // Dec 2026
        val madrid = ObserverLocation("Madrid", 40.4168, -3.7038)
        val snap = AstronomyEngine.computeFullSkySnapshot(now, madrid)
        val polaris = snap.findBody("polaris")
        assertNotNull(polaris)
        assertEquals(40.4, polaris!!.altitudeDeg, 1.5)
        val distFromNorth = minOf(polaris.azimuthDeg, 360.0 - polaris.azimuthDeg)
        assertTrue("Polaris azimuth should be within 3° of North, got ${polaris.azimuthDeg}", distFromNorth < 3.0)
    }

    @Test
    fun skyProjectorCentersForwardObjectAndRejectsBehindCamera() {
        val center = SkyProjector.projectToScreen(
            objAzDeg = 180.0,
            objAltDeg = 35.0,
            camAzDeg = 180.0,
            camAltDeg = 35.0,
            hFovDeg = 60.0,
            screenWidth = 1000f,
            screenHeight = 800f
        )
        assertNotNull(center)
        assertEquals(500f, center!!.x, 1.0f)
        assertEquals(400f, center.y, 1.0f)

        val behind = SkyProjector.projectToScreen(
            objAzDeg = 0.0,
            objAltDeg = 0.0,
            camAzDeg = 180.0,
            camAltDeg = 10.0,
            hFovDeg = 60.0,
            screenWidth = 1000f,
            screenHeight = 800f
        )
        assertNull(behind)
    }

    @Test
    fun eventsEngineReturnsChronologicalUpcomingEvents() {
        val start = 1_798_200_000_000L // late Dec 2026
        val events = AstronomicalEventsEngine.generateUpcomingEvents(start, daysAhead = 365)
        assertTrue("Expected at least 15 upcoming events, got ${events.size}", events.size >= 15)
        for (i in 1 until events.size) {
            assertTrue(events[i].timestampMillis >= events[i - 1].timestampMillis)
        }
    }
}
