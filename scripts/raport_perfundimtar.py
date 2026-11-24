"""Raport i riprodhueshem nga CSV reale; nuk ekzekuton eksperimente dhe nuk shpik matje.

Krahasimet kohore bazohen ne medianat e perseritjeve me te njejtin seed.
IC95 per Monte Carlo eshte normal (n >= 30), sipas MatjePasigurie.
"""
import argparse
import csv
import math
from collections import defaultdict
from pathlib import Path
from statistics import mean, median, stdev


KOLONAT_MATJE = [
    'burimi', 'eksperiment', 'dataset', 'varianti', 'seed', 'parametrat',
    'perseritje', 'status', 'koheMedianMs', 'kerkimeDijkstraMedian',
    'rezultatMedian', 'dorezuaraMes', 'ci95Poshte', 'ci95Siper',
    'heapPikMiB', 'shenim'
]
KOLONAT_KRAHASIM = [
    'eksperiment', 'dataset', 'seed', 'parametrat', 'baza', 'varianti',
    'koheBazaMedianMs', 'koheVariantiMedianMs', 'raportBazaMbiVariantin',
    'rezultatKorrekt', 'shenim'
]


def lexo(path, kerkuara):
    path = Path(path)
    if not path.is_file():
        raise ValueError(f'Mungon CSV: {path}')
    with path.open(newline='', encoding='utf-8-sig') as f:
        reader = csv.DictReader(f)
        if reader.fieldnames is None or len(reader.fieldnames) != len(set(reader.fieldnames)):
            raise ValueError(f'Kryetitull CSV i pavlefshem: {path}')
        mungojne = set(kerkuara) - set(reader.fieldnames)
        if mungojne:
            raise ValueError(f'Kolona qe mungojne ne {path}: {sorted(mungojne)}')
        rows = list(reader)
    if not rows:
        raise ValueError(f'CSV pa matje: {path}')
    for i, r in enumerate(rows, 2):
        if None in r or any(v is None for v in r.values()):
            raise ValueError(f'Rreshti {i} me numer te gabuar kolonash: {path}')
    return rows


def numer(r, fusha, *, minimum=None, plote=False):
    try:
        s = r[fusha]
        x = int(s) if plote else float(s)
        if not plote and not math.isfinite(x):
            raise ValueError()
        if minimum is not None and x < minimum:
            raise ValueError()
        return x
    except (ValueError, KeyError, TypeError):
        raise ValueError(f'Vlere e pavlefshme per {fusha}: {r.get(fusha)}') from None


def tekst(x):
    if x is None:
        return ''
    if isinstance(x, float):
        return f'{x:.6f}' if math.isfinite(x) else ''
    return str(x)


def rresht(burimi, eksperiment, dataset, varianti, seed, parametra, n, status,
           kohe=None, kerkime=None, rezultat=None, dorezuara=None, ci0=None,
           ci1=None, heap=None, shenim=''):
    v = [burimi, eksperiment, dataset, varianti, seed, parametra, n, status,
         kohe, kerkime, rezultat, dorezuara, ci0, ci1, heap, shenim]
    return dict(zip(KOLONAT_MATJE, (tekst(x) for x in v)))


def krahasim(eksperiment, dataset, seed, parametra, baza, varianti, ta, tb,
              korrekt, shenim=''):
    raport = ta / tb if tb > 0 else None
    return dict(zip(KOLONAT_KRAHASIM, (tekst(x) for x in [
        eksperiment, dataset, seed, parametra, baza, varianti,
        ta, tb, raport, korrekt, shenim
    ])))


def algoritmo(path):
    rows = lexo(path, ('eksperiment', 'dataset', 'varianti', 'perseritja',
                       'seed', 'planete', 'rruge', 'kerkesa', 'koheNs',
                       'nyjeEksploruara', 'kerkimeDijkstra', 'rezultat'))
    grupe = defaultdict(list)
    per_prove = defaultdict(dict)
    for r in rows:
        exp, ds, var = r['eksperiment'], r['dataset'], r['varianti']
        if exp not in ('rruge', 'cache', 'knapsack', 'resurse', 'misione'):
            raise ValueError(f'Eksperiment i panjohur ne algoritme: {exp}')
        rep = numer(r, 'perseritja', minimum=1, plote=True)
        nr = numer(r, 'kerkesa', minimum=0, plote=True)
        nplan = numer(r, 'planete', minimum=1, plote=True)
        nrug = numer(r, 'rruge', minimum=0, plote=True)
        numer(r, 'koheNs', minimum=0, plote=True)
        numer(r, 'nyjeEksploruara', minimum=0, plote=True)
        numer(r, 'kerkimeDijkstra', minimum=0, plote=True)
        numer(r, 'rezultat')
        numer(r, 'seed', plote=True)
        key = (exp, ds, r['seed'], nplan, nrug)
        prova = (rep, var)
        if prova in per_prove[key]:
            raise ValueError(f'Perseritje e dyfishuar: {key}, {prova}; perdor CSV te paster')
        per_prove[key][prova] = r
        grupe[(key, var, nr)].append(r)
    output, comparisons = [], []
    info = {}
    for (key, variant, nr), items in sorted(grupe.items(), key=str):
        exp, ds, seed, nplan, nrug = key
        times = [numer(x, 'koheNs', plote=True) / 1e6 for x in items]
        t, q, result = (median(times),
                        median(numer(x, 'kerkimeDijkstra', plote=True) for x in items),
                        median(numer(x, 'rezultat') for x in items))
        config = f'kerkesa={nr};planete={nplan};rruge={nrug}'
        output.append(rresht('algoritme', exp, ds, variant, seed, config,
                             len(items), 'OK', t, q, result,
                             shenim='Mediana perseritjesh me te njejtin seed; jo IC statistik'))
        info[(key, variant)] = (t, q, result, nr)
    baze = {'rruge': ('pa_ndalim', 'hershem'),
            'cache': ('nga_zero', 'selektiv'),
            'knapsack': ('greedy', 'dp'),
            'resurse': ('baze', 'urgjence'),
            'misione': ('radhe', 'prioritet')}
    for key, probes in sorted(per_prove.items(), key=str):
        exp, ds, seed, nplan, nrug = key
        first, second = baze[exp]
        rep_ids = sorted({r for r, _ in probes})
        for rep in rep_ids:
            if (rep, first) not in probes or (rep, second) not in probes:
                raise ValueError(f'Variant i munguar: {exp}/{ds}/{seed}/rep={rep}')
            a, b = probes[rep, first], probes[rep, second]
            if exp == 'rruge' and not math.isclose(numer(a, 'rezultat'), numer(b, 'rezultat'), abs_tol=1e-5):
                raise ValueError('Rruget me/pa ndalim nuk japin te njejten kosto')
            if exp == 'knapsack' and numer(b, 'rezultat') + 1e-5 < numer(a, 'rezultat'):
                raise ValueError('DP e Knapsack me vlere me te vogel se Greedy')
            if exp == 'cache' and numer(b, 'kerkimeDijkstra', plote=True) > numer(a, 'kerkimeDijkstra', plote=True):
                raise ValueError('Cache selektiv kryen me shume kerkime se nga zero')
        a, b = info[(key, first)], info[(key, second)]
        comparisons.append(krahasim(exp, ds, seed,
                           f'planete={nplan};rruge={nrug};kerkesaBaze={a[3]};kerkesaVarianti={b[3]}',
                           first, second, a[0], b[0],
                           'PO' if exp in ('rruge', 'knapsack', 'cache') else 'JO_AUDIT_CILESIE',
                           'DP >= Greedy' if exp == 'knapsack' else
                           'Kosto identike' if exp == 'rruge' else
                           'Kerkime Dijkstra selektive <= nga zero' if exp == 'cache' else
                           'Heuristika te ndryshme; rezultati nuk ka detyrimisht renditje'))
    return output, comparisons


def cache_skenare(path):
    rows = lexo(path, ('eksperiment', 'dataset', 'varianti', 'perseritja',
                       'seed', 'kerkesa', 'koheNs', 'kerkimeDijkstra', 'rezultat'))
    groups, per_rep = defaultdict(list), defaultdict(dict)
    for r in rows:
        exp = r['eksperiment']
        if not exp.startswith('cache_skenare_'):
            raise ValueError(f'Rresht i panjohur ne cache_skenare: {exp}')
        variant = r['varianti']
        if variant not in ('mbushje_filles', 'selektiv', 'nga_zero'):
            raise ValueError(f'Variant i panjohur cache: {variant}')
        rep = numer(r, 'perseritja', minimum=1, plote=True)
        n = numer(r, 'kerkesa', minimum=1, plote=True)
        numer(r, 'koheNs', minimum=0, plote=True)
        numer(r, 'kerkimeDijkstra', minimum=0, plote=True)
        numer(r, 'rezultat', minimum=0)
        key = (exp, r['dataset'], r['seed'], n)
        if (rep, variant) in per_rep[key]:
            raise ValueError(f'Matje cache e dyfishuar: {key}/{rep}/{variant}')
        per_rep[key][rep, variant] = r
        groups[key, variant].append(r)
    out, comp = [], []
    for key, samples in sorted(per_rep.items(), key=str):
        exp, ds, seed, n = key
        reps = {rep for rep, _ in samples}
        for rep in reps:
            if any((rep, v) not in samples for v in ('mbushje_filles', 'selektiv', 'nga_zero')):
                raise ValueError(f'Variant cache qe mungon: {key}/{rep}')
            sel = samples[rep, 'selektiv']
            if numer(sel, 'kerkimeDijkstra', plote=True) > n:
                raise ValueError('Kerkimet cache kalojne numrin e kerkesave')
            if exp.endswith('bllokim_paprekur') and numer(sel, 'kerkimeDijkstra', plote=True) != 0:
                raise ValueError('Bllokimi i paperdorur invalidon kerkesa')
            if exp.endswith('permiresim_global') and numer(sel, 'kerkimeDijkstra', plote=True) != n:
                raise ValueError('Permiresimi global nuk invalidon gjithcka')
        m = {}
        for v in ('mbushje_filles', 'selektiv', 'nga_zero'):
            items = groups[key, v]
            t = median(numer(x, 'koheNs', plote=True) / 1e6 for x in items)
            q = median(numer(x, 'kerkimeDijkstra', plote=True) for x in items)
            m[v] = t
            out.append(rresht('cache_skenare', exp, ds, v, seed, f'kerkesa={n}',
                              len(items), 'OK', t, q,
                              median(numer(x, 'rezultat') for x in items),
                              shenim='Mbushja fillestare e cache matet vecmas'))
        comp.append(krahasim(exp, ds, seed, f'kerkesa={n};cache=e_ngrohte',
                              'nga_zero', 'selektiv', m['nga_zero'], m['selektiv'],
                              'PO', 'Korrektesia verifikohet nga eksperimenti Java; jo perfshire mbushja fillestare'))
    return out, comp


def shkallezueshmeri(path):
    rows = lexo(path, ('dataset', 'varianti', 'seed', 'kufiriSekonda', 'kufiriHeapMiB',
                       'oreSimulimi', 'buxheti', 'kerkesaRrugesh', 'status',
                       'kohaTotaleSekonda', 'heapPikMiB'))
    grupe = defaultdict(list)
    for r in rows:
        status = r['status']
        if status not in ('OK', 'TIMEOUT', 'MEMORY_LIMIT', 'ERROR'):
            raise ValueError(f'Status shkallezueshmerie i panjohur: {status}')
        for f in ('kufiriSekonda', 'kufiriHeapMiB', 'buxheti', 'kerkesaRrugesh'):
            numer(r, f, minimum=0, plote=True)
        numer(r, 'oreSimulimi', minimum=0)
        numer(r, 'kohaTotaleSekonda', minimum=0)
        if status == 'OK':
            numer(r, 'heapPikMiB', minimum=0)
        key = tuple(r[x] for x in ('dataset', 'varianti', 'seed', 'kufiriSekonda',
                                   'kufiriHeapMiB', 'oreSimulimi', 'buxheti', 'kerkesaRrugesh'))
        grupe[key].append(r)
    out = []
    for key, group in sorted(grupe.items()):
        ds, v, seed, timeout, heap, ore, budget, q = key
        statuses = {s: sum(r['status'] == s for r in group) for s in ('OK', 'TIMEOUT', 'MEMORY_LIMIT', 'ERROR')}
        status = next((s for s, nr in statuses.items() if nr == len(group)), 'MIXED')
        ok = status == 'OK'
        konfig = f'ore={ore};buxhet={budget};kerkesa={q};timeoutS={timeout};XmxMiB={heap}'
        out.append(rresht('shkallezueshmeri', 'integruar' if v != 'rruge' else 'rruge',
                ds, v, seed, konfig, len(group), status,
                median(numer(r, 'kohaTotaleSekonda') * 1000 for r in group) if ok else None,
                None, None, None, None, None,
                median(numer(r, 'heapPikMiB') for r in group) if ok else None,
                'statuset=' + ','.join(f'{x}:{n}' for x, n in statuses.items() if n)
                + ';TIMEOUT nuk eshte kohe perfundimi; heap N/A per ekzekutimet e nderprera'
                + (';KUJDES: versionet e kodit nuk identifikohen ne CSV' if status == 'MIXED' else '')))
    return out


def pasiguri(prova_path, permbledhje_path):
    raw = lexo(prova_path, ('dataset', 'ore', 'seed', 'vonesaMaksOre', 'dorezuara'))
    summary = lexo(permbledhje_path, ('dataset', 'ore', 'perseritje', 'seedFillestar',
                                      'vonesaMaksOre', 'dorezuaraMes', 'dorezuaraSD',
                                      'dorezuaraCI95Poshte', 'dorezuaraCI95Siper',
                                      'deltaDorezuaraVsZeroMes', 'deltaCI95Poshte',
                                      'deltaCI95Siper'))
    grupet = defaultdict(dict)
    for r in raw:
        key = (r['dataset'], numer(r, 'ore', minimum=0),
               numer(r, 'vonesaMaksOre', minimum=0))
        seed = numer(r, 'seed', plote=True)
        val = numer(r, 'dorezuara', minimum=0, plote=True)
        if seed in grupet[key]:
            raise ValueError(f'Seed Monte Carlo i dyfishuar: {key}/{seed}; CSV me append?')
        grupet[key][seed] = val
    group_summary = {}
    for r in summary:
        key = (r['dataset'], numer(r, 'ore', minimum=0),
               numer(r, 'vonesaMaksOre', minimum=0))
        if key in group_summary:
            raise ValueError(f'Permbledhje Monte Carlo e dyfishuar: {key}')
        group_summary[key] = r
    if set(grupet) != set(group_summary):
        raise ValueError('Provat dhe permbledhjet Monte Carlo kane skenare te ndryshem')
    out = []
    for key, r in sorted(group_summary.items()):
        ds, ore, delay = key
        samples = grupet[key]
        n = numer(r, 'perseritje', minimum=2, plote=True)
        start = numer(r, 'seedFillestar', plote=True)
        ids = set(range(start, start + n))
        if set(samples) != ids:
            raise ValueError(f'Seed-et nuk perputhen me permbledhjen: {key}')
        x = [samples[s] for s in sorted(ids)]
        mes = mean(x)
        sd = stdev(x)
        delta = 1.96 * sd / math.sqrt(n) if n >= 30 else None
        ci0, ci1 = ((mes - delta, mes + delta) if delta is not None else (None, None))
        for field, v in [('dorezuaraMes', mes), ('dorezuaraSD', sd)]:
            if not math.isclose(numer(r, field), v, abs_tol=2e-5):
                raise ValueError(f'Permbledhja Monte Carlo nuk perputhet me provat: {key}/{field}')
        if n >= 30:
            for field, v in [('dorezuaraCI95Poshte', ci0), ('dorezuaraCI95Siper', ci1)]:
                if not math.isclose(numer(r, field), v, abs_tol=2e-5):
                    raise ValueError(f'Interval besimi jokonsistent: {key}/{field}')
        baseline = grupet.get((ds, ore, 0.0))
        if baseline is None or set(baseline) != ids:
            raise ValueError(f'Mungon baza 0-ore per krahasimin e ciftuar: {key}')
        d = [samples[s] - baseline[s] for s in sorted(ids)]
        delta_mean, delta_sd = mean(d), stdev(d)
        diff_ci = 1.96 * delta_sd / math.sqrt(n) if n >= 30 else None
        if not math.isclose(numer(r, 'deltaDorezuaraVsZeroMes'), delta_mean, abs_tol=2e-5):
            raise ValueError(f'Diferenca e ciftuar jokonsistente: {key}')
        if diff_ci is not None:
            for field, v in [('deltaCI95Poshte', delta_mean - diff_ci),
                             ('deltaCI95Siper', delta_mean + diff_ci)]:
                if not math.isclose(numer(r, field), v, abs_tol=2e-5):
                    raise ValueError(f'IC95 e diferences jokonsistente: {key}/{field}')
        out.append(rresht('pasiguri', 'monte_carlo_static', ds,
                    f'vonesaMaks={delay:g}h', str(start), f'ore={ore:g};seedFillestar={start}',
                    n, 'OK', dorezuara=mes, ci0=ci0, ci1=ci1,
                    shenim=f'deltaVsZero={delta_mean:.6f};IC95delta='
                           + (f'[{delta_mean-diff_ci:.6f},{delta_mean+diff_ci:.6f}]'
                              if diff_ci is not None else 'N/A')
                           + ';IC95 normal n>=30; plan statik'))
    return out


def shkruaj(path, columns, rows):
    p = Path(path)
    p.parent.mkdir(parents=True, exist_ok=True)
    with p.open('w', encoding='utf-8', newline='') as f:
        writer = csv.DictWriter(f, fieldnames=columns, lineterminator='\n')
        writer.writeheader()
        writer.writerows(rows)


def krijo(algoritme, cache, shkalle, prova, stats, dalja, large=None):
    # Validim i plote perpara shkrimit: gabimet nuk krijojne raporte te pjesshme.
    a, c1 = algoritmo(algoritme)
    if large is not None:
        large_a, large_c = algoritmo(large)
        ekzistuese = {(r['eksperiment'], r['dataset'], r['varianti'], r['seed'], r['parametrat'])
                       for r in a}
        if any((r['eksperiment'], r['dataset'], r['varianti'], r['seed'], r['parametrat'])
               in ekzistuese for r in large_a):
            raise ValueError('Matje algoritmesh te perseritura mes CSV baze dhe Large')
        a += large_a
        c1 += large_c
    b, c2 = cache_skenare(cache)
    c = shkallezueshmeri(shkalle)
    d = pasiguri(prova, stats)
    output = a + b + c + d
    krahasime = c1 + c2
    folder = Path(dalja)
    matje = folder / 'hapi8_matje.csv'
    krahas = folder / 'hapi8_krahasime.csv'
    shkruaj(matje, KOLONAT_MATJE, output)
    shkruaj(krahas, KOLONAT_KRAHASIM, krahasime)
    print(f'Raporti: {len(output)} grupe matjesh, {len(krahasime)} krahasime te algoritmeve')
    print(f'CSV: {matje} | {krahas}')
    for r in c:
        print(f"Shkallezueshmeri {r['dataset']}/{r['varianti']}: {r['status']} "
              f"(n={r['perseritje']}; {r['parametrat']})")
    for r in d:
        print(f"Pasiguri {r['dataset']} ore={r['parametrat'].split(';')[0][4:]} "
              f"{r['varianti']}: mes={r['dorezuaraMes']}, IC95=[{r['ci95Poshte']},{r['ci95Siper']}]")
    print('KUFIZIM: Mediana e kohes nuk eshte IC95; seed i njejte ne perseritje. '
          'TIMEOUT nuk eshte kohe perfundimi; Monte Carlo mat planin statik. '
          'CSV-te e performances duhet te jene nga i njejti version i kodit.')
    return output, krahasime


def main():
    p = argparse.ArgumentParser(description=__doc__)
    p.add_argument('--algoritme', required=True, help='rezultate/faza7_matje.csv')
    p.add_argument('--large', help='rezultate/large_matje.csv (opsionale)')
    p.add_argument('--cache', required=True, help='rezultate/kontributi_riplanifikim.csv')
    p.add_argument('--shkalle', required=True, help='rezultate/shkallezueshmeri.csv')
    p.add_argument('--prova', required=True, help='rezultate/pasiguri_prova.csv')
    p.add_argument('--statistika', required=True, help='rezultate/pasiguri_permbledhje.csv')
    p.add_argument('--dalja', default='rezultate', help='dosja e raporteve')
    a = p.parse_args()
    try:
        krijo(a.algoritme, a.cache, a.shkalle, a.prova, a.statistika, a.dalja, a.large)
    except (ValueError, OSError) as ex:
        p.exit(1, f'GABIM RAPORTI: {ex}\n')


if __name__ == '__main__':
    main()
