package algoritme;

import graf.Graf;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import model.Anije;
import model.CaktimMisioni;
import model.Mision;
import model.ResursPlanet;

/** Simulim determinist i nisjeve dhe mberritjeve mbi kopje te gjendjes fillestare. */
public final class SimulimEkzekutimi {
    private static final double EPS = 1e-8;
    private SimulimEkzekutimi() { }

    private record Veprim(double ora, boolean mberritje, CaktimMisioni c) { }
    private static final class GjendjeAnije {
        int planeti;
        double karburanti;
        double lireNga;
        GjendjeAnije(Anije a) {
            planeti = a.planetiAktual();
            karburanti = a.karburantiAktual();
            lireNga = a.eLireNgaOra();
        }
    }

    public static RezultatEkzekutimi ekzekuto(Graf graf, List<Anije> anijet,
            RezultatMisioneve plan, double deriNeOre) {
        return ekzekuto(graf, anijet, plan, deriNeOre, Map.of());
    }

    /** Simulon ndikime te paracaktuara per mision; Map.of() ruan Fazen 9. */
    public static RezultatEkzekutimi ekzekuto(Graf graf, List<Anije> anijet,
            RezultatMisioneve plan, double deriNeOre,
            Map<Integer, NdikimPasigurie> ndikimet) {
        Objects.requireNonNull(ndikimet, "Ndikimet mungojne");
        Objects.requireNonNull(graf, "Grafi mungon");
        Objects.requireNonNull(anijet, "Anijet mungojne");
        Objects.requireNonNull(plan, "Plani mungon");
        if (!Double.isFinite(deriNeOre) || deriNeOre < 0)
            throw new IllegalArgumentException("Ora perfundimtare e pavlefshme");

        Map<String, Long> stok = new HashMap<>();
        Map<String, Long> kapacitet = new HashMap<>();
        for (ResursPlanet r : graf.resurset()) {
            String k = r.idPlaneti() + ":" + r.lloji();
            stok.put(k, r.stoku());
            kapacitet.put(k, r.kapacitetiMagazinimit());
        }
        Map<Integer, GjendjeAnije> gjendje = new HashMap<>();
        for (Anije a : anijet) {
            if (a == null || graf.gjejPlanet(a.planetiAktual()) == null
                    || gjendje.putIfAbsent(a.id(), new GjendjeAnije(a)) != null)
                throw new IllegalArgumentException("Anije e pavlefshme ose ID e perseritur");
        }
        Map<Integer, String> status = new HashMap<>();
        Map<Integer, String> arsye = new HashMap<>();
        Set<Integer> ids = new HashSet<>();
        for (Mision m : plan.misionet()) {
            if (!ids.add(m.id())) throw new IllegalArgumentException("ID misioni e perseritur");
            if (plan.arsyetEShtyrjes().containsKey(m.id())) {
                status.put(m.id(), "SHTYRE");
                arsye.put(m.id(), plan.arsyetEShtyrjes().get(m.id()));
            } else status.put(m.id(), "CAKTUAR");
        }
        List<Veprim> veprimet = new ArrayList<>();
        Set<Integer> caktuar = new HashSet<>();
        for (var e : ndikimet.entrySet()) {
            if (e.getKey() == null || e.getValue() == null)
                throw new IllegalArgumentException("Ndikim i pavlefshem");
        }
        for (CaktimMisioni c : plan.caktimet()) {
            if (!ids.contains(c.mision().id()) || !caktuar.add(c.mision().id())
                    || plan.arsyetEShtyrjes().containsKey(c.mision().id())
                    || !gjendje.containsKey(c.idAnije()))
                throw new IllegalArgumentException("Caktim jokonsistent");
            var t = c.mision().transferimi();
            if (!stok.containsKey(t.nga() + ":" + t.lloji())
                    || !stok.containsKey(t.te() + ":" + t.lloji()))
                throw new IllegalArgumentException("Resurs i panjohur ne mision");
            veprimet.add(new Veprim(c.nisjeOre(), false, c));
            double vonesa = ndikimet.getOrDefault(c.mision().id(), NdikimPasigurie.PA_NDIKIM).vonesaOre();
            double mberritje = c.mberritjeOre() + vonesa;
            if (!Double.isFinite(mberritje))
                throw new IllegalArgumentException("Ora e mberritjes tejkalon kufirin numerik");
            veprimet.add(new Veprim(mberritje, true, c));
        }
        for (int id : ndikimet.keySet()) {
            if (!caktuar.contains(id))
                throw new IllegalArgumentException("Ndikim per mision te pacaktuar: " + id);
        }
        for (Mision m : plan.misionet()) {
            if (!plan.arsyetEShtyrjes().containsKey(m.id()) && !caktuar.contains(m.id()))
                throw new IllegalArgumentException("Mision pa caktim dhe pa shtyrje");
        }
        // Mberritjet ne nje ore procesohen para nisjeve ne po ate ore.
        veprimet.sort(Comparator.comparingDouble(Veprim::ora)
                .thenComparing(Veprim::mberritje, Comparator.reverseOrder())
                .thenComparingInt(v -> v.c().mision().id()));
        long dorezuar = 0, humbur = 0;
        double kosto = 0, karburant = 0;
        for (Veprim v : veprimet) {
            if (v.ora() > deriNeOre + EPS) break;
            CaktimMisioni c = v.c();
            int id = c.mision().id();
            var t = c.mision().transferimi();
            GjendjeAnije a = gjendje.get(c.idAnije());
            if (!v.mberritje()) {
                String nga = t.nga() + ":" + t.lloji();
                if (a.planeti != t.nga() || a.lireNga > c.nisjeOre() + EPS
                        || a.karburanti + EPS < c.karburantPerdorur()
                        || stok.get(nga) < t.sasia()) {
                    status.put(id, "SHTYRE");
                    arsye.put(id, "Nisja e pamundur ne gjendjen faktike");
                    continue;
                }
                stok.put(nga, stok.get(nga) - t.sasia());
                a.karburanti = Math.max(0, a.karburanti - c.karburantPerdorur());
                a.lireNga = c.mberritjeOre() + ndikimet.getOrDefault(id, NdikimPasigurie.PA_NDIKIM).vonesaOre();
                status.put(id, "NE_UDHETIM");
                karburant += c.karburantPerdorur();
                kosto += c.kostoOperative();
            } else if ("NE_UDHETIM".equals(status.get(id))) {
                NdikimPasigurie ndikim = ndikimet.getOrDefault(id, NdikimPasigurie.PA_NDIKIM);
                if (ndikim.deshton()) {
                    status.put(id, "DESHTUAR");
                    arsye.put(id, "Deshtim i udhetimit ne skenarin probabilistik");
                    humbur = Math.addExact(humbur, t.sasia());
                    // Anija e demtuar nuk mund te kryeje nisjet pasuese.
                    a.lireNga = Double.POSITIVE_INFINITY;
                    continue;
                }
                a.planeti = t.te();
                if (c.mision().afatStrikt() && v.ora() > c.mision().afatiOre() + EPS) {
                    status.put(id, "DESHTUAR");
                    arsye.put(id, "Afati strikt i misionit u tejkalua");
                    humbur = Math.addExact(humbur, t.sasia());
                    continue;
                }
                String te = t.te() + ":" + t.lloji();
                if (t.sasia() > kapacitet.get(te) - stok.get(te)) {
                    // Model konservativ: ngarkesa nuk mund te depozitohet dhe humbet.
                    status.put(id, "DESHTUAR");
                    arsye.put(id, "Magazina e destinacionit eshte e mbushur");
                    humbur = Math.addExact(humbur, t.sasia());
                } else {
                    stok.put(te, Math.addExact(stok.get(te), t.sasia()));
                    status.put(id, "PERFUNDUAR");
                    dorezuar = Math.addExact(dorezuar, t.sasia());
                }
            }
        }
        return new RezultatEkzekutimi(status, arsye, stok, dorezuar, humbur,
                karburant, kosto, deriNeOre);
    }
}
