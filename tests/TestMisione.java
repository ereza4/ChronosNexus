import graf.LexuesCSV;
import algoritme.PlanifikimMisioneve;
import algoritme.PlanifikimMisioneve.RezultatMisioneve;
import algoritme.ShperndarjeGreedy.RezultatShperndarjeje;
import algoritme.ShperndarjeGreedy;
import graf.Graf;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import model.Anije;
import model.CaktimMisioni;
import model.Planet;
import model.ResursPlanet;
import model.Rruge;

/** Teste pa JUnit, te varura vetem nga src/ dhe data/test5. */
public class TestMisione {
    private static int teste = 0;

    public static void main(String[] args) throws IOException {
        Graf graf = LexuesCSV.lexoGraf(Path.of("data", "test5"));
        List<Anije> flota = LexuesCSV.lexoAnije(Path.of("data", "test5", "anijet.csv"), graf);
        RezultatShperndarjeje f4 = ShperndarjeGreedy.meUrgjence(graf, 7, 2);
        RezultatMisioneve radhe = PlanifikimMisioneve.sipasRadhes(graf, f4, flota, 7);
        RezultatMisioneve prioritet = PlanifikimMisioneve.mePrioritet(graf, f4, flota, 7);

        ok(flota.size() == 7, "Lexohen 7 anije nga CSV");
        ok(f4.planet().size() == 7 && f4.sasiaPlanifikuar() == 575,
                "Perdor pa ndryshim 7 planet e Fazes 4");
        ok(radhe.misionet().size() == 7 && prioritet.misionet().size() == 7,
                "Te dy variantet gjenerojne nga 7 misione");
        ok(radhe.sasiaCaktuar() + radhe.sasiaShtyre() == 575
                && prioritet.sasiaCaktuar() + prioritet.sasiaShtyre() == 575,
                "Asnje njesi nuk humbet dhe as krijohet");
        ok(radhe.sasiaCaktuar() > 0 && prioritet.sasiaCaktuar() > 0,
                "Ka misione te realizueshme ne dataset");
        ok(radhe.arsyetEShtyrjes().size() >= 1 && prioritet.arsyetEShtyrjes().size() >= 1,
                "Misionet pa anije realizuese shtyhen, nuk shenohen si te kryera");
        ok(kontrolloKufizimet(radhe, flota) && kontrolloKufizimet(prioritet, flota),
                "Karburanti, kapaciteti, koha, pozicioni dhe afati respektohen");
        ok(kontrolloMagazinat(radhe, graf) && kontrolloMagazinat(prioritet, graf),
                "Magazinat nuk tejkalohen ne oraret reale te mberritjes");
        ok(graf.gjejResurs(1, "USHQIM").stoku() == 500
                && flota.get(0).karburantiAktual() == 25,
                "Stoku real dhe objektet Anije nuk ndryshohen");
        ok(radhe.misionet().stream().allMatch(m -> m.transferimi().sasia() > 0),
                "Misionet lidhen me transferime pozitive");
        ok(prioritet.misionet().stream().allMatch(m -> m.prioritet(0) >= 0),
                "Prioritetet jane jonegative");

        Graf dy = dyPlanete();
        RezultatShperndarjeje plan = ShperndarjeGreedy.baze(dy, 2, 0);
        ok(plan.planet().size() == 1 && plan.sasiaPlanifikuar() == 8,
                "Test i pavarur me nje transferim prej 8 njesish");
        Anije a = anije(1, 1, 10, 10, 1, 0, 0.9, 2, Set.of("USHQIM"));
        RezultatMisioneve suksesi = PlanifikimMisioneve.mePrioritet(dy, plan, List.of(a), 2);
        var stat = PlanifikimMisioneve.mePrioritet(dy, plan, List.of(a, anije(2, 2, 10, 10, 1, 0, 1, 0, Set.of("USHQIM"))), 2).statistikaAnijesh();
        ok(stat.potencial() == 2 && stat.vizita() == 1 && stat.pranuar() == 1 && stat.shmangur() == 1 && stat.reduktimPct() == 50, "Indeksi i anijeve: nje vizite e shmangur");
        ok(suksesi.caktimet().size() == 1 && suksesi.sasiaCaktuar() == 8,
                "Anije e pershtatshme caktohet ne mision");
        ok(suksesi.caktimet().get(0).mberritjeOre() == 1.0,
                "Koha e udhetimit llogaritet ne ore");
        ok(suksesi.caktimet().get(0).kostoOperative() == 2.0,
                "Kosto operative = ore udhetimi * kostoPerOre");
        ok(Math.abs(suksesi.caktimet().get(0).besueshmeriaTotale() - 0.81) < 1e-9,
                "Besueshmeria e rruges shumezohet me ate te anijes");
        ok(shtyhet(dy, plan, anije(2, 1, 7, 10, 1, 0, 1, 0, Set.of("USHQIM"))),
                "Kapacitet ngarkese i pamjaftueshem");
        ok(shtyhet(dy, plan, anije(2, 1, 10, 1, 1, 0, 1, 0, Set.of("USHQIM"))),
                "Karburant i pamjaftueshem");
        ok(shtyhet(dy, plan, anije(2, 2, 10, 10, 1, 0, 1, 0, Set.of("USHQIM"))),
                "Pa anije ne origjine (nuk supozohet ripozicionim) ");
        ok(shtyhet(dy, plan, anije(2, 1, 10, 10, 1, 0, 1, 0, Set.of("ENERGJI"))),
                "Lloji i ngarkeses duhet te lejohet");
        ok(shtyhet(dy, plan, anije(2, 1, 10, 10, 1, 50, 1, 0, Set.of("USHQIM"))),
                "Disponueshmeri pas afatit => shtyhet");
        ok(shtyhet(dy, plan, anije(2, 1, 10, 10, 0.01, 0, 1, 0, Set.of("USHQIM"))),
                "Anije shume e ngadalshme e humb afatin");
        ok(PlanifikimMisioneve.sipasRadhes(dy, plan, List.of(), 2).arsyetEShtyrjes().size() == 1,
                "Flote boshe: asnje mision nuk quhet i kryer");
        RezultatMisioneve meTeShpejten = PlanifikimMisioneve.sipasRadhes(dy, plan,
                List.of(a, anije(3, 1, 10, 10, 2, 0, 1, 4, Set.of("USHQIM"))), 2);
        ok(meTeShpejten.caktimet().get(0).idAnije() == 3,
                "Zgjidhet anija me mberritjen me te hershme");
        RezultatMisioneve meTeLiren = PlanifikimMisioneve.sipasRadhes(dy, plan,
                List.of(a, anije(3, 1, 10, 10, 1, 0, 1, 1, Set.of("USHQIM"))), 2);
        ok(meTeLiren.caktimet().get(0).idAnije() == 3,
                "Barazi ne kohe: fiton kostoja me e vogel");
        RezultatMisioneve meBesueshmen = PlanifikimMisioneve.sipasRadhes(dy, plan,
                List.of(a, anije(3, 1, 10, 10, 1, 0, 1, 2, Set.of("USHQIM"))), 2);
        ok(meBesueshmen.caktimet().get(0).idAnije() == 3,
                "Barazi ne kohe/kosto: fiton besueshmeria me e larte");
        RezultatMisioneve baraziId = PlanifikimMisioneve.sipasRadhes(dy, plan,
                List.of(anije(3, 1, 10, 10, 1, 0, 1, 0, Set.of("USHQIM")),
                        anije(2, 1, 10, 10, 1, 0, 1, 0, Set.of("USHQIM"))), 2);
        ok(baraziId.caktimet().get(0).idAnije() == 2,
                "Barazi e plote: ID me e vogel");
        ok(PlanifikimMisioneve.sipasRadhes(dy, plan, List.of(a), 2)
                .caktimet().get(0).mision().afatStrikt(),
                "Afati i shterimit fizik eshte strikt");
        ok(shtyhet(dy, plan, anije(4, 1, 10, 10, 1, 27.8, 1, 0, Set.of("USHQIM"))),
                "Mberritja ne kufirin e shterimit nuk pranohet");
        ok(suksesi.caktimet().get(0).nisjeOre() == 0,
                "Disponueshmeria e menjehershme jep nisje ne t=0");

        List<Anije> dyAnije = List.of(
                anije(10, 1, 5, 10, 1, 0, 1, 2, Set.of("USHQIM")),
                anije(11, 1, 4, 10, 1, 0, 1, 2, Set.of("USHQIM")));
        RezultatMisioneve ndare = PlanifikimMisioneve.mePrioritet(dy, plan, dyAnije, 2);
        ok(ndare.statistikaAnijesh().vizita() == 4 && ndare.statistikaAnijesh().pranuar() == 2 && ndare.statistikaAnijesh().refuzuar() == 2, "Ndarja numeron dy kalime pa fshehur refuzimet");
        ok(ndare.caktimet().size() == 2 && ndare.sasiaCaktuar() == 8
                && ndare.sasiaShtyre() == 0, "Dy anije mbulojne transferimin prej 8 njesish");
        ok(ndare.caktimet().get(0).mision().transferimi().sasia() == 5
                && ndare.caktimet().get(1).mision().transferimi().sasia() == 3
                && ndare.misionet().stream().map(m -> m.id()).distinct().count() == 2,
                "Pjeset 5 dhe 3 kane ID unike dhe nuk dyfishojne sasine");
        ok(kontrolloKufizimet(ndare, dyAnije) && kontrolloMagazinat(ndare, dy)
                && ndare.caktimet().stream().mapToDouble(CaktimMisioni::karburantPerdorur).sum() == 4,
                "Cdo udhetim paguan karburantin dhe respekton kufizimet");
        ok(PlanifikimMisioneve.sipasRadhes(dy, plan, dyAnije, 2).sasiaCaktuar() == 8
                && PlanifikimMisioneve.mePrioritet(dy, plan, List.of(dyAnije.get(1), dyAnije.get(0)), 2)
                    .caktimet().equals(ndare.caktimet()), "Ndarja funksionon ne dy variantet dhe eshte deterministe");
        RezultatMisioneve pamjaftueshem = PlanifikimMisioneve.mePrioritet(dy, plan,
                List.of(dyAnije.get(0), anije(12, 1, 2, 10, 1, 0, 1, 2, Set.of("USHQIM"))), 2);
        ok(pamjaftueshem.sasiaCaktuar() == 0 && pamjaftueshem.sasiaShtyre() == 8
                && pamjaftueshem.misionet().size() == 1,
                "Kur shuma e kapaciteteve nuk mjafton nuk kryhet rezervim i pjesshem");
        ok(PlanifikimMisioneve.mePrioritet(dy, plan, List.of(dyAnije.get(0),
                anije(12, 1, 4, 10, 1, 50, 1, 2, Set.of("USHQIM"))), 2).sasiaCaktuar() == 0,
                "Anija e vonuar nuk perdoret per ndarje");
        ok(PlanifikimMisioneve.mePrioritet(dy, plan, List.of(dyAnije.get(0),
                anije(12, 1, 4, 1, 1, 0, 1, 2, Set.of("USHQIM"))), 2).sasiaCaktuar() == 0,
                "Anija pa karburant nuk perdoret per ndarje");
        ok(PlanifikimMisioneve.mePrioritet(dy, plan, List.of(dyAnije.get(0), dyAnije.get(1), a), 2)
                .caktimet().size() == 1, "Kur nje anije mjafton ruhet zgjedhja e plote");

        Graf tre = trePlanete();
        RezultatShperndarjeje shperndarja3 = ShperndarjeGreedy.baze(tre, 2, 0);
        ok(shperndarja3.planet().size() == 2, "Dy transfere zinxhir ne nje graf te vogel");
        RezultatMisioneve zinxhir = PlanifikimMisioneve.sipasRadhes(tre, shperndarja3,
                List.of(anije(1, 1, 20, 5, 1, 0, 1, 0, Set.of("USHQIM", "ENERGJI"))), 2);
        ok(zinxhir.caktimet().size() == 2 && zinxhir.caktimet().get(0).idAnije() == 1
                && zinxhir.caktimet().get(1).idAnije() == 1,
                "E njejta anije mund te beje mision pasues nga destinacioni i pare");
        ok(zinxhir.caktimet().get(1).nisjeOre() >= zinxhir.caktimet().get(0).mberritjeOre(),
                "Misionet e nje anijeje nuk mbivendosen");
        ok(zinxhir.caktimet().get(1).karburantPerdorur() == 2.0,
                "Karburanti llogaritet per rrugen e dyte");
        RezultatMisioneve karburantiKonsumuar = PlanifikimMisioneve.sipasRadhes(tre, shperndarja3,
                List.of(anije(1, 1, 20, 3, 1, 0, 1, 0, Set.of("USHQIM", "ENERGJI"))), 2);
        ok(karburantiKonsumuar.caktimet().size() == 1
                && karburantiKonsumuar.arsyetEShtyrjes().size() == 1,
                "Karburanti nuk rigjenerohet mes misioneve");
        ok(zinxhir.sasiaCaktuar() + zinxhir.sasiaShtyre() == shperndarja3.sasiaPlanifikuar(),
                "Konservimi i sasive per zinxhir misioneve");

        Graf magazine = dyPlaneteMeMagazineTeNgushte();
        RezultatShperndarjeje planMagazina = ShperndarjeGreedy.baze(magazine, 2, 0);
        ok(planMagazina.sasiaPlanifikuar() == 51,
                "Faza 4 llogarit 51 njesi ne oren baze 12");
        ok(shtyhet(magazine, planMagazina,
                anije(8, 1, 100, 10, 2, 0, 1, 0, Set.of("USHQIM"))),
                "Anija shume e shpejte mund ta tejkaloje magazinen");
        RezultatMisioneve alternativaMagazine = PlanifikimMisioneve.sipasRadhes(magazine,
                planMagazina, List.of(anije(8, 1, 100, 10, 2, 0, 1, 0, Set.of("USHQIM")),
                        anije(9, 1, 100, 10, 1, 0, 1, 0, Set.of("USHQIM"))), 2);
        ok(alternativaMagazine.caktimet().size() == 1
                && alternativaMagazine.caktimet().get(0).idAnije() == 9,
                "Kerkohet anija tjeter kur e shpejta nuk ka hapesire ne magazine");

        Graf perparesia = trePlaneteKonkurruese();
        RezultatShperndarjeje planPerparesie = ShperndarjeGreedy.baze(perparesia, 2, 0);
        ok(planPerparesie.planet().size() == 2,
                "Dy misione konkurrojne per te njejten anije");
        List<Anije> njeAnije = List.of(anije(1, 1, 20, 10, 1, 0, 1, 0, Set.of("USHQIM")));
        RezultatMisioneve rRadhe = PlanifikimMisioneve.sipasRadhes(
                perparesia, planPerparesie, njeAnije, 2);
        RezultatMisioneve rPrioritet = PlanifikimMisioneve.mePrioritet(
                perparesia, planPerparesie, njeAnije, 2);
        ok(rRadhe.caktimet().size() == 1 && rRadhe.caktimet().get(0)
                .mision().transferimi().te() == 2,
                "Renditja baze cakton kerkesen e pare ne liste");
        ok(rPrioritet.caktimet().size() == 1 && rPrioritet.caktimet().get(0)
                .mision().transferimi().te() == 3,
                "Greedy me prioritet favorizon misionin me rendesi/afat me te larte");
        ok(rRadhe.sasiaCaktuar() + rRadhe.sasiaShtyre()
                == rPrioritet.sasiaCaktuar() + rPrioritet.sasiaShtyre(),
                "Varianti me prioritet ndryshon zgjedhjen, jo sasine totale te kerkuar");

        Graf eBllokuar = dyPlanete();
        Graf grafNdryshuar = new Graf();
        for (var planet : eBllokuar.planetet()) grafNdryshuar.shtoPlanet(planet);
        for (var res : eBllokuar.resurset()) grafNdryshuar.shtoResurs(res);
        grafNdryshuar.shtoRruge(new Rruge(1, 1, 2, 1, 1, 2, 0, 50, .9, false));
        gabim(() -> PlanifikimMisioneve.sipasRadhes(grafNdryshuar, plan, List.of(a), 2),
                "Plani i Fazes 4 refuzohet nese rruga u bllokua pas planifikimit");
        RezultatShperndarjeje rezervaGabim = new RezultatShperndarjeje("BAZE",
                plan.parashikimet(), plan.planet(), plan.mungesaPaMbuluara(),
                Map.of(), plan.kapacitetRezervuar(), 0);
        gabim(() -> PlanifikimMisioneve.sipasRadhes(dy, rezervaGabim, List.of(a), 2),
                "Rezervimet e pasakta te Fazes 4 refuzohen");

        gabim(() -> PlanifikimMisioneve.mePrioritet(dy, plan, List.of(a, a), 2),
                "ID anije te perseritura refuzohen");
        gabim(() -> PlanifikimMisioneve.mePrioritet(dy, plan, List.of(a), 0),
                "Horizont zero refuzohet");
        gabim(() -> new Anije(1, 1, 10, 11, 10, 1, 0, 1, 1, Set.of("USHQIM")),
                "Karburanti mbi rezervuarin refuzohet");
        gabim(() -> new Anije(1, 1, 10, 10, 10, Double.NaN, 0, 1, 1, Set.of("USHQIM")),
                "Shpejtesi NaN refuzohet");
        gabim(() -> new Anije(1, 1, 10, 10, 10, 1, 0, 1.1, 1, Set.of("USHQIM")),
                "Besueshmeri jashte [0,1] refuzohet");
        gabim(() -> new Anije(1, 1, 10, 10, 10, 1, 0, 1, -1, Set.of("USHQIM")),
                "Kosto operative negative refuzohet");
        gabim(() -> new Anije(1, 1, 10, 10, 10, 1, 0, 1, 1, Set.of("")),
                "Lloj resursi bosh refuzohet");
        ok(a.pranon("ushqim") && !a.pranon("energji"),
                "Normalizimi i emrit te resursit");

        Path skedar = Files.createTempFile("anijet_faza5", ".csv");
        try {
            String titull = "id,planetiAktual,kapacitetiNgarkeses,karburantiAktual,kapacitetiKarburantit,shpejtesia,eLireNgaOra,besueshmeria,kostoPerOre,resursetLejuara\n";
            String rresht = "1,1,10,10,10,1,0,0.9,2,USHQIM\n";
            Files.writeString(skedar, titull + rresht + rresht);
            gabimIO(() -> LexuesCSV.lexoAnije(skedar, dy), "CSV refuzon ID te perseritur");
            Files.writeString(skedar, titull + "1,88,10,10,10,1,0,0.9,2,USHQIM\n");
            gabimIO(() -> LexuesCSV.lexoAnije(skedar, dy), "CSV refuzon planet te panjohur");
            Files.writeString(skedar, "titull,i,gabuar\n" + rresht);
            gabimIO(() -> LexuesCSV.lexoAnije(skedar, dy), "CSV refuzon kryetitull te gabuar");
            Files.writeString(skedar, titull + "1,1,10,10,10,Infinity,0,0.9,2,USHQIM\n");
            gabimIO(() -> LexuesCSV.lexoAnije(skedar, dy), "CSV refuzon Infinity");
        } finally {
            Files.deleteIfExists(skedar);
        }
        ok(f4.stokRezervuar().get("1:USHQIM") == 145,
                "Rezervimet e Fazes 4 nuk ndryshojne pas planifikimit te anijeve");
        System.out.println("TE GJITHA TESTET E FAZES 5 KALUAN: " + teste + "/" + teste);
    }

    private static boolean kontrolloMagazinat(RezultatMisioneve r, Graf graf) {
        for (CaktimMisioni c : r.caktimet()) {
            var t = c.mision().transferimi();
            var res = graf.gjejResurs(t.te(), t.lloji());
            double sasia = 0;
            for (CaktimMisioni v : r.caktimet()) {
                if (v.mision().transferimi().te() == t.te()
                        && v.mision().transferimi().lloji().equals(t.lloji())
                        && v.mberritjeOre() <= c.mberritjeOre()) {
                    sasia += v.mision().transferimi().sasia();
                }
            }
            double stokTeorik = res.stoku() +
                    (res.prodhimiDitor() - (double) res.konsumiDitor())
                    * c.mberritjeOre() / 24.0;
            if (Math.max(0, stokTeorik) + sasia > res.kapacitetiMagazinimit()) return false;
        }
        return true;
    }

    private static boolean kontrolloKufizimet(RezultatMisioneve r, List<Anije> anijet) {
        Map<Integer, Anije> flota = new HashMap<>();
        for (Anije a : anijet) flota.put(a.id(), a);
        Map<Integer, Double> lireNga = new HashMap<>();
        Map<Integer, Double> karburanti = new HashMap<>();
        Map<Integer, Integer> planet = new HashMap<>();
        for (Anije a : anijet) {
            lireNga.put(a.id(), a.eLireNgaOra());
            karburanti.put(a.id(), a.karburantiAktual());
            planet.put(a.id(), a.planetiAktual());
        }
        Set<Integer> idMisioneve = new HashSet<>();
        for (CaktimMisioni c : r.caktimet()) {
            Anije a = flota.get(c.idAnije());
            if (a == null || !idMisioneve.add(c.mision().id())
                    || c.mision().transferimi().sasia() > a.kapacitetiNgarkeses()
                    || !a.pranon(c.mision().transferimi().lloji())
                    || planet.get(a.id()) != c.mision().transferimi().nga()
                    || c.nisjeOre() + 1e-8 < lireNga.get(a.id())
                    || c.karburantPerdorur() > karburanti.get(a.id()) + 1e-8
                    || (c.mision().afatStrikt()
                        ? c.mberritjeOre() >= c.mision().afatiOre()
                        : c.mberritjeOre() > c.mision().afatiOre() + 1e-8)) return false;
            karburanti.put(a.id(), karburanti.get(a.id()) - c.karburantPerdorur());
            lireNga.put(a.id(), c.mberritjeOre());
            planet.put(a.id(), c.mision().transferimi().te());
        }
        return true;
    }

    private static boolean shtyhet(Graf graf, RezultatShperndarjeje r, Anije a) {
        RezultatMisioneve rez = PlanifikimMisioneve.mePrioritet(graf, r, List.of(a), 2);
        return rez.caktimet().isEmpty() && rez.arsyetEShtyrjes().size() == 1;
    }

    private static Anije anije(int id, int planet, long kapacitet, double karburant,
            double shpejtesi, double eLireNga, double besueshmeri, double kosto, Set<String> lloje) {
        return new Anije(id, planet, kapacitet, karburant, Math.max(karburant, 1),
                shpejtesi, eLireNga, besueshmeri, kosto, lloje);
    }

    private static Graf dyPlanete() {
        Graf g = new Graf();
        for (int i = 1; i <= 2; i++) g.shtoPlanet(new Planet(i, i, 0, 100, 5, 5, 5));
        g.shtoResurs(new ResursPlanet(1, "USHQIM", 0, 0, 100, 150));
        g.shtoResurs(new ResursPlanet(2, "USHQIM", 0, 10, 12, 100));
        g.shtoRruge(new Rruge(1, 1, 2, 1, 1, 2, 0, 50, .9, true));
        return g;
    }

    private static Graf trePlaneteKonkurruese() {
        Graf g = new Graf();
        g.shtoPlanet(new Planet(1, 0, 0, 100, 5, 5, 5));
        g.shtoPlanet(new Planet(2, 1, 0, 100, 5, 5, 2));
        g.shtoPlanet(new Planet(3, 0, 1, 100, 5, 5, 10));
        g.shtoResurs(new ResursPlanet(1, "USHQIM", 0, 0, 100, 200));
        g.shtoResurs(new ResursPlanet(2, "USHQIM", 0, 10, 12, 100));
        g.shtoResurs(new ResursPlanet(3, "USHQIM", 0, 10, 10, 100));
        g.shtoRruge(new Rruge(1, 1, 2, 1, 1, 2, 0, 100, .9, true));
        g.shtoRruge(new Rruge(2, 1, 3, 1, 1, 2, 0, 100, .9, true));
        return g;
    }

    private static Graf dyPlaneteMeMagazineTeNgushte() {
        Graf g = new Graf();
        for (int i = 1; i <= 2; i++) g.shtoPlanet(new Planet(i, i, 0, 100, 5, 5, 5));
        g.shtoResurs(new ResursPlanet(1, "USHQIM", 0, 0, 1000, 2000));
        g.shtoResurs(new ResursPlanet(2, "USHQIM", 0, 100, 99, 100));
        g.shtoRruge(new Rruge(1, 1, 2, 1, 12, 2, 0, 1000, .9, true));
        return g;
    }

    private static Graf trePlanete() {
        Graf g = new Graf();
        for (int i = 1; i <= 3; i++) g.shtoPlanet(new Planet(i, i, 0, 100, 5, 5, 5));
        g.shtoResurs(new ResursPlanet(1, "USHQIM", 0, 0, 100, 150));
        g.shtoResurs(new ResursPlanet(2, "USHQIM", 0, 10, 12, 100));
        g.shtoResurs(new ResursPlanet(2, "ENERGJI", 0, 0, 100, 150));
        g.shtoResurs(new ResursPlanet(3, "ENERGJI", 0, 10, 12, 100));
        g.shtoRruge(new Rruge(1, 1, 2, 1, 1, 2, 0, 50, .9, true));
        g.shtoRruge(new Rruge(2, 2, 3, 1, 1, 2, 0, 50, .9, true));
        return g;
    }

    private static void ok(boolean kushti, String mesazhi) {
        if (!kushti) throw new AssertionError("DESHTOI: " + mesazhi);
        teste++;
        System.out.println("OK: " + mesazhi);
    }

    @FunctionalInterface private interface Veprim { void bej() throws Exception; }

    private static void gabim(Veprim v, String mesazhi) {
        boolean deshtoi = false;
        try { v.bej(); } catch (IllegalArgumentException ex) { deshtoi = true; }
        catch (Exception ex) { throw new AssertionError("Gabim i papritur", ex); }
        ok(deshtoi, mesazhi);
    }

    private static void gabimIO(Veprim v, String mesazhi) {
        gabim(v, mesazhi);
    }
}
