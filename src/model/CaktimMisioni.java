package model;

/** Caktim dhe orar i PROPOZUAR. Nuk ndryshon karburantin ose stokun real. */
public record CaktimMisioni(
        Mision mision, int idAnije, double nisjeOre, double mberritjeOre,
        double karburantPerdorur, double kostoOperative, double besueshmeriaTotale) {
    public CaktimMisioni {
        if (mision == null || idAnije <= 0 || !Double.isFinite(nisjeOre)
                || !Double.isFinite(mberritjeOre) || nisjeOre < 0
                || mberritjeOre <= nisjeOre
                || !Double.isFinite(karburantPerdorur) || karburantPerdorur < 0
                || !Double.isFinite(kostoOperative) || kostoOperative < 0
                || !Double.isFinite(besueshmeriaTotale)
                || besueshmeriaTotale < 0 || besueshmeriaTotale > 1) {
            throw new IllegalArgumentException("Caktim i pavlefshem");
        }
    }
}
