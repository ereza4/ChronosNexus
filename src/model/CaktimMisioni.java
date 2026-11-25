package model;

/** Caktim dhe orar i PROPOZUAR. Nuk ndryshon karburantin ose stokun real. */
public record CaktimMisioni(
        Mision mision, int idAnije, double nisjeOre, double mberritjeOre,
        double karburantPerdorur, double kostoOperative, double besueshmeriaTotale,
        Ripozicionim ripozicionim) {
    /** Udhetimi bosh para marrjes se ngarkeses; ora eshte absolute ne plan. */
    public record Ripozicionim(int nga, java.util.List<Integer> idRrugeve,
            double oraMarrjes, double karburant, double kosto, double besueshmeria) {
        public Ripozicionim {
            idRrugeve = java.util.List.copyOf(idRrugeve);
            if (nga <= 0 || idRrugeve.isEmpty() || idRrugeve.stream().anyMatch(i -> i <= 0)
                    || !Double.isFinite(oraMarrjes) || oraMarrjes < 0
                    || !Double.isFinite(karburant) || karburant < 0
                    || !Double.isFinite(kosto) || kosto < 0
                    || !Double.isFinite(besueshmeria) || besueshmeria < 0 || besueshmeria > 1)
                throw new IllegalArgumentException("Ripozicionim i pavlefshem");
        }
    }
    public CaktimMisioni(Mision mision, int idAnije, double nisjeOre, double mberritjeOre,
            double karburantPerdorur, double kostoOperative, double besueshmeriaTotale) {
        this(mision, idAnije, nisjeOre, mberritjeOre, karburantPerdorur,
                kostoOperative, besueshmeriaTotale, null);
    }
    public int planetiNisjes() {
        return ripozicionim == null ? mision.transferimi().nga() : ripozicionim.nga();
    }
    public java.util.List<Integer> idRrugeveTeUdhetimit() {
        if (ripozicionim == null) return mision.transferimi().idRrugeve();
        var lista = new java.util.ArrayList<>(ripozicionim.idRrugeve());
        lista.addAll(mision.transferimi().idRrugeve());
        return java.util.List.copyOf(lista);
    }
    public CaktimMisioni {
        if (mision == null || idAnije <= 0 || !Double.isFinite(nisjeOre)
                || !Double.isFinite(mberritjeOre) || nisjeOre < 0
                || mberritjeOre <= nisjeOre
                || !Double.isFinite(karburantPerdorur) || karburantPerdorur < 0
                || !Double.isFinite(kostoOperative) || kostoOperative < 0
                || !Double.isFinite(besueshmeriaTotale)
                || besueshmeriaTotale < 0 || besueshmeriaTotale > 1
                || (ripozicionim != null && (ripozicionim.nga() == mision.transferimi().nga()
                    || ripozicionim.oraMarrjes() <= nisjeOre || ripozicionim.oraMarrjes() >= mberritjeOre
                    || ripozicionim.karburant() > karburantPerdorur || ripozicionim.kosto() > kostoOperative))) {
            throw new IllegalArgumentException("Caktim i pavlefshem");
        }
    }
}
