package model;

/** Ngjarje me kohe logjike; ekziston saktesisht nje veprim per rresht. */
public record NgjarjeKohore(double ora, NgjarjeGalaktike ndryshim, KerkeseMisioni misionUrgjent) {
    public NgjarjeKohore {
        if (!Double.isFinite(ora) || ora < 0 || (ndryshim == null) == (misionUrgjent == null))
            throw new IllegalArgumentException("Kohe ose veprim i pavlefshem");
    }
    public String tipi() {
        return ndryshim != null ? ndryshim.tipi().name() : "MISION_URGJENT";
    }
}
