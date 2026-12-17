"""Messwerte des Geräts für Home Assistant: CPU-Temperatur und freier Arbeitsspeicher.

Entspricht den Diagnose-Sensoren der Android-App (dort Akkutemperatur und freier Arbeitsspeicher).
"""

from __future__ import annotations

from pathlib import Path

THERMAL = Path("/sys/class/thermal/thermal_zone0/temp")
MEMINFO = Path("/proc/meminfo")


def cpu_temperature(path: Path = THERMAL) -> float | None:
    """CPU-Temperatur in °C (der Kernel liefert Tausendstel Grad), None wenn nicht lesbar."""
    try:
        raw = float(path.read_text().strip())
    except (OSError, ValueError):
        return None
    value = raw / 1000.0 if abs(raw) > 200 else raw
    return round(value, 1) if -40.0 <= value <= 150.0 else None


def ram_free_mb(path: Path = MEMINFO) -> int | None:
    """Verfügbarer Arbeitsspeicher in MB (MemAvailable), None wenn nicht lesbar."""
    try:
        for line in path.read_text().splitlines():
            if line.startswith("MemAvailable:"):
                return int(line.split()[1]) // 1024
    except (OSError, ValueError, IndexError):
        pass
    return None
