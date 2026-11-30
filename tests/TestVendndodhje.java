import algoritme.MenaxhimVendndodhjesh;
import algoritme.RiplanifikimSelektiv;
import graf.Graf;
import java.util.List;
import model.Planet;
import model.ResursPlanet;
import model.Rruge;

public final class TestVendndodhje {
    private static int n;
    static void ok(boolean cond) { if (!cond) throw new AssertionError("Testi " + (n+1)); n++; }
    static void refuzo(Runnable r) { try { r.run(); throw new AssertionError("Duhej refuzuar"); } catch (IllegalArgumentException expected) { n++; } }
    static Planet p(int id, long pop) { return new Planet(id, id, id, pop, 2, 2, 2); }
    public static void main(String[] args) {
        Graf g = new Graf(); g.shtoPlanet(p(1, 100)); g.shtoPlanet(p(2, 200));
        g.shtoRruge(new Rruge(1, 1, 2, 5, 5, 5, 0.1, 100, 0.99, true));
        g.shtoResurs(new ResursPlanet(1, "USHQIM", 2, 1, 20, 50));
        g.shtoResurs(new ResursPlanet(2, "USHQIM", 1, 2, 20, 50));
        var r = new RiplanifikimSelektiv(g, List.of(), 7, 2);
        var m = new MenaxhimVendndodhjesh(r);
        ok(m.lloji(1) == MenaxhimVendndodhjesh.Lloji.PLANET);
        var para = r.shperndarja();
        r.kerkoRrugen(1,2,algoritme.KostoRruges.Profili.FURNIZIM);
        long humbje = r.statistikaCache().misses();
        m.ndryshoPopullsi(1, 250);
        ok(r.gjendjaGrafit().gjejPlanet(1).popullsia() == 250);
        ok(r.shperndarja() == para);
        r.kerkoRrugen(1,2,algoritme.KostoRruges.Profili.FURNIZIM);
        ok(r.statistikaCache().misses() == humbje);
        ok(g.gjejPlanet(1).popullsia() == 100);
        refuzo(() -> m.ndryshoPopullsi(1,-1));
        refuzo(() -> m.ndryshoPopullsi(99,1));
        refuzo(() -> m.shtoVendndodhje(p(1,0),MenaxhimVendndodhjesh.Lloji.KOLONI,List.of(),List.of()));
        refuzo(() -> m.shtoVendndodhje(p(3,1),MenaxhimVendndodhjesh.Lloji.STACION,List.of(),List.of()));
        m.shtoVendndodhje(p(3,0),MenaxhimVendndodhjesh.Lloji.STACION,List.of(),List.of());
        ok(m.lloji(3) == MenaxhimVendndodhjesh.Lloji.STACION);
        ok(r.gjendjaGrafit().numriPlanetave() == 3);
        refuzo(() -> m.ndryshoPopullsi(3, 1));
        refuzo(() -> m.shtoVendndodhje(p(4,10),MenaxhimVendndodhjesh.Lloji.KOLONI,
                List.of(new ResursPlanet(99,"USHQIM",1,1,1,10)),List.of()));
        ok(r.gjendjaGrafit().numriPlanetave() == 3);
        refuzo(() -> m.shtoVendndodhje(p(4,10),MenaxhimVendndodhjesh.Lloji.KOLONI,
                List.of(),List.of(new Rruge(4,1,2,1,1,1,0,10,1,true))));
        m.shtoVendndodhje(p(4,100),MenaxhimVendndodhjesh.Lloji.KOLONI,
                List.of(new ResursPlanet(4,"USHQIM",2,1,10,100)),
                List.of(new Rruge(4,1,4,3,3,3,0.1,100,0.98,true)));
        ok(m.lloji(4) == MenaxhimVendndodhjesh.Lloji.KOLONI);
        ok(r.gjendjaGrafit().gjejPlanet(4).lloji() == Planet.Lloji.KOLONI);
        ok(new MenaxhimVendndodhjesh(r).lloji(3) == MenaxhimVendndodhjesh.Lloji.STACION);
        ok(r.gjendjaGrafit().numriRrugeve() == 2);
        ok(r.gjendjaGrafit().gjejResurs(4,"USHQIM") != null);
        ok(r.statistikaCache().hyrjeNeCache() == 0);
        ok(g.numriPlanetave() == 2);
        ok(r.kerkoRrugen(1,4,algoritme.KostoRruges.Profili.FURNIZIM).idRrugeve().equals(List.of(4)));
        System.out.println("TE GJITHA TESTET E FAZES 11 KALUAN: " + n + "/" + n);
    }
}
