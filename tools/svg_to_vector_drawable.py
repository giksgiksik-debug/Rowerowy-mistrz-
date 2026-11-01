#!/usr/bin/env python3
"""Prepare and convert a ZIP of road-sign SVG files to Android VectorDrawable XML."""
from __future__ import annotations

import argparse
import csv
import hashlib
import json
import re
import shutil
import subprocess
import tempfile
import unicodedata
import zipfile
import xml.etree.ElementTree as ET
from pathlib import Path, PurePosixPath

ANDROID_NS = "http://schemas.android.com/apk/res/android"


def local_name(tag: str) -> str:
    return tag.rsplit("}", 1)[-1]


def safe_archive_members(archive: zipfile.ZipFile):
    members = archive.infolist()
    if len(members) > 5000:
        raise ValueError("ZIP contains more than 5000 entries")
    if sum(item.file_size for item in members) > 200 * 1024 * 1024:
        raise ValueError("ZIP expands beyond the 200 MiB safety limit")
    for info in members:
        path = PurePosixPath(info.filename.replace("\\", "/"))
        mode = info.external_attr >> 16
        if path.is_absolute() or ".." in path.parts or (path.parts and ":" in path.parts[0]):
            raise ValueError("Unsafe ZIP path: " + info.filename)
        if mode and (mode & 0o170000) == 0o120000:
            raise ValueError("ZIP symlink is not allowed: " + info.filename)
        if not info.is_dir() and path.suffix.lower() == ".svg":
            yield info, path


def make_resource_name(category: str, stem: str, digest: str) -> str:
    raw = unicodedata.normalize("NFKD", "road_sign_" + category + "_" + stem)
    value = raw.encode("ascii", "ignore").decode("ascii").lower()
    value = re.sub(r"[^a-z0-9_]+", "_", value).strip("_")
    value = re.sub(r"_+", "_", value)
    if not value or not value[0].isalpha():
        value = "road_sign_" + digest[:8]
    return value


def safe_extract_unique(archive_path: Path):
    unique, rows, seen = [], [], {}
    with zipfile.ZipFile(archive_path) as archive:
        for info, relative in safe_archive_members(archive):
            data = archive.read(info)
            source = relative.as_posix()
            digest = hashlib.sha256(data).hexdigest()
            try:
                root = ET.fromstring(data)
                if local_name(root.tag) != "svg":
                    raise ValueError("Root element is not <svg>")
            except (ET.ParseError, ValueError) as exc:
                rows.append({"source_path": source, "sha256": digest, "resource_name": "",
                             "status": "invalid_svg", "diagnostic": str(exc)})
                continue
            if digest in seen:
                rows.append({"source_path": source, "sha256": digest,
                             "resource_name": seen[digest]["resource_name"],
                             "status": "duplicate",
                             "diagnostic": "Same bytes as " + seen[digest]["source_path"]})
                continue
            category = relative.parent.name if len(relative.parts) > 1 else "misc"
            name = make_resource_name(category, relative.stem, digest)
            if any(item["resource_name"] == name for item in unique):
                name += "_" + digest[:8]
            item = {"source_path": source, "sha256": digest, "resource_name": name,
                    "data": data, "root": root}
            unique.append(item)
            seen[digest] = item
    return unique, rows


def features(root: ET.Element) -> set[str]:
    result = set()
    for node in root.iter():
        tag = local_name(node.tag)
        if tag in ("use", "clipPath"):
            result.add(tag)
        for attr in ("transform", "style", "stroke-dasharray"):
            if attr in node.attrib:
                result.add("dashed" if attr == "stroke-dasharray" else attr)
    return result


def choose_pilot(items):
    required = ("simple", "transform", "style", "clipPath", "use")
    chosen, used = [], set()
    for feature in required:
        def order(item):
            path = item["source_path"].lower()
            if feature == "clipPath" and path.endswith(("pl_road_sign_b_7.svg", "pl_road_sign_b_8.svg")):
                return (0, path)
            return (1, path)
        for item in sorted(items, key=order):
            if item["sha256"] in used:
                continue
            found = features(item["root"])
            matches = not found.intersection({"transform", "style", "clipPath", "use", "dashed"}) if feature == "simple" else feature in found
            if matches:
                chosen.append(item)
                used.add(item["sha256"])
                break
    return chosen


def validate_vector_xml(path: Path):
    root = ET.parse(path).getroot()
    if local_name(root.tag) != "vector":
        raise ValueError("Converted XML root is not <vector>")
    required = ("width", "height", "viewportWidth", "viewportHeight")
    missing = [key for key in required if "{" + ANDROID_NS + "}" + key not in root.attrib]
    if missing:
        raise ValueError("Missing Android attributes: " + ", ".join(missing))
    if not any(local_name(node.tag) == "path" for node in root.iter()):
        raise ValueError("VectorDrawable contains no <path>")


def convert_one(item, vdt: str, output_dir: Path, source_copy_dir: Path):
    source = source_copy_dir / (item["resource_name"] + ".svg")
    output = output_dir / (item["resource_name"] + ".xml")
    source.write_bytes(item["data"])
    checked = subprocess.run([vdt, "check", str(source)], capture_output=True, text=True)
    if checked.returncode == 2:
        return "unsupported", (checked.stderr or checked.stdout).strip() or "Unsupported by vdt"
    if checked.returncode != 0:
        return "check_error", (checked.stderr or checked.stdout).strip() or "vdt check failed"
    converted = subprocess.run([vdt, "convert", str(source), "-o", str(output)],
                               capture_output=True, text=True)
    if converted.returncode != 0:
        return "convert_error", (converted.stderr or converted.stdout).strip() or "vdt convert failed"
    if not output.is_file():
        return "convert_error", "vdt did not create the XML output"
    try:
        validate_vector_xml(output)
    except (ET.ParseError, ValueError) as exc:
        output.unlink(missing_ok=True)
        return "invalid_output", str(exc)
    return "converted", (converted.stderr or converted.stdout).strip()


def write_reports(output_dir: Path, rows, summary):
    reports = output_dir / "reports"
    reports.mkdir(parents=True, exist_ok=True)
    fields = ("source_path", "sha256", "resource_name", "status", "diagnostic")
    with (reports / "conversion_report.csv").open("w", newline="", encoding="utf-8") as stream:
        writer = csv.DictWriter(stream, fieldnames=fields)
        writer.writeheader()
        for row in rows:
            writer.writerow({field: row.get(field, "") for field in fields})
    (reports / "conversion_summary.json").write_text(
        json.dumps(summary, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("--archive", required=True, type=Path)
    parser.add_argument("--vdt", required=True)
    parser.add_argument("--mode", choices=("pilot", "full"), default="pilot")
    parser.add_argument("--output-dir", required=True, type=Path)
    args = parser.parse_args()
    if not args.archive.is_file():
        parser.error("Source ZIP does not exist")
    if args.output_dir.exists():
        shutil.rmtree(args.output_dir)
    xml_dir = args.output_dir / "android_xml"
    source_dir = args.output_dir / "source_svg"
    xml_dir.mkdir(parents=True)
    source_dir.mkdir()

    with tempfile.TemporaryDirectory(prefix="road-sign-svg-") as temp:
        staging = Path(temp)
        unique, rows = safe_extract_unique(args.archive)
        selected = unique if args.mode == "full" else choose_pilot(unique)
        selected_hashes = {item["sha256"] for item in selected}
        for item in unique:
            if item["sha256"] not in selected_hashes:
                rows.append({"source_path": item["source_path"], "sha256": item["sha256"],
                             "resource_name": item["resource_name"],
                             "status": "not_selected_pilot", "diagnostic": ""})
        for item in selected:
            if args.mode == "pilot":
                (source_dir / (item["resource_name"] + ".svg")).write_bytes(item["data"])
            status, diagnostic = convert_one(item, args.vdt, xml_dir, staging)
            rows.append({"source_path": item["source_path"], "sha256": item["sha256"],
                         "resource_name": item["resource_name"], "status": status,
                         "diagnostic": diagnostic})

    counts = {}
    for row in rows:
        counts[row["status"]] = counts.get(row["status"], 0) + 1
    summary = {
        "mode": args.mode,
        "converter": "vdtoolkit v0.5.0",
        "unique_svg_count": len(unique),
        "selected_for_conversion": len(selected),
        "converted_count": counts.get("converted", 0),
        "unsupported_count": counts.get("unsupported", 0),
        "invalid_svg_count": counts.get("invalid_svg", 0),
        "duplicate_count": counts.get("duplicate", 0),
        "other_errors": sum(value for key, value in counts.items()
                            if key in {"check_error", "convert_error", "invalid_output"}),
        "counts_by_status": counts,
    }
    write_reports(args.output_dir, rows, summary)
    notes = [
        "Road-sign VectorDrawable conversion",
        "Mode: " + args.mode,
        "Converter: vdtoolkit v0.5.0",
        "Only files accepted by vdt check were converted; approximate conversion is disabled.",
        "See reports/conversion_report.csv and reports/conversion_summary.json.",
        "Successful conversion is not legal-artwork or reuse-rights approval.",
        json.dumps(summary, ensure_ascii=False, indent=2),
    ]
    (args.output_dir / "README.txt").write_text("\n\n".join(notes) + "\n", encoding="utf-8")
    print(json.dumps(summary, ensure_ascii=False, indent=2))
    return 0 if summary["other_errors"] == 0 else 1


if __name__ == "__main__":
    raise SystemExit(main())
