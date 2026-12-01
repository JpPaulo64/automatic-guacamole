#!/usr/bin/env python3
"""Gera dances.json, cosmetics.json e a textura branca do DanceFlow.

Rode:  python tools/gen_assets.py
Para criar mais itens, edite as listas abaixo (ou coloque JSONs em config/danceflow/ no jogo).
"""
import json
import math
import os
import struct
import zlib

ROOT = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "src", "main", "resources", "assets", "danceflow")
os.makedirs(os.path.join(ROOT, "data"), exist_ok=True)
os.makedirs(os.path.join(ROOT, "textures", "misc"), exist_ok=True)


# ---------------------------------------------------------------- danças
def w(offset=0.0, amp=0.0, hz=1.0, phase=0.0):
    """onda: [deslocamento, amplitude, frequência Hz, fase graus]"""
    return [offset, amp, hz, phase]


def dance(id_, name, rarity, **parts):
    return {"id": id_, "name": name, "rarity": rarity, "parts": parts}


DANCES = [
    dance("floss", "Floss", "epic",
          head={"ry": w(0, 10, 2.4, 90)},
          body={"rz": w(0, 10, 2.4, 180), "px": w(0, 1.5, 2.4, 180)},
          rightArm={"rx": w(-8), "rz": w(0, 55, 2.4, 0)},
          leftArm={"rx": w(-8), "rz": w(0, 55, 2.4, 0)},
          rightLeg={"rz": w(0, 8, 2.4, 0)},
          leftLeg={"rz": w(0, 8, 2.4, 0)}),
    dance("robot", "Robô", "rare",
          head={"ry": w(0, 30, 1.0, 0)},
          body={"ry": w(0, 12, 1.0, 0)},
          rightArm={"rx": w(-85, 20, 2.0, 0)},
          leftArm={"rx": w(-85, 20, 2.0, 180)},
          rightLeg={"rx": w(0, 12, 2.0, 0)},
          leftLeg={"rx": w(0, 12, 2.0, 180)}),
    dance("disco", "Disco", "epic",
          head={"rz": w(0, 8, 2.0, 0)},
          body={"ry": w(0, 14, 1.0, 0), "rz": w(0, 5, 2.0, 0)},
          rightArm={"rx": w(-160), "rz": w(-25, 18, 2.0, 0)},
          leftArm={"rx": w(10, 12, 2.0, 0), "rz": w(10)},
          rightLeg={"rx": w(0, 10, 2.0, 0)},
          leftLeg={"rx": w(0, 10, 2.0, 180)}),
    dance("macarena", "Macarena", "rare",
          head={"ry": w(0, 10, 0.8, 0)},
          body={"ry": w(0, 18, 1.6, 0), "px": w(0, 1, 1.6, 90)},
          rightArm={"rx": w(-90), "ry": w(0, 55, 0.8, 0)},
          leftArm={"rx": w(-90), "ry": w(0, 55, 0.8, 180)},
          rightLeg={"rz": w(0, 6, 1.6, 0)},
          leftLeg={"rz": w(0, 6, 1.6, 0)}),
    dance("helicoptero", "Helicóptero", "rare",
          head={"rx": w(0)},
          body={"ry_spin": [0, 360]},
          rightArm={"rx": w(0), "rz": w(90)},
          leftArm={"rx": w(0), "rz": w(-90)},
          rightLeg={"rx": w(0, 20, 3.0, 0)},
          leftLeg={"rx": w(0, 20, 3.0, 180)}),
    dance("polichinelo", "Polichinelo", "common",
          head={"py": w(-1.5, 1.5, 3.0, -90)},
          body={"py": w(-1.5, 1.5, 3.0, -90)},
          rightArm={"rz": w(-85, 85, 1.5, -90), "py": w(-1.5, 1.5, 3.0, -90)},
          leftArm={"rz": w(85, -85, 1.5, -90), "py": w(-1.5, 1.5, 3.0, -90)},
          rightLeg={"rz": w(-10, 10, 1.5, -90), "py": w(-1.5, 1.5, 3.0, -90)},
          leftLeg={"rz": w(10, -10, 1.5, -90), "py": w(-1.5, 1.5, 3.0, -90)}),
    dance("headbang", "Headbang", "rare",
          head={"rx": w(10, 35, 3.0, 0)},
          body={"rx": w(5, 10, 3.0, 0)},
          rightArm={"rx": w(-50, 25, 3.0, 0), "rz": w(-20)},
          leftArm={"rx": w(-70, 15, 6.0, 0), "rz": w(20)},
          rightLeg={"rx": w(0, 8, 3.0, 0)},
          leftLeg={"rx": w(0, 8, 3.0, 180)}),
    dance("galinha", "Galinha", "common",
          head={"rx": w(10, 15, 4.0, 0)},
          body={"rx": w(10, 4, 4.0, 0)},
          rightArm={"rx": w(-20), "rz": w(-70, 25, 4.0, 0)},
          leftArm={"rx": w(-20), "rz": w(70, -25, 4.0, 0)},
          rightLeg={"rx": w(-15, 10, 4.0, 0)},
          leftLeg={"rx": w(-15, 10, 4.0, 180)}),
    dance("zumbi", "Zumbi", "common",
          head={"rx": w(20, 5, 1.0, 0), "rz": w(0, 8, 0.5, 0)},
          body={"rx": w(10), "rz": w(0, 5, 0.5, 0)},
          rightArm={"rx": w(-90, 5, 1.0, 0)},
          leftArm={"rx": w(-90, 5, 1.0, 180)},
          rightLeg={"rx": w(0, 25, 1.0, 0)},
          leftLeg={"rx": w(0, 25, 1.0, 180)}),
    dance("twist", "Twist", "common",
          head={"ry": w(0, -20, 2.5, 0)},
          body={"ry": w(0, 25, 2.5, 0)},
          rightArm={"rx": w(-25, 10, 2.5, 0), "ry": w(0, -25, 2.5, 0)},
          leftArm={"rx": w(-25, 10, 2.5, 180), "ry": w(0, -25, 2.5, 0)},
          rightLeg={"ry": w(0, -30, 2.5, 0)},
          leftLeg={"ry": w(0, -30, 2.5, 0)}),
    dance("moonwalk", "Moonwalk", "legendary",
          head={"rx": w(-5), "rz": w(0, 4, 1.2, 0)},
          body={"rx": w(-8)},
          rightArm={"rx": w(0, 25, 1.2, 0)},
          leftArm={"rx": w(0, 25, 1.2, 180)},
          rightLeg={"rx": w(0, 28, 1.2, 0)},
          leftLeg={"rx": w(0, 28, 1.2, 180)}),
    dance("tchau", "Tchauzinho", "common",
          head={"rz": w(0, 6, 1.5, 0)},
          body={"rz": w(0, 3, 1.5, 0)},
          rightArm={"rx": w(0), "rz": w(-160, 18, 3.0, 0)},
          leftArm={"rx": w(5), "rz": w(8)}),
    dance("salsa", "Salsa", "rare",
          head={"rz": w(0, 6, 2.0, 180)},
          body={"rz": w(0, 8, 2.0, 0), "px": w(0, 2, 2.0, 0)},
          rightArm={"rx": w(-50, 30, 2.0, 0), "rz": w(-15)},
          leftArm={"rx": w(-50, 30, 2.0, 180), "rz": w(15)},
          rightLeg={"rz": w(0, 8, 2.0, 0), "rx": w(0, 10, 2.0, 0)},
          leftLeg={"rz": w(0, 8, 2.0, 0), "rx": w(0, 10, 2.0, 180)}),
    dance("vibracao", "Vibração", "rare",
          head={"rx": w(-10, 10, 3.0, 0)},
          body={"py": w(-1.5, 1.5, 3.0, -90)},
          rightArm={"rx": w(-150, 25, 3.0, 0), "py": w(-1.5, 1.5, 3.0, -90)},
          leftArm={"rx": w(-150, 25, 3.0, 180), "py": w(-1.5, 1.5, 3.0, -90)},
          rightLeg={"py": w(-1.5, 1.5, 3.0, -90)},
          leftLeg={"py": w(-1.5, 1.5, 3.0, -90)}),
    dance("tai_chi", "Tai Chi", "epic",
          head={"ry": w(0, 12, 0.3, 0)},
          body={"ry": w(0, 15, 0.3, 0)},
          rightArm={"rx": w(-60, 40, 0.3, 0), "rz": w(-15)},
          leftArm={"rx": w(-60, 40, 0.3, 180), "rz": w(15)},
          rightLeg={"rx": w(-10, 6, 0.3, 0), "rz": w(-5)},
          leftLeg={"rx": w(-10, 6, 0.3, 180), "rz": w(5)}),
    dance("corridinha", "Corridinha", "common",
          head={"rx": w(5)},
          body={"rx": w(8), "py": w(-1, 1, 5.0, -90)},
          rightArm={"rx": w(0, -55, 2.5, 180)},
          leftArm={"rx": w(0, -55, 2.5, 0)},
          rightLeg={"rx": w(0, 55, 2.5, 0)},
          leftLeg={"rx": w(0, 55, 2.5, 180)}),
    dance("dab", "Dab", "epic",
          head={"rx": w(40, 4, 1.0, 0), "ry": w(-15)},
          body={"rz": w(0, 3, 1.0, 0)},
          rightArm={"rx": w(-70), "rz": w(-50, 6, 1.0, 0)},
          leftArm={"rx": w(-90), "rz": w(75, 5, 1.0, 0)},
          rightLeg={"rz": w(-4)},
          leftLeg={"rz": w(4)}),
    dance("balanco", "Balanço Suave", "common",
          head={"rz": w(0, 6, 0.8, 90)},
          body={"rz": w(0, 6, 0.8, 0)},
          rightArm={"rx": w(0, 20, 0.8, 0), "rz": w(-8)},
          leftArm={"rx": w(0, 20, 0.8, 180), "rz": w(8)},
          rightLeg={"rz": w(0, 3, 0.8, 0)},
          leftLeg={"rz": w(0, 3, 0.8, 0)}),
]


# ---------------------------------------------------------------- cosméticos
def box(x, y, z, bw, bh, bd, color, glow=False):
    b = {"b": [x, y, z, bw, bh, bd], "c": color}
    if glow:
        b["glow"] = True
    return b


def group(attach, boxes, pivot=(0, 0, 0), bob=None, rot=None):
    g = {"attach": attach, "pivot": list(pivot), "boxes": boxes}
    if bob:
        g["bob"] = list(bob)
    if rot:
        g["rot"] = rot
    return g


def cosmetic(id_, name, rarity, slot, groups):
    return {"id": id_, "name": name, "rarity": rarity, "slot": slot, "groups": groups}


def ring(radius, y, count, size, color, glow=True):
    out = []
    for i in range(count):
        a = 2 * math.pi * i / count
        out.append(box(round(math.cos(a) * radius - size / 2, 3), y, round(math.sin(a) * radius - size / 2, 3),
                       size, size / 2, size, color, glow))
    return out


GOLD = "#FFD43B"
COSMETICS = [
    cosmetic("coroa", "Coroa Real", "legendary", "hat", [group("head", [
        box(-4.5, -10, -4.5, 9, 2, 1, GOLD), box(-4.5, -10, 3.5, 9, 2, 1, GOLD),
        box(-4.5, -10, -3.5, 1, 2, 7, GOLD), box(3.5, -10, -3.5, 1, 2, 7, GOLD),
        box(-4.5, -12, -4.5, 1, 2, 1, GOLD), box(3.5, -12, -4.5, 1, 2, 1, GOLD),
        box(-4.5, -12, 3.5, 1, 2, 1, GOLD), box(3.5, -12, 3.5, 1, 2, 1, GOLD),
        box(-0.5, -12.5, -4.5, 1, 2.5, 1, GOLD), box(-0.5, -9.5, -4.6, 1, 1, 0.6, "#E03131", True),
    ])]),
    cosmetic("aureola", "Auréola", "epic", "hat", [group("head", ring(5.5, -12, 12, 1.5, "#FFF3A0"),
                                                         pivot=(0, -12, 0), bob=(0.6, 1.0),
                                                         rot=[{"axis": "y", "spin": 90}])]),
    cosmetic("chifres", "Chifres de Diabo", "rare", "hat", [group("head", [
        box(1.5, -9.5, -1, 2, 2, 2, "#C92A2A"), box(2, -11.5, -1, 1.5, 2, 1.5, "#C92A2A"),
        box(2.5, -13, -0.5, 1, 1.5, 1, "#8F1D1D"),
        box(-3.5, -9.5, -1, 2, 2, 2, "#C92A2A"), box(-3.5, -11.5, -1, 1.5, 2, 1.5, "#C92A2A"),
        box(-3.5, -13, -0.5, 1, 1.5, 1, "#8F1D1D"),
    ])]),
    cosmetic("orelhas_gato", "Orelhas de Gato", "common", "hat", [group("head", [
        box(-4, -10, -1.5, 2.5, 2, 1.5, "#F783AC"), box(-3.5, -11.5, -1.2, 1.5, 1.5, 1, "#F783AC"),
        box(1.5, -10, -1.5, 2.5, 2, 1.5, "#F783AC"), box(2, -11.5, -1.2, 1.5, 1.5, 1, "#F783AC"),
    ])]),
    cosmetic("cartola", "Cartola", "rare", "hat", [group("head", [
        box(-6, -8.5, -6, 12, 1, 12, "#1A1A1A"), box(-4, -17, -4, 8, 9, 8, "#1A1A1A"),
        box(-4.1, -10.5, -4.1, 8.2, 1.5, 8.2, "#E03131"),
    ])]),
    cosmetic("chapeu_mago", "Chapéu de Mago", "epic", "hat", [group("head", [
        box(-6, -8.5, -6, 12, 1, 12, "#4B2A9B"), box(-4, -12, -4, 8, 3.5, 8, "#4B2A9B"),
        box(-3, -16, -3, 6, 4, 6, "#4B2A9B"), box(-2, -19, -2, 4, 3, 4, "#4B2A9B"),
        box(-1, -21, -1, 2, 2, 2, "#4B2A9B"), box(-4.1, -10.5, -4.1, 8.2, 1.2, 8.2, GOLD),
        box(-0.5, -14.5, -3.1, 1, 1, 0.3, GOLD, True),
    ])]),
    cosmetic("gorro_natal", "Gorro de Natal", "common", "hat", [group("head", [
        box(-4.6, -10, -4.6, 9.2, 2, 9.2, "#E03131"), box(-5, -8.5, -5, 10, 1.2, 10, "#F8F9FA"),
        box(-3, -12, -3, 6, 2, 6, "#E03131"), box(-2, -14, -2, 4, 2, 4, "#E03131"),
        box(-1.5, -16.5, -1.5, 3, 3, 3, "#F8F9FA"),
    ], pivot=(0, -14, 0), rot=[{"axis": "z", "amp": 3, "hz": 0.8}])]),
    cosmetic("oculos_escuros", "Óculos Escuros", "common", "face", [group("head", [
        box(-3.6, -5.2, -4.7, 3.2, 1.8, 0.7, "#111111"), box(0.4, -5.2, -4.7, 3.2, 1.8, 0.7, "#111111"),
        box(-0.4, -4.8, -4.7, 0.8, 0.6, 0.7, "#111111"),
        box(-4.7, -5.0, -4, 0.7, 0.8, 8, "#111111"), box(4, -5.0, -4, 0.7, 0.8, 8, "#111111"),
    ])]),
    cosmetic("fones", "Fones Neon", "rare", "ears", [group("head", [
        box(-4.6, -9.6, -1, 9.2, 1, 2, "#1C1C24"),
        box(-5.8, -6.5, -2, 1.6, 4.5, 4, "#1C1C24"), box(4.2, -6.5, -2, 1.6, 4.5, 4, "#1C1C24"),
        box(-6.1, -5.8, -1.4, 0.4, 3, 2.8, "#22D3EE", True), box(5.7, -5.8, -1.4, 0.4, 3, 2.8, "#22D3EE", True),
        box(-4.6, -9, -1, 1, 3, 2, "#1C1C24"), box(3.6, -9, -1, 1, 3, 2, "#1C1C24"),
    ])]),
    cosmetic("bandana_ninja", "Bandana Ninja", "rare", "face", [
        group("head", [box(-4.5, -6.5, -4.5, 9, 1.6, 9, "#E03131")]),
        group("head", [box(-1, -6.5, 4.5, 2, 1.2, 4, "#E03131"), box(-1, -5.2, 5.5, 2, 1.2, 4, "#C92A2A")],
              pivot=(0, -6, 4.5), rot=[{"axis": "x", "amp": 14, "hz": 1.0}]),
    ]),
    cosmetic("antenas", "Antenas Alienígenas", "rare", "hat", [
        group("head", [box(-2.5, -12, -0.5, 0.6, 4, 0.6, "#37B24D"), box(-3, -13.8, -1, 1.8, 1.8, 1.8, "#69DB7C", True)],
              bob=(0.8, 1.5), pivot=(-2.2, -9, 0), rot=[{"axis": "z", "amp": 6, "hz": 1.2}]),
        group("head", [box(1.9, -12, -0.5, 0.6, 4, 0.6, "#37B24D"), box(1.4, -13.8, -1, 1.8, 1.8, 1.8, "#69DB7C", True)],
              bob=(0.8, 1.5), pivot=(2.2, -9, 0), rot=[{"axis": "z", "amp": -6, "hz": 1.2}]),
    ]),
    cosmetic("estrelas_orbitais", "Estrelas Orbitais", "epic", "aura", [group("head", [
        box(7, -12, 0, 1.6, 1.6, 1.6, "#FFE066", True),
        box(-3.5, -12, 6.06, 1.6, 1.6, 1.6, "#FFE066", True),
        box(-3.5, -12, -6.06, 1.6, 1.6, 1.6, "#FFE066", True),
    ], pivot=(0, -12, 0), bob=(1.0, 0.7), rot=[{"axis": "y", "spin": 120}])]),
    cosmetic("asas_anjo", "Asas de Anjo", "legendary", "back", [
        group("body", [box(-3, 0, 2.5, 2, 9, 1, "#F8F9FF", True), box(-5, -2, 2.5, 2, 11, 1, "#F1F3FF", True),
                       box(-7, -4, 2.5, 2, 12, 1, "#E9ECFF", True), box(-9, -5, 2.5, 2, 11, 1, "#E3E7FF", True),
                       box(-11, -5, 2.5, 2, 8, 1, "#DDE2FF", True)],
              pivot=(-1, 0, 3), rot=[{"axis": "y", "base": 18, "amp": 22, "hz": 1.2}]),
        group("body", [box(1, 0, 2.5, 2, 9, 1, "#F8F9FF", True), box(3, -2, 2.5, 2, 11, 1, "#F1F3FF", True),
                       box(5, -4, 2.5, 2, 12, 1, "#E9ECFF", True), box(7, -5, 2.5, 2, 11, 1, "#E3E7FF", True),
                       box(9, -5, 2.5, 2, 8, 1, "#DDE2FF", True)],
              pivot=(1, 0, 3), rot=[{"axis": "y", "base": -18, "amp": -22, "hz": 1.2}]),
    ]),
    cosmetic("asas_morcego", "Asas de Morcego", "epic", "back", [
        group("body", [box(-3, 1, 2.5, 3, 3, 0.8, "#2B1B3D"), box(-7, -2, 2.5, 4, 2, 0.8, "#3B2552"),
                       box(-11, -5, 2.5, 4, 2, 0.8, "#4C2F6B"), box(-9, -2, 2.5, 6, 7, 0.8, "#2B1B3D"),
                       box(-6, 2, 2.5, 4, 6, 0.8, "#2B1B3D")],
              pivot=(-1, 0, 3), rot=[{"axis": "y", "base": 20, "amp": 18, "hz": 1.6}]),
        group("body", [box(0, 1, 2.5, 3, 3, 0.8, "#2B1B3D"), box(3, -2, 2.5, 4, 2, 0.8, "#3B2552"),
                       box(7, -5, 2.5, 4, 2, 0.8, "#4C2F6B"), box(3, -2, 2.5, 6, 7, 0.8, "#2B1B3D"),
                       box(2, 2, 2.5, 4, 6, 0.8, "#2B1B3D")],
              pivot=(1, 0, 3), rot=[{"axis": "y", "base": -20, "amp": -18, "hz": 1.6}]),
    ]),
    cosmetic("capa_real", "Capa Real", "rare", "back", [group("body", [
        box(-4.5, 0, 2.2, 9, 18, 0.8, "#B01030"), box(-4.5, 17, 2.2, 9, 1, 0.9, GOLD),
        box(-4.8, -0.5, -2.6, 9.6, 1.5, 5.2, "#F8F9FA"),
    ], pivot=(0, 0, 2.5), rot=[{"axis": "x", "base": 7, "amp": 5, "hz": 0.6}])]),
    cosmetic("mochila", "Mochila", "common", "back", [group("body", [
        box(-3.5, 1, 2, 7, 9, 4, "#8C5A2B"), box(-3, 6, 6, 6, 4, 1, "#6F4520"),
        box(-3.5, 1, 2, 7, 1.5, 4.1, "#A8723A"),
    ])]),
    cosmetic("jetpack", "Jetpack", "legendary", "back", [
        group("body", [box(-4.5, 1, 2, 3.5, 10, 3.5, "#868E96"), box(1, 1, 2, 3.5, 10, 3.5, "#868E96"),
                       box(-4.5, 0.5, 2, 3.5, 1, 3.5, "#E03131"), box(1, 0.5, 2, 3.5, 1, 3.5, "#E03131")]),
        group("body", [box(-3.5, 11, 2.5, 1.5, 3, 1.5, "#FF922B", True), box(2, 11, 2.5, 1.5, 3, 1.5, "#FF922B", True),
                       box(-3.2, 14, 2.8, 0.9, 2, 0.9, "#FFD43B", True), box(2.3, 14, 2.8, 0.9, 2, 0.9, "#FFD43B", True)],
              bob=(1.0, 7.0)),
    ]),
    cosmetic("katana", "Katana nas Costas", "epic", "back", [group("body", [
        box(-0.5, -9, 3.2, 1, 24, 0.6, "#CED4DA"), box(-1.2, 15, 3.0, 2.4, 1, 1, GOLD),
        box(-0.7, 16, 3.0, 1.4, 5, 1, "#3B2A1A"),
    ], pivot=(0, 6, 3), rot=[{"axis": "z", "base": 38}])]),
    cosmetic("cachecol", "Cachecol", "common", "neck", [
        group("body", [box(-4.6, -0.8, -2.6, 9.2, 2.2, 5.2, "#E8590C")]),
        group("body", [box(2.4, 1.2, -3.0, 2, 8, 0.8, "#E8590C"), box(2.4, 8, -3.0, 2, 1.2, 0.8, "#FFE8CC")],
              pivot=(3.4, 1.2, -3.0), rot=[{"axis": "x", "amp": 8, "hz": 0.9}]),
    ]),
    cosmetic("anel_fogo", "Anel de Fogo", "legendary", "aura", [group("body", ring(7.5, 8, 10, 2.2, "#FF6B1A"),
                                                                       pivot=(0, 8, 0), bob=(1.2, 2.0),
                                                                       rot=[{"axis": "y", "spin": 200}])]),
    cosmetic("cubo_companheiro", "Cubo Companheiro", "epic", "pet", [group("body", [
        box(6, -8, 0, 3.4, 3.4, 3.4, "#22D3EE", True), box(6.7, -7.3, 0.7, 2, 2, 2, "#FFFFFF", True),
    ], pivot=(7.7, -6.3, 1.7), bob=(1.8, 0.8), rot=[{"axis": "y", "spin": 70}, {"axis": "x", "spin": 40}])]),
    cosmetic("laco_borboleta", "Gravata Borboleta", "common", "neck", [group("body", [
        box(-3, 0, -2.8, 2.4, 2, 0.8, "#E03131"), box(0.6, 0, -2.8, 2.4, 2, 0.8, "#E03131"),
        box(-0.6, 0.3, -3, 1.2, 1.4, 0.9, "#C92A2A"),
    ])]),
]


def save_json(name, data):
    with open(os.path.join(ROOT, "data", name), "w", encoding="utf-8") as f:
        json.dump(data, f, ensure_ascii=False, indent=1)


def save_white_png():
    size = 4
    raw = b"".join(b"\x00" + b"\xff\xff\xff\xff" * size for _ in range(size))

    def chunk(tag, data):
        c = struct.pack(">I", len(data)) + tag + data
        return c + struct.pack(">I", zlib.crc32(tag + data) & 0xFFFFFFFF)

    png = b"\x89PNG\r\n\x1a\n"
    png += chunk(b"IHDR", struct.pack(">IIBBBBB", size, size, 8, 6, 0, 0, 0))
    png += chunk(b"IDAT", zlib.compress(raw))
    png += chunk(b"IEND", b"")
    with open(os.path.join(ROOT, "textures", "misc", "white.png"), "wb") as f:
        f.write(png)


if __name__ == "__main__":
    save_json("dances.json", DANCES)
    save_json("cosmetics.json", COSMETICS)
    save_white_png()
    print(f"{len(DANCES)} danças, {len(COSMETICS)} cosméticos gerados em {os.path.normpath(ROOT)}")
