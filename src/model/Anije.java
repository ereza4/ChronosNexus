package model;

import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

/** Te dhena statike te anijes. Gjendja gjate planifikimit mbahet vecmas. */
public record Anije(
        int id, int planetiAktual, long kapacitetiNgarkeses,
        double karburantiAktual, double kapacitetiKarburantit,
        double shpejtesia, double eLireNgaOra,
        double besueshmeria, double kostoPerOre,
        Set<String> resursetLejuara) {
    public Anije {
        if (id <= 0 || planetiAktual <= 0 || kapacitetiNgarkeses <= 0
                || !Double.isFinite(karburantiAktual) || karburantiAktual < 0
                || !Double.isFinite(kapacitetiKarburantit) || kapacitetiKarburantit <= 0
                || karburantiAktual > kapacitetiKarburantit
                || !Double.isFinite(shpejtesia) || shpejtesia <= 0
                || !Double.isFinite(eLireNgaOra) || eLireNgaOra < 0
                || !Double.isFinite(besueshmeria) || besueshmeria < 0 || besueshmeria > 1
                || !Double.isFinite(kostoPerOre) || kostoPerOre < 0
                || resursetLejuara == null || resursetLejuara.isEmpty()) {
            throw new IllegalArgumentException("Te dhena te pavlefshme per anijen");
        }
        Set<String> normalizuara = new HashSet<>();
        for (String lloj : resursetLejuara) {
            if (lloj == null || lloj.isBlank()) {
                throw new IllegalArgumentException("Resurs i lejuar bosh");
            }
            normalizuara.add(lloj.trim().toUpperCase(Locale.ROOT));
        }
        resursetLejuara = Set.copyOf(normalizuara);
    }

    public boolean pranon(String lloji) {
        return resursetLejuara.contains(lloji.trim().toUpperCase(Locale.ROOT));
    }
}
