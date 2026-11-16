import algoritme.ParashikimResursesh;
import algoritme.RezultatShperndarjeje;
import algoritme.ShperndarjeGreedy;
import graf.Graf;
import graf.LexuesIDhenave;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;
import model.ParashikimResursi;
import model.PlanTransferimi;

/** Ekzekutim i vecante i Fazes 4; nuk ndryshon Main.java. */
public class Faza4Main {
    public static void main(String[] args) {
        try {
            if (args.length > 3) {
                throw new IllegalArgumentException("Perdor: Faza4Main [horizontDite] [diteRezerve] [dosjaCSV]");
            }
            int horizont = args.length >= 1 ? Integer.parseInt(args[0]) : 7;
            int rezerve = args.length >= 2 ? Integer.parseInt(args[1]) : 2;
            Path dosja = args.length >= 3 ? Path.of(args[2]) : Path.of("data", "test5");
            Graf graf = LexuesIDhenave.lexo(dosja);
            var parashikimet = ParashikimResursesh.llogarit(graf, horizont, rezerve);
            RezultatShperndarjeje baze = ShperndarjeGreedy.baze(graf, horizont, rezerve);
            RezultatShperndarjeje urgjence = ShperndarjeGreedy.meUrgjence(graf, horizont, rezerve);
            System.out.println("=== CHRONOS NEXUS - FAZA 4: RESURSET ===");
            System.out.println("Horizonti: " + horizont + " dite | Rezerva: " + rezerve + " dite konsumi");
            System.out.println("Parashikime: " + parashikimet.size());
            for (ParashikimResursi p : parashikimet) {
                if (p.mungesa() > 0) {
                    System.out.println("  Planet " + p.resurs().idPlaneti() + " " + p.resurs().lloji()
                            + " | Stoku fund: " + p.stokuFund() + " | Rezerva: "
                            + p.rezervaSigurise() + " | Mungesa: " + p.mungesa());
                }
            }
            shtyp(baze);
            shtyp(urgjence);
            Path output = Path.of("rezultate");
            Files.createDirectories(output);
            Files.writeString(output.resolve("faza4_parashikim.csv"), csvParashikimet(parashikimet), StandardCharsets.UTF_8);
            Files.writeString(output.resolve("faza4_transfere_baze.csv"), csvTransfere(baze), StandardCharsets.UTF_8);
            Files.writeString(output.resolve("faza4_transfere_urgjence.csv"), csvTransfere(urgjence), StandardCharsets.UTF_8);
            Files.writeString(output.resolve("faza4_mungesa.csv"), csvMungesat(baze, urgjence), StandardCharsets.UTF_8);
            System.out.println("U ruajten 4 raporte CSV ne dosjen rezultate/. Keto jane PLANE, jo dergesa reale.");
        } catch (IOException | IllegalArgumentException gabimi) {
            System.err.println("GABIM: " + gabimi.getMessage());
            System.err.println("Perdorimi: java -cp out Faza4Main 7 2 data\\test5");
            System.exit(1);
        }
    }

    private static void shtyp(RezultatShperndarjeje r) {
        System.out.println("\n" + r.varianti() + " | Plane: " + r.planet().size()
                + " | Sasia e planifikuar: " + r.sasiaPlanifikuar()
                + " | Mungesa pa mbuluar: " + r.mungesaTotale()
                + " | Kerkime Dijkstra: " + r.kerkimeDijkstra());
        for (PlanTransferimi p : r.planet()) {
            System.out.printf(Locale.US, "  %d -> %d | %s | %d njesi | rruga %s | %.2f ore%n",
                    p.nga(), p.te(), p.lloji(), p.sasia(), p.planetet(), p.kohaOre());
        }
    }

    private static String csvParashikimet(List<ParashikimResursi> ps) {
        StringBuilder b = new StringBuilder("idPlaneti,lloji,stokuFillim,prodhimDitor,konsumDitor,rezervaSigurise,stokuFundTeorik,mungesa,diteDeriNenRezerve,diteDeriPaStok\n");
        for (ParashikimResursi p : ps) {
            b.append(String.format(Locale.US, "%d,%s,%d,%d,%d,%d,%d,%d,%.6f,%.6f%n",
                    p.resurs().idPlaneti(), p.resurs().lloji(), p.resurs().stoku(),
                    p.resurs().prodhimiDitor(), p.resurs().konsumiDitor(),
                    p.rezervaSigurise(), p.stokuFund(), p.mungesa(),
                    p.diteDeriNenRezerve(), p.diteDeriPaStok()));
        }
        return b.toString();
    }

    private static String csvTransfere(RezultatShperndarjeje r) {
        StringBuilder b = new StringBuilder("varianti,nga,te,lloji,sasia,planetet,idRrugeve,kostoRruges,kohaOre,besueshmeria,status\n");
        for (PlanTransferimi p : r.planet()) {
            String planete = p.planetet().stream().map(String::valueOf).collect(Collectors.joining("->"));
            String rruge = p.idRrugeve().stream().map(String::valueOf).collect(Collectors.joining(";"));
            b.append(String.format(Locale.US, "%s,%d,%d,%s,%d,%s,%s,%.6f,%.6f,%.6f,PLANIFIKUAR%n",
                    r.varianti(), p.nga(), p.te(), p.lloji(), p.sasia(), planete,
                    rruge, p.kostoRruges(), p.kohaOre(), p.besueshmeria()));
        }
        return b.toString();
    }

    private static String csvMungesat(RezultatShperndarjeje... rezultatet) {
        StringBuilder b = new StringBuilder("varianti,idPlaneti,lloji,mungesaPaMbuluar\n");
        for (RezultatShperndarjeje r : rezultatet) {
            for (Map.Entry<String, Long> e : r.mungesaPaMbuluara().entrySet().stream()
                    .sorted(Map.Entry.comparingByKey()).toList()) {
                String[] p = e.getKey().split(":");
                b.append(r.varianti()).append(',').append(p[0]).append(',')
                        .append(p[1]).append(',').append(e.getValue()).append('\n');
            }
        }
        return b.toString();
    }
}
