"""Instrumentim i përkohshëm i burimit Java; nuk ndryshon src/ ose out/."""
import subprocess, os, json
from pathlib import Path

def replace_once(s,a,b):
    if s.count(a)!=1: raise ValueError('Burimi Java nuk përputhet me versionin e gjurmimit; nuk krijohet gjurmë artificiale.')
    return s.replace(a,b,1)

def prepare(root,w,mode):
    rel='graf/Dijkstra.java' if mode=='route' else 'algoritme/Knapsack.java'
    s=(root/'src'/rel).read_text(encoding='utf-8-sig')
    if mode=='route':
        def add(a,b):
            nonlocal s
            s=replace_once(s,a,a+'\n'+b)
        add('p.radha.pastro(); dist[burim] = 0; p.radha.ul(burim);','trace("init", -1, -1, -1, 0, 0, p);')
        add('int u = p.radha.hiq(); p.perfunduar[u] = true; nyjeEksploruara++;','trace("final", u, -1, -1, 0, 0, p);')
        add('double kostoRe = du + pesha[j];','double vjeter = dist[v];')
        add('dist[v] = kostoRe; p.paraardhesi[v] = j; p.radha.ul(v);','trace("relax", u, v, skajet[j].id(), vjeter, kostoRe, p);')
        s=replace_once(s,'                    }\n                }\n            }\n            if (!p.perfunduar[fund])','                    } else { trace("reject", u, v, skajet[j].id(), vjeter, kostoRe, p); }\n                }\n            }\n            if (!p.perfunduar[fund])')
        s=replace_once(s,'        private double[] peshat(','''        private void trace(String kind, int u, int v, int edge, double old, double candidate, Pune p) {
            System.err.println("CNTRACE\\t"+kind+"\\t"+(u<0?-1:ids[u])+"\\t"+(v<0?-1:ids[v])+"\\t"+edge+"\\t"+old+"\\t"+candidate+"\\t"+Arrays.toString(ids)+"\\t"+Arrays.toString(p.dist)+"\\t"+Arrays.toString(p.perfunduar)+"\\t"+Arrays.toString(java.util.stream.IntStream.range(0,p.radha.size).map(i->ids[p.radha.nyje[i]]).toArray()));
        }
        private double[] peshat(''')
    else:
        s=replace_once(s,'        long gjendje = 0;','        System.err.println("CNDP\\t0\\t0\\t0\\t0\\t"+java.util.Arrays.toString(dp[0]));\n        long gjendje = 0;')
        s=replace_once(s,'            }\n        }\n\n        List<Infrastrukture> zgjedhur','            }\n            System.err.println("CNDP\\t"+i+"\\t"+projekti.id()+"\\t"+projekti.kosto()+"\\t"+projekti.pike10()+"\\t"+java.util.Arrays.toString(dp[i]));\n        }\n\n        List<Infrastrukture> zgjedhur')
        s=replace_once(s,'                zgjedhur.add(projekti);','                System.err.println("CNBACK\\t"+i+"\\t"+b+"\\t"+projekti.id());\n                zgjedhur.add(projekti);') if s.count('                zgjedhur.add(projekti);')==1 else s.replace('                zgjedhur.add(projekti);','                System.err.println("CNBACK\\t"+i+"\\t"+b+"\\t"+projekti.id());\n                zgjedhur.add(projekti);',1)
    source=w/'trace_src'/rel;source.parent.mkdir(parents=True);source.write_text(s,encoding='utf-8')
    out=w/'trace_classes';out.mkdir()
    r=subprocess.run(['javac','-encoding','UTF-8','-cp',str(root/'out'),'-d',str(out),str(source)],capture_output=True,text=True,encoding='utf-8',errors='replace',timeout=30)
    if r.returncode:raise ValueError('Gjurmimi Java nuk u kompilua: '+r.stderr[-3000:])
    return str(out)+os.pathsep+str(root/'out')

def parse(stderr):
    trace=[];dp=[];back=[];log=[]
    for line in stderr.splitlines():
        a=line.split('\t')
        if a[0]=='CNTRACE':
            trace.append(dict(kind=a[1],u=int(a[2]),v=int(a[3]),edge=int(a[4]),old=a[5],candidate=a[6],ids=json.loads(a[7]),dist=json.loads(a[8].replace('Infinity','null')),done=json.loads(a[9]),heap=json.loads(a[10])))
        elif a[0]=='CNDP':dp.append(dict(i=int(a[1]),id=int(a[2]),cost=int(a[3]),value=int(a[4]),cells=json.loads(a[5])))
        elif a[0]=='CNBACK':back.append(dict(i=int(a[1]),b=int(a[2]),id=int(a[3])))
        else:log.append(line)
    return dict(trace=trace,dp=dp,back=back), '\n'.join(log)
