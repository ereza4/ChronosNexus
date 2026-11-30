import algoritme.MetaOptimizues;
import algoritme.KostoRruges;
import algoritme.ShperndarjeGreedy;
import graf.LexuesCSV;
import java.nio.file.*;
import java.util.Locale;
import java.util.Set;

/** Krahasim i izoluar i planifikuesit te resurseve; jo simulim kronologjik. */
final class DemonstrimeHibride {
    private DemonstrimeHibride() {}
    static void ekzekuto(String[] args) throws Exception {
        if (args.length != 7) throw new IllegalArgumentException(
                "hibrid <dosja> <baseline|hybrid|adaptive> <horizontDite> <diteRezerve> <ngrohje> <perseritje> <csv>");
        Path dosja = Path.of(args[0]), csv = Path.of(args[6]);
        String variant = args[1];
        if (!Set.of("baseline", "hybrid", "adaptive").contains(variant)) throw new IllegalArgumentException("Variant i panjohur");
        int h = Integer.parseInt(args[2]), r = Integer.parseInt(args[3]);
        int warm = Integer.parseInt(args[4]), reps = Integer.parseInt(args[5]);
        if (h <= 0 || r < 0 || warm < 0 || warm > 100 || reps < 1 || reps > 100)
            throw new IllegalArgumentException("Horizonti, rezerva ose perseritjet e pavlefshme");
        if (Files.exists(csv)) throw new IllegalArgumentException("CSV ekziston: " + csv);
        var g = LexuesCSV.lexoGraf(dosja);
        StringBuilder rows = new StringBuilder("dataset,varianti,perseritja,horizontDite,diteRezerve,planete,rruge,strategjia,koheNs,heapPikMiB,kerkimeDijkstra,nyjeEksploruara,kandidateVleresuar,furnizuesArritshem,riperdorimePeme,transferime,njesiPlanifikuara,mungesaPaMbuluar,kostoFurnizimPonderuar\n");
        for (int i = -warm; i < reps; i++) {
            // Same input and constraints; the adaptive decision itself is timed.
            ShperndarjeGreedy.RezultatShperndarjeje p;
            long ns; double heap;
            try (var monitor = new MatjeShkallezueshmerie.Monitor(10)) {
                long t = System.nanoTime();
                p = switch (variant) {
                    case "baseline" -> ShperndarjeGreedy.baseline(g,h,r,true);
                    case "hybrid" -> ShperndarjeGreedy.meUrgjence(g,h,r);
                    default -> new MetaOptimizues(64).urgjence(g,h,r)
                            ? ShperndarjeGreedy.meUrgjence(g,h,r) : ShperndarjeGreedy.baze(g,h,r);
                };
                ns = System.nanoTime() - t;
                monitor.mbyll(); heap = monitor.piku()/1048576.0;
            }
            double cost = p.planet().stream().mapToDouble(x -> x.sasia()*x.idRrugeve().stream()
                    .mapToDouble(id -> KostoRruges.llogarit(g.gjejRruge(id), KostoRruges.Profili.FURNIZIM)).sum()).sum();
            if (i >= 0) {
                rows.append(String.format(Locale.US,"\"%s\",%s,%d,%d,%d,%d,%d,%s,%d,%.6f,%d,%d,%d,%d,%d,%d,%d,%d,%.9f%n",
                        dosja.toString().replace("\"","\"\""),variant,i+1,h,r,g.numriPlanetave(),g.numriRrugeve(),p.varianti(),ns,heap,
                        p.kerkimeDijkstra(),p.nyjeEksploruara(),p.kandidateVleresuar(),p.furnizuesArritshem(),p.riperdorimePemeKosto(),
                        p.planet().size(),p.sasiaPlanifikuar(),p.mungesaTotale(),cost));
                System.out.printf(Locale.US,"%s %d: plan=%d mungesa=%d kerkime=%d nyje=%d koheMs=%.3f heapMiB=%.3f%n",
                        variant,i+1,p.sasiaPlanifikuar(),p.mungesaTotale(),p.kerkimeDijkstra(),p.nyjeEksploruara(),ns/1e6,heap);
            }
        }
        if (csv.getParent()!=null) Files.createDirectories(csv.getParent());
        Files.writeString(csv,rows,StandardOpenOption.CREATE_NEW);
        System.out.println("CSV: " + csv + " (planifikim, JO dorezime; heap i kampionuar, jo RSS)");
    }
}
