package algoritme;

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
        Set<PlanTransferimi> transferimeTePlanifikuara = new HashSet<>(shperndarja.planet());
        long totalPlane = 0;
        // Sasia e parashikuar ne transferime; kjo nuk eshte derguar fizikisht.
        for (PlanTransferimi t : shperndarja.planet()) {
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
            if (transferimeTePlanifikuara.contains(t)) {
                meAnije.merge(celesi(t), sasia, Math::addExact);
            }
            double distancaMisionit = 0;
            for (int id : t.idRrugeve()) {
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

    private static String celesi(PlanTransferimi t) {
        return t.te() + ":" + t.lloji().trim().toUpperCase(java.util.Locale.ROOT);
    }
}
