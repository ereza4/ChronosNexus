import algoritme.KnapsackDP;
import algoritme.KnapsackGreedy;
import algoritme.LexuesInfrastrukture;
import algoritme.RezultatKnapsack;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;
import model.Infrastrukture;

/** Hyrje e vecante per Fazën 3; nuk zevendeson Main.java. */
public class Faza3Main {
    public static void main(String[] args) {
        try {
            if (args.length > 3) {
                throw new IllegalArgumentException("Perdor: Faza3Main [buxheti] [infrastruktura.csv] [planetet.csv]");
            }
            int buxheti = args.length >= 1 ? Integer.parseInt(args[0]) : 100;
            Path skedari = args.length >= 2 ? Path.of(args[1])
                    : Path.of("data", "test5", "infrastruktura.csv");
            Path planetet = args.length >= 3 ? Path.of(args[2])
                    : Path.of("data", "test5", "planetet.csv");
            List<Infrastrukture> projektet = LexuesInfrastrukture.lexo(skedari, planetet);

            long t0 = System.nanoTime();
            RezultatKnapsack dp = KnapsackDP.zgjidh(projektet, buxheti);
            long dpNs = System.nanoTime() - t0;
            t0 = System.nanoTime();
            RezultatKnapsack greedy = KnapsackGreedy.zgjidh(projektet, buxheti);
            long greedyNs = System.nanoTime() - t0;

            System.out.println("=== CHRONOS NEXUS - FAZA 3: KNAPSACK 0/1 ===");
            System.out.println("Projekte: " + projektet.size() + " | Buxheti: " + buxheti);
            shtyp("DP (optimale per kete model)", dp, dpNs);
            shtyp("GREEDY (vlera/kosto)", greedy, greedyNs);
            System.out.printf(Locale.US, "%nDallimi i pikeve (DP - GREEDY): %.1f%n",
                    dp.pike() - greedy.pike());

            Path raporti = Path.of("rezultate", "faza3_knapsack.csv");
            Files.createDirectories(raporti.getParent());
            String csv = "algoritmi,buxheti,kostoPerdorur,pike,projekteId,kohaMs\n"
                    + rreshti("DP", dp, dpNs) + rreshti("GREEDY", greedy, greedyNs);
            Files.writeString(raporti, csv, StandardCharsets.UTF_8);
            System.out.println("Rezultati u ruajt ne: " + raporti);
        } catch (IOException | IllegalArgumentException gabimi) {
            System.err.println("GABIM: " + gabimi.getMessage());
            System.err.println("Perdorimi: java -cp out Faza3Main 100 data\\test5\\infrastruktura.csv data\\test5\\planetet.csv");
            System.exit(1);
        }
    }

    private static void shtyp(String emri, RezultatKnapsack r, long ns) {
        System.out.println("\n" + emri);
        System.out.println("  Projektet: " + r.projektet().stream()
                .map(p -> p.id() + " (" + p.emri() + ")")
                .collect(Collectors.joining(", ")));
        System.out.println("  ID: " + r.projektet().stream()
                .map(p -> String.valueOf(p.id())).collect(Collectors.joining(";")));
        System.out.printf(Locale.US, "  Kosto: %d/%d | Pike: %.1f | Koha: %.3f ms%n",
                r.kostoPerdorur(), r.buxheti(), r.pike(), ns / 1_000_000.0);
    }

    private static String rreshti(String emri, RezultatKnapsack r, long ns) {
        String ids = r.projektet().stream()
                .map(p -> String.valueOf(p.id())).collect(Collectors.joining(";"));
        return String.format(Locale.US, "%s,%d,%d,%.1f,%s,%.3f%n",
                emri, r.buxheti(), r.kostoPerdorur(), r.pike(), ids, ns / 1_000_000.0);
    }
}
