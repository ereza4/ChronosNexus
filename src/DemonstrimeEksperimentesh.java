import graf.Dijkstra.RezultatRruge;
import algoritme.ShperndarjeGreedy.RezultatShperndarjeje;
import algoritme.PlanifikimMisioneve.RezultatMisioneve;
import algoritme.Knapsack.RezultatKnapsack;
// Demonstrime te organizuara sipas funksionalitetit.
import algoritme.*;
import graf.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import model.*;

/** Eksperimente te perseritshme te algoritmeve; rezultatet ruhen ne CSV. */
final class DemonstrimeEksperimentesh {
    record K(int a,int b,KostoRruges.Profili profil) {}
    private static final Path CSV=Path.of("rezultate","faza7_matje.csv");
    private static final String HEADER="eksperiment,dataset,varianti,perseritja,seed,planete,rruge,kerkesa,koheNs,nyjeEksploruara,kerkimeDijkstra,rezultat,heapPerdorurByte,heapMaksByte";
    private DemonstrimeEksperimentesh() {}
    static void ekzekuto(String[] args) {
        try {
            if (args.length<2 || args.length>6) throw new IllegalArgumentException("Perdor: Main eksperimente <rruge|cache|cache_skenare|knapsack|integrim> <dosja> [kerkesaOseBuxhet] [ngrohje] [perseritje] [seed]");
            String menyra=args[0]; Path dosja=Path.of(args[1]);
            int nr=arg(args,2,menyra.equals("knapsack")?500:60,1,100000);
            int ngrohje=arg(args,3,2,0,100);
            int perseritje=arg(args,4,5,1,100);
            long seed=args.length>5?Long.parseLong(args[5]):2026;
            Graf g=LexuesCSV.lexoGraf(dosja);
            Path csvDalje=menyra.equals("cache_skenare")
                    ? Path.of("rezultate","kontributi_riplanifikim.csv") : CSV;
            Files.createDirectories(csvDalje.getParent());
            boolean eRe=Files.notExists(csvDalje)||Files.size(csvDalje)==0;
            try(BufferedWriter out=Files.newBufferedWriter(csvDalje,StandardCharsets.UTF_8,StandardOpenOption.CREATE,StandardOpenOption.APPEND)) {
                if (eRe) out.write(HEADER+"\n");
                switch(menyra) {
                    case "rruge" -> rruge(out,g,dosja,nr,ngrohje,perseritje,seed);
                    case "cache" -> cache(out,g,dosja,nr,ngrohje,perseritje,seed);
                    case "cache_skenare" -> cacheSkenare(out,g,dosja,nr,ngrohje,perseritje,seed);
                    case "knapsack" -> knapsack(out,g,dosja,nr,ngrohje,perseritje,seed);
                    case "integrim" -> integrim(out,g,dosja,ngrohje,perseritje,seed);
                    default -> throw new IllegalArgumentException("Menyra e panjohur: "+menyra);
                }
            }
            System.out.println("Matjet u shtuan ne "+csvDalje+". Leximi CSV nuk perfshihet ne kohe.");
        } catch(Exception ex) {System.err.println("GABIM EKSPERIMENTE: "+ex.getMessage());System.exit(1);}
    }
    private static int arg(String[] v,int i,int def,int min,int max) {
        int x=v.length>i?Integer.parseInt(v[i]):def;
        if(x<min||x>max) throw new IllegalArgumentException("Parametri "+(i+1)+" duhet te jete "+min+".."+max);
        return x;
    }
    private static void ruaj(BufferedWriter out,String ex,Path dosja,String variant,int rep,long seed,Graf g,long nr,long nanos,long nyje,long dijkstra,double rezultat)throws IOException {
        Runtime rt=Runtime.getRuntime();long heap=rt.totalMemory()-rt.freeMemory();
        out.write(String.format(Locale.US,"%s,%s,%s,%d,%d,%d,%d,%d,%d,%d,%d,%.6f,%d,%d%n",
                ex,dosja.getFileName(),variant,rep,seed,g.numriPlanetave(),g.numriRrugeve(),nr,nanos,nyje,dijkstra,rezultat,heap,rt.maxMemory()));
        System.out.printf(Locale.US,"%s / %s [%d]: %.3f ms | rezultat %.2f | Dijkstra %d%n",ex,variant,rep,nanos/1e6,rezultat,dijkstra);
    }
    static List<K> kerkesat(Graf g,int nr,long seed) {
        List<Integer> ids=g.planetet().stream().map(Planet::id).toList();
        long maksimum=(long)ids.size()*(ids.size()-1)*KostoRruges.Profili.values().length;
        nr=(int)Math.min(nr,maksimum);
        Random rand=new Random(seed);Set<K> set=new LinkedHashSet<>();
        KostoRruges.Profili[] prof=KostoRruges.Profili.values();
        while(set.size()<nr) {
            int a=ids.get(rand.nextInt(ids.size())),b=ids.get(rand.nextInt(ids.size()));
            if(a!=b)set.add(new K(a,b,prof[rand.nextInt(prof.length)]));
        }
        return List.copyOf(set);
    }
    private static void perputhen(RezultatRruge a,RezultatRruge b) {
        if(a.uGjet()!=b.uGjet() || !a.planetet().equals(b.planetet()) ||
            !a.idRrugeve().equals(b.idRrugeve()) || Double.compare(a.kosto(),b.kosto())!=0 ||
            Double.compare(a.koha(),b.koha())!=0) throw new IllegalStateException("Dijkstra: rezultatet nuk perputhen");
    }
    private static long[] thirrRruget(Graf g,List<K> list,boolean early) {
        long nyje=0;double shuma=0;
        for(K k:list) {
            RezultatRruge r=Dijkstra.gjejRrugen(g,k.a(),k.b(),k.profil(),early);
            nyje+=r.nyjeEksploruara();if(r.uGjet())shuma+=r.kosto();
        }
        return new long[]{nyje,Double.doubleToLongBits(shuma)};
    }
    private static void rruge(BufferedWriter out,Graf g,Path dosja,int nr,int warm,int reps,long seed)throws IOException {
        List<K> qs=kerkesat(g,nr,seed);
        for(K k:qs) {
            RezultatRruge original=Dijkstra.gjejRrugen(g,k.a(),k.b(),k.profil());
            perputhen(original,Dijkstra.gjejRrugen(g,k.a(),k.b(),k.profil(),true));
            perputhen(original,Dijkstra.gjejRrugen(g,k.a(),k.b(),k.profil(),false));
        }
        for(int i=0;i<warm;i++){thirrRruget(g,qs,true);thirrRruget(g,qs,false);}
        for(int i=1;i<=reps;i++) {
            boolean[] order=(i%2==0)?new boolean[]{false,true}:new boolean[]{true,false};
            for(boolean early:order) {
                long t=System.nanoTime();long[] z=thirrRruget(g,qs,early);long ns=System.nanoTime()-t;
                ruaj(out,"rruge",dosja,early?"hershem":"pa_ndalim",i,seed,g,qs.size(),ns,z[0],qs.size(),Double.longBitsToDouble(z[1]));
            }
        }
        System.out.println("Rruget: "+qs.size()+" kerkesa; rezultatet me/pa ndalim identike.");
    }
    private static void ruajStatistika(Path dosja, String ex, String variant, int rep, long seed,
            String vlerat) throws IOException {
        Path csv = Path.of("rezultate", "statistika_kerkimi.csv");
        boolean eRe = Files.notExists(csv) || Files.size(csv) == 0;
        try (BufferedWriter out = Files.newBufferedWriter(csv, StandardCharsets.UTF_8,
                StandardOpenOption.CREATE, StandardOpenOption.APPEND)) {
            if (eRe) out.write("dataset,eksperiment,varianti,perseritja,seed,gjendjeDP,qelizaDP,bytePayloadDP,anijePotencial,anijeVizita,anijePranuar,anijeRefuzuar,anijeShmangur,reduktimAnijePct\n");
            out.write(String.format(Locale.US, "%s,%s,%s,%d,%d,%s%n", dosja.getFileName(), ex, variant, rep, seed, vlerat));
        }
    }

    private static void knapsack(BufferedWriter out,Graf g,Path dosja,int budget,int warm,int reps,long seed)throws IOException {
        List<Infrastrukture> ps=LexuesCSV.lexoInfrastrukture(dosja.resolve("infrastruktura.csv"),dosja.resolve("planetet.csv"));
        if((long)(ps.size()+1)*(budget+1)>8_000_000)throw new IllegalArgumentException("Tabele DP shume e madhe; zvogelo buxhetin ose projektet");
        RezultatKnapsack dp=Knapsack.dp(ps,budget),greedy=Knapsack.greedy(ps,budget);
        if(dp.pike10()<greedy.pike10())throw new IllegalStateException("DP nuk mund te jete me keq se Greedy");
        for(int w=0;w<warm;w++){Knapsack.dp(ps,budget);Knapsack.greedy(ps,budget);}
        for(int i=1;i<=reps;i++){
            boolean[] order=i%2==0?new boolean[]{false,true}:new boolean[]{true,false};
            for(boolean exact:order){
                long t=System.nanoTime();RezultatKnapsack rez=exact?Knapsack.dp(ps,budget):Knapsack.greedy(ps,budget);long ns=System.nanoTime()-t;
                ruaj(out,"knapsack",dosja,exact?"dp":"greedy",i,seed,g,ps.size(),ns,0,0,rez.pike());
                ruajStatistika(dosja,"knapsack",exact?"dp":"greedy",i,seed,
                        rez.gjendjeDP()+","+rez.qelizaDP()+","+rez.byteDP()+",,,,,,");
            }
        }
        System.out.printf(Locale.US,"Knapsack: %d projekte, B=%d, DP=%.1f, Greedy=%.1f%n",ps.size(),budget,dp.pike(),greedy.pike());
    }
    static Graf blloko(Graf g,int skaji) {
        Graf r=new Graf();for(Planet p:g.planetet())r.shtoPlanet(p);
        for(Rruge x:g.rruget())r.shtoRruge(x.id()==skaji?
            new Rruge(x.id(),x.nga(),x.te(),x.distanca(),x.koha(),x.karburanti(),x.rreziku(),x.kapaciteti(),x.besueshmeria(),false,x.wormhole()):x);
        for(ResursPlanet res:g.resurset())r.shtoResurs(res);
        return r;
    }
    private static void cache(BufferedWriter out,Graf g,Path dosja,int nr,int warm,int reps,long seed)throws IOException {
        List<K> qs=kerkesat(g,nr,seed);Map<Integer,Integer> freq=new HashMap<>();
        for(K q:qs)for(int skaj:Dijkstra.gjejRrugen(g,q.a(),q.b(),q.profil()).idRrugeve())freq.merge(skaj,1,Integer::sum);
        int skaji=freq.entrySet().stream().sorted((a,b)->{int x=Integer.compare(b.getValue(),a.getValue());return x!=0?x:Integer.compare(a.getKey(),b.getKey());})
                .map(Map.Entry::getKey).findFirst().orElseThrow(()->new IllegalArgumentException("Asnje rruge e gjetur"));
        Graf ndryshuar=blloko(g,skaji);
        for(int i=-warm;i<reps;i++) {
            CacheRrugesh c=new CacheRrugesh(g);
            for(K q:qs)c.kerko(q.a(),q.b(),q.profil()); // gjendja fillestare (jo pjese e matjes)
            long miss0=c.statistika().misses(),nyje0=c.statistika().nyjeEksploruara();
            long start=System.nanoTime();CacheRrugesh.Invalidim inv=c.perditesoGraf(ndryshuar,skaji,false);
            List<RezultatRruge> selektive=new ArrayList<>();
            for(K q:qs)selektive.add(c.kerko(q.a(),q.b(),q.profil()));
            long ts=System.nanoTime()-start;
            long misses=c.statistika().misses()-miss0,nyjeS=c.statistika().nyjeEksploruara()-nyje0;
            start=System.nanoTime();List<RezultatRruge> tePlota=new ArrayList<>();long nyjeP=0;
            for(K q:qs){RezultatRruge rr=Dijkstra.gjejRrugen(ndryshuar,q.a(),q.b(),q.profil());tePlota.add(rr);nyjeP+=rr.nyjeEksploruara();}
            long tp=System.nanoTime()-start;
            for(int j=0;j<qs.size();j++)perputhen(selektive.get(j),tePlota.get(j)); // jashte matjes
            if(misses!=inv.numri())throw new IllegalStateException("Invalidim i gabuar");
            if(i>=0){
                ruaj(out,"cache",dosja,"selektiv",i+1,seed,g,qs.size(),ts,nyjeS,misses,inv.numri());
                ruaj(out,"cache",dosja,"nga_zero",i+1,seed,g,qs.size(),tp,nyjeP,qs.size(),qs.size());
            }
            if(i==reps-1)System.out.println("Cache: skaji "+skaji+", "+inv.numri()+"/"+qs.size()+" kerkesa te invaliduara");
        }
    }
    /**
     * Eksperimenti i kontributit algoritmik: cache i ngrohte, skaj i prekur,
     * skaj i paprekur dhe ulje kostoje (invalidim global). Matet vecmas
     * mbushja fillestare e cache-it; nuk perfshihet kopjimi i grafit.
     */
    private record SkenarCache(String emri, Graf iRi, int idSkaji, boolean global) { }

    private static Graf zevendesoSkajin(Graf g,Rruge iRi) {
        Graf r=new Graf();
        for(Planet p:g.planetet())r.shtoPlanet(p);
        for(Rruge x:g.rruget())r.shtoRruge(x.id()==iRi.id()?iRi:x);
        for(ResursPlanet res:g.resurset())r.shtoResurs(res);
        return r;
    }

    private static void cacheSkenare(BufferedWriter out,Graf g,Path dosja,
            int nr,int warm,int reps,long seed)throws IOException {
        List<K> qs=kerkesat(g,nr,seed);
        Map<Integer,Integer> perdorim=new HashMap<>();
        for(K q:qs)
            for(int id:Dijkstra.gjejRrugen(g,q.a(),q.b(),q.profil()).idRrugeve())
                perdorim.merge(id,1,Integer::sum);
        Rruge kryesore=g.rruget().stream()
                .filter(Rruge::disponueshme).filter(r->perdorim.containsKey(r.id()))
                .sorted((a,b)->{
                    int c=Integer.compare(perdorim.get(b.id()),perdorim.get(a.id()));
                    return c!=0?c:Integer.compare(a.id(),b.id());
                }).findFirst().orElseThrow(()->new IllegalArgumentException(
                        "S'ka rruge aktive te perdorur nga kerkesat"));
        List<SkenarCache> skenaret=new ArrayList<>();
        skenaret.add(new SkenarCache("bllokim_perdorur",blloko(g,kryesore.id()),
                kryesore.id(),false));
        g.rruget().stream().filter(Rruge::disponueshme)
                .filter(r->!perdorim.containsKey(r.id()))
                .min(Comparator.comparingInt(Rruge::id))
                .ifPresent(r->skenaret.add(new SkenarCache(
                        "bllokim_paprekur",blloko(g,r.id()),r.id(),false)));
        Rruge meMire=new Rruge(kryesore.id(),kryesore.nga(),kryesore.te(),
                kryesore.distanca()*0.5,kryesore.koha(),kryesore.karburanti(),
                kryesore.rreziku(),kryesore.kapaciteti(),
                kryesore.besueshmeria(),true,kryesore.wormhole());
        skenaret.add(new SkenarCache("permiresim_global",
                zevendesoSkajin(g,meMire),kryesore.id(),true));
        for(SkenarCache sk:skenaret) {
            for(int rep=-warm;rep<reps;rep++) {
                CacheRrugesh c=new CacheRrugesh(g);
                long start=System.nanoTime();
                for(K q:qs)c.kerko(q.a(),q.b(),q.profil());
                long koheMbushje=System.nanoTime()-start;
                long miss0=c.statistika().misses(),nyje0=c.statistika().nyjeEksploruara();
                long nsS=0,nsP=0,nyjeS=0,nyjeP=0,misses=0;
                CacheRrugesh.Invalidim inv=null;
                List<RezultatRruge> selektive=null,tePlota=null;
                // Alternimi zbut ndikimin e rendit te varianteve te matjes.
                for(int radhe=0;radhe<2;radhe++) {
                    boolean selektiv=(radhe==0)==(rep%2==0);
                    if(selektiv) {
                        start=System.nanoTime();
                        inv=c.perditesoGraf(sk.iRi(),sk.idSkaji(),sk.global());
                        selektive=new ArrayList<>();
                        for(K q:qs)selektive.add(c.kerko(q.a(),q.b(),q.profil()));
                        nsS=System.nanoTime()-start;
                        misses=c.statistika().misses()-miss0;
                        nyjeS=c.statistika().nyjeEksploruara()-nyje0;
                    } else {
                        start=System.nanoTime();
                        tePlota=new ArrayList<>();
                        for(K q:qs)tePlota.add(Dijkstra.gjejRrugen(
                                sk.iRi(),q.a(),q.b(),q.profil()));
                        nsP=System.nanoTime()-start;
                        for(RezultatRruge r:tePlota)nyjeP+=r.nyjeEksploruara();
                    }
                }
                for(int j=0;j<qs.size();j++)perputhen(selektive.get(j),tePlota.get(j));
                if(inv.numri()!=misses || (sk.global() && inv.numri()!=qs.size())
                        || (sk.emri().equals("bllokim_paprekur") && inv.numri()!=0))
                    throw new IllegalStateException("Invalidim jokonsistent: "+sk.emri());
                if(rep>=0) {
                    int r=rep+1;
                    ruaj(out,"cache_skenare_"+sk.emri(),dosja,"mbushje_filles",r,
                            seed,g,qs.size(),koheMbushje,nyje0,miss0,qs.size());
                    ruaj(out,"cache_skenare_"+sk.emri(),dosja,"selektiv",r,
                            seed,g,qs.size(),nsS,nyjeS,misses,inv.numri());
                    ruaj(out,"cache_skenare_"+sk.emri(),dosja,"nga_zero",r,
                            seed,g,qs.size(),nsP,nyjeP,qs.size(),qs.size());
                }
            }
            System.out.printf("Skenari %s: %d/%d kerkesa te invaliduara; global=%s%n",
                    sk.emri(),sk.global()?qs.size():
                    (sk.emri().equals("bllokim_paprekur")?0:perdorim.get(kryesore.id())),
                    qs.size(),sk.global());
        }
        if(skenaret.size()==2)System.out.println(
                "Pa skaj aktiv te paperdorur; skenari bllokim_paprekur u anashkalua.");
        System.out.println("Kufizim: cache e ngrohte; mbushja matet vecmas; kopjimi"
                +" i grafit dhe planet e resurseve/misioneve nuk maten.");
    }

    private static void integrim(BufferedWriter out,Graf g,Path dosja,int warm,int reps,long seed)throws IOException {
        if(g.numriPlanetave()>200)throw new IllegalArgumentException("Integrimi F4/F5 kufizohet ne 200 planete; per Large perdor rruge/cache/knapsack");
        List<Anije> anije=LexuesCSV.lexoAnije(dosja.resolve("anijet.csv"),g);
        for(int i=-warm;i<reps;i++) {
            RezultatShperndarjeje urgent=null;
            boolean[] rend=i%2==0?new boolean[]{true,false}:new boolean[]{false,true};
            for(boolean urgjence:rend) {
                long t=System.nanoTime();RezultatShperndarjeje rr=urgjence?ShperndarjeGreedy.meUrgjence(g,7,2):ShperndarjeGreedy.baze(g,7,2);long ns=System.nanoTime()-t;
                if(urgjence)urgent=rr;
                if(i>=0)ruaj(out,"resurse",dosja,urgjence?"urgjence":"baze",i+1,seed,g,rr.planet().size(),ns,0,rr.kerkimeDijkstra(),rr.sasiaPlanifikuar());
            }
            for(boolean prioritet:rend) {
                long t=System.nanoTime();RezultatMisioneve rr=prioritet?PlanifikimMisioneve.mePrioritet(g,urgent,anije,7):PlanifikimMisioneve.sipasRadhes(g,urgent,anije,7);long ns=System.nanoTime()-t;
                if(i>=0) {
                    ruaj(out,"misione",dosja,prioritet?"prioritet":"radhe",i+1,seed,g,rr.misionet().size(),ns,0,0,rr.sasiaCaktuar());
                    var st=rr.statistikaAnijesh();
                    ruajStatistika(dosja,"misione",prioritet?"prioritet":"radhe",i+1,seed,
                            String.format(Locale.US,",,,%d,%d,%d,%d,%d,%.6f",st.potencial(),st.vizita(),st.pranuar(),st.refuzuar(),st.shmangur(),st.reduktimPct()));
                }
            }
        }
        System.out.println("Integrim: planet e Fazes 4 / oraret e Fazes 5; JO dergesa te kryera.");
    }
}
