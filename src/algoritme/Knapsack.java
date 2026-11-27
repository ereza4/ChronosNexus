package algoritme;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import model.Infrastrukture;

/** Knapsack 0/1: DP ekzakt dhe Greedy heuristik. */
public final class Knapsack {
    private Knapsack() {}

    public static RezultatKnapsack dp(List<Infrastrukture> projektet, int buxheti) {
        valido(projektet, buxheti);
        int n = projektet.size();
        // dp[i][b] = vlera maksimale duke perdorur vetem i projektet e pare,
        // me buxhet te disponueshem b. Vlerat jane pike te shumezuara me 10.
        long[][] dp = new long[n + 1][buxheti + 1];

        long gjendje = 0;
        for (int i = 1; i <= n; i++) {
            Infrastrukture projekti = projektet.get(i - 1);
            for (int b = 0; b <= buxheti; b++) {
                long paProjektin = dp[i - 1][b];
                long meProjektin = Long.MIN_VALUE;
                if (projekti.kosto() <= b) {
                    meProjektin = dp[i - 1][b - projekti.kosto()] + projekti.pike10();
                }
                dp[i][b] = Math.max(paProjektin, meProjektin);
                gjendje++;
            }
        }

        List<Infrastrukture> zgjedhur = new ArrayList<>();
        int b = buxheti;
        int kostoPerdorur = 0;
        for (int i = n; i >= 1; i--) {
            Infrastrukture projekti = projektet.get(i - 1);
            // Ne barazim zgjedhim te mos e marrim projektin e fundit:
            // kjo jep sjellje deterministe.
            if (projekti.kosto() <= b
                    && dp[i][b] > dp[i - 1][b]) {
                zgjedhur.add(projekti);
                b -= projekti.kosto();
                kostoPerdorur += projekti.kosto();
            }
        }
        Collections.reverse(zgjedhur);
        return new RezultatKnapsack(zgjedhur, buxheti, kostoPerdorur, dp[n][buxheti], gjendje, (long) dp.length * dp[0].length);
    }

    public static RezultatKnapsack greedy(List<Infrastrukture> projektet, int buxheti) {
        valido(projektet, buxheti);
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
        return new RezultatKnapsack(zgjedhur, buxheti, kosto, pike10, 0, 0);
    }

    private static void valido(List<Infrastrukture> projektet, int buxheti) {
        Objects.requireNonNull(projektet, "Projektet nuk mund te jene null");
        if (buxheti < 0) throw new IllegalArgumentException("Buxheti nuk mund te jete negativ");
    }

    /** Projektet e zgjedhura, buxheti dhe vlera e tyre e perbashket. */
    public record RezultatKnapsack(
            List<Infrastrukture> projektet,
            int buxheti,
            int kostoPerdorur,
            long pike10, long gjendjeDP, long qelizaDP) {

        public RezultatKnapsack(List<Infrastrukture> projektet, int buxheti, int kostoPerdorur, long pike10) {
            this(projektet, buxheti, kostoPerdorur, pike10, -1, -1);
        }

        /** Vetem payload i long[][], jo overhead i objekteve JVM. */
        public long byteDP() { return qelizaDP < 0 ? -1 : Math.multiplyExact(qelizaDP, Long.BYTES); }

        public RezultatKnapsack {
            Objects.requireNonNull(projektet, "Lista e projekteve nuk mund te jete null");
            projektet = List.copyOf(projektet);
            if (gjendjeDP < -1 || qelizaDP < gjendjeDP || (gjendjeDP == -1) != (qelizaDP == -1))
                throw new IllegalArgumentException("Statistika DP te pavlefshme");
            if (buxheti < 0 || kostoPerdorur < 0 || kostoPerdorur > buxheti || pike10 < 0) {
                throw new IllegalArgumentException("Rezultat Knapsack i pavlefshem");
            }
        }

        public double pike() {
            return pike10 / 10.0;
        }
    }
}
