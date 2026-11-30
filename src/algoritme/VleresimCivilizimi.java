package algoritme;

import algoritme.ShperndarjeGreedy.RezultatShperndarjeje;

import algoritme.PlanifikimMisioneve.RezultatMisioneve;

import algoritme.SimulimEkzekutimi.RezultatEkzekutimi;

import algoritme.Knapsack.RezultatKnapsack;

import graf.Graf;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import model.CaktimMisioni;
import model.Infrastrukture;
import model.ParashikimResursi;
import model.PlanTransferimi;
import model.Planet;
import model.Rruge;

/**
 * Vlereson cilesine e nje PLANI te propozuar, jo rezultatet faktike te simulimit.
 * Nje funksion krahasues i percaktuar nga projekti, jo garanci e optimumit global.
 *
 * Score = max(0, min(100, 100*(.25*pop + .30*res + .15*inv + .20*mis
 *                                    + .05*shk + .05*zgj
 *                                    - .04*risk - .03*kosto - .03*karburant)))).
 *
 * Progresi shkencor dhe zgjerimi territorial jane 0 pike TE PAMATURA,
 * sepse nuk ka mekanizem per te matur rritjen e tyre ne modelin aktual.
 * Referencat jane 1 njesi kostoje/ngarkese dhe 1 karburant/ngarkese.
 * Peshat/reference jane supozime eksplicite te ketij versioni, jo te profesorit.
 */
public final class VleresimCivilizimi {
    public static final double REFERENCA_KOSTO_PER_NJESI = 1.0;
    public static final double REFERENCA_KARBURANT_PER_NJESI = 1.0;

    private VleresimCivilizimi() { }

    public static RezultatCivilizimi llogarit(Graf graf,
            List<Infrastrukture> kandidatet, RezultatKnapsack investimet,
            RezultatShperndarjeje shperndarja, RezultatMisioneve misionet) {
        Objects.requireNonNull(graf, "Grafi mungon");
        Objects.requireNonNull(kandidatet, "Projektet mungojne");
        Objects.requireNonNull(investimet, "Zgjedhja infrastrukturore mungon");
        Objects.requireNonNull(shperndarja, "Plani i resurseve mungon");
        Objects.requireNonNull(misionet, "Plani i misioneve mungon");

        // Nje lloj resursi ne nje planet numerohen vetem nje here.
        Map<String, Long> mungesa = new HashMap<>();
        Map<Integer, Long> kerkesaPerPlanet = new HashMap<>();
        Set<Integer> planeteMeTeDhena = new HashSet<>();
        long mungesaTotale = 0;
        for (ParashikimResursi p : shperndarja.parashikimet()) {
            String celesi = p.celesi();
            if (mungesa.putIfAbsent(celesi, p.mungesa()) != null
                    || graf.gjejPlanet(p.resurs().idPlaneti()) == null) {
                throw new IllegalArgumentException("Parashikim i perseritur ose planet i panjohur");
            }
            planeteMeTeDhena.add(p.resurs().idPlaneti());
            mungesaTotale = Math.addExact(mungesaTotale, p.mungesa());
            kerkesaPerPlanet.merge(p.resurs().idPlaneti(), p.mungesa(), Math::addExact);
        }

        Map<String, Long> nePlan = new HashMap<>();
        Map<PlanTransferimi, Long> transferimeTePlanifikuara = new HashMap<>();
        long totalPlane = 0;
        // Sasia e parashikuar ne transferime; kjo nuk eshte derguar fizikisht.
        for (PlanTransferimi t : shperndarja.planet()) {
            transferimeTePlanifikuara.merge(paSasi(t), t.sasia(), Math::addExact);
            totalPlane = Math.addExact(totalPlane, t.sasia());
            nePlan.merge(celesi(t), t.sasia(), Math::addExact);
        }

        Map<String, Long> meAnije = new HashMap<>();
        Map<Integer, Long> mbulimSipasPlanetit = new HashMap<>();
        Map<Integer, Rruge> rruget = new HashMap<>();
        for (Rruge r : graf.rruget()) rruget.put(r.id(), r);
        long totalAnije = 0;
        double distance = 0, fuel = 0, kosto = 0, deshtimIPonderuar = 0;
        for (CaktimMisioni c : misionet.caktimet()) {
            PlanTransferimi t = c.mision().transferimi();
            long sasia = t.sasia();
            totalAnije = Math.addExact(totalAnije, sasia);
            // Misionet e jashtme qe s'vijne nga Faza 4 mund te maten si misione,
            // por nuk mbulojne mungesa te Fazes 4 pa nje transferim perkates.
            PlanTransferimi ky = paSasi(t);
            if (c.mision().id() < 1_000_000 && transferimeTePlanifikuara.containsKey(ky)) {
                long mbetur = transferimeTePlanifikuara.get(ky);
                if (sasia > mbetur) throw new IllegalArgumentException("Misionet tejkalojne transferimin");
                transferimeTePlanifikuara.put(ky, mbetur - sasia);
                meAnije.merge(celesi(t), sasia, Math::addExact);
            }
            double distancaMisionit = 0;
            for (int id : c.idRrugeveTeUdhetimit()) {
                Rruge r = rruget.get(id);
                if (r == null || !r.disponueshme()) {
                    throw new IllegalArgumentException("Mision i caktuar ne rruge joaktive ose te panjohur");
                }
                distancaMisionit += r.distanca();
            }
            distance += distancaMisionit;
            fuel += c.karburantPerdorur();
            kosto += c.kostoOperative();
            deshtimIPonderuar += sasia * (1.0 - c.besueshmeriaTotale());
        }
        if (!Double.isFinite(distance) || !Double.isFinite(fuel)
                || !Double.isFinite(kosto) || !Double.isFinite(deshtimIPonderuar)) {
            throw new IllegalArgumentException("Tejkalim numerik i treguesve te transportit");
        }

        for (var hyrje : meAnije.entrySet()) {
            if (hyrje.getValue() > nePlan.getOrDefault(hyrje.getKey(), 0L)) {
                throw new IllegalArgumentException("Misionet tejkalojne transferimet e planifikuara");
            }
        }
        long mbuluarNgaPlanet = 0, mbuluarMeAnije = 0;
        for (var hyrje : mungesa.entrySet()) {
            long kerkuar = hyrje.getValue();
            mbuluarNgaPlanet = Math.addExact(mbuluarNgaPlanet,
                    Math.min(kerkuar, nePlan.getOrDefault(hyrje.getKey(), 0L)));
            long perPlan = Math.min(kerkuar, meAnije.getOrDefault(hyrje.getKey(), 0L));
            mbuluarMeAnije = Math.addExact(mbuluarMeAnije, perPlan);
            int idPlanet = Integer.parseInt(hyrje.getKey().substring(0, hyrje.getKey().indexOf(':')));
            mbulimSipasPlanetit.merge(idPlanet, perPlan, Math::addExact);
        }
        if (mbuluarMeAnije > mbuluarNgaPlanet) {
            throw new IllegalArgumentException("Caktimet tejkalojne transferimet e planifikuara");
        }
        double siguria = mungesaTotale == 0
                ? (planeteMeTeDhena.isEmpty() ? 0 : 1)
                : mbuluarMeAnije / (double) mungesaTotale;

        // Pesha e popullsise eshte tregues i MBULIMIT TE NEVOJAVE NE PLAN,
        // jo norme faktike mbijetese dhe nuk vlereson planetet pa te dhena resursesh.
        double popGjithsej = 0, popMeMbulim = 0;
        for (Planet planet : graf.planetet()) {
            if (!planeteMeTeDhena.contains(planet.id())) continue;
            double pop = planet.popullsia();
            popGjithsej += pop;
            long nevoje = kerkesaPerPlanet.getOrDefault(planet.id(), 0L);
            double mbulim = nevoje == 0 ? 1.0
                    : mbulimSipasPlanetit.getOrDefault(planet.id(), 0L) / (double) nevoje;
            popMeMbulim += pop * mbulim;
        }
        double popullsi = popGjithsej == 0 ? 0 : popMeMbulim / popGjithsej;

        long vleraKandidate = 0;
        for (Infrastrukture p : kandidatet) {
            vleraKandidate = Math.addExact(vleraKandidate, p.pike10());
        }
        if (investimet.pike10() > vleraKandidate) {
            throw new IllegalArgumentException("Vlera e projekteve te zgjedhura tejkalon kandidatet");
        }
        double infrastrukture = vleraKandidate == 0 ? 0
                : investimet.pike10() / (double) vleraKandidate;
        long sasiaKerkuarNgaMisionet = 0;
        for (var m : misionet.misionet()) {
            sasiaKerkuarNgaMisionet = Math.addExact(
                    sasiaKerkuarNgaMisionet, m.transferimi().sasia());
        }
        double misione = sasiaKerkuarNgaMisionet == 0 ? 0
                : totalAnije / (double) sasiaKerkuarNgaMisionet;
        if (misione > 1 + 1e-10) {
            throw new IllegalArgumentException("Sasia e caktuar tejkalon kerkesen e misioneve");
        }

        double risk = totalAnije == 0 ? 0 : deshtimIPonderuar / totalAnije;
        double kostoNormalizuar = totalAnije == 0 ? 0
                : Math.min(1, (kosto / totalAnije) / REFERENCA_KOSTO_PER_NJESI);
        double karburantNormalizuar = totalAnije == 0 ? 0
                : Math.min(1, (fuel / totalAnije) / REFERENCA_KARBURANT_PER_NJESI);
        // Komponentet e pamatshme marrin 0 pike (jo 0% progres real).
        double shkencaPaTeDhena = 0;
        double zgjerimiPaTeDhena = 0;
        double bruto = 0.25 * popullsi + 0.30 * siguria + 0.15 * infrastrukture
                + 0.20 * misione + 0.05 * shkencaPaTeDhena + 0.05 * zgjerimiPaTeDhena;
        double penalitete = 0.04 * risk + 0.03 * kostoNormalizuar
                + 0.03 * karburantNormalizuar;
        double score = 100 * Math.max(0, Math.min(1, bruto - penalitete));

        return new RezultatCivilizimi(mungesaTotale, totalPlane, totalAnije,
                mungesaTotale - mbuluarNgaPlanet, mungesaTotale - mbuluarMeAnije,
                misionet.misionet().size(), misionet.caktimet().size(),
                misionet.arsyetEShtyrjes().size(), investimet.projektet().size(),
                distance, fuel, kosto, risk, popullsi, siguria, infrastrukture,
                misione, shkencaPaTeDhena, zgjerimiPaTeDhena, risk,
                kostoNormalizuar, karburantNormalizuar, score);
    }


    /**
     * SCORE I REALIZUAR NGA SIMULIMI, jo vleresim i nje plani.
     * 'Popullsia' eshte PROXY i mbulimit te deficitit neto, jo mbijetese e matur.
     * Shkenca/zgjerimi mbeten 0 te pamatura; risku mat DESHTIMET e ndodhura.
     *
     * Formula ruan peshat kryesore te planit dhe shton dy penalitete eksplicite:
     * 100 * clip(.25*pop + .30*res + .15*inv + .20*mis
     *           - .04*deshtime - .03*kosto - .03*karburant
     *           - .02*humbjeTransporti - .02*mbetjeMagazinimi, 0, 1).
     * Ky score nuk krahasohet numerikisht drejtperdrejt me score-in e planit,
     * sepse denominatoret dhe penalitetet jane ndryshe.
     */
    public record RezultatFaktik(
            double oraFundit, long njesiDorezuara, long njesiHumbura,
            long mungesaReale, long mbetjeNgaMagazina, long nevojaNetoGjithsej,
            long misionePerfunduara, long misioneDeshtuara,
            long misioneNeUdhetim, long misioneCaktuar, long misioneShtyraNePlan,
            int ndertimeTePerfunduara, double kostoOperative, double karburantPerdorur,
            double mbulimiIPopullsise, double siguriaEResurseve,
            double infrastrukturaERealizuar, double realizimiIMisioneve,
            double perqindjaEDeshtimeve, double penalitetiIKostos,
            double penalitetiIKarburantit, double penalitetiIHumbjeve,
            double penalitetiIMbetjeve, double progresiShkencor,
            double zgjerimiTerritorial, double civilizationScore) {
        public RezultatFaktik {
            if (!Double.isFinite(oraFundit) || oraFundit < 0
                    || njesiDorezuara < 0 || njesiHumbura < 0 || mungesaReale < 0
                    || mbetjeNgaMagazina < 0 || nevojaNetoGjithsej < mungesaReale
                    || misionePerfunduara < 0 || misioneDeshtuara < 0
                    || misioneNeUdhetim < 0 || misioneCaktuar < 0
                    || misioneShtyraNePlan < 0 || ndertimeTePerfunduara < 0
                    || !Double.isFinite(kostoOperative) || kostoOperative < 0
                    || !Double.isFinite(karburantPerdorur) || karburantPerdorur < 0)
                throw new IllegalArgumentException("Statistika faktike te pavlefshme");
            for (double d : new double[] {mbulimiIPopullsise, siguriaEResurseve,
                    infrastrukturaERealizuar, realizimiIMisioneve, perqindjaEDeshtimeve,
                    penalitetiIKostos, penalitetiIKarburantit, penalitetiIHumbjeve,
                    penalitetiIMbetjeve, progresiShkencor, zgjerimiTerritorial}) {
                if (!Double.isFinite(d) || d < 0 || d > 1 + 1e-10)
                    throw new IllegalArgumentException("Tregues faktik i panormalizuar");
            }
            if (!Double.isFinite(civilizationScore) || civilizationScore < 0
                    || civilizationScore > 100 + 1e-10)
                throw new IllegalArgumentException("CivilizationScore faktik jashte [0,100]");
        }
    }

    /**
     * Llogarit vetem nga gjendja dhe ngjarjet e EKZEKUTUARA.
     * Nevoja neto eshte max(0, konsum-prodhim) ne mbylljet 24-oreshe;
     * nuk mat te gjithe konsumin bruto dhe nuk pretendon matje mortaliteti.
     */
    public static RezultatFaktik llogaritFaktik(List<Infrastrukture> kandidatet,
            RezultatKnapsack investimet, SimulimEkzekutimi.RezultatIntegruar rezultati) {
        Objects.requireNonNull(kandidatet, "Kandidatet mungojne");
        Objects.requireNonNull(investimet, "Investimet mungojne");
        Objects.requireNonNull(rezultati, "Simulimi mungon");
        Graf graf = rezultati.gjendjaFinale();
        RezultatEkzekutimi ek = rezultati.ekzekutimi();

        Map<String, Long> nevoja = rezultati.nevojaNetoSipasResursit();
        Map<String, Long> mungesa = rezultati.mungesaSipasResursit();
        Map<Integer, Long> nevojaPerPlanet = new HashMap<>();
        Map<Integer, Long> mungesaPerPlanet = new HashMap<>();
        Set<Integer> planeteMeResurse = new HashSet<>();
        Set<String> celesat = new HashSet<>();
        long nevojaTotale = 0, mungesaTotale = 0;
        for (var r : graf.resurset()) {
            String k = r.idPlaneti() + ":" + r.lloji();
            celesat.add(k);
            // Nyja e zbuluar pas mbylljes se fundit nuk ka ende matje ditore.
            if (nevoja.containsKey(k)) planeteMeResurse.add(r.idPlaneti());
            long n = nevoja.getOrDefault(k, 0L);
            long m = mungesa.getOrDefault(k, 0L);
            if (n < 0 || m < 0 || m > n)
                throw new IllegalArgumentException("Mungesa tejkalon deficitin neto");
            nevojaTotale = Math.addExact(nevojaTotale, n);
            mungesaTotale = Math.addExact(mungesaTotale, m);
            nevojaPerPlanet.merge(r.idPlaneti(), n, Math::addExact);
            mungesaPerPlanet.merge(r.idPlaneti(), m, Math::addExact);
        }
        if (!celesat.containsAll(nevoja.keySet()) || !celesat.containsAll(mungesa.keySet())
                || mungesaTotale != rezultati.mungesaReale())
            throw new IllegalArgumentException("Statistikat e deficitit nuk perputhen me grafikun");

        // Nje horizont <24h nuk ka asnje mbyllje ditore: siguria eshte e pamatur.
        boolean kaMatjeDitore = ek.oraFundit() >= 24.0;
        double siguria = !kaMatjeDitore || planeteMeResurse.isEmpty() ? 0
                : nevojaTotale == 0 ? 1.0
                : 1.0 - mungesaTotale / (double) nevojaTotale;
        double popGjithsej = 0, popMeMbulim = 0;
        if (kaMatjeDitore) for (Planet p : graf.planetet()) {
            if (!planeteMeResurse.contains(p.id())) continue;
            long n = nevojaPerPlanet.getOrDefault(p.id(), 0L);
            long m = mungesaPerPlanet.getOrDefault(p.id(), 0L);
            double perqindja = n == 0 ? 1 : 1.0 - m / (double) n;
            popGjithsej += p.popullsia();
            popMeMbulim += p.popullsia() * perqindja;
        }
        double popullsi = popGjithsej == 0 ? 0 : popMeMbulim / popGjithsej;

        Map<Integer, Infrastrukture> kandidatetSipasId = new HashMap<>();
        long vlereKandidate = 0;
        for (Infrastrukture p : kandidatet) {
            if (p == null || kandidatetSipasId.putIfAbsent(p.id(), p) != null)
                throw new IllegalArgumentException("ID e kandidatit e perseritur");
            vlereKandidate = Math.addExact(vlereKandidate, p.pike10());
        }
        Map<Integer, Infrastrukture> teZgjedhura = new HashMap<>();
        long vlereEPlanifikuar = 0;
        for (Infrastrukture p : investimet.projektet()) {
            if (!p.equals(kandidatetSipasId.get(p.id()))
                    || teZgjedhura.putIfAbsent(p.id(), p) != null)
                throw new IllegalArgumentException("Projekti i zgjedhur nuk eshte kandidat");
            vlereEPlanifikuar = Math.addExact(vlereEPlanifikuar, p.pike10());
        }
        if (vlereEPlanifikuar != investimet.pike10() || vlereEPlanifikuar > vlereKandidate)
            throw new IllegalArgumentException("Vlera e investimeve nuk perputhet me kandidatet");
        long vlereEPerfuduar = 0;
        for (int id : rezultati.idsNdertimeveTePerfunduara()) {
            Infrastrukture p = teZgjedhura.get(id);
            if (p == null) throw new IllegalArgumentException("Ndertim i panjohur i perfunduar");
            vlereEPerfuduar = Math.addExact(vlereEPerfuduar, p.pike10());
        }
        double infrastruktura = vlereKandidate == 0 ? 0
                : vlereEPerfuduar / (double) vlereKandidate;

        long kryer = ek.numero("PERFUNDUAR"), deshtuar = ek.numero("DESHTUAR");
        long neUdhetim = Math.addExact(ek.numero("NE_UDHETIM"), ek.numero("NE_RIPOZICIONIM")), caktuar = ek.numero("CAKTUAR");
        long shtyre = Math.addExact(ek.numero("SHTYRE"), rezultati.misioneTeShtyraNePlan());
        long misioneGjithsej = 0;
        for (String status : ek.statuset().values()) {
            if (!Set.of("PERFUNDUAR", "DESHTUAR", "NE_UDHETIM", "NE_RIPOZICIONIM", "CAKTUAR", "SHTYRE").contains(status))
                throw new IllegalArgumentException("Status i panjohur i misionit");
            misioneGjithsej = Math.addExact(misioneGjithsej, 1);
        }
        misioneGjithsej = Math.addExact(misioneGjithsej, rezultati.misioneTeShtyraNePlan());
        double realizimi = misioneGjithsej == 0 ? 0 : kryer / (double) misioneGjithsej;
        long terminale = Math.addExact(kryer, deshtuar);
        double deshtime = terminale == 0 ? 0 : deshtuar / (double) terminale;

        double kosto = ek.njesiDorezuara() == 0
                ? (ek.kostoOperative() > 0 ? 1 : 0)
                : Math.min(1, (ek.kostoOperative() / ek.njesiDorezuara())
                        / REFERENCA_KOSTO_PER_NJESI);
        double karburant = ek.njesiDorezuara() == 0
                ? (ek.karburantPerdorur() > 0 ? 1 : 0)
                : Math.min(1, (ek.karburantPerdorur() / ek.njesiDorezuara())
                        / REFERENCA_KARBURANT_PER_NJESI);
        double humbje = raportiHumbjeve(ek.njesiHumbura(), ek.njesiDorezuara());
        double mbetje = raportiHumbjeve(rezultati.humbjeNgaKapaciteti(), ek.njesiDorezuara());
        double bruto = .25 * popullsi + .30 * siguria + .15 * infrastruktura + .20 * realizimi;
        double penalitete = .04 * deshtime + .03 * kosto + .03 * karburant
                + .02 * humbje + .02 * mbetje;
        double score = 100 * Math.max(0, Math.min(1, bruto - penalitete));
        return new RezultatFaktik(ek.oraFundit(), ek.njesiDorezuara(), ek.njesiHumbura(),
                mungesaTotale, rezultati.humbjeNgaKapaciteti(), nevojaTotale,
                kryer, deshtuar, neUdhetim, caktuar, shtyre,
                rezultati.ndertimeTePerfunduara(), ek.kostoOperative(),
                ek.karburantPerdorur(), popullsi, siguria, infrastruktura,
                realizimi, deshtime, kosto, karburant, humbje, mbetje, 0, 0, score);
    }

    /** Score alternativ: mbijetesa e modeluar dhe mbulimi i ndikimeve te ndertimeve.
     * Shkenca dhe zhvillimi strategjik jane proxy, jo zbulime ose kolonizim fizik. */
    public record RezultatZgjeruar(RezultatFaktik baza, double mbijetesa,
            double progresiShkencorProxy, double zhvillimiStrategjikProxy, double civilizationScore) { }

    public static RezultatZgjeruar llogaritZgjeruar(List<Infrastrukture> kandidatet,
            RezultatKnapsack investimet, SimulimEkzekutimi.RezultatIntegruar rezultat) {
        var baza = llogaritFaktik(kandidatet, investimet, rezultat);
        var dem = Objects.requireNonNull(rezultat.demografia(), "Modeli demografik nuk eshte aktiv");
        Set<Integer> perf = new HashSet<>(rezultat.idsNdertimeveTePerfunduara());
        double shk = 0, strategji = 0, totalShk = 0, totalStrategji = 0;
        for (Infrastrukture p : kandidatet) {
            // Vlera strategjike eshte e vetmja fushe e zhvillimit; energjia/resurset jane proxy teknologjik.
            double potencial = (p.ndikimResurse() + p.ndikimEnergji()) / 2.0;
            totalShk += potencial; totalStrategji += p.vleraStrategjike();
            if (perf.contains(p.id())) { shk += potencial; strategji += p.vleraStrategjike(); }
        }
        shk = totalShk == 0 ? 0 : shk / totalShk;
        strategji = totalStrategji == 0 ? 0 : strategji / totalStrategji;
        double mbijetesa = dem.dite() == 0 || dem.planeteMeResurseKritike() == 0 ? 0 : dem.mbijetesa();
        double bruto = .25 * mbijetesa + .30 * baza.siguriaEResurseve() + .15 * baza.infrastrukturaERealizuar()
                + .20 * baza.realizimiIMisioneve() + .05 * shk + .05 * strategji;
        double penalitete = .04 * baza.perqindjaEDeshtimeve() + .03 * baza.penalitetiIKostos()
                + .03 * baza.penalitetiIKarburantit() + .02 * baza.penalitetiIHumbjeve() + .02 * baza.penalitetiIMbetjeve();
        return new RezultatZgjeruar(baza, mbijetesa, shk, strategji, 100 * Math.max(0, Math.min(1, bruto-penalitete)));
    }

    private static double raportiHumbjeve(long humbur, long dorezuar) {
        if (humbur == 0) return 0;
        // Double shmang overflow e humbur+dorezuar me numra shume te medhenj.
        return humbur / ((double) humbur + dorezuar);
    }

    private static PlanTransferimi paSasi(PlanTransferimi t) {
        return new PlanTransferimi(t.nga(), t.te(), t.lloji(), 1, t.planetet(), t.idRrugeve(),
                t.kostoRruges(), t.kohaOre(), t.besueshmeria());
    }

    private static String celesi(PlanTransferimi t) {
        return t.te() + ":" + t.lloji().trim().toUpperCase(java.util.Locale.ROOT);
    }

    /**
     * Tregues te PLANIT, jo statistika te dergesave/misioneve te kryera.
     * Raporti i mbulimit ka vlere ne [0,1], ndersa sasite jane ne njesi resursi.
     */
    public record RezultatCivilizimi(
            long mungesaParashikuar,
            long sasiaTransferimeveNePlan,
            long sasiaMeAnijeTeCaktuar,
            long mungesaPasPlaneve,
            long mungesaPasCaktimeve,
            int misioneGjithsej,
            int misioneCaktuar,
            int misioneShtyra,
            int projekteZgjedhura,
            double distancaEPlanifikuar,
            double karburantiIPlanifikuar,
            double kostoOperativeEPlanifikuar,
            double riskMesatarIPonderuar,
            double mbulimiIPopullsise,
            double siguriaEResurseve,
            double potencialiIInfrastruktures,
            double realizueshmeriaEMisioneve,
            double progresiShkencor,
            double zgjerimiTerritorial,
            double penalitetiIRiskut,
            double penalitetiIKostos,
            double penalitetiIKarburantit,
            double civilizationScore) {

        public RezultatCivilizimi {
            if (mungesaParashikuar < 0 || sasiaTransferimeveNePlan < 0
                    || sasiaMeAnijeTeCaktuar < 0 || mungesaPasPlaneve < 0
                    || mungesaPasCaktimeve < 0 || misioneGjithsej < 0
                    || misioneCaktuar < 0 || misioneShtyra < 0 || projekteZgjedhura < 0
                    || misioneGjithsej != misioneCaktuar + misioneShtyra
                    || !pozitivFundem(distancaEPlanifikuar)
                    || !pozitivFundem(karburantiIPlanifikuar)
                    || !pozitivFundem(kostoOperativeEPlanifikuar)) {
                throw new IllegalArgumentException("Statistika te pavlefshme te planit");
            }
            for (double v : new double[] {riskMesatarIPonderuar, mbulimiIPopullsise,
                    siguriaEResurseve, potencialiIInfrastruktures, realizueshmeriaEMisioneve,
                    progresiShkencor, zgjerimiTerritorial, penalitetiIRiskut,
                    penalitetiIKostos, penalitetiIKarburantit}) {
                if (!Double.isFinite(v) || v < 0 || v > 1 + 1e-10) {
                    throw new IllegalArgumentException("Tregues i panormalizuar i planit");
                }
            }
            if (!Double.isFinite(civilizationScore) || civilizationScore < 0
                    || civilizationScore > 100 + 1e-10) {
                throw new IllegalArgumentException("CivilizationScore duhet te jete ne [0,100]");
            }
        }

        private static boolean pozitivFundem(double v) {
            return Double.isFinite(v) && v >= 0;
        }
    }
}
