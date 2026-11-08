package algoritme;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import model.Infrastrukture;

/** Knapsack 0/1 ekzakt me programim dinamik dhe rikonstruktim te projekteve. */
public final class KnapsackDP {
    private KnapsackDP() {}

    public static RezultatKnapsack zgjidh(List<Infrastrukture> projektet, int buxheti) {
        Objects.requireNonNull(projektet, "Projektet nuk mund te jene null");
        if (buxheti < 0) {
            throw new IllegalArgumentException("Buxheti nuk mund te jete negativ");
        }
        int n = projektet.size();
        // dp[i][b] = vlera maksimale duke perdorur vetem i projektet e pare,
        // me buxhet te disponueshem b. Vlerat jane pike te shumezuara me 10.
        long[][] dp = new long[n + 1][buxheti + 1];

        for (int i = 1; i <= n; i++) {
            Infrastrukture projekti = projektet.get(i - 1);
            for (int b = 0; b <= buxheti; b++) {
                long paProjektin = dp[i - 1][b];
                long meProjektin = Long.MIN_VALUE;
                if (projekti.kosto() <= b) {
                    meProjektin = dp[i - 1][b - projekti.kosto()] + projekti.pike10();
                }
                dp[i][b] = Math.max(paProjektin, meProjektin);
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
        return new RezultatKnapsack(zgjedhur, buxheti, kostoPerdorur, dp[n][buxheti]);
    }
}
