"""Matje bazë dhe profilizim JFR i ndarë, për Hapin 7.1.
Përdor vetëm bibliotekën standarde Python dhe JDK-në (java, jfr).
"""
import argparse
import collections
import csv
import hashlib
import json
import math
import os
import platform
from pathlib import Path
import shutil
import subprocess
import time

from gjenero_dataset import MADHESITE, gjenero

ROOT = Path(__file__).resolve().parents[1]
PREFIX = ("algoritme.", "graf.", "model.", "MatjeShkallezueshmerie.")
VARIANTET = ("rruge", "integruar", "integruar_grupuar")


def emri_metodes(frame):
    method = frame.get("method") or {}
    cls = (method.get("type") or {}).get("name", "").replace("/", ".")
    name = method.get("name", "")
    # Emrat e klasave Lambda mund të përmbajnë adresa specifike të JVM-së.
    if not cls or not name or "$$Lambda" in cls:
        return None
    result = f"{cls}.{name}"
    return result if result.startswith(PREFIX) else None


def analizo_kampionet(events):
    """Vetëm jdk.ExecutionSample të thread-it main. Një kampion, një atribues
    më i afërt; numërimi përfshirës nuk përsërit rekursionin brenda kampionit.
    """
    main = pa_kornize = 0
    afer, perfshire = collections.Counter(), collections.Counter()
    for event in events:
        if event.get("type") != "jdk.ExecutionSample":
            continue
        values = event.get("values") or {}
        if (values.get("sampledThread") or {}).get("javaName") != "main":
            continue
        main += 1
        frames = (values.get("stackTrace") or {}).get("frames") or []
        names = [name for f in frames if (name := emri_metodes(f))]
        if not names:
            pa_kornize += 1
            continue
        afer[names[0]] += 1
        perfshire.update(set(names))
    return main, pa_kornize, afer, perfshire


def status_procesi(kodi, timeout, log):
    if timeout:
        return "TIMEOUT"
    if "OutOfMemoryError" in log:
        return "MEMORY_LIMIT"
    if kodi == 0 and any(line.startswith("METRIKA|") for line in log.splitlines()):
        return "OK"
    return "ERROR"


def csv_shkruaj(path, fusha, rows):
    with path.open("w", encoding="utf-8", newline="") as f:
        writer = csv.DictWriter(f, fieldnames=fusha)
        writer.writeheader()
        writer.writerows(rows)


def fingerprint():
    h = hashlib.sha256()
    for p in sorted((ROOT / "src").rglob("*.java")):
        h.update(p.relative_to(ROOT).as_posix().encode())
        h.update(b"\0")
        h.update(p.read_bytes())
        h.update(b"\0")
    return h.hexdigest()


def jdk_tools(need_jfr):
    java = shutil.which("java")
    if not java:
        raise ValueError("java nuk u gjet në PATH")
    # Gjej JDK-në reale edhe kur java është një alias/shim në Windows.
    p = subprocess.run([java, "-XshowSettings:properties", "-version"],
                       capture_output=True, text=True, errors="replace", check=True, timeout=15)
    home = next((line.split("=", 1)[1].strip() for line in p.stderr.splitlines()
                 if line.strip().startswith("java.home =")), None)
    if not home:
        raise ValueError("java.home nuk u identifikua")
    suffix = ".exe" if os.name == "nt" else ""
    java = str(Path(home) / "bin" / ("java" + suffix))
    jfr = Path(home) / "bin" / ("jfr" + suffix)
    if need_jfr and not jfr.is_file():
        raise ValueError("JFR mungon në JDK-në aktive; duhet JDK 21 ose më i ri")
    version = subprocess.run([java, "-version"], capture_output=True, text=True,
                             errors="replace", check=True, timeout=15)
    return java, str(jfr), version.stderr.strip()


def argumentet_worker(a, dataset, csv_path):
    return [a.varianti, str(dataset), str(a.kufiri), str(a.heap), str(a.ore),
            str(a.buxheti), str(a.kerkesa), str(a.seed), str(csv_path)]


def matje(java, a, dataset, folder):
    target = folder / "matje.csv"
    args = [java, "-cp", str(ROOT / "out"), "MatjeShkallezueshmerie",
            *argumentet_worker(a, dataset, target)]
    # Vetë klasa Java kufizon procesin fëmijë; nuk niset JFR në këtë matje.
    with (folder / "matje.log").open("w", encoding="utf-8") as out:
        p = subprocess.run(args, cwd=ROOT, stdout=out, stderr=subprocess.STDOUT)
    if not target.is_file():
        raise RuntimeError(f"Matja nuk prodhoi CSV; shih {folder / 'matje.log'}")
    with target.open(encoding="utf-8", newline="") as f:
        rows = list(csv.DictReader(f))
    if len(rows) != 1 or rows[0]["status"] not in ("OK", "TIMEOUT", "MEMORY_LIMIT", "ERROR"):
        raise RuntimeError(f"CSV e papritur: {target}")
    if (p.returncode, rows[0]["status"] == "OK") not in ((0, True), (2, False)):
        raise RuntimeError(f"Kodi i daljes nuk përputhet me statusin: {target}")
    return rows[0]


def profil(java, jfr, a, dataset, folder):
    args = [java, f"-Xmx{a.heap}m",
            f"-XX:StartFlightRecording=settings=profile,duration={a.dritarja}s,filename=profil.jfr",
            "-cp", str(ROOT / "out"), "MatjeShkallezueshmerie", "__worker",
            *argumentet_worker(a, dataset, folder / "unused.csv")]
    log_path = folder / "profil.log"
    start = time.perf_counter()
    expired, code = False, None
    with log_path.open("w", encoding="utf-8") as out:
        try:
            p = subprocess.run(args, cwd=folder, stdout=out, stderr=subprocess.STDOUT,
                               timeout=a.kufiri)
            code = p.returncode
        except subprocess.TimeoutExpired:
            expired = True  # subprocess.run ka ndalur dhe pritur procesin.
    elapsed = time.perf_counter() - start
    log = log_path.read_text(encoding="utf-8", errors="replace")
    status = status_procesi(code, expired, log)
    row = dict(statusProcesi=status, koheVezhgimiSekonda=f"{elapsed:.6f}",
               dritareKerkeseSekonda=a.dritarja, statusProfili="PA_REGJISTRIM",
               kampioneMain="", kampionePaKornize="", shenim="")
    recording = folder / "profil.jfr"
    if not recording.is_file() or recording.stat().st_size == 0:
        row["shenim"] = "Regjistrimi JFR mungon ose është bosh"
        return row, []
    try:
        output = subprocess.run([jfr, "print", "--json", "--events", "jdk.ExecutionSample",
                                 "--stack-depth", "64", str(recording)],
                                capture_output=True, text=True, encoding="utf-8",
                                errors="replace", check=True, timeout=60)
        events = json.loads(output.stdout)["recording"]["events"]
        n, missing, near, inclusive = analizo_kampionet(events)
    except (subprocess.SubprocessError, ValueError, KeyError, OSError) as exc:
        row["statusProfili"] = "GABIM_LEXIMI"
        row["shenim"] = str(exc)
        return row, []
    row.update(statusProfili="OK" if n else "PA_KAMPIONE", kampioneMain=n,
               kampionePaKornize=missing)
    rows = [dict(metoda=name, kampioneAfer=near[name], kampionePerfshire=count,
                 pctAfer=f"{100*near[name]/n:.6f}", pctPerfshire=f"{100*count/n:.6f}")
            for name, count in sorted(inclusive.items(),
                                      key=lambda kv: (-near[kv[0]], -kv[1], kv[0]))]
    return row, rows


def main(argv=None):
    p = argparse.ArgumentParser(description=__doc__)
    p.add_argument("madhesi", nargs="+", choices=tuple(MADHESITE))
    p.add_argument("--varianti", choices=VARIANTET, default="integruar_grupuar")
    p.add_argument("--seed", type=int, default=2026)
    p.add_argument("--kufiri", type=int, default=30, help="sekonda për secilin proces")
    p.add_argument("--heap", type=int, default=2048, help="kufiri Java heap në MiB")
    p.add_argument("--dritarja", type=int, default=5, help="kohëzgjatja e kërkuar JFR në sekonda")
    p.add_argument("--ore", type=float, default=24)
    p.add_argument("--buxheti", type=int, default=100)
    p.add_argument("--kerkesa", type=int, default=40, help="kërkesat për variantin rruge")
    p.add_argument("--perseritje", type=int, default=1)
    p.add_argument("--dalja", type=Path, default=ROOT / "rezultate" / "profil_hapi71")
    mode = p.add_mutually_exclusive_group()
    mode.add_argument("--vetem-matje", action="store_true")
    mode.add_argument("--vetem-profil", action="store_true")
    a = p.parse_args(argv)
    if (len(set(a.madhesi)) != len(a.madhesi) or not 1 <= a.kufiri <= 3600
            or not 128 <= a.heap <= 32768 or not 1 <= a.perseritje <= 20
            or not math.isfinite(a.ore) or not 0 <= a.ore <= 24*365
            or not 0 <= a.buxheti <= 100000 or not 1 <= a.kerkesa <= 100000
            or not -(2**63) <= a.seed < 2**63):
        p.error("Parametra të pavlefshëm ose dataset i përsëritur")
    if not a.vetem_matje and not 1 <= a.dritarja <= min(30, a.kufiri-2):
        p.error("Dritarja JFR duhet 1..30 s dhe të jetë të paktën 2 s më e shkurtër se kufiri")
    if not (ROOT / "out" / "MatjeShkallezueshmerie.class").is_file():
        p.error("Kompilo projektin së pari (kompilo.bat në Windows)")
    java, jfr, version = jdk_tools(not a.vetem_matje)
    destination = a.dalja.resolve()
    destination.mkdir(parents=True, exist_ok=False)
    cfg = {**vars(a), "dalja": str(destination), "java": version,
           "sistemi": platform.platform(), "cpuLogjike": os.cpu_count(),
           "sourceSha256": fingerprint(), "profilSettings": "profile"}
    (destination / "konfigurim.json").write_text(json.dumps(cfg, ensure_ascii=False, indent=2)+"\n",
                                                  encoding="utf-8")
    baseline, profiles, methods = [], [], []
    failed = False
    for size in a.madhesi:
        dataset = destination / "data" / size
        gjenero(dataset, *MADHESITE[size], seed=a.seed)
        for rep in range(1, a.perseritje+1):
            folder = destination / "prova" / size / str(rep)
            folder.mkdir(parents=True)
            key = dict(dataset=size, varianti=a.varianti, perseritja=rep)
            if not a.vetem_profil:
                row = matje(java, a, dataset, folder)
                baseline.append({**row, "perseritja": rep})
                csv_shkruaj(destination / "matjet.csv", list(baseline[0]), baseline)
                print(f"{size} #{rep} MATJE: {row['status']}", flush=True)
                failed |= row["status"] != "OK"
            if not a.vetem_matje:
                row, rows = profil(java, jfr, a, dataset, folder)
                profiles.append({**key, **row})
                methods.extend({**key, **r} for r in rows)
                csv_shkruaj(destination / "profilet.csv", list(profiles[0]), profiles)
                csv_shkruaj(destination / "metodat.csv",
                            [*key, "metoda", "kampioneAfer", "kampionePerfshire", "pctAfer", "pctPerfshire"], methods)
                print(f"{size} #{rep} PROFIL: {row['statusProcesi']}; "
                      f"{row['statusProfili']}; main={row['kampioneMain']}", flush=True)
                failed |= row["statusProcesi"] != "OK" or row["statusProfili"] != "OK"
    print(f"Rezultatet: {destination}", flush=True)
    # TIMEOUT/OOM janë rezultate eksperimentale, por jo prova të përfunduara.
    return 2 if failed else 0


if __name__ == "__main__":
    try:
        raise SystemExit(main())
    except (OSError, RuntimeError, ValueError, subprocess.SubprocessError) as exc:
        print(f"GABIM PROFILIZIMI: {exc}", file=__import__('sys').stderr)
        raise SystemExit(1)
