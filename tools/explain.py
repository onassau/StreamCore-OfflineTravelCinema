#!/usr/bin/env python3
"""Draws the explaining pictures of the README: python3 tools/explain.py

One idea per picture, left "before" and right "after", or steps from left to right. Few words, large enough to read on
a phone. The drawing part is the same in the four StreamCore repositories; the pictures of this app are at the end.
"""
from html import escape
from pathlib import Path

OUT = Path(__file__).resolve().parent.parent / "docs/diagrams/tour"
BG, PANEL, EDGE, CARD, MINT, TEXT, SOFT, GOLD, RED = "#0c1917", "#192c28", "#36584f", "#23463b", "#a1e8c1", "#f2faf6", "#c0d3ca", "#ffde99", "#f09a8c"
SKY = {"blue": ("#295170", "#8fd2dd", "#11384c"), "pink": ("#6b3558", "#f2b5cf", "#3d1c33"), "gold": ("#7a5626", "#f3cf8a", "#46300f"),
       "ice": ("#3b4a6b", "#d8e6f7", "#1f2942"), "green": ("#2c5f49", "#9fdcb4", "#143527"), "rust": ("#7a3d2a", "#f0a988", "#43200f")}


class Picture:
    def __init__(self, title, text, height=298, width=720):
        self.w, self.h, self.parts = width, height, []
        self.head = (f'<svg xmlns="http://www.w3.org/2000/svg" width="{width}" height="{height}" viewBox="0 0 {width} {height}" role="img" aria-labelledby="title description">\n'
                     f'<title id="title">{escape(title)}</title>\n<desc id="description">{escape(text)}</desc>\n'
                     f'<rect width="{width}" height="{height}" rx="22" fill="{BG}"/>\n<g font-family="Arial, Liberation Sans, sans-serif">\n')

    def add(self, part):
        self.parts.append(part)
        return self

    def text(self, x, y, value, size=22, color=TEXT, bold=True, anchor="middle"):
        return self.add(f'<text x="{x:g}" y="{y:g}" font-size="{size}" fill="{color}"{" font-weight=\"700\"" if bold else ""} text-anchor="{anchor}">{escape(value)}</text>')

    def lines(self, x, y, values, size=20, color=SOFT, bold=False, anchor="middle", step=None):
        for i, value in enumerate(values):
            self.text(x, y + i * (step or size * 1.35), value, size, color, bold, anchor)
        return self

    def rect(self, x, y, w, h, r=14, fill=PANEL, stroke=EDGE, width=1, dash=False):
        return self.add(f'<rect x="{x:g}" y="{y:g}" width="{w:g}" height="{h:g}" rx="{r}" fill="{fill}" stroke="{stroke}" stroke-width="{width}"{" stroke-dasharray=\"7 6\"" if dash else ""}/>')

    def path(self, d, color=MINT, width=5, fill="none", dash=False):
        return self.add(f'<path d="{d}" fill="{fill}" stroke="{color}" stroke-width="{width}" stroke-linecap="round" stroke-linejoin="round"{" stroke-dasharray=\"2 9\"" if dash else ""}/>')

    def arrow(self, x, y, length=42, color=MINT):
        return self.path(f"M{x:g} {y:g}h{length:g}m-16 -16l16 16l-16 16", color, 6)

    def both(self, x, y, length, color=MINT, dash=False):
        self.path(f"M{x:g} {y:g}h{length:g}", color, 4, dash=dash)
        return self.path(f"M{x + 11:g} {y - 11:g}l-11 11l11 11M{x + length - 11:g} {y - 11:g}l11 11l-11 11", color, 4)

    def two(self, left, right, split=(18, 302, 395, 307), top=68, bottom=20):
        """The frame of every "before and after": two panels with an arrow between them."""
        a, aw, b, bw = split
        self.text(a + aw / 2, 48, left, 28, SOFT).text(b + bw / 2, 48, right, 28, MINT)
        self.rect(a, top, aw, self.h - top - bottom).rect(b, top, bw, self.h - top - bottom)
        gap = b - a - aw
        return self.arrow(a + aw + gap / 2 - 20, top + (self.h - top - bottom) / 2, 40)

    def poster(self, x, y, w, h, color="blue", number=None, missing=False):
        if missing:
            self.rect(x, y, w, h, 9, "none", SOFT, 2, True)
            return self.text(x + w / 2, y + h / 2 + 10, "?", 30, SOFT)
        sky, light, dark = SKY[color]
        self.add(f'<svg x="{x:g}" y="{y:g}" width="{w:g}" height="{h:g}" viewBox="0 0 100 140" preserveAspectRatio="none"><rect width="100" height="140" rx="9" fill="{sky}"/>'
                 f'<circle cx="68" cy="38" r="19" fill="{GOLD}"/><path d="M0 81L37 28L69 80L88 58L100 82V126H0Z" fill="{light}"/>'
                 f'<path d="M0 68L29 90L68 62L100 99V132Q100 140 92 140H8Q0 140 0 132Z" fill="{dark}"/></svg>')
        if number is not None:
            self.add(f'<circle cx="{x + 15:g}" cy="{y + 15:g}" r="14" fill="{BG}"/>').text(x + 15, y + 21, str(number), 17)
        return self

    def phone(self, x, y, w, h, edge=MINT):
        self.rect(x, y, w, h, 16, "#0a1311", edge, 3)
        return self.rect(x + w / 2 - 12, y + 7, 24, 4, 2, edge, "none", 0)

    def heart(self, x, y, s=1.0, color="#4be39a"):
        return self.add(f'<path transform="translate({x:g} {y:g}) scale({s:g})" d="M0 12C-22 -2 -15 -17 -6 -15C-2 -14 0 -10 0 -8C0 -10 2 -14 6 -15C15 -17 22 -2 0 12Z" fill="{color}"/>')

    def check(self, x, y, s=1.0, color=MINT):
        return self.path(f"M{x - 8 * s:g} {y:g}l{6 * s:g} {6 * s:g}l{11 * s:g} {-13 * s:g}", color, 4 * s)

    def cross(self, x, y, s=1.0, color=RED):
        return self.path(f"M{x - 6 * s:g} {y - 6 * s:g}l{12 * s:g} {12 * s:g}m0 {-12 * s:g}l{-12 * s:g} {12 * s:g}", color, 4 * s)

    def pill(self, x, y, w, value, fill=CARD, stroke=MINT, color=TEXT, size=19, h=36, dash=False):
        return self.rect(x, y, w, h, h // 2, fill, stroke, 2, dash).text(x + w / 2, y + h / 2 + size * .36, value, size, color)

    def box(self, x, y, w, h, title, values=(), own=True, dash=False, size=19):
        self.rect(x, y, w, h, 14, CARD if own else PANEL, MINT if own else EDGE, 2, dash)
        self.text(x + w / 2, y + 32, title, 22)
        return self.lines(x + w / 2, y + 62, values, size)

    def steps(self, items, top=68, bottom=20):
        """Three steps with a number, a title, a drawing (called with the middle and the top) and one line."""
        w = (self.w - 36 - 2 * 38) / 3
        for i, (title, draw, line) in enumerate(items):
            x = 18 + i * (w + 38)
            self.rect(x, top, w, self.h - top - bottom)
            self.text(x + w / 2, 46, f"{i + 1}. {title}", 24, MINT if i == 2 else SOFT)
            draw(self, x + w / 2, top + 18)
            self.lines(x + w / 2, self.h - bottom - 14 - 25 * (len(line) - 1), line, 19, TEXT, step=25)
            if i < 2:
                self.path(f"M{x + w + 11:g} {top + (self.h - top - bottom) / 2 - 11:g}l12 11l-12 11", MINT, 5)
        return self

    def save(self, name):
        OUT.mkdir(parents=True, exist_ok=True)
        (OUT / f"{name}.svg").write_text(self.head + "\n".join(self.parts) + "\n</g>\n</svg>\n", encoding="utf-8")


def start(name, title, text, a, b, c):
    """The same three steps to begin with in every app."""
    def app(p, x, y): p.phone(x - 38, y, 76, 126).path(f"M{x:g} {y + 38:g}v44m-16 -16l16 16l16 -16", MINT, 6)
    def link(p, x, y): p.phone(x - 78, y + 12, 60, 102).phone(x + 18, y + 12, 60, 102, GOLD).both(x - 14, y + 63, 28)
    def done(p, x, y): p.phone(x - 38, y, 76, 126).poster(x - 26, y + 22, 52, 72, "blue").check(x, y + 110)
    Picture(title, text, 306).steps([(a[0], app, a[1:]), (b[0], link, b[1:]), (c[0], done, c[1:])]).save(name)


def versions(name, title, text, build, signed, you):
    def test(p, x, y): p.rect(x - 60, y + 14, 120, 92, 10, BG, EDGE).lines(x - 42, y + 44, ["✓ tests", "✓ scan", "✓ device"], 18, MINT, anchor="start", step=25)
    def key(p, x, y): p.add(f'<circle cx="{x - 24:g}" cy="{y + 58:g}" r="24" fill="none" stroke="{GOLD}" stroke-width="8"/>').path(f"M{x:g} {y + 58:g}h52m-14 0v18m-16 -18v13", GOLD, 8)
    def get(p, x, y): p.phone(x - 38, y - 4, 76, 120).path(f"M{x:g} {y + 32:g}v44m-16 -16l16 16l16 -16", MINT, 6)
    Picture(title, text, 306).steps([(build[0], test, build[1:]), (signed[0], key, signed[1:]), (you[0], get, you[1:])]).save(name)


def ready(name):
    p = Picture("Ready before you leave", "At home the film goes to the device over Wi-Fi. On the road it plays without internet.", 306).two("At home, on Wi-Fi", "On the road", (18, 302, 395, 307))
    p.phone(122, 84, 94, 180).poster(137, 104, 64, 90, "blue").rect(137, 214, 64, 10, 5, BG, EDGE).rect(137, 214, 44, 10, 5, MINT, "none", 0)
    p.path("M46 128a34 34 0 0 1 48 0M56 140a20 20 0 0 1 28 0", MINT, 5).add(f'<circle cx="70" cy="154" r="5" fill="{MINT}"/>').path("M70 178v34m-13 -13l13 13l13 -13", MINT, 5)
    p.lines(262, 160, ["2.4 GB", "of 5.1"], 19)
    p.phone(420, 84, 94, 180).poster(435, 104, 64, 90, "blue").path("M458 214l22 13l-22 13z", MINT, 3, MINT)
    p.lines(608, 140, ["No internet", "needed"], 24, TEXT, True).lines(608, 214, ["plane, car, camping"], 19).save(name)


def queue(name):
    def night(q, x, y): q.phone(x - 38, y - 2, 76, 116).add(f'<path d="M{x + 12:g} {y + 74:g}a22 22 0 1 1 -14 -38a18 18 0 0 0 14 38z" fill="{GOLD}"/>')
    def watch(q, x, y): q.phone(x - 78, y + 4, 56, 104).phone(x + 22, y + 4, 56, 104, EDGE).path(f"M{x - 58:g} {y + 44:g}l20 12l-20 12z", MINT, 3, MINT).path(f"M{x + 43:g} {y + 44:g}v24m14 -24v24", GOLD, 6)
    def go(q, x, y): q.phone(x - 38, y - 2, 76, 116).rect(x - 26, y + 52, 52, 10, 5, BG, EDGE).rect(x - 26, y + 52, 34, 10, 5, MINT, "none", 0).text(x, y + 88, "67%", 18)
    Picture("It arranges itself", "It continues with the screen off, waits while somebody is watching, and goes on where it stopped.", 306).steps([("Screen off", night, ["it simply", "continues"]), ("Watching?", watch, ["that comes first,", "it waits"]), ("Interrupted?", go, ["it goes on where", "it stopped"])]).save(name)


def sealed(name):
    p = Picture("Sealed on the device", "The film is stored in blocks that each have a seal. Only StreamCore on this device can open them. The app has no internet permission and no address or password.", 320).two("On the device", "What this app never has", (18, 300, 382, 320))
    for i in range(12): p.rect(48 + i % 4 * 62, 88 + i // 4 * 46, 52, 36, 8, CARD, MINT, 2).check(74 + i % 4 * 62, 107 + i // 4 * 46, .8)
    p.lines(168, 252, ["Every block has a seal,", "only StreamCore opens it"], 19, SOFT)
    for i, v in enumerate(("Internet access", "Server address", "Password")): p.pill(414, 96 + i * 62, 256, v, PANEL, RED, size=19).cross(438, 114 + i * 62, .9)
    p.save(name)


def keep(name):
    p = Picture("Save locally", "A title that is ready can also become an ordinary file, after the screen lock and in a place that you choose.", 306)
    def film(q, x, y): q.poster(x - 36, y + 2, 72, 102, "rust").check(x + 48, y + 96)
    def lock(q, x, y): q.rect(x - 34, y + 48, 68, 54, 10, CARD, MINT, 4).path(f"M{x - 20:g} {y + 46:g}v-14a20 20 0 0 1 40 0v14", MINT, 6).add(f'<circle cx="{x:g}" cy="{y + 74:g}" r="7" fill="{MINT}"/>')
    def file(q, x, y): q.path(f"M{x - 34:g} {y + 6:g}h44l24 24v72h-68z", MINT, 4, CARD).path(f"M{x - 8:g} {y + 48:g}l22 13l-22 13z", MINT, 3, MINT)
    p.steps([("Ready", film, ["a film that is", "on the device"]), ("Screen lock", lock, ["your device", "asks first"]), ("Your file", file, ["in the place", "you choose"])]).save(name)


def trip(name):
    p = Picture("Ready for the trip", "Choose when you leave, let every title play a piece from the device, and give your child a screen with only its own films.", 306)
    def plan(q, x, y): q.rect(x - 42, y + 8, 84, 88, 12, CARD, MINT, 4).path(f"M{x - 42:g} {y + 34:g}h84M{x - 22:g} {y:g}v16M{x + 22:g} {y:g}v16", MINT, 4).add(f'<circle cx="{x + 14:g}" cy="{y + 66:g}" r="11" fill="{GOLD}"/>')
    def test(q, x, y): q.phone(x - 38, y - 2, 76, 116).path(f"M{x - 12:g} {y + 36:g}l26 16l-26 16z", MINT, 3, MINT).check(x + 48, y + 96)
    def child(q, x, y): q.phone(x - 38, y - 2, 76, 116).poster(x - 26, y + 14, 52, 58, "blue").rect(x - 26, y + 80, 52, 18, 9, TEXT, "none", 0)
    p.steps([("Plan", plan, ["when you leave,", "how long it takes"]), ("Check", test, ["a piece of every", "title plays"]), ("Kids screen", child, ["only what", "you choose"])]).save(name)


def night(name):
    p = Picture("Film night", "The film comes in during the day. In the evening your phone or tablet gives it to the TV over your own Wi-Fi, without the internet.", 306)
    def day(q, x, y): q.phone(x - 38, y - 2, 76, 116).path(f"M{x:g} {y + 24:g}v44m-16 -16l16 16l16 -16M{x - 20:g} {y + 84:g}h40", MINT, 4)
    def evening(q, x, y): q.rect(x - 62, y + 6, 124, 78, 8, CARD, MINT, 4).path(f"M{x - 10:g} {y + 28:g}l26 17l-26 17z", GOLD, 3, GOLD).path(f"M{x - 26:g} {y + 102:g}h52", MINT, 4)
    def calm(q, x, y): q.phone(x - 38, y - 2, 76, 116).check(x, y + 56)
    p.steps([("During the day", day, ["the film", "comes in"]), ("In the evening", evening, ["the TV plays it,", "over your Wi-Fi"]), ("Your phone", calm, ["is the remote,", "screen off is fine"])]).save(name)


def flow(name):
    p = Picture("Who does what", "StreamCore opens the stream of your provider and passes on the content. Offline Travel Cinema stores it sealed and gives it back to the player in StreamCore.", 300)
    p.box(18, 70, 160, 120, "Provider", ["your own", "source"], False).box(256, 40, 208, 180, "StreamCore", ["account and address,", "every button,", "the player"]).box(542, 40, 160, 180, "Offline", ["queue, rules,", "sealed films,", "no internet"])
    p.path("M190 130h52m-13 -11l13 11l-13 11", MINT, 4).both(476, 130, 54, GOLD).text(503, 104, "film", 18, GOLD)
    p.text(360, 264, "The address and the password never leave StreamCore.", 20, SOFT, False).save(name)


def fill(name):
    def pick(q, x, y):
        for i in range(3): q.rect(x - 62, y + 2 + i * 34, 124, 26, 8, CARD, MINT if i < 2 else EDGE, 3)
        q.check(x + 44, y + 15 , .7).check(x + 44, y + 49, .7)
    def sound(q, x, y): q.path(f"M{x - 34:g} {y + 38:g}h16l22 -20v64l-22 -20h-16z", GOLD, 5, CARD).path(f"M{x + 18:g} {y + 34:g}a22 22 0 0 1 0 32M{x + 32:g} {y + 22:g}a40 40 0 0 1 0 56", GOLD, 5)
    def ahead(q, x, y):
        for i in range(3): q.rect(x - 66 + i * 46, y + 24, 38, 52, 8, CARD, MINT, 3).text(x - 47 + i * 46, y + 58, str(i + 2), 22)
    Picture("The trip packs itself", "StreamCore suggests titles for the whole journey, notices a film without your language, and keeps a series three episodes ahead.", 306).steps([("A suggestion", pick, ["you decide what", "comes along"]), ("Your language", sound, ["checked before", "it is fetched"]), ("Three ahead", ahead, ["watched one? The", "next comes in"])]).save(name)


def away(name):
    def choose(q, x, y): q.phone(x - 38, y - 2, 76, 116).poster(x - 26, y + 14, 52, 58, "blue").pill(x - 30, y + 78, 60, "Tablet", MINT, MINT, BG, 14, 26)
    def fetch(q, x, y): q.rect(x - 66, y + 12, 132, 88, 12, "#0a1311", MINT, 3).path(f"M{x:g} {y + 26:g}v32m-13 -13l13 13l13 -13", MINT, 5).rect(x - 40, y + 76, 80, 9, 4, PANEL, EDGE).rect(x - 40, y + 76, 52, 9, 4, MINT, "none", 0)
    def told(q, x, y): q.phone(x - 38, y - 2, 76, 116).check(x, y + 42, 1.5).text(x, y + 90, "Ready", 18, MINT)
    Picture("Chosen on your phone, ready on the tablet", "Choose a film and a tablet on your phone. The tablet fetches the film itself and tells your phone when it is ready.", 306).steps([("On your phone", choose, ["a film, a season", "or the whole trip"]), ("On the tablet", fetch, ["it fetches", "the film itself"]), ("You know", told, ["your phone hears", "when it is ready"])]).save(name)


def roadmap(name):
    p = Picture("Where it is going", "Now: your phone, your tablet, trips that fill themselves and the TV. Next: storage on Android TV. Later: watching together.", 270)
    for i, (head, rows) in enumerate((("Now · v0.1.0", ("Trip, kids screen", "Trip fills itself", "Also on a tablet", "Film night on TV")), ("Next", ("Storage on", "Android TV", "Back home:", "where you were")), ("Later", ("Watch together", "on two tablets")))):
        x = 18 + i * 234
        p.text(x + 108, 46, head, 25, (MINT, TEXT, SOFT)[i]).rect(x, 66, 216, 184, 14, CARD if i == 0 else PANEL, (MINT, EDGE, EDGE)[i], 2, i == 2).lines(x + 108, 104, rows, 19, TEXT if i < 2 else SOFT, step=32)
        if i < 2: p.path(f"M{x + 220:g} 147l9 11l-9 11", MINT, 4)
    p.save(name)


ready("ready"); queue("queue"); sealed("sealed"); keep("keep"); trip("trip"); fill("fill"); night("night"); flow("flow"); away("away"); roadmap("roadmap")
start("start", "Three steps to watching without internet", "Install Offline Travel Cinema next to StreamCore, allow it once, and make a film available offline.", ("Install", "Next to", "StreamCore"), ("Allow", "Once, in", "one step"), ("Get ready", "Three dots,", "at a film"))
versions("versions", "How a version reaches you", "Every change is tested, then signed after the owner approves, and then offered as a download that updates the installed app.", ("Tested", "Test build", "from develop"), ("Signed", "After approval", "by the owner"), ("Yours", "Updates your", "installed app"))
