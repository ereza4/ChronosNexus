import algoritme.*;
import graf.*;
import java.nio.file.Path;
import java.util.*;
import model.*;

public final class TestSimulimEkzekutimi {
    private static int teste;
    private static void ok(boolean b, String mesazh) {
        teste++;
        if (!b) throw new AssertionError(mesazh);
    }
    private static void gabim(Runnable r) {
        boolean ndodhi = false;
        try { r.run(); } catch (IllegalArgumentException e) { ndodhi = true; }
        ok(ndodhi, "Duhej refuzuar");
    }
    private static Graf graf(long stokNga, long stokTe, long kapTe) {
        Graf g = new Graf();
        g.shtoPlanet(new Planet(1, 0, 0, 100, 2, 2, 5));
        g.shtoPlanet(new Planet(2, 1, 1, 100, 2, 2, 5));
        g.shtoRruge(new Rruge(1, 1, 2, 10, 2, 3, 0, 100, 1, true));
        g.shtoResurs(new ResursPlanet(1, "USHQIM", 0, 0, stokNga, 100));
        g.shtoResurs(new ResursPlanet(2, "USHQIM", 0, 0, stokTe, kapTe));
        return g;
    }
    private static Anije anije() {
        return new Anije(1, 1, 100, 10, 10, 1, 0, 1, 5, Set.of("USHQIM"));
    }
    private static RezultatMisioneve plan(long sasia, double nisje, double mb) {
        var t = new PlanTransferimi(1, 2, "USHQIM", sasia,
                List.of(1, 2), List.of(1), 1, 2, 1);
        var m = new Mision(1, t, 5, 20, false);
        var c = new CaktimMisioni(m, 1, nisje, mb, 3, (mb - nisje) * 5, 1);
        return new RezultatMisioneve("TEST", List.of(m), List.of(c), Map.of());
    }
    public static void main(String[] args) throws Exception {
        var g = graf(20, 2, 30);
        var a = List.of(anije());
        var p = plan(8, 0, 2);
        var para = SimulimEkzekutimi.ekzekuto(g, a, p, 0);
        ok(para.numero("NE_UDHETIM") == 1, "Nisja ne t=0");
        ok(para.njesiDorezuara() == 0, "Nisja nuk eshte dorezim");
        ok(para.stokuFinal().get("1:USHQIM") == 12, "Stoku ne nisje");
        ok(para.stokuFinal().get("2:USHQIM") == 2, "Stoku ne destinacion para mberritjes");
        var fund = SimulimEkzekutimi.ekzekuto(g, a, p, 2);
        ok(fund.numero("PERFUNDUAR") == 1, "Mision i perfunduar");
        ok(fund.njesiDorezuara() == 8 && fund.njesiHumbura() == 0, "Konservim sasie");
        ok(fund.stokuFinal().get("2:USHQIM") == 10, "Stoku pas mberritjes");
        ok(fund.karburantPerdorur() == 3 && fund.kostoOperative() == 10, "Shpenzime faktike");
        ok(g.gjejResurs(1, "USHQIM").stoku() == 20 && g.gjejResurs(2, "USHQIM").stoku() == 2,
                "Grafi origjinal nuk ndryshon");
        ok(a.get(0).karburantiAktual() == 10, "Anija origjinale nuk ndryshon");
        ok(SimulimEkzekutimi.ekzekuto(g, a, p, 1).numero("NE_UDHETIM") == 1,
                "Mision ne udhetim");
        ok(SimulimEkzekutimi.ekzekuto(g, a, plan(8, 4, 6), 3).numero("CAKTUAR") == 1,
                "Nisje ne te ardhmen");
        var paStok = SimulimEkzekutimi.ekzekuto(graf(4, 2, 30), a, p, 8);
        ok(paStok.numero("SHTYRE") == 1 && paStok.njesiDorezuara() == 0,
                "Stoku i pamjaftueshem");
        ok(paStok.karburantPerdorur() == 0, "Pa nisje nuk konsumohet karburant");
        var paMagazine = SimulimEkzekutimi.ekzekuto(graf(20, 8, 10), a, p, 8);
        ok(paMagazine.numero("DESHTUAR") == 1 && paMagazine.njesiHumbura() == 8,
                "Magazina e mbushur dhe humbja");
        ok(paMagazine.stokuFinal().get("2:USHQIM") == 8, "Magazina nuk tejkalohet");
        var paKarburant = new Anije(1, 1, 100, 1, 10, 1, 0, 1, 5, Set.of("USHQIM"));
        ok(SimulimEkzekutimi.ekzekuto(g, List.of(paKarburant), p, 4).numero("SHTYRE") == 1,
                "Pa karburant");
        var vendGabim = new Anije(1, 2, 100, 10, 10, 1, 0, 1, 5, Set.of("USHQIM"));
        ok(SimulimEkzekutimi.ekzekuto(g, List.of(vendGabim), p, 4).numero("SHTYRE") == 1,
                "Pozicion i gabuar");
        var eShtyre = new RezultatMisioneve("TEST", p.misionet(), List.of(), Map.of(1, "pa anije"));
        ok(SimulimEkzekutimi.ekzekuto(g, a, eShtyre, 6).numero("SHTYRE") == 1,
                "Shtyrjet e planifikuesit ruhen");
        gabim(() -> SimulimEkzekutimi.ekzekuto(g, a, p, -1));
        gabim(() -> SimulimEkzekutimi.ekzekuto(g, a, p, Double.NaN));
        gabim(() -> SimulimEkzekutimi.ekzekuto(g, List.of(), p, 2));
        // Regresion me dataset real: planifikimi dhe simulimi nuk ndryshojne grafikun.
        var real = LexuesIDhenave.lexo(Path.of("data/test5"));
        var anijet = LexuesAnijesh.lexo(Path.of("data/test5/anijet.csv"), real);
        var shperndarja = ShperndarjeGreedy.meUrgjence(real, 7, 2);
        var misionet = PlanifikimMisioneve.mePrioritet(real, shperndarja, anijet, 7);
        var ekzekutim = SimulimEkzekutimi.ekzekuto(real, anijet, misionet, 168);
        ok(ekzekutim.statuset().size() == misionet.misionet().size(), "Status per secilin mision");
        ok(ekzekutim.njesiDorezuara() + ekzekutim.njesiHumbura()
                <= misionet.sasiaCaktuar(), "Pa sasira te shpikura");
        ok(misionet.sasiaCaktuar() == 560, "Regresion i Fazes 5");
        System.out.println("TE GJITHA TESTET E SIMULIMIT KALUAN: " + teste + "/" + teste);
    }
}
