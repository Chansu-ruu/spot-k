import argparse
import re
import xml.etree.ElementTree as ET
from pathlib import Path

parser = argparse.ArgumentParser()
parser.add_argument("snapshot")
parser.add_argument("text")
args = parser.parse_args()
root = ET.parse(Path(__file__).resolve().parents[1] / "build/emulator-qa" / (args.snapshot + ".xml")).getroot()

def bounds(node): return [int(n) for n in re.findall(r"\d+", node.get("bounds", ""))]
photos = [node for node in root.iter("node") if node.get("content-desc") == "Enlarge sign photo"]
texts = [node for node in root.iter("node") if node.get("text") == args.text]
assert len(photos) == len(texts) == 1
photo, text = bounds(photos[0]), bounds(texts[0])
assert photo[3] <= text[1], f"Photo bottom {photo[3]} overlaps text top {text[1]}"
print("PASS: photograph and word label do not overlap")
