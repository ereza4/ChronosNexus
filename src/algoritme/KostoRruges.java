package algoritme;

import java.util.Objects;
import model.Rruge;

/**
 * Kosto e peshuar e nje rruge. Konstante fikse normalizimi, jo maksimumet
 * e grafit: keshtu ndryshimi i nje rruge nuk ndryshon koston e te tjerave.
 */
public final class KostoRruges {
    public enum Profili {
        EMERGJENCE(0.10, 0.10, 0.50, 0.30),
        FURNIZIM(0.20, 0.20, 0.40, 0.20),
        NORMAL(0.30, 0.50, 0.10, 0.10);

        private final double wDistance;
        private final double wKarburant;
        private final double wKohe;
        private final double wRrezik;

        Profili(double wDistance, double wKarburant, double wKohe, double wRrezik) {
            this.wDistance = wDistance;
            this.wKarburant = wKarburant;
            this.wKohe = wKohe;
            this.wRrezik = wRrezik;
        }
    }

    // Keto nuk ndryshojne kur ndryshon galaktika.
    public static final double DISTANCA_BAZE = 10.0;
    public static final double KARBURANTI_BAZE = 20.0;
    public static final double KOHA_BAZE = 10.0;
    public static final double PENALITETI_DESHTIMIT = 0.20;

    private KostoRruges() { }

    public static double llogarit(Rruge rruge, Profili profili) {
        Objects.requireNonNull(rruge, "Rruga nuk mund te jete null");
        Objects.requireNonNull(profili, "Profili nuk mund te jete null");
        return profili.wDistance * (rruge.distanca() / DISTANCA_BAZE)
                + profili.wKarburant * (rruge.karburanti() / KARBURANTI_BAZE)
                + profili.wKohe * (rruge.koha() / KOHA_BAZE)
                + profili.wRrezik * rruge.rreziku()
                + PENALITETI_DESHTIMIT * (1.0 - rruge.besueshmeria());
    }
}
