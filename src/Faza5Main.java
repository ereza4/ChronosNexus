import algoritme.LexuesAnijesh;
import algoritme.PlanifikimMisioneve;
import algoritme.RezultatMisioneve;
import algoritme.RezultatShperndarjeje;
import algoritme.ShperndarjeGreedy;
import graf.Graf;
import graf.LexuesIDhenave;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import model.Anije;
import model.CaktimMisioni;
import model.Mision;

/** Demonstrim i pavarur: Faza 4 -> misionet -> caktimi ne anije. */
public class Faza5Main {
    public static void main(String[] args) {
        try {
            if (args.length > 3) {
                throw new IllegalArgumentException("Perdor: Faza5Main [horizontDite] [diteRezerve] [dosjaCSV]");
            }
            int horizont = args.length > 0 ? Integer.parseInt(args[0]) : 7;
            int rezerve = args.length > 1 ? Integer.parseInt(args[1]) : 2;
            Path dosja = args.length > 2 ? Path.of(args[2]) : Path.of("data", "test5");
            Graf graf = LexuesIDhenave.lexo(dosja);
            List<Anije> anijet = LexuesAnijesh.lexo(dosja.resolve("anijet.csv"), graf);
            RezultatShperndarjeje shperndarja = ShperndarjeGreedy.meUrgjence(graf, horizont, rezerve);
            RezultatMisioneve radhe = PlanifikimMisioneve.sipasRadhes(
                    graf, shperndarja, anijet, horizont);
            RezultatMisioneve prioritet = PlanifikimMisioneve.mePrioritet(
                    graf, shperndarja, anijet, horizont);

            System.out.println("=== CHRONOS NEXUS - FAZA 5: MISIONET DHE ANIJET ===");
            System.out.println("Horizonti: " + horizont + " dite | Rezerva: " + rezerve + " dite");
            System.out.println("Anije: " + anijet.size() + " | Plane te Fazes 4 (URGJENCE): "
                    + shperndarja.planet().size() + " | Sasia: " + shperndarja.sasiaPlanifikuar());
            shtyp(radhe);
            shtyp(prioritet);
            Path dosjaRezultateve = Path.of("rezultate");
            Files.createDirectories(dosjaRezultateve);
            Files.writeString(dosjaRezultateve.resolve("faza5_misione_radhe.csv"),
                    neCSV(radhe), StandardCharsets.UTF_8);
            Files.writeString(dosjaRezultateve.resolve("faza5_misione_prioritet.csv"),
                    neCSV(prioritet), StandardCharsets.UTF_8);
            System.out.println("U ruajten 2 CSV ne rezultate/. CAKTUAR do te thote vetem orar i propozuar.");
        } catch (IOException | IllegalArgumentException gabimi) {
            System.err.println("GABIM: " + gabimi.getMessage());
            System.err.println("Perdorimi: java -cp out Faza5Main 7 2 data\\test5");
            System.exit(1);
        }
    }

    private static void shtyp(RezultatMisioneve r) {
        System.out.println("\n" + r.varianti() + " | Caktuar: " + r.caktimet().size()
                + " (" + r.sasiaCaktuar() + " njesi) | Shtyre: "
                + r.arsyetEShtyrjes().size() + " (" + r.sasiaShtyre() + " njesi)");
        Map<Integer, CaktimMisioni> sipasId = new HashMap<>();
        for (CaktimMisioni c : r.caktimet()) sipasId.put(c.mision().id(), c);
        for (Mision m : r.misionet()) {
            CaktimMisioni c = sipasId.get(m.id());
            String baza = "  M" + m.id() + " " + m.transferimi().nga()
                    + "->" + m.transferimi().te() + " " + m.transferimi().lloji()
                    + " " + m.transferimi().sasia() + " njesi";
            if (c == null) {
                System.out.println(baza + " | SHTYRE | " + r.arsyetEShtyrjes().get(m.id()));
            } else {
                System.out.printf(Locale.US,
                        "%s | anija %d | nisje %.2f h | mberritje %.2f h | karburant %.2f | status CAKTUAR%n",
                        baza, c.idAnije(), c.nisjeOre(), c.mberritjeOre(), c.karburantPerdorur());
            }
        }
    }

    private static String neCSV(RezultatMisioneve r) {
        StringBuilder b = new StringBuilder("varianti,idMisioni,nga,te,lloji,sasia,prioritet,afatiOre,afatStrikt,idAnije,nisjeOre,mberritjeOre,karburant,kostoOperative,besueshmeriaTotale,status,arsye\n");
        Map<Integer, CaktimMisioni> sipasId = new HashMap<>();
        for (CaktimMisioni c : r.caktimet()) sipasId.put(c.mision().id(), c);
        for (Mision m : r.misionet()) {
            var t = m.transferimi();
            b.append(String.format(Locale.US, "%s,%d,%d,%d,%s,%d,%.8f,%.6f,%s,",
                    r.varianti(), m.id(), t.nga(), t.te(), t.lloji(),
                    t.sasia(), m.prioritet(0), m.afatiOre(), m.afatStrikt()));
            CaktimMisioni c = sipasId.get(m.id());
            if (c == null) {
                b.append(",,,,,,SHTYRE,").append(r.arsyetEShtyrjes().get(m.id())).append('\n');
            } else {
                b.append(String.format(Locale.US, "%d,%.6f,%.6f,%.6f,%.6f,%.6f,CAKTUAR,%n",
                        c.idAnije(), c.nisjeOre(), c.mberritjeOre(),
                        c.karburantPerdorur(), c.kostoOperative(), c.besueshmeriaTotale()));
            }
        }
        return b.toString();
    }
}
