package algoritme;

import graf.Graf;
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
import model.ParashikimResursi;
import model.PlanTransferimi;
import model.Rruge;

/**
 * Greedy per misionet e Fazes 4: krahasim sipas rendit fillestar / prioritetit.
 * Nje transfer eshte i pandashem; anija duhet te jete ne planetin e nisjes.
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
        return planifiko(graf, plani, anijet, horizontDite, false);
    }

    public static RezultatMisioneve mePrioritet(Graf graf,
            RezultatShperndarjeje plani, List<Anije> anijet, int horizontDite) {
        return planifiko(graf, plani, anijet, horizontDite, true);
    }

    private static RezultatMisioneve planifiko(Graf graf, RezultatShperndarjeje plani,
            List<Anije> anijet, int horizontDite, boolean mePrioritet) {
        Objects.requireNonNull(graf, "Grafi nuk mund te jete null");
        Objects.requireNonNull(plani, "Plani i Fazes 4 nuk mund te jete null");
        Objects.requireNonNull(anijet, "Anijet nuk mund te jene null");
        if (horizontDite <= 0) throw new IllegalArgumentException("Horizonti duhet te jete pozitiv");

        List<Mision> misionet = krijoMisionet(graf, plani, horizontDite);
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
        Map<Integer, String> shtyra = new LinkedHashMap<>();
        List<CaktimMisioni> caktimet = new ArrayList<>();
        Map<Integer, Rruge> rruget = new HashMap<>();
        for (Rruge r : graf.rruget()) rruget.put(r.id(), r);

        for (Mision m : rendi) {
            PlanTransferimi t = m.transferimi();
            double karburant = 0;
            double koheBaze = 0;
            for (int id : t.idRrugeve()) {
                Rruge r = rruget.get(id);
                karburant += r.karburanti();
                koheBaze += r.koha();
            }
            Kandidat meIMiri = null;
            for (GjendjeAnije g : gjendjet.values()) {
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
                Kandidat k = new Kandidat(g, nisje, mberritje, karburant, kosto);
                if (meIMiri == null || krahaso(k, meIMiri) < 0) meIMiri = k;
            }
            if (meIMiri == null) {
                shtyra.put(m.id(), "Pa anije te realizueshme (pozicion, ngarkese, karburant, afat ose magazine)");
                continue;
            }
            GjendjeAnije g = meIMiri.gjendje();
            caktimet.add(new CaktimMisioni(m, g.anija.id(), meIMiri.nisje(),
                    meIMiri.mberritje(), meIMiri.karburant(), meIMiri.kosto(),
                    t.besueshmeria() * g.anija.besueshmeria()));
            g.planeti = t.te();
            g.eLireNgaOra = meIMiri.mberritje();
            g.karburanti = Math.max(0, g.karburanti - meIMiri.karburant());
        }
        return new RezultatMisioneve(mePrioritet ? "PRIORITET" : "RADHE",
                misionet, caktimet, shtyra);
    }

    /**
     * Kontroll konservativ ne te GJITHA oraret e mberritjeve te caktuara,
     * jo vetem ne castin e misionit te ri. Daljet nga magazina nuk zbriten:
     * kjo mund te refuzoje nje mision te mundshem, por nuk krijon mbushje te tepert.
     */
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
        Map<Integer, Rruge> sipasId = new HashMap<>();
        for (Rruge r : graf.rruget()) sipasId.put(r.id(), r);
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
                Rruge r = sipasId.get(id);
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
            if (e.getValue() > sipasId.get(e.getKey()).kapaciteti()) {
                throw new IllegalArgumentException("Kapaciteti i rruges u tejkalua ne plan");
            }
        }
        if (!perdorimStoku.equals(plani.stokRezervuar())
                || !perdorimRrugesh.equals(plani.kapacitetRezervuar())) {
            throw new IllegalArgumentException("Rezervimet e Fazes 4 nuk perputhen me planet");
        }
        return List.copyOf(misionet);
    }
}
