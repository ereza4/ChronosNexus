package model;

import java.util.Locale;

/** Ngjarje te mbeshtetura nga Faza 6. Nuk ndryshon vete gjendjen. */
public record NgjarjeGalaktike(Tipi tipi, int idRruge, Rruge rrugeRe,
        int idAnije, int idPlaneti, String llojiResursi, long prodhimIRi) {
    public enum Tipi {
        BLLOKO_RRUGE, HAP_RRUGE, PERDITESO_RRUGE, SHTO_RRUGE,
        PRISH_ANIJE,
        NDRYSHO_PRODHIM
    }

    public NgjarjeGalaktike {
        if (tipi == null) throw new IllegalArgumentException("Lloji i ngjarjes mungon");
        switch (tipi) {
            case BLLOKO_RRUGE, HAP_RRUGE -> {
                if (idRruge <= 0) throw new IllegalArgumentException("ID rruge e pavlefshme");
            }
            case PERDITESO_RRUGE, SHTO_RRUGE -> {
                if (rrugeRe == null || idRruge != rrugeRe.id())
                    throw new IllegalArgumentException("Rruga e re nuk perputhet me ID-ne");
            }
            case PRISH_ANIJE -> {
                if (idAnije <= 0) throw new IllegalArgumentException("ID anije e pavlefshme");
            }
            case NDRYSHO_PRODHIM -> {
                if (idPlaneti <= 0 || llojiResursi == null || llojiResursi.isBlank()
                        || prodhimIRi < 0)
                    throw new IllegalArgumentException("Prodhimi ose resursi i pavlefshem");
                llojiResursi = llojiResursi.trim().toUpperCase(Locale.ROOT);
            }
        }
    }

    public static NgjarjeGalaktike blloko(int id) {
        return new NgjarjeGalaktike(Tipi.BLLOKO_RRUGE, id, null, 0, 0, null, 0);
    }
    public static NgjarjeGalaktike hap(int id) {
        return new NgjarjeGalaktike(Tipi.HAP_RRUGE, id, null, 0, 0, null, 0);
    }
    public static NgjarjeGalaktike perditeso(Rruge r) {
        if (r == null) throw new IllegalArgumentException("Rruga mungon");
        return new NgjarjeGalaktike(Tipi.PERDITESO_RRUGE, r.id(), r, 0, 0, null, 0);
    }
    public static NgjarjeGalaktike shto(Rruge r) {
        if (r == null) throw new IllegalArgumentException("Rruga mungon");
        return new NgjarjeGalaktike(Tipi.SHTO_RRUGE, r.id(), r, 0, 0, null, 0);
    }
    public static NgjarjeGalaktike prishAnije(int id) {
        return new NgjarjeGalaktike(Tipi.PRISH_ANIJE, 0, null, id, 0, null, 0);
    }
    public static NgjarjeGalaktike ndryshoProdhim(int planet, String resurs, long prodhim) {
        return new NgjarjeGalaktike(Tipi.NDRYSHO_PRODHIM, 0, null, 0, planet, resurs, prodhim);
    }
}
