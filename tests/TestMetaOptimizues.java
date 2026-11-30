import algoritme.*;
import graf.*;
import model.*;
import java.util.*;
import java.nio.file.*;

public final class TestMetaOptimizues {
    private static int n;
    private static void ok(boolean v, String s) {
        if (!v) throw new AssertionError(s);
        n++; System.out.println("OK: " + s);
    }
    public static void main(String[] args) throws Exception {
        Path d = Path.of("data/test5");
        Graf g = LexuesCSV.lexoGraf(d);
        var a = LexuesCSV.lexoAnije(d.resolve("anijet.csv"), g);
        var p = LexuesCSV.lexoInfrastrukture(d.resolve("infrastruktura.csv"), d.resolve("planetet.csv"));
        var m = new MetaOptimizues(64);
        ok(m.investo(p,100).equals(Knapsack.dp(p,100)), "DP adaptiv identik me DP manual");
        var zero = new MetaOptimizues(0);
        ok(zero.investo(p,100).equals(Knapsack.greedy(p,100)), "Greedy kur nuk ka buxhet DP");
        ok(m.investo(p,Integer.MAX_VALUE).gjendjeDP()==0, "Buxhet ekstrem pa alokim DP");
        ok(m.urgjence(g,7,2), "Mungesa kritike zgjedh urgjencen");
        ok(!m.urgjence(new Graf(),7,2), "Pa mungesa zgjedh bazen");
        ok(m.prioritet(2,List.of(),1), "Konkurrenca zgjedh prioritetin");
        ok(!m.prioritet(1,List.of(),2), "Pa konkurrence zgjedh radhen");
        var k = new KerkeseMisioni(88,1,2,"USHQIM",1,24,10);
        ok(m.prioritet(0,List.of(k),10), "Afati urgjent zgjedh prioritetin");
        ok(m.profili(k)==KostoRruges.Profili.EMERGJENCE, "Profil emergjence");
        ok(m.profili(new KerkeseMisioni(89,1,2,"USHQIM",1,48,5))==KostoRruges.Profili.FURNIZIM, "Profil furnizim");
        ok(m.profili(new KerkeseMisioni(90,1,2,"USHQIM",1,48,1))==KostoRruges.Profili.NORMAL, "Profil normal");
        var c = new RiplanifikimSelektiv(g,a,7,2,List.of(k),m);
        int id = g.rruget().stream().filter(Rruge::disponueshme).findFirst().orElseThrow().id();
        c.perpuno(NgjarjeGalaktike.blloko(id));
        ok(m.vendimet().containsKey("RIPLAN_SELEKTIV:perkeqesim"), "Bllokim selektiv");
        c.perpuno(NgjarjeGalaktike.hap(id));
        ok(m.vendimet().containsKey("RIPLAN_GLOBAL:permiresim"), "Hapje globale");
        ok(g.gjejRruge(id).disponueshme(), "Grafi origjinal ruhet");
        var manual = SimulimEkzekutimi.ekzekutoIntegruar(g,a,7,2,Knapsack.dp(p,100),List.of(),24);
        var auto = SimulimEkzekutimi.ekzekutoAdaptiv(g,a,7,2,m.investo(p,100),List.of(),List.of(),24,false,null,null,m);
        ok(auto.ekzekutimi().njesiDorezuara()==manual.ekzekutimi().njesiDorezuara(), "Test5 ruan dorezimet");
        ok(auto.ekzekutimi().stokuFinal().values().stream().allMatch(x->x>=0), "Stoku fizik jonegativ");
        ok(m.vendimet().getOrDefault("RRUGE_EMERGJENCE:afat_prioritet_rendesi",0L)>1, "Profili perdoret ne planifikim real");
        boolean refuzoi=false; try { new MetaOptimizues(-1); } catch(IllegalArgumentException e){refuzoi=true;}
        ok(refuzoi,"Kufi negativ refuzohet");
        System.out.println("TE GJITHA TESTET META KALUAN: "+n+"/"+n);
    }
}
