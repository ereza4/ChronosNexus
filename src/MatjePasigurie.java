import algoritme.NdikimPasigurie;
import algoritme.PasiguriMisioneve;
import algoritme.SimulimEkzekutimi.RezultatEkzekutimi;
import algoritme.SimulimEkzekutimi;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/**
 * Eksperiment shume-seed per pasigurine e nje PLANI STATIK misioni.
 * Cdo perseritje nis nga i njejti graf dhe e njejta flote; nuk ka
 * ndryshim te gjendjes midis skenareve ose ri-planifikim kronologjik.
 */
public final class MatjePasigurie {
    private MatjePasigurie() { }
    private static final String KOKA_PROVAVE = "dataset,ore,seed,vonesaMaksOre,misioneCaktuara,"
            + "deshtimeKampionuara,vonesaMesatareKampionuarOre,perfunduara,deshtuara,"
            + "shtyra,neUdhetim,dorezuara,humbura,karburant,kosto";
    private static final String KOKA_PERMBLEDHJES = "dataset,ore,perseritje,seedFillestar,"
            + "vonesaMaksOre,misioneCaktuara,bazeDeterministeDorezuara,"
            + "dorezuaraMes,dorezuaraSD,dorezuaraCI95Poshte,dorezuaraCI95Siper,"
            + "dorezuaraMin,dorezuaraP05,dorezuaraP50,dorezuaraP95,dorezuaraMax,"
            + "deltaDorezuaraVsZeroMes,deltaCI95Poshte,deltaCI95Siper,"
            + "humburaMes,perfunduaraMes,deshtuaraMes,shtyraMes,neUdhetimMes,"
            + "deshtimeKampionuaraMes,vonesaKampionuarMesOre";

    record Parametra(Path dosja, double ore, int perseritje, long seedFillestar,
            List<Double> vonesatMaksOre, Path csvProva, Path csvPermbledhje) {
        Parametra {
            if (dosja == null || !Files.isDirectory(dosja))
                throw new IllegalArgumentException("Dosja e dataset-it mungon");
            if (!Double.isFinite(ore) || ore < 0)
                throw new IllegalArgumentException("Horizonti kohor i pavlefshem");
            if (perseritje < 2 || perseritje > 10000)
                throw new IllegalArgumentException("Perseritjet duhet te jene 2..10000");
            try { Math.addExact(seedFillestar, perseritje - 1L); }
            catch (ArithmeticException ex) { throw new IllegalArgumentException("Intervali i seed tejkalon long"); }
            vonesatMaksOre = List.copyOf(Objects.requireNonNull(vonesatMaksOre));
            if (vonesatMaksOre.isEmpty())
                throw new IllegalArgumentException("Duhet te kete te pakten nje skenar vonese");
            Set<Double> unike = new HashSet<>();
            for (double vonesa : vonesatMaksOre) {
                if (!Double.isFinite(vonesa) || vonesa < 0 || !unike.add(vonesa))
                    throw new IllegalArgumentException("Vonesa maksimale e pavlefshme ose e perseritur");
            }
            if (csvProva == null || csvPermbledhje == null
                    || csvProva.toAbsolutePath().normalize().equals(csvPermbledhje.toAbsolutePath().normalize()))
                throw new IllegalArgumentException("Kerkohen dy CSV te ndryshme");
        }

        static Parametra ngaArgumentet(String[] args) {
            if (args.length != 7)
                throw new IllegalArgumentException("Perdor: MatjePasigurie <dosja> <ore> "
                        + "<perseritje> <seedFillestar> <vonesatMaksOre:p.sh.0,4,8> "
                        + "<csvProva> <csvPermbledhje>");
            String[] pjeset = args[4].split(",", -1);
            List<Double> vonesat = new ArrayList<>();
            for (String pjese : pjeset) vonesat.add(Double.parseDouble(pjese));
            return new Parametra(Path.of(args[0]), Double.parseDouble(args[1]),
                    Integer.parseInt(args[2]), Long.parseLong(args[3]),
                    vonesat, Path.of(args[5]), Path.of(args[6]));
        }
    }

    record Prove(long seed, double vonesaMaks, int caktuara,
            long deshtimeKampionuara, double vonesaMesatareKampionuar,
            long perfunduara, long deshtuara, long shtyra, long neUdhetim,
            long dorezuara, long humbura, double karburant, double kosto) { }

    record Statistika(double mesatare, double devijimiStandard, double ci95Poshte,
            double ci95Siper, double minimum, double p05, double p50, double p95, double maksimum) { }

    record Permbledhje(double vonesaMaks, Statistika dorezuara, Statistika diferencaMeZero,
            double humburaMes, double perfunduaraMes, double deshtuaraMes,
            double shtyraMes, double neUdhetimMes,
            double deshtimeKampionuaraMes, double vonesaMesatareKampionuar) { }

    record Rezultat(long bazaDeterministeDorezuara, int misioneCaktuara,
            List<Prove> prova, List<Permbledhje> permbledhje) {
        Rezultat {
            prova = List.copyOf(prova);
            permbledhje = List.copyOf(permbledhje);
        }
    }

    /**
     * IC 95% = mesatarja +/- 1.96 * s / sqrt(n), afrimi normal;
     * raportohet vetem me >=30 perseritje, nuk eshte kufi garantues.
     */
    static Statistika statistika(double[] vlerat) {
        Objects.requireNonNull(vlerat, "Vlerat mungojne");
        if (vlerat.length < 2) throw new IllegalArgumentException("Duhen te pakten 2 matje");
        for (double v : vlerat)
            if (!Double.isFinite(v)) throw new IllegalArgumentException("Matje jofinite");
        double[] renditur = vlerat.clone();
        Arrays.sort(renditur);
        double shuma = 0;
        for (double v : vlerat) shuma += v;
        double mes = shuma / vlerat.length;
        double varianca = 0;
        for (double v : vlerat) varianca += (v - mes) * (v - mes);
        double sd = Math.sqrt(varianca / (vlerat.length - 1));
        if (!Double.isFinite(mes) || !Double.isFinite(sd))
            throw new IllegalArgumentException("Tejkalim numerik ne statistika");
        double delta = vlerat.length >= 30 ? 1.96 * sd / Math.sqrt(vlerat.length) : Double.NaN;
        int n = renditur.length;
        double median = n % 2 == 0
                ? renditur[n/2 - 1]/2 + renditur[n/2]/2 : renditur[n/2];
        double p95 = renditur[(int)Math.ceil(0.95 * n) - 1];
        double p05 = renditur[(int)Math.ceil(0.05 * n) - 1];
        return new Statistika(mes, sd, mes - delta, mes + delta,
                renditur[0], p05, median, p95, renditur[n - 1]);
    }

    static Rezultat llogarit(PergatitjeDemonstrimi.TeDhena teDhenat, Parametra p) {
        Objects.requireNonNull(teDhenat, "Plani mungon");
        Objects.requireNonNull(p, "Parametrat mungojne");
        var plani = teDhenat.plani();
        int caktuara = plani.caktimet().size();
        long baze = SimulimEkzekutimi.ekzekuto(
                teDhenat.graf(), teDhenat.anijet(), plani, p.ore()).njesiDorezuara();
        List<Prove> prova = new ArrayList<>();
        List<Permbledhje> permbledhjet = new ArrayList<>();
        double[] dorezuaraZero = null;
        // Krahasimi i ciftuar perdor te njejtin seed ne secilin skenar.
        // Vonesa 0 mund te jete ne cilindo pozicion te listes.
        if (p.vonesatMaksOre().contains(0.0)) {
            dorezuaraZero = new double[p.perseritje()];
            for (int i = 0; i < p.perseritje(); i++) {
                var nd = PasiguriMisioneve.gjenero(plani.caktimet(), p.seedFillestar() + i, 0);
                dorezuaraZero[i] = SimulimEkzekutimi.ekzekuto(
                        teDhenat.graf(), teDhenat.anijet(), plani, p.ore(), nd).njesiDorezuara();
            }
        }
        for (double vonesa : p.vonesatMaksOre()) {
            List<Prove> grupi = new ArrayList<>();
            for (int i = 0; i < p.perseritje(); i++) {
                long seed = p.seedFillestar() + i; // intervali kontrollohet ne Parametra
                Map<Integer, NdikimPasigurie> ndikimet = PasiguriMisioneve.gjenero(
                        plani.caktimet(), seed, vonesa);
                long kampionDeshtimi = ndikimet.values().stream()
                        .filter(NdikimPasigurie::deshton).count();
                double kampionVonesa = ndikimet.values().stream()
                        .mapToDouble(NdikimPasigurie::vonesaOre).average().orElse(0);
                RezultatEkzekutimi ek = SimulimEkzekutimi.ekzekuto(
                        teDhenat.graf(), teDhenat.anijet(), plani, p.ore(), ndikimet);
                Prove r = new Prove(seed, vonesa, caktuara, kampionDeshtimi,
                        kampionVonesa, ek.numero("PERFUNDUAR"), ek.numero("DESHTUAR"),
                        ek.numero("SHTYRE"), ek.numero("NE_UDHETIM"), ek.njesiDorezuara(),
                        ek.njesiHumbura(), ek.karburantPerdorur(), ek.kostoOperative());
                if (r.dorezuara() < 0 || r.humbura() < 0
                        || r.dorezuara() + r.humbura() > plani.sasiaCaktuar())
                    throw new IllegalStateException("Shkelje e konservimit te ngarkeses");
                grupi.add(r);
                prova.add(r);
            }
            double[] dorezuar = grupi.stream().mapToDouble(Prove::dorezuara).toArray();
            Statistika dorezuara = statistika(dorezuar);
            Statistika diferenca = null;
            if (dorezuaraZero != null) {
                double[] d = new double[dorezuar.length];
                for (int i = 0; i < d.length; i++) d[i] = dorezuar[i] - dorezuaraZero[i];
                diferenca = statistika(d);
            }
            permbledhjet.add(new Permbledhje(vonesa, dorezuara, diferenca,
                    grupi.stream().mapToDouble(Prove::humbura).average().orElseThrow(),
                    grupi.stream().mapToDouble(Prove::perfunduara).average().orElseThrow(),
                    grupi.stream().mapToDouble(Prove::deshtuara).average().orElseThrow(),
                    grupi.stream().mapToDouble(Prove::shtyra).average().orElseThrow(),
                    grupi.stream().mapToDouble(Prove::neUdhetim).average().orElseThrow(),
                    grupi.stream().mapToDouble(Prove::deshtimeKampionuara).average().orElseThrow(),
                    grupi.stream().mapToDouble(Prove::vonesaMesatareKampionuar).average().orElseThrow()));
        }
        return new Rezultat(baze, caktuara, prova, permbledhjet);
    }

    private static String num(double d) {
        return Double.isNaN(d) ? "" : String.format(Locale.US, "%.6f", d);
    }

    private static void shtoCSV(Path csv, String koka, String rreshta) throws IOException {
        Path abs = csv.toAbsolutePath();
        if (abs.getParent() != null) Files.createDirectories(abs.getParent());
        if (Files.exists(abs) && Files.size(abs) > 0) {
            String kokaEkzistuese;
            try (var reader = Files.newBufferedReader(abs, StandardCharsets.UTF_8)) {
                kokaEkzistuese = reader.readLine();
            }
            if (!koka.equals(kokaEkzistuese))
                throw new IOException("Koka e CSV-se nuk perputhet: " + csv);
        } else {
            Files.writeString(abs, koka + System.lineSeparator(), StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        }
        Files.writeString(abs, rreshta, StandardCharsets.UTF_8,
                StandardOpenOption.CREATE, StandardOpenOption.APPEND);
    }

    static void shkruaj(Parametra p, Rezultat r) throws IOException {
        String dataset = p.dosja().getFileName().toString();
        StringBuilder detaje = new StringBuilder();
        for (Prove e : r.prova()) {
            detaje.append(String.join(",", dataset, num(p.ore()), Long.toString(e.seed()),
                    num(e.vonesaMaks()), Integer.toString(e.caktuara()),
                    Long.toString(e.deshtimeKampionuara()), num(e.vonesaMesatareKampionuar()),
                    Long.toString(e.perfunduara()), Long.toString(e.deshtuara()),
                    Long.toString(e.shtyra()), Long.toString(e.neUdhetim()),
                    Long.toString(e.dorezuara()), Long.toString(e.humbura()),
                    num(e.karburant()), num(e.kosto()))).append(System.lineSeparator());
        }
        StringBuilder permbledhje = new StringBuilder();
        for (Permbledhje e : r.permbledhje()) {
            Statistika s = e.dorezuara();
            permbledhje.append(String.join(",", dataset, num(p.ore()),
                    Integer.toString(p.perseritje()), Long.toString(p.seedFillestar()),
                    num(e.vonesaMaks()), Integer.toString(r.misioneCaktuara()),
                    Long.toString(r.bazaDeterministeDorezuara()),
                    num(s.mesatare()), num(s.devijimiStandard()), num(s.ci95Poshte()),
                    num(s.ci95Siper()), num(s.minimum()), num(s.p05()), num(s.p50()),
                    num(s.p95()), num(s.maksimum()),
                    e.diferencaMeZero() == null ? "" : num(e.diferencaMeZero().mesatare()),
                    e.diferencaMeZero() == null ? "" : num(e.diferencaMeZero().ci95Poshte()),
                    e.diferencaMeZero() == null ? "" : num(e.diferencaMeZero().ci95Siper()),
                    num(e.humburaMes()),
                    num(e.perfunduaraMes()), num(e.deshtuaraMes()),
                    num(e.shtyraMes()), num(e.neUdhetimMes()),
                    num(e.deshtimeKampionuaraMes()), num(e.vonesaMesatareKampionuar())))
                    .append(System.lineSeparator());
        }
        // Verifiko te dy kokat para se te ndryshohet ndonje prej skedareve.
        perputhjeKoke(p.csvProva(), KOKA_PROVAVE);
        perputhjeKoke(p.csvPermbledhje(), KOKA_PERMBLEDHJES);
        shtoCSV(p.csvProva(), KOKA_PROVAVE, detaje.toString());
        shtoCSV(p.csvPermbledhje(), KOKA_PERMBLEDHJES, permbledhje.toString());
    }

    private static void perputhjeKoke(Path csv, String koka) throws IOException {
        if (Files.exists(csv) && Files.size(csv) > 0) {
            try (var reader = Files.newBufferedReader(csv, StandardCharsets.UTF_8)) {
                if (!koka.equals(reader.readLine()))
                    throw new IOException("Koka e CSV-se nuk perputhet: " + csv);
            }
        }
    }

    public static void main(String[] args) {
        try {
            Parametra p = Parametra.ngaArgumentet(args);
            var teDhenat = PergatitjeDemonstrimi.lexoDhePlanifiko(p.dosja());
            Rezultat r = llogarit(teDhenat, p);
            shkruaj(p, r);
            System.out.printf(Locale.US,
                    "Dataset=%s Ore=%.2f Caktuara=%d Perseritje=%d BazeDeterministeDorezuara=%d%n",
                    p.dosja().getFileName(), p.ore(), r.misioneCaktuara(),
                    p.perseritje(), r.bazaDeterministeDorezuara());
            for (Permbledhje e : r.permbledhje()) {
                Statistika s = e.dorezuara();
                System.out.printf(Locale.US,
                        "VonesaMaks=%.2f DorezuaraMes=%.2f SD=%.2f IC95=%s "
                        + "P05=%.1f P50=%.1f P95=%.1f DeltaVsZero=%s "
                        + "HumburaMes=%.2f DeshtuaraMes=%.2f%n",
                        e.vonesaMaks(), s.mesatare(), s.devijimiStandard(),
                        Double.isNaN(s.ci95Poshte()) ? "N/A(n<30)"
                                : String.format(Locale.US, "[%.2f,%.2f]", s.ci95Poshte(), s.ci95Siper()),
                        s.p05(), s.p50(), s.p95(),
                        e.diferencaMeZero() == null ? "N/A"
                                : String.format(Locale.US, "%.2f [%.2f,%.2f]",
                                        e.diferencaMeZero().mesatare(),
                                        e.diferencaMeZero().ci95Poshte(),
                                        e.diferencaMeZero().ci95Siper()),
                        e.humburaMes(), e.deshtuaraMes());
            }
            System.out.println("CSV: " + p.csvProva() + " | " + p.csvPermbledhje());
            System.out.println("KUFIZIM: Monte Carlo mbi plan STATIK; IC95 aproksim normal per mesataren "
                    + "e njesive te dorezuara (n>=30); seed-et nuk kalibrojne probabilitetet e modelit. "
                    + "Pa ri-planifikim kronologjik dhe pa score faktik te integruar.");
        } catch (Exception ex) {
            System.err.println("GABIM MATJE PASIGURIE: " + ex.getMessage());
            System.exit(1);
        }
    }
}
