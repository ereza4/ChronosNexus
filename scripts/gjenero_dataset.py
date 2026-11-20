"""Dataset-e CSV deterministe per Chronos Nexus; perdor vetem Python standard."""
import argparse
import csv
import json
import random
from pathlib import Path

MADHESITE = {"small": (100, 500, 50, 40, 30),
             "medium": (1000, 10000, 500, 200, 100),
             "large": (10000, 100000, 5000, 500, 200),
             "extreme": (100000, 1000000, 50000, 800, 300)}

def gjenero(dalja, n, m, kerkesat, anijet, projektet, seed=2026):
    if n < 2 or m < n or m > n*(n-1) or min(kerkesat,anijet,projektet)<0:
        raise ValueError("Permasa te pavlefshme")
    dalja=Path(dalja); dalja.mkdir(parents=True, exist_ok=True)
    rng=random.Random(seed)
    def hap(emri,header):
        f=(dalja/emri).open('w',newline='',encoding='utf-8')
        w=csv.writer(f,lineterminator='\n'); w.writerow(header)
        return f,w
    f,w=hap('planetet.csv',['id','x','y','popullsia','teknologjia','mbrojtja','rendesiaStrategjike'])
    with f:
        for i in range(1,n+1):
            k=(i-1)//25
            w.writerow([i,f'{(k%100)*50+rng.random()*30:.3f}',f'{(k//100)*50+rng.random()*30:.3f}',rng.randint(100,1000000),rng.randrange(11),rng.randrange(11),rng.randrange(11)])
    f,w=hap('rruget.csv',['id','nga','te','distanca','koha','karburanti','rreziku','kapaciteti','besueshmeria','disponueshme'])
    pairs=set()
    def vendos(a,b,active):
        key=(a-1)*n+(b-1)
        if a==b or key in pairs: return False
        pairs.add(key); d=rng.randint(2,70)
        w.writerow([len(pairs),a,b,d,f'{d/rng.uniform(1,4):.3f}',f'{d*rng.uniform(.3,1.2):.3f}',f'{rng.uniform(0,.35):.4f}',rng.randint(100,1500),f'{rng.uniform(.90,.999):.4f}',str(active).lower()])
        return True
    with f:
        for i in range(1,n+1): vendos(i,i%n+1,True)
        while len(pairs)<m:
            a=rng.randint(1,n)
            b=min(n,((a-1)//25)*25+1+rng.randrange(25)) if rng.random()<.82 else rng.randint(1,n)
            vendos(a,b,rng.random()>=.06)
    f,w=hap('resurset.csv',['idPlaneti','lloji','prodhimiDitor','konsumiDitor','stoku','kapacitetiMagazinimit'])
    with f:
        for i in range(1,n+1):
            for t in ('USHQIM','ENERGJI'): w.writerow([i,t,rng.randint(5,75),rng.randint(10,60),rng.randint(30,500),2000])
    f,w=hap('anijet.csv',['id','planetiAktual','kapacitetiNgarkeses','karburantiAktual','kapacitetiKarburantit','shpejtesia','eLireNgaOra','besueshmeria','kostoPerOre','resursetLejuara'])
    with f:
        for i in range(1,anijet+1): w.writerow([i,rng.randint(1,n),rng.randint(100,900),3000,3000,f'{rng.uniform(1,3.5):.2f}',0,.98,2.0,'USHQIM|ENERGJI'])
    f,w=hap('infrastruktura.csv',['id','planetId','emri','kosto','ndikimResurse','ndikimPopullsi','ndikimEnergji','vleraStrategjike','kohaNdertimit'])
    with f:
        for i in range(1,projektet+1): w.writerow([i,rng.randint(1,n),f'Projekti_{i}',rng.randint(5,100),rng.randrange(101),rng.randrange(101),rng.randrange(101),rng.randrange(101),rng.randint(0,30)])
    f,w=hap('kerkesat_misioneve.csv',['id','nga','te','lloji','sasia','afatiOre'])
    with f:
        for i in range(1,kerkesat+1):
            a=rng.randint(1,n); b=rng.randint(1,n-1)
            if b>=a: b+=1
            w.writerow([i,a,b,rng.choice(('USHQIM','ENERGJI')),rng.randint(10,200),rng.randint(12,168)])
    meta={'seed':seed,'planete':n,'rruge':m,'kerkesat_misioneve_sintetike':kerkesat,'anije':anijet,'projekte':projektet,'garanci':'Cikel aktiv i orientuar','shenim':'kerkesat_misioneve.csv nuk lexohet automatikisht nga Faza 5'}
    (dalja/'metadata.json').write_text(json.dumps(meta,ensure_ascii=False,indent=2)+'\n',encoding='utf-8')
    return meta

def main():
    p=argparse.ArgumentParser()
    p.add_argument('madhesia',choices=(*MADHESITE,'custom'))
    p.add_argument('--seed',type=int,default=2026)
    p.add_argument('--dalja',type=Path)
    for s in ('planete','rruge','misione','anije','projekte'): p.add_argument('--'+s,type=int)
    a=p.parse_args()
    if a.madhesia=='custom':
        dims=(a.planete,a.rruge,a.misione,a.anije,a.projekte)
        if any(x is None for x in dims): p.error('custom kerkon te gjitha permasat')
    else: dims=MADHESITE[a.madhesia]
    out=a.dalja or Path('data')/a.madhesia
    print(json.dumps(gjenero(out,*dims,seed=a.seed),ensure_ascii=False))
    print('Dataset-i u krijua:',out)
if __name__=='__main__': main()
