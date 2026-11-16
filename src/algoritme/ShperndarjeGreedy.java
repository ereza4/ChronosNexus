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
        for (Rruge r : graf.rruget()) sipasRruges.put(r.id(), r);
        List<PlanTransferimi> transferet = new ArrayList<>();
        int kerkime = 0;

        // Nje konsumator mund te kete disa furnizues; rezervimet ndahen mes resurseve.
        for (ParashikimResursi kerkesa : nevojat) {
            ResursPlanet marresi = kerkesa.resurs();
            long mbetur = kerkesa.mungesa();
            long ePlanifikuarPerMarrës = 0;
            while (mbetur > 0) {
                // Filtron skajet e shteruara; Dijkstra ekzistues mbetet i pandryshuar.
                Graf grafAktiv = krijoGrafMeKapacitet(graf, kapacitetRezervuar);
                Kandidat meIMiri = null;
                for (ParashikimResursi burimi : parashikimet) {
                    ResursPlanet furnizuesi = burimi.resurs();
                    if (!furnizuesi.lloji().equals(marresi.lloji())
                            || furnizuesi.idPlaneti() == marresi.idPlaneti()) continue;
                    long neStok = llogaritDisponueshmeri(burimi, stokRezervuar);
                    if (neStok == 0) continue;
                    RezultatRruge rruga = Dijkstra.gjejRrugen(grafAktiv,
                            furnizuesi.idPlaneti(), marresi.idPlaneti(),
                            KostoRruges.Profili.FURNIZIM);
                    kerkime++;
                    if (!rruga.uGjet() || !mbrrinNeKohe(kerkesa, rruga.koha(), horizontDite)) continue;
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
                for (int id : rruga.idRrugeve()) {
                    kapacitetRezervuar.merge(id, sasia, Math::addExact);
                }
                ePlanifikuarPerMarrës = Math.addExact(ePlanifikuarPerMarrës, sasia);
                mbetur -= sasia;
            }
            mbetje.put(kerkesa.celesi(), mbetur);
        }
        return new RezultatShperndarjeje(urgjenca ? "URGJENCE" : "BAZE",
                parashikimet, transferet, mbetje, stokRezervuar,
                kapacitetRezervuar, kerkime);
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
     * Kontrollohet edhe horizonti. Rruga alternative me e shpejte nuk kerkohet.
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
