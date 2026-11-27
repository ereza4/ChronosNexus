import graf.LexuesCSV;
import algoritme.PlanifikimMisioneve;
import algoritme.PlanifikimMisioneve.RezultatMisioneve;
import algoritme.ShperndarjeGreedy.RezultatShperndarjeje;
import algoritme.ShperndarjeGreedy;
import graf.Dijkstra;
import graf.Graf;
import graf.Dijkstra.RezultatRruge;
import java.nio.file.Path;
import java.util.List;
import model.Anije;
import model.Rruge;

/** Teste te rrjedhes se integruar, pa prekur testet e Fazave 1-7. */
public class TestIntegrimFinal {
    private static int teste = 0;
    private static final Path DATA = Path.of("data", "test5");

    private static void kontrollo(boolean kushti, String pershkrimi) {
        if (!kushti) throw new AssertionError("DESHTOI: " + pershkrimi);
        teste++;
        System.out.println("OK: " + pershkrimi);
    }

    private static void refuzo(Provues veprimi, String pershkrimi) throws Exception {
        boolean hodhi = false;
        try { veprimi.provo(); }
        catch (IllegalArgumentException e) { hodhi = true; }
        kontrollo(hodhi, pershkrimi);
    }

    @FunctionalInterface
    interface Provues { void provo() throws Exception; }

    private static void verifikoPasNgjarjes(Main.RezultatIntegrimi r,
            List<Anije> flota) {
        Graf aktual = r.grafPasNgjarjes();
        RezultatShperndarjeje shp = ShperndarjeGreedy.meUrgjence(
                aktual, r.horizontDite(), r.diteRezerve());
        RezultatMisioneve mis = PlanifikimMisioneve.mePrioritet(
                aktual, shp, flota, r.horizontDite());
        kontrollo(shp.equals(r.shperndarjaPasNgjarjes()),
                "Pas ngjarjes, resurset perputhen me rillogaritjen nga zero");
        kontrollo(mis.equals(r.misionetPasNgjarjes()),
                "Pas ngjarjes, misionet perputhen me rillogaritjen nga zero");
    }

    public static void main(String[] args) throws Exception {
        Main.RezultatIntegrimi fill = Main.ekzekuto(DATA, 7, 2, 100, "pa");
        Graf g = fill.grafFillestar();
        List<Anije> flota = LexuesCSV.lexoAnije(DATA.resolve("anijet.csv"), g);
        kontrollo(g.numriPlanetave() == 5 && g.numriRrugeve() == 8 && g.numriResurseve() == 10,
                "Leximi i grafit, rrugeve dhe resurseve nga Main");
        kontrollo(fill.nrAnijesh() == 7 && fill.nrProjektesh() == 6,
                "Leximi i anijeve dhe projekteve te infrastruktures");
        kontrollo(fill.dp().pike() == 148.0 && fill.greedy().pike() == 146.0,
                "Knapsack DP dhe Greedy lidhen me Main");
        kontrollo(fill.parashikimet().size() == 10
                && fill.parashikimet().stream().filter(p -> p.mungesa() > 0).count() == 4,
                "Parashikimi i mungesave lidhet me Main");
        kontrollo(fill.shperndarjaFillestare().sasiaPlanifikuar() == 575,
                "Greedy i resurseve krijon 575 njesi ne plan");
        kontrollo(fill.misionetFillestare().sasiaCaktuar() == 560
                && fill.misionetFillestare().caktimet().size() == 5,
                "Greedy i misioneve cakton 560 njesi ne 5 misione");
        kontrollo(fill.misionetFillestare().sasiaCaktuar()
                + fill.misionetFillestare().sasiaShtyre()
                == fill.shperndarjaFillestare().sasiaPlanifikuar(),
                "Sasite e misioneve te caktuara dhe te shtyra ruhen");
        kontrollo(fill.rrugaFillestare().uGjet()
                && fill.rrugaFillestare().equals(fill.rrugaPasNgjarjes()),
                "Dijkstra ne Main ruan te njejten rruge pa ngjarje");
        kontrollo(fill.ngjarja() == null && fill.raportNgjarjeje() == null
                && fill.shperndarjaFillestare().equals(fill.shperndarjaPasNgjarjes()),
                "Opsioni pa nuk krijon ngjarje dhe nuk rillogarit planet");
        kontrollo(g.rruget().stream().filter(Rruge::disponueshme).count() == 7,
                "Grafi origjinal nuk ndryshon gjate planifikimit");

        Main.RezultatIntegrimi demo = Main.ekzekuto(DATA, 7, 2, 100, "demo");
        kontrollo(demo.ngjarja() != null && demo.raportNgjarjeje() != null,
                "Demo krijon dhe perpunon nje ngjarje reale");
        int skaj = demo.ngjarja().idRruge();
        kontrollo(demo.grafFillestar().rruget().stream().anyMatch(x -> x.id() == skaj && x.disponueshme())
                && demo.grafPasNgjarjes().rruget().stream().anyMatch(x -> x.id() == skaj && !x.disponueshme()),
                "Ngjarja bllokon vetem ne gjendjen e re, jo ne origjinal");
        kontrollo(demo.raportNgjarjeje().resurseRillogaritur()
                && demo.raportNgjarjeje().misioneRillogaritur(),
                "Bllokimi i rruges te planifikuar rillogarit resurset dhe misionet");
        kontrollo(demo.raportNgjarjeje().cacheInvaliduar() >= 1,
                "Invalidimi i cache-it per rrugen e perdorur");
        verifikoPasNgjarjes(demo, flota);

        Main.RezultatIntegrimi hap = Main.ekzekuto(DATA, 7, 2, 100, "hap:4");
        kontrollo(hap.raportNgjarjeje().invalidimGlobal(),
                "Hapja e rruges kerkon invalidim global");
        verifikoPasNgjarjes(hap, flota);

        Main.RezultatIntegrimi prish = Main.ekzekuto(DATA, 7, 2, 100, "prish:1");
        kontrollo(!prish.raportNgjarjeje().resurseRillogaritur()
                && prish.raportNgjarjeje().misioneRillogaritur(),
                "Prishja e anijes rillogarit vetem misionet");
        kontrollo(prish.nrAnijesh() == 7 && prish.nrAnijeshPasNgjarjes() == 6,
                "Prishja e anijes reflektohet ne numrin e anijeve aktive");
        kontrollo(prish.misionetPasNgjarjes().caktimet().stream()
                .noneMatch(c -> c.idAnije() == 1),
                "Anija e prishur nuk merr asnje caktim");
        verifikoPasNgjarjes(prish, flota.stream().filter(a -> a.id() != 1).toList());

        Main.RezultatIntegrimi prodhim = Main.ekzekuto(DATA, 7, 2, 100, "prodhim:2:enerGJi:40");
        kontrollo(prodhim.grafPasNgjarjes().gjejResurs(2, "ENERGJI").prodhimiDitor() == 40
                && prodhim.grafFillestar().gjejResurs(2, "ENERGJI").prodhimiDitor() != 40,
                "Prodhimi ndryshon vetem ne gjendjen e re");
        kontrollo(prodhim.raportNgjarjeje().cacheInvaliduar() == 0,
                "Ndryshimi i prodhimit nuk invalidon rruget");
        verifikoPasNgjarjes(prodhim, flota);

        RezultatRruge dijkstra = Dijkstra.gjejRrugen(demo.grafPasNgjarjes(),
                demo.rrugaFillestare().planetet().get(0),
                demo.rrugaFillestare().planetet().get(demo.rrugaFillestare().planetet().size() - 1),
                algoritme.KostoRruges.Profili.FURNIZIM);
        kontrollo(dijkstra.equals(demo.rrugaPasNgjarjes()) ||
                (dijkstra.idRrugeve().equals(demo.rrugaPasNgjarjes().idRrugeve())
                        && Double.compare(dijkstra.kosto(), demo.rrugaPasNgjarjes().kosto()) == 0),
                "Dijkstra me cache pas ngjarjes jep te njejten rruge dhe kosto");

        refuzo(() -> Main.ekzekuto(DATA, 0, 2, 100, "pa"), "Horizonti zero refuzohet");
        refuzo(() -> Main.ekzekuto(DATA, 7, -1, 100, "pa"), "Rezerva negative refuzohet");
        refuzo(() -> Main.ekzekuto(DATA, 7, 2, -5, "pa"), "Buxheti negativ refuzohet");
        refuzo(() -> Main.ekzekuto(DATA, 7, 2, 100, "prish:jo-numer"),
                "Parametri i ngjarjes i pavlefshem refuzohet");
        refuzo(() -> Main.ekzekuto(DATA, 7, 2, 100, "e-panjoHur"),
                "Tipi i ngjarjes i panjohur refuzohet");
        refuzo(() -> Main.ekzekuto(DATA, 7, 2, 100, "blloko:999999"),
                "Rruga qe nuk ekziston refuzohet");
        refuzo(() -> Main.ekzekuto(DATA, 7, 2, 10_000_000, "pa"),
                "Tabela Knapsack me buxhet shume te madh refuzohet");

        System.out.println("TE GJITHA TESTET E INTEGRIMIT FINAL KALUAN: " + teste + "/" + teste);
    }
}
