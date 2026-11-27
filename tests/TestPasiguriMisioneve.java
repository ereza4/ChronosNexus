import algoritme.PlanifikimMisioneve.RezultatMisioneve;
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
        var real = LexuesCSV.lexoGraf(Path.of("data/test5"));
        var flota = LexuesCSV.lexoAnije(Path.of("data/test5/anijet.csv"), real);
        var shperndarja = ShperndarjeGreedy.meUrgjence(real, 7, 2);
        var plani = PlanifikimMisioneve.mePrioritet(real, shperndarja, flota, 7);
        var ndikime = PasiguriMisioneve.gjenero(plani.caktimet(), 2026, 4);
        var rezultat = SimulimEkzekutimi.ekzekuto(real, flota, plani, 168, ndikime);
        ok(rezultat.njesiDorezuara() + rezultat.njesiHumbura() <= plani.sasiaCaktuar(),
                "Dataset real: sasia nuk krijohet");
        ok(rezultat.statuset().size() == plani.misionet().size(),
                "Dataset real: status per te gjithe");
        // Monte Carlo: statistika, skenare te ciftuara dhe ruajtja ne CSV.
        var st = MatjePasigurie.statistika(new double[] {0, 10});
        ok(Math.abs(st.mesatare() - 5) < 1e-12, "Mesatarja e kampionit");
        ok(Math.abs(st.devijimiStandard() - Math.sqrt(50)) < 1e-12,
                "Devijimi standard kampionor (n-1)");
        ok(st.p05() == 0 && st.p50() == 5 && st.p95() == 10,
                "Percentilat P05/P50/P95");
        ok(Double.isNaN(st.ci95Poshte()) && Double.isNaN(st.ci95Siper()),
                "IC 95% nuk raportohet per n<30");
        double[] paVariacion = new double[30];
        Arrays.fill(paVariacion, 8);
        var stSigurt = MatjePasigurie.statistika(paVariacion);
        ok(stSigurt.mesatare() == 8 && stSigurt.devijimiStandard() == 0,
                "Mesatarja dhe SD pa variacion");
        ok(stSigurt.ci95Poshte() == 8 && stSigurt.ci95Siper() == 8,
                "IC 95% zero kur te gjitha kampionet jane te njejta");
        gabim(() -> MatjePasigurie.statistika(new double[]{1}));
        gabim(() -> MatjePasigurie.statistika(new double[]{1, Double.NaN}));
        gabim(() -> MatjePasigurie.statistika(new double[]{1, Double.POSITIVE_INFINITY}));
        var dalje = java.nio.file.Files.createTempDirectory("chronos-pasiguri-");
        var provatCsv = dalje.resolve("provat.csv");
        var totalCsv = dalje.resolve("permbledhje.csv");
        var param = new MatjePasigurie.Parametra(Path.of("data/test5"), 10,
                40, 2026, List.of(0.0, 4.0), provatCsv, totalCsv);
        var pasiguriPlani = new PergatitjeDemonstrimi.TeDhena(g, anijet, p);
        var statistikaPlani = MatjePasigurie.llogarit(pasiguriPlani, param);
        ok(statistikaPlani.prova().size() == 80 && statistikaPlani.permbledhje().size() == 2,
                "Dy variante x 40 skenare, ne nje plan te fiksuar");
        ok(statistikaPlani.bazaDeterministeDorezuara() == 8,
                "Referenca deterministe nuk ngaterrohet me mesataren probabilistike");
        ok(statistikaPlani.permbledhje().get(0).dorezuara().mesatare() == 8,
                "Besueshmeria 1 dhe vonesa zero japin dorezim konstant");
        ok(statistikaPlani.permbledhje().get(0).diferencaMeZero().mesatare() == 0,
                "Diferenca me bazen zero duhet te jete zero");
        boolean teCiftuara = true, dorezimIPandryshuar = true;
        for (int i = 0; i < 40; i++) {
            var a = statistikaPlani.prova().get(i);
            var b = statistikaPlani.prova().get(i + 40);
            teCiftuara &= a.seed() == b.seed()
                    && a.deshtimeKampionuara() == b.deshtimeKampionuara();
            dorezimIPandryshuar &= a.dorezuara() == 8 && b.dorezuara() == 8;
        }
        ok(teCiftuara, "40 skenare te ciftuara ruajne seed dhe deshtimet");
        ok(dorezimIPandryshuar, "40 skenare pa afat strikt ruajne dorezimin");
        var striktProb = plan(caktim(1, 1, 2, 0, 2, true, 3, 1));
        var teDhenaStrikt = new PergatitjeDemonstrimi.TeDhena(g, anijet, striktProb);
        var statistikaStrikt = MatjePasigurie.llogarit(teDhenaStrikt, param);
        ok(statistikaStrikt.permbledhje().get(0).dorezuara().mesatare() == 8,
                "Vonesa zero permbush afatin strikt");
        ok(statistikaStrikt.permbledhje().get(1).dorezuara().mesatare() < 8,
                "Vonesa 4h ndikon ne afatin strikt");
        ok(statistikaStrikt.permbledhje().get(1).diferencaMeZero().mesatare() < 0,
                "Diferenca ciftuar reflekton humbjet nga vonesa");
        ok(statistikaStrikt.equals(MatjePasigurie.llogarit(teDhenaStrikt, param)),
                "Te njejtat seed gjenerojne statistika identike");
        MatjePasigurie.shkruaj(param, statistikaStrikt);
        ok(java.nio.file.Files.readAllLines(provatCsv).size() == 81,
                "CSV i skenareve: header + 80 rreshta");
        ok(java.nio.file.Files.readAllLines(totalCsv).size() == 3,
                "CSV i statistikave: header + 2 rreshta");
        MatjePasigurie.shkruaj(param, statistikaStrikt);
        ok(java.nio.file.Files.readAllLines(provatCsv).size() == 161,
                "CSV shtohet dhe nuk mbishkruan rezultate ekzistuese");
        ok(java.nio.file.Files.readAllLines(totalCsv).size() == 5,
                "CSV permbledhes shtohet me nje header te vetem");
        java.nio.file.Files.writeString(totalCsv, "kolona_te_gabuara\n");
        boolean gabimKoke = false;
        try { MatjePasigurie.shkruaj(param, statistikaStrikt); }
        catch (java.io.IOException ex) { gabimKoke = true; }
        ok(gabimKoke, "CSV me header te papajtueshem refuzohet");
        ok(java.nio.file.Files.readAllLines(provatCsv).size() == 161,
                "Gabimi i header-it nuk ndryshon CSV-ne tjeter");
        gabim(() -> new MatjePasigurie.Parametra(Path.of("data/test5"), -1, 40,
                2026, List.of(0.0), provatCsv, totalCsv));
        gabim(() -> new MatjePasigurie.Parametra(Path.of("data/test5"), Double.NaN, 40,
                2026, List.of(0.0), provatCsv, totalCsv));
        gabim(() -> new MatjePasigurie.Parametra(Path.of("data/test5"), 6, 1,
                2026, List.of(0.0), provatCsv, totalCsv));
        gabim(() -> new MatjePasigurie.Parametra(Path.of("data/test5"), 6, 40,
                Long.MAX_VALUE, List.of(0.0), provatCsv, totalCsv));
        gabim(() -> new MatjePasigurie.Parametra(Path.of("data/test5"), 6, 40,
                2026, List.of(), provatCsv, totalCsv));
        gabim(() -> new MatjePasigurie.Parametra(Path.of("data/test5"), 6, 40,
                2026, List.of(0.0, 0.0), provatCsv, totalCsv));
        gabim(() -> new MatjePasigurie.Parametra(Path.of("data/test5"), 6, 40,
                2026, List.of(Double.NaN), provatCsv, totalCsv));
        gabim(() -> new MatjePasigurie.Parametra(Path.of("data/test5"), 6, 40,
                2026, List.of(-1.0), provatCsv, totalCsv));
        gabim(() -> new MatjePasigurie.Parametra(Path.of("data/test5"), 6, 40,
                2026, List.of(0.0), provatCsv, provatCsv));
        ok(g.gjejResurs(1, "USHQIM").stoku() == 30 && anijet.get(0).karburantiAktual() == 12,
                "Monte Carlo nuk ndryshon gjendjen e hyrjes");
        System.out.println("TE GJITHA TESTET E PASIGURISE KALUAN: " + teste + "/" + teste);
    }
}
