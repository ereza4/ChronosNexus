import algoritme.*;
import graf.*;
import model.*;
import java.nio.file.Path;
import java.util.*;

/** Testet e korrektesise; nuk masin shpejtesine. */
public class TestFaza7 {
    static int n=0;
    static void ok(boolean v,String msg){if(!v)throw new AssertionError(msg);n++;System.out.println("OK: "+msg);}
    static Planet p(int i){return new Planet(i,i,i,10,2,2,2);}
    static Rruge r(int id,int a,int b,int k,boolean active){return new Rruge(id,a,b,k,k,k,.1,100,.95,active);}
    static void njejte(RezultatRruge a,RezultatRruge b){if(a.uGjet()!=b.uGjet()||!a.idRrugeve().equals(b.idRrugeve())||Double.compare(a.kosto(),b.kosto())!=0)throw new AssertionError("Dijkstra i papershtatshem");}
    public static void main(String[] arg)throws Exception{
        Graf g=new Graf();for(int i=1;i<=4;i++)g.shtoPlanet(p(i));
        g.shtoRruge(r(1,1,2,1,true));g.shtoRruge(r(2,2,3,1,true));g.shtoRruge(r(3,1,3,9,true));g.shtoRruge(r(4,3,4,1,false));
        var profil=KostoRruges.Profili.FURNIZIM;
        var a=DijkstraEksperimental.kerko(g,1,3,profil,true);var b=DijkstraEksperimental.kerko(g,1,3,profil,false);
        ok(a.idRrugeve().equals(List.of(1,2)),"Rruga optimale 1-2-3");
        njejte(a,b);ok(true,"Me dhe pa ndalim: e njejta rruge");
        ok(DijkstraEksperimental.kerko(g,1,2,profil,true).nyjeEksploruara()<DijkstraEksperimental.kerko(g,1,2,profil,false).nyjeEksploruara(),"Ndalimi i hershem ul nyjet ne rastin e afert");
        ok(!DijkstraEksperimental.kerko(g,1,4,profil,false).uGjet(),"Rruga e bllokuar refuzohet");
        ok(!DijkstraEksperimental.kerko(g,3,1,profil,true).uGjet(),"Respektohet drejtimi");
        ok(DijkstraEksperimental.kerko(g,2,2,profil,true).kosto()==0,"Burimi i njejte me destinacionin");
        for(var p:KostoRruges.Profili.values())for(int i=1;i<=4;i++)for(int j=1;j<=4;j++){
            var original=Dijkstra.gjejRrugen(g,i,j,p);
            njejte(original,DijkstraEksperimental.kerko(g,i,j,p,true));
            njejte(original,DijkstraEksperimental.kerko(g,i,j,p,false));
        }
        ok(true,"48 kerkesa per 3 profile perputhen me Fazen 2");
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
                njejte(original,DijkstraEksperimental.kerko(gr,from,to,prof,true));
                njejte(original,DijkstraEksperimental.kerko(gr,from,to,prof,false));total++;
            }
        }
        ok(total==1200,"1200 kerkesa te perseritshme me seed 2026");
        var lista=List.of(new Infrastrukture(1,1,"A",4,60,60,60,60,1),new Infrastrukture(2,1,"B",5,80,80,80,80,1),new Infrastrukture(3,1,"C",5,65,65,65,65,1));
        var dp=KnapsackDP.zgjidh(lista,9);var greedy=KnapsackGreedy.zgjidh(lista,9);
        ok(dp.kostoPerdorur()<=9 && greedy.kostoPerdorur()<=9,"Buxheti i Knapsack respektohet");
        ok(dp.pike10()>=greedy.pike10(),"DP nuk mund te jete me i dobet se Greedy");
        Graf orig=LexuesIDhenave.lexo(Path.of("data","test5"));
        ok(orig.numriPlanetave()==5,"Dataset-i ekzistues lexohet");
        for(int i=1;i<=5;i++)for(int j=1;j<=5;j++)for(var pr:KostoRruges.Profili.values())njejte(Dijkstra.gjejRrugen(orig,i,j,pr),DijkstraEksperimental.kerko(orig,i,j,pr,false));
        ok(true,"75 kerkesa test5 perputhen me Fazen 2");
        System.out.println("TE GJITHA TESTET E FAZES 7 KALUAN: "+n+"/"+n);
    }
}
