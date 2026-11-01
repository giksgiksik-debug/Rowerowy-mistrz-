import hashlib
import sys
import tempfile
import unittest
import zipfile
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parents[1]))
import svg_to_vector_drawable as converter

SVG = b'''<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 10 10">
<path d="M0 0L10 10"/>
</svg>'''


class ConversionPreparationTests(unittest.TestCase):
    def setUp(self):
        self.temp = tempfile.TemporaryDirectory()
        self.root = Path(self.temp.name)

    def tearDown(self):
        self.temp.cleanup()

    def make_zip(self, members):
        archive = self.root / "source.zip"
        with zipfile.ZipFile(archive, "w") as zf:
            for name, data in members:
                zf.writestr(name, data)
        return archive

    def test_rejects_zip_path_traversal(self):
        archive_path = self.make_zip([("../outside.svg", SVG)])
        with zipfile.ZipFile(archive_path) as archive:
            with self.assertRaisesRegex(ValueError, "Unsafe ZIP path"):
                list(converter.safe_archive_members(archive))

    def test_deduplicates_identical_svg_bytes(self):
        archive_path = self.make_zip([
            ("warning/a-1.svg", SVG),
            ("warning/a-1-copy.svg", SVG),
        ])
        unique, rows = converter.safe_extract_unique(archive_path)
        self.assertEqual(len(unique), 1)
        self.assertEqual(rows[0]["status"], "duplicate")
        self.assertEqual(unique[0]["sha256"], hashlib.sha256(SVG).hexdigest())

    def test_resource_names_are_android_safe(self):
        name = converter.make_resource_name("ZNAKI DODATKOWE", "T-31 Żółć", "abcdef012345")
        self.assertRegex(name, r"^[a-z][a-z0-9_]*$")
        self.assertNotIn("-", name)
        self.assertNotIn(" ", name)

    def test_pilot_selects_five_distinct_feature_classes(self):
        cases = [
            ("a/simple.svg", SVG),
            ("b/transform.svg", b'<svg xmlns="http://www.w3.org/2000/svg"><g transform="translate(1 1)"><path d="M0 0"/></g></svg>'),
            ("c/style.svg", b'<svg xmlns="http://www.w3.org/2000/svg"><path style="fill:#fff" d="M0 0"/></svg>'),
            ("d/clip.svg", b'<svg xmlns="http://www.w3.org/2000/svg"><defs><clipPath id="c"><path d="M0 0"/></clipPath></defs></svg>'),
            ("e/use.svg", b'<svg xmlns="http://www.w3.org/2000/svg"><defs><path id="p" d="M0 0"/></defs><use href="#p"/></svg>'),
        ]
        archive_path = self.make_zip(cases)
        unique, _ = converter.safe_extract_unique(archive_path)
        selected = converter.choose_pilot(unique)
        self.assertEqual(len(selected), 5)
        feature_sets = [converter.features(item["root"]) for item in selected]
        self.assertTrue(any(not f.intersection({"transform", "style", "clipPath", "use", "dashed"}) for f in feature_sets))
        for feature in ("transform", "style", "clipPath", "use"):
            self.assertTrue(any(feature in f for f in feature_sets), feature)

    def test_rejects_non_vector_xml(self):
        bad = self.root / "bad.xml"
        bad.write_text("<svg/>", encoding="utf-8")
        with self.assertRaisesRegex(ValueError, "root is not"):
            converter.validate_vector_xml(bad)

    def make_fake_vdt(self, body):
        fake = self.root / "fake-vdt"
        fake.write_text("#!/usr/bin/env python3\n" + body, encoding="utf-8")
        fake.chmod(0o755)
        return fake

    def test_converts_only_after_check_and_validates_android_vector(self):
        fake = self.make_fake_vdt('''import pathlib, sys
args = sys.argv[1:]
if args[0] == "check":
    raise SystemExit(0)
if args[0] == "convert":
    out = pathlib.Path(args[args.index("-o") + 1])
    out.write_text('<vector xmlns:android="http://schemas.android.com/apk/res/android" android:width="24dp" android:height="24dp" android:viewportWidth="10" android:viewportHeight="10"><path android:pathData="M0,0 L10,10"/></vector>')
    raise SystemExit(0)
''')
        item = {"resource_name": "road_sign_test", "data": SVG}
        output = self.root / "xml"
        sources = self.root / "sources"
        output.mkdir()
        sources.mkdir()
        status, _ = converter.convert_one(item, str(fake), output, sources)
        self.assertEqual(status, "converted")
        self.assertTrue((output / "road_sign_test.xml").is_file())

    def test_reports_unsupported_without_creating_xml(self):
        fake = self.make_fake_vdt('''import sys
if sys.argv[1] == "check":
    raise SystemExit(2)
raise SystemExit(99)
''')
        item = {"resource_name": "road_sign_unsupported", "data": b"<svg/>"}
        output = self.root / "xml"
        sources = self.root / "sources"
        output.mkdir()
        sources.mkdir()
        status, diagnostic = converter.convert_one(item, str(fake), output, sources)
        self.assertEqual(status, "unsupported")
        self.assertTrue(diagnostic)
        self.assertFalse((output / "road_sign_unsupported.xml").exists())


if __name__ == "__main__":
    unittest.main()
