package de.eglobridge

import java.io.File
import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * Battery current as Android and the kernel report it. Tablets disagree on the unit: the API
 * promises microamperes, several Samsung kernels deliver milliamperes. A tablet never moves more
 * than a few amperes, so the size of the number tells which one it is.
 */
object PowerStats {
    /** Above this a raw value can only be microamperes (20 A as milliamperes). */
    private const val MICRO_FROM = 20_000L

    /** Android answers Integer.MIN_VALUE (or 0 on some kernels) when it has no reading. */
    fun valid(raw: Long?): Boolean = raw != null && raw != 0L && raw != Int.MIN_VALUE.toLong()

    /** Milliamperes, sign as reported (usually positive = into the battery); null without a reading. */
    fun milliAmps(raw: Long?): Int? {
        if (raw == null || !valid(raw)) return null
        return if (abs(raw) >= MICRO_FROM) (raw / 1000.0).roundToInt() else raw.toInt()
    }

    fun volts(milliVolts: Int): Float = (milliVolts / 10f).roundToInt() / 100f

    fun readSysfs(): Long? {
        for (p in listOf("/sys/class/power_supply/battery/current_now", "/sys/class/power_supply/battery/current_avg")) {
            try {
                val v = File(p).readText().trim().toLongOrNull()
                if (valid(v)) return v
            } catch (_: Throwable) { }
        }
        return null
    }
}
