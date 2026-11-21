"""Permbledhje e medianave Large nga matjet reale (pa rezultate te sajuara)."""
import argparse
import csv
from collections import defaultdict
from pathlib import Path
from statistics import median


def lexo_csv(skedari):
    with Path(skedari).open(encoding='utf-8', newline='') as f:
        return list(csv.DictReader(f))


def main():
    p = argparse.ArgumentParser()
    p.add_argument('--matje', default='rezultate/large_matje.csv')
    p.add_argument('--memorie', default='rezultate/large_memorie.csv')
    p.add_argument('--dalja', default='docs/rezultate/large_permbledhje.csv')
    p.add_argument('--grafike', default='docs/grafike')
    a = p.parse_args()
    rreshtat = [r for r in lexo_csv(a.matje) if r['dataset'] == 'large']
    if not rreshtat:
        raise SystemExit('Nuk ka matje Large ne ' + a.matje)
    grupet = defaultdict(list)
    for r in rreshtat:
        grupet[(r['eksperiment'], r['varianti'])].append(r)
    raport = []
    for (eksperiment, varianti), items in sorted(grupet.items()):
        raport.append({
            'dataset': 'large', 'eksperiment': eksperiment, 'varianti': varianti,
            'seed': items[0]['seed'], 'perseritje': len(items),
            'koheMedianMs': round(median(int(r['koheNs']) for r in items) / 1e6, 6),
            'nyjeMedian': median(int(r['nyjeEksploruara']) for r in items),
            'kerkimeDijkstraMedian': median(int(r['kerkimeDijkstra']) for r in items),
            'rezultatMedian': median(float(r['rezultat']) for r in items)
        })
    dalje = Path(a.dalja)
    dalje.parent.mkdir(parents=True, exist_ok=True)
    with dalje.open('w', encoding='utf-8', newline='') as f:
        shkrues = csv.DictWriter(f, fieldnames=list(raport[0]))
        shkrues.writeheader()
        shkrues.writerows(raport)

    mem = [r for r in lexo_csv(a.memorie) if r['dataset'] == 'large']
    if not mem:
        raise SystemExit('Nuk ka matje memorie Large ne ' + a.memorie)
    fundit = mem[-1]
    mib = 1024 ** 2
    print('LARGE / memorja e JVM-se (matja e fundit)')
    print('  Heap pas leximit:', round(int(fundit['heapPasLeximitByte']) / mib, 2), 'MiB')
    print('  Peak i kampionuar:', round(int(fundit['pikuShembulluarByte']) / mib, 2), 'MiB')
    print('  Kufiri i heap:', round(int(fundit['heapKufiriByte']) / mib, 2), 'MiB')
    print('  Pik i kampionuar nuk eshte RSS ose maksimum absolut.')
    print('  Java:', fundit['javaVersion'])
    print('LARGE / kohet mediane')
    for r in raport:
        print(f"  {r['eksperiment']}/{r['varianti']}: {r['koheMedianMs']:.3f} ms, "
              f"Dijkstra {r['kerkimeDijkstraMedian']}")

    try:
        import matplotlib
        matplotlib.use('Agg')
        import matplotlib.pyplot as plt
    except ImportError:
        print('Matplotlib mungon; permbledhja CSV u krijua pa grafike.')
    else:
        grafike = Path(a.grafike)
        grafike.mkdir(parents=True, exist_ok=True)
        for eksperiment in ('rruge', 'cache'):
            sub = [r for r in raport if r['eksperiment'] == eksperiment]
            if len(sub) != 2:
                continue
            fig, ax = plt.subplots(figsize=(8, 5))
            ax.bar([r['varianti'] for r in sub], [r['koheMedianMs'] for r in sub])
            ax.set_title('Chronos Nexus - Large - ' + eksperiment)
            ax.set_ylabel('Koha mediane (ms)')
            ax.grid(axis='y', alpha=0.2)
            fig.tight_layout()
            target = grafike / f'large_{eksperiment}_koha.png'
            fig.savefig(target, dpi=160)
            plt.close(fig)
            print('Grafiku:', target)
    print('Permbledhja:', dalje)


if __name__ == '__main__':
    main()
