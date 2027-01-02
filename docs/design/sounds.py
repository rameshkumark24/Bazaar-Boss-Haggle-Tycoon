"""Makes the game's own sounds (PRD F14, F23; DESIGN section 4; Phase 30f), from nothing but arithmetic.

    python -I docs/design/sounds.py .                 makes every sound, and pins it
    python -I docs/design/sounds.py . --check         measures the files as they are, and fails if one is out of range
    python -I docs/design/sounds.py . --sheet a.png   the same, and draws each one's wave and spectrum (needs Pillow)

Needs numpy, and ffmpeg for OGG Vorbis. The app's build needs neither: the files are in git, in content/sounds/, each
pinned in SHA256SUMS. Change a sound here and run this again, never edit a file by hand. The same script always makes
the same files with the same ffmpeg.

Four instruments, all in D Mohanam (D E F# A B), a five-note scale in which any two notes sound well together, so two
sounds that overlap never clash:
    a plucked string, for what the player does well
    struck china bowls (the jal tarang), for the marigolds
    wood and a small drum, for prices and for a customer who's put out
    a puff of air, for Deepu
No sound here is a coin, a bell, a siren or a reel (CR2). A phone's speaker plays little under 300 Hz, so every note's
strength is above that.
"""
import hashlib
import os
import subprocess
import sys

import numpy as np

RATE = 44100
D4, E4, FS4, A4, B4, D5, E5, FS5, A5, D6 = (293.66, 329.63, 369.99, 440.0, 493.88, 587.33, 659.26, 739.99, 880.0, 1174.66)


# ---- The instruments

def seconds(length):
    return np.arange(int(round(length * RATE))) / RATE


def noise(length, seed):
    return np.random.default_rng(seed).uniform(-1, 1, int(round(length * RATE)))


def band(x, low, high):
    """What of it lies between two frequencies, with soft edges."""
    f = np.fft.rfftfreq(len(x), 1 / RATE)
    keep = 1 / (1 + (low / np.maximum(f, 1)) ** 6) / (1 + (f / high) ** 6)
    return np.fft.irfft(np.fft.rfft(x) * keep, len(x))


def shaped(x, ms):
    """It starts over this many milliseconds, and has died away by its end: a note cut off as it rings would click."""
    n = min(len(x), int(ms * RATE / 1000))
    x = x.copy()
    x[:n] *= np.sin(np.linspace(0, np.pi / 2, n)) ** 2
    dies = int(len(x) * 0.35)
    x[-dies:] *= np.cos(np.linspace(0, np.pi / 2, dies)) ** 2
    return x


def without_rumble(x):
    """Nothing under 120 Hz, which a phone can't play and would only strain at. It works forwards in time, as a real
    filter does, so it puts nothing before a sound begins."""
    n = 2 * len(x) + RATE
    s = 1j * np.fft.rfftfreq(n, 1 / RATE) / 120
    return np.fft.irfft(np.fft.rfft(x, n) * s ** 2 / (s ** 2 + np.sqrt(2) * s + 1), n)[:len(x)]


def string(note, length, ring=0.5, cents=None, bright=1.0, muted=False):
    """A plucked string: its harmonics, the high ones dying first, and a little of the buzz a veena's bridge gives.

    cents says how far from the note it is at each moment: a player's finger pulls the string as it sounds.
    """
    t = seconds(length)
    off = np.zeros_like(t) if cents is None else cents(t)
    turned = 2 * np.pi * np.cumsum(note * 2 ** (off / 1200)) / RATE
    ring = ring * (A4 / note) ** 0.3 * (0.16 if muted else 1)
    out = np.zeros_like(t)
    k = 1
    while k * note < 9500:
        strength = np.sin(np.pi * k * 0.14) / k ** (1.35 / bright)
        out += strength * np.sin(k * turned * np.sqrt(1 + 0.0001 * k * k)) * np.exp(-t / (ring / (1 + 0.3 * (k - 1))))
        if 4 <= k <= 13 and not muted:
            out += 0.05 / np.sqrt(k) * np.sin(k * turned + k) * (1 - np.exp(-t / 0.03)) * np.exp(-t / (ring * 0.45))
        k += 1
    pick = band(noise(length, int(note)), 1500, 5000) * np.exp(-t / 0.0025)
    return shaped(out + 0.25 * pick, 1.5)


def bowl(note, length, ring=0.34):
    """A china bowl struck with a stick: four tones that aren't harmonics, the high ones gone almost at once."""
    t = seconds(length)
    out = np.zeros_like(t)
    for times, strength, lasts in ((1, 1, 1), (2.76, 0.30, 0.45), (5.25, 0.10, 0.2), (8.7, 0.035, 0.1)):
        # A bowl is never quite round, so each tone is two, a hair apart: it shimmers, and never goes silent.
        for away, share in ((0, 0.8), (1.7, 0.2)):
            f = note * times + away
            if f < 12000:
                out += strength * share * np.sin(2 * np.pi * f * t) * np.exp(-t / (ring * lasts))
    stick = band(noise(length, int(note) + 1), 2500, 7000) * np.exp(-t / 0.0012)
    return shaped(out + 0.2 * stick, 1.2)


def wood(note, length, lasts=0.012):
    """Two blocks of wood."""
    t = seconds(length)
    out = np.zeros_like(t)
    for times, strength, short in ((1, 1, 1), (2.57, 0.45, 1.8), (4.95, 0.2, 3)):
        out += strength * np.sin(2 * np.pi * note * times * t) * np.exp(-t * short / lasts)
    knock = band(noise(length, int(note) + 2), 600, 4500) * np.exp(-t / 0.0015)
    return shaped(out + 0.5 * knock, 1.2)


def drum(note, length, lasts=0.13, falls=0.0):
    """A small hand drum, whose tones are harmonics as a tabla's are. Falls: how far above the note it starts."""
    t = seconds(length)
    turned = 2 * np.pi * np.cumsum(note * (1 + falls * np.exp(-t / 0.035))) / RATE
    out = np.zeros_like(t)
    for k, strength in ((1, 0.6), (2, 1), (3, 0.6), (4, 0.3), (5, 0.15)):
        out += strength * np.sin(k * turned) * np.exp(-t * (1 + 0.35 * (k - 1)) / lasts)
    skin = band(noise(length, int(note) + 3), 400, 3000) * np.exp(-t / 0.004)
    return shaped(out + 0.7 * skin, 1)


def puff(length):
    """Air out of a lamp's spout, and a small round pop as he's out."""
    t = seconds(length)
    air = np.zeros_like(t)
    for i, middle in enumerate((450, 700, 1050, 1550, 2200)):
        rises = np.exp(-((t - 0.03 - 0.035 * i) / 0.045) ** 2)
        air += band(noise(length, 70 + i), middle * 0.75, middle * 1.35) * rises * (1 - 0.12 * i)
    pop = seconds(0.11)
    rising = 2 * np.pi * np.cumsum(330 + 520 * (pop / 0.11) ** 1.5) / RATE
    return mix((0, 1.5 * shaped(air, 35)), (0.13, 0.5 * shaped(np.sin(rising) * np.exp(-pop / 0.06), 4)))


# ---- Putting them together

def mix(*parts):
    """Each part from its own moment, in seconds."""
    length = max(int(round(at * RATE)) + len(x) for at, x in parts)
    out = np.zeros(length)
    for at, x in parts:
        start = int(round(at * RATE))
        out[start:start + len(x)] += x
    return out


def room(x, wet):
    """A small shop around it: a short, soft echo."""
    t = seconds(0.22)
    walls = band(noise(0.22, 5), 250, 4200) * np.exp(-t / 0.05)
    walls[:int(0.004 * RATE)] = 0
    walls /= np.sqrt(np.sum(walls ** 2))
    n = len(x) + len(walls)
    heard = np.fft.irfft(np.fft.rfft(x, n) * np.fft.rfft(walls, n), n)
    out = np.zeros(n)
    out[:len(x)] = x
    return out + wet * heard


def strum(notes, apart, length, **how):
    return mix(*((i * apart, string(note, length, **how)) for i, note in enumerate(notes)))


def up_from(below, within):
    """A finger pulls the string up to its note."""
    return lambda t: -below * np.exp(-t / within)


def slides(cents, over):
    """From one note to another, as the goal's bar slides."""
    return lambda t: cents * np.clip(t / over, 0, 1) ** 2 * (3 - 2 * np.clip(t / over, 0, 1))


def warm(x, drive):
    """Pressed a little, as an old speaker does: fuller for its peak."""
    x = x / np.max(np.abs(x))
    return np.tanh(drive * x) / np.tanh(drive)


# When each marigold is open enough to have a note: Motion's FLOWER_FIRST and FLOWER_EVERY, less a phone's delay.
FLOWERS = (0.26, 0.44, 0.62)
ANSWERS = 0.1


def marigolds(count):
    parts = [(FLOWERS[i], (0.8 + 0.1 * i) * bowl((D5, FS5, A5)[i], 0.9)) for i in range(count)]
    if count == 3:
        parts.append((FLOWERS[2], 0.55 * strum((D4, FS4, A4, D5), 0.022, 1.3, ring=0.55)))
        parts.append((FLOWERS[2] + 0.17, 0.7 * bowl(D6, 0.9)))
    return room(mix(*parts), 0.16)


def morning():
    return warm(room(mix((0, 0.5 * drum(D4 / 2, 0.3)), (0.13, 0.4 * drum(A4 / 2, 0.25)),
                         (0.02, string(D4, 0.9, ring=0.4)), (0.15, string(FS4, 0.9, ring=0.4)),
                         (0.28, string(A4, 0.9, ring=0.45)),
                         (0.41, string(D5, 1.1, ring=0.5, cents=up_from(200, 0.05))),
                         (0.41, 0.35 * bowl(D5 * 2, 0.7))), 0.14), 1.3)


def evening():
    return room(mix((0, string(D5, 0.9, ring=0.45)), (0.19, string(A4, 0.9, ring=0.45)),
                    (0.38, string(FS4, 0.9, ring=0.5)), (0.60, string(D4, 1.3, ring=0.65, bright=0.9)),
                    (0.60, 0.35 * drum(D4 / 2, 0.4, lasts=0.2))), 0.16)


def shop():
    run = [(0.36 + 0.085 * i, 0.55 * bowl(note, 0.7)) for i, note in enumerate((A4 * 2, B4 * 2, D6, E5 * 2, FS5 * 2))]
    beat = [(at, strength * drum(note, 0.3)) for at, strength, note in
            ((0, 0.8, D4 / 2), (0.18, 0.45, A4 / 2), (0.27, 0.45, A4 / 2), (0.36, 0.8, D4 / 2), (0.63, 0.45, A4 / 2),
             (0.81, 0.9, D4 / 2))]
    return warm(room(mix((0, 0.8 * strum((D4, FS4, A4), 0.02, 0.9, ring=0.4)), *run, *beat,
                         (0.81, strum((D4, FS4, A4, D5, FS5), 0.024, 1.5, ring=0.65)), (0.90, 0.6 * bowl(D6, 1.0))),
                     0.16), 1.8)


# name: what makes it, its longest and its peak level, dBFS. A short soft sound can be quiet: it's the volume in
# SoundId that sets how loud each is next to the others.
SOUNDS = {
    'step': lambda: wood(1480, 0.045, lasts=0.006),
    'gain': lambda: room(0.9 * bowl(D6, 0.3, ring=0.09), 0.1),
    'loss': lambda: room(mix((0, wood(392, 0.16, lasts=0.03)), (0, 0.5 * drum(D4 / 2, 0.2, lasts=0.05))), 0.1),
    # Both wait a moment: first your price goes down on the table, and then they feel something about it.
    'pleased': lambda: room(mix((ANSWERS, 0.7 * string(A4, 0.35, ring=0.22)),
                                (ANSWERS + 0.09, string(B4, 0.6, ring=0.3, cents=up_from(160, 0.03)))), 0.12),
    'sore': lambda: warm(room(mix((ANSWERS, 0.9 * drum(D4 / 2, 0.35, lasts=0.12, falls=0.35)),
                                  (ANSWERS + 0.02, 0.8 * string(E4, 0.3, muted=True, cents=slides(-250, 0.2)))), 0.1), 1.8),
    'clue': lambda: room(mix((0, 0.7 * bowl(E5, 0.6, ring=0.22)), (0.1, 0.5 * bowl(B4 * 2, 0.5, ring=0.16))), 0.16),
    'rival-bid': lambda: room(mix((0, wood(B4, 0.16, lasts=0.024)), (0, 0.35 * drum(B4 / 2, 0.18, lasts=0.05))), 0.1),
    'marigolds-1': lambda: marigolds(1),
    'marigolds-2': lambda: marigolds(2),
    'marigolds-3': lambda: marigolds(3),
    'goal': lambda: room(mix((0, string(D4, 1.0, ring=0.7, cents=slides(700, 0.5))),
                             (0.52, 0.3 * bowl(A5, 0.5, ring=0.2))), 0.12),
    'morning': morning,
    'evening': evening,
    'shop': shop,
    'puff': lambda: puff(0.38),
}
PEAK_DB = -3.0
# The longest each may be, seconds: the phrases (a day's start and end, the shop) and the rest.
LONGEST = {'step': 0.06, 'morning': 1.9, 'evening': 2.3, 'shop': 2.7, 'marigolds-3': 2.3}
LONGEST_OTHERWISE = 1.5
# A note each should have, and when to listen for it.
NOTES = {'gain': (D6, 0.02, 0.15), 'pleased': (B4, 0.35, 0.6), 'clue': (E5, 0.01, 0.1), 'marigolds-1': (D5, 0.28, 0.6),
         'marigolds-2': (FS5, 0.46, 0.8), 'marigolds-3': (D6, 0.82, 1.2), 'goal': (A4, 0.6, 0.9),
         'morning': (D5, 0.6, 1.0), 'evening': (D4, 0.9, 1.5), 'shop': (D6, 1.0, 1.4)}


def finished(x):
    """No rumble, no silence after it, no step at either end, and its peak where it should be."""
    x = without_rumble(x)
    loud = np.nonzero(np.abs(x) > 10 ** (-56 / 20) * np.max(np.abs(x)))[0]
    x = x[:loud[-1] + 1]
    fade = min(len(x) // 4, int(0.03 * RATE))
    x[-fade:] *= np.cos(np.linspace(0, np.pi / 2, fade)) ** 2
    # Vorbis smears each end a little, so each has 2 ms of silence to do it in.
    silence = np.zeros(RATE // 500)
    return np.concatenate([silence, x / np.max(np.abs(x)) * 10 ** (PEAK_DB / 20), silence])


# ---- Files

def encode(x, path):
    subprocess.run(['ffmpeg', '-v', 'error', '-y', '-f', 'f32le', '-ar', str(RATE), '-ac', '1', '-i', '-', '-map_metadata', '-1',
                    '-fflags', '+bitexact', '-flags:a', '+bitexact', '-c:a', 'libvorbis', '-q:a', '4', path],
                   input=x.astype('<f4').tobytes(), check=True)


def decode(path):
    raw = subprocess.run(['ffmpeg', '-v', 'error', '-i', path, '-f', 'f32le', '-ar', str(RATE), '-ac', '1', '-'],
                         stdout=subprocess.PIPE, check=True).stdout
    return np.frombuffer(raw, '<f4').astype(float)


def pin(folder, names):
    sums = os.path.join(folder, 'SHA256SUMS')
    lines = {}
    with open(sums, encoding='ascii') as f:
        for line in f.read().split('\n'):
            if line.strip():
                lines[line.split('*')[1]] = line
    for name in names:
        with open(os.path.join(folder, name), 'rb') as f:
            lines[name] = hashlib.sha256(f.read()).hexdigest() + ' *' + name
    with open(sums, 'w', encoding='ascii', newline='\n') as f:
        f.write('\n'.join(lines[name] for name in sorted(lines)) + '\n')


# ---- Measuring

def as_heard(x):
    """Roughly as an ear weighs it (A-weighting), through a phone's speaker, which drops what's under 350 Hz."""
    f = np.maximum(np.fft.rfftfreq(len(x), 1 / RATE), 1)
    a = (12194 ** 2 * f ** 4) / ((f ** 2 + 20.6 ** 2) * np.sqrt((f ** 2 + 107.7 ** 2) * (f ** 2 + 737.9 ** 2)) * (f ** 2 + 12194 ** 2))
    speaker = 1 / np.sqrt(1 + (350 / f) ** 4)
    return np.fft.irfft(np.fft.rfft(x) * a * 1.2589 * speaker, len(x))


def loudness(x):
    """The loudest 60 ms, in dB."""
    heard = as_heard(np.concatenate([x, np.zeros(int(0.06 * RATE))])) ** 2
    w = int(0.06 * RATE)
    total = np.cumsum(np.concatenate([[0], heard]))
    return 10 * np.log10(np.max(total[w:] - total[:-w]) / w + 1e-12)


def near(note, x, start, end):
    """The tone nearest this note between two moments: how far off it is, cents, and how far under the strongest, dB."""
    part = x[int(start * RATE):int(end * RATE)]
    n = 1 << 19
    spectrum = np.abs(np.fft.rfft(part * np.hanning(len(part)), n))
    low, high = (int(note * 2 ** (cents / 1200) * n / RATE) for cents in (-80, 80))
    found = low + np.argmax(spectrum[low:high])
    return 1200 * np.log2(found * RATE / n / note), 20 * np.log10(spectrum[found] / np.max(spectrum))


def measure(name, x):
    """What's wrong with it, if anything, and its row in the table."""
    wrong = []
    length = len(x) / RATE
    if length > LONGEST.get(name, LONGEST_OTHERWISE):
        wrong.append('too long')
    peak = 20 * np.log10(np.max(np.abs(x)))
    if not -6 < peak < -1:
        wrong.append('its peak')
    first, last = np.max(np.abs(x[:3])), np.max(np.abs(x[-40:]))
    if first > 0.02 or last > 0.005:
        wrong.append('an end that clicks: %.3f, %.3f' % (first, last))
    heard = ''
    if name in NOTES:
        note, start, end = NOTES[name]
        cents, under = near(note, x, start, end)
        heard = '%.0f Hz: %+.0f cents, %.0f dB' % (note, cents, under)
        if abs(cents) > 12 or under < -20:
            wrong.append('its note')
    return wrong, '%-12s %5.2f s  peak %5.1f dB  loudest %6.1f dB  %s' % (name, length, peak, loudness(x), heard)


def sheet(sounds, path):
    from PIL import Image, ImageDraw
    wide, high = 460, 170
    columns = 3
    rows = (len(sounds) + columns - 1) // columns
    image = Image.new('RGB', (columns * wide, rows * high), (16, 20, 30))
    draw = ImageDraw.Draw(image)
    for i, (name, x) in enumerate(sounds.items()):
        left, top = (i % columns) * wide + 8, (i // columns) * high + 6
        draw.text((left, top), '%s  %.2f s' % (name, len(x) / RATE), fill=(240, 240, 240))
        w = wide - 20
        for c in range(w):
            part = x[len(x) * c // w:max(len(x) * (c + 1) // w, len(x) * c // w + 1)]
            draw.line((left + c, top + 42 - 26 * part.max(), left + c, top + 42 - 26 * part.min()), fill=(252, 170, 43))
        n = 1024
        padded = np.concatenate([x, np.zeros(n)])
        for c in range(w):
            at = len(x) * c // w
            s = np.abs(np.fft.rfft(padded[at:at + n] * np.hanning(n)))
            level = 20 * np.log10(s + 1e-6)
            for r in range(84):
                # 150 Hz at the bottom to 12 kHz at the top, evenly in pitch
                f = 150 * (80 ** (r / 83))
                v = int(np.clip((level[int(f * n / RATE)] + 45) * 3.4, 0, 255))
                image.putpixel((left + c, top + 156 - r), (v, int(v * 0.7), 255 - v if v > 40 else 30))
    image.save(path)


def main(args):
    root = args[0]
    folder = os.path.join(root, 'content', 'sounds')
    if '--check' not in args and '--sheet' not in args:
        for name, make in SOUNDS.items():
            encode(finished(make()), os.path.join(folder, name + '.ogg'))
        pin(folder, [name + '.ogg' for name in SOUNDS])
    sounds = {name: decode(os.path.join(folder, name + '.ogg')) for name in SOUNDS}
    bad = 0
    for name, x in sounds.items():
        wrong, row = measure(name, x)
        bad += bool(wrong)
        print(row + ('   WRONG: ' + ', '.join(wrong) if wrong else ''))
    if '--sheet' in args:
        sheet(sounds, args[args.index('--sheet') + 1])
    print('%d sounds, %d wrong' % (len(sounds), bad))
    return 1 if bad else 0


if __name__ == '__main__':
    sys.exit(main(sys.argv[1:]))
