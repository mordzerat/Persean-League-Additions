"""Check the mod against a local Starsector installation without starting it. Needs Python 3.10+ and JDK 17.

    python -B tests/check_mod.py "/path/to/starsector-core"
"""
import argparse, csv, json, os, re, subprocess, tempfile
from zipfile import ZipFile
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
DATA = ROOT / "data"
SHIPS = {"pl_petard", "pl_gyrfalcon", "pl_peregrine", "pl_saker", "pl_sallyport", "pl_caracole", "pl_culverin", "pl_girandole", "pl_triumvirate", "pl_alcazar"}
COMMISSION_ONLY = {"pl_alcazar"}
# Tags that would hand a hull to another faction, a blueprint package or the mercenaries.
LEAKS = {"base_bp", "midline_bp", "lowtech_bp", "hightech_bp", "pirate_bp", "LP_bp", "LG_bp", "ind", "merc", "persean"}


def read(path):
    return json.loads(path.read_text(encoding="cp1252"))


def rows(path):
    with path.open(encoding="cp1252", errors="replace", newline="") as stream:
        table = list(csv.DictReader(stream))
    assert all(None not in r for r in table) or "starsector-core" in str(path), f"{path}: a row is too long"
    return {r["id"]: r for r in table if r.get("id")}


def static(core):
    hulls, weapons, mods = (rows(DATA / f) for f in ("hulls/ship_data.csv", "weapons/weapon_data.csv", "hullmods/hull_mods.csv"))
    game_weapons, game_mods, wings, systems = (rows(core / "data" / f) for f in
        ("weapons/weapon_data.csv", "hullmods/hull_mods.csv", "hulls/wing_data.csv", "shipsystems/ship_systems.csv"))
    for ours, theirs in ((hulls, rows(core / "data/hulls/ship_data.csv")), (weapons, game_weapons), (mods, game_mods)):
        assert not ours.keys() & theirs.keys(), "an ID is already used by the game"
    own_systems = rows(DATA / "shipsystems/ship_systems.csv")
    assert not own_systems.keys() & systems.keys(), "an ID is already used by the game"
    for sid in own_systems:
        spec = read(DATA / f"shipsystems/{sid}.system")
        assert spec["id"] == sid and all((ROOT / "src" / (spec[k].replace(".", "/") + ".java")).is_file() for k in ("statsScript", "aiScript")), sid
    systems.update(own_systems)
    have = lambda p: (ROOT / p).is_file() or (core / p).is_file()

    specs = {p.stem: read(p) for p in (DATA / "hulls").glob("*.ship")}
    assert specs.keys() == hulls.keys() and SHIPS <= hulls.keys()
    variants = {}
    for p in (DATA / "variants").rglob("*.variant"):
        v = variants[p.stem] = read(p)
        assert v["variantId"] == p.stem and p.parent.name == v["hullId"] in hulls, p.stem
    for hid, spec in specs.items():
        assert spec["hullId"] == hid and have(spec["spriteName"]), hid
        assert not hulls[hid]["system id"] or hulls[hid]["system id"] in systems, hid
        assert set(spec.get("builtInMods", [])) <= mods.keys() | game_mods.keys(), hid
        assert set(spec.get("builtInWeapons", {}).values()) <= weapons.keys() | game_weapons.keys(), hid
        tags = {t.strip() for t in hulls[hid]["tags"].split(",")}
        assert not tags & LEAKS, (hid, tags & LEAKS)
        if hid in SHIPS:
            assert sum(v["hullId"] == hid and v["goalVariant"] for v in variants.values()) == 3, hid
            assert {"rare_bp", "no_dealer"} <= tags and not tags & {"no_drop", "restricted", "no_bp_drop"}, hid
            assert hulls[hid]["tech/manufacturer"] == "Midline", hid
            assert ("no_sell" in tags) == (hid in COMMISSION_ONLY), hid
        else:
            assert "MODULE" in hulls[hid]["hints"], hid
    for vid, v in variants.items():
        slots = {s["id"]: s for s in specs[v["hullId"]]["weaponSlots"]}
        for group in v["weaponGroups"]:
            for slot, weapon in group["weapons"].items():
                assert slot in slots and weapon in weapons.keys() | game_weapons.keys(), (vid, slot, weapon)
        assert set(v["hullMods"]) <= game_mods.keys() and set(v.get("wings", [])) <= wings.keys(), vid
        for module in v.get("modules", []):
            for slot, other in module.items():
                assert slots[slot]["type"] == "STATION_MODULE" and other in variants, (vid, slot, other)
    for p in (DATA / "weapons").rglob("*.*"):
        if p.suffix in (".wpn", ".proj"):
            text = p.read_text(encoding="cp1252")
            for picture in re.findall(r'"(graphics/[^"]+\.png)"', text):
                assert have(picture), (p.name, picture)
                if '"numFrames"' in text and picture.endswith("_00.png"):
                    assert all(have(picture.replace("_00.png", f"_{n:02}.png")) for n in range(json.loads(text)["numFrames"])), (p.name, "a picture of the animation is missing")
            for script in re.findall(r'"(data\.scripts[\w.]+)"', text):
                assert (ROOT / "src" / (script.replace(".", "/") + ".java")).is_file(), (p.name, script)

    texts = {(r["id"], r["type"]): r["text1"] for r in rows(DATA / "strings/descriptions.csv").values()}
    wanted = {(h, "SHIP") for h in hulls} | {(s, "SHIP_SYSTEM") for s in own_systems} | {(w, "WEAPON") for w, r in weapons.items() if "SHOW_IN_CODEX" in r["hints"]}
    assert texts.keys() == wanted and len(set(texts.values())) == len(texts), "every entry needs its own description"

    faction, roles = (read(DATA / "world/factions" / f) for f in ("persean_league.faction", "default_ship_roles.json"))
    assert {p.name for p in (DATA / "world/factions").iterdir()} == {"persean_league.faction", "default_ship_roles.json"}
    assert set(faction["knownShips"]["hulls"]) == SHIPS, "the League flies every ship"
    used = {v for group in roles.values() for v in group}
    assert used == {v for v, d in variants.items() if d["hullId"] in SHIPS}
    league = (core / "data/world/factions/persean_league.faction").read_text(encoding="cp1252", errors="replace")
    assert re.search(r'"offersCommissions"\s*:\s*true', league)

    packages = [r for r in rows(core / "data/campaign/special_items.csv").values() if "package_bp" in r["tags"]]
    for r in packages:
        wanted = {t.strip() for t in (r["plugin params"] or "").split(",")} - {""}
        assert wanted and not any(wanted & {t.strip() for t in h["tags"].split(",")} for h in hulls.values()), r["id"]

    known = variants.keys() | {p.stem for p in (core / "data/variants").rglob("*.variant")}
    missions = [r[0] for r in csv.reader((DATA / "missions/mission_list.csv").open()) if r][1:]
    for m in missions:
        d = DATA / "missions" / m
        assert all((d / f).stat().st_size for f in ("descriptor.json", "icon.jpg", "mission_text.txt"))
        source = ROOT / "src/data/missions" / m / "MissionDefinition.java"
        fleet = re.findall(r'addToFleet\(FleetSide\.\w+, "(\w+)"', source.read_text(encoding="utf-8"))
        assert fleet and set(fleet) <= known, (m, set(fleet) - known)
    info = read(ROOT / "mod_info.json")
    assert info["gameVersion"] == "0.98.5a-RC10" and f"Download v{info['version']} (ZIP)" in (ROOT / "README.md").read_text(encoding="utf8")
    print(f"PASS {len(hulls)} hulls, {len(variants)} loadouts, {len(texts)} descriptions, {len(missions)} missions")
    a = hulls["pl_alcazar"]
    drops = {r["commodity"] for r in csv.DictReader((core / "data/campaign/procgen/drop_groups.csv").open(encoding="cp1252"))}
    pool = [d.split(":", 1)[1] for d in drops if d.startswith("item_ship_bp:{") and "rare_bp" in d]
    assert pool, "the game has no pool of individual ship blueprints"
    return [specs["pl_alcazar"]["hullSize"], a["fleet pts"], pool[0], *(f"{h}={hulls[h]['tags']}" for h in sorted(SHIPS))]


def scripts(core, bin, alcazar):
    with tempfile.TemporaryDirectory() as out:
        jar = ROOT / read(ROOT / "mod_info.json")["jars"][0]
        assert not any(DATA.rglob("*.java")), "Unexpected loose Java script"
        with ZipFile(jar) as archive:
            expected = {p.relative_to(ROOT / "src").with_suffix(".class").as_posix() for p in (ROOT / "src").rglob("*.java")}
            assert expected <= set(archive.namelist()), expected - set(archive.namelist())
        cp = os.pathsep.join(map(str, (jar, core / "*")))
        sources = sorted((ROOT / "tests").glob("*.java"))
        subprocess.run([bin + "javac", "--release", "17", "-encoding", "UTF-8", "-proc:none", "-cp", cp, "-d", out, *sources], check=True)
        java = [bin + "java", "-Djava.awt.headless=true", "-cp", out + os.pathsep + cp]
        subprocess.run([*java, "CampaignAccess", *alcazar], check=True)
        subprocess.run([*java, "WheelCheck"], check=True)
        subprocess.run([*java, "CheckJar", str(jar)], check=True)


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("core", type=Path, help="path to starsector-core")
    parser.add_argument("--jdk", type=Path, help="JDK folder, if java and javac are not on the path")
    args = parser.parse_args()
    scripts(args.core.resolve(), f"{args.jdk / 'bin'}/" if args.jdk else "", static(args.core.resolve()))
