"""Inspect and operate the test app on an explicitly selected Android emulator."""
import argparse
import re
import subprocess
import xml.etree.ElementTree as ET
from pathlib import Path

ADB = Path("C:/Users/User/AppData/Local/Android/Sdk/platform-tools/adb.exe")
ROOT = Path(__file__).resolve().parents[1]
OUTPUT = ROOT / "build/emulator-qa"
OUTPUT.mkdir(parents=True, exist_ok=True)

def adb(*args):
    result = subprocess.run([str(ADB), "-s", "emulator-5554", *args], capture_output=True, timeout=45)
    if result.returncode:
        raise RuntimeError(result.stderr.decode("utf-8", errors="replace"))
    return result.stdout.decode("utf-8", errors="replace")

def snapshot(label):
    assert re.fullmatch(r"[a-z0-9-]+", label)
    print(adb("shell", "uiautomator", "dump", "/sdcard/kspot-window.xml").strip())
    adb("pull", "/sdcard/kspot-window.xml", str(OUTPUT / (label + ".xml")))
    adb("shell", "screencap", "-p", "/sdcard/kspot-screen.png")
    adb("pull", "/sdcard/kspot-screen.png", str(OUTPUT / (label + ".png")))
    root = ET.parse(OUTPUT / (label + ".xml")).getroot()
    for node in root.iter("node"):
        text = node.get("text") or node.get("content-desc")
        if text:
            print(ascii(text), node.get("bounds"), "clickable=" + node.get("clickable", "false"))

def tap_text(label, value):
    root = ET.parse(OUTPUT / (label + ".xml")).getroot()
    matches = [node for node in root.iter("node") if node.get("text") == value or node.get("content-desc") == value or (value.startswith("prefix:") and (node.get("text") or node.get("content-desc") or "").startswith(value[7:]))]
    if len(matches) != 1:
        raise ValueError(f"Expected one {value!r}, found {len(matches)}")
    coords = [int(n) for n in re.findall(r"\d+", matches[0].get("bounds", ""))]
    assert len(coords) == 4
    adb("shell", "input", "tap", str((coords[0] + coords[2]) // 2), str((coords[1] + coords[3]) // 2))

if __name__ == "__main__":
    parser = argparse.ArgumentParser()
    parser.add_argument("action", choices=["snapshot", "tap"])
    parser.add_argument("label")
    parser.add_argument("text", nargs="?")
    args = parser.parse_args()
    if args.action == "snapshot": snapshot(args.label)
    else: tap_text(args.label, args.text)
