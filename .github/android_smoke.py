"""Check CalcPlus on a clean emulator via the accessibility tree."""
import re
import subprocess
import time
from pathlib import Path
from xml.etree import ElementTree

output = Path("screenshots")
output.mkdir(exist_ok=True)


def adb(*args):
    return subprocess.check_output(["adb", *args], timeout=30)


def capture(name):
    (output / (name + ".png")).write_bytes(adb("exec-out", "screencap", "-p"))


def find(label, tap=False):
    for _ in range(4):
        time.sleep(0.5)
        adb("shell", "uiautomator", "dump", "/sdcard/window.xml")
        xml = adb("exec-out", "cat", "/sdcard/window.xml")
        for node in ElementTree.fromstring(xml).iter("node"):
            if label in (node.get("text"), node.get("content-desc")):
                if tap:
                    l, t, r, b = map(int, re.findall(r"\d+", node.get("bounds")))
                    adb("shell", "input", "tap", str((l+r)//2), str((t+b)//2))
                return
    (output / "window.xml").write_bytes(xml)
    capture("failed")
    raise AssertionError("Missing " + label)


adb("shell", "am", "start", "-W", "-n", "io.github.calcplus/.MainActivity")
find("Обычный")
for key in ["1", "2", "8", "Умножить", "3", "6"]:
    find(key, tap=True)
find("4 608")
capture("basic")
find("=", tap=True)
find("4 608")
mode = "Обычный"
for title, name in [("Инженерный", "scientific"), ("Дроби", "fractions"),
                    ("Конвертер", "converter"), ("ИИ-решатель", "ai")]:
    find(mode, tap=True)
    find(title, tap=True)
    mode = title
    find("Настройки")
    capture(name)
    if name == "scientific":
        find("M+", tap=True)
        adb("shell", "wm", "user-rotation", "lock", "1")
        time.sleep(2)
        find("MR")
        capture("landscape")
        adb("shell", "wm", "user-rotation", "lock", "0")
        time.sleep(2)
    if name == "fractions":
        find("5/6")
find("Настройки", tap=True)
find("AMOLED", tap=True)
time.sleep(1)
capture("settings")
