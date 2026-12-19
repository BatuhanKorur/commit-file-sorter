"""Offline package checks. Run after build.sh with Python 3."""
import hashlib
import io
import re
import sys
from pathlib import Path
import xml.etree.ElementTree as ET
from zipfile import ZipFile

base = Path(__file__).resolve().parent
meta = base / "resources/META-INF"
version = ET.parse(meta / "plugin.xml").findtext("version")
if not re.fullmatch(r"[0-9]+(?:\.[0-9]+){2}", version or ""):
    raise SystemExit("Expected a numeric major.minor.patch version")
if sys.argv[1:] == ["--version"]:
    print(version)
    raise SystemExit(0)
archive = base / "dist" / ("CommitFileSorter-" + version + ".zip")

def require(ok, message):
    if not ok:
        raise SystemExit(message)

with ZipFile(archive) as outer:
    require(outer.testzip() is None, "Invalid plugin zip")
    files = [name for name in outer.namelist() if not name.endswith("/")]
    require(files == ["CommitExtensions/lib/CommitExtensions.jar"], "Unexpected distribution layout")
    jar = ZipFile(io.BytesIO(outer.read(files[0])))
with jar:
    require(jar.testzip() is None, "Invalid JAR")
    resources = ("plugin.xml", "pluginIcon.svg", "pluginIcon_dark.svg")
    entries = jar.namelist()
    require(len(entries) == len(set(entries)), "Duplicate JAR entries")
    for entry in entries:
        if not entry.endswith("/"):
            require(entry in {"META-INF/" + item for item in resources}
                    or re.fullmatch(r"dev/batu/commit/[A-Za-z0-9_$]+\.class", entry),
                    "Unexpected JAR entry " + entry)
    for name in resources:
        raw = jar.read("META-INF/" + name)
        require(raw == (meta / name).read_bytes(), "Stale resource " + name)
        root = ET.fromstring(raw)
        if name.endswith(".svg"):
            require(root.get("width") == root.get("height") == "40", "Expected a 40px logo")
            require(len(raw) < 3072, "Check SVG size")
        else:
            descriptor = root
    require(descriptor.findtext("id") == "dev.batu.commit.extensions", "Plugin identity changed")
    require(0 < len(descriptor.findtext("name")) <= 30, "Check name length")
    require(descriptor.find("vendor").get("email") and descriptor.findtext("vendor"), "Missing contact")
    require(descriptor.find("vendor").get("url", "").startswith("https://"), "Missing vendor website")
    require(descriptor.findtext("version") == version, "Plugin version mismatch")
    require(descriptor.find("idea-version").attrib == {"since-build": "263", "until-build": "263.*"},
            "Check IDE compatibility range")
    for node in descriptor.iter():
        for attr in ("class", "implementationClass", "serviceImplementation"):
            if attr in node.attrib:
                require(node.get(attr).replace(".", "/") + ".class" in jar.namelist(), "Missing " + node.get(attr))
    require(not any("/Test" in n for n in jar.namelist()), "Test classes bundled")
print("Checked", archive.name, hashlib.sha256(archive.read_bytes()).hexdigest())
