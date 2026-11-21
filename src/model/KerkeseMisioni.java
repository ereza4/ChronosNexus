package model;

import java.util.Locale;

/** Kerkese e jashtme; sasia nuk konsiderohet e derguar ose e rezervuar. */
public record KerkeseMisioni(int id, int nga, int te, String lloji, long sasia,
        double afatiOre, int rendesia) {
    public KerkeseMisioni {
        if (id <= 0 || nga <= 0 || te <= 0 || nga == te || lloji == null
                || lloji.isBlank() || sasia <= 0 || !Double.isFinite(afatiOre)
                || afatiOre <= 0 || rendesia < 0 || rendesia > 10)
            throw new IllegalArgumentException("Kerkese misioni e pavlefshme");
        lloji = lloji.trim().toUpperCase(Locale.ROOT);
    }
}
