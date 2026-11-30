package model;

import java.util.List;
import java.util.Objects;

/** Ngjarje me kohe logjike; ekziston saktesisht nje veprim per rresht. */
public record NgjarjeKohore(double ora, NgjarjeGalaktike ndryshim,
        KerkeseMisioni misionUrgjent, NdryshimVendndodhjeje vendndodhje) {
    public sealed interface NdryshimVendndodhjeje permits Popullsi, VendndodhjeRe { }

    public record Popullsi(int idPlaneti, long popullsia) implements NdryshimVendndodhjeje {
        public Popullsi {
            if (idPlaneti <= 0 || popullsia < 0)
                throw new IllegalArgumentException("ID ose popullsi e pavlefshme");
        }
    }

    public record VendndodhjeRe(Planet nyja, List<ResursPlanet> resurset,
            List<Rruge> rruget) implements NdryshimVendndodhjeje {
        public VendndodhjeRe {
            Objects.requireNonNull(nyja, "Nyja mungon");
            resurset = List.copyOf(resurset);
            rruget = List.copyOf(rruget);
            if (resurset.stream().anyMatch(r -> r.idPlaneti() != nyja.id())
                    || resurset.stream().map(ResursPlanet::lloji).distinct().count() != resurset.size()
                    || rruget.stream().anyMatch(r -> r.nga() != nyja.id() && r.te() != nyja.id())
                    || rruget.stream().map(Rruge::id).distinct().count() != rruget.size())
                throw new IllegalArgumentException("Resurse ose lidhje te pavlefshme te nyjes se re");
        }
    }

    public NgjarjeKohore(double ora, NgjarjeGalaktike ndryshim, KerkeseMisioni misionUrgjent) {
        this(ora, ndryshim, misionUrgjent, null);
    }

    public NgjarjeKohore {
        int veprime = (ndryshim == null ? 0 : 1) + (misionUrgjent == null ? 0 : 1)
                + (vendndodhje == null ? 0 : 1);
        if (!Double.isFinite(ora) || ora < 0 || veprime != 1)
            throw new IllegalArgumentException("Kohe ose veprim i pavlefshem");
    }

    public String tipi() {
        if (ndryshim != null) return ndryshim.tipi().name();
        if (misionUrgjent != null) return "MISION_URGJENT";
        return vendndodhje instanceof Popullsi ? "NDRYSHO_POPULLSI" : "SHTO_VENDNDODHJE";
    }
}
