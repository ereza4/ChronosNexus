"""Shtate teste te gjeneratorit, pa varësi te jashtme."""
import csv
import json
import tempfile
from pathlib import Path
from gjenero_dataset import gjenero

def lex(path):
    with path.open(encoding='utf-8',newline='') as f:return list(csv.DictReader(f))

def main():
    with tempfile.TemporaryDirectory() as t:
        a,b,c=[Path(t)/p for p in ('a','b','c')]
        gjenero(a,12,60,7,5,9,2026);gjenero(b,12,60,7,5,9,2026);gjenero(c,12,60,7,5,9,2027)
        names=['planetet.csv','rruget.csv','resurset.csv','anijet.csv','infrastruktura.csv','kerkesat_misioneve.csv','metadata.json']
        assert all((a/x).read_bytes()==(b/x).read_bytes() for x in names);print('OK: Seed identik jep CSV identike')
        assert any((a/x).read_bytes()!=(c/x).read_bytes() for x in names);print('OK: Seed i ndryshem ndryshon dataset-in')
        p,r,res,an,inf,k=[lex(a/x) for x in names[:-1]]
        assert [len(x) for x in (p,r,res,an,inf,k)]==[12,60,24,5,9,7];print('OK: Permasat e sakta')
        pairs={(int(x['nga']),int(x['te'])) for x in r}
        assert len(pairs)==60 and all(x!=y for x,y in pairs);print('OK: Rruge te orientuara pa duplikate')
        assert all(int(r[i]['nga'])==i+1 and int(r[i]['te'])==(i+1)%12+1 and r[i]['disponueshme']=='true' for i in range(12));print('OK: Cikel aktiv')
        assert all(int(x['stoku'])<=int(x['kapacitetiMagazinimit']) for x in res);print('OK: Magazinat respektohen')
        assert json.loads((a/'metadata.json').read_text(encoding='utf-8'))['seed']==2026;print('OK: Metadata e seed')
    print('TE GJITHA TESTET PYTHON TE FAZES 7 KALUAN: 7/7')
if __name__=='__main__':main()
