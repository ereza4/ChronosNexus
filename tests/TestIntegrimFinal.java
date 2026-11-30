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

    private record DaljeCLI(int kodi, String tekst) {}

    private static DaljeCLI cli(Path dosja, String... argumentet) throws Exception {
        String javaExe = Path.of(System.getProperty("java.home"), "bin", "java").toString();
        var cmd = new java.util.ArrayList<String>();
        cmd.add(javaExe); cmd.add("-cp");
        cmd.add(Path.of("out").toAbsolutePath().toString());
        cmd.add("Main"); cmd.addAll(List.of(argumentet));
        Path log = dosja.resolve("cli.log");
        Process proces = new ProcessBuilder(cmd).directory(dosja.toFile())
                .redirectErrorStream(true).redirectOutput(log.toFile()).start();
        if (!proces.waitFor(30, java.util.concurrent.TimeUnit.SECONDS)) {
            proces.destroyForcibly(); proces.waitFor();
            throw new AssertionError("CLI nuk perfundoi ne kohe");
        }
        return new DaljeCLI(proces.exitValue(), java.nio.file.Files.readString(log));
    }

    private static void testCLI() throws Exception {
        Path dosja = java.nio.file.Files.createTempDirectory("chronos-cli-");
        String data = DATA.toAbsolutePath().toString();
        try {
            DaljeCLI ndihme = cli(dosja, "--help");
            kontrollo(ndihme.kodi() == 0 && ndihme.tekst().contains("simulim")
                    && ndihme.tekst().contains("eksperimente"), "Main: ndihma e unifikuar");
            DaljeCLI gabim = cli(dosja, "komande-e-panjohur");
            kontrollo(gabim.kodi() != 0 && gabim.tekst().contains("Komande ose dosje e panjohur"),
                    "Main: komanda e panjohur refuzohet");
            DaljeCLI graf = cli(dosja, "graf", data);
            kontrollo(graf.kodi() == 0 && graf.tekst().contains("Planete: 5"), "Main graf: dataset-i lexohet");
            DaljeCLI rruge = cli(dosja, "rruge", "1", "5", "FURNIZIM", data);
            kontrollo(rruge.kodi() == 0 && rruge.tekst().contains("1 -> 3 -> 5"), "Main rruge: rruga e sakte");
            DaljeCLI sim = cli(dosja, "simulim", data, "24", "100", "--csv", "sim.csv");
            kontrollo(sim.kodi() == 0 && sim.tekst().contains("Dorezuar=347")
                    && java.nio.file.Files.isRegularFile(dosja.resolve("sim.csv")), "Main simulim: rezultat dhe CSV");
            var simCSV = java.nio.file.Files.readAllLines(dosja.resolve("sim.csv"));
            String[] koka = simCSV.get(0).split(",", -1), vlerat = simCSV.get(1).split(",", -1);
            kontrollo(koka.length == 70 && vlerat.length == koka.length && koka[28].equals("planifikimeAnijesh")
                    && Long.parseLong(vlerat[35]) == 606 && Long.parseLong(vlerat[36]) == 707,
                    "Main simulim: CSV ruan kolonat e vjetra dhe statistikat DP/anije");
            var metrika = new java.util.HashMap<String, String>();
            for (int i = 0; i < koka.length; i++) metrika.put(koka[i], vlerat[i]);
            kontrollo(Double.parseDouble(metrika.get("distanceTotalVleresuar")) >= Double.parseDouble(metrika.get("distanceNgarkuarPerf")), "CSV: distanca e vleresuar perfshin distancen e perfunduar");
            kontrollo(Long.parseLong(metrika.get("nyjeDijkstraTotal")) == Long.parseLong(metrika.get("nyjeDijkstraResurse")) + Long.parseLong(metrika.get("nyjeDijkstraJashtme")) + Long.parseLong(metrika.get("nyjeDijkstraBosh")), "CSV: nyjet totale pa dyfishim");
            kontrollo(Double.parseDouble(metrika.get("heapPikMiB")) > 0 && Long.parseLong(metrika.get("koheTotaleNs")) >= Long.parseLong(metrika.get("koheNs")), "CSV: kohe totale dhe heap i kampionuar");
            kontrollo(Long.parseLong(metrika.get("misionePerfunduara")) == 5 && Long.parseLong(metrika.get("misioneDeshtuara")) == 1 && Long.parseLong(metrika.get("mungesaReale")) == 0, "CSV: metrikat faktike");
            kontrollo(metrika.get("mbijetesaModel").isEmpty(), "CSV pa model demografik nuk shpik mbijetese");
            kontrollo(Long.parseLong(metrika.get("mbetjeTotal")) == Long.parseLong(metrika.get("humbur")) + Long.parseLong(metrika.get("mbetje")), "CSV: humbjet dhe mbetjet totale");
            DaljeCLI zg = cli(dosja, "simulim", data, "168", "100", "pasiguri", "2026", "4", "ripozicionim", "--civilizim", "0.1", "--csv", "zg.csv");
            var csvZg = java.nio.file.Files.readAllLines(dosja.resolve("zg.csv"));
            String[] kZg = csvZg.get(0).split(",", -1), vZg = csvZg.get(1).split(",", -1);
            var mZg = new java.util.HashMap<String,String>();
            for (int i=0; i<kZg.length; i++) mZg.put(kZg[i],vZg[i]);
            kontrollo(zg.kodi() == 0 && kZg.length == 83 && vZg.length == kZg.length && Double.parseDouble(mZg.get("mbijetesaModel")) > 0 && mZg.get("mbijetesaModel").equals(mZg.get("mbijetesa")) && mZg.get("civilizationScoreRaportuar").equals(mZg.get("civilizationScoreZgjeruar")), "CSV zgjeruar raporton mbijetesen dhe score-in e modelit");
            DaljeCLI hb = cli(dosja, "hibrid", data, "baseline", "7", "2", "1", "2", "hb.csv");
            DaljeCLI hh = cli(dosja, "hibrid", data, "hybrid", "7", "2", "0", "1", "hh.csv");
            DaljeCLI ha = cli(dosja, "hibrid", data, "adaptive", "7", "2", "0", "1", "ha.csv");
            kontrollo(hb.kodi()==0 && hh.kodi()==0 && ha.kodi()==0, "CLI hibrid: tre variantet funksionojne");
            var hbCsv = java.nio.file.Files.readAllLines(dosja.resolve("hb.csv"));
            kontrollo(hbCsv.size()==3 && hbCsv.stream().allMatch(x -> x.split(",",-1).length==19)
                    && hbCsv.get(1).contains(",baseline,1,") && hbCsv.get(2).contains(",baseline,2,"), "CSV hibrid: vetem perseritjet e matura");
            var hhCsv = java.nio.file.Files.readAllLines(dosja.resolve("hh.csv"));
            var haCsv = java.nio.file.Files.readAllLines(dosja.resolve("ha.csv"));
            kontrollo(hhCsv.get(1).split(",",-1)[16].equals("575") && haCsv.get(1).split(",",-1)[16].equals("575")
                    && hhCsv.get(1).split(",",-1)[10].equals("5"), "CSV hibrid: plan dhe numerues te sakte");
            kontrollo(cli(dosja,"hibrid",data,"hybrid","7","2","0","1","hh.csv").kodi()!=0
                    && java.nio.file.Files.readAllLines(dosja.resolve("hh.csv")).equals(hhCsv), "CSV hibrid: nuk mbishkruhen matjet");
            kontrollo(cli(dosja,"hibrid",data,"gabim","7","2","0","1","gabim.csv").kodi()!=0
                    && java.nio.file.Files.notExists(dosja.resolve("gabim.csv")), "CLI hibrid: varianti i pavlefshem refuzohet pa CSV");
            DaljeCLI dk = cli(dosja, "eksperimente", "knapsack", data, "100", "1", "1", "2026");
            DaljeCLI dm = cli(dosja, "eksperimente", "integrim", data, "1", "1", "1", "2026");
            var statistika = java.nio.file.Files.readAllLines(dosja.resolve("rezultate/statistika_kerkimi.csv"));
            kontrollo(dk.kodi() == 0 && dm.kodi() == 0 && statistika.size() == 5
                    && statistika.stream().allMatch(x -> x.split(",", -1).length == 14),
                    "Eksperimentet: CSV i statistikave, vetem perseritjet e matura");
            kontrollo(statistika.stream().anyMatch(x -> x.startsWith("test5,knapsack,dp,1,2026,606,707,5656,"))
                    && statistika.stream().anyMatch(x -> x.startsWith("test5,misione,prioritet,1,2026,,,,63,17,8,9,46,")),
                    "Eksperimentet: statistikat perputhen me rastin e njohur");
            DaljeCLI mem = cli(dosja, "matje-memorie", data, "6", "2026", "mem.csv");
            var memCSV = java.nio.file.Files.readAllLines(dosja.resolve("mem.csv"));
            kontrollo(mem.kodi() == 0 && memCSV.size() == 2 && memCSV.get(0).contains("pikuShembulluarByte")
                    && memCSV.get(1).startsWith("test5,2026,5,8,6,8,4,"), "Matja e memories: cache korrekt dhe CSV kompatibel");
            DaljeCLI integ = cli(dosja, "integrim", data, "7", "2", "100", "pa");
            kontrollo(integ.kodi() == 0 && java.nio.file.Files.isRegularFile(dosja.resolve("rezultate/integrim_final.csv")),
                    "Main integrim: raporti ruhet");
            byte[] raport = java.nio.file.Files.readAllBytes(dosja.resolve("rezultate/integrim_final.csv"));
            DaljeCLI legacy = cli(dosja, data, "7", "2", "100", "pa");
            kontrollo(legacy.kodi() == 0 && java.util.Arrays.equals(raport,
                    java.nio.file.Files.readAllBytes(dosja.resolve("rezultate/integrim_final.csv"))),
                    "Main: sintaksa e meparshme ruan raportin");
        } finally {
            try (var skedaret = java.nio.file.Files.walk(dosja)) {
                for (Path p : skedaret.sorted(java.util.Comparator.reverseOrder()).toList())
                    java.nio.file.Files.deleteIfExists(p);
            }
        }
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

        testCLI();
        System.out.println("TE GJITHA TESTET E INTEGRIMIT FINAL KALUAN: " + teste + "/" + teste);
    }
}
