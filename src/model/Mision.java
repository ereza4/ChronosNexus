package model;

/** Mision i prejardhur nga nje plan transferimi; nuk eshte dergese e kryer. */
public record Mision(int id, PlanTransferimi transferimi, int rendesia,
        double afatiOre, boolean afatStrikt) {
    public Mision {
        if (id <= 0 || transferimi == null || rendesia < 0 || rendesia > 10
                || !Double.isFinite(afatiOre) || afatiOre <= 0) {
            throw new IllegalArgumentException("Mision i pavlefshem");
        }
    }

    /** Heuristike: rendesia strategjike / koha e mbetur (ne ore). */
    public double prioritet(double oraAktuale) {
        if (!Double.isFinite(oraAktuale) || oraAktuale < 0) {
            throw new IllegalArgumentException("Ora aktuale e pavlefshme");
        }
        return rendesia / Math.max(1.0, afatiOre - oraAktuale);
    }
}
