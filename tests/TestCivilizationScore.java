import algoritme.KnapsackDP;
import algoritme.RezultatCivilizimi;
import algoritme.RezultatKnapsack;
import algoritme.RezultatMisioneve;
import algoritme.RezultatShperndarjeje;
import algoritme.VleresimCivilizimi;
import graf.Graf;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import model.CaktimMisioni;
import model.Infrastrukture;
import model.Mision;
import model.ParashikimResursi;
import model.PlanTransferimi;
import model.Planet;
import model.ResursPlanet;
import model.Rruge;

/** Testet shtese: rezultat i PLANIT, pa simuluar dergesa te perfunduara. */
public class TestCivilizationScore {
    private static int teste = 0;

    private static void ok(boolean kushti, String mesazhi) {
        if (!kushti) throw new AssertionError("DESHTOI: " + mesazhi);
        teste++;
        System.out.println("OK: " + mesazhi);
    }

    private static void afer(double a, double b, double tolerance, String mesazhi) {
        ok(Math.abs(a - b) <= tolerance, mesazhi);
    }

    private static void refuzo(Runnable action, String mesazhi) {
        boolean uRefuzua = false;
        try { action.run(); }
        catch (IllegalArgumentException | NullPointerException e) { uRefuzua = true; }
        ok(uRefuzua, mesazhi);
    }

    private record Rast(Graf graf, List<Infrastrukture> kandidatet, RezultatKnapsack dp,
            RezultatShperndarjeje s, RezultatMisioneve m) {
        RezultatCivilizimi score() {
            return VleresimCivilizimi.llogarit(graf, kandidatet, dp, s, m);
        }
    }

    // Graf i vogel me nje mungese prej 10 njesish, nje mision te planifikuar prej 5.
    private static Rast krijoRast(boolean caktuar, double besueshmeri,
            double kosto, double karburant) {
        Graf g = new Graf();
        g.shtoPlanet(new Planet(1, 0, 0, 100, 4, 3, 5));
        g.shtoPlanet(new Planet(2, 1, 0, 200, 6, 4, 7));
        g.shtoRruge(new Rruge(1, 1, 2, 3, 2, 1, 0.1, 100, 0.95, true));
        ResursPlanet b = new ResursPlanet(1, "USHQIM", 20, 5, 100, 200);
        ResursPlanet d = new ResursPlanet(2, "USHQIM", 0, 10, 0, 100);
        g.shtoResurs(b); g.shtoResurs(d);
        ParashikimResursi p1 = new ParashikimResursi(b, 0, 100, 0, 100, 100);
        ParashikimResursi p2 = new ParashikimResursi(d, 0, -10, 10, 0, 0);
        PlanTransferimi t = new PlanTransferimi(1, 2, "USHQIM", 5,
                List.of(1, 2), List.of(1), 0.3, 2, 0.95);
        RezultatShperndarjeje s = new RezultatShperndarjeje("URGJENCE",
                List.of(p1, p2), List.of(t), Map.of("2:USHQIM", 5L),
                Map.of("1:USHQIM", 5L), Map.of(1, 5L), 1);
        Mision m = new Mision(1, t, 5, 24, true);
        RezultatMisioneve rm = caktuar
                ? new RezultatMisioneve("PRIORITET", List.of(m),
                        List.of(new CaktimMisioni(m, 1, 0, 2,
                                karburant, kosto, besueshmeri)), Map.of())
                : new RezultatMisioneve("PRIORITET", List.of(m), List.of(),
                        Map.of(1, "Nuk ka anije"));
        return new Rast(g, List.of(), KnapsackDP.zgjidh(List.of(), 0), s, rm);
    }

    public static void main(String[] args) throws Exception {
        Main.RezultatIntegrimi r = Main.ekzekuto(Path.of("data/test5"), 7, 2, 100, "demo");
        RezultatCivilizimi s = r.vleresimiFillestar();
        RezultatCivilizimi p = r.vleresimiPasNgjarjes();
        ok(s.mungesaParashikuar() == 840, "Mungesa e parashikuar = 840");
        ok(s.sasiaTransferimeveNePlan() == 575, "Transferime paraprake = 575");
        ok(s.sasiaMeAnijeTeCaktuar() == 560, "Me anije = 560, jo te kryera");
        ok(s.mungesaPasPlaneve() == 265, "Mungesa pas Fazes 4 = 265");
        ok(s.mungesaPasCaktimeve() == 280, "Mungesa pas Fazes 5 = 280");
        ok(s.misioneGjithsej() == 7 && s.misioneCaktuar() == 5 && s.misioneShtyra() == 2,
                "7 misione: 5 caktuar, 2 shtyre");
        ok(s.projekteZgjedhura() == 3, "Investimet DP: 3 projekte te zgjedhura");
        afer(s.siguriaEResurseve(), 560.0/840.0, 1e-12,
                "Siguria eshte mbulim i mungesave me anije, jo furnizim i kryer");
        afer(s.realizueshmeriaEMisioneve(), 560.0/575.0, 1e-12,
                "Realizueshmeria eshte sipas sasise, jo numrit te misioneve");
        ok(s.civilizationScore() > 0 && s.civilizationScore() < 100,
                "CivilizationScore i planit normalizohet ne [0,100]");
        ok(s.mbulimiIPopullsise() >= 0 && s.mbulimiIPopullsise() <= 1,
                "Mbulimi i popullsise normalizohet");
        ok(s.kostoOperativeEPlanifikuar() > 0 && s.karburantiIPlanifikuar() > 0,
                "Kosto dhe karburanti jane shpenzime te PROPOZUARA");
        ok(s.distancaEPlanifikuar() > 0 && s.riskMesatarIPonderuar() >= 0,
                "Distanca dhe risku sipas caktimeve");
        ok(s.progresiShkencor() == 0 && s.zgjerimiTerritorial() == 0,
                "Shkenca dhe zgjerimi nuk shpiken si rezultate");
        ok(p.mungesaPasCaktimeve() > s.mungesaPasCaktimeve(),
                "Pas bllokimit, mbulimi realisht i PLANIFIKUESHEM zvogelohet");
        ok(p.civilizationScore() < s.civilizationScore(),
                "Pas bllokimit, score i planit zvogelohet ne test5");
        ok(r.grafFillestar().rruget().stream().filter(x -> x.id() == 1).findFirst().orElseThrow().disponueshme(),
                "Grafi origjinal mbetet i pandryshuar");

        Main.RezultatIntegrimi pa = Main.ekzekuto(Path.of("data/test5"), 7, 2, 100, "pa");
        afer(pa.vleresimiFillestar().civilizationScore(),
                pa.vleresimiPasNgjarjes().civilizationScore(), 0,
                "Pa ngjarje nuk ndryshon vleresimi");

        Rast rr = krijoRast(true, 1, 0, 0);
        RezultatCivilizimi rrScore = rr.score();
        ok(rrScore.mungesaParashikuar() == 10 && rrScore.mungesaPasCaktimeve() == 5,
                "Nje mision mbulon vetem 5 nga 10 njesi nevoje");
        afer(rrScore.siguriaEResurseve(), 0.5, 1e-12,
                "Mbulimi per nje mungese te vetme");
        afer(rrScore.mbulimiIPopullsise(), (100.0 + 200.0 * 0.5)/300.0, 1e-12,
                "Mbulimi i popullsise peshohet sipas popullsise se planetit");
        afer(rrScore.riskMesatarIPonderuar(), 0, 1e-12,
                "Besueshmeria 1 jep risk 0");
        afer(rrScore.distancaEPlanifikuar(), 3, 1e-12,
                "Distanca llogaritet nga ID e skajit ne graf");
        ok(rrScore.misioneCaktuar() == 1 && rrScore.misioneShtyra() == 0,
                "Nje mision i caktuar ne plan");

        RezultatCivilizimi paAnije = krijoRast(false, 1, 0, 0).score();
        ok(paAnije.mungesaPasCaktimeve() == 10,
                "Transferimi pa anije nuk mbulon mungesen ne score");
        ok(paAnije.siguriaEResurseve() == 0 && paAnije.realizueshmeriaEMisioneve() == 0,
                "Pa anije nuk njihet mbulimi i planifikuar i misionit");
        ok(paAnije.civilizationScore() < rrScore.civilizationScore(),
                "Caktimi i misionit e permireson rezultatin e planit");

        RezultatCivilizimi meRisk = krijoRast(true, 0.5, 0, 0).score();
        ok(meRisk.civilizationScore() < rrScore.civilizationScore(),
                "Rritja e riskut penalizon score");
        RezultatCivilizimi meKosto = krijoRast(true, 1, 10, 0).score();
        ok(meKosto.civilizationScore() < rrScore.civilizationScore(),
                "Kosto operative penalizon score");
        RezultatCivilizimi meKarburant = krijoRast(true, 1, 0, 10).score();
        ok(meKarburant.civilizationScore() < rrScore.civilizationScore(),
                "Karburanti penalizon score");

        // Pa kerkesat e resurseve nuk deklarohet siguri automatike 100%.
        Graf bosh = new Graf();
        bosh.shtoPlanet(new Planet(1, 0, 0, 10, 5, 5, 5));
        RezultatShperndarjeje sh = new RezultatShperndarjeje("URGJENCE",
                List.of(), List.of(), Map.of(), Map.of(), Map.of(), 0);
        RezultatMisioneve mi = new RezultatMisioneve("PRIORITET", List.of(),
                List.of(), Map.of());
        RezultatCivilizimi paTeDhena = VleresimCivilizimi.llogarit(bosh, List.of(),
                KnapsackDP.zgjidh(List.of(), 0), sh, mi);
        ok(paTeDhena.siguriaEResurseve() == 0 && paTeDhena.mbulimiIPopullsise() == 0,
                "Pa resurse, nuk supozohet mbulim 100% i popullsise");
        ok(paTeDhena.civilizationScore() == 0,
                "Pa te dhena dhe pa plane, vlera konservative eshte 0");

        ResursPlanet mjafton = new ResursPlanet(1, "USHQIM", 5, 1, 10, 20);
        ParashikimResursi pr = new ParashikimResursi(mjafton, 2, 20, 0, 20, 20);
        RezultatShperndarjeje paMungesa = new RezultatShperndarjeje("URGJENCE",
                List.of(pr), List.of(), Map.of(), Map.of(), Map.of(), 0);
        RezultatCivilizimi sigurt = VleresimCivilizimi.llogarit(bosh, List.of(),
                KnapsackDP.zgjidh(List.of(), 0), paMungesa, mi);
        afer(sigurt.siguriaEResurseve(), 1, 1e-12,
                "Kur ka regjistrim resursi dhe s'ka mungese, siguria=1");
        afer(sigurt.mbulimiIPopullsise(), 1, 1e-12,
                "Kur s'ka mungese te planetit me te dhena, mbulimi i popullsise=1");

        refuzo(() -> VleresimCivilizimi.llogarit(null, List.of(), rr.dp(), rr.s(), rr.m()),
                "Graf null refuzohet");
        refuzo(() -> VleresimCivilizimi.llogarit(rr.graf(), null, rr.dp(), rr.s(), rr.m()),
                "Lista null e projekteve refuzohet");
        refuzo(() -> VleresimCivilizimi.llogarit(rr.graf(), rr.kandidatet(),
                null, rr.s(), rr.m()), "Investimet null refuzohen");
        refuzo(() -> VleresimCivilizimi.llogarit(rr.graf(), rr.kandidatet(),
                rr.dp(), null, rr.m()), "Shperndarja null refuzohet");
        refuzo(() -> VleresimCivilizimi.llogarit(rr.graf(), rr.kandidatet(),
                rr.dp(), rr.s(), null), "Misionet null refuzohen");
        ok(VleresimCivilizimi.REFERENCA_KOSTO_PER_NJESI > 0
                && VleresimCivilizimi.REFERENCA_KARBURANT_PER_NJESI > 0,
                "Referencat per normalizimin e kostos dhe karburantit jane pozitive");

        // Sistemi pa misione nuk thote se u krye ndonje dergese.
        ok(paTeDhena.misioneGjithsej() == 0 && paTeDhena.sasiaMeAnijeTeCaktuar() == 0,
                "Asnje status i rreme i misioneve te perfunduara");

        System.out.println("TE GJITHA TESTET CIVILIZATION SCORE KALUAN: " + teste + "/" + teste);
    }
}
