package algoritme;

import algoritme.ShperndarjeGreedy.RezultatShperndarjeje;

import algoritme.PlanifikimMisioneve.RezultatMisioneve;
import algoritme.PlanifikimMisioneve.StatistikaAnijesh;

import graf.Graf;
import graf.Dijkstra.RezultatRruge;
import java.util.HashMap;
import java.util.Collections;
import java.util.TreeSet;
import java.util.LinkedHashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.ArrayList;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import model.Anije;
import model.CaktimMisioni;
import model.Mision;
import model.KerkeseMisioni;
import model.NgjarjeGalaktike;
import model.PlanTransferimi;
import model.ResursPlanet;
import model.Rruge;

/**
 * Vendimet e pavarura te rrugetimit perdorin cache selektiv. Per resurse/misione,
 * kur ndryshon nje varesi e perbashket, rillogaritet faza perkatese nga fillimi.
 * Ky eshte fallback i sigurt: nuk pretendohet riplanifikim i izoluar i anijeve.
 */
public final class RiplanifikimSelektiv {
    public record Raport(String ngjarja, int cacheInvaliduar, boolean invalidimGlobal,
            boolean resurseRillogaritur, boolean misioneRillogaritur,
            Set<Integer> misioneNdryshuara, long sasiaPara, long sasiaPas,
            long sasiaCaktuarPara, long sasiaCaktuarPas) {
        public Raport { misioneNdryshuara = Collections.unmodifiableSet(new TreeSet<>(misioneNdryshuara)); }
    }

    private Graf graf;
    private List<Anije> anijet;
    private final int horizontDite;
    private final int diteRezerve;
    private final CacheRrugesh cache;
    // Rruget e misioneve te jashtme nuk varen nga stoku dhe flota.
    private final Map<CacheRrugesh.Celes, RezultatRruge> cacheMisioneJashtme =
            new LinkedHashMap<>(256, .75f, true) {
                @Override protected boolean removeEldestEntry(
                        Map.Entry<CacheRrugesh.Celes, RezultatRruge> hyrje) {
                    return size() > 8192;
                }
            };
    private RezultatShperndarjeje shperndarja;
    private RezultatMisioneve misionet;
    private StatistikaAnijesh statistikaAnijesh = new StatistikaAnijesh(0, 0, 0);
    private long planifikimeAnijesh;
    private PlanifikimMisioneve.StatistikaRrugesh statistikaRrugesh = new PlanifikimMisioneve.StatistikaRrugesh(0,0,0,0,0,0);
    private long kerkimeResurse, nyjeResurse, kandidateResurse, furnizuesArritshem, riperdorimePemeResurse;
    private void regjistroResurse(RezultatShperndarjeje r) {
        kerkimeResurse += r.kerkimeDijkstra(); nyjeResurse += r.nyjeEksploruara();
        kandidateResurse += r.kandidateVleresuar(); furnizuesArritshem += r.furnizuesArritshem();
        riperdorimePemeResurse += r.riperdorimePemeKosto();
    }
    public long kerkimeResurse() { return kerkimeResurse; }
    public long nyjeResurse() { return nyjeResurse; }
    public long kandidateResurse() { return kandidateResurse; }
    public long furnizuesArritshem() { return furnizuesArritshem; }
    public long riperdorimePemeResurse() { return riperdorimePemeResurse; }
    public PlanifikimMisioneve.StatistikaRrugesh statistikaRrugesh() { return statistikaRrugesh; }

    /** Nje regjistrim per planifikim real, jo per lexim te planit te ruajtur. */
    private RezultatMisioneve regjistro(RezultatMisioneve rezultat) {
        statistikaAnijesh = statistikaAnijesh.plus(rezultat.statistikaAnijesh());
        planifikimeAnijesh++;
        statistikaRrugesh = statistikaRrugesh.plus(rezultat.statistikaRrugesh());
        return rezultat;
    }
    public StatistikaAnijesh statistikaAnijesh() { return statistikaAnijesh; }
    public long planifikimeAnijesh() { return planifikimeAnijesh; }
    private List<KerkeseMisioni> kerkesatJashtme;
    private final MetaOptimizues meta;
    private RezultatShperndarjeje shpernda(Graf g, int h, int r) {
        return meta != null && !meta.urgjence(g,h,r) ? ShperndarjeGreedy.baze(g,h,r) : ShperndarjeGreedy.meUrgjence(g,h,r);
    }
    private RezultatMisioneve plan(Graf g, RezultatShperndarjeje p, List<Anije> a, int h, List<KerkeseMisioni> k) {
        return plan(g,p,a,h,k,null);
    }
    private RezultatMisioneve plan(Graf g, RezultatShperndarjeje p, List<Anije> a, int h, List<KerkeseMisioni> k, Map<CacheRrugesh.Celes, RezultatRruge> c) {
        if (meta != null) return PlanifikimMisioneve.adaptiv(g,p,a,h,k,c,false,meta);
        return c == null ? PlanifikimMisioneve.mePrioritet(g,p,a,h,k) : PlanifikimMisioneve.mePrioritet(g,p,a,h,k,c);
    }

    public RiplanifikimSelektiv(Graf grafFillestar, List<Anije> anijetFillestare,
            int horizontDite, int diteRezerve) {
        this(grafFillestar, anijetFillestare, horizontDite, diteRezerve, List.of());
    }

    public RiplanifikimSelektiv(Graf grafFillestar, List<Anije> anijetFillestare,
            int horizontDite, int diteRezerve, List<KerkeseMisioni> kerkesat) {
        this(grafFillestar, anijetFillestare, horizontDite, diteRezerve, kerkesat, null);
    }
    public RiplanifikimSelektiv(Graf grafFillestar, List<Anije> anijetFillestare,
            int horizontDite, int diteRezerve, List<KerkeseMisioni> kerkesat, MetaOptimizues meta) {
        this.meta = meta;
        Objects.requireNonNull(grafFillestar, "Grafi mungon");
        Objects.requireNonNull(anijetFillestare, "Flota mungon");
        if (horizontDite <= 0 || diteRezerve < 0)
            throw new IllegalArgumentException("Horizonti ose rezerva e pavlefshme");
        this.graf = kopjo(grafFillestar, null, null);
        this.anijet = List.copyOf(anijetFillestare);
        this.kerkesatJashtme = List.copyOf(kerkesat);
        this.horizontDite = horizontDite;
        this.diteRezerve = diteRezerve;
        this.shperndarja = shpernda(this.graf, horizontDite, diteRezerve);
        regjistroResurse(this.shperndarja);
        this.misionet = regjistro(plan(this.graf, shperndarja,
                this.anijet, horizontDite, kerkesatJashtme, cacheMisioneJashtme));
        this.cache = new CacheRrugesh(this.graf);
    }

    /** Mision urgjent i ri: riplanifikon misionet dhe anijet, jo parashikimet/rruget. */
    public RezultatMisioneve shtoMisionUrgjent(KerkeseMisioni kerkesa) {
        Objects.requireNonNull(kerkesa);
        if (kerkesatJashtme.stream().anyMatch(k -> k.id() == kerkesa.id()))
            throw new IllegalArgumentException("ID e misionit urgjent ekziston");
        List<KerkeseMisioni> teReja = new ArrayList<>(kerkesatJashtme);
        teReja.add(kerkesa);
        RezultatMisioneve rezultat = plan(
                graf, shperndarja, anijet, horizontDite, teReja, cacheMisioneJashtme);
        kerkesatJashtme = List.copyOf(teReja);
        misionet = regjistro(rezultat);
        return rezultat;
    }

    public Graf gjendjaGrafit() { return kopjo(graf, null, null); }

    // Vetem lexime te brendshme; rekordet jane te pandryshueshme.
    model.Planet lexoPlanet(int id) { return graf.gjejPlanet(id); }
    Rruge lexoRruge(int id) { return graf.gjejRruge(id); }
    ResursPlanet lexoResurs(int id, String lloji) { return graf.gjejResurs(id, lloji); }
    java.util.Collection<ResursPlanet> lexoResurset() { return graf.resurset(); }
    public List<Anije> anijet() { return anijet; }
    public RezultatShperndarjeje shperndarja() { return shperndarja; }
    public RezultatMisioneve misionet() { return misionet; }
    /** Variant i llogaritur mbi gjendjen aktuale; nuk zevendeson planin baze. */
    public RezultatMisioneve misionetMeRipozicionim() {
        if (meta != null) return regjistro(PlanifikimMisioneve.adaptiv(graf, shperndarja, anijet, horizontDite, kerkesatJashtme, null, true, meta));
        return regjistro(PlanifikimMisioneve.meRipozicionim(graf, shperndarja, anijet,
                horizontDite, kerkesatJashtme));
    }
    public CacheRrugesh.Statistika statistikaCache() { return cache.statistika(); }
    public RezultatRruge kerkoRrugen(int nga, int te, KostoRruges.Profili profili) {
        return cache.kerko(nga, te, profili);
    }

    public Raport perpuno(NgjarjeGalaktike ngjarja) {
        Objects.requireNonNull(ngjarja, "Ngjarja mungon");
        Graf grafIRi = graf;
        List<Anije> flotaRe = anijet;
        int idSkaji = ngjarja.idRruge();
        boolean globale = false;
        boolean rrugaNdryshoi = false;
        boolean rifreskoResurse = false;
        boolean rifreskoMisione = false;
        String pershkrim = ngjarja.tipi().name();

        switch (ngjarja.tipi()) {
            case BLLOKO_RRUGE, HAP_RRUGE, PERDITESO_RRUGE, SHTO_RRUGE -> {
                Rruge vjeter = kerkoSkaj(graf, idSkaji);
                Rruge re;
                if (ngjarja.tipi() == NgjarjeGalaktike.Tipi.SHTO_RRUGE) {
                    if (vjeter != null) throw new IllegalArgumentException("ID rruge ekziston");
                    re = ngjarja.rrugeRe();
                    globale = re.disponueshme();
                    rifreskoResurse = globale;
                } else {
                    if (vjeter == null) throw new IllegalArgumentException("ID rruge nuk ekziston");
                    if (ngjarja.tipi() == NgjarjeGalaktike.Tipi.PERDITESO_RRUGE) {
                        re = ngjarja.rrugeRe();
                        if (re.nga() != vjeter.nga() || re.te() != vjeter.te())
                            throw new IllegalArgumentException("Origjina/destinacioni i skajit nuk mund te ndryshoje");
                    } else {
                        boolean hapur = ngjarja.tipi() == NgjarjeGalaktike.Tipi.HAP_RRUGE;
                        if (vjeter.disponueshme() == hapur)
                            throw new IllegalArgumentException("Rruga e ka tashme kete disponueshmeri");
                        re = meDisponueshmeri(vjeter, hapur);
                    }
                    globale = mundTePermiresohet(vjeter, re);
                    boolean nePlan = planPerdorSkajin(idSkaji);
                    // Edhe kur kostoja e peshuar nuk ulet, kohe/karburant
                    // me te mire mund te krijojne nje transfer me afat te realizueshem.
                    rifreskoResurse = globale || nePlan
                            || (re.disponueshme() && vjeter.disponueshme()
                                    && (re.kapaciteti() > vjeter.kapaciteti()
                                        || re.koha() < vjeter.koha()
                                        || re.karburanti() < vjeter.karburanti()));
                }
                grafIRi = kopjo(graf, re, null);
                rrugaNdryshoi = true;
                // Edhe misionet e shtyra mund te mbajne nje rruge dhe rezervime
                // qe ndikojne ne misionet e tjera. Mos rillogarit resurset vetem
                // sepse nje mision i jashtem perdor skajin.
                rifreskoMisione = rifreskoResurse || misionPerdorSkajin(idSkaji);
            }
            case PRISH_ANIJE -> {
                int id = ngjarja.idAnije();
                if (anijet.stream().noneMatch(a -> a.id() == id))
                    throw new IllegalArgumentException("Anija nuk ekziston ose eshte prishur");
                flotaRe = anijet.stream().filter(a -> a.id() != id).toList();
                rifreskoMisione = misionet.caktimet().stream().anyMatch(c -> c.idAnije() == id);
            }
            case NDRYSHO_PRODHIM -> {
                ResursPlanet origjinal = graf.gjejResurs(ngjarja.idPlaneti(), ngjarja.llojiResursi());
                if (origjinal == null) throw new IllegalArgumentException("Resursi nuk ekziston");
                ResursPlanet iRi = new ResursPlanet(origjinal.idPlaneti(), origjinal.lloji(),
                        ngjarja.prodhimIRi(), origjinal.konsumiDitor(),
                        origjinal.stoku(), origjinal.kapacitetiMagazinimit(), origjinal.rendesia());
                grafIRi = kopjo(graf, null, iRi);
                rifreskoResurse = true;
                rifreskoMisione = true;
            }
        }

        // Llogaritjet behen PARA commit-it. Nese ndodh gabim, gjendja e meparshme ruhet.
        RezultatShperndarjeje shperndarjaRe = rifreskoResurse
                ? shpernda(grafIRi, horizontDite, diteRezerve)
                : shperndarja;
        RezultatMisioneve misioneRe = rifreskoMisione
                ? plan(grafIRi, shperndarjaRe, flotaRe,
                        horizontDite, kerkesatJashtme)
                : misionet;
        Set<Integer> ndryshuar = rifreskoMisione ? ndryshimetMes(misionet, misioneRe) : Set.of();
        long para = shperndarja.sasiaPlanifikuar();
        long caktuarPara = misionet.sasiaCaktuar();
        // Cache ndryshon vetem pas suksesit te te dy fazave.
        CacheRrugesh.Invalidim invalidim = rrugaNdryshoi
                ? cache.perditesoGraf(grafIRi, idSkaji, globale)
                : new CacheRrugesh.Invalidim(0, false);
        if (rrugaNdryshoi) { cacheMisioneJashtme.clear(); if (meta != null) meta.sheno(globale ? "RIPLAN_GLOBAL:permiresim" : "RIPLAN_SELEKTIV:perkeqesim"); }
        graf = grafIRi;
        anijet = flotaRe;
        if (shperndarjaRe != shperndarja) regjistroResurse(shperndarjaRe);
        shperndarja = shperndarjaRe;
        misionet = rifreskoMisione ? regjistro(misioneRe) : misioneRe;
        return new Raport(pershkrim, invalidim.numri(), invalidim.global(),
                rifreskoResurse, rifreskoMisione, ndryshuar,
                para, shperndarja.sasiaPlanifikuar(), caktuarPara, misionet.sasiaCaktuar());
    }

    /**
     * Rritja e prodhimit nuk ndryshon rrugen optimale, por prek parashikimet,
     * shperndarjen dhe caktimet. Ruajme cache-in e rrugeve te pandryshuara.
     */
    void perditesoResursetPasNdertimit(Graf iRi) {
        perditesoVendndodhjet(iRi, true, false);
    }

    /** Perdoret nga menaxhuesi i vendndodhjeve pasi ndertohet grafi i vlefshem. */
    void perditesoVendndodhjet(Graf iRi, boolean rillogarit, boolean rrugeAktiveTeReja) {
        Objects.requireNonNull(iRi, "Grafi i ri mungon");
        // Llogaritja kryhet para nderrimit te gjendjes: gabimet nuk prekin cache-in.
        RezultatShperndarjeje shperndarjaRe = rillogarit
                ? shpernda(iRi, horizontDite, diteRezerve) : shperndarja;
        RezultatMisioneve misioneRe = rillogarit
                ? plan(iRi, shperndarjaRe, anijet,
                        horizontDite, kerkesatJashtme) : misionet;
        cache.perditesoGraf(iRi, 0, rrugeAktiveTeReja);
        if (meta != null && rrugeAktiveTeReja) meta.sheno("RIPLAN_GLOBAL:topologji_re");
        // Mund te kete edhe ndryshime te planeteve/skajeve nga API-ja.
        cacheMisioneJashtme.clear();
        graf = iRi;
        if (shperndarjaRe != shperndarja) regjistroResurse(shperndarjaRe);
        shperndarja = shperndarjaRe;
        misionet = rillogarit ? regjistro(misioneRe) : misioneRe;
    }

    /**
     * Sinkronizon stoqet dhe pozicionet fizike per nje ri-planifikim te ardhshem.
     * Kohet e disponueshmerise dhe afatet e kerkesave jane relative ndaj ores
     * se momentit te sinkronizimit. Rruget nuk ndryshojne ketu, ndaj cache-i
     * i Dijkstra-s mund te ruhet.
     */
    void perditesoGjendjenFizike(Graf grafFizik, List<Anije> flotaFizike,
            List<KerkeseMisioni> kerkesatAktive) {
        perditesoGjendjenFizike(grafFizik, flotaFizike, kerkesatAktive, false);
    }

    void perditesoGjendjenFizike(Graf grafFizik, List<Anije> flotaFizike,
            List<KerkeseMisioni> kerkesatAktive, boolean konsumDinamik) {
        Objects.requireNonNull(grafFizik, "Grafi fizik mungon");
        Objects.requireNonNull(flotaFizike, "Flota fizike mungon");
        Objects.requireNonNull(kerkesatAktive, "Kerkesat aktive mungojne");
        Graf iRi = kopjo(grafFizik, null, null);
        // Sinkronizimi fizik nuk lejohet te anashkaloje invalidimin e cache-it.
        if (iRi.numriRrugeve() != graf.numriRrugeve()
                || iRi.numriPlanetave() != graf.numriPlanetave()
                || iRi.numriResurseve() != graf.numriResurseve())
            throw new IllegalArgumentException("Topologjia ndryshon jashte mekanizmit te ngjarjeve");
        for (Rruge r : iRi.rruget())
            if (!r.equals(graf.gjejRruge(r.id())))
                throw new IllegalArgumentException("Rruga u ndryshua pa invalidim cache-i");
        for (ResursPlanet r : iRi.resurset()) {
            ResursPlanet vjeter = graf.gjejResurs(r.idPlaneti(), r.lloji());
            if (vjeter == null || r.prodhimiDitor() != vjeter.prodhimiDitor()
                    || (!konsumDinamik && r.konsumiDitor() != vjeter.konsumiDitor())
                    || r.kapacitetiMagazinimit() != vjeter.kapacitetiMagazinimit()
                    || r.rendesia() != vjeter.rendesia())
                throw new IllegalArgumentException("Ndryshimi i normave kerkon nje ngjarje");
        }
        List<Anije> flotaRe = List.copyOf(flotaFizike);
        List<KerkeseMisioni> kerkesatRe = List.copyOf(kerkesatAktive);
        RezultatShperndarjeje shperndarjaRe = shpernda(
                iRi, horizontDite, diteRezerve);
        RezultatMisioneve misioneRe = plan(
                iRi, shperndarjaRe, flotaRe, horizontDite, kerkesatRe, cacheMisioneJashtme);
        // Ky operacion nuk eshte per ndryshimin e rrugeve: eventet perdorin perpuno().
        cache.perditesoGraf(iRi, 0, false);
        graf = iRi;
        anijet = flotaRe;
        kerkesatJashtme = kerkesatRe;
        if (shperndarjaRe != shperndarja) regjistroResurse(shperndarjaRe);
        shperndarja = shperndarjaRe;
        misionet = regjistro(misioneRe);
    }

    private boolean planPerdorSkajin(int id) {
        for (PlanTransferimi p : shperndarja.planet()) {
            if (p.idRrugeve().contains(id)) return true;
        }
        return false;
    }

    private boolean misionPerdorSkajin(int id) {
        for (Mision m : misionet.misionet()) {
            if (m.transferimi().idRrugeve().contains(id)) return true;
        }
        return false;
    }

    /** Krahasimi sipas ID-ve te misioneve te gjeneruara; nuk jane ID globale te qendrueshme. */
    private static Set<Integer> ndryshimetMes(RezultatMisioneve a, RezultatMisioneve b) {
        Map<Integer, Mision> m1 = new HashMap<>(), m2 = new HashMap<>();
        Map<Integer, CaktimMisioni> c1 = new HashMap<>(), c2 = new HashMap<>();
        for (Mision m : a.misionet()) m1.put(m.id(), m);
        for (Mision m : b.misionet()) m2.put(m.id(), m);
        for (CaktimMisioni c : a.caktimet()) c1.put(c.mision().id(), c);
        for (CaktimMisioni c : b.caktimet()) c2.put(c.mision().id(), c);
        Set<Integer> ids = new LinkedHashSet<>(m1.keySet());
        ids.addAll(m2.keySet());
        Set<Integer> ndryshuar = new LinkedHashSet<>();
        for (int id : ids) {
            if (!Objects.equals(m1.get(id), m2.get(id))
                    || !Objects.equals(c1.get(id), c2.get(id))
                    || !Objects.equals(a.arsyetEShtyrjes().get(id), b.arsyetEShtyrjes().get(id)))
                ndryshuar.add(id);
        }
        return ndryshuar;
    }

    private static boolean mundTePermiresohet(Rruge vjeter, Rruge re) {
        if (!vjeter.disponueshme()) return re.disponueshme();
        if (!re.disponueshme()) return false;
        for (KostoRruges.Profili p : KostoRruges.Profili.values()) {
            if (KostoRruges.llogarit(re, p) < KostoRruges.llogarit(vjeter, p))
                return true;
        }
        return false;
    }

    private static Rruge kerkoSkaj(Graf g, int id) {
        return g.gjejRruge(id);
    }

    private static Rruge meDisponueshmeri(Rruge r, boolean hapur) {
        return new Rruge(r.id(), r.nga(), r.te(), r.distanca(), r.koha(),
                r.karburanti(), r.rreziku(), r.kapaciteti(), r.besueshmeria(), hapur, r.wormhole());
    }

    /** Nderto graf te ri pa mutuar objektet origjinale. */
    private static Graf kopjo(Graf origjinal, Rruge skaji, ResursPlanet resursi) {
        Graf iRi = new Graf();
        for (var p : origjinal.planetet()) iRi.shtoPlanet(p);
        boolean zevendesoi = false;
        for (Rruge r : origjinal.rruget()) {
            if (skaji != null && skaji.id() == r.id()) {
                iRi.shtoRruge(skaji);
                zevendesoi = true;
            } else iRi.shtoRruge(r);
        }
        if (skaji != null && !zevendesoi) iRi.shtoRruge(skaji);
        for (ResursPlanet r : origjinal.resurset())
            iRi.shtoResurs(resursi != null && resursi.idPlaneti() == r.idPlaneti()
                    && resursi.lloji().equals(r.lloji()) ? resursi : r);
        return iRi;
    }
}
