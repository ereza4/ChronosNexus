package algoritme;

import algoritme.ShperndarjeGreedy.RezultatShperndarjeje;

import graf.Graf;
import graf.Dijkstra;
import graf.Dijkstra.RezultatRruge;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import model.Anije;
import model.CaktimMisioni;
import model.Mision;
import model.KerkeseMisioni;
import model.ParashikimResursi;
import model.PlanTransferimi;
import model.Rruge;

/**
 * Greedy per misionet e Fazes 4: krahasim sipas rendit fillestar / prioritetit.
 * Transferimet e brendshme mund te ndahen; anijet duhet te jene ne origjine.
 * Koha/pozicioni/karburanti i seciles anije azhurnohen VETEM ne kete simulim.
 */
public final class PlanifikimMisioneve {
    private static final double EPS = 1e-8;

    private PlanifikimMisioneve() { }

    private static final class GjendjeAnije {
        final Anije anija;
        int planeti;
        double eLireNgaOra;
        double karburanti;

        GjendjeAnije(Anije a) {
            anija = a;
            planeti = a.planetiAktual();
            eLireNgaOra = a.eLireNgaOra();
            karburanti = a.karburantiAktual();
        }
    }

    private record Kandidat(GjendjeAnije gjendje, double nisje, double mberritje,
                            double karburant, double kosto) { }

    private record Mberritje(double ora, long sasia) { }

    public static RezultatMisioneve sipasRadhes(Graf graf,
            RezultatShperndarjeje plani, List<Anije> anijet, int horizontDite) {
        return planifiko(graf, plani, anijet, horizontDite, false, List.of(), null, false);
    }

    public static RezultatMisioneve mePrioritet(Graf graf,
            RezultatShperndarjeje plani, List<Anije> anijet, int horizontDite) {
        return planifiko(graf, plani, anijet, horizontDite, true, List.of(), null, false);
    }

    /** Bashkon kerkesat nga CSV me transferimet ekzistuese pa dyfishuar rezervimet. */
    public static RezultatMisioneve mePrioritet(Graf graf, RezultatShperndarjeje plani,
            List<Anije> anijet, int horizontDite, List<KerkeseMisioni> kerkesat) {
        return planifiko(graf, plani, anijet, horizontDite, true, kerkesat, null, false);
    }

    /** Cache i menaxhuar nga kontrolluesi: validohet sa here ndryshojne skajet. */
    static RezultatMisioneve mePrioritet(Graf graf, RezultatShperndarjeje plani,
            List<Anije> anijet, int horizontDite, List<KerkeseMisioni> kerkesat,
            Map<CacheRrugesh.Celes, RezultatRruge> cacheKerkesash) {
        return planifiko(graf, plani, anijet, horizontDite, true, kerkesat,
                Objects.requireNonNull(cacheKerkesash), false);
    }

    /** Variant eksperimental: vetem pas deshtimit te caktimit lokal/ndarjes. */
    public static RezultatMisioneve meRipozicionim(Graf graf, RezultatShperndarjeje plani,
            List<Anije> anijet, int horizontDite, List<KerkeseMisioni> kerkesat) {
        return planifiko(graf, plani, anijet, horizontDite, true, kerkesat, null, true);
    }

    static RezultatMisioneve adaptiv(Graf graf, RezultatShperndarjeje plani, List<Anije> anijet, int h, List<KerkeseMisioni> k, Map<CacheRrugesh.Celes, RezultatRruge> cache, boolean bosh, MetaOptimizues meta) {
        return planifiko(graf, plani, anijet, h, meta.prioritet(plani.planet().size(), k, anijet.size()), k, cache, bosh, meta);
    }
    private static RezultatMisioneve planifiko(Graf graf, RezultatShperndarjeje plani,
            List<Anije> anijet, int horizontDite, boolean mePrioritet,
            List<KerkeseMisioni> kerkesat, Map<CacheRrugesh.Celes, RezultatRruge> cacheKerkesash, boolean ripoziciono) {
        return planifiko(graf, plani, anijet, horizontDite, mePrioritet, kerkesat, cacheKerkesash, ripoziciono, null);
    }
    private static RezultatMisioneve planifiko(Graf graf, RezultatShperndarjeje plani,
            List<Anije> anijet, int horizontDite, boolean mePrioritet,
            List<KerkeseMisioni> kerkesat,
            Map<CacheRrugesh.Celes, RezultatRruge> cacheKerkesash, boolean ripoziciono, MetaOptimizues meta) {
        Objects.requireNonNull(graf, "Grafi nuk mund te jete null");
        Objects.requireNonNull(plani, "Plani i Fazes 4 nuk mund te jete null");
        Objects.requireNonNull(anijet, "Anijet nuk mund te jene null");
        if (horizontDite <= 0) throw new IllegalArgumentException("Horizonti duhet te jete pozitiv");

        Objects.requireNonNull(kerkesat, "Kerkesat nuk mund te jene null");
        List<Mision> misionet = new ArrayList<>(krijoMisionet(graf, plani, horizontDite));
        Map<Integer, String> refuzime = new LinkedHashMap<>();
        NumeruesRrugesh rr = new NumeruesRrugesh();
        shtoMisionetJashtme(graf, plani, kerkesat, misionet, refuzime, cacheKerkesash, rr, meta);
        Map<Integer, GjendjeAnije> gjendjet = new LinkedHashMap<>();
        for (Anije a : anijet) {
            if (a == null || graf.gjejPlanet(a.planetiAktual()) == null
                    || gjendjet.putIfAbsent(a.id(), new GjendjeAnije(a)) != null) {
                throw new IllegalArgumentException("Anije null, me ID te perseritur ose planet te panjohur");
            }
        }

        List<Mision> rendi = new ArrayList<>(misionet);
        if (mePrioritet) {
            rendi.sort(Comparator.comparingDouble((Mision m) -> m.prioritet(0)).reversed()
                    .thenComparingDouble(Mision::afatiOre)
                    .thenComparingInt(Mision::id));
        }
        Map<Integer, String> shtyra = new LinkedHashMap<>(refuzime);
        List<CaktimMisioni> caktimet = new ArrayList<>();
        Map<Integer, Map<Integer, GjendjeAnije>> sipasPlanetit = new HashMap<>();
        for (GjendjeAnije g : gjendjet.values())
            sipasPlanetit.computeIfAbsent(g.planeti, x -> new LinkedHashMap<>())
                    .put(g.anija.id(), g);

        // Cache lokal: topologjia nuk ndryshon gjate nje planifikimi.
        Map<CacheRrugesh.Celes, RezultatRruge> cacheBosh = new LinkedHashMap<>(128, .75f, true) {
            @Override protected boolean removeEldestEntry(Map.Entry<CacheRrugesh.Celes, RezultatRruge> e) {
                return size() > 2048;
            }
        };
        Numerues num = new Numerues(gjendjet.size(), rr);
        int idPjese = (int) misionet.stream().filter(m -> m.id() < 1_000_000).count() + 1;
        for (Mision m : rendi) {
            if (shtyra.containsKey(m.id())) continue;
            PlanTransferimi t = m.transferimi();
            double karburant = 0;
            double koheBaze = 0;
            for (int id : t.idRrugeve()) {
                Rruge r = graf.gjejRruge(id);
                if (r == null || !r.disponueshme()) {
                    karburant = Double.POSITIVE_INFINITY;
                    break;
                }
                karburant += r.karburanti();
                koheBaze += r.koha();
            }
            if (!Double.isFinite(karburant)) {
                shtyra.put(m.id(), "Rruga e bllokuar ose e pavlefshme");
                continue;
            }
            Kandidat meIMiri = null;
            num.kalime++;
            for (GjendjeAnije g : sipasPlanetit.getOrDefault(t.nga(), Map.of()).values()) {
                num.vizita++;
                Anije a = g.anija;
                if (g.planeti != t.nga() || !a.pranon(t.lloji())
                        || a.kapacitetiNgarkeses() < t.sasia()
                        || g.karburanti + EPS < karburant) continue;
                double nisje = g.eLireNgaOra;
                double mberritje = nisje + koheBaze / a.shpejtesia();
                if (!Double.isFinite(mberritje) || !neAfat(m, mberritje)
                        || !kaVendNeMagazine(graf, caktimet, m, mberritje)) continue;
                double kosto = (mberritje - nisje) * a.kostoPerOre();
                if (!Double.isFinite(kosto)) continue;
                num.pranuar++;
                Kandidat k = new Kandidat(g, nisje, mberritje, karburant, kosto);
                if (meIMiri == null || krahaso(k, meIMiri) < 0) meIMiri = k;
            }
            if (meIMiri == null) {
                // Kerkesat e jashtme mbeten atomike (identiteti i urgjences).
                List<CaktimMisioni> pjeset = m.id() < 1_000_000
                        ? ndajTransferimin(graf, caktimet, m,
                            sipasPlanetit.getOrDefault(t.nga(), Map.of()), karburant, koheBaze, idPjese, num)
                        : List.of();
                if (pjeset.isEmpty() && ripoziciono) {
                    CaktimMisioni c = gjejAnijeNgaLarg(graf, caktimet, m, gjendjet,
                            karburant, koheBaze, cacheBosh, num);
                    if (c != null) {
                        caktimet.add(c);
                        leviz(gjendjet.get(c.idAnije()), c, sipasPlanetit);
                        continue;
                    }
                }
                if (pjeset.isEmpty()) {
                    shtyra.put(m.id(), "Pa anije te realizueshme (pozicion, ngarkese, karburant, afat ose magazine)");
                    continue;
                }
                misionet.set(misionet.indexOf(m), pjeset.get(0).mision());
                for (int i = 1; i < pjeset.size(); i++) misionet.add(pjeset.get(i).mision());
                idPjese += pjeset.size() - 1;
                for (CaktimMisioni c : pjeset) {
                    caktimet.add(c);
                    leviz(gjendjet.get(c.idAnije()), c, sipasPlanetit);
                }
                continue;
            }
            GjendjeAnije g = meIMiri.gjendje();
            CaktimMisioni c = new CaktimMisioni(m, g.anija.id(), meIMiri.nisje(),
                    meIMiri.mberritje(), meIMiri.karburant(), meIMiri.kosto(),
                    t.besueshmeria() * g.anija.besueshmeria());
            caktimet.add(c);
            leviz(g, c, sipasPlanetit);
        }
        return new RezultatMisioneve(ripoziciono ? "PRIORITET_RIPOZICIONIM" : mePrioritet ? "PRIORITET" : "RADHE",
                misionet, caktimet, shtyra, num.rezultat(), rr.rezultat());
    }

    private static CaktimMisioni gjejAnijeNgaLarg(Graf graf, List<CaktimMisioni> ekzistuese,
            Mision m, Map<Integer, GjendjeAnije> gjendjet, double fuel, double kohe,
            Map<CacheRrugesh.Celes, RezultatRruge> cache, Numerues num) {
        PlanTransferimi t = m.transferimi();
        CaktimMisioni meIMiri = null;
        Comparator<CaktimMisioni> rend = Comparator.comparingDouble(CaktimMisioni::mberritjeOre)
                .thenComparingDouble(CaktimMisioni::kostoOperative)
                .thenComparing(Comparator.comparingDouble(CaktimMisioni::besueshmeriaTotale).reversed())
                .thenComparingInt(CaktimMisioni::idAnije);
        num.kalime++;
        for (GjendjeAnije g : gjendjet.values()) {
            num.vizita++;
            Anije a = g.anija;
            if (g.planeti == t.nga() || !a.pranon(t.lloji()) || a.kapacitetiNgarkeses() < t.sasia()
                    || g.karburanti + EPS < fuel || !neAfat(m, g.eLireNgaOra + kohe / a.shpejtesia())) continue;
            var key = new CacheRrugesh.Celes(g.planeti, t.nga(), KostoRruges.Profili.NORMAL);
            RezultatRruge r = num.rr.kerko(graf, key, cache, true);
            if (!r.uGjet() || g.karburanti + EPS < fuel + r.karburanti()) continue;
            double marrje = g.eLireNgaOra + r.koha() / a.shpejtesia();
            double fund = marrje + kohe / a.shpejtesia();
            double kostoBosh = (marrje - g.eLireNgaOra) * a.kostoPerOre();
            double kosto = (fund - g.eLireNgaOra) * a.kostoPerOre();
            if (!Double.isFinite(fund) || !Double.isFinite(kosto) || marrje <= g.eLireNgaOra
                    || fund <= marrje || !neAfat(m, fund) || !kaVendNeMagazine(graf, ekzistuese, m, fund)) continue;
            num.pranuar++;
            var bosh = new CaktimMisioni.Ripozicionim(g.planeti, r.idRrugeve(), marrje,
                    r.karburanti(), kostoBosh, r.besueshmeria());
            var c = new CaktimMisioni(m, a.id(), g.eLireNgaOra, fund, fuel + r.karburanti(), kosto,
                    t.besueshmeria() * r.besueshmeria() * a.besueshmeria(), bosh);
            if (meIMiri == null || rend.compare(c, meIMiri) < 0) meIMiri = c;
        }
        return meIMiri;
    }

    private static void leviz(GjendjeAnije g, CaktimMisioni c,
            Map<Integer, Map<Integer, GjendjeAnije>> sipasPlanetit) {
        sipasPlanetit.get(g.planeti).remove(g.anija.id());
        g.planeti = c.mision().transferimi().te();
        sipasPlanetit.computeIfAbsent(g.planeti, x -> new LinkedHashMap<>()).put(g.anija.id(), g);
        g.eLireNgaOra = c.mberritjeOre();
        g.karburanti = Math.max(0, g.karburanti - c.karburantPerdorur());
    }

    /** Greedy me kapacitet zbrites; commit vetem kur mbulohet e gjithe sasia. */
    private static List<CaktimMisioni> ndajTransferimin(Graf graf, List<CaktimMisioni> ekzistuese,
            Mision m, Map<Integer, GjendjeAnije> lokale, double karburant, double koheBaze, int idPjese, Numerues num) {
        PlanTransferimi t = m.transferimi();
        List<Kandidat> kandidatet = new ArrayList<>();
        num.kalime++;
        for (GjendjeAnije g : lokale.values()) {
            num.vizita++;
            Anije a = g.anija;
            if (!a.pranon(t.lloji()) || g.karburanti + EPS < karburant) continue;
            double nisje = g.eLireNgaOra, mberritje = nisje + koheBaze / a.shpejtesia();
            double kosto = (mberritje - nisje) * a.kostoPerOre();
            if (Double.isFinite(mberritje) && Double.isFinite(kosto) && neAfat(m, mberritje)) {
                num.pranuar++;
                kandidatet.add(new Kandidat(g, nisje, mberritje, karburant, kosto));
            }
        }
        if (kandidatet.size() < 2) return List.of();
        kandidatet.sort(Comparator.comparingLong((Kandidat k) -> k.gjendje().anija.kapacitetiNgarkeses())
                .reversed().thenComparing(PlanifikimMisioneve::krahaso));
        List<CaktimMisioni> prova = new ArrayList<>(ekzistuese);
        List<CaktimMisioni> pjeset = new ArrayList<>();
        long mbetur = t.sasia();
        for (Kandidat k : kandidatet) {
            long sasia = Math.min(mbetur, k.gjendje().anija.kapacitetiNgarkeses());
            int id = pjeset.isEmpty() ? m.id() : idPjese + pjeset.size() - 1;
            if (id >= 1_000_000) return List.of();
            Mision pjese = new Mision(id, new PlanTransferimi(t.nga(), t.te(), t.lloji(), sasia,
                    t.planetet(), t.idRrugeve(), t.kostoRruges(), t.kohaOre(), t.besueshmeria()),
                    m.rendesia(), m.afatiOre(), m.afatStrikt(), m.prioriteti());
            if (!kaVendNeMagazine(graf, prova, pjese, k.mberritje())) continue;
            CaktimMisioni c = new CaktimMisioni(pjese, k.gjendje().anija.id(), k.nisje(),
                    k.mberritje(), k.karburant(), k.kosto(), t.besueshmeria() * k.gjendje().anija.besueshmeria());
            prova.add(c);
            pjeset.add(c);
            mbetur -= sasia;
            if (mbetur == 0) return pjeset;
        }
        return List.of();
    }

    /**
     * Kontroll konservativ ne te GJITHA oraret e mberritjeve te caktuara,
     * jo vetem ne castin e misionit te ri. Daljet nga magazina nuk zbriten:
     * kjo mund te refuzoje nje mision te mundshem, por nuk krijon mbushje te tepert.
     */

    /** ID-te e jashtme marrin hapesire te vecante, per te mos ndryshuar ID-te e Fazes 4. */
    private static void shtoMisionetJashtme(Graf graf, RezultatShperndarjeje plani,
            List<KerkeseMisioni> kerkesat, List<Mision> misionet,
            Map<Integer, String> shtyra,
            Map<CacheRrugesh.Celes, RezultatRruge> cacheKerkesash, NumeruesRrugesh rr, MetaOptimizues meta) {
        Map<String, Long> stok = new HashMap<>(plani.stokRezervuar());
        Map<Integer, Long> rruge = new HashMap<>(plani.kapacitetRezervuar());
        java.util.Set<Integer> idTe = new java.util.HashSet<>();
        List<KerkeseMisioni> rendiKerkesave = kerkesat;
        if (kerkesat.stream().anyMatch(k -> k != null && k.prioriteti() > 0)) {
            if (kerkesat.stream().anyMatch(Objects::isNull))
                throw new IllegalArgumentException("Kerkese e panjohur");
            // Ruaj rendin historik kur nuk ka prioritet eksplicit.
            rendiKerkesave = new ArrayList<>(kerkesat);
            rendiKerkesave.sort(Comparator.comparingDouble((KerkeseMisioni k) ->
                    (k.rendesia() + k.prioriteti()) / Math.max(1.0, k.afatiOre())).reversed()
                    .thenComparingDouble(KerkeseMisioni::afatiOre).thenComparingInt(KerkeseMisioni::id));
        }
        for (KerkeseMisioni k : rendiKerkesave) {
            if (k == null || !idTe.add(k.id()) || graf.gjejPlanet(k.nga()) == null
                    || graf.gjejPlanet(k.te()) == null
                    || graf.gjejResurs(k.nga(), k.lloji()) == null
                    || graf.gjejResurs(k.te(), k.lloji()) == null)
                throw new IllegalArgumentException("Kerkese e perseritur ose e panjohur");
            int id;
            try { id = Math.addExact(1_000_000, k.id()); }
            catch (ArithmeticException e) { throw new IllegalArgumentException("ID jashte intervalit", e); }
            if (id <= misionet.size() || id <= 0)
                throw new IllegalArgumentException("Perplasje ID-je");
            CacheRrugesh.Celes celesRruge = new CacheRrugesh.Celes(k.nga(), k.te(),
                    meta == null ? KostoRruges.Profili.FURNIZIM : meta.profili(k));
            RezultatRruge gjetur = rr.kerko(graf, celesRruge, cacheKerkesash, false);
            // Nje mision i parealizueshem ruhet si i shtyre, jo zhduket.
            if (!gjetur.uGjet()) {
                // Plan sintetik vetem per raportim: pa skaje, por me dy nyje.
                // Nuk i dergohet planifikuesit pasi eshte shenuar si i shtyre.
                PlanTransferimi bosh = new PlanTransferimi(k.nga(), k.te(), k.lloji(),
                        k.sasia(), List.of(k.nga(), k.te()), List.of(0),
                        0, 0, 0);
                misionet.add(new Mision(id, bosh, k.rendesia(), k.afatiOre(), false, k.prioriteti()));
                shtyra.put(id, "Nuk ekziston rruge aktive");
                continue;
            }
            PlanTransferimi transfer = new PlanTransferimi(k.nga(), k.te(), k.lloji(),
                    k.sasia(), gjetur.planetet(), gjetur.idRrugeve(),
                    gjetur.kosto(), gjetur.koha(), gjetur.besueshmeria());
            Mision m = new Mision(id, transfer, k.rendesia(), k.afatiOre(), false, k.prioriteti());
            misionet.add(m);
            String celes = k.nga() + ":" + k.lloji();
            long rezervuar = stok.getOrDefault(celes, 0L);
            long stoku = graf.gjejResurs(k.nga(), k.lloji()).stoku();
            if (k.sasia() > stoku - rezervuar) {
                shtyra.put(id, "Stok i pamjaftueshem pas rezervimeve te Fazes 4");
                continue;
            }
            boolean kaKapacitet = true;
            for (int skaj : transfer.idRrugeve()) {
                long zene = rruge.getOrDefault(skaj, 0L);
                if (k.sasia() > graf.gjejRruge(skaj).kapaciteti() - zene)
                    kaKapacitet = false;
            }
            if (!kaKapacitet) {
                shtyra.put(id, "Kapacitet i pamjaftueshem pas rezervimeve te Fazes 4");
                continue;
            }
            stok.merge(celes, k.sasia(), Math::addExact);
            for (int skaj : transfer.idRrugeve())
                rruge.merge(skaj, k.sasia(), Math::addExact);
        }
    }

    private static boolean kaVendNeMagazine(Graf graf, List<CaktimMisioni> caktimet,
            Mision mision, double oraRe) {
        PlanTransferimi t = mision.transferimi();
        var resurs = graf.gjejResurs(t.te(), t.lloji());
        List<Mberritje> mberritjet = new ArrayList<>();
        for (CaktimMisioni c : caktimet) {
            PlanTransferimi tjeter = c.mision().transferimi();
            if (tjeter.te() == t.te() && tjeter.lloji().equals(t.lloji())) {
                mberritjet.add(new Mberritje(c.mberritjeOre(), tjeter.sasia()));
            }
        }
        mberritjet.add(new Mberritje(oraRe, t.sasia()));
        mberritjet.sort(Comparator.comparingDouble(Mberritje::ora));
        double tePlanifikuara = 0;
        for (Mberritje ardhje : mberritjet) {
            tePlanifikuara += ardhje.sasia();
            double paDergesa = resurs.stoku() +
                    (resurs.prodhimiDitor() - (double) resurs.konsumiDitor())
                    * (ardhje.ora() / 24.0);
            if (!Double.isFinite(tePlanifikuara) || !Double.isFinite(paDergesa)
                    || Math.max(0.0, paDergesa) + tePlanifikuara
                        > resurs.kapacitetiMagazinimit()) return false;
        }
        return true;
    }

    private static int krahaso(Kandidat a, Kandidat b) {
        int krahasim = Double.compare(a.mberritje(), b.mberritje());
        if (krahasim != 0) return krahasim;
        krahasim = Double.compare(a.kosto(), b.kosto());
        if (krahasim != 0) return krahasim;
        krahasim = Double.compare(b.gjendje().anija.besueshmeria(),
                a.gjendje().anija.besueshmeria());
        if (krahasim != 0) return krahasim;
        return Integer.compare(a.gjendje().anija.id(), b.gjendje().anija.id());
    }

    private static boolean neAfat(Mision m, double mberritje) {
        return m.afatStrikt() ? mberritje + EPS < m.afatiOre()
                : mberritje <= m.afatiOre() + EPS;
    }

    /** Verifikon integritetin e planit dhe lidh afatin me parashikimin e Fazes 4. */
    private static List<Mision> krijoMisionet(Graf graf,
            RezultatShperndarjeje plani, int horizontDite) {
        Map<String, ParashikimResursi> parashikimet = new HashMap<>();
        for (ParashikimResursi p : plani.parashikimet()) {
            if (parashikimet.putIfAbsent(p.celesi(), p) != null) {
                throw new IllegalArgumentException("Parashikim i perseritur");
            }
        }
        Map<Integer, Long> perdorimRrugesh = new HashMap<>();
        Map<String, Long> perdorimStoku = new HashMap<>();
        List<Mision> misionet = new ArrayList<>();
        for (PlanTransferimi t : plani.planet()) {
            if (t == null || graf.gjejPlanet(t.nga()) == null || graf.gjejPlanet(t.te()) == null
                    || graf.gjejResurs(t.nga(), t.lloji()) == null
                    || graf.gjejResurs(t.te(), t.lloji()) == null) {
                throw new IllegalArgumentException("Transferim me planete/resurse te panjohura");
            }
            double koha = 0, besueshmeria = 1, kosto = 0;
            for (int i = 0; i < t.idRrugeve().size(); i++) {
                int id = t.idRrugeve().get(i);
                Rruge r = graf.gjejRruge(id);
                if (r == null || !r.disponueshme() || r.nga() != t.planetet().get(i)
                        || r.te() != t.planetet().get(i + 1)) {
                    throw new IllegalArgumentException("Rruga e transferimit eshte e pavlefshme ose e bllokuar");
                }
                koha += r.koha();
                besueshmeria *= r.besueshmeria();
                kosto += KostoRruges.llogarit(r, KostoRruges.Profili.FURNIZIM);
                perdorimRrugesh.merge(id, t.sasia(), Math::addExact);
            }
            if (Math.abs(koha - t.kohaOre()) > EPS
                    || Math.abs(besueshmeria - t.besueshmeria()) > EPS
                    || Math.abs(kosto - t.kostoRruges()) > EPS) {
                throw new IllegalArgumentException("Te dhenat e rruges jane ndryshuar pas Fazes 4");
            }
            String celesi = t.nga() + ":" + t.lloji();
            perdorimStoku.merge(celesi, t.sasia(), Math::addExact);
            ParashikimResursi p = parashikimet.get(t.te() + ":" + t.lloji());
            if (p == null) throw new IllegalArgumentException("Mungon parashikimi per marresin");
            double kufiriDite = p.diteDeriNenRezerve() > 0
                    ? p.diteDeriNenRezerve() : p.diteDeriPaStok();
            double horizontOre = horizontDite * 24.0;
            double afatOre = Math.min(horizontOre, kufiriDite * 24.0);
            if (afatOre <= 0) {
                throw new IllegalArgumentException("Transferim pa afat real per mberritje");
            }
            boolean strikt = kufiriDite * 24.0 <= horizontOre;
            misionet.add(new Mision(misionet.size() + 1, t,
                    graf.gjejPlanet(t.te()).rendesiaStrategjike(), afatOre, strikt));
        }
        for (Map.Entry<Integer, Long> e : perdorimRrugesh.entrySet()) {
            if (e.getValue() > graf.gjejRruge(e.getKey()).kapaciteti()) {
                throw new IllegalArgumentException("Kapaciteti i rruges u tejkalua ne plan");
            }
        }
        if (!perdorimStoku.equals(plani.stokRezervuar())
                || !perdorimRrugesh.equals(plani.kapacitetRezervuar())) {
            throw new IllegalArgumentException("Rezervimet e Fazes 4 nuk perputhen me planet");
        }
        return List.copyOf(misionet);
    }

    /** Misionet e caktuara dhe ato qe duhen rishqyrtuar, pa ekzekutim fizik. */
    private static final class Numerues {
        final int flota;
        long kalime, vizita, pranuar;
        final NumeruesRrugesh rr;
        Numerues(int flota, NumeruesRrugesh rr) { this.flota = flota; this.rr = rr; }
        StatistikaAnijesh rezultat() { return new StatistikaAnijesh(kalime * flota, vizita, pranuar); }
    }

    /** Njesia: vizite kandidati per kalim, jo anije unike. Ndarja numeron filtrin paraprak. */
    public record StatistikaAnijesh(long potencial, long vizita, long pranuar) {
        public StatistikaAnijesh {
            if (pranuar < 0 || vizita < pranuar || potencial < vizita)
                throw new IllegalArgumentException("Statistika anijesh te pavlefshme");
        }
        public StatistikaAnijesh plus(StatistikaAnijesh tjetra) {
            return new StatistikaAnijesh(Math.addExact(potencial, tjetra.potencial),
                    Math.addExact(vizita, tjetra.vizita), Math.addExact(pranuar, tjetra.pranuar));
        }
        public long refuzuar() { return vizita - pranuar; }
        public long shmangur() { return potencial - vizita; }
        public double reduktimPct() { return potencial == 0 ? 0 : 100.0 * shmangur() / potencial; }
    }

    /** Numrat e ekzekutimeve reale dhe hit-eve, sipas burimit te kerkimit. */
    public record StatistikaRrugesh(long kerkimeJashtme, long nyjeJashtme, long hitJashtme,
            long kerkimeBosh, long nyjeBosh, long hitBosh) {
        public StatistikaRrugesh {
            if (kerkimeJashtme < 0 || nyjeJashtme < 0 || hitJashtme < 0 || kerkimeBosh < 0 || nyjeBosh < 0 || hitBosh < 0)
                throw new IllegalArgumentException("Statistika rrugesh negative");
        }
        public StatistikaRrugesh plus(StatistikaRrugesh r) {
            return new StatistikaRrugesh(kerkimeJashtme+r.kerkimeJashtme, nyjeJashtme+r.nyjeJashtme,
                    hitJashtme+r.hitJashtme, kerkimeBosh+r.kerkimeBosh, nyjeBosh+r.nyjeBosh, hitBosh+r.hitBosh);
        }
    }
    private static final class NumeruesRrugesh {
        long kj, nj, hj, kb, nb, hb;
        RezultatRruge kerko(Graf graf, CacheRrugesh.Celes k,
                Map<CacheRrugesh.Celes, RezultatRruge> cache, boolean bosh) {
            RezultatRruge r = cache == null ? null : cache.get(k);
            if (r != null) { if (bosh) hb++; else hj++; return r; }
            r = Dijkstra.gjejRrugen(graf, k.nga(), k.te(), k.profili());
            if (bosh) { kb++; nb += r.nyjeEksploruara(); }
            else { kj++; nj += r.nyjeEksploruara(); }
            if (cache != null) cache.put(k, r);
            return r;
        }
        StatistikaRrugesh rezultat() { return new StatistikaRrugesh(kj,nj,hj,kb,nb,hb); }
    }

    public record RezultatMisioneve(String varianti, List<Mision> misionet,
            List<CaktimMisioni> caktimet, Map<Integer, String> arsyetEShtyrjes, StatistikaAnijesh statistikaAnijesh, StatistikaRrugesh statistikaRrugesh) {
        public RezultatMisioneve(String varianti, List<Mision> misionet, List<CaktimMisioni> caktimet,
                Map<Integer, String> arsyetEShtyrjes, StatistikaAnijesh statistikaAnijesh) {
            this(varianti, misionet, caktimet, arsyetEShtyrjes, statistikaAnijesh, new StatistikaRrugesh(0,0,0,0,0,0));
        }
        public RezultatMisioneve(String varianti, List<Mision> misionet, List<CaktimMisioni> caktimet, Map<Integer, String> arsyetEShtyrjes) {
            this(varianti, misionet, caktimet, arsyetEShtyrjes, null, new StatistikaRrugesh(0,0,0,0,0,0));
        }
        public RezultatMisioneve {
            if (varianti == null || varianti.isBlank() || misionet == null
                    || caktimet == null || arsyetEShtyrjes == null || statistikaRrugesh == null) {
                throw new IllegalArgumentException("Rezultat i pavlefshem");
            }
            misionet = List.copyOf(misionet);
            caktimet = List.copyOf(caktimet);
            arsyetEShtyrjes = Map.copyOf(arsyetEShtyrjes);
            if (misionet.size() != caktimet.size() + arsyetEShtyrjes.size()) {
                throw new IllegalArgumentException("Cdo mision duhet te kete nje vendim");
            }
        }

        public long sasiaCaktuar() {
            long shuma = 0;
            for (CaktimMisioni c : caktimet) {
                shuma = Math.addExact(shuma, c.mision().transferimi().sasia());
            }
            return shuma;
        }

        public long sasiaShtyre() {
            long shuma = 0;
            for (Mision m : misionet) {
                if (arsyetEShtyrjes.containsKey(m.id())) {
                    shuma = Math.addExact(shuma, m.transferimi().sasia());
                }
            }
            return shuma;
        }
    }
}
