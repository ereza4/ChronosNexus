import algoritme.PasiguriMisioneve;
import algoritme.SimulimEkzekutimi;
import java.nio.file.Path;
import java.util.Locale;

/** Demonstrim i pasigurise ne nje plan statik, me seed te riprodhueshem. */
public final class Faza10Main {
    private Faza10Main() { }
    public static void main(String[] args) {
        try {
            if (args.length > 4) throw new IllegalArgumentException("Argumente te teperta");
            Path dosja = args.length > 0 ? Path.of(args[0]) : Path.of("data/test5");
            double deri = args.length > 1 ? Double.parseDouble(args[1]) : 168;
            long seed = args.length > 2 ? Long.parseLong(args[2]) : 2026;
            double vonesa = args.length > 3 ? Double.parseDouble(args[3]) : 4;
            var teDhenat = PergatitjeDemonstrimi.lexoDhePlanifiko(dosja);
            var graf = teDhenat.graf();
            var anijet = teDhenat.anijet();
            var plani = teDhenat.plani();
            var ndikimet = PasiguriMisioneve.gjenero(plani.caktimet(), seed, vonesa);
            var r = SimulimEkzekutimi.ekzekuto(graf, anijet, plani, deri, ndikimet);
            System.out.printf(Locale.US,
                    "Seed=%d VonesaMaks=%.2f Skenare=%d PERFUNDUAR=%d DESHTUAR=%d SHTYRE=%d NE_UDHETIM=%d%n",
                    seed, vonesa, ndikimet.size(), r.numero("PERFUNDUAR"),
                    r.numero("DESHTUAR"), r.numero("SHTYRE"), r.numero("NE_UDHETIM"));
            System.out.printf(Locale.US, "Dorezuar=%d Humbur=%d Karburant=%.2f Kosto=%.2f%n",
                    r.njesiDorezuara(), r.njesiHumbura(), r.karburantPerdorur(), r.kostoOperative());
            System.out.println("KUFIZIM: Plan statik; vonesa uniforme [0,max], deshtim Bernoulli sipas besueshmerise; pa ngjarje dinamike gjate udhetimit.");
        } catch (Exception e) {
            System.err.println("GABIM FAZA 10: " + e.getMessage());
            System.exit(1);
        }
    }
}
