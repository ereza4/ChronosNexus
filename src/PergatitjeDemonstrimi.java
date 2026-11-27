import graf.LexuesCSV;
import algoritme.PlanifikimMisioneve;
import algoritme.PlanifikimMisioneve.RezultatMisioneve;
import algoritme.ShperndarjeGreedy;
import graf.Graf;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Objects;
import model.Anije;
import model.KerkeseMisioni;

/** Pergatit te njejtin plan statik per demonstrimet e Fazave 9 dhe 10. */
public final class PergatitjeDemonstrimi {
    private PergatitjeDemonstrimi() { }

    public record TeDhena(Graf graf, List<Anije> anijet, RezultatMisioneve plani) {
        public TeDhena {
            Objects.requireNonNull(graf);
            anijet = List.copyOf(anijet);
            Objects.requireNonNull(plani);
        }
    }

    public static TeDhena lexoDhePlanifiko(Path dosja) throws IOException {
        Objects.requireNonNull(dosja, "Dosja mungon");
        Graf graf = LexuesCSV.lexoGraf(dosja);
        List<Anije> anijet = LexuesCSV.lexoAnije(dosja.resolve("anijet.csv"), graf);
        var shperndarja = ShperndarjeGreedy.meUrgjence(graf, 7, 2);
        Path csv = dosja.resolve("kerkesat_misioneve.csv");
        List<KerkeseMisioni> kerkesat = Files.exists(csv)
                ? LexuesCSV.lexoKerkesaMisioni(csv, graf) : List.of();
        RezultatMisioneve plani = PlanifikimMisioneve.mePrioritet(
                graf, shperndarja, anijet, 7, kerkesat);
        return new TeDhena(graf, anijet, plani);
    }
}
