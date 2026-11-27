// Demonstrime te organizuara sipas funksionalitetit.
import algoritme.KostoRruges;
import graf.Dijkstra;
import graf.Graf;
import graf.LexuesCSV;
import graf.Dijkstra.RezultatRruge;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.stream.Collectors;
import model.Planet;
import model.ResursPlanet;
import model.Rruge;

/** Hyrja e perkohshme e Fazes 1. Nuk ndryshon Main.java ekzistues. */
class DemoGraf {
    public static void main(String[] args) {
        Path dosja = args.length > 0 ? Path.of(args[0]) : Path.of("data", "test5");
        long fillimi = System.nanoTime();
        try {
            Graf graf = LexuesCSV.lexoGraf(dosja);
            long kohaMs = (System.nanoTime() - fillimi) / 1_000_000;
            long aktive = graf.rruget().stream().filter(Rruge::disponueshme).count();

            System.out.println("=== CHRONOS NEXUS - FAZA 1 ===");
            System.out.println("Dosja: " + dosja);
            System.out.println("Planete: " + graf.numriPlanetave());
            System.out.println("Rruge: " + graf.numriRrugeve()
                    + " (aktive: " + aktive + ", te bllokuara: "
                    + (graf.numriRrugeve() - aktive) + ")");
            System.out.println("Regjistrime resursesh: " + graf.numriResurseve());
            System.out.println();

            for (Planet planet : graf.planetet()) {
                System.out.print("Planeti " + planet.id() + " -> ");
                for (Rruge rruge : graf.rrugetNga(planet.id())) {
                    System.out.print(rruge.te()
                            + (rruge.disponueshme() ? " [aktive] " : " [bllokuar] "));
                }
                System.out.println();
            }
            System.out.println();
            ResursPlanet ushqimi = graf.gjejResurs(1, "USHQIM");
            if (ushqimi != null) {
                System.out.println("Ushqimi ne planetin 1: stok=" + ushqimi.stoku()
                        + ", prodhim/dite=" + ushqimi.prodhimiDitor()
                        + ", konsum/dite=" + ushqimi.konsumiDitor());
            }
            System.out.println("Koha e leximit/ndertimit: " + kohaMs + " ms");
            System.out.println("STATUS: OK. Nuk eshte ekzekutuar ende Dijkstra.");
        } catch (IOException | IllegalArgumentException gabimi) {
            System.err.println("STATUS: GABIM - " + gabimi.getMessage());
            System.exit(1);
        }
    }
}

/**
 * nuk ndryshon Main.java ose Faza1Main.java.
 * Perdorimi: java -cp out DemoRruge [nga] [te] [EMERGJENCE|FURNIZIM|NORMAL] [dosjaCSV]
 */
class DemoRruge {
    public static void main(String[] args) {
        try {
            if (args.length > 4) {
                throw new IllegalArgumentException("Shume argumente. Perdor: DemoRruge [nga] [te] [profili] [dosjaCSV]");
            }
            int nga = args.length >= 1 ? Integer.parseInt(args[0]) : 1;
            int te = args.length >= 2 ? Integer.parseInt(args[1]) : 5;
            KostoRruges.Profili profili = args.length >= 3
                    ? KostoRruges.Profili.valueOf(args[2].toUpperCase(Locale.ROOT))
                    : KostoRruges.Profili.FURNIZIM;
            Path dosja = args.length >= 4 ? Path.of(args[3]) : Path.of("data", "test5");

            Graf graf = LexuesCSV.lexoGraf(dosja);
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
            System.err.println("Perdorimi: java -cp out DemoRruge 1 5 FURNIZIM data\\test5");
            System.exit(1);
        }
    }
}
