import graf.Graf;
import graf.LexuesIDhenave;
import java.io.IOException;
import java.nio.file.Path;
import model.Planet;
import model.ResursPlanet;
import model.Rruge;

/** Hyrja e perkohshme e Fazes 1. Nuk ndryshon Main.java ekzistues. */
public class Faza1Main {
    public static void main(String[] args) {
        Path dosja = args.length > 0 ? Path.of(args[0]) : Path.of("data", "test5");
        long fillimi = System.nanoTime();
        try {
            Graf graf = LexuesIDhenave.lexo(dosja);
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
