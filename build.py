"""Build and verify the compiled Persean League Additions install ZIP."""

import argparse
import hashlib
import json
import sys
from pathlib import Path
import subprocess
from tempfile import TemporaryDirectory
from zipfile import ZIP_DEFLATED, ZipFile, ZipInfo

ROOT = Path(__file__).resolve().parent
FOLDER = "Persean League Additions"


def write_archive(target, base, files, prefix=""):
    """Use stable entry order, permissions and timestamps."""
    target.parent.mkdir(exist_ok=True)
    with ZipFile(target, "w") as archive:
        for path in sorted(files, key=lambda p: p.relative_to(base).as_posix()):
            entry = ZipInfo(prefix + path.relative_to(base).as_posix())
            entry.create_system = 3
            entry.external_attr = 0o100644 << 16
            archive.writestr(entry, path.read_bytes(), compress_type=ZIP_DEFLATED)


def build(core):
    info = json.loads((ROOT / "mod_info.json").read_text(encoding="utf-8"))
    jar_name, = info["jars"]
    jar = ROOT / jar_name
    if any((ROOT / "data").rglob("*.java")):
        raise SystemExit("Move runtime Java sources from data/ to src/data/ first.")
    with TemporaryDirectory() as temp:
        classes = Path(temp)
        sources = sorted((ROOT / "src").rglob("*.java"))
        subprocess.run(["javac", "--release", "17", "-proc:none", "-encoding", "UTF-8",
                        "-cp", core / "*", "-d", classes,
                        *sources], check=True)
        expected = {p.relative_to(ROOT / "src").with_suffix(".class") for p in sources}
        expected.add(Path(info["modPlugin"].replace(".", "/") + ".class"))
        for source in expected:
            if not (classes / source).is_file():
                raise SystemExit(f"Missing compiled class {source}")
        write_archive(jar, classes, classes.rglob("*.class"))
    subprocess.run([sys.executable, "-B", ROOT / "tests/check_mod.py", core], check=True)

    files = [jar, ROOT / "mod_info.json", ROOT / "build.py", ROOT / "LICENSE", *ROOT.glob("*.md")]
    for name in ("data", "graphics", "docs", "src", "tests"):
        files.extend(p for p in (ROOT / name).rglob("*") if p.is_file() and "__pycache__" not in p.parts and p.suffix != ".class")
    output = ROOT / "release" / f"Persean-League-Additions-{info['version']}.zip"
    write_archive(output, ROOT, files, FOLDER + "/")
    with ZipFile(output) as archive:
        if archive.testzip() or archive.read(f"{FOLDER}/{jar_name}") != jar.read_bytes():
            raise SystemExit("Install ZIP verification failed.")
    digest = hashlib.sha256(output.read_bytes()).hexdigest()
    output.with_suffix(".zip.sha256").write_text(f"{digest}  {output.name}\n", encoding="ascii", newline="\n")
    print(f"{digest}  {output.name}")


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("core", type=Path, help="Game directory containing starfarer.api.jar")
    build(parser.parse_args().core.resolve())
