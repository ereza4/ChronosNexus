import algoritme.PlanifikimMisioneve.RezultatMisioneve;
import algoritme.Knapsack.RezultatKnapsack;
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
    private static RezultatKnapsack paInvestime() {
        return new RezultatKnapsack(List.of(), 0, 0, 0);
    }

    private static Graf njePlanet(long prodhim, long konsum, long stok, long kapacitet) {
        Graf g = new Graf();
        g.shtoPlanet(new Planet(1, 0, 0, 100, 2, 2, 5));
        g.shtoResurs(new ResursPlanet(1, "USHQIM", prodhim, konsum, stok, kapacitet));
        return g;
    }

    private static Graf transport() {
        Graf g = new Graf();
        g.shtoPlanet(new Planet(1, 0, 0, 100, 2, 2, 5));
        g.shtoPlanet(new Planet(2, 1, 1, 100, 2, 2, 5));
        g.shtoRruge(new Rruge(1, 1, 2, 10, 2, 3, 0, 100, 1, true));
        g.shtoResurs(new ResursPlanet(1, "USHQIM", 0, 0, 100, 200));
        g.shtoResurs(new ResursPlanet(2, "USHQIM", 0, 5, 10, 200));
        return g;
    }

    private static SimulimEkzekutimi.RezultatIntegruar integruar(Graf g,
            List<Anije> anijet, RezultatKnapsack investimet,
            List<NgjarjeKohore> ngjarjet, double ore) {
        return SimulimEkzekutimi.ekzekutoIntegruar(g, anijet, 7, 2,
                investimet, ngjarjet, ore);
    }

    private static Graf njePlanetFraksional() { return njePlanet(0, 0, 0, 10); }

    private static void testoKronologjine() throws Exception {
        Graf rritje = njePlanet(10, 3, 5, 9);
        var para = integruar(rritje, List.of(), paInvestime(), List.of(), 0);
        ok(para.ekzekutimi().stokuFinal().get("1:USHQIM") == 5,
                "Prodhimi nuk zbatohet para dites se plote");
        var dite1 = integruar(rritje, List.of(), paInvestime(), List.of(), 24);
        ok(dite1.ekzekutimi().stokuFinal().get("1:USHQIM") == 9,
                "Stoku i rritur kufizohet nga magazina");
        ok(dite1.humbjeNgaKapaciteti() == 3, "Mbetja neto matet ne diten e pare");
        var dite2 = integruar(rritje, List.of(), paInvestime(), List.of(), 48);
        ok(dite2.humbjeNgaKapaciteti() == 10, "Mbetja matet ne dy dite");
        ok(rritje.gjejResurs(1, "USHQIM").stoku() == 5,
                "Simulimi nuk ndryshon hyrjen fizike");

        var uri = integruar(njePlanet(0, 8, 5, 20), List.of(),
                paInvestime(), List.of(), 48);
        ok(uri.ekzekutimi().stokuFinal().get("1:USHQIM") == 0,
                "Konsumi nuk krijon stok negativ");
        ok(uri.mungesaReale() == 11, "Mungesa ditore matet pas shterimit");
        ok(uri.humbjeNgaKapaciteti() == 0, "Pa teprice nuk ka humbje magazine");

        Infrastrukture p = new Infrastrukture(9, 1, "Ferme", 10, 100, 0, 0, 0, 1);
        var ndertimi = new RezultatKnapsack(List.of(p), 10, 10, p.pike10());
        var gjate = integruar(njePlanet(10, 15, 20, 100), List.of(),
                ndertimi, List.of(), 24);
        ok(gjate.ekzekutimi().stokuFinal().get("1:USHQIM") == 15,
                "Ndryshimi i prodhimit nuk zbatohet ne menyre retroaktive");
        ok(gjate.gjendjaFinale().gjejResurs(1, "USHQIM").prodhimiDitor() == 20,
                "Prodhimi rritet pas perfundimit te ndertimit");
        ok(gjate.ndertimeTePerfunduara() == 1, "Ndertimi perfundon ne oren 24");
        var pas = integruar(njePlanet(10, 15, 20, 100), List.of(),
                ndertimi, List.of(), 48);
        ok(pas.ekzekutimi().stokuFinal().get("1:USHQIM") == 20,
                "Efekti aplikohet ne prodhimin e dites pasuese");
        ok(pas.gjendjaFinale().gjejResurs(1, "USHQIM").stoku() == 20,
                "Grafi final perputhet me stokun e simuluar");

        var paNdertim = integruar(njePlanet(10, 15, 20, 100), List.of(),
                paInvestime(), List.of(), 48);
        ok(paNdertim.ekzekutimi().stokuFinal().get("1:USHQIM") == 10,
                "Pa investime normat mbeten te pandryshuara");
        var zero = new Infrastrukture(10, 1, "FermeMenjehere", 10, 100, 0, 0, 0, 0);
        var zeroPlan = new RezultatKnapsack(List.of(zero), 10, 10, zero.pike10());
        var efektZero = integruar(njePlanet(10, 15, 20, 100), List.of(),
                zeroPlan, List.of(), 24);
        ok(efektZero.ekzekutimi().stokuFinal().get("1:USHQIM") == 25,
                "Ndertimi me afat zero hyn ne fuqi para dites se pare");

        var n12 = List.of(new NgjarjeKohore(12,
                NgjarjeGalaktike.ndryshoProdhim(1, "USHQIM", 20), null));
        var ndodhi = integruar(njePlanet(10, 15, 20, 100), List.of(),
                paInvestime(), n12, 24);
        ok(ndodhi.ekzekutimi().stokuFinal().get("1:USHQIM") == 20,
                "Norma para/pas ngjarjes peshohet sipas oreve te secilit interval");
        ok(ndodhi.ngjarjeTePerpunuara() == 1, "Ngjarja u perpunua");
        var n24 = List.of(new NgjarjeKohore(24,
                NgjarjeGalaktike.ndryshoProdhim(1, "USHQIM", 20), null));
        var njeDite = integruar(njePlanet(10, 15, 20, 100), List.of(),
                paInvestime(), n24, 24);
        ok(njeDite.ekzekutimi().stokuFinal().get("1:USHQIM") == 15,
                "Ngjarja ne fund te dites nuk ndryshon diten paraprake");
        var dyDite = integruar(njePlanet(10, 15, 20, 100), List.of(),
                paInvestime(), n24, 48);
        ok(dyDite.ekzekutimi().stokuFinal().get("1:USHQIM") == 20,
                "Ndryshimi i prodhimit zbatohet diten tjeter");
        var neTeArdhmen = integruar(njePlanet(10, 15, 20, 100), List.of(),
                paInvestime(), n24, 12);
        ok(neTeArdhmen.ngjarjeTePerpunuara() == 0,
                "Ngjarja pas horizontit nuk ekzekutohet");
        var gjysme = List.of(new NgjarjeKohore(12,
                NgjarjeGalaktike.ndryshoProdhim(1, "USHQIM", 1), null));
        var pjese = integruar(njePlanetFraksional(), List.of(),
                paInvestime(), gjysme, 24);
        ok(pjese.ekzekutimi().stokuFinal().get("1:USHQIM") == 0,
                "Gjysme njesie nuk rrumbullakohet ne stok fizik");
        var pjese2 = integruar(njePlanetFraksional(), List.of(),
                paInvestime(), gjysme, 48);
        ok(pjese2.ekzekutimi().stokuFinal().get("1:USHQIM") == 1,
                "Fraksionet barten pa humbje ne diten pasuese");

        var transport = transport();
        var nisje = integruar(transport, List.of(anije()), paInvestime(), List.of(), 0);
        ok(nisje.ekzekutimi().numero("NE_UDHETIM") == 1,
                "Misioni nis sipas planit dhe nuk quhet i dorezuar");
        ok(nisje.ekzekutimi().stokuFinal().get("1:USHQIM") == 65,
                "Nisja largon vetem 35 njesi nga origjina");
        ok(nisje.anijetFinale().get(1).neUdhetim()
                && nisje.anijetFinale().get(1).planetParaMberritjes() == 1,
                "Anija ne udhetim nuk zhvendoset para mberritjes");
        ok(nisje.anijetFinale().get(1).karburantiMbetur() == 7,
                "Karburanti fizik zbritet ne nisje");
        var mberritje = integruar(transport, List.of(anije()), paInvestime(), List.of(), 2);
        ok(mberritje.ekzekutimi().njesiDorezuara() == 35,
                "Mberritja kryen transportin real");
        ok(mberritje.ekzekutimi().stokuFinal().get("2:USHQIM") == 45,
                "Dorëzimi shton vetem sasine e transportuar");
        ok(mberritje.ekzekutimi().numero("PERFUNDUAR") == 1,
                "Statusi PERFUNDUAR regjistrohet pas mbërritjes");
        ok(mberritje.anijetFinale().get(1).planetParaMberritjes() == 2
                && !mberritje.anijetFinale().get(1).neUdhetim(),
                "Anija kalon ne destinacion vetem pas mberritjes");
        ok(transport.gjejResurs(1, "USHQIM").stoku() == 100,
                "Grafi origjinal i furnizimit nuk ndryshon");

        var bllokimNeUdhetim = List.of(new NgjarjeKohore(1,
                NgjarjeGalaktike.blloko(1), null));
        var pasBllokimit = integruar(transport, List.of(anije()),
                paInvestime(), bllokimNeUdhetim, 2);
        ok(pasBllokimit.ekzekutimi().njesiDorezuara() == 35,
                "Bllokimi nuk e zhbën misionin qe ka nisur");
        ok(pasBllokimit.ngjarjeTePerpunuara() == 1
                && pasBllokimit.riplanifikime() > 1,
                "Bllokimi nxit riplanifikimin");
        var bllokimPara = integruar(transport, List.of(anije()), paInvestime(),
                List.of(new NgjarjeKohore(0, NgjarjeGalaktike.blloko(1), null)), 2);
        ok(bllokimPara.ekzekutimi().njesiDorezuara() == 0,
                "Bllokimi para nisjes ndalon misionin");
        ok(bllokimPara.ekzekutimi().stokuFinal().get("1:USHQIM") == 100,
                "Nuk shpenzohen resurse pa nisje");
        var anijeVone = new Anije(1, 1, 100, 10, 10, 1, 4, 1, 5, Set.of("USHQIM"));
        var vonuar = integruar(transport, List.of(anijeVone), paInvestime(),
                List.of(new NgjarjeKohore(2, NgjarjeGalaktike.blloko(1), null)), 6);
        ok(vonuar.ekzekutimi().njesiDorezuara() == 0,
                "Riplanifikimi anulon nisjen e ardhshme pas bllokimit");
        ok(vonuar.ekzekutimi().karburantPerdorur() == 0,
                "Nisja e anuluar nuk shpenzon karburant");

        var prishje = integruar(transport, List.of(anije()), paInvestime(),
                List.of(new NgjarjeKohore(1, NgjarjeGalaktike.prishAnije(1), null)), 2);
        ok(prishje.ekzekutimi().numero("DESHTUAR") == 1,
                "Prishja ne udhetim deshton misionin");
        ok(prishje.ekzekutimi().njesiHumbura() == 35
                && prishje.ekzekutimi().njesiDorezuara() == 0,
                "Ngarkesa e shkaterruar regjistrohet vetem si humbje");
        ok(prishje.ekzekutimi().stokuFinal().get("1:USHQIM") == 65
                && prishje.ekzekutimi().stokuFinal().get("2:USHQIM") == 10,
                "Ngarkesa e humbur nuk shfaqet ne asnje magazine");
        ok(prishje.anijetFinale().isEmpty(), "Anija e prishur largohet nga flota aktive");
        var prishNeMberritje = integruar(transport, List.of(anije()), paInvestime(),
                List.of(new NgjarjeKohore(2, NgjarjeGalaktike.prishAnije(1), null)), 2);
        ok(prishNeMberritje.ekzekutimi().njesiDorezuara() == 35,
                "Mberritja ne nje ore trajtohet para prishjes se anijes");

        Graf gUrgjent = transport();
        // Pa mungesa te parashikuara; vetem ngjarja krijon nje kerkesë.
        Graf qete = new Graf();
        for (var pp : gUrgjent.planetet()) qete.shtoPlanet(pp);
        for (var rr : gUrgjent.rruget()) qete.shtoRruge(rr);
        qete.shtoResurs(gUrgjent.gjejResurs(1, "USHQIM"));
        qete.shtoResurs(new ResursPlanet(2, "USHQIM", 0, 0, 10, 200));
        var kerkesa = new KerkeseMisioni(42, 1, 2, "USHQIM", 8, 12, 10);
        var urgent = integruar(qete, List.of(anije()), paInvestime(),
                List.of(new NgjarjeKohore(1, null, kerkesa)), 8);
        ok(urgent.ekzekutimi().njesiDorezuara() == 8,
                "Misioni i ri urgjent kryhet pas ngjarjes");
        ok(urgent.ekzekutimi().numero("PERFUNDUAR") == 1,
                "Urgjenca nuk krijon dergesa te dyfishta");
        var jashtme = SimulimEkzekutimi.ekzekutoIntegruar(qete, List.of(anije()), 7, 2,
                paInvestime(), List.of(kerkesa), List.of(), 4);
        ok(jashtme.ekzekutimi().njesiDorezuara() == 8,
                "Kerkesa fillestare e jashtme ekzekutohet");
        ok(jashtme.ekzekutimi().numero("PERFUNDUAR") == 1,
                "Kerkesa e jashtme nuk ri-ekzekutohet pas mberritjes");
        gabim(() -> integruar(qete, List.of(anije()), paInvestime(),
                List.of(new NgjarjeKohore(1, null, kerkesa),
                        new NgjarjeKohore(4, null, kerkesa)), 6));

        gabim(() -> integruar(qete, List.of(anije()), paInvestime(), List.of(), -1));
        gabim(() -> integruar(qete, List.of(anije()), paInvestime(), List.of(), Double.NaN));
        gabim(() -> integruar(qete, List.of(anije()), paInvestime(),
                List.of(new NgjarjeKohore(5, NgjarjeGalaktike.blloko(1), null),
                        new NgjarjeKohore(1, NgjarjeGalaktike.prishAnije(1), null)), 8));

        var df = LexuesCSV.lexoGraf(Path.of("data/test5"));
        var flota = LexuesCSV.lexoAnije(Path.of("data/test5/anijet.csv"), df);
        var re = integruar(df, flota, paInvestime(), List.of(), 168);
        ok(re.ekzekutimi().stokuFinal().size() == df.numriResurseve(),
                "Dataset real: stok faktik per cdo resurs");
        ok(re.riplanifikime() >= 1, "Dataset real: planifikimi eshte aktiv");
        ok(re.ekzekutimi().njesiHumbura() >= 0 && re.mungesaReale() >= 0,
                "Dataset real: humbjet dhe mungesat raportohen");
    }

    /** Regresion: grupimi eshte opsional dhe ruan gjendjen fizike. */
    private static void testoRiplanifikiminEGrupuar() {
        Graf g = transport();
        List<Anije> flota = List.of(anije());
        var sakte = SimulimEkzekutimi.ekzekutoIntegruar(g, flota, 7, 2,
                paInvestime(), List.of(), List.of(), 2, 0);
        var dyOre = SimulimEkzekutimi.ekzekutoIntegruar(g, flota, 7, 2,
                paInvestime(), List.of(), List.of(), 2, 4);
        ok(sakte.ekzekutimi().statuset().equals(integruar(g, flota,
                paInvestime(), List.of(), 2).ekzekutimi().statuset()),
                "Intervali zero ruan statuset e variantit ekzistues");
        ok(sakte.ekzekutimi().stokuFinal().equals(integruar(g, flota,
                paInvestime(), List.of(), 2).ekzekutimi().stokuFinal()),
                "Intervali zero ruan stokun e variantit ekzistues");
        ok(dyOre.ekzekutimi().njesiDorezuara() == 35
                && dyOre.ekzekutimi().numero("PERFUNDUAR") == 1,
                "Grupimi regjistron mberritjen pa vonuar dorezimin fizik");
        ok(dyOre.riplanifikime() == 1,
                "Mberritja midis intervaleve nuk nxit riplanifikim te plote");
        var katerOre = SimulimEkzekutimi.ekzekutoIntegruar(g, flota, 7, 2,
                paInvestime(), List.of(), List.of(), 4, 4);
        ok(katerOre.riplanifikime() == 2,
                "Mberritja e grumbulluar riplanifikohet ne kufirin e intervalit");
        ok(katerOre.ekzekutimi().njesiDorezuara() == 35
                && katerOre.ekzekutimi().njesiHumbura() == 0,
                "Grupimi nuk dyfishon ngarkesat");
        var bllokim = SimulimEkzekutimi.ekzekutoIntegruar(g, flota, 7, 2,
                paInvestime(), List.of(),
                List.of(new NgjarjeKohore(1, NgjarjeGalaktike.blloko(1), null)),
                2, 4);
        ok(bllokim.ngjarjeTePerpunuara() == 1 && bllokim.riplanifikime() >= 2,
                "Ngjarjet kritike riplanifikohen menjehere edhe me grupim");
        ok(bllokim.ekzekutimi().njesiDorezuara() == 35,
                "Bllokimi nuk anulon dergesen qe eshte ne udhetim");
        ok(g.gjejResurs(1, "USHQIM").stoku() == 100,
                "Varianti i grupuar nuk muton hyrjen");
        gabim(() -> SimulimEkzekutimi.ekzekutoIntegruar(g, flota, 7, 2,
                paInvestime(), List.of(), List.of(), 3, -1));
        gabim(() -> SimulimEkzekutimi.ekzekutoIntegruar(g, flota, 7, 2,
                paInvestime(), List.of(), List.of(), 3, Double.NaN));
        gabim(() -> SimulimEkzekutimi.ekzekutoIntegruar(g, flota, 7, 2,
                paInvestime(), List.of(), List.of(), 3, Double.POSITIVE_INFINITY));
    }

    private static void testoRipozicionimin() {
        Graf g = transport();
        g.shtoPlanet(new Planet(3, 2, 0, 100, 2, 2, 5));
        g.shtoRruge(new Rruge(2, 3, 1, 7, 1, 2, 0, 100, 1, true));
        var a = new Anije(1, 3, 100, 10, 10, 1, 0, 1, 5, Set.of("USHQIM"));
        var flota = List.of(a);
        var p = ShperndarjeGreedy.meUrgjence(g, 7, 2);
        var baz = PlanifikimMisioneve.mePrioritet(g, p, flota, 7);
        var r = PlanifikimMisioneve.meRipozicionim(g, p, flota, 7, List.of());
        ok(baz.sasiaCaktuar() == 0 && r.sasiaCaktuar() == 35, "Ripozicionimi mbulon mungesen");
        var c = r.caktimet().get(0);
        ok(c.planetiNisjes() == 3 && c.ripozicionim().oraMarrjes() == 1 && c.mberritjeOre() == 3, "Dy fazat kohore");
        ok(c.karburantPerdorur() == 5 && c.kostoOperative() == 15 && c.idRrugeveTeUdhetimit().equals(List.of(2, 1)), "Kosto dhe karburant te plote");
        var score = VleresimCivilizimi.llogarit(g, List.of(), paInvestime(), p, r);
        ok(score.distancaEPlanifikuar() == 17 && score.mungesaPasCaktimeve() == 0, "Score perfshin dy rruget");
        var para = SimulimEkzekutimi.ekzekuto(g, flota, r, .5);
        ok(para.stokuFinal().get("1:USHQIM") == 100 && para.numero("NE_RIPOZICIONIM") == 1 && para.karburantPerdorur() == 2, "Pa ngarkim para mberritjes");
        var fund = SimulimEkzekutimi.ekzekuto(g, flota, r, 3);
        ok(fund.njesiDorezuara() == 35 && fund.karburantPerdorur() == 5 && fund.kostoOperative() == 15, "Ekzekutim statik i dy fazave");
        var paraK = SimulimEkzekutimi.ekzekutoIntegruar(g, flota, 7, 2, paInvestime(), List.of(), List.of(), .5, 0, true);
        ok(paraK.anijetFinale().get(1).neUdhetim() && paraK.ekzekutimi().stokuFinal().get("1:USHQIM") == 100, "Kronologjia nuk teleporton anijen");
        VleresimCivilizimi.llogaritFaktik(List.of(), paInvestime(), paraK);
        var fundK = SimulimEkzekutimi.ekzekutoIntegruar(g, flota, 7, 2, paInvestime(), List.of(), List.of(), 3, 0, true);
        ok(fundK.ekzekutimi().njesiDorezuara() == 35 && fundK.ekzekutimi().karburantPerdorur() == 5, "Kronologjia dorezon pas ripozicionimit");
        ok(paraK.statistika().nisjeBosh() == 1 && paraK.statistika().boshAktive() == 1 && paraK.statistika().distanceBoshPerf() == 0, "Bosh aktiv nuk eshte perfunduar");
        ok(fundK.statistika().suksesBosh() == 1 && fundK.statistika().boshAktive() == 0 && fundK.statistika().distanceBoshPerf() == 7 && fundK.statistika().distanceNgarkuarPerf() == 10, "Distanca e perfunduar e dy fazave");
        var prish = SimulimEkzekutimi.ekzekutoIntegruar(g, flota, 7, 2, paInvestime(), List.of(), List.of(new NgjarjeKohore(.5, NgjarjeGalaktike.prishAnije(1), null)), 3, 0, true);
        ok(prish.statistika().deshtimBosh() == 1 && prish.statistika().boshAktive() == 0 && prish.statistika().distanceBoshPerf() == 0, "Prishja bosh ne statistika");
        ok(prish.ekzekutimi().njesiDorezuara() == 0 && prish.ekzekutimi().njesiHumbura() == 0 && prish.ekzekutimi().stokuFinal().get("1:USHQIM") == 100, "Prishja bosh nuk humb ngarkese");
        ok(prish.statistika().perditesimeShtese() == 1 && prish.statistika().kohePerditesimeshShteseNs() > 0 && prish.statistika().koheRiplanifikimiGjithsejNs() > prish.statistika().riplanifikimNs(), "Puna per ngjarjen matet vecmas nga rindertimi i planit");
        ok(Math.abs(paraK.statistika().distanceBoshVleresuar()-3.5)<1e-9, "Distanca e pjesshme ne horizont");
        ok(Math.abs(prish.statistika().distanceBoshVleresuar()-3.5)<1e-9, "Distanca para prishjes supozon progres linear");
        ok(fundK.statistika().distanceTotalVleresuar() == 17, "Distanca totale nuk numeron dy here udhetimin bosh");
        ok(fundK.statistika().statistikaRrugesh().kerkimeBosh() > 0 && fundK.statistika().statistikaRrugesh().nyjeBosh() > 0, "Kerkimet e ripozicionimit maten");
        var bllok = SimulimEkzekutimi.ekzekutoIntegruar(g, flota, 7, 2, paInvestime(), List.of(), List.of(new NgjarjeKohore(.5, NgjarjeGalaktike.blloko(1), null)), 3, 0, true);
        ok(bllok.ekzekutimi().njesiDorezuara() == 0 && bllok.ekzekutimi().stokuFinal().get("1:USHQIM") == 100, "Bllokimi para ngarkimit pengon transportin");
        var pak = new Anije(1, 3, 100, 4, 10, 1, 0, 1, 5, Set.of("USHQIM"));
        ok(PlanifikimMisioneve.meRipozicionim(g, p, List.of(pak), 7, List.of()).sasiaCaktuar() == 0, "Karburant i pamjaftueshem per dy fazat");
        var ndarje = List.of(new Anije(1, 1, 20, 10, 10, 1, 0, 1, 5, Set.of("USHQIM")), new Anije(2, 1, 20, 10, 10, 1, 0, 1, 5, Set.of("USHQIM")));
        var ndare = PlanifikimMisioneve.mePrioritet(g, p, ndarje, 7);
        ok(ndare.caktimet().size() == 2 && VleresimCivilizimi.llogarit(g, List.of(), paInvestime(), p, ndare).mungesaPasCaktimeve() == 0, "Score njeh pjeset e transferimit");
        var ndareK = SimulimEkzekutimi.ekzekutoIntegruar(g, ndarje, 7, 2, paInvestime(), List.of(), List.of(), 3, 0, true);
        ok(ndareK.ekzekutimi().njesiDorezuara() == 35 && ndareK.ekzekutimi().njesiHumbura() == 0, "Ndarja kronologjike pa dyfishim");
    }

    private static SimulimEkzekutimi.RezultatIntegruar probabilistik(Graf g, List<Anije> flota,
            double ore, double vonesa, boolean bosh) {
        return SimulimEkzekutimi.ekzekutoProbabilistik(g, flota, 7, 2, paInvestime(),
                List.of(), List.of(), ore, bosh, new SimulimEkzekutimi.PasiguriKronologjike(2026, vonesa));
    }
    private static void testoPasigurineKronologjike() {
        Graf g = transport();
        var flota = List.of(anije());
        var baz = integruar(g, flota, paInvestime(), List.of(), 2);
        var paVonese = probabilistik(g, flota, 2, 0, false);
        ok(baz.ekzekutimi().njesiDorezuara() == paVonese.ekzekutimi().njesiDorezuara(), "Besueshmeri 1 dhe pa vonese");
        var vonuar = probabilistik(g, flota, 2, 4, false);
        ok(vonuar.ekzekutimi().njesiDorezuara() == 0 && vonuar.anijetFinale().get(1).neUdhetim(), "Vonesa ruan anijen ne udhetim");
        ok(vonuar.anijetFinale().get(1).eLireNgaOra() > 2, "Disponueshmeria e perditesuar");
        var fund = probabilistik(g, flota, 6, 4, false);
        var perserit = probabilistik(g, flota, 6, 4, false);
        ok(baz.statistika().udhetimeMeVonese() == 0 && baz.statistika().vonesaCaktuarOre() == 0, "Pa vonese deterministe");
        ok(fund.statistika().udhetimeMeVonese() == 1 && fund.statistika().vonesaCaktuarOre() > 0 && fund.statistika().vonesaCaktuarOre() <= 4, "Vonesa e matur");
        ok(fund.statistika().vonesaCaktuarOre() == perserit.statistika().vonesaCaktuarOre(), "Statistikat e voneses riprodhohen");
        ok(fund.statistika().riplanifikimNs() > 0 && fund.statistika().kerkimeDijkstraResurse() > 0 && fund.statistika().nyjeDijkstraResurse() > 0, "Matje reale te riplanifikimit dhe kerkimit");
        ok(fund.statistika().kandidateResurse() > 0 && fund.statistika().furnizuesTeArritshem() >= fund.statistika().kandidateResurse(), "Kandidate dhe pruning konsistent");
        ok(fund.statistika().planifikimeAnijesh() > fund.riplanifikime()
                && fund.statistika().statistikaAnijesh().vizita() > 0
                && fund.statistika().statistikaAnijesh().equals(perserit.statistika().statistikaAnijesh()),
                "Statistikat kumulative te anijeve perfshijne inicializimin dhe riprodhohen");
        ok(fund.ekzekutimi().njesiDorezuara() == 35 && fund.ekzekutimi().kostoOperative() > 10, "Dorezim i vonuar dhe kosto shtese");
        ok(fund.ekzekutimi().equals(perserit.ekzekutimi()) && fund.riplanifikime() == perserit.riplanifikime(), "Seed i riprodhueshem");
        ok(vonuar.riplanifikime() > 1, "Ri-planifikim pas ndryshimit te orarit");
        var paBesim = new Anije(1, 1, 100, 10, 10, 1, 0, 0, 5, Set.of("USHQIM"));
        var deshtim = probabilistik(g, List.of(paBesim), 2, 0, false);
        ok(deshtim.ekzekutimi().njesiDorezuara() == 0 && deshtim.ekzekutimi().njesiHumbura() == 35, "Deshtim me probabilitet 1");
        ok(deshtim.ekzekutimi().numero("DESHTUAR") == 1 && deshtim.riplanifikime() > 1, "Deshtimi regjistrohet dhe riplanifikohet");
        ok(deshtim.statistika().deshtimProbabilistikNgarkuar() == 1 && deshtim.statistika().distanceNgarkuarPerf() == 0, "Deshtim probabilistik i matur");
        ok(deshtim.statistika().riskTotalParashikuar() == 1 && deshtim.statistika().riskMesatarParashikuar() == 1, "Risku i nisur sipas besueshmerise");
        ok(deshtim.statistika().distanceNgarkuarVleresuar() == 10, "Deshtimi probabilistik ne fund: distanca e vleresuar, jo mberritje e sigurt");
        g.shtoPlanet(new Planet(3, 2, 0, 100, 2, 2, 5));
        g.shtoRruge(new Rruge(2, 3, 1, 7, 1, 2, 0, 100, 1, true));
        var larg = List.of(new Anije(1, 3, 100, 10, 10, 1, 0, 1, 5, Set.of("USHQIM")));
        var bosh = probabilistik(g, larg, 1, 4, true);
        ok(bosh.anijetFinale().get(1).neUdhetim() && bosh.ekzekutimi().stokuFinal().get("1:USHQIM") == 100, "Vonesa bosh nuk ngarkon paraprakisht");
        var komplet = probabilistik(g, larg, 12, 4, true);
        ok(komplet.ekzekutimi().njesiDorezuara() == 35 && komplet.ekzekutimi().karburantPerdorur() == 5, "Pasiguri ne dy faza");
        Graf rrugeBoshZero = transport();
        rrugeBoshZero.shtoPlanet(new Planet(3, 2, 0, 100, 2, 2, 5));
        rrugeBoshZero.shtoRruge(new Rruge(2, 3, 1, 7, 1, 2, 0, 100, 0, true));
        var boshDeshtuar = probabilistik(rrugeBoshZero, larg, 1, 0, true);
        ok(boshDeshtuar.ekzekutimi().njesiDorezuara() == 0
                && boshDeshtuar.ekzekutimi().njesiHumbura() == 0
                && boshDeshtuar.ekzekutimi().stokuFinal().get("1:USHQIM") == 100
                && boshDeshtuar.anijetFinale().get(1).planetParaMberritjes() == 3,
                "Deshtimi bosh nuk teleporton anijen dhe nuk humb ngarkese");
        var prishjeVonuar = SimulimEkzekutimi.ekzekutoProbabilistik(transport(), flota,
                7, 2, paInvestime(), List.of(), List.of(new NgjarjeKohore(2,
                NgjarjeGalaktike.prishAnije(1), null)), 6, false,
                new SimulimEkzekutimi.PasiguriKronologjike(2026, 4));
        ok(prishjeVonuar.ekzekutimi().njesiHumbura() == 35
                && prishjeVonuar.ekzekutimi().njesiDorezuara() == 0
                && prishjeVonuar.anijetFinale().isEmpty(), "Ngjarja gjate voneses nuk numeron dy here ngarkesen");
        gabim(() -> new SimulimEkzekutimi.PasiguriKronologjike(1, -1));
        gabim(() -> new SimulimEkzekutimi.PasiguriKronologjike(1, Double.NaN));
    }

    private static void testoCivilizimin() {
        var cfg = new ModelCivilizimi.Konfigurim(.10);
        var g = njePlanet(0, 100, 0, 100);
        var a = SimulimEkzekutimi.ekzekutoCivilizim(g, List.of(), 7, 2, paInvestime(), List.of(), List.of(), 48, false, null, cfg);
        ok(a.demografia().fillestare() == 100 && a.demografia().perfundimtare() == 81, "Humbje 10% ne dite");
        ok(a.demografia().humbje() == 19 && a.demografia().dite() == 2, "Bilanc demografik");
        ok(a.gjendjaFinale().gjejPlanet(1).popullsia() == 81 && a.gjendjaFinale().gjejResurs(1,"USHQIM").konsumiDitor() == 81, "Popullsi dhe konsum dinamik");
        ok(a.mungesaReale() == 190, "Konsum 100 pastaj 90");
        ok(g.gjejPlanet(1).popullsia() == 100 && g.gjejResurs(1,"USHQIM").konsumiDitor() == 100, "Origjinali i pandryshuar");
        var baza = integruar(g, List.of(), paInvestime(), List.of(), 48);
        ok(baza.demografia() == null && baza.mungesaReale() == 200, "Varianti baze ruhet");
        var para = SimulimEkzekutimi.ekzekutoCivilizim(g, List.of(), 7, 2, paInvestime(), List.of(), List.of(), 23, false, null, cfg);
        ok(para.demografia().dite() == 0 && para.demografia().humbje() == 0, "Pa mbyllje ditore");
        var plote = SimulimEkzekutimi.ekzekutoCivilizim(njePlanet(100,100,0,100), List.of(),7,2,paInvestime(),List.of(),List.of(),48,false,null,cfg);
        ok(plote.demografia().mbijetesa() == 1, "Pa mungese nuk ka humbje");
        var score = VleresimCivilizimi.llogaritZgjeruar(List.of(), paInvestime(), a);
        ok(Math.abs(score.mbijetesa()-.81)<1e-9 && Math.abs(score.civilizationScore()-20.25)<1e-9, "Score perdor mbijetesen e modeluar");
        var p = new Infrastrukture(1,1,"Laborator",1,20,0,40,50,1);
        var inv = Knapsack.dp(List.of(p),1);
        var pa = SimulimEkzekutimi.ekzekutoCivilizim(g,List.of(),7,2,inv,List.of(),List.of(),23,false,null,cfg);
        var pas = SimulimEkzekutimi.ekzekutoCivilizim(g,List.of(),7,2,inv,List.of(),List.of(),24,false,null,cfg);
        ok(VleresimCivilizimi.llogaritZgjeruar(List.of(p),inv,pa).progresiShkencorProxy()==0, "Pa perfundim nuk ka progres");
        var z = VleresimCivilizimi.llogaritZgjeruar(List.of(p),inv,pas);
        ok(z.progresiShkencorProxy()==1 && z.zhvillimiStrategjikProxy()==1, "Vetem ndertimi i perfunduar");
        var meHyrje = SimulimEkzekutimi.ekzekutoCivilizim(g,List.of(),7,2,paInvestime(),List.of(),
                List.of(new NgjarjeKohore(24,null,null,new NgjarjeKohore.Popullsi(1,95))),48,false,null,cfg);
        ok(meHyrje.demografia().fillestare() == 100 && meHyrje.demografia().hyrjePopullsie() == 5
                && meHyrje.demografia().perfundimtare() == 86 && meHyrje.demografia().humbje() == 19,
                "Hyrjet pas humbjes ditore nuk maskojne vdekjet e modeluara");
        ok(Math.abs(meHyrje.demografia().mbijetesa() - 86.0/105) < 1e-9
                && meHyrje.mungesaReale() == 195, "Mbijetesa dhe konsumi dinamik pas ndryshimit te popullsise");
        var koloniVonuar = new NgjarjeKohore.VendndodhjeRe(
                new Planet(2,1,1,900,5,5,5,Planet.Lloji.KOLONI),
                List.of(new ResursPlanet(2,"USHQIM",0,10,0,100)),List.of());
        var paMatje = integruar(g,List.of(),paInvestime(),List.of(new NgjarjeKohore(25,null,null,koloniVonuar)),26);
        var scorePaMatje = VleresimCivilizimi.llogaritFaktik(List.of(),paInvestime(),paMatje);
        ok(!paMatje.nevojaNetoSipasResursit().containsKey("2:USHQIM")
                && scorePaMatje.mbulimiIPopullsise() == 0,
                "Kolonia e shtuar pas mbylljes ditore nuk merr mbulim faktik te pamatur");
        gabim(() -> new ModelCivilizimi.Konfigurim(-.1));
        gabim(() -> new ModelCivilizimi.Konfigurim(Double.NaN));
    }

    public static void main(String[] args) throws Exception {
        testoCivilizimin();
        testoRipozicionimin();
        testoPasigurineKronologjike();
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
        var real = LexuesCSV.lexoGraf(Path.of("data/test5"));
        var anijet = LexuesCSV.lexoAnije(Path.of("data/test5/anijet.csv"), real);
        var shperndarja = ShperndarjeGreedy.meUrgjence(real, 7, 2);
        var misionet = PlanifikimMisioneve.mePrioritet(real, shperndarja, anijet, 7);
        var ekzekutim = SimulimEkzekutimi.ekzekuto(real, anijet, misionet, 168);
        ok(ekzekutim.statuset().size() == misionet.misionet().size(), "Status per secilin mision");
        ok(ekzekutim.njesiDorezuara() + ekzekutim.njesiHumbura()
                <= misionet.sasiaCaktuar(), "Pa sasira te shpikura");
        ok(misionet.sasiaCaktuar() == 560, "Regresion i Fazes 5");
        testoKronologjine();
        testoRiplanifikiminEGrupuar();
        System.out.println("TE GJITHA TESTET E SIMULIMIT KALUAN: " + teste + "/" + teste);
    }
}
