package de.eglobridge

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PowerStatsTest {
    @Test fun microamperesBecomeMilliamperes() {
        assertEquals(1250, PowerStats.milliAmps(1_250_000L))
        assertEquals(-640, PowerStats.milliAmps(-640_400L))
    }

    @Test fun milliamperesStay() {
        assertEquals(1800, PowerStats.milliAmps(1800L))
        assertEquals(-455, PowerStats.milliAmps(-455L))
    }

    @Test fun missingReadings() {
        assertNull(PowerStats.milliAmps(null))
        assertNull(PowerStats.milliAmps(0L))
        assertNull(PowerStats.milliAmps(Int.MIN_VALUE.toLong()))
        assertFalse(PowerStats.valid(Int.MIN_VALUE.toLong()))
        assertTrue(PowerStats.valid(-1L))
    }

    @Test fun chargerSourceAndLimit() {
        assertEquals("Netzteil", PowerStats.source(1))
        assertEquals("USB-Anschluss", PowerStats.source(2))
        assertEquals("keine", PowerStats.source(0))
        assertEquals(1800, PowerStats.limitMa(1_800_000L))
        assertEquals(500, PowerStats.limitMa(500L))
        assertNull(PowerStats.limitMa(-1L))
        assertNull(PowerStats.limitMa(null))
    }

    @Test fun voltsRoundToHundredths() {
        assertEquals(4.21f, PowerStats.volts(4208), 0.0001f)
        assertEquals(3.8f, PowerStats.volts(3800), 0.0001f)
    }
}
