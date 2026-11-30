import graf.Dijkstra.RezultatRruge;
import algoritme.*;
import graf.*;
import model.*;
import java.nio.file.Path;
import java.util.*;

/** Testet e korrektesise; nuk masin shpejtesine. */
public class TestEksperimente {
    static int n=0;
    static void ok(boolean v,String msg){if(!v)throw new AssertionError(msg);n++;System.out.println("OK: "+msg);}
    static Planet p(int i){return new Planet(i,i,i,10,2,2,2);}
    static Rruge r(int id,int a,int b,int k,boolean active){return new Rruge(id,a,b,k,k,k,.1,100,.95,active);}
    static void njejte(RezultatRruge a,RezultatRruge b){if(a.uGjet()!=b.uGjet()||!a.idRrugeve().equals(b.idRrugeve())||Double.compare(a.kosto(),b.kosto())!=0)throw new AssertionError("Dijkstra i papershtatshem");}
    public static void main(String[] arg)throws Exception{
        Graf g=new Graf();for(int i=1;i<=4;i++)g.shtoPlanet(p(i));
        g.shtoRruge(r(1,1,2,1,true));g.shtoRruge(r(2,2,3,1,true));g.shtoRruge(r(3,1,3,9,true));g.shtoRruge(r(4,3,4,1,false));
        var profil=KostoRruges.Profili.FURNIZIM;
        var a=Dijkstra.gjejRrugen(g,1,3,profil,true);var b=Dijkstra.gjejRrugen(g,1,3,profil,false);
        ok(a.idRrugeve().equals(List.of(1,2)),"Rruga optimale 1-2-3");
        njejte(a,b);ok(true,"Me dhe pa ndalim: e njejta rruge");
        ok(Dijkstra.gjejRrugen(g,1,2,profil,true).nyjeEksploruara()<Dijkstra.gjejRrugen(g,1,2,profil,false).nyjeEksploruara(),"Ndalimi i hershem ul nyjet ne rastin e afert");
        ok(!Dijkstra.gjejRrugen(g,1,4,profil,false).uGjet(),"Rruga e bllokuar refuzohet");
        ok(!Dijkstra.gjejRrugen(g,3,1,profil,true).uGjet(),"Respektohet drejtimi");
        ok(Dijkstra.gjejRrugen(g,2,2,profil,true).kosto()==0,"Burimi i njejte me destinacionin");
        for(var p:KostoRruges.Profili.values())for(int i=1;i<=4;i++)for(int j=1;j<=4;j++){
            var original=Dijkstra.gjejRrugen(g,i,j,p);
            njejte(original,Dijkstra.gjejRrugen(g,i,j,p,true));
            njejte(original,Dijkstra.gjejRrugen(g,i,j,p,false));
        }
        ok(true,"48 kerkesa per 3 profile perputhen me Dijkstra standard");
        CacheRrugesh cache=new CacheRrugesh(g);
        cache.kerko(1,3,profil);cache.kerko(1,4,profil);cache.kerko(2,3,profil);
        ok(cache.statistika().hyrjeNeCache()==3,"Tre kerkesa ne cache");
        Graf ndryshuar=new Graf();for(var p:g.planetet())ndryshuar.shtoPlanet(p);
        for(var r:g.rruget())ndryshuar.shtoRruge(r.id()==2?r(2,2,3,1,false):r);
        ok(cache.perditesoGraf(ndryshuar,2,false).numri()==2,"Invalidim selektiv i dy kerkesave");
        njejte(cache.kerko(1,3,profil),Dijkstra.gjejRrugen(ndryshuar,1,3,profil));
        ok(true,"Cache pas invalidimit jep rrugen e sakte");
        ok(cache.perditesoGraf(g,2,true).global(),"Hapja kerkon invalidim global");
        Random rng=new Random(2026);int total=0;
        for(int s=0;s<30;s++){
            Graf gr=new Graf();for(int i=1;i<=10;i++)gr.shtoPlanet(p(i));
            int id=1;for(int i=1;i<=10;i++)for(int j=1;j<=10;j++)if(i!=j && rng.nextDouble()<.23)gr.shtoRruge(r(id++,i,j,1+rng.nextInt(10),rng.nextDouble()<.9));
            for(int k=0;k<40;k++){
                int from=1+rng.nextInt(10),to=1+rng.nextInt(10);
                var prof=KostoRruges.Profili.values()[rng.nextInt(3)];
                var original=Dijkstra.gjejRrugen(gr,from,to,prof);
                njejte(original,Dijkstra.gjejRrugen(gr,from,to,prof,true));
                njejte(original,Dijkstra.gjejRrugen(gr,from,to,prof,false));total++;
            }
        }
        ok(total==1200,"1200 kerkesa te perseritshme me seed 2026");
        var lista=List.of(new Infrastrukture(1,1,"A",4,60,60,60,60,1),new Infrastrukture(2,1,"B",5,80,80,80,80,1),new Infrastrukture(3,1,"C",5,65,65,65,65,1));
        var dp=Knapsack.dp(lista,9);var greedy=Knapsack.greedy(lista,9);
        ok(dp.kostoPerdorur()<=9 && greedy.kostoPerdorur()<=9,"Buxheti i Knapsack respektohet");
        ok(dp.pike10()>=greedy.pike10(),"DP nuk mund te jete me i dobet se Greedy");
        Graf orig=LexuesCSV.lexoGraf(Path.of("data","test5"));
        ok(orig.numriPlanetave()==5,"Dataset-i ekzistues lexohet");
        for(int i=1;i<=5;i++)for(int j=1;j<=5;j++)for(var pr:KostoRruges.Profili.values())njejte(Dijkstra.gjejRrugen(orig,i,j,pr),Dijkstra.gjejRrugen(orig,i,j,pr,false));
        ok(true,"75 kerkesa test5 perputhen me Dijkstra standard");
        // Prova te vecanta te kontributit: invalidimi selektiv, rasti pa efekt,
        // dhe permiresimi qe detyron ri-kerkimin global.
        CacheRrugesh c2=new CacheRrugesh(g);
        c2.kerko(1,3,profil); c2.kerko(1,4,profil); c2.kerko(2,3,profil);
        Graf paSkajTePaperdorur=new Graf();
        for(var planet:g.planetet())paSkajTePaperdorur.shtoPlanet(planet);
        for(var sk:g.rruget())paSkajTePaperdorur.shtoRruge(sk.id()==3?r(3,1,3,9,false):sk);
        var paNdikim=c2.perditesoGraf(paSkajTePaperdorur,3,false);
        ok(paNdikim.numri()==0 && !paNdikim.global(),"Skaj i paperdorur: zero invalidime");
        long paraHits=c2.statistika().hits();
        njejte(c2.kerko(1,3,profil),Dijkstra.gjejRrugen(paSkajTePaperdorur,1,3,profil));
        njejte(c2.kerko(1,4,profil),Dijkstra.gjejRrugen(paSkajTePaperdorur,1,4,profil));
        njejte(c2.kerko(2,3,profil),Dijkstra.gjejRrugen(paSkajTePaperdorur,2,3,profil));
        ok(c2.statistika().hits()==paraHits+3,"Skaj i paperdorur: te tre kerkimet jane hits");
        Graf pasBllokimit=new Graf();
        for(var planet:g.planetet())pasBllokimit.shtoPlanet(planet);
        for(var sk:g.rruget())pasBllokimit.shtoRruge(sk.id()==2?r(2,2,3,1,false):sk);
        CacheRrugesh c3=new CacheRrugesh(g);
        c3.kerko(1,3,profil); c3.kerko(1,4,profil); c3.kerko(2,3,profil);
        var invalidim=c3.perditesoGraf(pasBllokimit,2,false);
        ok(invalidim.numri()==2 && !invalidim.global(),"Skaj i perdorur: invalidohen dy nga tri kerkesa");
        long paraMiss=c3.statistika().misses();
        njejte(c3.kerko(1,4,profil),Dijkstra.gjejRrugen(pasBllokimit,1,4,profil));
        ok(c3.statistika().misses()==paraMiss,"Rezultati pa rruge ruhet pas perkeqesimit");
        njejte(c3.kerko(1,3,profil),Dijkstra.gjejRrugen(pasBllokimit,1,3,profil));
        njejte(c3.kerko(2,3,profil),Dijkstra.gjejRrugen(pasBllokimit,2,3,profil));
        ok(c3.statistika().misses()==paraMiss+2,"Dy kerkesa rillogariten saktesisht");
        Graf meKostoTeUlur=new Graf();
        for(var planet:g.planetet())meKostoTeUlur.shtoPlanet(planet);
        for(var sk:g.rruget())meKostoTeUlur.shtoRruge(sk.id()==3?
                new Rruge(3,1,3,0.1,0.1,0.1,0.1,100,0.95,true):sk);
        CacheRrugesh c4=new CacheRrugesh(g);
        c4.kerko(1,3,profil); c4.kerko(1,4,profil); c4.kerko(2,3,profil);
        var globale=c4.perditesoGraf(meKostoTeUlur,3,true);
        ok(globale.global() && globale.numri()==3,"Permiresimi i kostos invalidon globalisht");
        njejte(c4.kerko(1,3,profil),Dijkstra.gjejRrugen(meKostoTeUlur,1,3,profil));
        ok(c4.statistika().hyrjeNeCache()==1,"Cache mbushet perseri pas invalidimit global");
        // Matje shkallezueshmerie ne proces te vecante, me kufij te sakte.
        Path csvMatje=java.nio.file.Files.createTempFile("chronos-test-shkallezueshmeri-", ".csv");
        try {
            Path d=Path.of("data","test5");
            boolean refuzuar=false;
            try {new MatjeShkallezueshmerie.Parametra("gabim",d,10,256,24,100,10,2026,csvMatje);}
            catch(IllegalArgumentException e){refuzuar=true;}
            ok(refuzuar,"Matja refuzon variant te panjohur");
            refuzuar=false;
            try {new MatjeShkallezueshmerie.Parametra("rruge",d,10,64,24,100,10,2026,csvMatje);}
            catch(IllegalArgumentException e){refuzuar=true;}
            ok(refuzuar,"Matja refuzon kufi heap-i nen 128 MiB");
            refuzuar=false;
            try {new MatjeShkallezueshmerie.Parametra("integruar",d,10,256,Double.NaN,100,10,2026,csvMatje);}
            catch(IllegalArgumentException e){refuzuar=true;}
            ok(refuzuar,"Matja refuzon kohe simulimi NaN");
            var pr=new MatjeShkallezueshmerie.Parametra("rruge",d,15,256,24,100,12,2026,csvMatje);
            var rruge=MatjeShkallezueshmerie.mat(pr);
            ok(rruge.status().equals("OK"),"Dijkstra matet ne JVM te izoluar");
            ok(rruge.dijkstra()==12 && rruge.nyje()>0,
                    "Kerkesat e Dijkstra dhe nyjet e eksploruara maten");
            ok(Double.isNaN(rruge.score()) && rruge.heapPik()>0,
                    "Matja e rrugeve nuk shpik score faktik dhe regjistron heap");
            var pi=new MatjeShkallezueshmerie.Parametra("integruar",d,15,256,24,100,12,2026,csvMatje);
            var integruar=MatjeShkallezueshmerie.mat(pi);
            ok(integruar.status().equals("OK"),"Simulimi kronologjik matet ne JVM te izoluar");
            ok(integruar.perfunduara()>0 && integruar.score()>=0 && integruar.score()<=100,
                    "Matja e integruar ruan misionet dhe CivilizationScore faktik");
            ok(integruar.dijkstra()>0 && integruar.nyje()>0, "Matja e integruar raporton te gjitha kerkimet dhe nyjet");
            var pg=new MatjeShkallezueshmerie.Parametra("integruar_grupuar",d,15,256,24,100,12,2026,csvMatje);
            var grupuar=MatjeShkallezueshmerie.mat(pg);
            ok(grupuar.status().equals("OK") && grupuar.heapPik()>0,
                    "Matja e grupuar ruan rezultatin dhe heap-in");
            ok(grupuar.riplanifikime()>0 && grupuar.score()>=0 && grupuar.score()<=100,
                    "Matja e grupuar ruan score dhe ri-planifikimet");
            var rreshtat=java.nio.file.Files.readAllLines(csvMatje);
            ok(rreshtat.size()==4 && rreshtat.get(0).contains("kohaTotaleSekonda")
                    && rreshtat.get(1).contains("\"rruge\"")
                    && rreshtat.get(2).contains("\"integruar\"")
                    && rreshtat.get(3).contains("\"integruar_grupuar\""),
                    "CSV ruan veçmas matjen e algoritmit dhe simulimin e integruar");
        } finally {java.nio.file.Files.deleteIfExists(csvMatje);}
        System.out.println("TE GJITHA TESTET E EKSPERIMENTEVE KALUAN: "+n+"/"+n);
    }
}
