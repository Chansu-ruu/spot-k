import argparse
import xml.etree.ElementTree as ET
from pathlib import Path
parser = argparse.ArgumentParser()
parser.add_argument("snapshot")
parser.add_argument("choices", nargs="+")
args = parser.parse_args()
root = ET.parse(Path(__file__).resolve().parents[1] / "build/emulator-qa" / (args.snapshot + ".xml")).getroot()
visible = {node.get("text") for node in root.iter("node") if node.get("visible-to-user", "true") == "true"}
missing = set(args.choices) - visible
assert not missing, f"Choices not visible: {sorted(missing)}"
print("PASS: all quiz choices are visible together")
