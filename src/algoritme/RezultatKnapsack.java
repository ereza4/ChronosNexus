package algoritme;

import java.util.List;
import java.util.Objects;
import model.Infrastrukture;

/** Projektet e zgjedhura, buxheti dhe vlera e tyre e perbashket. */
public record RezultatKnapsack(
        List<Infrastrukture> projektet,
        int buxheti,
        int kostoPerdorur,
        long pike10) {

    public RezultatKnapsack {
        Objects.requireNonNull(projektet, "Lista e projekteve nuk mund te jete null");
        projektet = List.copyOf(projektet);
        if (buxheti < 0 || kostoPerdorur < 0 || kostoPerdorur > buxheti || pike10 < 0) {
            throw new IllegalArgumentException("Rezultat Knapsack i pavlefshem");
        }
    }

    public double pike() {
        return pike10 / 10.0;
    }
}
