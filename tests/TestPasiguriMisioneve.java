import algoritme.*;
import graf.*;
import java.nio.file.Path;
import java.util.*;
import model.*;

public final class TestPasiguriMisioneve {
    private static int teste;
    private static void ok(boolean b, String msg) {
        teste++;
        if (!b) throw new AssertionError(msg);
    }
    private static void gabim(Runnable r) {
        boolean hodhi = false;
        try { r.run(); } catch (IllegalArgumentException e) { hodhi = true; }
        ok(hodhi, "Duhej refuzuar");
    }
    private static Graf graf() {
        Graf g = new Graf();
        for (int id = 1; id <= 3; id++) {
            g.shtoPlanet(new Planet(id, id, id, 100, 2, 2, 5));
            g.shtoResurs(new ResursPlanet(id, "USHQIM", 0, 0, id == 1 ? 30 : 0, 100));
        }
        g.shtoRruge(new Rruge(1, 1, 2, 10, 2, 3, 0, 100, 1, true));
        g.shtoRruge(new Rruge(2, 2, 3, 10, 2, 3, 0, 100, 1, true));
        return g;
    }
    private static Anije anije() {
        return new Anije(1, 1, 100, 12, 12, 1, 0, 1, 5, Set.of("USHQIM"));
    }
    private static CaktimMisioni caktim(int id, int nga, int te, double nisje,
            double mberritje, boolean strikt, double afati, double besueshmeri) {
        var t = new PlanTransferimi(nga, te, "USHQIM", 8, List.of(nga, te),
                List.of(nga), 1, 2, 1);
        var m = new Mision(id, t, 5, afati, strikt);
        return new CaktimMisioni(m, 1, nisje, mberritje, 3, 10, besueshmeri);
    }
    private static RezultatMisioneve plan(CaktimMisioni... cs) {
        List<Mision> ms = Arrays.stream(cs).map(CaktimMisioni::mision).toList();
        return new RezultatMisioneve("TEST", ms, List.of(cs), Map.of());
    }
    public static void main(String[] args) throws Exception {
        var g = graf();
        var anijet = List.of(anije());
        var c = caktim(1, 1, 2, 0, 2, false, 10, 1);
        var p = plan(c);
        var origj = SimulimEkzekutimi.ekzekuto(g, anijet, p, 20);
        var bosh = SimulimEkzekutimi.ekzekuto(g, anijet, p, 20, Map.of());
        ok(origj.equals(bosh), "Pa ndikim ruhet identik Faza 9");
        var meVonese = Map.of(1, new NdikimPasigurie(3, false));
        var para = SimulimEkzekutimi.ekzekuto(g, anijet, p, 2, meVonese);
        ok(para.numero("NE_UDHETIM") == 1, "Vonesa mban misionin ne udhetim");
        ok(para.njesiDorezuara() == 0, "Pa dorezim para mbërritjes");
        var pas = SimulimEkzekutimi.ekzekuto(g, anijet, p, 5, meVonese);
        ok(pas.numero("PERFUNDUAR") == 1, "Dorezim pas voneses");
        ok(pas.njesiDorezuara() == 8, "Sasia e sakte");
        ok(pas.karburantPerdorur() == 3, "Karburanti ne nisje");
        var deshtim = SimulimEkzekutimi.ekzekuto(g, anijet, p, 5,
                Map.of(1, new NdikimPasigurie(0, true)));
        ok(deshtim.numero("DESHTUAR") == 1, "Deshtimi i udhetimit");
        ok(deshtim.njesiHumbura() == 8 && deshtim.njesiDorezuara() == 0,
                "Humbja e ngarkeses");
        ok(deshtim.stokuFinal().get("2:USHQIM") == 0, "Deshtimi nuk shton stok");
        var strikt = plan(caktim(1, 1, 2, 0, 2, true, 3, 1));
        var vone = SimulimEkzekutimi.ekzekuto(g, anijet, strikt, 5, meVonese);
        ok(vone.numero("DESHTUAR") == 1, "Afati strikt humbet");
        ok(vone.njesiHumbura() == 8, "Afati strikt shkakton humbje ne model");
        var neAfat = SimulimEkzekutimi.ekzekuto(g, anijet, strikt, 3,
                Map.of(1, new NdikimPasigurie(1, false)));
        ok(neAfat.numero("PERFUNDUAR") == 1, "Barazia me afatin pranohet");
        var dy = plan(c, caktim(2, 2, 3, 2, 4, false, 10, 1));
        var zinxhir = SimulimEkzekutimi.ekzekuto(g, anijet, dy, 10,
                Map.of(1, new NdikimPasigurie(1, false)));
        ok(zinxhir.numero("SHTYRE") == 1, "Vonesa pengon nisjen e zinxhirit");
        ok(zinxhir.numero("PERFUNDUAR") == 1, "Misioni i pare perfundon");
        var iDemtuar = SimulimEkzekutimi.ekzekuto(g, anijet, dy, 10,
                Map.of(1, new NdikimPasigurie(0, true)));
        ok(iDemtuar.numero("SHTYRE") == 1, "Anija e deshtuar nuk riperdoret");
        ok(iDemtuar.numero("DESHTUAR") == 1, "Misioni i pare deshton");
        var gen1 = PasiguriMisioneve.gjenero(List.of(c, dy.caktimet().get(1)), 2026, 4);
        var gen2 = PasiguriMisioneve.gjenero(List.of(dy.caktimet().get(1), c), 2026, 4);
        ok(gen1.equals(gen2), "Seed dhe ID japin pavaresi nga renditja");
        ok(gen1.equals(PasiguriMisioneve.gjenero(List.of(c, dy.caktimet().get(1)), 2026, 4)),
                "Seed i njejte jep skenar identik");
        ok(PasiguriMisioneve.gjenero(List.of(c), 1, 0).get(1).vonesaOre() == 0,
                "Vonesa maksimale zero");
        var sigurt = PasiguriMisioneve.gjenero(List.of(c), 2026, 1).get(1);
        ok(!sigurt.deshton(), "Besueshmeria 1 garanton sukses");
        var paBesim = caktim(1, 1, 2, 0, 2, false, 10, 0);
        ok(PasiguriMisioneve.gjenero(List.of(paBesim), 2026, 1).get(1).deshton(),
                "Besueshmeria zero garanton deshtim");
        ok(sigurt.vonesaOre() >= 0 && sigurt.vonesaOre() <= 1, "Vonesa ne kufij");
        gabim(() -> new NdikimPasigurie(-1, false));
        gabim(() -> new NdikimPasigurie(Double.NaN, false));
        gabim(() -> PasiguriMisioneve.gjenero(List.of(c), 1, -1));
        gabim(() -> PasiguriMisioneve.gjenero(List.of(c), 1, Double.POSITIVE_INFINITY));
        gabim(() -> PasiguriMisioneve.gjenero(List.of(c, c), 1, 2));
        gabim(() -> PasiguriMisioneve.gjenero(Arrays.asList(c, null), 1, 1));
        gabim(() -> SimulimEkzekutimi.ekzekuto(g, anijet, p, 5,
                Map.of(2, new NdikimPasigurie(0, false))));
        ok(SimulimEkzekutimi.ekzekuto(g, anijet, p, 5,
                Map.of(1, new NdikimPasigurie(Double.MAX_VALUE, false)))
                .numero("NE_UDHETIM") == 1, "Vonesa shume e madhe mbetet e vlefshme");
        ok(g.gjejResurs(1, "USHQIM").stoku() == 30,
                "Grafi origjinal nuk ndryshon");
        ok(anijet.get(0).karburantiAktual() == 12,
                "Anija origjinale nuk ndryshon");
        var real = LexuesIDhenave.lexo(Path.of("data/test5"));
        var flota = LexuesAnijesh.lexo(Path.of("data/test5/anijet.csv"), real);
        var shperndarja = ShperndarjeGreedy.meUrgjence(real, 7, 2);
        var plani = PlanifikimMisioneve.mePrioritet(real, shperndarja, flota, 7);
        var ndikime = PasiguriMisioneve.gjenero(plani.caktimet(), 2026, 4);
        var rezultat = SimulimEkzekutimi.ekzekuto(real, flota, plani, 168, ndikime);
        ok(rezultat.njesiDorezuara() + rezultat.njesiHumbura() <= plani.sasiaCaktuar(),
                "Dataset real: sasia nuk krijohet");
        ok(rezultat.statuset().size() == plani.misionet().size(),
                "Dataset real: status per te gjithe");
        System.out.println("TE GJITHA TESTET E PASIGURISE KALUAN: " + teste + "/" + teste);
    }
}
