import algoritme.LexuesAnijesh;
import algoritme.LexuesKerkesashMisioni;
import algoritme.LexuesNgjarjeshKohore;
import algoritme.ProcesuesNgjarjeshKohore;
import algoritme.RiplanifikimSelektiv;
import graf.LexuesIDhenave;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import model.KerkeseMisioni;

/** Demonstrim i rrjedhes kohore te ngjarjeve; nuk ekzekuton fizikisht misionet. */
public final class Faza8Main {
    private Faza8Main() { }
    public static void main(String[] args) {
        try {
            if (args.length > 3) throw new IllegalArgumentException("Shume argumente");
            Path dosja = args.length > 0 ? Path.of(args[0]) : Path.of("data", "test5");
            Path csv = args.length > 1 ? Path.of(args[1]) : dosja.resolve("ngjarjet.csv");
            int horizont = args.length > 2 ? Integer.parseInt(args[2]) : 7;
            var graf = LexuesIDhenave.lexo(dosja);
            var anijet = LexuesAnijesh.lexo(dosja.resolve("anijet.csv"), graf);
            Path csvMisione = dosja.resolve("kerkesat_misioneve.csv");
            List<KerkeseMisioni> kerkesat = Files.exists(csvMisione)
                    ? LexuesKerkesashMisioni.lexo(csvMisione, graf) : List.of();
            var kontrollues = new RiplanifikimSelektiv(graf, anijet, horizont, 2, kerkesat);
            var ngjarjet = LexuesNgjarjeshKohore.lexo(csv, graf);
            var hapat = ProcesuesNgjarjeshKohore.perpuno(kontrollues, ngjarjet);
            System.out.println("Ngjarje te perpunuara: " + hapat.size());
            for (var h : hapat)
                System.out.printf(Locale.US, "ora=%.2f tipi=%s resurse=%s misione=%s invalidime=%d sasiaCaktuar=%d%n",
                        h.ora(), h.tipi(), h.resurseRillogaritur(), h.misioneRillogaritur(),
                        h.cacheInvaliduar(), h.sasiaCaktuarPas());
            System.out.println("KUFIZIM: Ora rendit ngjarjet; misionet mbeten plane, jo dergesa te kryera.");
        } catch (Exception e) {
            System.err.println("GABIM FAZA 8: " + e.getMessage());
            System.exit(1);
        }
    }
}
