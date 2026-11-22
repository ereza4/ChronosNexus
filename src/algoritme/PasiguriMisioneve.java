package algoritme;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.SplittableRandom;
import model.CaktimMisioni;

/** Gjeneron skenare te riprodhueshme nga besueshmeria dhe nje kufi vonese. */
public final class PasiguriMisioneve {
    private PasiguriMisioneve() { }

    /** Cdo ID ka rrjedhe te pavarur, ndaj renditja e caktimeve nuk ndryshon skenarin. */
    public static Map<Integer, NdikimPasigurie> gjenero(
            List<CaktimMisioni> caktimet, long seed, double vonesaMaksOre) {
        Objects.requireNonNull(caktimet, "Caktimet mungojne");
        if (!Double.isFinite(vonesaMaksOre) || vonesaMaksOre < 0)
            throw new IllegalArgumentException("Vonesa maksimale e pavlefshme");
        Map<Integer, NdikimPasigurie> r = new HashMap<>();
        for (CaktimMisioni c : caktimet) {
            if (c == null) throw new IllegalArgumentException("Caktim null");
            int id = c.mision().id();
            SplittableRandom random = new SplittableRandom(seed ^ (0x9E3779B97F4A7C15L * id));
            boolean deshton = random.nextDouble() >= c.besueshmeriaTotale();
            double vonesa = random.nextDouble() * vonesaMaksOre;
            if (r.putIfAbsent(id, new NdikimPasigurie(vonesa, deshton)) != null)
                throw new IllegalArgumentException("ID misioni e perseritur");
        }
        return Map.copyOf(r);
    }
}
