from eglo_bridge import sysstats


def test_cpu_temperature(tmp_path):
    p = tmp_path / "temp"
    p.write_text("48312\n")
    assert sysstats.cpu_temperature(p) == 48.3
    p.write_text("51\n")
    assert sysstats.cpu_temperature(p) == 51.0
    p.write_text("kaputt")
    assert sysstats.cpu_temperature(p) is None
    assert sysstats.cpu_temperature(tmp_path / "fehlt") is None


def test_ram_free(tmp_path):
    p = tmp_path / "meminfo"
    p.write_text("MemTotal:        3884288 kB\nMemFree:          210000 kB\nMemAvailable:    2048000 kB\n")
    assert sysstats.ram_free_mb(p) == 2000
    p.write_text("MemTotal: 1 kB\n")
    assert sysstats.ram_free_mb(p) is None
    assert sysstats.ram_free_mb(tmp_path / "fehlt") is None
