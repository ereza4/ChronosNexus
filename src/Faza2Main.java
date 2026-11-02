import algoritme.KostoRruges;
import graf.Dijkstra;
import graf.Graf;
import graf.LexuesIDhenave;
import graf.RezultatRruge;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.stream.Collectors;

/**
 * nuk ndryshon Main.java ose Faza1Main.java.
 * Perdorimi: java -cp out Faza2Main [nga] [te] [EMERGJENCE|FURNIZIM|NORMAL] [dosjaCSV]
 */
public class Faza2Main {
    public static void main(String[] args) {
        try {
            if (args.length > 4) {
                throw new IllegalArgumentException("Shume argumente. Perdor: Faza2Main [nga] [te] [profili] [dosjaCSV]");
            }
            int nga = args.length >= 1 ? Integer.parseInt(args[0]) : 1;
            int te = args.length >= 2 ? Integer.parseInt(args[1]) : 5;
            KostoRruges.Profili profili = args.length >= 3
                    ? KostoRruges.Profili.valueOf(args[2].toUpperCase(Locale.ROOT))
                    : KostoRruges.Profili.FURNIZIM;
            Path dosja = args.length >= 4 ? Path.of(args[3]) : Path.of("data", "test5");

            Graf graf = LexuesIDhenave.lexo(dosja);
            long fillimi = System.nanoTime();
            RezultatRruge rruga = Dijkstra.gjejRrugen(graf, nga, te, profili);
            long nanosekonda = System.nanoTime() - fillimi;

            System.out.println("=== CHRONOS NEXUS - FAZA 2: DIJKSTRA ===");
            System.out.println("Nga planeti " + nga + " te planeti " + te);
            System.out.println("Profili: " + profili);
            System.out.println("Nyje eksploruara: " + rruga.nyjeEksploruara());
            System.out.printf(Locale.US, "Koha e kerkimit: %.3f ms%n", nanosekonda / 1_000_000.0);
            if (rruga.uGjet()) {
                String planetet = rruga.planetet().stream()
                        .map(String::valueOf).collect(Collectors.joining(" -> "));
                System.out.println("Rruga: " + planetet);
                System.out.println("ID-te e rrugeve: " + rruga.idRrugeve());
                System.out.printf(Locale.US, "Kosto: %.4f%n", rruga.kosto());
                System.out.printf(Locale.US, "Distanca: %.2f | Kohe: %.2f | Karburant: %.2f%n",
                        rruga.distanca(), rruga.koha(), rruga.karburanti());
                System.out.printf(Locale.US, "Besueshmeri e rruges (supozim pavaresie): %.4f%n",
                        rruga.besueshmeria());
            } else {
                System.out.println("Rruga: NUK EKZISTON");
            }

            Path raporti = Path.of("rezultate", "faza2_rruge.csv");
            Files.createDirectories(raporti.getParent());
            String rrugaCSV = rruga.planetet().stream()
                    .map(String::valueOf).collect(Collectors.joining("->"));
            String idCSV = rruga.idRrugeve().stream()
                    .map(String::valueOf).collect(Collectors.joining(";"));
            String kryetitull = "nga,te,profili,uGjet,planetet,idRrugeve,kosto,distanca,koha,karburanti,besueshmeria,nyjeEksploruara,kohaMs\n";
            String rreshti = String.format(Locale.US,
                    "%d,%d,%s,%s,%s,%s,%.6f,%.6f,%.6f,%.6f,%.6f,%d,%.3f%n",
                    nga, te, profili, rruga.uGjet(), rrugaCSV, idCSV,
                    rruga.kosto(), rruga.distanca(), rruga.koha(), rruga.karburanti(),
                    rruga.besueshmeria(), rruga.nyjeEksploruara(), nanosekonda / 1_000_000.0);
            Files.writeString(raporti, kryetitull + rreshti, StandardCharsets.UTF_8);
            System.out.println("Rezultati u ruajt ne: " + raporti);
        } catch (IOException | IllegalArgumentException gabimi) {
            System.err.println("GABIM: " + gabimi.getMessage());
            System.err.println("Perdorimi: java -cp out Faza2Main 1 5 FURNIZIM data\\test5");
            System.exit(1);
        }
    }
}
