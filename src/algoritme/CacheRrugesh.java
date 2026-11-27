package algoritme;

import graf.Dijkstra;
import graf.Graf;
import graf.Dijkstra.RezultatRruge;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/**
 * Cache per rrugen me kosto minimale (jo per realizueshmerine e transferimit).
 * Indeksi i kundert: ID skaji -> kerkesat qe e perdorin ne rrugen optimale.
 * Ruhet edhe rezultati pa rruge; ai invalidohet kur grafi mund te permiresohet.
 */
public final class CacheRrugesh {
    public record Celes(int nga, int te, KostoRruges.Profili profili) {
        public Celes {
            if (nga <= 0 || te <= 0 || profili == null)
                throw new IllegalArgumentException("Celes rruge i pavlefshem");
        }
    }
    public record Statistika(long hits, long misses, long nyjeEksploruara,
                             int hyrjeNeCache) { }
    public record Invalidim(int numri, boolean global) { }

    private Graf graf;
    private final Map<Celes, RezultatRruge> ruajtur = new LinkedHashMap<>();
    private final Map<Integer, Set<Celes>> perdoruesitESkajit = new HashMap<>();
    private long hits, misses, nyjeEksploruara;

    public CacheRrugesh(Graf graf) {
        this.graf = Objects.requireNonNull(graf, "Grafi mungon");
    }

    public RezultatRruge kerko(int nga, int te, KostoRruges.Profili profili) {
        Celes c = new Celes(nga, te, profili);
        RezultatRruge ekziston = ruajtur.get(c);
        if (ekziston != null) {
            hits++;
            return ekziston;
        }
        RezultatRruge gjetur = Dijkstra.gjejRrugen(graf, nga, te, profili);
        misses++;
        nyjeEksploruara += gjetur.nyjeEksploruara();
        ruajtur.put(c, gjetur);
        for (int id : gjetur.idRrugeve())
            perdoruesitESkajit.computeIfAbsent(id, k -> new HashSet<>()).add(c);
        return gjetur;
    }

    /**
     * Thirret VETEM nga kontrolluesi i ngjarjeve, pas ndertimit te grafit te ri.
     * Nese skaji u be me i lire / i disponueshem, ose u shtua: global.
     * Nese u bllokua ose u shtrenjtua: vetem rruget qe e perdornin.
     * Kapaciteti nuk hyn ne Dijkstra; planet e transportit kontrollohen vecmas.
     */
    public Invalidim perditesoGraf(Graf iRi, int idSkaji, boolean global) {
        Objects.requireNonNull(iRi, "Grafi i ri mungon");
        int invaliduar;
        if (global) {
            invaliduar = ruajtur.size();
            ruajtur.clear();
            perdoruesitESkajit.clear();
        } else {
            Set<Celes> prekura = Set.copyOf(
                    perdoruesitESkajit.getOrDefault(idSkaji, Set.of()));
            invaliduar = prekura.size();
            for (Celes c : prekura) hiq(c);
        }
        graf = iRi;
        return new Invalidim(invaliduar, global);
    }

    private void hiq(Celes c) {
        RezultatRruge eVjeter = ruajtur.remove(c);
        if (eVjeter == null) return;
        for (int id : eVjeter.idRrugeve()) {
            Set<Celes> celesat = perdoruesitESkajit.get(id);
            if (celesat != null) {
                celesat.remove(c);
                if (celesat.isEmpty()) perdoruesitESkajit.remove(id);
            }
        }
    }

    public Statistika statistika() {
        return new Statistika(hits, misses, nyjeEksploruara, ruajtur.size());
    }
}
