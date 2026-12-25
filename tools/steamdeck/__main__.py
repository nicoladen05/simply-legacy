#!/usr/bin/env python3
"""Installs or updates Simply Legacy on a Steam Deck and adds it to Steam.

Usage: python3 simply-legacy-steamdeck.pyz [--pack FILE.mrpack] [--yes]

Run it in Desktop Mode. It only needs the Python that comes with SteamOS, and no root password.
Running it again updates the pack and keeps worlds and changed settings.
"""
import argparse
import hashlib
import json
import os
import shutil
import struct
import subprocess
import sys
import tempfile
import time
import urllib.request
import zipfile
import zlib
from concurrent.futures import ThreadPoolExecutor
from pathlib import Path, PurePosixPath

PACK_URL = "https://github.com/nicoladen05/simply-legacy/releases/latest/download/Simply-Legacy.mrpack"
NAME = "Simply Legacy"
INSTANCE = "simply-legacy"
PRISM = "org.prismlauncher.PrismLauncher"
MANIFEST = "simply-legacy-installer.json"
DEFAULTS = "config/modpack_defaults/"
STEAM_ID_BASE = 76561197960265728
HOME = Path.home()


def say(text):
    print(f"\n==> {text}", flush=True)


def confirm(question, assume_yes):
    if assume_yes:
        return True
    try:
        return input(f"{question} [Y/n] ").strip().lower() in ("", "y", "yes")
    except EOFError:
        return False


# --- Files -------------------------------------------------------------------------------------

def sha512(path):
    digest = hashlib.sha512()
    with open(path, "rb") as file:
        while chunk := file.read(1 << 20):
            digest.update(chunk)
    return digest.hexdigest()


def write_atomic(path, data):
    path.parent.mkdir(parents=True, exist_ok=True)
    partial = path.with_name(path.name + ".part")
    partial.write_bytes(data)
    os.replace(partial, path)


def download(urls, path, expected=None):
    path.parent.mkdir(parents=True, exist_ok=True)
    partial = path.with_name(path.name + ".part")
    last = None
    for attempt in range(4):
        url = urls[attempt % len(urls)]
        try:
            request = urllib.request.Request(url, headers={"User-Agent": "modpack-installer"})
            with urllib.request.urlopen(request, timeout=60) as response, open(partial, "wb") as file:
                shutil.copyfileobj(response, file, 1 << 20)
            if expected and sha512(partial) != expected:
                raise OSError("checksum mismatch")
            os.replace(partial, path)
            return
        except OSError as error:
            last = error
            time.sleep(2 ** attempt)
    partial.unlink(missing_ok=True)
    raise SystemExit(f"Could not download {urls[0]}: {last}")


def checked(name):
    """The pack names paths relative to the game folder; refuse any that would leave it."""
    path = PurePosixPath(name)
    if path.is_absolute() or ".." in path.parts or not path.parts:
        raise SystemExit(f"The pack contains an unsafe path: {name}")
    return str(path)


# --- Prism Launcher ----------------------------------------------------------------------------

def flatpak(*arguments, **options):
    return subprocess.run(["flatpak", *arguments], **options)


def install_prism():
    if flatpak("info", PRISM, stdout=subprocess.DEVNULL, stderr=subprocess.DEVNULL).returncode == 0:
        return
    say("Installing Prism Launcher")
    flatpak("remote-add", "--user", "--if-not-exists", "flathub",
            "https://dl.flathub.org/repo/flathub.flatpakrepo", check=True)
    flatpak("install", "--user", "--noninteractive", "flathub", PRISM, check=True)


def prism_running():
    result = flatpak("ps", "--columns=application", stdout=subprocess.PIPE, text=True)
    return PRISM in result.stdout.split()


def instances_folder():
    data = HOME / ".var/app" / PRISM / "data/PrismLauncher"
    config = data / "prismlauncher.cfg"
    if config.exists():
        for line in config.read_text(encoding="utf-8", errors="replace").splitlines():
            if line.startswith("InstanceDir="):
                return data / line.partition("=")[2].strip().strip('"')
    return data / "instances"


# --- The pack ----------------------------------------------------------------------------------

def refresh_rate():
    """Galileo is the Steam Deck OLED (90 Hz). The LCD model, Jupiter, runs at 60 Hz."""
    try:
        product = Path("/sys/class/dmi/id/product_name").read_text().strip()
    except OSError:
        product = ""
    return 90 if product == "Galileo" else 60


def deck_defaults(name, data, fps):
    """Changes the pack's default settings, which Config Manager copies on the first launch."""
    if name == DEFAULTS + "config/legacy/client_options.json":
        options = json.loads(data)
        options["controlType"] = "legacy:steam_deck"  # title logo and button hints
        return json.dumps(options, separators=(",", ":")).encode()
    if name == DEFAULTS + "options.txt":
        changes = {"maxFps": fps, "overrideWidth": 1280, "overrideHeight": 800, "exclusiveFullscreen": "false"}
        lines = [line for line in data.decode().splitlines() if line.partition(":")[0] not in changes]
        return "\n".join([*lines, *(f"{key}:{value}" for key, value in changes.items()), ""]).encode()
    return data


def install_pack(pack, instance, fps):
    game = instance / "minecraft"
    manifest_path = instance / MANIFEST
    if instance.exists() and not manifest_path.exists():
        raise SystemExit(f"{instance} exists but wasn't made by this installer. Rename or remove it first.")
    previous = json.loads(manifest_path.read_text())["files"] if manifest_path.exists() else {}
    if not manifest_path.exists():
        write_atomic(manifest_path, b'{"files": {}}')

    with zipfile.ZipFile(pack) as archive:
        index = json.loads(archive.read("modrinth.index.json"))
        files = {checked(f["path"]): f for f in index["files"]
                 if f.get("env", {}).get("client") != "unsupported"}
        installed = {name: f["hashes"]["sha512"] for name, f in files.items()}

        def fetch(item):
            name, file = item
            path = game / name
            if not path.exists() or sha512(path) != installed[name]:
                download(file["downloads"], path, installed[name])

        say(f"Downloading {len(files)} mods and resource packs (about 1.3 GB the first time)")
        with ThreadPoolExecutor(6) as pool:
            for count, _ in enumerate(pool.map(fetch, files.items()), 1):
                print(f"\r    {count}/{len(files)}", end="", flush=True)
        print()

        say("Installing the pack files")
        for root in ("overrides/", "client-overrides/"):
            for entry in archive.infolist():
                if entry.is_dir() or not entry.filename.startswith(root):
                    continue
                name = checked(entry.filename[len(root):])
                data = deck_defaults(name, archive.read(entry), fps)
                path = game / name
                installed[name] = hashlib.sha512(data).hexdigest()
                # Keep a setting the player (or the game) changed since the last install.
                own_setting = name.startswith("config/") and not name.startswith(DEFAULTS)
                if own_setting and path.exists() and sha512(path) != previous.get(name):
                    continue
                write_atomic(path, data)

    # Old versions of mods must go, or the game would load both.
    for name in previous.keys() - installed.keys():
        path = game / checked(name)
        if name.startswith(("mods/", "resourcepacks/")) or (path.is_file() and sha512(path) == previous[name]):
            path.unlink(missing_ok=True)

    versions = index["dependencies"]
    components = {"formatVersion": 1, "components": [
        {"uid": "net.minecraft", "version": versions["minecraft"], "important": True},
        {"uid": "net.fabricmc.fabric-loader", "version": versions["fabric-loader"]}]}
    write_atomic(instance / "mmc-pack.json", json.dumps(components, indent=4).encode())
    if not (instance / "instance.cfg").exists():
        write_atomic(instance / "instance.cfg",
                     f"[General]\nConfigVersion=1.2\nInstanceType=OneSix\nname={NAME}\n".encode())
    write_atomic(manifest_path, json.dumps({"version": index["versionId"], "files": installed}).encode())


# --- Steam -------------------------------------------------------------------------------------

def vdf_read(data, offset=0):
    """Reads one map of Steam's binary VDF format. Keeps each value's type so it's written back unchanged."""
    def text(start):
        end = data.index(0, start)
        return data[start:end], end + 1

    entries = []
    while True:
        kind = data[offset]
        offset += 1
        if kind == 8:
            return entries, offset
        key, offset = text(offset)
        if kind == 0:
            value, offset = vdf_read(data, offset)
        elif kind == 1:
            value, offset = text(offset)
        elif kind in (2, 7):
            size = 4 if kind == 2 else 8
            value, offset = data[offset:offset + size], offset + size
            if len(value) != size:
                raise ValueError("truncated value")
        else:
            raise ValueError(f"unknown value type {kind}")
        entries.append([kind, key, value])


def vdf_write(entries):
    out = b""
    for kind, key, value in entries:
        out += bytes([kind]) + key + b"\0"
        out += vdf_write(value) if kind == 0 else value + b"\0" if kind == 1 else value
    return out + b"\x08"


def add_shortcut(data, fields):
    """Adds the shortcut or updates the existing one. Returns the new file and the shortcut's app ID."""
    if data:
        root, end = vdf_read(data)
        if data[end:].strip(b"\x08\0") or not root or root[0][1].lower() != b"shortcuts":
            raise ValueError("unexpected layout")
    else:
        root = [[0, b"shortcuts", []]]
    shortcuts = root[0][2]

    def get(entry, key):
        return next((value for _, name, value in entry[2] if name.lower() == key.lower()), None)

    def is_ours(entry):
        return f"--launch {INSTANCE}".encode() in (get(entry, b"LaunchOptions") or b"")

    shortcut = next((s for s in shortcuts if is_ours(s)), None)
    if shortcut is None:
        app_id = struct.pack("<I", zlib.crc32((INSTANCE + NAME).encode()) | 0x80000000)
        number = max((int(s[1]) for s in shortcuts), default=-1) + 1
        shortcut = [0, str(number).encode(), [
            [2, b"appid", app_id], [1, b"AppName", NAME.encode()],
            [2, b"IsHidden", bytes(4)], [2, b"AllowDesktopConfig", struct.pack("<I", 1)],
            [2, b"AllowOverlay", struct.pack("<I", 1)], [2, b"OpenVR", bytes(4)],
            [2, b"LastPlayTime", bytes(4)], [0, b"tags", []]]]
        shortcuts.append(shortcut)
    for key, value in fields.items():
        existing = next((e for e in shortcut[2] if e[1].lower() == key.lower().encode()), None)
        if existing:
            existing[2] = value.encode()
        else:
            shortcut[2].insert(2, [1, key.encode(), value.encode()])
    return vdf_write(root), struct.unpack("<I", get(shortcut, b"appid"))[0]


def steam_folder():
    for path in (HOME / ".local/share/Steam", HOME / ".steam/steam"):
        if (path / "userdata").is_dir():
            return path
    raise SystemExit("Steam wasn't found. Start Steam and sign in once, then run this again.")


def steam_user(steam):
    """The userdata folder of the account that signed in last."""
    users = {p.name: p for p in (steam / "userdata").iterdir() if p.name.isdigit() and p.name != "0"}
    logins = steam / "config/loginusers.vdf"
    if logins.exists():
        current = None
        for line in logins.read_text(encoding="utf-8", errors="replace").splitlines():
            parts = [part for part in line.split('"')[1::2]]
            if len(parts) == 1 and parts[0].isdigit():
                current = str(int(parts[0]) - STEAM_ID_BASE)
            elif len(parts) == 2 and parts[0].lower() == "mostrecent" and parts[1] == "1" and current in users:
                return users[current]
    if len(users) == 1:
        return next(iter(users.values()))
    raise SystemExit("Couldn't tell which Steam account to use. Sign in to Steam, then run this again.")


def steam_running():
    return subprocess.run(["pgrep", "-x", "steam"], stdout=subprocess.DEVNULL).returncode == 0


def art(name):
    # Works both from the folder and from the packed .pyz.
    return __loader__.get_data(os.path.join(os.path.dirname(__file__), "art", name))


def add_to_steam(assume_yes):
    config = steam_user(steam_folder()) / "config"
    was_running = steam_running()
    if was_running:
        if not confirm("Steam has to restart to add the game. Close any running games first. Restart it now?",
                       assume_yes):
            raise SystemExit("The pack is installed, but it isn't in Steam yet. Run this again to add it.")
        say("Closing Steam")
        subprocess.run(["steam", "-shutdown"], stdout=subprocess.DEVNULL, stderr=subprocess.DEVNULL)
        for _ in range(60):
            if not steam_running():
                break
            time.sleep(1)
        else:
            raise SystemExit("Steam didn't close. Exit it yourself, then run this again.")

    try:
        say("Adding the game to Steam")
        path = config / "shortcuts.vdf"
        data = path.read_bytes() if path.exists() else b""
        grid = config / "grid"
        icon = grid / "simply-legacy-icon.png"
        try:
            updated, app_id = add_shortcut(data, {
                "Exe": '"/usr/bin/flatpak"',
                "StartDir": f'"{HOME}"',
                "icon": str(icon),
                "LaunchOptions": f"run {PRISM} --launch {INSTANCE}"})
        except (ValueError, IndexError, TypeError, struct.error) as error:
            raise SystemExit(f"Couldn't read {path} ({error}). It was left unchanged.")
        if data:
            write_atomic(path.with_name("shortcuts.vdf.simply-legacy-backup"), data)
        write_atomic(path, updated)
        write_atomic(icon, art("icon.png"))
        for source, target in (("cover.jpg", f"{app_id}p.jpg"), ("banner.jpg", f"{app_id}.jpg"),
                               ("hero.jpg", f"{app_id}_hero.jpg"), ("logo.png", f"{app_id}_logo.png")):
            write_atomic(grid / target, art(source))
    finally:
        if was_running:
            subprocess.Popen(["steam", "-silent"], stdout=subprocess.DEVNULL, stderr=subprocess.DEVNULL,
                             start_new_session=True)


def main():
    parser = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    parser.add_argument("--pack", type=Path, help="install this .mrpack instead of the latest release")
    parser.add_argument("--yes", action="store_true", help="don't ask before restarting Steam")
    options = parser.parse_args()

    if os.geteuid() == 0:
        raise SystemExit("Run this as your normal user, without sudo.")
    if not shutil.which("flatpak"):
        raise SystemExit("Flatpak wasn't found. This installer is for SteamOS.")
    if "gamescope" in os.environ.get("XDG_CURRENT_DESKTOP", "").lower():
        raise SystemExit("Switch to Desktop Mode first.")
    steam_user(steam_folder())  # fail before the long download

    install_prism()
    if prism_running():
        raise SystemExit("Close Minecraft and Prism Launcher first, then run this again.")
    fps = refresh_rate()
    with tempfile.TemporaryDirectory() as temporary:
        pack = options.pack
        if not pack:
            say("Downloading the pack")
            pack = Path(temporary) / "pack.mrpack"
            download([PACK_URL], pack)
        install_pack(pack, instances_folder() / INSTANCE, fps)
    add_to_steam(options.yes)

    say(f"Done. {NAME} is in your Steam library, under Non-Steam. Frame rate limit: {fps}.")
    if not (instances_folder().parent / "accounts.json").exists():
        print("    Prism Launcher opens now. Finish its setup and sign in with your Microsoft account,\n"
              "    then close it. You only need to do this once.")
        subprocess.Popen(["flatpak", "run", PRISM], stdout=subprocess.DEVNULL, stderr=subprocess.DEVNULL,
                         start_new_session=True)


if __name__ == "__main__":
    main()
