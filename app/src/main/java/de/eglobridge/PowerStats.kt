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

    /** What Android says the tablet is plugged into (BatteryManager.EXTRA_PLUGGED). */
    fun source(plugged: Int): String = when (plugged) {
        0 -> "keine"
        1 -> "Netzteil"
        2 -> "USB-Anschluss"
        4 -> "kabellos"
        else -> "unbekannt ($plugged)"
    }

    /**
     * The charging current the tablet negotiated with the charger, in milliamperes. Android hands it
     * over in microamperes; kernels that report milliamperes are recognised by the size as above.
     */
    fun limitMa(raw: Long?): Int? {
        if (raw == null || raw <= 0L) return null
        return if (raw >= MICRO_FROM) (raw / 1000.0).roundToInt() else raw.toInt()
    }

    /** Charger limit from the kernel, for tablets whose Android does not pass it on. */
    fun readSysfsLimit(): Long? {
        for (p in listOf("battery/current_max", "ac/current_max", "usb/current_max", "battery/input_current_limit")) {
            try {
                val v = File("/sys/class/power_supply/$p").readText().trim().toLongOrNull()
                if (v != null && v > 0L) return v
            } catch (_: Throwable) { }
        }
        return null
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
