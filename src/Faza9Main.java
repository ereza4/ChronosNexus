import algoritme.LexuesAnijesh;
import algoritme.LexuesKerkesashMisioni;
import algoritme.PlanifikimMisioneve;
import algoritme.ShperndarjeGreedy;
import algoritme.SimulimEkzekutimi;
import graf.LexuesIDhenave;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import model.KerkeseMisioni;

/** Demonstrim i ekzekutimit determinist, pa modifikuar gjendjen origjinale. */
public final class Faza9Main {
    private Faza9Main() { }
    public static void main(String[] args) {
        try {
            if (args.length > 2) throw new IllegalArgumentException("Argumente te teperta");
            Path dosja = args.length > 0 ? Path.of(args[0]) : Path.of("data", "test5");
            double deri = args.length > 1 ? Double.parseDouble(args[1]) : 168;
            var graf = LexuesIDhenave.lexo(dosja);
            var anijet = LexuesAnijesh.lexo(dosja.resolve("anijet.csv"), graf);
            var shperndarja = ShperndarjeGreedy.meUrgjence(graf, 7, 2);
            Path csv = dosja.resolve("kerkesat_misioneve.csv");
            List<KerkeseMisioni> kerkesat = Files.exists(csv)
                    ? LexuesKerkesashMisioni.lexo(csv, graf) : List.of();
            var plani = PlanifikimMisioneve.mePrioritet(graf, shperndarja, anijet, 7, kerkesat);
            var r = SimulimEkzekutimi.ekzekuto(graf, anijet, plani, deri);
            System.out.printf(Locale.US, "CAKTUAR_NE_PLAN=%d SHTYRE=%d PERFUNDUAR=%d DESHTUAR=%d NE_UDHETIM=%d CAKTUAR_PA_NISUR=%d%n",
                    plani.caktimet().size(), r.numero("SHTYRE"), r.numero("PERFUNDUAR"),
                    r.numero("DESHTUAR"), r.numero("NE_UDHETIM"), r.numero("CAKTUAR"));
            System.out.printf(Locale.US, "Dorezuar=%d Humbur=%d Karburant=%.2f Kosto=%.2f DeriOra=%.2f%n",
                    r.njesiDorezuara(), r.njesiHumbura(), r.karburantPerdorur(),
                    r.kostoOperative(), deri);
            System.out.println("KUFIZIM: Simulim determinist i nje plani statik; pa ngjarje ne mes te udhetimit dhe pa prodhim/konsum gjate kohes.");
        } catch (Exception e) {
            System.err.println("GABIM FAZA 9: " + e.getMessage());
            System.exit(1);
        }
    }
}
