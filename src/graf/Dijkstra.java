package graf;

import algoritme.KostoRruges;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import model.Rruge;

/** Dijkstra per graf te drejtuar me kosto jonegative dhe heap te indeksuar. */
public final class Dijkstra {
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

        return graf.indeksDijkstra().gjej(nga, te, profili, ndalimIHershem, lejohet);
    }

    /** Heap i indeksuar i perbashket per kerkimin para/mbrapa; ID-te jane renditur. */
    public static final class Heap {
        private final int[] nyje, poz;
        private final double[] dist;
        private int size;
        public Heap(double[] dist) {
            this.dist = dist; nyje = new int[dist.length]; poz = new int[dist.length];
            pastro();
        }
        private void pastro() { Arrays.fill(poz, -1); size = 0; }
        public boolean bosh() { return size == 0; }
        public int kreu() { return nyje[0]; }
        private boolean para(int a, int b) {
            int c = Double.compare(dist[a], dist[b]);
            return c < 0 || (c == 0 && a < b);
        }
        private void vendos(int i, int v) { nyje[i] = v; poz[v] = i; }
        public void ul(int v) {
            int i = poz[v]; if (i < 0) i = size++;
            while (i > 0) {
                int p = (i - 1) / 2;
                if (!para(v, nyje[p])) break;
                vendos(i, nyje[p]); i = p;
            }
            vendos(i, v);
        }
        public int hiq() {
            int v = nyje[0], fund = nyje[--size]; poz[v] = -1;
            if (size > 0) {
                int i = 0;
                while (i < size / 2) {
                    int f = 2 * i + 1;
                    if (f + 1 < size && para(nyje[f+1], nyje[f])) f++;
                    if (!para(nyje[f], fund)) break;
                    vendos(i, nyje[f]); i = f;
                }
                vendos(i, fund);
            }
            return v;
        }
    }

    // Indeksi i topologjise (CSR) rindertohet vetem kur Graf shton nje planet/rruge.
    // Rendi i skajeve dalese ruhet si ne graf; indekset e nyjeve renditen sipas ID-se.
    static final class Indeks {
        final int[] ids, fillimi, destinacioni, burimi;
        final Rruge[] skajet;
        final Map<Integer, Integer> indeksi = new HashMap<>();
        final double[][] peshat = new double[KostoRruges.Profili.values().length][];
        final Pune pune;
        boolean nePerdorim;
        Indeks(Graf graf) {
            ids = graf.planetet().stream().mapToInt(model.Planet::id).sorted().toArray();
            for (int i = 0; i < ids.length; i++) indeksi.put(ids[i], i);
            fillimi = new int[ids.length + 1];
            int nr = 0;
            for (int i = 0; i < ids.length; i++) {
                fillimi[i] = nr;
                for (Rruge r : graf.rrugetNga(ids[i])) if (r.disponueshme()) nr++;
            }
            fillimi[ids.length] = nr;
            skajet = new Rruge[nr]; destinacioni = new int[nr]; burimi = new int[nr];
            for (int i = 0; i < ids.length; i++) {
                int j = fillimi[i];
                for (Rruge r : graf.rrugetNga(ids[i])) if (r.disponueshme()) {
                    skajet[j] = r; destinacioni[j] = indeksi.get(r.te()); burimi[j++] = i;
                }
            }
            pune = new Pune(ids.length);
        }
        private double[] peshat(KostoRruges.Profili profili) {
            int p = profili.ordinal();
            if (peshat[p] == null) {
                double[] v = new double[skajet.length];
                for (int i = 0; i < v.length; i++) v[i] = KostoRruges.llogarit(skajet[i], profili);
                peshat[p] = v;
            }
            return peshat[p];
        }
        // Hapesira e punes riperdoret; nje predikat qe therrret perseri Dijkstra
        // merr hapesire te vecante (nuk prish kerkimin e jashtem).
        synchronized RezultatRruge gjej(int nga, int te, KostoRruges.Profili profili,
                boolean ndalimIHershem, java.util.function.Predicate<Rruge> lejohet) {
            if (nePerdorim) return gjejMePune(nga, te, profili, ndalimIHershem, lejohet, new Pune(ids.length));
            nePerdorim = true;
            try { return gjejMePune(nga, te, profili, ndalimIHershem, lejohet, pune); }
            finally { nePerdorim = false; }
        }
        private RezultatRruge gjejMePune(int nga, int te, KostoRruges.Profili profili,
                boolean ndalimIHershem, java.util.function.Predicate<Rruge> lejohet, Pune p) {
            int burim = indeksi.get(nga), fund = indeksi.get(te), nyjeEksploruara = 0;
            double[] dist = p.dist, pesha = peshat(profili);
            Arrays.fill(dist, Double.POSITIVE_INFINITY);
            Arrays.fill(p.perfunduar, false);
            p.radha.pastro(); dist[burim] = 0; p.radha.ul(burim);
            while (!p.radha.bosh()) {
                int u = p.radha.hiq(); p.perfunduar[u] = true; nyjeEksploruara++;
                if (ndalimIHershem && u == fund) break;
                double du = dist[u];
                for (int j = fillimi[u], deri = fillimi[u+1]; j < deri; j++) {
                    if (!lejohet.test(skajet[j])) continue;
                    int v = destinacioni[j];
                    if (p.perfunduar[v]) continue;
                    double kostoRe = du + pesha[j];
                    if (kostoRe < dist[v]) {
                        dist[v] = kostoRe; p.paraardhesi[v] = j; p.radha.ul(v);
                    }
                }
            }
            if (!p.perfunduar[fund]) return RezultatRruge.paRruge(nyjeEksploruara);
            // Ruajme edhe rendin origjinal te mbledhjes se metrikave (mbrapa).
            List<Integer> planetet = new ArrayList<>(), idRrugeve = new ArrayList<>();
            double distanca = 0, koha = 0, karburanti = 0, besueshmeria = 1;
            int aktual = fund; planetet.add(te);
            while (aktual != burim) {
                int j = p.paraardhesi[aktual]; Rruge r = skajet[j];
                idRrugeve.add(r.id()); distanca += r.distanca(); koha += r.koha();
                karburanti += r.karburanti(); besueshmeria *= r.besueshmeria();
                aktual = this.burimi[j]; planetet.add(ids[aktual]);
            }
            Collections.reverse(planetet); Collections.reverse(idRrugeve);
            return new RezultatRruge(planetet, idRrugeve, dist[fund],
                    distanca, koha, karburanti, besueshmeria, nyjeEksploruara);
        }
    }
    private static final class Pune {
        final double[] dist;
        final int[] paraardhesi;
        final boolean[] perfunduar;
        final Heap radha;
        Pune(int n) {
            dist = new double[n]; paraardhesi = new int[n]; perfunduar = new boolean[n];
            radha = new Heap(dist);
        }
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
