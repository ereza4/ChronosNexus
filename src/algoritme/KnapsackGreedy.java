package algoritme;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import model.Infrastrukture;

/** Baseline: zgjedh projektet me raportin vlera/kosto me te madh. */
public final class KnapsackGreedy {
    private KnapsackGreedy() {}

    public static RezultatKnapsack zgjidh(List<Infrastrukture> projektet, int buxheti) {
        Objects.requireNonNull(projektet, "Projektet nuk mund te jene null");
        if (buxheti < 0) {
            throw new IllegalArgumentException("Buxheti nuk mund te jete negativ");
        }
        List<Infrastrukture> renditur = new ArrayList<>(projektet);
        // Per krahasim te raporteve perdorim double (jo per vleren DP).
        // Ne barazim fiton projekti me ID me te vogel.
        renditur.sort(Comparator
                .comparingDouble((Infrastrukture p) -> (double) p.pike10() / p.kosto())
                .reversed()
                .thenComparingInt(Infrastrukture::id));

        List<Infrastrukture> zgjedhur = new ArrayList<>();
        int kosto = 0;
        long pike10 = 0;
        for (Infrastrukture projekti : renditur) {
            if (projekti.kosto() <= buxheti - kosto) {
                zgjedhur.add(projekti);
                kosto += projekti.kosto();
                pike10 += projekti.pike10();
            }
        }
        return new RezultatKnapsack(zgjedhur, buxheti, kosto, pike10);
    }
}
