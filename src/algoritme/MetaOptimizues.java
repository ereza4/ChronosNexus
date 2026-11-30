package algoritme;

import graf.Graf;
import java.util.*;
import model.*;

/** Politike deterministe, e kufizuar; numeruesit jane per nje simulim. */
public final class MetaOptimizues {
    private final long kufiDP;
    private final Map<String, Long> vendime = new TreeMap<>();
    public MetaOptimizues(long kufiMiB) {
        if (kufiMiB < 0 || kufiMiB > 2048) throw new IllegalArgumentException("Kufi DP i pavlefshem (0..2048 MiB)");
        kufiDP = kufiMiB * 1048576L;
    }
    void sheno(String vendim) { vendime.merge(vendim, 1L, Math::addExact); }
    public Map<String, Long> vendimet() { return Collections.unmodifiableMap(new TreeMap<>(vendime)); }
    public Knapsack.RezultatKnapsack investo(List<Infrastrukture> p, int b) {
        if (b < 0) throw new IllegalArgumentException("Buxhet negativ");
        long r = (long)p.size()+1, c = (long)b+1;
        // Kufiri ekzistues plus buxhet konservativ per payload dhe overhead.
        long q = r*c;
        boolean dp = q <= 8_000_000L && q*8 + r*32 + 32 <= kufiDP;
        sheno(dp ? "DP:brenda_kufirit" : "GREEDY:kufi_tabele");
        return dp ? Knapsack.dp(p,b) : Knapsack.greedy(p,b);
    }
    public boolean urgjence(Graf g, int h, int rez) {
        boolean u = ParashikimResursesh.llogarit(g,h,rez).stream().anyMatch(p -> p.mungesa()>0 && p.diteDeriNenRezerve() <= rez);
        sheno(u ? "RESURSE_URGJENCE:rezerva" : "RESURSE_BAZE:pa_alarm");
        return u;
    }
    public boolean prioritet(int transfere, List<KerkeseMisioni> k, int anije) {
        boolean p = transfere + (long) k.size() > anije || k.stream().anyMatch(x -> x.prioriteti()>0 || x.afatiOre()<=24);
        sheno(p ? "MISIONE_PRIORITET:konkurrence_ose_afat" : "MISIONE_RADHE:pa_konkurrence");
        return p;
    }
    public KostoRruges.Profili profili(KerkeseMisioni k) {
        var p = k.prioriteti()>=7 || k.afatiOre()<=24 ? KostoRruges.Profili.EMERGJENCE : k.rendesia()>=5 ? KostoRruges.Profili.FURNIZIM : KostoRruges.Profili.NORMAL;
        sheno("RRUGE_"+p+":afat_prioritet_rendesi"); return p;
    }
}
