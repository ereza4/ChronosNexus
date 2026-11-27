package algoritme;

import graf.Dijkstra;
import graf.Graf;
import graf.RezultatRruge;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Arrays;
import model.ParashikimResursi;
import model.PlanTransferimi;
import model.Planet;
import model.ResursPlanet;
import model.Rruge;

/**
 * Dy variante greedy me te NJEJTAT kufizime fizike; ndryshon renditja e nevojave.
 * Konsiderohet nisje e menjehershme (t=0). Nuk caktohen anije.
 */
public final class ShperndarjeGreedy {
    private ShperndarjeGreedy() { }

    public static RezultatShperndarjeje baze(Graf graf, int horizontDite, int diteRezerve) {
        return planifiko(graf, horizontDite, diteRezerve, false);
    }

    public static RezultatShperndarjeje meUrgjence(Graf graf, int horizontDite, int diteRezerve) {
        return planifiko(graf, horizontDite, diteRezerve, true);
    }

    private record Kandidat(ParashikimResursi burimi, RezultatRruge rruga,
                            long sasia) { }
    private record FurnizuesIRenditur(ParashikimResursi burimi, double kufiriKostos) { }
    // ID-te mund te jene te rralla: indeksi i dendur ruan rendin e ID-ve.
    private record SkajHyrje(int nga, Rruge r, double pesha) { }
    private static final class IndeksKthyer {
        final Map<Integer, Integer> indeksi = new HashMap<>();
        final List<List<SkajHyrje>> hyrjet = new ArrayList<>();
        IndeksKthyer(Graf graf) {
            int[] ids = graf.planetet().stream().mapToInt(Planet::id).sorted().toArray();
            for (int id : ids) { indeksi.put(id, hyrjet.size()); hyrjet.add(new ArrayList<>()); }
            for (Rruge r : graf.rruget()) if (r.disponueshme()) {
                hyrjet.get(indeksi.get(r.te())).add(new SkajHyrje(indeksi.get(r.nga()), r,
                        KostoRruges.llogarit(r, KostoRruges.Profili.FURNIZIM)));
            }
        }
    }
    private record KufijRrugesh(IndeksKthyer indeks, double[] dist, Rruge[] hapi, int size) {
        double kosto(int id) {
            Integer i = indeks.indeksi.get(id);
            return i == null ? Double.POSITIVE_INFINITY : dist[i];
        }
        Rruge hapiTjeter(int id) { return hapi[indeks.indeksi.get(id)]; }
    }

    // Heap i indeksuar: maksimumi nje hyrje per nyje, decrease-key O(log V).
    private static final class Heap {
        final int[] nyje, poz;
        final double[] dist;
        int size;
        Heap(double[] dist) {
            this.dist = dist; nyje = new int[dist.length]; poz = new int[dist.length];
            Arrays.fill(poz, -1);
        }
        boolean para(int a, int b) {
            int c = Double.compare(dist[a], dist[b]);
            return c < 0 || (c == 0 && a < b);
        }
        void vendos(int i, int v) { nyje[i] = v; poz[v] = i; }
        void ul(int v) {
            int i = poz[v]; if (i < 0) i = size++;
            while (i > 0) {
                int p = (i - 1) / 2;
                if (!para(v, nyje[p])) break;
                vendos(i, nyje[p]); i = p;
            }
            vendos(i, v);
        }
        int hiq() {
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

    private static KufijRrugesh kufijteDrejtMarresit(
            int marresi, IndeksKthyer indeks,
            Map<Integer, Long> kapacitetRezervuar, boolean sipasKohes) {
        int n = indeks.hyrjet.size(), nr = 0;
        double[] dist = new double[n]; Arrays.fill(dist, Double.POSITIVE_INFINITY);
        Rruge[] hapi = new Rruge[n];
        boolean[] perfunduar = new boolean[n];
        Heap radha = new Heap(dist);
        int m = indeks.indeksi.get(marresi);
        dist[m] = 0; radha.ul(m);
        while (radha.size > 0) {
            int te = radha.hiq(); perfunduar[te] = true; nr++;
            for (SkajHyrje s : indeks.hyrjet.get(te)) {
                Rruge r = s.r(); int nga = s.nga();
                if (perfunduar[nga] || kapacitetRezervuar.getOrDefault(r.id(), 0L) >= r.kapaciteti()) continue;
                double kosto = dist[te] + (sipasKohes ? r.koha() : s.pesha());
                if (kosto < dist[nga]) {
                    dist[nga] = kosto; hapi[nga] = r; radha.ul(nga);
                }
            }
        }
        return new KufijRrugesh(indeks, dist, hapi, nr);
    }

    /** Rikonstrukton rrugen optimale ne graf te drejtuar, pa kerkime shtese. */
    private static RezultatRruge rrugaNgaKufijte(int nga, int te, KufijRrugesh k,
            Graf grafAktiv, Map<Integer, Long> kapacitetRezervuar, boolean sipasKohes) {
        if (!Double.isFinite(k.kosto(nga))) return RezultatRruge.paRruge(0);
        List<Integer> planetet = new ArrayList<>();
        List<Integer> idRrugeve = new ArrayList<>();
        double distance = 0, kohe = 0, karburant = 0, besueshmeri = 1, kosto = 0;
        boolean kaBarazi = false;
        int aktual = nga;
        planetet.add(aktual);
        while (aktual != te) {
            Rruge r = k.hapiTjeter(aktual);
            if (r == null || planetet.size() > k.size())
                throw new IllegalStateException("Rruga e kthyer nuk u rikonstruktua");
            // Vetem per kerkimin sipas kostos, Dijkstra origjinal percakton
            // perfundimisht zgjedhjen, duke ruajtur semantiken e tie-break.
            for (Rruge alternativ : sipasKohes ? List.<Rruge>of() : grafAktiv.rrugetNga(aktual)) {
                if (alternativ.id() == r.id() || !alternativ.disponueshme()
                        || kapacitetRezervuar.getOrDefault(alternativ.id(), 0L)
                           >= alternativ.kapaciteti()) continue;
                double pjesa = k.kosto(alternativ.te());
                if (Double.isFinite(pjesa)
                    && Math.abs(KostoRruges.llogarit(alternativ,
                        KostoRruges.Profili.FURNIZIM) + pjesa
                        - k.kosto(aktual)) <= 1e-9) {
                    kaBarazi = true;
                    break;
                }
            }
            if (kaBarazi) break;
            planetet.add(r.te());
            idRrugeve.add(r.id());
            distance += r.distanca();
            kohe += r.koha();
            karburant += r.karburanti();
            besueshmeri *= r.besueshmeria();
            kosto += KostoRruges.llogarit(r, KostoRruges.Profili.FURNIZIM);
            aktual = r.te();
        }
        if (kaBarazi) return Dijkstra.gjejRrugen(grafAktiv, nga, te,
                KostoRruges.Profili.FURNIZIM);
        return new RezultatRruge(planetet, idRrugeve, kosto,
                distance, kohe, karburant, besueshmeri, 0);
    }

    private static RezultatShperndarjeje planifiko(
            Graf graf, int horizontDite, int diteRezerve, boolean urgjenca) {
        Objects.requireNonNull(graf, "Grafi nuk mund te jete null");
        List<ParashikimResursi> parashikimet = ParashikimResursesh.llogarit(
                graf, horizontDite, diteRezerve);
        List<ParashikimResursi> nevojat = parashikimet.stream()
                .filter(p -> p.mungesa() > 0).collect(java.util.stream.Collectors.toCollection(ArrayList::new));
        Comparator<ParashikimResursi> sipasID = Comparator
                .comparingInt((ParashikimResursi p) -> p.resurs().idPlaneti())
                .thenComparing(p -> p.resurs().lloji());
        if (urgjenca) {
            nevojat.sort(Comparator.comparingDouble(ParashikimResursi::diteDeriNenRezerve)
                    .thenComparingDouble(ParashikimResursi::diteDeriPaStok)
                    .thenComparing((ParashikimResursi p) ->
                            graf.gjejPlanet(p.resurs().idPlaneti()).rendesiaStrategjike(),
                            Comparator.reverseOrder())
                    .thenComparing(sipasID));
        } else {
            nevojat.sort(sipasID);
        }

        Map<String, Long> stokRezervuar = new HashMap<>();
        Map<Integer, Long> kapacitetRezervuar = new HashMap<>();
        Map<String, Long> mbetje = new LinkedHashMap<>();
        Map<Integer, Rruge> sipasRruges = new HashMap<>();
        IndeksKthyer hyrjet = new IndeksKthyer(graf);
        for (Rruge r : graf.rruget()) {
            sipasRruges.put(r.id(), r);
        }
        // Cache-i vlen deri sa nje rruge e re shteron kapacitetin e saj.
        // Cache LRU i kufizuar: nuk ruajme O(|V|^2) distanca ne Large/Extreme.
        Map<Integer, KufijRrugesh> kufijtePerMarres = new LinkedHashMap<>(16, .75f, true) {
            @Override protected boolean removeEldestEntry(Map.Entry<Integer, KufijRrugesh> hyrje) {
                return size() > 8;
            }
        };
        Graf grafAktiv = graf;
        List<PlanTransferimi> transferet = new ArrayList<>();
        int kerkime = 0;
        long nyje = 0, kandidate = 0, arritshem = 0;

        // Nje konsumator mund te kete disa furnizues; rezervimet ndahen mes resurseve.
        for (ParashikimResursi kerkesa : nevojat) {
            ResursPlanet marresi = kerkesa.resurs();
            long mbetur = kerkesa.mungesa();
            long ePlanifikuarPerMarrës = 0;
            KufijRrugesh kufijKohe = null;
            while (mbetur > 0) {
                // Fillimisht filtro furnizuesit qe kane stok te lire.
                // Kufijte ne graf te kthyer lejojne pruning pa ndryshuar
                // kriteret e renditjes dhe kufizimet e implementimit origjinal.
                List<FurnizuesIRenditur> furnizuesit = new ArrayList<>();
                for (ParashikimResursi burimi : parashikimet) {
                    ResursPlanet furnizuesi = burimi.resurs();
                    if (!furnizuesi.lloji().equals(marresi.lloji())
                            || furnizuesi.idPlaneti() == marresi.idPlaneti()
                            || llogaritDisponueshmeri(burimi, stokRezervuar) == 0) continue;
                    furnizuesit.add(new FurnizuesIRenditur(burimi, 0));
                }
                if (furnizuesit.isEmpty()) break;
                KufijRrugesh kufij = kufijtePerMarres.get(marresi.idPlaneti());
                if (kufij == null) {
                    kufij = kufijteDrejtMarresit(marresi.idPlaneti(), hyrjet, kapacitetRezervuar, false);
                    kufijtePerMarres.put(marresi.idPlaneti(), kufij);
                    nyje += kufij.size();
                    kerkime++; // Nje kerkese Dijkstra ne graf te kthyer.
                }
                List<FurnizuesIRenditur> teArritshem = new ArrayList<>();
                for (FurnizuesIRenditur f : furnizuesit) {
                    double kosto = kufij.kosto(f.burimi().resurs().idPlaneti());
                    if (Double.isFinite(kosto)) teArritshem.add(new FurnizuesIRenditur(f.burimi(), kosto));
                }
                teArritshem.sort(Comparator.comparingDouble(FurnizuesIRenditur::kufiriKostos)
                        .thenComparingInt(f -> f.burimi().resurs().idPlaneti()));
                arritshem += teArritshem.size();
                Kandidat meIMiri = null;
                for (FurnizuesIRenditur f : teArritshem) {
                    // Nuk mund te fitoje as ne rast te nje rruge me kosto minimale.
                    // Toleranca mbulon diferencat e rrumbullakimit ne double.
                    if (meIMiri != null && f.kufiriKostos() > meIMiri.rruga().kosto() + 1e-9) break;
                    kandidate++;
                    ParashikimResursi burimi = f.burimi();
                    ResursPlanet furnizuesi = burimi.resurs();
                    RezultatRruge rruga = rrugaNgaKufijte(furnizuesi.idPlaneti(),
                            marresi.idPlaneti(), kufij, grafAktiv, kapacitetRezervuar, false);
                    // Ne rast barazie rruga zgjidhet nga Dijkstra origjinal.
                    if (rruga.nyjeEksploruara() > 0) kerkime++;
                    nyje += rruga.nyjeEksploruara();
                    if (!rruga.uGjet()) continue;
                    if (!mbrrinNeKohe(kerkesa, rruga.koha(), horizontDite)) {
                        // Nje kerkese e kundert sipas kohes per te gjithe furnizuesit.
                        // Pesha e kostos mbetet FURNIZIM kur krahasohen kandidatet.
                        if (kufijKohe == null) {
                            kufijKohe = kufijteDrejtMarresit(marresi.idPlaneti(),
                                    hyrjet, kapacitetRezervuar, true);
                            nyje += kufijKohe.size();
                            kerkime++;
                        }
                        rruga = rrugaNgaKufijte(furnizuesi.idPlaneti(),
                                marresi.idPlaneti(), kufijKohe, grafAktiv,
                                kapacitetRezervuar, true);
                        if (rruga.nyjeEksploruara() > 0) kerkime++;
                        nyje += rruga.nyjeEksploruara();
                        if (!rruga.uGjet() || !mbrrinNeKohe(kerkesa, rruga.koha(), horizontDite)) continue;
                    }
                    long neStok = llogaritDisponueshmeri(burimi, stokRezervuar);
                    long neRruge = kapacitetiLire(rruga, sipasRruges, kapacitetRezervuar);
                    long neMagazine = hapesiraNeMberritje(
                            marresi, rruga.koha(), ePlanifikuarPerMarrës);
                    long sasia = Math.min(Math.min(mbetur, neStok), Math.min(neRruge, neMagazine));
                    if (sasia <= 0) continue;
                    if (meIMiri == null
                            || rruga.kosto() < meIMiri.rruga().kosto()
                            || (rruga.kosto() == meIMiri.rruga().kosto()
                                && (sasia > meIMiri.sasia()
                                    || (sasia == meIMiri.sasia()
                                        && furnizuesi.idPlaneti()
                                        < meIMiri.burimi().resurs().idPlaneti())))) {
                        meIMiri = new Kandidat(burimi, rruga, sasia);
                    }
                }
                if (meIMiri == null) break;
                ResursPlanet furnizuesi = meIMiri.burimi().resurs();
                RezultatRruge rruga = meIMiri.rruga();
                long sasia = meIMiri.sasia();
                transferet.add(new PlanTransferimi(furnizuesi.idPlaneti(),
                        marresi.idPlaneti(), marresi.lloji(), sasia,
                        rruga.planetet(), rruga.idRrugeve(), rruga.kosto(),
                        rruga.koha(), rruga.besueshmeria()));
                stokRezervuar.merge(meIMiri.burimi().celesi(), sasia, Math::addExact);
                boolean uShteruaRruge = false;
                for (int id : rruga.idRrugeve()) {
                    long tani = kapacitetRezervuar.merge(id, sasia, Math::addExact);
                    if (tani == sipasRruges.get(id).kapaciteti()) uShteruaRruge = true;
                }
                if (uShteruaRruge) {
                    // Vetem ndryshimi i grafit aktiv e ben cache-in te pavlefshem.
                    kufijtePerMarres.clear();
                    kufijKohe = null;
                    grafAktiv = krijoGrafMeKapacitet(graf, kapacitetRezervuar);
                }
                ePlanifikuarPerMarrës = Math.addExact(ePlanifikuarPerMarrës, sasia);
                mbetur -= sasia;
            }
            mbetje.put(kerkesa.celesi(), mbetur);
        }
        return new RezultatShperndarjeje(urgjenca ? "URGJENCE" : "BAZE",
                parashikimet, transferet, mbetje, stokRezervuar,
                kapacitetRezervuar, kerkime, nyje, kandidate, arritshem);
    }

    /** Minimumi i stokut te lire sot dhe te stoku te lire ne fund te horizontit. */
    private static long llogaritDisponueshmeri(ParashikimResursi p,
            Map<String, Long> stokRezervuar) {
        long rez = p.rezervaSigurise();
        long rezervuar = stokRezervuar.getOrDefault(p.celesi(), 0L);
        if (p.resurs().stoku() < rez || p.stokuFund() < rez) return 0;
        long neFillim = p.resurs().stoku() - rez;
        long neFund = p.stokuFund() - rez;
        return Math.max(0L, Math.min(neFillim, neFund) - rezervuar);
    }

    /** Rezervohet kapaciteti i secilit skaj, globalisht per te gjitha llojet. */
    private static long kapacitetiLire(RezultatRruge rruga, Map<Integer, Rruge> rruget,
            Map<Integer, Long> kapacitetRezervuar) {
        long minimumi = Long.MAX_VALUE;
        for (int id : rruga.idRrugeve()) {
            Rruge r = rruget.get(id);
            minimumi = Math.min(minimumi,
                    r.kapaciteti() - kapacitetRezervuar.getOrDefault(id, 0L));
        }
        return minimumi;
    }

    /**
     * Te gjitha transferet nisen ne t=0. Shuma e dergesave te planifikuara
     * llogaritet konservativisht si e pranishme gjate mberritjes se radhes.
     */
    private static long hapesiraNeMberritje(ResursPlanet r, double ore,
            long tePlanifikuara) {
        double stokuMberritje = r.stoku() +
                (r.prodhimiDitor() - (double) r.konsumiDitor()) * (ore / 24.0);
        double vend = r.kapacitetiMagazinimit()
                - Math.max(0.0, stokuMberritje) - tePlanifikuara;
        if (vend <= 0) return 0;
        if (vend >= Long.MAX_VALUE) return Long.MAX_VALUE;
        return (long) Math.floor(vend + 1e-9);
    }

    /**
     * Per rastet ende mbi rezerve: para renies nen rezerve.
     * Per emergjencat tashme nen rezerve: para shterimit fizik.
     * Kontrollohet edhe horizonti, edhe per rrugen alternative me te shpejte.
     */
    private static boolean mbrrinNeKohe(ParashikimResursi p,
            double ore, int horizontDite) {
        double dite = ore / 24.0;
        if (dite > horizontDite + 1e-10) return false;
        if (dite >= p.diteDeriPaStok() - 1e-10) return false;
        if (p.diteDeriNenRezerve() > 0
                && dite >= p.diteDeriNenRezerve() - 1e-10) return false;
        return true;
    }

    private static Graf krijoGrafMeKapacitet(Graf burimi,
            Map<Integer, Long> rezervuar) {
        if (rezervuar.isEmpty()) return burimi;
        Graf filtruar = new Graf();
        for (Planet p : burimi.planetet()) filtruar.shtoPlanet(p);
        for (Rruge r : burimi.rruget()) {
            if (r.disponueshme()
                    && rezervuar.getOrDefault(r.id(), 0L) < r.kapaciteti()) {
                filtruar.shtoRruge(r);
            }
        }
        // Dijkstra shfrytezon vetem planetet dhe rruget; resurset nuk nevojiten.
        return filtruar;
    }
}
