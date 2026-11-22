package algoritme;

import java.util.Map;

/** Rezultat faktik i simulimit, i ndare nga rezultatet e planifikimit. */
public record RezultatEkzekutimi(Map<Integer, String> statuset,
        Map<Integer, String> arsyet, Map<String, Long> stokuFinal,
        long njesiDorezuara, long njesiHumbura,
        double karburantPerdorur, double kostoOperative, double oraFundit) {
    public RezultatEkzekutimi {
        statuset = Map.copyOf(statuset);
        arsyet = Map.copyOf(arsyet);
        stokuFinal = Map.copyOf(stokuFinal);
    }
    public long numero(String status) {
        return statuset.values().stream().filter(status::equals).count();
    }
}
