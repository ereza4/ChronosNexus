import cntrace
import csv,json,subprocess,tempfile,threading,webbrowser,sys
from pathlib import Path
from http.server import BaseHTTPRequestHandler,ThreadingHTTPServer
from urllib.parse import urlparse,parse_qs
ROOT=Path(__file__).resolve().parent.parent
LOCK=threading.Lock()
def rows(p):
    with p.open(encoding='utf-8-sig',newline='') as f:return list(csv.DictReader(f))
def dataset(n):
    if n not in ('test5','small','medium','large','extreme'):raise ValueError('Dataset i palejuar')
    p=ROOT/'data'/n
    if not all((p/(k+'.csv')).is_file() for k in ('planetet','rruget','resurset','anijet')):
        raise ValueError('Dataset-i mungon. Gjeneroje nga rrënja: python scripts\\gjenero_dataset.py '+n+' --seed 2026')
    return p
def iterrows(p):
    with p.open(encoding='utf-8-sig',newline='') as f:
        yield from csv.DictReader(f)
def graph_view(p, start='1', end='5', path_ids=(), block=None):
    # Full CSV counts; bounded SVG view. No filtering of Java inputs.
    path_ids=set(path_ids); total=active=0; chosen_edges=[]; neighbors=[]; block_active=False
    wanted={start,end}; all_view=p.name in ('test5','small')
    for e in iterrows(p/'rruget.csv'):
        total+=1; active+=e['disponueshme']=='true'
        if e['id']==block: block_active=e['disponueshme']=='true'
        if e['id'] in path_ids or e['id']==block:
            if len(chosen_edges)<400: chosen_edges.append(e); wanted.update((e['nga'],e['te']))
        if start in (e['nga'],e['te']) or end in (e['nga'],e['te']):
            if len(neighbors)<100: neighbors.append(e)
    if not all_view:
        for e in neighbors:
            if len(wanted)>=100: break
            wanted.update((e['nga'],e['te']))
    planets=[]; count=0; minid=None; maxid=None
    for r in iterrows(p/'planetet.csv'):
        count+=1; i=int(r['id']); minid=i if minid is None else min(minid,i); maxid=i if maxid is None else max(maxid,i)
        if all_view or r['id'] in wanted: planets.append(r)
    ids={r['id'] for r in planets}; edges=chosen_edges.copy(); seen={e['id'] for e in edges}
    for e in iterrows(p/'rruget.csv'):
        if e['nga'] in ids and e['te'] in ids and e['id'] not in seen and (all_view or len(edges)<1000):
            edges.append(e); seen.add(e['id'])
    ships=[]; resources=[]; ship_count=0
    for r in iterrows(p/'anijet.csv'):
        ship_count+=1
        if r['planetiAktual'] in ids: ships.append(r)
    for r in iterrows(p/'resurset.csv'):
        if r['idPlaneti'] in ids: resources.append(r)
    return dict(planetet=planets,rruget=edges,anijet=ships,resurset=resources,stats=dict(planets=count,edges=total,active=active,ships=ship_count,minid=minid,maxid=maxid,blockActive=block_active,pathTotal=len(path_ids),pathShown=len(path_ids & seen)))
def num(v,a,b):
    if type(v)!=int or not a<=v<=b:raise ValueError(f'Vlera duhet të jetë numër i plotë nga {a} deri {b}')
    return str(v)
def run(a):
    p=dataset(a['dataset']); mode=a['mode']; budget=num(a['budget'],0,10000)
    if p.name=='extreme' and mode!='route':raise ValueError('Extreme: vetëm kërkimi i rrugëve; simulimi i integruar ka TIMEOUT të dokumentuar.')
    if p.name in ('medium','large') and mode in ('trace','dp','cache','resources','missions'):raise ValueError('Për këtë demonstrim vizual përdor test5 ose Small; integrimi dhe simulimi mbeten të disponueshëm.')
    if not (ROOT/'out/Main.class').is_file():raise ValueError('Ekzekuto kompilo.bat fillimisht.')
    with tempfile.TemporaryDirectory() as tmp:
        w=Path(tmp);(w/'rezultate').mkdir();blocked=None
        if mode in ('route','trace'):
            profile=a['profile'];ids={r['id'] for r in iterrows(p/'planetet.csv')};start=num(a['start'],1,1000000);end=num(a['end'],1,1000000)
            if profile not in ('NORMAL','FURNIZIM','EMERGJENCE') or start not in ids or end not in ids:raise ValueError('Parametra të pavlefshëm')
            args=['rruge',start,end,profile,str(p)];f=w/'rezultate/faza2_rruge.csv'
        elif mode in ('plan','block'):
            event='pa'
            if mode=='block':
                blocked=num(a['block'],1,1000000)
                if blocked not in {r['id'] for r in iterrows(p/'rruget.csv') if r['disponueshme']=='true'}:raise ValueError('Rruga nuk është aktive')
                event='blloko:'+blocked
            args=['integrim',str(p),'7','2',budget,event];f=w/'rezultate/integrim_final.csv'
        elif mode=='sim':
            f=w/'rezultate/simulim.csv';args=['simulim',str(p),num(a['hours'],1,336),budget]
            if a.get('auto') is True:args+=['--auto','64']
            args+=['--csv',str(f)]
        elif mode=='dp':
            if p.name!='test5' or int(budget)>200:raise ValueError('Tabela DP: test5, buxheti 0–200.')
            args=['infrastrukture',budget,str(p/'infrastruktura.csv'),str(p/'planetet.csv')];f=w/'rezultate/faza3_knapsack.csv'
        elif mode=='resources':args=['resurse','7','2',str(p)];f=w/'rezultate/faza4_transfere_urgjence.csv'
        elif mode=='missions':args=['misione','7','2',str(p)];f=w/'rezultate/faza5_misione_prioritet.csv'
        elif mode=='cache' and p.name=='test5':args=['riplanifikim','7','2',str(p)];f=w/'rezultate/faza6_ngjarje.csv'
        else:raise ValueError('Komandë e palejuar')
        cp=str(ROOT/'out')
        if mode in ('trace','dp'):
            if p.name!='test5':raise ValueError('Gjurmimi hap pas hapi kufizohet në test5.')
            cp=cntrace.prepare(ROOT,w,'route' if mode=='trace' else 'dp')
        cmd=['java','-Xmx2048m','-cp',cp,'Main']+args
        try:r=subprocess.run(cmd,cwd=w,capture_output=True,text=True,encoding='utf-8',errors='replace',timeout=120)
        except subprocess.TimeoutExpired:raise ValueError('TIMEOUT: procesi u ndal pas 120 sekondash')
        if r.returncode or not f.exists():raise ValueError((r.stderr or r.stdout or 'Nuk u krijua CSV')[-4000:])
        extra,stderr=cntrace.parse(r.stderr) if mode in ('trace','dp') else ({},r.stderr)
        if mode=='resources':extra['forecast']=rows(w/'rezultate/faza4_parashikim.csv')
        result_rows=rows(f)
        if p.name not in ('test5','small') and mode in ('route','block'):
            last=result_rows[-1] if result_rows else {}
            path=last.get('idRrugeve','').split(';') if mode=='route' and last.get('uGjet')=='true' else []
            extra['graph']=graph_view(p,str(a['start']),str(a['end']),path,blocked)
        return dict(**extra,rows=result_rows,log=r.stdout+stderr,command=subprocess.list2cmdline(cmd),blocked=blocked,mode=mode,csv=f.read_text(encoding="utf-8-sig"),filename=f.name)
class Handler(BaseHTTPRequestHandler):
    def reply(self,o,status=200):
        b=json.dumps(o,ensure_ascii=False).encode();self.send_response(status);self.send_header('Content-Type','application/json; charset=utf-8');self.send_header('Content-Length',str(len(b)));self.end_headers();self.wfile.write(b)
    def do_GET(self):
        u=urlparse(self.path)
        try:
            if u.path=='/':
                b=(Path(__file__).parent/'index.html').read_bytes();self.send_response(200);self.send_header('Content-Type','text/html; charset=utf-8');self.end_headers();self.wfile.write(b)
            elif u.path=='/graph':
                q=parse_qs(u.query);p=dataset(q.get('dataset',['test5'])[0]);self.reply(graph_view(p,q.get('start',['1'])[0],q.get('end',['5'])[0]))
            elif u.path=='/experiments':
                f=ROOT/'docs/rezultate/faza86_permbledhje.csv'
                self.reply(rows(f) if f.exists() else [])
            elif u.path=='/history':
                out=[]
                for n in ('large_integruar','extreme_rruge','extreme_integruar','extreme_integruar_600s'):
                    f=ROOT/'docs/rezultate'/(n+'.csv')
                    if f.exists():out+=rows(f)
                self.reply(out)
            else:self.reply({'error':'Nuk u gjet'},404)
        except Exception as e:self.reply({'error':str(e)},400)
    def do_POST(self):
        if self.path!='/run' or self.headers.get('Origin') not in (None,'http://'+self.headers.get('Host','')):return self.reply({'error':'Kërkesë e palejuar'},403)
        if not LOCK.acquire(False):return self.reply({'error':'Një proces po ekzekutohet'},409)
        try:
            n=int(self.headers.get('Content-Length',0))
            if not 0<n<=8192:raise ValueError('Kërkesë e pavlefshme')
            self.reply(run(json.loads(self.rfile.read(n))))
        except Exception as e:self.reply({'error':str(e)},400)
        finally:LOCK.release()
if __name__=='__main__':
    if not (ROOT/'src/Main.java').exists():sys.exit('Vendos dashboard në rrënjën e ChronosNexus.')
    s=ThreadingHTTPServer(('127.0.0.1',0),Handler);url=f'http://127.0.0.1:{s.server_port}/';print(url,flush=True)
    if '--no-browser' not in sys.argv:webbrowser.open(url)
    try:s.serve_forever()
    except KeyboardInterrupt:pass
    finally:s.server_close()
