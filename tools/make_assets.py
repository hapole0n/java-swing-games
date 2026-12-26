"""Pictures of the readme. Everything inside the windows is filmed from the real program, played by its own bots.

mvn -q compile && python tools/make_assets.py [banner games chart]"""
from __future__ import annotations

import json
import shutil
import subprocess
import sys
import tempfile
from pathlib import Path

import numpy as np
from PIL import Image

ROOT = Path(__file__).resolve().parents[1]
sys.path.insert(0, str(ROOT / "tools" / "style"))
from okna import BLACK, NAVY, Screen  # noqa: E402
from wykres import okno, plt  # noqa: E402

OUT = ROOT / "docs" / "assets"


def film(frames, steps, seed, *programs):
    """Frames of the program at 1x."""
    d = Path(tempfile.mkdtemp())
    subprocess.run(["java", "-cp", str(ROOT / "target" / "classes"), str(ROOT / "tools" / "Film.java"), str(d), str(frames), str(steps), str(seed), *programs], check=True, stderr=subprocess.DEVNULL)
    for f in sorted(d.iterdir()):
        with Image.open(f) as im:
            yield im.convert("RGB")
    shutil.rmtree(d)


class Gif:
    """One byte per pixel and a common palette of at most 256 exact colours, written at 2x."""

    def __init__(self):
        self.index, self.frames = {}, []

    def add(self, im):
        a = np.asarray(im).astype(np.uint32)
        codes, inv = np.unique((a[..., 0] << 16) | (a[..., 1] << 8) | a[..., 2], return_inverse=True)
        ids = np.array([self.index.setdefault(int(c), len(self.index)) for c in codes])
        self.frames.append(ids[inv].reshape(a.shape[:2]).astype(np.uint8))

    def save(self, path, ms):
        assert len(self.index) <= 256, len(self.index)
        pal = [v for c in self.index for v in (c >> 16, (c >> 8) & 255, c & 255)]
        ims = []
        for f in self.frames:
            p = Image.fromarray(np.repeat(np.repeat(f, 2, 0), 2, 1), "P")
            p.putpalette(pal + [0] * (768 - len(pal)))
            ims.append(p)
        ims[0].save(path, save_all=True, append_images=ims[1:], duration=ms, loop=0, optimize=False, disposal=1)
        if shutil.which("gifsicle"):
            subprocess.run(["gifsicle", "-O3", "--batch", str(path)], check=True)
        print(path.name, len(self.frames), "frames", path.stat().st_size // 1024, "KB")


def banner():
    base = Screen(840, 280)
    c = base.window(10, 10, 292, 236, "desktop-games", "joystick", active=False, menu=["File", "Edit", "View", "Help"], status=["Java 21", "Swing, 40 tests"])
    base.text(c.x + 14, c.y + 10, "Desktop games", "h1s", NAVY)
    base.lines(c.x + 14, c.y + 54, ["Five small programs", "on one old desktop."], "lead", BLACK, 19)
    for i, (ic, t) in enumerate([("tiles", "a puzzle that is always solvable"), ("cebularz", "the exact time to the next corner"), ("question", "a cat that divides")]):
        base.icon(ic, c.x + 14, c.y + 104 + i * 21, 16)
        base.text(c.x + 38, c.y + 105 + i * 21, t, "ui")
    base.taskbar([("joystick", "desktop-games"), ("tiles", "fifteen"), ("joystick", "runner")], "26.12.2026", active=2)
    gif = Gif()
    for i, im in enumerate(film(96, 5, 31, "0:84:10", "3:290:78")):
        s = base.copy()
        s.im.paste(im.crop((78, 0, 78 + 530, 250)), (308, 0))
        gif.add(s.im)
        if i == 60:
            s.save(OUT / "banner.png")
    gif.save(OUT / "banner.gif", 90)


def games():
    gif = Gif()
    for im in film(110, 7, 6, "1:84:8", "4:350:6", "2:366:158"):
        gif.add(im)
    gif.save(OUT / "desktop.gif", 110)


def chart():
    rows = json.loads((ROOT / "results.json").read_text())["fifteen_nodes_by_length"]
    fig, ax = plt.subplots(figsize=(7.4, 3.5))
    for key, name, col in [("tiles", "tiles in the wrong place", "#808080"), ("manhattan", "Manhattan distance", "#1052ce"), ("manhattan_conflict", "Manhattan distance and conflicts", "#d02020")]:
        pts = [(r["from"] + 1.5, r[key]) for r in rows if r[key]]
        ax.plot(*zip(*pts), marker="s", ms=4, color=col, label=name)
    ax.set_yscale("log")
    ax.set_xlabel("moves in the shortest solution, 4 x 4")
    ax.set_ylabel("positions searched")
    ax.grid(axis="y")
    ax.legend(loc="lower right")
    okno(fig, OUT / "search.png", "search.png", "chart", ["IDA*", "mean of 25 to 217 boards for a point"])


if __name__ == "__main__":
    for name in sys.argv[1:] or ["banner", "games", "chart"]:
        globals()[name]()
