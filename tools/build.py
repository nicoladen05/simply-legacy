#!/usr/bin/env python3
"""Builds the ported mods in mods/ and packs everything into a .mrpack.

Usage: tools/build.py [--mods-only] [mod...]
       tools/build.py --server-legacy4j

Needs Python 3.9+ and a JDK 25 (JAVA_HOME or on the PATH). Downloads go to .cache/, results to build/.
"""
import argparse
import hashlib
import json
import os
import shutil
import subprocess
import sys
import urllib.request
import zipfile
from concurrent.futures import ThreadPoolExecutor
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
CACHE = ROOT / ".cache"
BUILD = ROOT / "build"
PACK = ROOT / "pack"
MANIFEST = "https://piston-meta.mojang.com/mc/game/version_manifest_v2.json"
FABRIC_META = "https://meta.fabricmc.net/v2/versions/loader"


def fetch(url):
    request = urllib.request.Request(url, headers={"User-Agent": "modpack-build-script"})
    with urllib.request.urlopen(request, timeout=120) as response:
        return response.read()


def download(url, path, algorithm=None, expected=None):
    def valid(data):
        return not expected or hashlib.new(algorithm, data).hexdigest() == expected

    if path.exists() and valid(path.read_bytes()):
        return path
    for attempt in range(4):
        try:
            data = fetch(url)
            if not valid(data):
                raise IOError(f"hash mismatch for {url}")
            path.parent.mkdir(parents=True, exist_ok=True)
            path.write_bytes(data)
            return path
        except OSError as error:
            last = error
    raise SystemExit(f"Could not download {url}: {last}")


def java(tool):
    home = os.environ.get("JAVA_HOME")
    return str(Path(home) / "bin" / tool) if home else tool


def run(*command):
    env = {k: v for k, v in os.environ.items() if k not in ("JAVA_TOOL_OPTIONS", "_JAVA_OPTIONS")}
    if subprocess.run([str(c) for c in command], env=env).returncode:
        raise SystemExit(f"{Path(str(command[0])).name} failed")


def minecraft(version, loader):
    """Returns the client jar and the libraries of the game and the loader."""
    versions = json.loads(fetch(MANIFEST))["versions"]
    entry = next(v for v in versions if v["id"] == version)
    meta = json.loads(download(entry["url"], CACHE / f"{version}.json", "sha1", entry["sha1"]).read_text())
    client = meta["downloads"]["client"]
    jobs = [(client["url"], CACHE / f"minecraft-{version}.jar", "sha1", client["sha1"])]
    for library in meta["libraries"]:
        artifact = library.get("downloads", {}).get("artifact")
        if artifact and "natives" not in artifact["path"]:
            jobs.append((artifact["url"], CACHE / "libraries" / artifact["path"], "sha1", artifact["sha1"]))
    profile = json.loads(fetch(f"{FABRIC_META}/{version}/{loader}/profile/json"))
    for library in profile["libraries"]:
        group, name, number = library["name"].split(":")[:3]
        path = f"{group.replace('.', '/')}/{name}/{number}/{name}-{number}.jar"
        jobs.append((library["url"] + path, CACHE / "libraries" / path))
    with ThreadPoolExecutor(8) as pool:
        files = list(pool.map(lambda job: download(*job), jobs))
    return files[0], files[1:]


def nested(jar, target):
    """Extracts jars bundled in a mod, since javac can't look into them."""
    found = []
    with zipfile.ZipFile(jar) as archive:
        for name in archive.namelist():
            if name.startswith("META-INF/jars/") and name.endswith(".jar"):
                path = target / Path(name).name
                if not path.exists():
                    path.parent.mkdir(parents=True, exist_ok=True)
                    path.write_bytes(archive.read(name))
                found += [path, *nested(path, target)]
    return found


def wideners(jars):
    """Extracts access wideners, which the loader applies for every installed mod."""
    found = []
    for jar in jars:
        with zipfile.ZipFile(jar) as archive:
            if "fabric.mod.json" not in archive.namelist():
                continue
            name = json.loads(archive.read("fabric.mod.json"), strict=False).get("accessWidener")
            if name and name in archive.namelist():
                path = CACHE / "wideners" / f"{jar.stem}.accesswidener"
                path.parent.mkdir(parents=True, exist_ok=True)
                path.write_bytes(archive.read(name))
                found.append(path)
    return found


def zip_tree(target, *trees):
    target.parent.mkdir(parents=True, exist_ok=True)
    with zipfile.ZipFile(target, "w", zipfile.ZIP_DEFLATED) as archive:
        for base, prefix in trees:
            for path in sorted(p for p in base.rglob("*") if p.is_file()):
                # fixed timestamps keep the output reproducible
                info = zipfile.ZipInfo(prefix + path.relative_to(base).as_posix(), (1980, 1, 1, 0, 0, 0))
                info.compress_type = zipfile.ZIP_DEFLATED
                archive.writestr(info, path.read_bytes())


def build_mods(index, selected):
    """Builds the mods and returns the jars that belong in the pack, so without the mods that are only for servers."""
    dependencies = index["dependencies"]
    game, libraries = minecraft(dependencies["minecraft"], dependencies["fabric-loader"])
    with ThreadPoolExecutor(8) as pool:
        mods = list(pool.map(lambda f: download(f["downloads"][0], CACHE / f["path"], "sha512", f["hashes"]["sha512"]),
                             (f for f in index["files"] if f["path"].endswith(".jar"))))
    for mod in list(mods):
        mods += nested(mod, CACHE / "nested")

    sources = sorted(p for p in (ROOT / "mods").iterdir() if p.is_dir())
    own = [w for source in sources for w in (source / "resources").glob("*.accesswidener")]
    rules = [*wideners(mods), *own]
    digest = hashlib.sha256(b"".join(r.read_bytes() for r in rules)).hexdigest()[:16]
    widened = CACHE / f"minecraft-widened-{digest}.jar"
    classpath = os.pathsep.join(map(str, libraries))
    if not widened.exists():
        partial = widened.with_suffix(f".{os.getpid()}.tmp")
        run(java("java"), "-cp", classpath, ROOT / "tools" / "ApplyAccessWidener.java", game, partial, *rules)
        partial.replace(widened)
    classpath = os.pathsep.join(map(str, [widened, *mods, *libraries]))

    jars = []
    for source in sources:
        if selected and source.name not in selected:
            continue
        info = json.loads((source / "resources" / "fabric.mod.json").read_text())
        jar = BUILD / "mods" / f"{source.name}-{info['version']}.jar"
        classes = BUILD / "classes" / source.name
        shutil.rmtree(classes, ignore_errors=True)
        classes.mkdir(parents=True)
        bundled = sorted((source / "resources" / "META-INF" / "jars").glob("*.jar"))
        files = sorted((source / "java").rglob("*.java")) if (source / "java").exists() else []
        if files:
            arguments = BUILD / "classes" / f"{source.name}.args"
            arguments.write_text("\n".join(f'"{f.as_posix()}"' for f in files))
            run(java("javac"), "-proc:none", "-nowarn", "-g", "-Xlint:none", "-Xmaxerrs", "400", "--release", "25", "-encoding", "UTF-8",
                "-cp", os.pathsep.join([classpath, *map(str, bundled)]), "-d", classes, f"@{arguments}")
        for old in (BUILD / "mods").glob(f"{source.name}-*.jar"):
            old.unlink()
        zip_tree(jar, (classes, ""), (source / "resources", ""))
        print(f"built {jar.relative_to(ROOT)}")
        if info.get("environment") != "server":
            jars.append(jar)
    return jars


def build_server_legacy4j(index):
    """Patches Legacy4J to start next to Carpet. Its license doesn't allow sharing the result."""
    dependencies = index["dependencies"]
    _, libraries = minecraft(dependencies["minecraft"], dependencies["fabric-loader"])
    entry = next(f for f in index["files"] if f["path"].startswith("mods/Legacy4J-"))
    original = download(entry["downloads"][0], CACHE / entry["path"], "sha512", entry["hashes"]["sha512"])
    target = BUILD / "server" / original.name
    target.parent.mkdir(parents=True, exist_ok=True)
    run(java("java"), "-cp", os.pathsep.join(map(str, libraries)), ROOT / "tools" / "PatchLegacy4J.java", original, target)
    print(f"built {target.relative_to(ROOT)}")


def main():
    parser = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    parser.add_argument("mods", nargs="*", help="only build these mods (implies --mods-only)")
    parser.add_argument("--mods-only", action="store_true", help="don't create the .mrpack")
    parser.add_argument("--server-legacy4j", action="store_true", help="only build Legacy4J for a server that runs Carpet")
    options = parser.parse_args()

    index = json.loads((PACK / "modrinth.index.json").read_text())
    if options.server_legacy4j:
        build_server_legacy4j(index)
        return
    jars = build_mods(index, options.mods)
    if options.mods or options.mods_only:
        return
    staging = BUILD / "pack"
    shutil.rmtree(staging, ignore_errors=True)
    shutil.copytree(PACK, staging)
    (staging / "overrides" / "mods").mkdir(parents=True, exist_ok=True)
    for jar in jars:
        shutil.copy(jar, staging / "overrides" / "mods")
    target = BUILD / f"{index['name'].replace(' ', '-')}-{index['versionId']}.mrpack"
    zip_tree(target, (staging, ""))
    print(f"built {target.relative_to(ROOT)}")


if __name__ == "__main__":
    sys.exit(main())
