package algoritme;

import graf.Graf;
import model.Planet;
import model.ResursPlanet;
import java.util.*;
import java.math.BigInteger;

/** Model hipotetik diskret: humbje ditore nga mungesa e ushqimit, ujit ose energjise. */
public final class ModelCivilizimi {
    public record Konfigurim(double humbjeMaksDitore) {
        public Konfigurim {
            if (!Double.isFinite(humbjeMaksDitore) || humbjeMaksDitore < 0 || humbjeMaksDitore > 1)
                throw new IllegalArgumentException("Norme demografike e pavlefshme");
        }
    }
    public record Rezultat(long fillestare, long perfundimtare, int dite,
            Map<Integer, Long> popullsia, int planeteMeResurseKritike,
            long hyrjePopullsie, long daljePopullsie) {
        public Rezultat(long fillestare, long perfundimtare, int dite,
                Map<Integer, Long> popullsia, int planeteMeResurseKritike) {
            this(fillestare, perfundimtare, dite, popullsia, planeteMeResurseKritike, 0, 0);
        }
        public Rezultat {
            popullsia = Map.copyOf(popullsia);
            if (fillestare < 0 || perfundimtare < 0 || hyrjePopullsie < 0 || daljePopullsie < 0
                    || Math.addExact(perfundimtare, daljePopullsie) > Math.addExact(fillestare, hyrjePopullsie))
                throw new IllegalArgumentException("Bilanc demografik i pavlefshem");
        }
        public long humbje() { return Math.addExact(fillestare, hyrjePopullsie) - daljePopullsie - perfundimtare; }
        /** Vetem humbjet e modeluara: daljet e jashtme nuk klasifikohen si vdekje. */
        public double mbijetesa() {
            long gjithsej = Math.addExact(fillestare, hyrjePopullsie);
            return gjithsej == 0 ? 0 : Math.addExact(perfundimtare, daljePopullsie) / (double) gjithsej;
        }
    }
    private final Konfigurim konfigurim;
    private final Map<Integer, Long> fillestare = new LinkedHashMap<>(), aktuale = new LinkedHashMap<>();
    private final Map<String, Long> konsumBaze = new HashMap<>();
    private final Set<Integer> kritike = new HashSet<>();
    private final Map<Integer, Double> fraksione = new HashMap<>();
    private final long total;
    private int dite;
    private long hyrje, dalje;
    ModelCivilizimi(Graf graf, Konfigurim konfigurim) {
        this.konfigurim = konfigurim;
        long t = 0;
        for (Planet p : graf.planetet()) {
            fillestare.put(p.id(), p.popullsia()); aktuale.put(p.id(), p.popullsia());
            t = Math.addExact(t, p.popullsia());
        }
        total = t;
        for (ResursPlanet r : graf.resurset()) {
            konsumBaze.put(r.idPlaneti()+":"+r.lloji(), r.konsumiDitor());
            if (kritik(r.lloji()) && r.konsumiDitor() > 0) kritike.add(r.idPlaneti());
        }
    }
    void ndryshoPopullsi(int id, long eRe) {
        Long eVjeter = aktuale.get(id);
        if (eVjeter == null || eRe < 0) throw new IllegalArgumentException("Popullsi e pavlefshme");
        if (eRe > eVjeter) {
            long h = Math.addExact(hyrje, eRe - eVjeter);
            Math.addExact(total, h);
            hyrje = h;
        } else dalje = Math.addExact(dalje, eVjeter - eRe);
        aktuale.put(id, eRe);
        if (eRe == 0) fraksione.remove(id);
    }
    void shtoVendndodhje(Planet p, List<ResursPlanet> resurset) {
        if (aktuale.containsKey(p.id())) throw new IllegalArgumentException("Nyje ekzistuese");
        long h = Math.addExact(hyrje, p.popullsia());
        Math.addExact(total, h);
        hyrje = h;
        fillestare.put(p.id(), p.popullsia());
        aktuale.put(p.id(), p.popullsia());
        for (ResursPlanet r : resurset) {
            konsumBaze.put(r.idPlaneti()+":"+r.lloji(), r.konsumiDitor());
            if (kritik(r.lloji()) && r.konsumiDitor() > 0) kritike.add(p.id());
        }
    }
    static boolean kritik(String lloj) { return Set.of("USHQIM", "UJE", "ENERGJI").contains(lloj); }
    Planet planet(Planet p) { return new Planet(p.id(), p.x(), p.y(), aktuale.get(p.id()), p.teknologjia(), p.mbrojtja(), p.rendesiaStrategjike(), p.lloji()); }
    long konsum(ResursPlanet r) {
        long baza = konsumBaze.get(r.idPlaneti()+":"+r.lloji()), p0 = fillestare.get(r.idPlaneti()), p = aktuale.get(r.idPlaneti());
        if (p0 == 0 || p == p0) return baza;
        // Ceil ruan kerkesen minimale kur popullsia eshte ende pozitive.
        return BigInteger.valueOf(baza).multiply(BigInteger.valueOf(p)).add(BigInteger.valueOf(p0-1)).divide(BigInteger.valueOf(p0)).longValueExact();
    }
    void mbyllDiten(Map<Integer, Double> mungesat) {
        dite++;
        for (var e : aktuale.entrySet()) {
            long p = e.getValue();
            double humbje = p * konfigurim.humbjeMaksDitore() * mungesat.getOrDefault(e.getKey(), 0.0) + fraksione.getOrDefault(e.getKey(), 0.0);
            long h = Math.min(p, (long) humbje);
            e.setValue(p-h);
            fraksione.put(e.getKey(), p == h ? 0 : humbje-h);
        }
    }
    Rezultat rezultat() {
        long p = 0; for (long n : aktuale.values()) p = Math.addExact(p,n);
        return new Rezultat(total,p,dite,aktuale,kritike.size(),hyrje,dalje);
    }
}
