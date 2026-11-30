package algoritme;

import graf.Dijkstra;
import graf.Graf;
import graf.Dijkstra.RezultatRruge;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Set;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.PriorityQueue;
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
        return planifiko(graf, horizontDite, diteRezerve, false, false);
    }

    public static RezultatShperndarjeje meUrgjence(Graf graf, int horizontDite, int diteRezerve) {
        return planifiko(graf, horizontDite, diteRezerve, true, false);
    }

    /** Reference: every active supplier is evaluated with a fresh forward search. */
    public static RezultatShperndarjeje baseline(Graf graf, int horizontDite, int diteRezerve, boolean urgjenca) {
        return planifiko(graf, horizontDite, diteRezerve, urgjenca, true);
    }

    private record Kandidat(Furnizues burimi, RezultatRruge rruga,
                            long sasia) { }
    // Stoku i lire vetem zvogelohet brenda nje planifikimi.
    private static final class Furnizues {
        final ParashikimResursi p;
        final int id, indeks;
        final String celesi;
        long lire;
        Furnizues(ParashikimResursi p, int indeks, long lire) {
            this.p = p; this.id = p.resurs().idPlaneti(); this.indeks = indeks;
            this.celesi = p.celesi(); this.lire = lire;
        }
    }
    private record FurnizuesIRenditur(Furnizues burimi, double kufiriKostos)
            implements Comparable<FurnizuesIRenditur> {
        @Override public int compareTo(FurnizuesIRenditur f) {
            int c = Double.compare(kufiriKostos, f.kufiriKostos);
            return c != 0 ? c : Integer.compare(burimi.id, f.burimi.id);
        }
    }
    // ID-te mund te jene te rralla: indeksi i dendur ruan rendin e ID-ve.
    private static final class SkajHyrje {
        final int nga, te;
        final Rruge r;
        final double pesha;
        boolean shteruar, deshmiLidhjeje;
        SkajHyrje(int nga, int te, Rruge r, double pesha) {
            this.nga = nga; this.te = te; this.r = r; this.pesha = pesha;
            this.shteruar = r.kapaciteti() == 0;
        }
        int nga() { return nga; }
        int te() { return te; }
        Rruge r() { return r; }
        double pesha() { return pesha; }
    }
    private static final class IndeksKthyer {
        final Map<Integer, Integer> indeksi = new HashMap<>();
        final Map<Integer, SkajHyrje> skajet = new HashMap<>();
        final List<List<SkajHyrje>> hyrjet = new ArrayList<>();
        final List<List<SkajHyrje>> daljet = new ArrayList<>();
        final int[] ids;
        boolean lidhjeEProvuar, lidhjeEKontrolluar, mundTeJeteELidhur = true;
        IndeksKthyer(Graf graf) {
            ids = graf.planetet().stream().mapToInt(Planet::id).sorted().toArray();
            for (int id : ids) { indeksi.put(id, hyrjet.size()); hyrjet.add(new ArrayList<>()); daljet.add(new ArrayList<>()); }
            double max = 0, min = Double.POSITIVE_INFINITY;
            for (Rruge r : graf.rruget()) if (r.disponueshme()) {
                SkajHyrje s = new SkajHyrje(indeksi.get(r.nga()), indeksi.get(r.te()), r,
                        KostoRruges.llogarit(r, KostoRruges.Profili.FURNIZIM));
                max = Math.max(max, s.pesha);
                min = Math.min(min, s.pesha);
                skajet.put(r.id(), s);
                hyrjet.get(s.te()).add(s); daljet.get(s.nga()).add(s);
            }
            // Vetem kur shumat jane te fundme dhe cdo hap rrit distancen ne double.
            // Per raste numerike ekstreme ruajme kerkimin e plote dhe renditjen origjinale.
            double kufiri = max * (2.0 * Math.max(1, ids.length));
            mundTeJeteELidhur = ids.length > 0 && Double.isFinite(kufiri)
                    && min > Math.ulp(kufiri);
        }
        // Dy peme deshmuese (nga/te nje rrenje) certifikojne arritshmerine globale.
        // Heqja e nje skaji jashte tyre nuk e cenon certifikaten.
        boolean lidhur() {
            if (!mundTeJeteELidhur) return false;
            if (!lidhjeEKontrolluar) {
                for (SkajHyrje s : skajet.values()) s.deshmiLidhjeje = false;
                lidhjeEProvuar = pershko(false) && pershko(true);
                lidhjeEKontrolluar = true;
                // Brenda planifikimit vetem hiqen skaje; lidhja nuk rikthehet.
                if (!lidhjeEProvuar) mundTeJeteELidhur = false;
            }
            return lidhjeEProvuar;
        }
        private boolean pershko(boolean kthyer) {
            int[] radha = new int[ids.length];
            boolean[] pare = new boolean[ids.length];
            int fillim = 0, fund = 1; pare[0] = true;
            while (fillim < fund) {
                int u = radha[fillim++];
                for (SkajHyrje s : (kthyer ? hyrjet : daljet).get(u)) {
                    int v = kthyer ? s.nga : s.te;
                    if (s.shteruar || pare[v]) continue;
                    pare[v] = true; radha[fund++] = v; s.deshmiLidhjeje = true;
                }
            }
            return fund == ids.length;
        }
        void shtero(int id) {
            SkajHyrje s = skajet.get(id);
            s.shteruar = true;
            if (s.deshmiLidhjeje) lidhjeEKontrolluar = false;
        }
    }

    // Kerkim i vazhdueshem: pemes i ruhen edhe kufiri i heap-it dhe nyjet e perfunduara.
    private static final class KufijRrugesh {
        final IndeksKthyer indeks;
        final double[] dist;
        final SkajHyrje[] hapi;
        final boolean[] perfunduar;
        final int[] rendi;
        final Dijkstra.Heap radha;
        final boolean sipasKohes;
        int size;
        KufijRrugesh(int marresi, IndeksKthyer indeks, boolean sipasKohes) {
            this.indeks = indeks; this.sipasKohes = sipasKohes;
            int n = indeks.ids.length;
            dist = new double[n]; Arrays.fill(dist, Double.POSITIVE_INFINITY);
            hapi = new SkajHyrje[n]; perfunduar = new boolean[n]; rendi = new int[n];
            radha = new Dijkstra.Heap(dist);
            int m = indeks.indeksi.get(marresi); dist[m] = 0; radha.ul(m);
        }
        IndeksKthyer indeks() { return indeks; }
        double[] dist() { return dist; }
        SkajHyrje[] hapi() { return hapi; }
        int size() { return size; }
        double kufiri() { return radha.bosh() ? Double.POSITIVE_INFINITY : dist[radha.kreu()]; }
        void zgjeroDeri(double maksimum) {
            while (!radha.bosh() && kufiri() <= maksimum) zgjero();
        }
        void zgjero() {
            int te = radha.hiq(); perfunduar[te] = true; rendi[size++] = te;
            for (SkajHyrje s : indeks.hyrjet.get(te)) {
                int nga = s.nga;
                if (perfunduar[nga] || s.shteruar) continue;
                double kosto = dist[te] + (sipasKohes ? s.r.koha() : s.pesha);
                if (kosto < dist[nga]) {
                    dist[nga] = kosto; hapi[nga] = s; radha.ul(nga);
                }
            }
        }
    }

    // Kufiri eshte me i gjere se afati faktik: mbulon rrumbullakimin ne
    // mbledhjen para/mbrapa te maksimumi V-1 peshave jonegative.
    private static double kufiriKohor(ParashikimResursi p, int horizontDite, int n) {
        double dite = Math.min(horizontDite + 1e-10, p.diteDeriPaStok());
        if (p.diteDeriNenRezerve() > 0) dite = Math.min(dite, p.diteDeriNenRezerve());
        return Math.nextUp((24 * dite + 1e-7) * (1.0 + n * 1e-12));
    }

    private static Set<Integer> furnizuesNeKohe(KufijRrugesh kohe,
            Map<Integer, Furnizues> furnizuesit, Set<Integer> pare, int marresi) {
        Set<Integer> mbetur = new HashSet<>();
        for (int i = 0; i < kohe.size; i++) {
            int id = kohe.indeks.ids[kohe.rendi[i]];
            if (id != marresi && furnizuesit.containsKey(id) && !pare.contains(id)) mbetur.add(id);
        }
        return mbetur;
    }

    /** Rikonstrukton rrugen optimale ne graf te drejtuar, pa kerkime shtese. */
    private static RezultatRruge rrugaNgaKufijte(int nga, int te, KufijRrugesh k,
            Graf graf, boolean sipasKohes) {
        int aktual = k.indeks().indeksi.get(nga);
        int fund = k.indeks().indeksi.get(te);
        if (!k.perfunduar[aktual]) return RezultatRruge.paRruge(0);
        List<Integer> planetet = new ArrayList<>();
        List<Integer> idRrugeve = new ArrayList<>();
        double distance = 0, kohe = 0, karburant = 0, besueshmeri = 1, kosto = 0;
        boolean kaBarazi = false;
        planetet.add(nga);
        while (aktual != fund) {
            SkajHyrje skaj = k.hapi()[aktual];
            if (skaj == null || planetet.size() > k.size())
                throw new IllegalStateException("Rruga e kthyer nuk u rikonstruktua");
            Rruge r = skaj.r();
            // Vetem per kerkimin sipas kostos, Dijkstra origjinal percakton
            // perfundimisht zgjedhjen, duke ruajtur semantiken e tie-break.
            for (SkajHyrje alt : sipasKohes ? List.<SkajHyrje>of() : k.indeks().daljet.get(aktual)) {
                Rruge alternativ = alt.r();
                if (alternativ.id() == r.id() || !alternativ.disponueshme()
                        || alt.shteruar) continue;
                double pjesa = k.dist()[alt.te()];
                if (Double.isFinite(pjesa)
                    && Math.abs(alt.pesha() + pjesa
                        - k.dist()[aktual]) <= 1e-9) {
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
            kosto += skaj.pesha();
            aktual = skaj.te();
        }
        if (kaBarazi) return Dijkstra.gjejRrugen(graf, nga, te,
                KostoRruges.Profili.FURNIZIM, true,
                r -> !k.indeks().skajet.get(r.id()).shteruar);
        return new RezultatRruge(planetet, idRrugeve, kosto,
                distance, kohe, karburant, besueshmeri, 0);
    }

    private static RezultatShperndarjeje planifiko(
            Graf graf, int horizontDite, int diteRezerve, boolean urgjenca, boolean baseline) {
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
                    .thenComparing((ParashikimResursi p) -> p.resurs().rendesia(), Comparator.reverseOrder())
                    .thenComparing(sipasID));
        } else {
            nevojat.sort(sipasID);
        }

        Map<String, Long> stokRezervuar = new HashMap<>();
        Map<Integer, Long> kapacitetRezervuar = new HashMap<>();
        Map<String, Long> mbetje = new LinkedHashMap<>();
        Map<Integer, Rruge> sipasRruges = new HashMap<>();
        IndeksKthyer hyrjet = new IndeksKthyer(graf);
        Map<String, Map<Integer, Furnizues>> sipasLlojit = new HashMap<>();
        for (ParashikimResursi p : parashikimet) {
            long lire = llogaritDisponueshmeri(p, stokRezervuar);
            if (lire > 0) {
                int id = p.resurs().idPlaneti();
                sipasLlojit.computeIfAbsent(p.resurs().lloji(), l -> new LinkedHashMap<>())
                        .put(id, new Furnizues(p, hyrjet.indeksi.get(id), lire));
            }
        }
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
        
        List<PlanTransferimi> transferet = new ArrayList<>();
        int kerkime = 0;
        long nyje = 0, kandidate = 0, arritshem = 0, riperdorimePeme = 0;

        // Nje konsumator mund te kete disa furnizues; rezervimet ndahen mes resurseve.
        for (ParashikimResursi kerkesa : nevojat) {
            ResursPlanet marresi = kerkesa.resurs();
            long mbetur = kerkesa.mungesa();
            long ePlanifikuarPerMarrës = 0;
            KufijRrugesh kufijKohe = null;
            Map<Integer, Furnizues> furnizuesit = sipasLlojit.getOrDefault(marresi.lloji(), Map.of());
            while (mbetur > 0) {
                if (furnizuesit.isEmpty() || (furnizuesit.size() == 1
                        && furnizuesit.containsKey(marresi.idPlaneti()))) break;
                Kandidat meIMiri = null;
                if (baseline) {
                    for (Furnizues burimi : furnizuesit.values()) {
                        if (burimi.id == marresi.idPlaneti()) continue;
                        kerkime++;
                        RezultatRruge rruga = Dijkstra.gjejRrugen(graf, burimi.id, marresi.idPlaneti(),
                                KostoRruges.Profili.FURNIZIM, true,
                                r -> !hyrjet.skajet.get(r.id()).shteruar);
                        nyje += rruga.nyjeEksploruara();
                        if (!rruga.uGjet()) continue;
                        arritshem++; kandidate++;
                        if (!mbrrinNeKohe(kerkesa, rruga.koha(), horizontDite)) {
                            // Same pure-time objective and tie rule as hybrid, but no tree reuse.
                            KufijRrugesh kohe = new KufijRrugesh(marresi.idPlaneti(), hyrjet, true);
                            kohe.zgjeroDeri(Double.POSITIVE_INFINITY);
                            kerkime++; nyje += kohe.size();
                            rruga = rrugaNgaKufijte(burimi.id, marresi.idPlaneti(), kohe, graf, true);
                            if (!rruga.uGjet() || !mbrrinNeKohe(kerkesa, rruga.koha(), horizontDite)) continue;
                        }
                        long sasia = Math.min(Math.min(mbetur, burimi.lire), Math.min(
                                kapacitetiLire(rruga, sipasRruges, kapacitetRezervuar),
                                hapesiraNeMberritje(marresi, rruga.koha(), ePlanifikuarPerMarrës)));
                        if (sasia > 0 && (meIMiri == null || rruga.kosto() < meIMiri.rruga().kosto()
                                || (rruga.kosto() == meIMiri.rruga().kosto() && (sasia > meIMiri.sasia()
                                || (sasia == meIMiri.sasia() && burimi.id < meIMiri.burimi().id)))))
                            meIMiri = new Kandidat(burimi, rruga, sasia);
                    }
                } else {
                boolean iKufizuar = hyrjet.lidhur();
                KufijRrugesh kufij = kufijtePerMarres.get(marresi.idPlaneti());
                if (kufij == null) {
                    kufij = new KufijRrugesh(marresi.idPlaneti(), hyrjet, false);
                    kufijtePerMarres.put(marresi.idPlaneti(), kufij);
                    kerkime++; // Nje kerkese e re, jo cdo vazhdim i te njejtes peme.
                } else riperdorimePeme++;
                int nyjePara = kufij.size();
                PriorityQueue<FurnizuesIRenditur> radha = null;
                if (iKufizuar) {
                    // Certifikata garanton se te gjithe furnizuesit aktive jane te arritshem.
                    arritshem += furnizuesit.size() - (furnizuesit.containsKey(marresi.idPlaneti()) ? 1 : 0);
                } else {
                    kufij.zgjeroDeri(Double.POSITIVE_INFINITY);
                    List<FurnizuesIRenditur> teArritshem = new ArrayList<>();
                    for (Furnizues f : furnizuesit.values()) {
                        if (f.id == marresi.idPlaneti()) continue;
                        double kosto = kufij.dist()[f.indeks];
                        if (Double.isFinite(kosto)) teArritshem.add(new FurnizuesIRenditur(f, kosto));
                    }
                    arritshem += teArritshem.size();
                    radha = new PriorityQueue<>(teArritshem);
                }
                int poz = 0;
                Set<Integer> pare = iKufizuar ? new HashSet<>() : null;
                Set<Integer> mundNeKohe = iKufizuar && kufijKohe != null
                        ? furnizuesNeKohe(kufijKohe, furnizuesit, pare, marresi.idPlaneti()) : null;
                while (true) {
                    if (mundNeKohe != null && mundNeKohe.isEmpty()) break;
                    double maksimum = meIMiri == null ? Double.POSITIVE_INFINITY
                            : meIMiri.rruga().kosto() + 1e-9;
                    FurnizuesIRenditur f = null;
                    if (iKufizuar) {
                        // Nyjet dalin sipas kostos/ID-se; furnizuesit gjenden ne indeks O(1).
                        while (poz < kufij.size || !kufij.radha.bosh()) {
                            if (poz == kufij.size) {
                                if (kufij.kufiri() > maksimum) break;
                                kufij.zgjero();
                            }
                            int v = kufij.rendi[poz++];
                            if (kufij.dist[v] > maksimum) break;
                            int id = hyrjet.ids[v];
                            if (id == marresi.idPlaneti()) continue;
                            Furnizues burimi = furnizuesit.get(id);
                            if (burimi == null || (mundNeKohe != null && !mundNeKohe.remove(id))) continue;
                            pare.add(id);
                            f = new FurnizuesIRenditur(burimi, kufij.dist[v]);
                            // Edhe alternativat ne tolerancen e barazise duhet te jene perfunduar.
                            kufij.zgjeroDeri(Math.nextUp(f.kufiriKostos() + 1e-9));
                            break;
                        }
                    } else if (!radha.isEmpty()) {
                        f = radha.poll();
                        if (f.kufiriKostos() > maksimum) break;
                    }
                    if (f == null) break;
                    kandidate++;
                    Furnizues burimi = f.burimi();
                    ResursPlanet furnizuesi = burimi.p.resurs();
                    RezultatRruge rruga = rrugaNgaKufijte(furnizuesi.idPlaneti(),
                            marresi.idPlaneti(), kufij, graf, false);
                    // Ne rast barazie rruga zgjidhet nga Dijkstra origjinal.
                    if (rruga.nyjeEksploruara() > 0) kerkime++;
                    nyje += rruga.nyjeEksploruara();
                    if (!rruga.uGjet()) continue;
                    if (!mbrrinNeKohe(kerkesa, rruga.koha(), horizontDite)) {
                        // Pema e kohes ka kufi konservativ; testi i sakte i afatit mbetet me poshte.
                        if (kufijKohe == null) {
                            kufijKohe = new KufijRrugesh(marresi.idPlaneti(), hyrjet, true);
                            kerkime++;
                            int para = kufijKohe.size();
                            kufijKohe.zgjeroDeri(iKufizuar ? kufiriKohor(kerkesa, horizontDite, hyrjet.ids.length)
                                    : Double.POSITIVE_INFINITY);
                            nyje += kufijKohe.size() - para;
                            if (iKufizuar) mundNeKohe = furnizuesNeKohe(kufijKohe, furnizuesit, pare, marresi.idPlaneti());
                        } else if (!iKufizuar) {
                            int para = kufijKohe.size();
                            kufijKohe.zgjeroDeri(Double.POSITIVE_INFINITY);
                            nyje += kufijKohe.size() - para;
                        }
                        rruga = rrugaNgaKufijte(furnizuesi.idPlaneti(),
                                marresi.idPlaneti(), kufijKohe, graf, true);
                        if (rruga.nyjeEksploruara() > 0) kerkime++;
                        nyje += rruga.nyjeEksploruara();
                        if (!rruga.uGjet() || !mbrrinNeKohe(kerkesa, rruga.koha(), horizontDite)) continue;
                    }
                    long neStok = burimi.lire;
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
                                        < meIMiri.burimi().id)))) {
                        meIMiri = new Kandidat(burimi, rruga, sasia);
                    }
                }
                nyje += kufij.size() - nyjePara;
                }
                if (meIMiri == null) break;
                ResursPlanet furnizuesi = meIMiri.burimi().p.resurs();
                RezultatRruge rruga = meIMiri.rruga();
                long sasia = meIMiri.sasia();
                transferet.add(new PlanTransferimi(furnizuesi.idPlaneti(),
                        marresi.idPlaneti(), marresi.lloji(), sasia,
                        rruga.planetet(), rruga.idRrugeve(), rruga.kosto(),
                        rruga.koha(), rruga.besueshmeria()));
                Furnizues zgjedhur = meIMiri.burimi();
                stokRezervuar.merge(zgjedhur.celesi, sasia, Math::addExact);
                zgjedhur.lire -= sasia;
                if (zgjedhur.lire == 0) furnizuesit.remove(zgjedhur.id);
                boolean uShteruaRruge = false;
                for (int id : rruga.idRrugeve()) {
                    long tani = kapacitetRezervuar.merge(id, sasia, Math::addExact);
                    if (tani == sipasRruges.get(id).kapaciteti()) {
                        hyrjet.shtero(id);
                        uShteruaRruge = true;
                    }
                }
                if (uShteruaRruge) {
                    // Heqja e skajeve nuk krijon rruge me te lira. Nje peme
                    // mbetet e sakte nese asnje skaj i saj nuk eshte shteruar.
                    kufijtePerMarres.values().removeIf(ShperndarjeGreedy::prekur);
                    if (kufijKohe != null && prekur(kufijKohe)) kufijKohe = null;
                }
                ePlanifikuarPerMarrës = Math.addExact(ePlanifikuarPerMarrës, sasia);
                mbetur -= sasia;
            }
            mbetje.put(kerkesa.celesi(), mbetur);
        }
        return new RezultatShperndarjeje((baseline ? "BASELINE_" : "") + (urgjenca ? "URGJENCE" : "BAZE"),
                parashikimet, transferet, mbetje, stokRezervuar,
                kapacitetRezervuar, kerkime, nyje, kandidate, arritshem, riperdorimePeme);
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

    private static boolean prekur(KufijRrugesh kufij) {
        for (SkajHyrje s : kufij.hapi()) if (s != null && s.shteruar) return true;
        return false;
    }

    /** Rezervime VETEM ne plan; grafi dhe stoku real mbeten te pandryshuar. */
    public record RezultatShperndarjeje(
            String varianti,
            List<ParashikimResursi> parashikimet,
            List<PlanTransferimi> planet,
            Map<String, Long> mungesaPaMbuluara,
            Map<String, Long> stokRezervuar,
            Map<Integer, Long> kapacitetRezervuar,
            int kerkimeDijkstra, long nyjeEksploruara, long kandidateVleresuar, long furnizuesArritshem, long riperdorimePemeKosto) {
        public RezultatShperndarjeje(String varianti, List<ParashikimResursi> parashikimet,
                List<PlanTransferimi> planet, Map<String, Long> mungesaPaMbuluara,
                Map<String, Long> stokRezervuar, Map<Integer, Long> kapacitetRezervuar, int kerkimeDijkstra,
                long nyjeEksploruara, long kandidateVleresuar, long furnizuesArritshem) {
            this(varianti, parashikimet, planet, mungesaPaMbuluara, stokRezervuar, kapacitetRezervuar,
                    kerkimeDijkstra, nyjeEksploruara, kandidateVleresuar, furnizuesArritshem, 0);
        }
        public RezultatShperndarjeje(String varianti, List<ParashikimResursi> parashikimet,
                List<PlanTransferimi> planet, Map<String, Long> mungesaPaMbuluara,
                Map<String, Long> stokRezervuar, Map<Integer, Long> kapacitetRezervuar, int kerkimeDijkstra) {
            this(varianti, parashikimet, planet, mungesaPaMbuluara, stokRezervuar, kapacitetRezervuar, kerkimeDijkstra, 0, 0, 0);
        }
        public RezultatShperndarjeje {
            parashikimet = List.copyOf(parashikimet);
            planet = List.copyOf(planet);
            mungesaPaMbuluara = Map.copyOf(mungesaPaMbuluara);
            stokRezervuar = Map.copyOf(stokRezervuar);
            kapacitetRezervuar = Map.copyOf(kapacitetRezervuar);
        }

        public long sasiaPlanifikuar() {
            return planet.stream().mapToLong(PlanTransferimi::sasia).sum();
        }

        public long mungesaTotale() {
            return mungesaPaMbuluara.values().stream().mapToLong(Long::longValue).sum();
        }
    }
}
