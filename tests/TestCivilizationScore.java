import graf.LexuesCSV;
import algoritme.Knapsack;
import algoritme.VleresimCivilizimi.RezultatCivilizimi;
import algoritme.Knapsack.RezultatKnapsack;
import algoritme.PlanifikimMisioneve.RezultatMisioneve;
import algoritme.ShperndarjeGreedy.RezultatShperndarjeje;
import algoritme.VleresimCivilizimi;
import algoritme.SimulimEkzekutimi;
import graf.Graf;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Set;
import model.CaktimMisioni;
import model.Infrastrukture;
import model.Mision;
import model.ParashikimResursi;
import model.PlanTransferimi;
import model.Planet;
import model.ResursPlanet;
import model.Rruge;
import model.Anije;
import model.NgjarjeGalaktike;
import model.NgjarjeKohore;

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
        return new Rast(g, List.of(), Knapsack.dp(List.of(), 0), s, rm);
    }


    /** Faktik = matje nga simulimi i ekzekutuar, jo nga caktimet ne plan. */
    private static VleresimCivilizimi.RezultatFaktik faktik(Graf g,
            List<Infrastrukture> kandidatet, RezultatKnapsack investimet,
            List<Anije> flota, List<NgjarjeKohore> ngjarjet, double ore) {
        var r = SimulimEkzekutimi.ekzekutoIntegruar(g, flota, 7, 2,
                investimet, ngjarjet, ore);
        return VleresimCivilizimi.llogaritFaktik(kandidatet, investimet, r);
    }

    private static Graf njePlanet(long popullsia, long prodhim, long konsum,
            long stok, long kap) {
        Graf g = new Graf();
        g.shtoPlanet(new Planet(1, 0, 0, popullsia, 2, 2, 5));
        g.shtoResurs(new ResursPlanet(1, "USHQIM", prodhim, konsum, stok, kap));
        return g;
    }

    private static void testoFaktikun() {
        RezultatKnapsack bosh = Knapsack.dp(List.of(), 0);
        Graf kritike = njePlanet(100, 0, 10, 5, 30);
        var fillim = faktik(kritike, List.of(), bosh, List.of(), List.of(), 0);
        ok(fillim.nevojaNetoGjithsej() == 0 && fillim.mungesaReale() == 0,
                "Ora zero: ende nuk ka matje te deficitit ditor");
        ok(fillim.siguriaEResurseve() == 0 && fillim.mbulimiIPopullsise() == 0
                && fillim.civilizationScore() == 0,
                "Ora zero: asnje mbulim faktik ditor nuk shpiket");
        var dita1 = faktik(kritike, List.of(), bosh, List.of(), List.of(), 24);
        ok(dita1.nevojaNetoGjithsej() == 10 && dita1.mungesaReale() == 5,
                "Deficiti neto i dites dhe mungesa maten veçmas");
        afer(dita1.siguriaEResurseve(), .5, 1e-12,
                "Siguria faktike mat mbulimin e deficitit neto");
        afer(dita1.mbulimiIPopullsise(), .5, 1e-12,
                "Proxy i popullsise mat deficitin e pambuluar te planetit");
        afer(dita1.civilizationScore(), 27.5, 1e-9,
                "Formula e score-it faktik per nje planet me 50% mbulim");
        var dita2 = faktik(kritike, List.of(), bosh, List.of(), List.of(), 48);
        ok(dita2.nevojaNetoGjithsej() == 20 && dita2.mungesaReale() == 15,
                "Mungesat akumulohen per dy mbyllje ditore");
        afer(dita2.siguriaEResurseve(), .25, 1e-12,
                "Deficiti neto mbulohet vetem 25% ne dy dite");
        ok(dita2.civilizationScore() < dita1.civilizationScore(),
                "Mungesat e realizuara ulin score-in");
        ok(kritike.gjejResurs(1, "USHQIM").stoku() == 5,
                "Vleresimi dhe simulimi nuk ndryshojne grafikun fillestar");

        var sigurt = faktik(njePlanet(100, 10, 5, 10, 100),
                List.of(), bosh, List.of(), List.of(), 24);
        ok(sigurt.nevojaNetoGjithsej() == 0 && sigurt.mungesaReale() == 0,
                "Prodhimi qe mbulon konsumin nuk krijon mungesa");
        afer(sigurt.siguriaEResurseve(), 1, 1e-12,
                "Resurset kane siguri 100% pas nje dite te matur pa deficit");
        afer(sigurt.civilizationScore(), 55, 1e-9,
                "Pa misione/investime nuk shpiken pike per to");
        Graf paResurse = new Graf();
        paResurse.shtoPlanet(new Planet(1, 0, 0, 100, 2, 2, 5));
        var paTeDhena = faktik(paResurse, List.of(), bosh, List.of(), List.of(), 48);
        ok(paTeDhena.civilizationScore() == 0 && paTeDhena.siguriaEResurseve() == 0,
                "Pa te dhena resursesh nuk supozohet siguri 100%");

        Graf peshuar = new Graf();
        peshuar.shtoPlanet(new Planet(1, 0, 0, 100, 2, 2, 5));
        peshuar.shtoPlanet(new Planet(2, 1, 1, 300, 2, 2, 5));
        peshuar.shtoResurs(new ResursPlanet(1, "USHQIM", 0, 10, 10, 50));
        peshuar.shtoResurs(new ResursPlanet(2, "USHQIM", 0, 10, 0, 50));
        var pesha = faktik(peshuar, List.of(), bosh, List.of(), List.of(), 24);
        afer(pesha.siguriaEResurseve(), .5, 1e-12,
                "Mbulimi per resurse peshohet sipas deficitit neto");
        afer(pesha.mbulimiIPopullsise(), .25, 1e-12,
                "Mbulimi per popullsi peshohet sipas popullsise se planetit");
        afer(pesha.civilizationScore(), 21.25, 1e-9,
                "Formula per popullsi me pesha te ndryshme");

        Infrastrukture p1 = new Infrastrukture(101, 1, "Qender 1", 10, 0, 0, 0, 50, 1);
        Infrastrukture p2 = new Infrastrukture(102, 1, "Qender 2", 10, 0, 0, 0, 50, 2);
        var teZgjedhura = Knapsack.dp(List.of(p1, p2), 20);
        var paPerfundim = faktik(njePlanet(100, 0, 0, 10, 100),
                List.of(p1, p2), teZgjedhura, List.of(), List.of(), 0);
        ok(paPerfundim.ndertimeTePerfunduara() == 0
                && paPerfundim.infrastrukturaERealizuar() == 0,
                "Investimi i zgjedhur por ende i paperfunduar nuk jep pike");
        var njePerfundim = faktik(njePlanet(100, 0, 0, 10, 100),
                List.of(p1, p2), teZgjedhura, List.of(), List.of(), 24);
        ok(njePerfundim.ndertimeTePerfunduara() == 1,
                "Pas 24 oreve perfundon vetem ndertimi i pare");
        afer(njePerfundim.infrastrukturaERealizuar(), .5, 1e-12,
                "Vetem vlera e ndertimeve te perfunduara numerohen");
        var dyPerfundime = faktik(njePlanet(100, 0, 0, 10, 100),
                List.of(p1, p2), teZgjedhura, List.of(), List.of(), 48);
        afer(dyPerfundime.infrastrukturaERealizuar(), 1, 1e-12,
                "Te gjitha ndertimet e perfunduara japin potencialin e arritur");
        ok(dyPerfundime.civilizationScore() > njePerfundim.civilizationScore(),
                "Ndertimi real i dyte rrit score-in, jo vetem perzgjedhja");

        Graf transport = new Graf();
        transport.shtoPlanet(new Planet(1, 0, 0, 100, 2, 2, 5));
        transport.shtoPlanet(new Planet(2, 1, 1, 100, 2, 2, 5));
        transport.shtoRruge(new Rruge(1, 1, 2, 10, 2, 3, 0, 100, 1, true));
        transport.shtoResurs(new ResursPlanet(1, "USHQIM", 0, 0, 100, 200));
        transport.shtoResurs(new ResursPlanet(2, "USHQIM", 0, 5, 10, 200));
        Anije a = new Anije(1, 1, 100, 10, 10, 1, 0, 1, 5, Set.of("USHQIM"));
        var nisja = faktik(transport, List.of(), bosh, List.of(a), List.of(), 0);
        ok(nisja.misioneNeUdhetim() == 1 && nisja.misionePerfunduara() == 0,
                "Misioni ne udhetim nuk merret si i perfunduar");
        ok(nisja.njesiDorezuara() == 0 && nisja.realizimiIMisioneve() == 0,
                "Caktimi dhe nisja nuk shpiken si dorezim");
        var mberritja = faktik(transport, List.of(), bosh, List.of(a), List.of(), 2);
        ok(mberritja.misionePerfunduara() == 1 && mberritja.njesiDorezuara() == 35,
                "Dorezimi dhe suksesi njihen vetem pas mberritjes");
        afer(mberritja.realizimiIMisioneve(), 1, 1e-12,
                "Misioni i perfunduar merr pike per realizim");
        ok(mberritja.civilizationScore() > nisja.civilizationScore(),
                "Dorezimi real permireson rezultatin faktik");
        var prishje = faktik(transport, List.of(), bosh, List.of(a),
                List.of(new NgjarjeKohore(1, NgjarjeGalaktike.prishAnije(1), null)), 2);
        ok(prishje.misioneDeshtuara() == 1 && prishje.njesiHumbura() == 35,
                "Prishja ne udhetim regjistron deshtim dhe humbje reale");
        afer(prishje.perqindjaEDeshtimeve(), 1, 1e-12,
                "Risku faktik mat deshtimin e ndodhur, jo probabilitetin");
        afer(prishje.penalitetiIHumbjeve(), 1, 1e-12,
                "Humbja e gjithe ngarkeses penalizohet maksimalisht");
        ok(prishje.civilizationScore() < mberritja.civilizationScore(),
                "Deshtimi dhe humbja e ngarkeses ulin score-in");

        var teprica = faktik(njePlanet(100, 100, 0, 10, 10),
                List.of(), bosh, List.of(), List.of(), 24);
        ok(teprica.mbetjeNgaMagazina() == 100 && teprica.penalitetiIMbetjeve() == 1,
                "Mbetja per shkak te magazines penalizohet pa u ngaterruar me humbje transporti");
        ok(teprica.progresiShkencor() == 0 && teprica.zgjerimiTerritorial() == 0,
                "Shkenca dhe zgjerimi nuk shpiken si rezultate te arritura");
        ok(teprica.civilizationScore() >= 0 && teprica.civilizationScore() <= 100,
                "Score faktik i normalizuar ne [0,100]");

        var dataset = java.nio.file.Path.of("data/test5");
        try {
            Graf real = LexuesCSV.lexoGraf(dataset);
            var flota = LexuesCSV.lexoAnije(dataset.resolve("anijet.csv"), real);
            var proj = LexuesCSV.lexoInfrastrukture(
                    dataset.resolve("infrastruktura.csv"), dataset.resolve("planetet.csv"));
            var inv = Knapsack.dp(proj, 100);
            var integruar = SimulimEkzekutimi.ekzekutoIntegruar(
                    real, flota, 7, 2, inv, List.of(), List.of(), 336);
            var score = VleresimCivilizimi.llogaritFaktik(proj, inv, integruar);
            ok(score.njesiDorezuara() == 372 && score.mungesaReale() == 728,
                    "Dataset test5: score vjen nga dorezimet dhe mungesat e realizuara");
            ok(score.ndertimeTePerfunduara() == 3 && score.misionePerfunduara() == 6,
                    "Dataset test5: score i lidhur me ndertimet dhe misionet faktike");
            afer(score.civilizationScore(), 55.47, 0.01,
                    "Dataset test5: score i ri ka rezultat determinist te riprodhueshem");
            ok(integruar.mungesaSipasResursit().values().stream().mapToLong(Long::longValue).sum()
                    == integruar.mungesaReale(), "Mungesat e detajuara perputhen me totalin");
            ok(integruar.idsNdertimeveTePerfunduara().size() == 3,
                    "ID-te e ndertimeve te perfunduara regjistrohen fizikisht");
            refuzo(() -> VleresimCivilizimi.llogaritFaktik(null, inv, integruar),
                    "Kandidatet null refuzohen ne score faktik");
            refuzo(() -> VleresimCivilizimi.llogaritFaktik(proj, null, integruar),
                    "Investimet null refuzohen ne score faktik");
            refuzo(() -> VleresimCivilizimi.llogaritFaktik(proj, inv, null),
                    "Simulimi null refuzohet ne score faktik");
            refuzo(() -> VleresimCivilizimi.llogaritFaktik(List.of(), inv, integruar),
                    "Kandidatet jokonsistent refuzohen");
            refuzo(() -> VleresimCivilizimi.llogaritFaktik(List.of(proj.get(0), proj.get(0)),
                    bosh, integruar), "ID e kandidatit e dyfishuar refuzohet");
            boolean pandryshueshem = false;
            try { integruar.mungesaSipasResursit().put("1:USHQIM", 999L); }
            catch (UnsupportedOperationException ex) { pandryshueshem = true; }
            ok(pandryshueshem, "Statistikat per resurs jane te pandryshueshme");
        } catch (java.io.IOException e) {
            throw new IllegalStateException("Nuk lexohet test5", e);
        }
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
                Knapsack.dp(List.of(), 0), sh, mi);
        ok(paTeDhena.siguriaEResurseve() == 0 && paTeDhena.mbulimiIPopullsise() == 0,
                "Pa resurse, nuk supozohet mbulim 100% i popullsise");
        ok(paTeDhena.civilizationScore() == 0,
                "Pa te dhena dhe pa plane, vlera konservative eshte 0");

        ResursPlanet mjafton = new ResursPlanet(1, "USHQIM", 5, 1, 10, 20);
        ParashikimResursi pr = new ParashikimResursi(mjafton, 2, 20, 0, 20, 20);
        RezultatShperndarjeje paMungesa = new RezultatShperndarjeje("URGJENCE",
                List.of(pr), List.of(), Map.of(), Map.of(), Map.of(), 0);
        RezultatCivilizimi sigurt = VleresimCivilizimi.llogarit(bosh, List.of(),
                Knapsack.dp(List.of(), 0), paMungesa, mi);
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

        testoFaktikun();
        System.out.println("TE GJITHA TESTET CIVILIZATION SCORE KALUAN: " + teste + "/" + teste);
    }
}
