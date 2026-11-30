import algoritme.CacheRrugesh;
import algoritme.Knapsack;
import algoritme.KostoRruges;
import algoritme.SimulimEkzekutimi;
import algoritme.VleresimCivilizimi;
import graf.Dijkstra.RezultatRruge;
import graf.Dijkstra;
import graf.Graf;
import graf.LexuesCSV;
import java.io.BufferedWriter;
import java.io.IOException;
import java.lang.management.ManagementFactory;
import java.lang.management.MemoryMXBean;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Matje e izoluar e shkallezueshmerise. JVM e vecante per cdo prove,
 * me -Xmx dhe timeout te DETYRUESHEM nga procesi prind.
 * Koha totale perfshin nisjen e JVM-se dhe leximin e CSV te grafit;
 * koha pas leximit te grafit perfshin edhe leximin e te dhenave te tjera
 * ne variantin integruar. Piku eshte heap i kampionuar, jo RSS.
 */
public final class MatjeShkallezueshmerie {
    private static final String TITULLI = "dataset,varianti,seed,kufiriSekonda,kufiriHeapMiB,"
            + "oreSimulimi,buxheti,kerkesaRrugesh,planetet,rruget,resurset,anijet,"
            + "kerkesatMisioneve,status,kohaTotaleSekonda,kohaPasLeximitGrafitSekonda,"
            + "heapPikMiB,kerkimeDijkstra,nyjeEksploruara,misionePerfunduara,"
            + "misioneDeshtuara,njesiDorezuara,riplanifikime,scoreFaktik,shenim";
    private MatjeShkallezueshmerie() { }

    /** Buxhetet e secilit proces te pavarur; nuk e ngaterron prove-rruge me simulimin. */
    record Parametra(String varianti, Path dosja, int kufiriSekonda, int heapMiB,
            double ore, int buxheti, int kerkesaRrugesh, long seed, Path dalje) {
        Parametra {
            if (!"rruge".equals(varianti) && !"integruar".equals(varianti)
                    && !"integruar_grupuar".equals(varianti))
                throw new IllegalArgumentException("Varianti duhet rruge, integruar ose integruar_grupuar");
            if (!Files.isDirectory(dosja)) throw new IllegalArgumentException("Dosja e te dhenave mungon");
            if (kufiriSekonda < 1 || kufiriSekonda > 3600)
                throw new IllegalArgumentException("Kufiri kohor duhet 1..3600 sekonda");
            if (heapMiB < 128 || heapMiB > 32768)
                throw new IllegalArgumentException("Kufiri heap duhet 128..32768 MiB");
            if (!Double.isFinite(ore) || ore < 0 || ore > 24 * 365)
                throw new IllegalArgumentException("Ore simulimi jashte intervalit");
            if (buxheti < 0 || buxheti > 100000)
                throw new IllegalArgumentException("Buxhet i pavlefshem");
            if (kerkesaRrugesh < 1 || kerkesaRrugesh > 100000)
                throw new IllegalArgumentException("Kerkesa rruge jashte intervalit");
            if (dalje == null) throw new IllegalArgumentException("CSV mungon");
        }
        static Parametra ngaArgumentet(String[] a, int indeks) {
            if (a.length - indeks != 9)
                throw new IllegalArgumentException("Perdor: MatjeShkallezueshmerie "
                    + "<rruge|integruar|integruar_grupuar> <dosja> <kufiriSekonda> <heapMiB> "
                    + "<ore> <buxheti> <kerkesaRrugesh> <seed> <CSVdalje>");
            return new Parametra(a[indeks], Path.of(a[indeks+1]),
                    Integer.parseInt(a[indeks+2]), Integer.parseInt(a[indeks+3]),
                    Double.parseDouble(a[indeks+4]), Integer.parseInt(a[indeks+5]),
                    Integer.parseInt(a[indeks+6]), Long.parseLong(a[indeks+7]), Path.of(a[indeks+8]));
        }
    }

    record Matje(String status, int planetet, int rruget, int resurset,
            int anijet, int misionet, double kohaTotale, double kohaPune,
            double heapPik, long dijkstra, long nyje, long perfunduara,
            long deshtuara, long dorezuara, int riplanifikime, double score,
            String shenim) { }

    public static void main(String[] args) {
        try {
            if (args.length > 0 && "__worker".equals(args[0])) {
                punetori(Parametra.ngaArgumentet(args, 1));
            } else {
                Parametra p = Parametra.ngaArgumentet(args, 0);
                Matje m = mat(p);
                System.out.printf(Locale.US,
                        "%s %s: %s | kohaTotale=%.3f s | kohaPasLeximitGrafit=%s | heapPik=%s MiB%n",
                        p.dosja().getFileName(), p.varianti(), m.status(), m.kohaTotale(),
                        Double.isNaN(m.kohaPune()) ? "N/A" : String.format(Locale.US, "%.3f s", m.kohaPune()),
                        Double.isNaN(m.heapPik()) ? "N/A" : String.format(Locale.US, "%.2f", m.heapPik()));
                System.out.println("CSV: " + p.dalje());
                // TIMEOUT/OOM perbejne rezultate eksperimentale te vlefshme, por jo suksese.
                if (!"OK".equals(m.status())) {
                    System.out.println("Shenim: " + m.shenim());
                    System.exit(2);
                }
            }
        } catch (Exception ex) {
            System.err.println("GABIM MATJE SHKALLEZUESHMERIE: " + ex.getMessage());
            System.exit(1);
        }
    }

    static Matje mat(Parametra p) throws IOException, InterruptedException {
        Path javaExe = Path.of(System.getProperty("java.home"), "bin",
                System.getProperty("os.name").toLowerCase(Locale.ROOT).contains("win") ? "java.exe" : "java");
        List<String> cmd = new ArrayList<>();
        cmd.add(javaExe.toString());
        cmd.add("-Xmx" + p.heapMiB() + "m");
        cmd.add("-cp");
        cmd.add(System.getProperty("java.class.path"));
        cmd.add(MatjeShkallezueshmerie.class.getName());
        cmd.add("__worker");
        cmd.add(p.varianti());
        cmd.add(p.dosja().toAbsolutePath().toString());
        cmd.add(Integer.toString(p.kufiriSekonda()));
        cmd.add(Integer.toString(p.heapMiB()));
        cmd.add(Double.toString(p.ore()));
        cmd.add(Integer.toString(p.buxheti()));
        cmd.add(Integer.toString(p.kerkesaRrugesh()));
        cmd.add(Long.toString(p.seed()));
        cmd.add(p.dalje().toAbsolutePath().toString());
        Path log = Files.createTempFile("chronos-matje-", ".log");
        long nisja = System.nanoTime();
        int kod = -1;
        boolean afatiUShkel = false;
        String[] ngarkimi = null, punimi = null;
        String shenim = "";
        try {
            Process proces = new ProcessBuilder(cmd).redirectErrorStream(true)
                    .redirectOutput(log.toFile()).start();
            try {
                if (!proces.waitFor(p.kufiriSekonda(), TimeUnit.SECONDS)) {
                    afatiUShkel = true;
                    proces.destroyForcibly();
                    proces.waitFor();
                } else kod = proces.exitValue();
            } catch (InterruptedException ex) {
                proces.destroyForcibly();
                proces.waitFor();
                Thread.currentThread().interrupt();
                throw ex;
            }
            for (String rresht : Files.readAllLines(log, StandardCharsets.UTF_8)) {
                if (rresht.startsWith("NGARKUAR|")) ngarkimi = rresht.split("\\|", -1);
                if (rresht.startsWith("METRIKA|")) punimi = rresht.split("\\|", -1);
                if (rresht.startsWith("GABIM|")) shenim = rresht.substring(6);
                if (rresht.contains("OutOfMemoryError")) shenim = "OutOfMemoryError";
            }
        } finally {
            Files.deleteIfExists(log);
        }
        double totale = (System.nanoTime() - nisja) / 1e9;
        String status = afatiUShkel ? "TIMEOUT" : kod == 0 && punimi != null ? "OK"
                : shenim.contains("OutOfMemoryError") ? "MEMORY_LIMIT" : "ERROR";
        int[] nr = new int[5];
        if (ngarkimi != null && ngarkimi.length == 6) {
            for (int i = 0; i < 5; i++) nr[i] = Integer.parseInt(ngarkimi[i+1]);
        }
        double koha = Double.NaN, heap = Double.NaN, score = Double.NaN;
        long dj = -1, nyje = -1, perf = -1, desh = -1, der = -1;
        int rip = -1;
        if ("OK".equals(status)) {
            if (punimi.length != 10) throw new IOException("Format i gabuar i metrikave");
            koha = Double.parseDouble(punimi[1]); heap = Double.parseDouble(punimi[2]);
            dj = Long.parseLong(punimi[3]); nyje = Long.parseLong(punimi[4]);
            perf = Long.parseLong(punimi[5]); desh = Long.parseLong(punimi[6]);
            der = Long.parseLong(punimi[7]); rip = Integer.parseInt(punimi[8]);
            score = Double.parseDouble(punimi[9]);
        } else if (shenim.isBlank()) shenim = "TIMEOUT".equals(status)
                ? "U tejkalua kufiri kohor; procesi u ndal" : "Procesi perfundoi pa metrika (kod " + kod + ")";
        if ("integruar_grupuar".equals(p.varianti())) {
            shenim = shenim.isBlank() ? "Grupim mberritjesh: interval 1 ore"
                    : "Grupim mberritjesh: interval 1 ore; " + shenim;
        }
        Matje m = new Matje(status, nr[0], nr[1], nr[2], nr[3], nr[4],
                totale, koha, heap, dj, nyje, perf, desh, der, rip, score, shenim);
        shkruajCSV(p, m);
        return m;
    }

    private static void shkruajCSV(Parametra p, Matje m) throws IOException {
        Path abs = p.dalje().toAbsolutePath();
        if (abs.getParent() != null) Files.createDirectories(abs.getParent());
        boolean kryetitull = !Files.exists(abs) || Files.size(abs) == 0;
        List<String> v = List.of(p.dosja().getFileName().toString(), p.varianti(),
                Long.toString(p.seed()), Integer.toString(p.kufiriSekonda()), Integer.toString(p.heapMiB()),
                Double.toString(p.ore()), Integer.toString(p.buxheti()), Integer.toString(p.kerkesaRrugesh()),
                Integer.toString(m.planetet()), Integer.toString(m.rruget()), Integer.toString(m.resurset()),
                Integer.toString(m.anijet()), Integer.toString(m.misionet()), m.status(),
                String.format(Locale.US,"%.6f",m.kohaTotale()),
                numeroCSV(m.kohaPune()), numeroCSV(m.heapPik()), sasiCSV(m.dijkstra()),
                sasiCSV(m.nyje()), sasiCSV(m.perfunduara()), sasiCSV(m.deshtuara()),
                sasiCSV(m.dorezuara()), sasiCSV(m.riplanifikime()),
                numeroCSV(m.score()), m.shenim());
        StringBuilder out = new StringBuilder();
        if (kryetitull) out.append(TITULLI).append('\n');
        for (int i = 0; i < v.size(); i++) {
            if (i > 0) out.append(',');
            out.append('"').append(v.get(i).replace("\"", "\"\"").replace('\n',' ').replace('\r',' ')).append('"');
        }
        Files.writeString(abs, out.append('\n').toString(), StandardCharsets.UTF_8,
                StandardOpenOption.CREATE, StandardOpenOption.APPEND);
    }
    private static String numeroCSV(double v) { return Double.isFinite(v) ? String.format(Locale.US,"%.6f",v) : ""; }
    private static String sasiCSV(long n) { return n >= 0 ? Long.toString(n) : ""; }

    private static void punetori(Parametra p) {
        try (Monitor monitor = new Monitor(10)) {
            Graf g = LexuesCSV.lexoGraf(p.dosja());
            int anije = (int) numerRreshtash(p.dosja().resolve("anijet.csv"));
            int misione = (int) numerRreshtash(p.dosja().resolve("kerkesat_misioneve.csv"));
            System.out.printf("NGARKUAR|%d|%d|%d|%d|%d%n",
                    g.numriPlanetave(),g.numriRrugeve(),g.numriResurseve(),anije,misione);
            System.out.flush();
            long startAlg = System.nanoTime();
            long dj = -1, nyje = -1, perf = -1, desh = -1, der = -1;
            int rip = -1;
            double score = Double.NaN;
            if (p.varianti().equals("rruge")) {
                dj = 0; nyje = 0;
                List<Integer> ids = g.planetet().stream().map(model.Planet::id).toList();
                if (ids.size() < 2) throw new IllegalArgumentException("Duhen te pakten dy planetet");
                Random rng = new Random(p.seed());
                KostoRruges.Profili[] profilet = KostoRruges.Profili.values();
                for (int i=0;i<p.kerkesaRrugesh();i++) {
                    int a = rng.nextInt(ids.size()), b = rng.nextInt(ids.size()-1);
                    if (b >= a) b++;
                    var r = Dijkstra.gjejRrugen(g,ids.get(a),ids.get(b),
                            profilet[rng.nextInt(profilet.length)]);
                    dj++; nyje += r.nyjeEksploruara();
                }
            } else {
                var flota = LexuesCSV.lexoAnije(p.dosja().resolve("anijet.csv"), g);
                var kandidatet = LexuesCSV.lexoInfrastrukture(p.dosja().resolve("infrastruktura.csv"),
                        p.dosja().resolve("planetet.csv"));
                var investimet = Knapsack.dp(kandidatet,p.buxheti());
                Path csvMisione = p.dosja().resolve("kerkesat_misioneve.csv");
                var kerkesat = Files.exists(csvMisione)
                        ? LexuesCSV.lexoKerkesaMisioni(csvMisione, g)
                        : List.<model.KerkeseMisioni>of();
                var r = SimulimEkzekutimi.ekzekutoIntegruar(g,flota,7,2,investimet,
                        kerkesat,List.of(),p.ore(),
                        p.varianti().equals("integruar_grupuar") ? 1.0 : 0.0);
                var ek = r.ekzekutimi();
                dj = r.statistika().kerkimeDijkstraTotal(); nyje = r.statistika().nyjeDijkstraTotal();
                perf = ek.numero("PERFUNDUAR"); desh = ek.numero("DESHTUAR");
                der = ek.njesiDorezuara(); rip = r.riplanifikime();
                score = VleresimCivilizimi.llogaritFaktik(kandidatet,investimet,r).civilizationScore();
            }
            long endAlg = System.nanoTime();
            monitor.mbyll();
            double koheAlg = (endAlg - startAlg) / 1e9;
            System.out.printf(Locale.US,"METRIKA|%.6f|%.6f|%d|%d|%d|%d|%d|%d|%.6f%n",
                    koheAlg,monitor.piku()/1048576.0,dj,nyje,perf,desh,der,rip,score);
        } catch (Throwable ex) {
            System.out.println("GABIM|" + ex.getClass().getSimpleName() + ": " + ex.getMessage());
            ex.printStackTrace(System.out);
            System.exit(3);
        }
    }

    private static long numerRreshtash(Path p) throws IOException {
        if (!Files.exists(p)) return 0;
        try (var r = Files.lines(p, StandardCharsets.UTF_8)) {
            return Math.max(0, r.filter(s -> !s.isBlank()).count() - 1);
        }
    }

    static final class Monitor implements AutoCloseable {
        private final MemoryMXBean memoria = ManagementFactory.getMemoryMXBean();
        private final AtomicBoolean aktiv = new AtomicBoolean(true);
        private final AtomicLong maksimum = new AtomicLong(0);
        private final Thread thread;
        private boolean mbyllur;

        Monitor(int intervalMs) {
            aktual();
            thread = new Thread(() -> {
                while (aktiv.get()) {
                    aktual();
                    try { Thread.sleep(intervalMs); }
                    catch (InterruptedException ex) { break; }
                }
            }, "matje-heap");
            thread.setDaemon(true);
            thread.start();
        }

        long aktual() {
            long v = memoria.getHeapMemoryUsage().getUsed();
            maksimum.accumulateAndGet(v, Math::max);
            return v;
        }

        long piku() { return maksimum.get(); }

        void mbyll() throws InterruptedException {
            if (!mbyllur) {
                aktiv.set(false);
                thread.interrupt();
                thread.join();
                aktual();
                mbyllur = true;
            }
        }

        @Override public void close() throws InterruptedException { mbyll(); }
    }
}

/**
 * Matje e memories heap gjate leximit, ndertimit te cache-it dhe invalidimit.
 * Pik-u merret me kampionim cdo 5 ms; NUK eshte RSS ose maksimum absolut.
 * Nuk ndryshon te dhenat dhe algoritmet ekzistuese.
 */
final class MatjeMemorieLarge {
    private static final String KRYETITULLI = "dataset,seed,planetet,rruget,kerkesat,skajiBllokuar,"
            + "kerkesaInvaliduara,heapPasLeximitByte,heapPasCacheByte,heapPasKopjesByte,"
            + "heapPasRillogaritjesByte,pikuShembulluarByte,heapKufiriByte,javaVersion";

    private MatjeMemorieLarge() { }

    public static void main(String[] args) {
        try {
            if (args.length < 1 || args.length > 4) {
                throw new IllegalArgumentException("Perdor: MatjeMemorieLarge <dosja> [kerkesa] [seed] [CSVdalje]");
            }
            Path dosja = Path.of(args[0]);
            int nr = args.length > 1 ? Integer.parseInt(args[1]) : 40;
            long seed = args.length > 2 ? Long.parseLong(args[2]) : 2026L;
            Path dalje = args.length > 3 ? Path.of(args[3])
                    : Path.of("rezultate", "large_memorie.csv");
            if (nr < 1 || nr > 10000) throw new IllegalArgumentException("Kerkesat: 1..10000");

            try (MatjeShkallezueshmerie.Monitor monitor = new MatjeShkallezueshmerie.Monitor(5)) {
                Graf graf = LexuesCSV.lexoGraf(dosja);
                long pasLeximit = monitor.aktual();
                List<DemonstrimeEksperimentesh.K> kerkesat = krijoKerkesa(graf, nr, seed);
                CacheRrugesh cache = new CacheRrugesh(graf);
                Map<Integer, Integer> frekuenca = new HashMap<>();
                for (var k : kerkesat) {
                    RezultatRruge r = cache.kerko(k.a(), k.b(), k.profil());
                    for (int skaj : r.idRrugeve()) frekuenca.merge(skaj, 1, Integer::sum);
                }
                long pasCache = monitor.aktual();
                int skaji = frekuenca.entrySet().stream()
                        .sorted(Comparator.<Map.Entry<Integer, Integer>>comparingInt(Map.Entry::getValue)
                                .reversed().thenComparingInt(Map.Entry::getKey))
                        .map(Map.Entry::getKey).findFirst()
                        .orElseThrow(() -> new IllegalStateException("Asnje kerkese nuk ka rruge"));
                Graf grafIRi = DemonstrimeEksperimentesh.blloko(graf, skaji);
                long pasKopjes = monitor.aktual();
                CacheRrugesh.Invalidim invalidim = cache.perditesoGraf(grafIRi, skaji, false);

                double shuma = 0;
                for (var k : kerkesat) {
                    RezultatRruge selektiv = cache.kerko(k.a(), k.b(), k.profil());
                    RezultatRruge iPlote = Dijkstra.gjejRrugen(grafIRi, k.a(), k.b(), k.profil());
                    if (selektiv.uGjet() != iPlote.uGjet()
                            || !selektiv.idRrugeve().equals(iPlote.idRrugeve())
                            || Double.compare(selektiv.kosto(), iPlote.kosto()) != 0) {
                        throw new IllegalStateException("Cache nuk perputhet me Dijkstra nga zero");
                    }
                    if (selektiv.uGjet()) shuma += selektiv.kosto();
                }
                if (!Double.isFinite(shuma))
                    throw new IllegalStateException("Shuma e kostove nuk eshte e vlefshme");
                long pasRillogaritjes = monitor.aktual();
                monitor.mbyll();
                shkruajCSV(dalje, dosja.getFileName().toString(), seed,
                        graf.numriPlanetave(), graf.numriRrugeve(), kerkesat.size(), skaji,
                        invalidim.numri(), pasLeximit, pasCache, pasKopjes,
                        pasRillogaritjes, monitor.piku(),
                        ManagementFactory.getMemoryMXBean().getHeapMemoryUsage().getMax());
                System.out.printf(Locale.US,
                        "MEMORIE %s | P=%d R=%d | kerkesa=%d | invaliduar=%d | "
                        + "heap pas leximit=%.2f MiB | pik i kampionuar=%.2f MiB%n",
                        dosja.getFileName(), graf.numriPlanetave(), graf.numriRrugeve(),
                        kerkesat.size(), invalidim.numri(),
                        pasLeximit / 1048576.0, monitor.piku() / 1048576.0);
                System.out.println("Korrektesia: cache = Dijkstra nga zero per te gjitha kerkesat.");
                System.out.println("Kujdes: piku i kampionuar eshte vleresim i heap-it, jo RSS i procesit.");
                System.out.println("CSV: " + dalje);
            }
        } catch (Exception ex) {
            System.err.println("GABIM MATJE LARGE: " + ex.getMessage());
            System.exit(1);
        }
    }

    private static List<DemonstrimeEksperimentesh.K> krijoKerkesa(Graf graf, int numer, long seed) {
        int n = graf.numriPlanetave();
        if (n < 2) throw new IllegalArgumentException("Duhen te pakten 2 planete");
        if (numer > (long) KostoRruges.Profili.values().length * n * (n - 1))
            throw new IllegalArgumentException("Shume kerkesa unike");
        return DemonstrimeEksperimentesh.kerkesat(graf, numer, seed);
    }

    private static void shkruajCSV(Path skedari, String dataset, long seed,
            int p, int r, int nr, int skaji, int invaliduar, long pasLeximit,
            long pasCache, long pasKopjes, long pasRillogaritjes,
            long piku, long maksimum) throws IOException {
        Path prindi = skedari.toAbsolutePath().getParent();
        if (prindi != null) Files.createDirectories(prindi);
        boolean eRe = Files.notExists(skedari) || Files.size(skedari) == 0;
        try (BufferedWriter out = Files.newBufferedWriter(skedari, StandardCharsets.UTF_8,
                StandardOpenOption.CREATE, StandardOpenOption.APPEND)) {
            if (eRe) out.write(KRYETITULLI + "\n");
            out.write(String.format(Locale.US,
                    "%s,%d,%d,%d,%d,%d,%d,%d,%d,%d,%d,%d,%d,%s%n",
                    dataset, seed, p, r, nr, skaji, invaliduar,
                    pasLeximit, pasCache, pasKopjes, pasRillogaritjes,
                    piku, maksimum, System.getProperty("java.version")));
        }
    }

}
