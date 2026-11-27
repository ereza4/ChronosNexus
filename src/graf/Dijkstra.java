package graf;

import algoritme.KostoRruges;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.PriorityQueue;
import java.util.Set;
import model.Rruge;

/** Dijkstra per graf te drejtuar me kosto jonegative dhe PriorityQueue. */
public final class Dijkstra {
    // Nje hyrje ne radhen me perparesi: planet + kostoja e njohur.
    private record Gjendje(int planet, double kosto) { }

    private Dijkstra() { }

    /** Kerkimi standard perdor ndalim te hershem. */
    public static RezultatRruge gjejRrugen(Graf graf, int nga, int te,
            KostoRruges.Profili profili) {
        return gjejRrugen(graf, nga, te, profili, true);
    }

    /** Varianti pa ndalim sherben si baze krahasimi ne eksperimente.
     * Te dy variantet perdorin te njejtin implementim dhe te njejtat pesha.
     */
    public static RezultatRruge gjejRrugen(Graf graf, int nga, int te,
            KostoRruges.Profili profili, boolean ndalimIHershem) {
        return gjejRrugen(graf, nga, te, profili, ndalimIHershem, r -> true);
    }

    /** Filtrim i skajeve pa kopjuar graf-in; predikati duhet te mbetet stabil gjate kerkimit. */
    public static RezultatRruge gjejRrugen(Graf graf, int nga, int te,
            KostoRruges.Profili profili, boolean ndalimIHershem,
            java.util.function.Predicate<Rruge> lejohet) {
        Objects.requireNonNull(lejohet, "Filtri nuk mund te jete null");
        Objects.requireNonNull(graf, "Grafi nuk mund te jete null");
        Objects.requireNonNull(profili, "Profili nuk mund te jete null");
        if (graf.gjejPlanet(nga) == null || graf.gjejPlanet(te) == null) {
            throw new IllegalArgumentException("Planeti burim ose destinacion nuk ekziston");
        }

        Map<Integer, Double> dist = new HashMap<>();
        Map<Integer, Rruge> paraardhesi = new HashMap<>();
        Set<Integer> perfunduar = new HashSet<>();

        PriorityQueue<Gjendje> radha = new PriorityQueue<>(
                Comparator.comparingDouble(Gjendje::kosto)
                        .thenComparingInt(Gjendje::planet));

        dist.put(nga, 0.0);
        radha.add(new Gjendje(nga, 0.0));
        int nyjeEksploruara = 0;

        while (!radha.isEmpty()) {
            Gjendje aktuale = radha.poll();
            int u = aktuale.planet();
            // Te njejtin planet mund ta fusim disa here me kosto te ndryshme.
            // E perpunojme vetem nje here, me koston me te vogel.
            if (!perfunduar.add(u)) continue;
            nyjeEksploruara++;

            // Ndalim i hershem: destinacioni tashme ka koston minimale.
            if (ndalimIHershem && u == te) break;

            for (Rruge rruge : graf.rrugetNga(u)) {
                if (!rruge.disponueshme() || !lejohet.test(rruge)) continue;

                double kostoRe = dist.get(u) + KostoRruges.llogarit(rruge, profili);
                int v = rruge.te();
                if (!perfunduar.contains(v)
                        && kostoRe < dist.getOrDefault(v, Double.POSITIVE_INFINITY)) {
                    dist.put(v, kostoRe);
                    paraardhesi.put(v, rruge);
                    radha.add(new Gjendje(v, kostoRe));
                }
            }
        }

        if (!perfunduar.contains(te)) {
            return RezultatRruge.paRruge(nyjeEksploruara);
        }

        // Rikonstrukto rrugen duke e ndjekur nga destinacioni drejt burimit.
        List<Integer> planetet = new ArrayList<>();
        List<Integer> idRrugeve = new ArrayList<>();
        double distanca = 0, koha = 0, karburanti = 0, besueshmeria = 1;
        int aktual = te;
        planetet.add(aktual);
        while (aktual != nga) {
            Rruge rruge = paraardhesi.get(aktual);
            if (rruge == null) {
                throw new IllegalStateException("Nuk u rikonstruktua rruga");
            }
            idRrugeve.add(rruge.id());
            distanca += rruge.distanca();
            koha += rruge.koha();
            karburanti += rruge.karburanti();
            // Per produktin e besueshmerive supozojme deshtime te pavarura.
            besueshmeria *= rruge.besueshmeria();
            aktual = rruge.nga();
            planetet.add(aktual);
        }
        Collections.reverse(planetet);
        Collections.reverse(idRrugeve);
        return new RezultatRruge(planetet, idRrugeve, dist.get(te),
                distanca, koha, karburanti, besueshmeria, nyjeEksploruara);
    }

    /**
     * Rruga e gjetur dhe matjet e saj. Nese rruga nuk ekziston,
     * planetet/idRrugeve jane bosh dhe kostoja eshte +Infinity.
     */
    public record RezultatRruge(
            List<Integer> planetet,
            List<Integer> idRrugeve,
            double kosto,
            double distanca,
            double koha,
            double karburanti,
            double besueshmeria,
            int nyjeEksploruara) {

        public RezultatRruge {
            planetet = List.copyOf(planetet);
            idRrugeve = List.copyOf(idRrugeve);
        }

        public boolean uGjet() {
            return !planetet.isEmpty();
        }

        public static RezultatRruge paRruge(int nyjeEksploruara) {
            return new RezultatRruge(List.of(), List.of(),
                    Double.POSITIVE_INFINITY, 0, 0, 0, 0, nyjeEksploruara);
        }
    }
}
