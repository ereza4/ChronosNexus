package algoritme;

import algoritme.PlanifikimMisioneve.RezultatMisioneve;

import algoritme.Knapsack.RezultatKnapsack;

import graf.Graf;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import model.Anije;
import model.CaktimMisioni;
import model.Mision;
import model.KerkeseMisioni;
import model.NgjarjeKohore;
import model.Rruge;
import model.ResursPlanet;

/** Simulim determinist i nisjeve dhe mberritjeve mbi kopje te gjendjes fillestare. */
public final class SimulimEkzekutimi {
    private static final double EPS = 1e-8;
    private SimulimEkzekutimi() { }

    // 0=mberritje, 1=marrje ngarkese pas udhetimit bosh, 2=nisje.
    private record Veprim(double ora, int tipi, CaktimMisioni c) { }
    private static boolean rrugeAktive(Graf graf, List<Integer> skajet, int nga, int te) {
        for (int id : skajet) {
            Rruge r = graf.gjejRruge(id);
            if (r == null || !r.disponueshme() || r.nga() != nga) return false;
            nga = r.te();
        }
        return nga == te;
    }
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
            veprimet.add(new Veprim(c.nisjeOre(), 2, c));
            if (c.ripozicionim() != null) {
                if (!rrugeAktive(graf, c.ripozicionim().idRrugeve(), c.planetiNisjes(), t.nga())
                        || !rrugeAktive(graf, t.idRrugeve(), t.nga(), t.te()))
                    throw new IllegalArgumentException("Rruge e pavlefshme per ripozicionim");
                veprimet.add(new Veprim(c.ripozicionim().oraMarrjes(), 1, c));
            }
            double vonesa = ndikimet.getOrDefault(c.mision().id(), NdikimPasigurie.PA_NDIKIM).vonesaOre();
            double mberritje = c.mberritjeOre() + vonesa;
            if (!Double.isFinite(mberritje))
                throw new IllegalArgumentException("Ora e mberritjes tejkalon kufirin numerik");
            veprimet.add(new Veprim(mberritje, 0, c));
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
                .thenComparingInt(Veprim::tipi)
                .thenComparingInt(v -> v.c().mision().id()));
        long dorezuar = 0, humbur = 0;
        double kosto = 0, karburant = 0;
        for (Veprim v : veprimet) {
            if (v.ora() > deriNeOre + EPS) break;
            CaktimMisioni c = v.c();
            int id = c.mision().id();
            var t = c.mision().transferimi();
            GjendjeAnije a = gjendje.get(c.idAnije());
            var bosh = c.ripozicionim();
            if (v.tipi() == 2 && bosh != null) {
                if (a.planeti != bosh.nga() || a.lireNga > v.ora() + EPS
                        || a.karburanti + EPS < c.karburantPerdorur()) {
                    status.put(id, "SHTYRE");
                    arsye.put(id, "Ripozicionimi i pamundur");
                    continue;
                }
                a.karburanti = Math.max(0, a.karburanti - bosh.karburant());
                a.lireNga = bosh.oraMarrjes();
                karburant += bosh.karburant();
                kosto += bosh.kosto();
                status.put(id, "NE_RIPOZICIONIM");
                continue;
            }
            if (v.tipi() == 1 || v.tipi() == 2) {
                if (v.tipi() == 1) {
                    if (!"NE_RIPOZICIONIM".equals(status.get(id))) continue;
                    a.planeti = t.nga();
                }
                double fuelNisje = c.karburantPerdorur() - (bosh == null ? 0 : bosh.karburant());
                double kostoNisje = c.kostoOperative() - (bosh == null ? 0 : bosh.kosto());
                String nga = t.nga() + ":" + t.lloji();
                if (a.planeti != t.nga() || a.lireNga > v.ora() + EPS
                        || a.karburanti + EPS < fuelNisje
                        || stok.get(nga) < t.sasia()) {
                    status.put(id, "SHTYRE");
                    arsye.put(id, "Nisja e pamundur ne gjendjen faktike");
                    continue;
                }
                stok.put(nga, stok.get(nga) - t.sasia());
                a.karburanti = Math.max(0, a.karburanti - fuelNisje);
                a.lireNga = c.mberritjeOre() + ndikimet.getOrDefault(id, NdikimPasigurie.PA_NDIKIM).vonesaOre();
                status.put(id, "NE_UDHETIM");
                karburant += fuelNisje;
                kosto += kostoNisje;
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
    /**
     * Simulimi i integruar mbi nje gjendje fizike te vetme. Nuk ndryshon
     * grafikun/anijet e hyrjes. Planifikimi ekzekutohet perseri vetem ne
     * ndryshime te gjendjes, pa prekur misionet qe tashme jane nisur.
     * Prodhimi/konsumi llogariten proporcionalisht me intervalin mes
     * ngjarjeve, por stoku mbyllet vetem ne oret 24,48,... . Ndryshimet
     * ne kufirin e dites hyjne ne fuqi ne diten PASUESE.
     */
    public record GjendjaAnije(int id, int planetParaMberritjes,
            double karburantiMbetur, double eLireNgaOra, boolean neUdhetim) { }

    /** Distanca e perfunduar: vetem udhetimet qe arrijne me sukses fizik.
     * Distanca e vleresuar: progres linear ne intervalin e udhetimit, perfshire vonesen.
     * Risku i nisjeve: shuma e probabiliteteve te deshtimit sipas modelit.
     * Vonesa e caktuar: shuma e vonesave te gjeneruara ne nisje, edhe per udhetimet aktive. */
    public record StatistikaKronologjike(long riplanifikimNs, long kerkimeDijkstraResurse,
            long nyjeDijkstraResurse, long kandidateResurse, long furnizuesTeArritshem,
            long nisjeBosh, long suksesBosh, long deshtimBosh, long nisjeNgarkuar,
            long deshtimProbabilistikNgarkuar, long udhetimeMeVonese,
            double vonesaCaktuarOre, double distanceBoshPerf, double distanceNgarkuarPerf,
            long planifikimeAnijesh, PlanifikimMisioneve.StatistikaAnijesh statistikaAnijesh,
            PlanifikimMisioneve.StatistikaRrugesh statistikaRrugesh,
            double distanceBoshVleresuar, double distanceNgarkuarVleresuar, double riskTotalParashikuar, double rrezikSkajeshNisur,
            long riperdorimePemeResurse, long kohePerditesimeshShteseNs, long perditesimeShtese) {
        public long koheRiplanifikimiGjithsejNs() { return riplanifikimNs + kohePerditesimeshShteseNs; }
        public double distanceTotalVleresuar() { return distanceBoshVleresuar + distanceNgarkuarVleresuar; }
        public long kerkimeDijkstraTotal() { return kerkimeDijkstraResurse + statistikaRrugesh.kerkimeJashtme() + statistikaRrugesh.kerkimeBosh(); }
        public long nyjeDijkstraTotal() { return nyjeDijkstraResurse + statistikaRrugesh.nyjeJashtme() + statistikaRrugesh.nyjeBosh(); }
        public double riskMesatarParashikuar() { return nisjeBosh + nisjeNgarkuar == 0 ? 0 : riskTotalParashikuar / (nisjeBosh + nisjeNgarkuar); }
        public long boshAktive() { return nisjeBosh - suksesBosh - deshtimBosh; }
        public double reduktimKandidate() { return furnizuesTeArritshem == 0 ? 0 :
                100.0 * (furnizuesTeArritshem - kandidateResurse) / furnizuesTeArritshem; }
    }

    public record RezultatIntegruar(RezultatEkzekutimi ekzekutimi, Graf gjendjaFinale,
            Map<Integer, GjendjaAnije> anijetFinale,
            long mungesaReale, long humbjeNgaKapaciteti,
            int ngjarjeTePerpunuara, int ndertimeTePerfunduara,
            int riplanifikime, int misioneTeShtyraNePlan,
            Map<String, Long> nevojaNetoSipasResursit,
            Map<String, Long> mungesaSipasResursit,
            List<Integer> idsNdertimeveTePerfunduara, StatistikaKronologjike statistika,
            ModelCivilizimi.Rezultat demografia) {
        public RezultatIntegruar {
            Objects.requireNonNull(statistika);
            Objects.requireNonNull(ekzekutimi);
            Objects.requireNonNull(gjendjaFinale);
            anijetFinale = Map.copyOf(anijetFinale);
            nevojaNetoSipasResursit = Map.copyOf(Objects.requireNonNull(nevojaNetoSipasResursit));
            mungesaSipasResursit = Map.copyOf(Objects.requireNonNull(mungesaSipasResursit));
            idsNdertimeveTePerfunduara = List.copyOf(Objects.requireNonNull(idsNdertimeveTePerfunduara));
            for (var e : nevojaNetoSipasResursit.entrySet())
                if (e.getValue() < 0) throw new IllegalArgumentException("Nevoje neto negative");
            long shumaMungesave = 0;
            for (var e : mungesaSipasResursit.entrySet()) {
                if (e.getValue() < 0 || e.getValue() > nevojaNetoSipasResursit.getOrDefault(e.getKey(), 0L))
                    throw new IllegalArgumentException("Mungese mbi nevojen neto");
                shumaMungesave = Math.addExact(shumaMungesave, e.getValue());
            }
            if (shumaMungesave != mungesaReale || idsNdertimeveTePerfunduara.size() != ndertimeTePerfunduara
                    || idsNdertimeveTePerfunduara.stream().distinct().count() != ndertimeTePerfunduara)
                throw new IllegalArgumentException("Statistika kronologjike jokonsistente");
            if (mungesaReale < 0 || humbjeNgaKapaciteti < 0
                    || ngjarjeTePerpunuara < 0 || ndertimeTePerfunduara < 0
                    || riplanifikime < 0 || misioneTeShtyraNePlan < 0)
                throw new IllegalArgumentException("Statistika te pavlefshme");
        }
    }

    public static RezultatIntegruar ekzekutoIntegruar(Graf graf, List<Anije> anijet,
            int horizontDite, int diteRezerve, RezultatKnapsack investimet,
            List<NgjarjeKohore> ngjarjet, double deriNeOre) {
        return ekzekutoIntegruar(graf, anijet, horizontDite, diteRezerve,
                investimet, List.of(), ngjarjet, deriNeOre);
    }

    public static RezultatIntegruar ekzekutoIntegruar(Graf graf, List<Anije> anijet,
            int horizontDite, int diteRezerve, RezultatKnapsack investimet,
            List<KerkeseMisioni> kerkesatFillestare,
            List<NgjarjeKohore> ngjarjet, double deriNeOre) {
        return ekzekutoIntegruar(graf, anijet, horizontDite, diteRezerve,
                investimet, kerkesatFillestare, ngjarjet, deriNeOre, 0.0);
    }

    /**
     * Variant heuristik: grupon vetem ri-planifikimet e shkaktuara nga
     * mberritjet, me vonese maksimale {@code intervalRiplanifikimiOre}.
     * Ndryshimet e dites, ndertimet dhe ngjarjet e jashtme procesohen menjehere.
     * Vlera zero ruan sjelljen e sakte te implementimit origjinal.
     */
    public static RezultatIntegruar ekzekutoIntegruar(Graf graf, List<Anije> anijet,
            int horizontDite, int diteRezerve, RezultatKnapsack investimet,
            List<KerkeseMisioni> kerkesatFillestare,
            List<NgjarjeKohore> ngjarjet, double deriNeOre,
            double intervalRiplanifikimiOre) {
        return ekzekutoIntegruar(graf, anijet, horizontDite, diteRezerve, investimet,
                kerkesatFillestare, ngjarjet, deriNeOre, intervalRiplanifikimiOre, false);
    }

    /** Varianti eksperimental: ripozicionimet ekzekutohen bosh dhe riplanifikohen ne mberritje. */
    public static RezultatIntegruar ekzekutoIntegruar(Graf graf, List<Anije> anijet,
            int horizontDite, int diteRezerve, RezultatKnapsack investimet,
            List<KerkeseMisioni> kerkesatFillestare, List<NgjarjeKohore> ngjarjet,
            double deriNeOre, double intervalRiplanifikimiOre, boolean ripoziciono) {
        if (!Double.isFinite(intervalRiplanifikimiOre) || intervalRiplanifikimiOre < 0)
            throw new IllegalArgumentException("Interval i pavlefshem i riplanifikimit");
        return new Kronologji(graf, anijet, horizontDite, diteRezerve,
                investimet, kerkesatFillestare, ngjarjet, deriNeOre,
                intervalRiplanifikimiOre, ripoziciono, null, null, null).ekzekuto();
    }

    /** Vonesa uniforme ne ore; deshtimi kontrollohet ne fund te udhetimit. */
    public record PasiguriKronologjike(long seed, double vonesaMaksOre) {
        public PasiguriKronologjike {
            if (!Double.isFinite(vonesaMaksOre) || vonesaMaksOre < 0)
                throw new IllegalArgumentException("Vonese e pavlefshme");
        }
    }

    public static RezultatIntegruar ekzekutoProbabilistik(Graf graf, List<Anije> anijet,
            int horizontDite, int diteRezerve, RezultatKnapsack investimet,
            List<KerkeseMisioni> kerkesat, List<NgjarjeKohore> ngjarjet,
            double deri, boolean ripoziciono, PasiguriKronologjike pasiguri) {
        return new Kronologji(graf, anijet, horizontDite, diteRezerve, investimet,
                kerkesat, ngjarjet, deri, 0, ripoziciono,
                Objects.requireNonNull(pasiguri), null, null).ekzekuto();
    }

    /** Modeli demografik opsional, i kombinueshem me pasigurine dhe ripozicionimin. */
    public static RezultatIntegruar ekzekutoCivilizim(Graf graf, List<Anije> anijet,
            int horizontDite, int diteRezerve, RezultatKnapsack investimet,
            List<KerkeseMisioni> kerkesat, List<NgjarjeKohore> ngjarjet,
            double deri, boolean ripoziciono, PasiguriKronologjike pasiguri,
            ModelCivilizimi.Konfigurim konfigurim) {
        return new Kronologji(graf, anijet, horizontDite, diteRezerve, investimet,
                kerkesat, ngjarjet, deri, 0, ripoziciono, pasiguri,
                Objects.requireNonNull(konfigurim), null).ekzekuto();
    }

    public static RezultatIntegruar ekzekutoAdaptiv(Graf graf, List<Anije> anijet,
            int h, int r, RezultatKnapsack investimet, List<KerkeseMisioni> k,
            List<NgjarjeKohore> ngjarjet, double deri, boolean bosh, PasiguriKronologjike pasiguri,
            ModelCivilizimi.Konfigurim civilizim, MetaOptimizues meta) {
        return new Kronologji(graf, anijet, h, r, investimet, k, ngjarjet, deri, 0, bosh, pasiguri, civilizim, Objects.requireNonNull(meta)).ekzekuto();
    }

    /** Motori kronologjik eshte pjese e te njejtit simulator, jo simulator i dyte. */
    private static final class Kronologji {
        private final RiplanifikimSelektiv kontrollues;
        private final ModelCivilizimi demografia;
        private final MenaxhimInfrastrukture ndertimet;
        private final List<NgjarjeKohore> ngjarjet;
        private final double deri;
        private final double intervalRiplanifikimi;
        private final boolean ripoziciono;
        private final PasiguriKronologjike pasiguri;
        private final java.util.Random rast;
        private final Set<Integer> deshtimeProbabilistike = new HashSet<>();
        private final Map<Integer, KerkeseMisioni> urgjencaNeUdhetim = new HashMap<>();
        private boolean ndryshimOrari;

        private long riplanNs, kohePerditesimeshShteseNs, perditesimeShtese;
        private long nisjeBosh, suksesBosh, deshtimBosh, nisjeNgarkuar, deshtimProbNgarkuar, meVonese;
        private double vonesaTotale, distanceBosh, distanceNgarkuar;
        private record UdhetimMatje(double distance, double nisje, double fund, boolean bosh) { }
        private final Map<Integer, UdhetimMatje> matjeAktive = new LinkedHashMap<>();
        private double distanceBoshVleresuar, distanceNgarkuarVleresuar, riskTotal, rrezikSkajesh;
        private void matNisje(int id, double fund, boolean bosh, double besueshmeria, List<Integer> skaje) {
            double distance = 0;
            for (int skaj : skaje) {
                Rruge r = kontrollues.lexoRruge(skaj);
                rrezikSkajesh += r.rreziku(); distance += r.distanca();
            }
            matjeAktive.put(id, new UdhetimMatje(distance, ora, fund, bosh));
            riskTotal += 1 - besueshmeria;
        }
        private void matFund(int id) {
            UdhetimMatje u = matjeAktive.remove(id);
            double fraksion = u.fund() <= u.nisje() ? 1 : Math.max(0, Math.min(1, (ora-u.nisje())/(u.fund()-u.nisje())));
            if (u.bosh()) distanceBoshVleresuar += u.distance()*fraksion;
            else distanceNgarkuarVleresuar += u.distance()*fraksion;
        }
        private double vonesa(int id, double besueshmeria) {
            if (rast == null) return 0;
            if (rast.nextDouble() >= besueshmeria) deshtimeProbabilistike.add(id);
            double d = rast.nextDouble() * pasiguri.vonesaMaksOre();
            if (d > EPS) meVonese++;
            vonesaTotale += d;
            return d;
        }
        private void riktheUrgjencen(int id) {
            KerkeseMisioni k = urgjencaNeUdhetim.remove(id);
            if (k != null && k.afatiOre() > ora + EPS) urgjencat.put(k.id(), k);
        }
        private record UdhetimBosh(int idMisioni, int destinacion, double oraMarrjes) { }
        private final Map<Integer, UdhetimBosh> udhetimeBosh = new LinkedHashMap<>();
        private double riplanifikimiArdhshem;
        private boolean mberritjePaRiplanifikim;
        private final Map<String, Long> stok = new LinkedHashMap<>();
        private final Map<String, Double> netoDitor = new HashMap<>();
        private final Map<String, Double> mbetjeFraksionale = new HashMap<>();
        private final Map<String, Long> nevojaNetoSipasResursit = new LinkedHashMap<>();
        private final Map<String, Long> mungesaSipasResursit = new LinkedHashMap<>();
        private final List<Integer> idNdertimeveTePerfunduara = new ArrayList<>();
        private final Map<Integer, Anije> flota = new LinkedHashMap<>();
        private final Map<Integer, GjendjeAnije> anijet = new LinkedHashMap<>();
        private final Map<Integer, KerkeseMisioni> urgjencat = new LinkedHashMap<>();
        private final Set<Integer> idKerkesash = new HashSet<>();
        private final Map<Integer, Integer> lidhjeUrgjence = new HashMap<>();
        private final Map<Integer, String> status = new LinkedHashMap<>();
        private final Map<Integer, String> arsye = new LinkedHashMap<>();
        private final Map<Integer, CaktimMisioni> neUdhetim = new LinkedHashMap<>();
        private final List<CaktimMisioni> tePlanifikuara = new ArrayList<>();
        private double ora, oraIntegrimit;
        private int indexNgjarjes, ditaTjeter = 1, idMisioni = 1;
        private int ngjarjeKryera, ndertimeKryera, numriRiplanifikimeve, teShtyra;
        private long dorezuar, humbur, mungesa, mbetje;
        private double karburant, kosto;

        Kronologji(Graf graf, List<Anije> anijetFillestare,
                int horizontDite, int diteRezerve, RezultatKnapsack investimet,
                List<KerkeseMisioni> kerkesatFillestare,
                List<NgjarjeKohore> ngjarjet, double deri,
                double intervalRiplanifikimi, boolean ripoziciono, PasiguriKronologjike pasiguri, ModelCivilizimi.Konfigurim konfigurim, MetaOptimizues meta) {
            Objects.requireNonNull(graf, "Grafi mungon");
            Objects.requireNonNull(anijetFillestare, "Flota mungon");
            Objects.requireNonNull(investimet, "Investimet mungojne");
            this.ngjarjet = List.copyOf(Objects.requireNonNull(ngjarjet, "Ngjarjet mungojne"));
            if (!Double.isFinite(deri) || deri < 0)
                throw new IllegalArgumentException("Ora perfundimtare e pavlefshme");
            this.deri = deri;
            this.demografia = konfigurim == null ? null : new ModelCivilizimi(graf, konfigurim);
            this.intervalRiplanifikimi = intervalRiplanifikimi;
            this.ripoziciono = ripoziciono;
            this.pasiguri = pasiguri;
            this.rast = pasiguri == null ? null : new java.util.Random(pasiguri.seed());
            for (KerkeseMisioni k : List.copyOf(Objects.requireNonNull(
                    kerkesatFillestare, "Kerkesat fillestare mungojne"))) {
                if (!idKerkesash.add(k.id()))
                    throw new IllegalArgumentException("ID e kerkeses e perseritur");
                urgjencat.put(k.id(), k);
            }
            double eFundit = -1;
            for (NgjarjeKohore n : this.ngjarjet) {
                if (n.ora() < eFundit)
                    throw new IllegalArgumentException("Ngjarjet duhet te jene kronologjike");
                eFundit = n.ora();
            }
            for (ResursPlanet r : graf.resurset())
                stok.put(r.idPlaneti() + ":" + r.lloji(), r.stoku());
            for (Anije a : anijetFillestare) {
                if (a == null || graf.gjejPlanet(a.planetiAktual()) == null
                        || flota.putIfAbsent(a.id(), a) != null)
                    throw new IllegalArgumentException("Anije e pavlefshme ose e dyfishuar");
                anijet.put(a.id(), new GjendjeAnije(a));
            }
            kontrollues = new RiplanifikimSelektiv(graf, anijetFillestare,
                    horizontDite, diteRezerve, List.of(), meta);
            ndertimet = new MenaxhimInfrastrukture(kontrollues);
            ndertimet.fillo(investimet, 0);
        }

        RezultatIntegruar ekzekuto() {
            ora = 0;
            boolean fillimi = true;
            while (true) {
                akumuloDeriNe(ora);
                boolean ndryshoi = fillimi || ndryshimOrari;
                ndryshimOrari = false;
                fillimi = false;
                // Mberritjet ne nje ore trajtohen para bllokimeve dhe nisjeve.
                boolean kishteMberritje = mberritjet();
                ndryshoi |= mberritjetBosh();
                if (intervalRiplanifikimi == 0) ndryshoi |= kishteMberritje;
                else mberritjePaRiplanifikim |= kishteMberritje;
                // Per nje dite te plote perdoren normat e periudhes paraprake.
                if (ditaTjeter * 24.0 <= ora + EPS) {
                    prodhoDheKonsumo();
                    ditaTjeter++;
                    ndryshoi = true;
                }
                // Sinkronizimi ruan stokun fizik para ndryshimit te normave.
                if (kaNdertimTani()) {
                    long fillimPerditesimi = System.nanoTime();
                    sinkronizo();
                    List<Integer> perfunduara = ndertimet.avancoDeriNe(ora);
                    idNdertimeveTePerfunduara.addAll(perfunduara);
                    ndertimeKryera += perfunduara.size();
                    kohePerditesimeshShteseNs += System.nanoTime() - fillimPerditesimi;
                    perditesimeShtese++;
                    ndryshoi = true;
                }
                while (indexNgjarjes < ngjarjet.size()
                        && ngjarjet.get(indexNgjarjes).ora() <= ora + EPS) {
                    long fillimPerditesimi = System.nanoTime();
                    sinkronizo();
                    NgjarjeKohore n = ngjarjet.get(indexNgjarjes++);
                    if (n.misionUrgjent() != null) {
                        KerkeseMisioni k = n.misionUrgjent();
                        if (!idKerkesash.add(k.id()))
                            throw new IllegalArgumentException("ID urgjence e perseritur");
                        urgjencat.put(k.id(), k);
                    } else if (n.vendndodhje() != null) {
                        new MenaxhimVendndodhjesh(kontrollues).apliko(n.vendndodhje());
                        if (n.vendndodhje() instanceof NgjarjeKohore.Popullsi p) {
                            if (demografia != null) demografia.ndryshoPopullsi(p.idPlaneti(), p.popullsia());
                        } else if (n.vendndodhje() instanceof NgjarjeKohore.VendndodhjeRe v) {
                            for (ResursPlanet r : v.resurset())
                                stok.put(r.idPlaneti() + ":" + r.lloji(), r.stoku());
                            if (demografia != null) demografia.shtoVendndodhje(v.nyja(), v.resurset());
                        }
                    } else {
                        if (n.ndryshim().tipi() == model.NgjarjeGalaktike.Tipi.PRISH_ANIJE)
                            prishAnijen(n.ndryshim().idAnije());
                        kontrollues.perpuno(n.ndryshim());
                    }
                    ngjarjeKryera++;
                    kohePerditesimeshShteseNs += System.nanoTime() - fillimPerditesimi;
                    perditesimeShtese++;
                    ndryshoi = true;
                }
                if (mberritjePaRiplanifikim && ora + EPS >= riplanifikimiArdhshem)
                    ndryshoi = true;
                if (ndryshoi) {
                    riplanifiko();
                    mberritjePaRiplanifikim = false;
                    riplanifikimiArdhshem = ora + intervalRiplanifikimi;
                }
                nisjet();
                if (ndryshimOrari) continue;
                if (ora >= deri - EPS) break;
                double tjeter = deri;
                if (indexNgjarjes < ngjarjet.size())
                    tjeter = Math.min(tjeter, ngjarjet.get(indexNgjarjes).ora());
                tjeter = Math.min(tjeter, ditaTjeter * 24.0);
                if (mberritjePaRiplanifikim)
                    tjeter = Math.min(tjeter, riplanifikimiArdhshem);
                for (var n : ndertimet.ndertimet())
                    if (!n.perfunduar()) tjeter = Math.min(tjeter, n.perfundimOre());
                for (CaktimMisioni c : tePlanifikuara)
                    if (c.nisjeOre() > ora + EPS) tjeter = Math.min(tjeter, c.nisjeOre());
                for (CaktimMisioni c : neUdhetim.values())
                    if (c.mberritjeOre() > ora + EPS)
                        tjeter = Math.min(tjeter, c.mberritjeOre());
                for (UdhetimBosh u : udhetimeBosh.values())
                    tjeter = Math.min(tjeter, u.oraMarrjes());
                if (tjeter <= ora + EPS)
                    throw new IllegalStateException("Koha e simulimit nuk perparon");
                ora = tjeter;
            }
            for (int id : List.copyOf(matjeAktive.keySet())) matFund(id);
            RezultatEkzekutimi rezultati = new RezultatEkzekutimi(status, arsye,
                    stok, dorezuar, humbur, karburant, kosto, deri);
            return new RezultatIntegruar(rezultati, grafMeStok(), gjendjaAnijeve(),
                    mungesa, mbetje, ngjarjeKryera, ndertimeKryera,
                    numriRiplanifikimeve, teShtyra, nevojaNetoSipasResursit,
                    mungesaSipasResursit, idNdertimeveTePerfunduara,
                    new StatistikaKronologjike(riplanNs, kontrollues.kerkimeResurse(), kontrollues.nyjeResurse(), kontrollues.kandidateResurse(), kontrollues.furnizuesArritshem(),
                    nisjeBosh, suksesBosh, deshtimBosh, nisjeNgarkuar, deshtimProbNgarkuar, meVonese,
                    vonesaTotale, distanceBosh, distanceNgarkuar,
                    kontrollues.planifikimeAnijesh(), kontrollues.statistikaAnijesh(), kontrollues.statistikaRrugesh(),
                    distanceBoshVleresuar, distanceNgarkuarVleresuar, riskTotal, rrezikSkajesh,
                    kontrollues.riperdorimePemeResurse(), kohePerditesimeshShteseNs, perditesimeShtese),
                    demografia == null ? null : demografia.rezultat());
        }

        /** Per anijet ne udhetim pozicioni eshte origjina e fundit, jo destinacioni. */
        private Map<Integer, GjendjaAnije> gjendjaAnijeve() {
            Set<Integer> neRruge = new HashSet<>(udhetimeBosh.keySet());
            for (CaktimMisioni c : neUdhetim.values()) neRruge.add(c.idAnije());
            Map<Integer, GjendjaAnije> rezultat = new LinkedHashMap<>();
            for (var e : anijet.entrySet()) {
                GjendjeAnije a = e.getValue();
                rezultat.put(e.getKey(), new GjendjaAnije(e.getKey(), a.planeti,
                        a.karburanti, a.lireNga, neRruge.contains(e.getKey())));
            }
            return rezultat;
        }

        private boolean kaNdertimTani() {
            for (var n : ndertimet.ndertimet())
                if (!n.perfunduar() && n.perfundimOre() <= ora + EPS) return true;
            return false;
        }

        private Graf grafMeStok() {
            Graf baza = kontrollues.gjendjaGrafit();
            Graf fizik = new Graf();
            for (var p : baza.planetet()) fizik.shtoPlanet(demografia == null ? p : demografia.planet(p));
            for (Rruge r : baza.rruget()) fizik.shtoRruge(r);
            for (ResursPlanet r : baza.resurset()) {
                String k = r.idPlaneti() + ":" + r.lloji();
                fizik.shtoResurs(new ResursPlanet(r.idPlaneti(), r.lloji(),
                        r.prodhimiDitor(), demografia == null ? r.konsumiDitor() : demografia.konsum(r), stok.get(k),
                        r.kapacitetiMagazinimit(), r.rendesia()));
            }
            return fizik;
        }

        private List<Anije> flotaAktuale() {
            List<Anije> rezultat = new ArrayList<>();
            Map<Integer, CaktimMisioni> udhetimeSipasAnijes = new HashMap<>();
            for (CaktimMisioni c : neUdhetim.values())
                udhetimeSipasAnijes.putIfAbsent(c.idAnije(), c);
            for (Anije metadata : flota.values()) {
                GjendjeAnije g = anijet.get(metadata.id());
                if (g == null) continue;
                // Anija ne udhetim mund te planifikohet per PAS mberritjes,
                // jo para saj. Nese udhetimi deshton, nisja e dyte anulohet.
                int planeti = g.planeti;
                double eLire = Math.max(0, g.lireNga - ora);
                CaktimMisioni c = udhetimeSipasAnijes.get(metadata.id());
                if (c != null) {
                    planeti = c.mision().transferimi().te();
                    eLire = Math.max(0, c.mberritjeOre() - ora);
                }
                UdhetimBosh bosh = udhetimeBosh.get(metadata.id());
                if (bosh != null) {
                    planeti = bosh.destinacion();
                    eLire = Math.max(0, bosh.oraMarrjes() - ora);
                }
                rezultat.add(new Anije(metadata.id(), planeti, metadata.kapacitetiNgarkeses(),
                        g.karburanti, metadata.kapacitetiKarburantit(),
                        metadata.shpejtesia(), eLire, metadata.besueshmeria(),
                        metadata.kostoPerOre(), metadata.resursetLejuara()));
            }
            return rezultat;
        }

        private List<KerkeseMisioni> urgjencatAktive() {
            List<KerkeseMisioni> lista = new ArrayList<>();
            for (KerkeseMisioni k : urgjencat.values()) {
                double afati = k.afatiOre() - ora;
                if (afati > EPS) lista.add(new KerkeseMisioni(k.id(), k.nga(),
                        k.te(), k.lloji(), k.sasia(), afati, k.rendesia(), k.prioriteti()));
            }
            return lista;
        }

        private void sinkronizo() {
            kontrollues.perditesoGjendjenFizike(grafMeStok(),
                    flotaAktuale(), urgjencatAktive(), demografia != null);
        }

        private void riplanifiko() {
            long fillim = System.nanoTime();
            // Hiq vetem vendimet ende te PA-NISURA, jo transportet ne udhetim.
            for (CaktimMisioni c : tePlanifikuara) {
                status.remove(c.mision().id());
                arsye.remove(c.mision().id());
                lidhjeUrgjence.remove(c.mision().id());
            }
            tePlanifikuara.clear();
            sinkronizo();
            RezultatMisioneve plan = ripoziciono && udhetimeBosh.isEmpty()
                    ? kontrollues.misionetMeRipozicionim() : kontrollues.misionet();
            teShtyra = plan.arsyetEShtyrjes().size();
            for (CaktimMisioni c : plan.caktimet()) {
                if (idMisioni == Integer.MAX_VALUE)
                    throw new IllegalStateException("Shume misione ne simulim");
                int id = idMisioni++;
                Mision m = c.mision();
                double afati = m.afatiOre() + ora;
                Mision kopje = new Mision(id, m.transferimi(), m.rendesia(), afati,
                        m.afatStrikt(), m.prioriteti());
                var b = c.ripozicionim();
                var bosh = b == null ? null : new CaktimMisioni.Ripozicionim(b.nga(), b.idRrugeve(),
                        ora + b.oraMarrjes(), b.karburant(), b.kosto(), b.besueshmeria());
                CaktimMisioni caktim = new CaktimMisioni(kopje, c.idAnije(),
                        ora + c.nisjeOre(), ora + c.mberritjeOre(),
                        c.karburantPerdorur(), c.kostoOperative(), c.besueshmeriaTotale(), bosh);
                tePlanifikuara.add(caktim);
                if (m.id() > 1_000_000 && urgjencat.containsKey(m.id() - 1_000_000))
                    lidhjeUrgjence.put(id, m.id() - 1_000_000);
                status.put(id, "CAKTUAR");
            }
            numriRiplanifikimeve++;
            riplanNs += System.nanoTime() - fillim;
        }

        private boolean mberritjetBosh() {
            boolean ndryshoi = false;
            for (var it = udhetimeBosh.entrySet().iterator(); it.hasNext();) {
                var e = it.next();
                UdhetimBosh u = e.getValue();
                if (u.oraMarrjes() > ora + EPS) continue;
                GjendjeAnije a = anijet.get(e.getKey());
                a.lireNga = ora;
                if (deshtimeProbabilistike.remove(u.idMisioni())) {
                    deshtimBosh++;
                    // Udhetim bosh i deshtuar: anija kthehet ne origjine.
                    status.remove(u.idMisioni());
                } else {
                    suksesBosh++;
                    distanceBosh += matjeAktive.get(u.idMisioni()).distance();
                    a.planeti = u.destinacion();
                    status.remove(u.idMisioni());
                }
                matFund(u.idMisioni());
                it.remove();
                ndryshoi = true;
            }
            return ndryshoi;
        }

        private boolean mberritjet() {
            boolean ndryshoi = false;
            for (var it = neUdhetim.entrySet().iterator(); it.hasNext();) {
                var e = it.next();
                CaktimMisioni c = e.getValue();
                if (c.mberritjeOre() > ora + EPS) continue;
                it.remove();
                int id = c.mision().id();
                var t = c.mision().transferimi();
                GjendjeAnije a = anijet.get(c.idAnije());
                a.planeti = t.te();
                a.lireNga = ora;
                String k = t.te() + ":" + t.lloji();
                ResursPlanet r = kontrollues.lexoResurs(t.te(), t.lloji());
                if (deshtimeProbabilistike.remove(id)) {
                    deshtimProbNgarkuar++;
                    humbur = Math.addExact(humbur, t.sasia());
                    status.put(id, "DESHTUAR");
                    arsye.put(id, "Deshtim probabilistik i transportit");
                } else if (c.mision().afatStrikt() && (pasiguri != null
                        ? ora >= c.mision().afatiOre() - EPS : ora > c.mision().afatiOre() + EPS)) {
                    humbur = Math.addExact(humbur, t.sasia());
                    status.put(id, "DESHTUAR");
                    arsye.put(id, "Afati strikt u tejkalua");
                } else if (t.sasia() > r.kapacitetiMagazinimit() - stok.get(k)) {
                    humbur = Math.addExact(humbur, t.sasia());
                    status.put(id, "DESHTUAR");
                    arsye.put(id, "Magazina e destinacionit eshte e mbushur");
                } else {
                    stok.put(k, Math.addExact(stok.get(k), t.sasia()));
                    dorezuar = Math.addExact(dorezuar, t.sasia());
                    status.put(id, "PERFUNDUAR");
                }
                // Mberritja fizike pa deshtim probabilistik, edhe kur dorezimi refuzohet.
                if (!"Deshtim probabilistik i transportit".equals(arsye.get(id)))
                    distanceNgarkuar += matjeAktive.get(id).distance();
                matFund(id);
                if ("DESHTUAR".equals(status.get(id))) riktheUrgjencen(id);
                else urgjencaNeUdhetim.remove(id);
                ndryshoi = true;
            }
            return ndryshoi;
        }

        /** Mbledh prodhimin minus konsumin pa ndryshuar stokun para mbylljes ditore. */
        private void akumuloDeriNe(double fund) {
            double interval = fund - oraIntegrimit;
            if (interval <= 0) return;
            for (ResursPlanet r : kontrollues.lexoResurset()) {
                String k = r.idPlaneti() + ":" + r.lloji();
                long neto = r.prodhimiDitor() - r.konsumiDitor();
                double ndryshimi = ((double) neto / 24.0) * interval;
                double shuma = netoDitor.getOrDefault(k, 0.0) + ndryshimi;
                if (!Double.isFinite(shuma))
                    throw new IllegalArgumentException("Tejkalim i prodhimit/konsumit");
                netoDitor.put(k, shuma);
            }
            oraIntegrimit = fund;
        }

        /** Mbyllja ditore ruan pjesen fraksionale, pa krijuar njesi nga rrumbullakimi. */
        private void prodhoDheKonsumo() {
            Map<Integer, Double> mungesaKritike = new HashMap<>();
            for (ResursPlanet r : kontrollues.lexoResurset()) {
                String k = r.idPlaneti() + ":" + r.lloji();
                double llogari = netoDitor.getOrDefault(k, 0.0)
                        + mbetjeFraksionale.getOrDefault(k, 0.0);
                if (!Double.isFinite(llogari) || llogari >= 0x1.0p63
                        || llogari <= -0x1.0p63)
                    throw new IllegalArgumentException("Tejkalim numerik i gjendjes ditore");
                long neto = (long) llogari; // drejt zeros; mbetja bartet ne diten pasuese
                // Prania e celesit shenon se ky resurs ka kaluar te pakten nje mbyllje ditore.
                nevojaNetoSipasResursit.putIfAbsent(k, 0L);
                mbetjeFraksionale.put(k, llogari - neto);
                long para = stok.get(k);
                if (neto >= 0) {
                    long eLire = r.kapacitetiMagazinimit() - para;
                    long shtese = Math.min(neto, eLire);
                    stok.put(k, para + shtese);
                    mbetje = Math.addExact(mbetje, neto - shtese);
                } else {
                    long humbjeNeto = -neto;
                    long ePerdorur = Math.min(para, humbjeNeto);
                    long mungeseDitore = humbjeNeto - ePerdorur;
                    stok.put(k, para - ePerdorur);
                    if (demografia != null && r.konsumiDitor() > 0 && ModelCivilizimi.kritik(r.lloji()))
                        mungesaKritike.merge(r.idPlaneti(), Math.min(1.0, mungeseDitore / (double) r.konsumiDitor()), Math::max);
                    nevojaNetoSipasResursit.merge(k, humbjeNeto, Math::addExact);
                    mungesaSipasResursit.merge(k, mungeseDitore, Math::addExact);
                    mungesa = Math.addExact(mungesa, mungeseDitore);
                }
            }
            netoDitor.clear();
            if (demografia != null) demografia.mbyllDiten(mungesaKritike);
        }

        private void prishAnijen(int idAnije) {
            if (!flota.containsKey(idAnije))
                throw new IllegalArgumentException("Anija nuk ekziston ose eshte prishur");
            flota.remove(idAnije);
            anijet.remove(idAnije);
            UdhetimBosh bosh = udhetimeBosh.remove(idAnije);
            if (bosh != null) {
                deshtimBosh++;
                matFund(bosh.idMisioni());
                status.remove(bosh.idMisioni());
                deshtimeProbabilistike.remove(bosh.idMisioni());
            } // Nuk kishte ngarkese ne anije.
            for (var it = neUdhetim.entrySet().iterator(); it.hasNext();) {
                var e = it.next();
                if (e.getValue().idAnije() == idAnije) {
                    var c = e.getValue();
                    humbur = Math.addExact(humbur, c.mision().transferimi().sasia());
                    status.put(c.mision().id(), "DESHTUAR");
                    arsye.put(c.mision().id(), "Anija u shkaterrua gjate udhetimit");
                    matFund(c.mision().id());
                    deshtimeProbabilistike.remove(c.mision().id());
                    riktheUrgjencen(c.mision().id());
                    it.remove();
                }
            }
        }

        private void nisjet() {
            for (var it = tePlanifikuara.iterator(); it.hasNext();) {
                CaktimMisioni c = it.next();
                if (c.nisjeOre() > ora + EPS) continue;
                it.remove();
                var t = c.mision().transferimi();
                GjendjeAnije a = anijet.get(c.idAnije());
                String k = t.nga() + ":" + t.lloji();
                var bosh = c.ripozicionim();
                if (bosh != null) {
                    int planet = bosh.nga();
                    boolean aktive = true;
                    for (int id : bosh.idRrugeve()) {
                        Rruge r = kontrollues.lexoRruge(id);
                        if (r == null || !r.disponueshme() || r.nga() != planet) { aktive = false; break; }
                        planet = r.te();
                    }
                    if (a == null || !aktive || planet != t.nga() || a.planeti != bosh.nga()
                            || a.lireNga > ora + EPS || a.karburanti + EPS < c.karburantPerdorur()) {
                        status.put(c.mision().id(), "SHTYRE");
                        arsye.put(c.mision().id(), "Ripozicionimi i pamundur");
                    } else {
                        a.karburanti = Math.max(0, a.karburanti - bosh.karburant());
                        nisjeBosh++;
                        double shtese = vonesa(c.mision().id(), bosh.besueshmeria());
                        a.lireNga = bosh.oraMarrjes() + shtese;
                        matNisje(c.mision().id(), a.lireNga, true, bosh.besueshmeria(), bosh.idRrugeve());
                        udhetimeBosh.put(c.idAnije(), new UdhetimBosh(c.mision().id(), t.nga(), a.lireNga));
                        ndryshimOrari |= shtese > EPS;
                        kosto += shtese * flota.get(c.idAnije()).kostoPerOre();
                        status.put(c.mision().id(), "NE_RIPOZICIONIM");
                        karburant += bosh.karburant();
                        kosto += bosh.kosto();
                    }
                    // Urgjenca mbetet aktive deri ne nisjen ME ngarkese.
                    lidhjeUrgjence.remove(c.mision().id());
                    continue;
                }
                boolean rrugeELejueshme = true;
                for (int id : t.idRrugeve()) {
                    Rruge r = kontrollues.lexoRruge(id);
                    if (r == null || !r.disponueshme()) { rrugeELejueshme = false; break; }
                }
                if (a == null || udhetimeBosh.containsKey(c.idAnije()) || !rrugeELejueshme || a.planeti != t.nga()
                        || a.lireNga > ora + EPS || a.karburanti + EPS < c.karburantPerdorur()
                        || stok.getOrDefault(k, 0L) < t.sasia()) {
                    status.put(c.mision().id(), "SHTYRE");
                    arsye.put(c.mision().id(), "Nisja e pamundur ne gjendjen fizike");
                    lidhjeUrgjence.remove(c.mision().id());
                    continue;
                }
                stok.put(k, stok.get(k) - t.sasia());
                a.karburanti -= c.karburantPerdorur();
                nisjeNgarkuar++;
                double shtese = vonesa(c.mision().id(), c.besueshmeriaTotale());
                a.lireNga = c.mberritjeOre() + shtese;
                matNisje(c.mision().id(), a.lireNga, false, c.besueshmeriaTotale(), t.idRrugeve());
                double kostoShtese = shtese * flota.get(c.idAnije()).kostoPerOre();
                neUdhetim.put(c.mision().id(), new CaktimMisioni(c.mision(), c.idAnije(),
                        c.nisjeOre(), a.lireNga, c.karburantPerdorur(),
                        c.kostoOperative() + kostoShtese, c.besueshmeriaTotale()));
                ndryshimOrari |= shtese > EPS;
                kosto += kostoShtese;
                status.put(c.mision().id(), "NE_UDHETIM");
                karburant += c.karburantPerdorur();
                kosto += c.kostoOperative();
                // Kerkesa e jashtme shenohet e nisur sipas ID-se unike,
                // jo sipas ngjashmerise se ngarkeses me nje transfer te brendshem.
                Integer idUrgjence = lidhjeUrgjence.remove(c.mision().id());
                if (idUrgjence != null) {
                    KerkeseMisioni kUrgjent = urgjencat.remove(idUrgjence);
                    if (pasiguri != null && kUrgjent != null)
                        urgjencaNeUdhetim.put(c.mision().id(), kUrgjent);
                }
            }
        }
    }

    /** Rezultat faktik i simulimit, i ndare nga rezultatet e planifikimit. */
    public record RezultatEkzekutimi(Map<Integer, String> statuset,
            Map<Integer, String> arsyet, Map<String, Long> stokuFinal,
            long njesiDorezuara, long njesiHumbura,
            double karburantPerdorur, double kostoOperative, double oraFundit) {
        public RezultatEkzekutimi {
            statuset = Map.copyOf(statuset);
            arsyet = Map.copyOf(arsyet);
            stokuFinal = Map.copyOf(stokuFinal);
        }
        public long numero(String status) {
            return statuset.values().stream().filter(status::equals).count();
        }
    }
}
