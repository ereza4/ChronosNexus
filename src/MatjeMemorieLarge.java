import algoritme.CacheRrugesh;
import algoritme.KostoRruges;
import graf.Dijkstra;
import graf.Graf;
import graf.LexuesCSV;
import graf.Dijkstra.RezultatRruge;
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
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicLong;
import model.Planet;
import model.ResursPlanet;
import model.Rruge;

/**
 * Matje e memories heap gjate leximit, ndertimit te cache-it dhe invalidimit.
 * Pik-u merret me kampionim cdo 5 ms; NUK eshte RSS ose maksimum absolut.
 * Nuk ndryshon te dhenat dhe algoritmet ekzistuese.
 */
public final class MatjeMemorieLarge {
    private record Kerkese(int nga, int te, KostoRruges.Profili profil) { }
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

            try (Monitor monitor = new Monitor()) {
                Graf graf = LexuesCSV.lexoGraf(dosja);
                long pasLeximit = monitor.aktual();
                List<Kerkese> kerkesat = krijoKerkesa(graf, nr, seed);
                CacheRrugesh cache = new CacheRrugesh(graf);
                Map<Integer, Integer> frekuenca = new HashMap<>();
                for (Kerkese k : kerkesat) {
                    RezultatRruge r = cache.kerko(k.nga(), k.te(), k.profil());
                    for (int skaj : r.idRrugeve()) frekuenca.merge(skaj, 1, Integer::sum);
                }
                long pasCache = monitor.aktual();
                int skaji = frekuenca.entrySet().stream()
                        .sorted(Comparator.<Map.Entry<Integer, Integer>>comparingInt(Map.Entry::getValue)
                                .reversed().thenComparingInt(Map.Entry::getKey))
                        .map(Map.Entry::getKey).findFirst()
                        .orElseThrow(() -> new IllegalStateException("Asnje kerkese nuk ka rruge"));
                Graf grafIRi = kopjoMeBllokim(graf, skaji);
                long pasKopjes = monitor.aktual();
                CacheRrugesh.Invalidim invalidim = cache.perditesoGraf(grafIRi, skaji, false);

                double shuma = 0;
                for (Kerkese k : kerkesat) {
                    RezultatRruge selektiv = cache.kerko(k.nga(), k.te(), k.profil());
                    RezultatRruge iPlote = Dijkstra.gjejRrugen(grafIRi, k.nga(), k.te(), k.profil());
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

    private static List<Kerkese> krijoKerkesa(Graf graf, int numer, long seed) {
        List<Integer> ids = graf.planetet().stream().map(Planet::id).toList();
        if (ids.size() < 2) throw new IllegalArgumentException("Duhen te pakten 2 planete");
        long maksimum = 3L * ids.size() * (ids.size() - 1);
        if (numer > maksimum) throw new IllegalArgumentException("Shume kerkesa unike");
        Random rast = new Random(seed);
        KostoRruges.Profili[] profilet = KostoRruges.Profili.values();
        Set<Kerkese> unike = new HashSet<>();
        List<Kerkese> rezultat = new ArrayList<>();
        while (rezultat.size() < numer) {
            int a = ids.get(rast.nextInt(ids.size()));
            int b = ids.get(rast.nextInt(ids.size()));
            if (a == b) continue;
            Kerkese k = new Kerkese(a, b, profilet[rast.nextInt(profilet.length)]);
            if (unike.add(k)) rezultat.add(k);
        }
        return rezultat;
    }

    private static Graf kopjoMeBllokim(Graf graf, int skaji) {
        Graf kopja = new Graf();
        for (Planet p : graf.planetet()) kopja.shtoPlanet(p);
        for (Rruge r : graf.rruget()) {
            kopja.shtoRruge(r.id() == skaji
                    ? new Rruge(r.id(), r.nga(), r.te(), r.distanca(), r.koha(),
                            r.karburanti(), r.rreziku(), r.kapaciteti(),
                            r.besueshmeria(), false)
                    : r);
        }
        for (ResursPlanet r : graf.resurset()) kopja.shtoResurs(r);
        return kopja;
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

    private static final class Monitor implements AutoCloseable {
        private final MemoryMXBean memoria = ManagementFactory.getMemoryMXBean();
        private final AtomicBoolean aktiv = new AtomicBoolean(true);
        private final AtomicLong maksimum = new AtomicLong(0);
        private final Thread thread;
        private boolean mbyllur;

        Monitor() {
            aktual();
            thread = new Thread(() -> {
                while (aktiv.get()) {
                    aktual();
                    try { Thread.sleep(5); }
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
