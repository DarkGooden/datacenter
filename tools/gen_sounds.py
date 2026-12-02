"""Synthesizes the mod's sounds (mono Ogg Vorbis) into assets/datacenter/sounds/.

Called by gen_production.run(); needs numpy and soundfile (pip install soundfile). Vorbis files are not byte-for-byte
reproducible, so a sound is only written when its file is missing: delete a file to make it again after changing
its recipe here. sounds.json and the subtitles are written by gen_production.
"""
import os

RATE = 22050

# name -> subtitle (EN, PT)
SOUNDS = {
    "network_online": ("Network comes online", "Rede liga-se"),
    "network_offline": ("Network goes offline", "Rede desliga-se"),
    "job_done": ("Crafting job finishes", "Tarefa de autocrafting termina"),
    "task_done": ("Rebuild or install finishes", "Reconstrução ou instalação termina"),
    "alarm": ("Temperature alarm", "Alarme de temperatura"),
}


def _np():
    import numpy as np
    return np


def tone(freq, dur, harmonics=(1.0, 0.25, 0.08), attack=0.008, decay=6.0):
    """A soft bell-like tone: a few harmonics with a short attack and an exponential decay."""
    np = _np()
    t = np.arange(int(RATE * dur)) / RATE
    wave = sum(a * np.sin(2 * np.pi * freq * (i + 1) * t) for i, a in enumerate(harmonics))
    env = np.minimum(1.0, t / attack) * np.exp(-decay * t)
    return wave * env


def square(freq, dur, volume=0.5):
    """A band-limited square (odd harmonics) with flat envelope and short fades."""
    np = _np()
    t = np.arange(int(RATE * dur)) / RATE
    wave = sum(np.sin(2 * np.pi * freq * k * t) / k for k in (1, 3, 5, 7))
    fade = np.minimum(1.0, np.minimum(t, dur - t) / 0.01)
    return volume * wave * fade


def sequence(parts, gap=0.0):
    np = _np()
    out = []
    for p in parts:
        out.append(p)
        if gap:
            out.append(np.zeros(int(RATE * gap)))
    return np.concatenate(out)


def mix(*parts):
    np = _np()
    n = max(len(p) for p in parts)
    out = np.zeros(n)
    for p in parts:
        out[:len(p)] += p
    return out


def recipes():
    np = _np()
    c5, e5, g5, c6, e6, a6 = 523.25, 659.25, 783.99, 1046.5, 1318.5, 1760.0
    online = sequence([tone(c5, 0.11, decay=9), tone(g5, 0.11, decay=9), tone(c6, 0.5, decay=5)])
    hum_t = np.arange(int(RATE * 0.75)) / RATE
    hum = 0.12 * np.sin(2 * np.pi * (220 - 120 * hum_t) * hum_t) * np.exp(-3 * hum_t)
    offline = mix(sequence([tone(c6, 0.11, decay=9), tone(g5, 0.11, decay=9), tone(c5, 0.5, decay=6)]) * 0.8, hum)
    job_done = mix(tone(e6, 0.7, harmonics=(1.0, 0.0, 0.3, 0.0, 0.1), decay=5), 0.4 * tone(e6 * 1.5, 0.5, decay=7))
    task_done = sequence([tone(e6, 0.09, decay=12), tone(a6, 0.4, decay=7)])
    alarm = sequence([square(880, 0.14), square(660, 0.14)] * 3, gap=0.02)
    return {"network_online": online, "network_offline": offline, "job_done": job_done,
            "task_done": task_done, "alarm": alarm}


def run(out_dir):
    """Writes the missing sounds; returns how many were written, or None without numpy/soundfile."""
    try:
        np = _np()
        import soundfile as sf
    except ImportError:
        print("gen_sounds: numpy/soundfile missing, sounds kept as they are")
        return None
    os.makedirs(out_dir, exist_ok=True)
    written = 0
    for name, wave in recipes().items():
        path = os.path.join(out_dir, name + ".ogg")
        if os.path.exists(path):
            continue
        wave = 0.8 * wave / max(1e-9, float(np.max(np.abs(wave))))
        sf.write(path, wave.astype("float32"), RATE, format="OGG", subtype="VORBIS")
        written += 1
    return written


if __name__ == "__main__":
    here = os.path.dirname(os.path.abspath(__file__))
    print(run(os.path.join(here, "..", "src", "main", "resources", "assets", "datacenter", "sounds")), "written")
