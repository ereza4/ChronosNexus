import algoritme.KostoRruges;
import graf.Dijkstra;
import graf.Graf;
import graf.LexuesCSV;
import graf.Dijkstra.RezultatRruge;
import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import model.Planet;
import model.Rruge;

/** Teste te pavarura pa JUnit, per rrugen me kosto minimale. */
public class TestRruge {
    private static int teste = 0;

    public static void main(String[] args) throws IOException {
        Graf graf = LexuesCSV.lexoGraf(Path.of("data", "test5"));
        RezultatRruge furnizim = Dijkstra.gjejRrugen(graf, 1, 5,
                KostoRruges.Profili.FURNIZIM);
        kontrollo(furnizim.uGjet() && furnizim.planetet().equals(List.of(1, 3, 5)),
                "Rruga me e lire 1 -> 3 -> 5");
        kontrollo(furnizim.idRrugeve().equals(List.of(2, 6)),
                "Rikonstruktimi i ID-ve te rrugeve");
        kontrollo(afersisht(furnizim.kosto(), 1.076),
                "Kosto e llogaritur me profilin FURNIZIM");
        kontrollo(afersisht(furnizim.distanca(), 12) && afersisht(furnizim.koha(), 14)
                && afersisht(furnizim.karburanti(), 19)
                && afersisht(furnizim.besueshmeria(), 0.846),
                "Totali i distancave, kohes, karburantit dhe besueshmerise");
        RezultatRruge bllokuar = Dijkstra.gjejRrugen(graf, 2, 4,
                KostoRruges.Profili.FURNIZIM);
        kontrollo(bllokuar.planetet().equals(List.of(2, 3, 4))
                && bllokuar.idRrugeve().equals(List.of(3, 5)),
                "Rruga direkte 2 -> 4 eshte e bllokuar");
        kontrollo(Dijkstra.gjejRrugen(graf, 4, 1, KostoRruges.Profili.NORMAL)
                .planetet().equals(List.of(4, 5, 1)),
                "Respekton drejtimin e lidhjeve");

        RezultatRruge vetja = Dijkstra.gjejRrugen(graf, 3, 3,
                KostoRruges.Profili.FURNIZIM);
        kontrollo(vetja.planetet().equals(List.of(3)) && vetja.idRrugeve().isEmpty()
                && afersisht(vetja.kosto(), 0) && vetja.nyjeEksploruara() == 1,
                "Burimi eshte i njejte me destinacionin");

        Graf g = grafTrePlanete();
        g.shtoRruge(new Rruge(11, 1, 2, 2, 10, 0, 0, 100, 1, true));
        g.shtoRruge(new Rruge(12, 1, 3, 3, 1, 6, 0, 100, 1, true));
        g.shtoRruge(new Rruge(13, 3, 2, 3, 1, 6, 0, 100, 1, true));
        kontrollo(Dijkstra.gjejRrugen(g, 1, 2, KostoRruges.Profili.EMERGJENCE)
                .planetet().equals(List.of(1, 3, 2)),
                "Emergjenca preferon kohe me te shkurter");
        kontrollo(Dijkstra.gjejRrugen(g, 1, 2, KostoRruges.Profili.NORMAL)
                .planetet().equals(List.of(1, 2)),
                "Profili NORMAL preferon kursim karburanti");

        RezultatRruge pamundur = Dijkstra.gjejRrugen(g, 2, 1,
                KostoRruges.Profili.NORMAL);
        kontrollo(!pamundur.uGjet() && pamundur.planetet().isEmpty()
                && Double.isInfinite(pamundur.kosto()),
                "Rruga e pamundur ne graf te drejtuar");
        kontrollo(Dijkstra.gjejRrugen(g, 3, 1, KostoRruges.Profili.NORMAL)
                .nyjeEksploruara() > 0, "Matja e nyjeve te eksploruara");

        Graf paralele = grafTrePlanete();
        paralele.shtoRruge(new Rruge(21, 1, 2, 9, 9, 9, 0.1, 100, 1, true));
        paralele.shtoRruge(new Rruge(22, 1, 2, 2, 2, 2, 0, 100, 1, true));
        kontrollo(Dijkstra.gjejRrugen(paralele, 1, 2, KostoRruges.Profili.NORMAL)
                .idRrugeve().equals(List.of(22)),
                "Dy rruge paralele: zgjidhet skaji me i lire");

        boolean gabim = false;
        try {
            Dijkstra.gjejRrugen(graf, 999, 2, KostoRruges.Profili.NORMAL);
        } catch (IllegalArgumentException ex) {
            gabim = ex.getMessage().contains("nuk ekziston");
        }
        kontrollo(gabim, "Refuzohen planetet qe nuk ekzistojne");

        Graf bllok = grafTrePlanete();
        bllok.shtoRruge(new Rruge(31, 1, 2, 2, 2, 2, 0, 100, 1, false));
        kontrollo(!Dijkstra.gjejRrugen(bllok, 1, 2,
                KostoRruges.Profili.FURNIZIM).uGjet(),
                "Nese e vetmja rruge eshte bllokuar, nuk ka zgjidhje");

        // Indeksi duhet te rifreskohet pas shtimit te planetit dhe te skajit.
        Graf ndryshon = grafTrePlanete();
        ndryshon.shtoRruge(new Rruge(1, 1, 2, 10, 10, 0, 0, 100, 1, true));
        kontrollo(Dijkstra.gjejRrugen(ndryshon, 1, 2, KostoRruges.Profili.FURNIZIM)
                .idRrugeve().equals(List.of(1)), "Indeksi fillestar i topologjise");
        ndryshon.shtoPlanet(new Planet(1000000000, 0, 0, 100, 1, 1, 1));
        ndryshon.shtoRruge(new Rruge(2, 1, 1000000000, 1, 1, 0, 0, 100, 1, true));
        ndryshon.shtoRruge(new Rruge(3, 1000000000, 2, 1, 1, 0, 0, 100, 1, true));
        kontrollo(Dijkstra.gjejRrugen(ndryshon, 1, 2, KostoRruges.Profili.FURNIZIM)
                .idRrugeve().equals(List.of(2, 3)), "Indeksi rifreskohet pas shtimit dhe ruan ID te rralla");
        kontrollo(Dijkstra.gjejRrugen(ndryshon, 1, 2, KostoRruges.Profili.FURNIZIM, true, r -> r.id() != 3)
                .idRrugeve().equals(List.of(1))
                && Dijkstra.gjejRrugen(ndryshon, 1, 2, KostoRruges.Profili.FURNIZIM)
                .idRrugeve().equals(List.of(2, 3)), "Filtri nuk ndot hapesiren e riperdorur te punes");
        kontrollo(Dijkstra.gjejRrugen(ndryshon, 1, 2, KostoRruges.Profili.FURNIZIM, true,
                r -> Dijkstra.gjejRrugen(ndryshon, 2, 2, KostoRruges.Profili.NORMAL).uGjet())
                .idRrugeve().equals(List.of(2, 3)), "Kerkimi i nderthurur ne predikat ruan gjendjen e jashtme");

        System.out.println("TE GJITHA TESTET E FAZES 2 KALUAN: " + teste + "/" + teste);
    }

    private static Graf grafTrePlanete() {
        Graf graf = new Graf();
        for (int id = 1; id <= 3; id++) {
            graf.shtoPlanet(new Planet(id, id, 0, 100, 1, 1, 1));
        }
        return graf;
    }

    private static boolean afersisht(double a, double b) {
        return Math.abs(a - b) < 1e-9;
    }

    private static void kontrollo(boolean kushti, String pershkrimi) {
        if (!kushti) throw new AssertionError("DESHTOI: " + pershkrimi);
        teste++;
        System.out.println("OK: " + pershkrimi);
    }
}
