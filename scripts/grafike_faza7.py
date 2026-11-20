"""Grafike PNG dhe mediana CSV vetem nga rezultate reale."""
import argparse
import csv
from collections import defaultdict
from pathlib import Path
from statistics import median

def krijo(hyrja,dalja,grafike):
    try:
        import matplotlib
        matplotlib.use('Agg')
        import matplotlib.pyplot as plt
    except ImportError as err:raise SystemExit('Instalo Matplotlib: python -m pip install matplotlib') from err
    with Path(hyrja).open(newline='',encoding='utf-8') as f:rows=list(csv.DictReader(f))
    if not rows:raise ValueError('Mungojne matjet ne CSV')
    groups=defaultdict(list)
    for r in rows:groups[r['eksperiment'],r['dataset'],r['varianti'],r['seed']].append(r)
    summary=[]
    for (exp,data,variant,seed),group in sorted(groups.items()):
        summary.append(dict(eksperiment=exp,dataset=data,varianti=variant,seed=seed,matje=len(group),
            koheMedianMs=round(median(int(r['koheNs']) for r in group)/1e6,6),
            nyjeMedian=median(int(r['nyjeEksploruara']) for r in group),
            kerkimeMedian=median(int(r['kerkimeDijkstra']) for r in group),
            rezultatMedian=median(float(r['rezultat']) for r in group)))
    dalja=Path(dalja);grafike=Path(grafike);dalja.mkdir(parents=True,exist_ok=True);grafike.mkdir(parents=True,exist_ok=True)
    with (dalja/'faza7_permbledhje.csv').open('w',newline='',encoding='utf-8') as f:
        w=csv.DictWriter(f,fieldnames=summary[0].keys());w.writeheader();w.writerows(summary)
    for exp in sorted({r['eksperiment'] for r in summary}):
        subset=[r for r in summary if r['eksperiment']==exp]
        for field,label,tag in [('koheMedianMs','Koha mediane (ms)','koha'),
                 ('nyjeMedian','Nyje te eksploruara','nyje') if exp in ('rruge','cache') else ('rezultatMedian','Rezultati (mediana)','rezultat')]:
            if not any(float(r[field])>0 for r in subset):continue
            fig,ax=plt.subplots(figsize=(max(9,len(subset)*1.4),5))
            ax.bar(range(len(subset)),[r[field] for r in subset])
            ax.set_xticks(range(len(subset)),[r['dataset']+'\n'+r['varianti']+'\nseed '+r['seed'] for r in subset],fontsize=8)
            ax.set_ylabel(label);ax.set_title('Chronos Nexus | '+exp+' | '+label);ax.grid(axis='y',alpha=.2)
            fig.tight_layout();f=grafike/f'faza7_{exp}_{tag}.png';fig.savefig(f,dpi=160);plt.close(fig);print('U krijua',f)
    print('U permbledhen',len(summary),'grupe matjesh')
if __name__=='__main__':
    p=argparse.ArgumentParser();p.add_argument('--hyrja',default='rezultate/faza7_matje.csv');p.add_argument('--permbledhja',default='docs/rezultate');p.add_argument('--grafike',default='docs/grafike')
    a=p.parse_args();krijo(a.hyrja,a.permbledhja,a.grafike)
