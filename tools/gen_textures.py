#!/usr/bin/env python3
"""Генератор пиксельных текстур для RoyaleCraft (MC 1.21.1 Forge).
Пишет PNG вручную (zlib +struct), без внешних зависимостей.
"""
import os
import struct
import zlib

ROOT = "src/main/resources/assets/royalecraft/textures"

# ---------------------------------------------------------------- PNG -------
def write_png(path, width, height, pixels):
    """pixels: список строк (height), каждая — список кортежей (R,G,B,A)."""
    data = bytearray()
    for row in pixels:
        data.append(0)  # фильтр "None" для строки
        for r, g, b, a in row:
            data += bytes((r, g, b, a))
    compressed = zlib.compress(bytes(data))

    out = bytearray(b"\x89PNG\r\n\x1a\n")

    def chunk(ctype, cdata):
        nonlocal out
        out += struct.pack(">I", len(cdata))
        out += ctype
        out += cdata
        out += struct.pack(">I", zlib.crc32(ctype + cdata) & 0xFFFFFFFF)

    chunk(b"IHDR", struct.pack(">IIBBBBB", width, height, 8, 6, 0, 0, 0))
    chunk(b"IDAT", compressed)
    chunk(b"IEND", b"")

    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, "wb") as f:
        f.write(bytes(out))
    print("wrote", path)


# ---------------------------------------------------------------- холст -----
class Canvas:
    def __init__(self, w, h):
        self.w = w
        self.h = h
        self.px = [[(0, 0, 0, 0) for _ in range(w)] for _ in range(h)]

    def set(self, x, y, c):
        if 0 <= x < self.w and 0 <= y < self.h:
            self.px[y][x] = (*c, 255) if len(c) == 3 else c

    def rect(self, x0, y0, x1, y1, c):
        for y in range(y0, y1 + 1):
            for x in range(x0, x1 + 1):
                self.set(x, y, c)

    def circle(self, cx, cy, r, c, filled=False):
        for y in range(self.h):
            for x in range(self.w):
                dx = x - cx
                dy = y - cy
                d2 = dx * dx + dy * dy
                if filled:
                    if d2 <= r * r:
                        self.set(x, y, c)
                else:
                    if r * r - 1.5 <= d2 <= r * r + 1.5:
                        self.set(x, y, c)

    def line(self, x0, y0, x1, y1, c):
        dx = abs(x1 - x0)
        dy = abs(y1 - y0)
        sx = 1 if x0 < x1 else -1
        sy = 1 if y0 < y1 else -1
        err = dx - dy
        x, y = x0, y0
        while True:
            self.set(x, y, c)
            if x == x1 and y == y1:
                break
            e2 = 2 * err
            if e2 > -dy:
                err -= dy
                x += sx
            if e2 < dx:
                err += dx
                y += sy

    def pixels(self):
        return self.px


# ---------------------------------------------------------------- палитра ---
GREY = (110, 110, 110)
DARK_GREY = (60, 60, 60)
STONE = (150, 150, 150)
PINK = (224, 102, 204)
DARK_PINK = (180, 60, 160)
GOLD = (212, 160, 23)
BROWN = (139, 90, 43)
RED = (192, 0, 0)
GREEN = (92, 158, 43)
DARK_GREEN = (60, 110, 30)
PURPLE = (106, 76, 147)
BLUE = (60, 110, 180)
ORANGE = (255, 136, 0)
YELLOW = (255, 220, 0)
PEACH = (255, 210, 170)
BLACK = (30, 30, 30)
WHITE = (235, 235, 235)
STEEL = (85, 85, 85)


def block_stone(can, accent, detail, top_deco=None):
    """Каменный блок 32x32 с кирпичной разметкой."""
    can.rect(0, 0, 31, 31, STONE)
    for y in range(0, 32, 8):
        can.line(0, y, 31, y, DARK_GREY)
    for x in range(0, 32, 8):
        can.line(x, 0, x, 31, DARK_GREY)
    can.rect(10, 22, 21, 30, detail)  # дверь
    can.line(15, 24, 15, 24, accent)  # ручка
    if top_deco:
        top_deco(can)


def crown(can, x, y, color):
    can.line(x, y, x + 4, y, color)
    can.set(x + 1, y - 1, color)
    can.set(x + 3, y - 1, color)


def textures():
    # ---------- блоки (32x32) -------------------------------------------
    can = Canvas(32, 32)
    block_stone(can, YELLOW, BROWN,
                lambda c: crown(c, 14, 2, YELLOW))  # ареная башня с короной
    write_png(f"{ROOT}/blocks/arena_tower.png", 32, 32, can.pixels())

    can = Canvas(32, 32)
    can.rect(0, 0, 31, 31, GREY)
    can.rect(6, 10, 26, 22, DARK_GREY)  # ствол пушки
    can.rect(8, 12, 24, 20, STEEL)
    can.circle(7, 16, 3, BLACK, filled=True)  # колесо левое
    can.circle(25, 16, 3, BLACK, filled=True)  # колесо правое
    can.rect(10, 6, 22, 10, RED)  # прицел
    write_png(f"{ROOT}/blocks/cannon.png", 32, 32, can.pixels())

    can = Canvas(32, 32)
    can.rect(0, 0, 31, 31, GREY)
    can.rect(8, 4, 24, 28, PINK)  # резервуар эликсира
    can.rect(10, 6, 22, 16, DARK_PINK)  # эликсир внутри
    can.rect(12, 26, 20, 31, DARK_GREY)  # основание
    can.line(8, 4, 24, 4, BLACK)
    write_png(f"{ROOT}/blocks/elixir_collector.png", 32, 32, can.pixels())

    # ---------- предметы -------------------------------------------------
    def card_back(can, color1, color2):
        can.rect(0, 0, 31, 31, color1)
        can.rect(2, 2, 29, 29, color2)
        can.rect(4, 4, 28, 8, color1)  # верхняя планка карты
        crown(can, 14, 5, YELLOW)

    can = Canvas(32, 32)
    card_back(can, BROWN, GOLD)
    write_png(f"{ROOT}/items/card_back.png", 32, 32, can.pixels())

    def item16(bg, core, accent):
        can = Canvas(16, 16)
        can.rect(0, 0, 15, 15, bg)
        can.circle(7, 7, 5, core, filled=True)
        can.circle(7, 7, 2, accent, filled=True)
        return can

    can = item16(ORANGE, RED, YELLOW)   # fireball (предмет)
    write_png(f"{ROOT}/items/fireball.png", 16, 16, can.pixels())

    can = item16(BROWN, GREY, WHITE)    # arrows (предмет)
    write_png(f"{ROOT}/items/arrows.png", 16, 16, can.pixels())

    can = item16(YELLOW, WHITE, BLUE)   # lightning (предмет)
    write_png(f"{ROOT}/items/lightning.png", 16, 16, can.pixels())

    can = item16(BLUE, WHITE, YELLOW)   # zap (предмет)
    write_png(f"{ROOT}/items/zap.png", 16, 16, can.pixels())

    can = item16(GREEN, DARK_GREEN, WHITE)  # poison (предмет)
    write_png(f"{ROOT}/items/poison.png", 16, 16, can.pixels())

    # ---------- существа (16x16) ----------------------------------------
    def mob16(skin, hair, eyes, detail=None):
        can = Canvas(16, 16)
        can.rect(0, 0, 15, 15, skin)  # тело
        can.rect(4, 0, 11, 4, hair)  # голова/шлем
        can.set(5, 5, eyes)
        can.set(10, 5, eyes)
        if detail:
            detail(can)
        return can

    can = mob16(GREY, STEEL, RED,
                lambda c: c.line(6, 1, 9, 1, RED))  # knight — перо на шлеме
    write_png(f"{ROOT}/entity/knight.png", 16, 16, can.pixels())

    can = mob16(GREEN, DARK_GREEN, BLACK)  # archer — капюшон
    write_png(f"{ROOT}/entity/archer.png", 16, 16, can.pixels())

    can = Canvas(16, 16)
    can.rect(0, 0, 15, 15, BROWN)  # giant — большой, тёмно-коричневый
    can.rect(3, 2, 12, 5, STEEL)
    can.set(4, 6, RED)
    can.set(11, 6, RED)
    write_png(f"{ROOT}/entity/giant.png", 16, 16, can.pixels())

    can = mob16(GREEN, BLACK, RED,
                lambda c: c.rect(6, 10, 9, 11, DARK_GREEN))  # goblin
    write_png(f"{ROOT}/entity/goblin.png", 16, 16, can.pixels())

    can = mob16(DARK_GREEN, BLACK, RED,
                lambda c: c.line(6, 2, 9, 2, BROWN))  # spear_goblin — копьё
    write_png(f"{ROOT}/entity/spear_goblin.png", 16, 16, can.pixels())

    can = mob16(PURPLE, BLACK, RED)  # minion
    can.circle(7, 12, 2, PURPLE, filled=True)  # крылья
    write_png(f"{ROOT}/entity/minion.png", 16, 16, can.pixels())

    can = Canvas(16, 16)
    can.rect(0, 0, 15, 15, STEEL)  # mini_pekka — сталь
    can.rect(4, 0, 11, 4, BLACK)
    can.set(6, 5, RED)
    can.set(9, 5, RED)
    write_png(f"{ROOT}/entity/mini_pekka.png", 16, 16, can.pixels())

    can = mob16(PEACH, BLACK, BLACK,
                lambda c: c.rect(5, 9, 10, 11, YELLOW))  # valkyrie — топор
    write_png(f"{ROOT}/entity/valkyrie.png", 16, 16, can.pixels())

    can = Canvas(16, 16)
    can.rect(0, 0, 15, 15, WHITE)  # skeleton — кости
    can.rect(5, 2, 10, 4, BLACK)
    can.set(6, 6, BLACK)
    can.set(9, 6, BLACK)
    can.line(7, 8, 8, 8, BLACK)
    write_png(f"{ROOT}/entity/skeleton.png", 16, 16, can.pixels())

    # ---------- снаряды (16x16) -----------------------------------------
    can = Canvas(16, 16)
    can.circle(7, 7, 4, GREY, filled=True)  # cannonball
    can.circle(7, 7, 2, WHITE, filled=True)
    write_png(f"{ROOT}/entity/cannonball.png", 16, 16, can.pixels())

    can = item16(ORANGE, RED, YELLOW)   # fireball entity
    write_png(f"{ROOT}/entity/fireball.png", 16, 16, can.pixels())

    can = Canvas(16, 16)
    can.line(6, 3, 10, 7, BROWN)  # arrow — хвост
    can.line(7, 4, 9, 8, BROWN)
    can.rect(9, 6, 11, 8, GREY)   # наконечник
    write_png(f"{ROOT}/entity/arrow.png", 16, 16, can.pixels())


if __name__ == "__main__":
    textures()
