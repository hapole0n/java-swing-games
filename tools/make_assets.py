"""Pictures of the readme. Everything inside the windows is filmed from the real program, played by its own bots.

mvn -q compile && python tools/make_assets.py [banner fifteen memory bouncer runner divide chart]"""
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
    """One byte per pixel and a common palette of at most 256 exact colours, every pixel enlarged a whole number of times."""

    def __init__(self, zoom=2):
        self.index, self.frames, self.zoom = {}, [], zoom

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
            p = Image.fromarray(f.repeat(self.zoom, 0).repeat(self.zoom, 1), "P")
            p.putpalette(pal + [0] * (768 - len(pal)))
            ims.append(p)
        ims[0].save(path, save_all=True, append_images=ims[1:], duration=ms, loop=0, optimize=False, disposal=1)
        if shutil.which("gifsicle"):
            subprocess.run(["gifsicle", "-O3", "--batch", str(path)], check=True)
        print(path.name, len(self.frames), "frames", path.stat().st_size // 1024, "KB")


def banner():
    """One loop: somebody opens the start menu, all five play, everything is closed. The file begins in the middle, where all windows are open."""
    k = 3  # steps for a frame, 20 frames in a second: the speed of the real program
    end = 1110
    shots = list(film(end // k, k, 12, "840x460", "60@click:30:447", "125@click:70:396", "970@click:30:447", "1035@click:70:418", f"{end - 5}@click:420:276"))
    first = 600 // k
    shots = shots[first:] + shots[:first]
    gif = Gif()
    for im in shots:
        gif.add(im)
    gif.save(OUT / "banner.gif", 50)
    shots[0].resize((1680, 920), Image.NEAREST).save(OUT / "banner.png", optimize=True)


def window(name, frames, steps, seed, *what, at=(96, 14), size):
    """A film of one window with a small piece of the desktop around it, 336 pixels wide, four times enlarged."""
    w, h = size
    x, y = at[0] - (336 - w) // 2, at[1] - 8
    gif = Gif(4)
    for im in film(frames, steps, seed, "840x460", *what):
        gif.add(im.crop((x, y, x + 336, y + h + 16)))
    gif.save(OUT / f"{name}.gif", round(1000 / 60 * steps / 10) * 10)


def fifteen():
    """A person: two hints, then Solve, then a board of 5 by 5 and Solve again."""
    window("fifteen", 460, 4, 8, "0:200:20:person", "60@click:409:145", "110@click:409:145", "175@click:409:171", "720@click:409:83", "770@click:409:171", at=(200, 20), size=(250, 213))


def memory():
    window("memory", 330, 6, 6, "1:200:20", at=(200, 20), size=(254, 247))


def bouncer():
    window("bouncer", 340, 3, 4, "2:200:20", at=(200, 20), size=(252, 211))


def runner():
    window("runner", 300, 3, 31, "3:200:20", "skip=3000", at=(200, 20), size=(316, 165))


def divide():
    window("divide", 316, 6, 8, "4:200:20", at=(200, 20), size=(234, 173))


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
    for name in sys.argv[1:] or ["banner", "fifteen", "memory", "bouncer", "runner", "divide", "chart"]:
        globals()[name]()
