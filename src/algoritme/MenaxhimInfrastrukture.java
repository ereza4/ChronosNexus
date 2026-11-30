package algoritme;

import algoritme.Knapsack.RezultatKnapsack;

import graf.Graf;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import model.Infrastrukture;
import model.ResursPlanet;

/**
 * Aktivizon projektet e zgjedhura vetem pas afatit te ndertimit (ne dite).
 * Ora e ndertimit eshte logjike; deri ne simulimin e integruar nuk evoluon stoku
 * nga prodhimi/konsumi gjate pritjes. Ndryshon vetem NORMA e prodhimit.
 *
 * Politike e modelit (jo matje empirike): ndikimResurse/ndikimEnergji jane
 * perqindje rritjeje te prodhimit ditor EKZISTUES, respektivisht per resurset
 * jo-ENERGJI dhe ENERGJI. Nuk shtohet stok dhe nuk krijohet resurs i ri.
 * NdikimPopullsi/vleraStrategjike jane tregues per perzgjedhjen me Knapsack,
 * jo ndryshim fizik i popullsise apo i teknologjise.
 */
public final class MenaxhimInfrastrukture {
    public record Ndertim(Infrastrukture projekti, double nisjeOre,
            double perfundimOre, boolean perfunduar) {
        public Ndertim {
            Objects.requireNonNull(projekti, "Projekti mungon");
            if (!Double.isFinite(nisjeOre) || nisjeOre < 0
                    || !Double.isFinite(perfundimOre) || perfundimOre < nisjeOre)
                throw new IllegalArgumentException("Koha e ndertimit e pavlefshme");
        }
    }

    private final RiplanifikimSelektiv kontrollues;
    private final Map<Integer, Ndertim> ndertimet = new LinkedHashMap<>();
    private boolean filluar;
    private double oraAktuale;

    public MenaxhimInfrastrukture(RiplanifikimSelektiv kontrollues) {
        this.kontrollues = Objects.requireNonNull(kontrollues, "Kontrolluesi mungon");
    }

    /** Konfirmon NJE plan investimesh brenda buxhetit te deklaruar; nuk modelon llogari financiare. */
    public void fillo(RezultatKnapsack plan, double oraNisjes) {
        Objects.requireNonNull(plan, "Plani i investimeve mungon");
        if (filluar) throw new IllegalStateException("Investimet jane nisur tashme");
        if (!Double.isFinite(oraNisjes) || oraNisjes < 0)
            throw new IllegalArgumentException("Ora e nisjes e pavlefshme");
        Graf g = kontrollues.gjendjaGrafit();
        Map<Integer, Ndertim> teReja = new LinkedHashMap<>();
        Set<Integer> ids = new HashSet<>();
        long kosto = 0, pike10 = 0;
        for (Infrastrukture p : plan.projektet()) {
            if (p == null || !ids.add(p.id()) || g.gjejPlanet(p.planetId()) == null)
                throw new IllegalArgumentException("Projekt i dyfishuar ose planet i panjohur");
            kosto = Math.addExact(kosto, p.kosto());
            pike10 = Math.addExact(pike10, p.pike10());
            double perfundim = oraNisjes + p.kohaNdertimit() * 24.0;
            teReja.put(p.id(), new Ndertim(p, oraNisjes, perfundim, false));
        }
        if (kosto != plan.kostoPerdorur() || kosto > plan.buxheti()
                || pike10 != plan.pike10())
            throw new IllegalArgumentException("Plani i investimeve nuk perputhet me projektet");
        ndertimet.putAll(teReja);
        oraAktuale = oraNisjes;
        filluar = true;
    }

    /**
     * Perfundo projektet me afat <= ora, ne rend kohor. Efektet e nje grupi
     * aplikohen atomikisht; nese rillogaritja deshton, ora/statuset nuk levizin.
     * Nuk ndryshon stokun fizik dhe nuk ben simulim te misioneve.
     */
    public List<Integer> avancoDeriNe(double ora) {
        if (!filluar) throw new IllegalStateException("Nis fillimisht investimet");
        if (!Double.isFinite(ora) || ora < oraAktuale)
            throw new IllegalArgumentException("Ora duhet te jete e fundme dhe monotone");
        List<Ndertim> perfundime = ndertimet.values().stream()
                .filter(n -> !n.perfunduar() && n.perfundimOre() <= ora)
                .sorted(Comparator.comparingDouble(Ndertim::perfundimOre)
                        .thenComparingInt(n -> n.projekti().id())).toList();
        if (!perfundime.isEmpty()) {
            Graf origjinal = kontrollues.gjendjaGrafit();
            Graf pasNdertimeve = new Graf();
            for (var planet : origjinal.planetet()) pasNdertimeve.shtoPlanet(planet);
            for (var rruge : origjinal.rruget()) pasNdertimeve.shtoRruge(rruge);
            for (ResursPlanet r : origjinal.resurset()) {
                long prodhim = r.prodhimiDitor();
                for (Ndertim n : perfundime) {
                    Infrastrukture p = n.projekti();
                    if (p.planetId() != r.idPlaneti()) continue;
                    int perqindje = r.lloji().equals("ENERGJI")
                            ? p.ndikimEnergji() : p.ndikimResurse();
                    // (prodhim * perqindje) / 100 pa tejkalim te panevojshem.
                    long shtese = Math.addExact(
                            Math.multiplyExact(prodhim / 100, perqindje),
                            (prodhim % 100) * perqindje / 100);
                    prodhim = Math.addExact(prodhim, shtese);
                }
                pasNdertimeve.shtoResurs(new ResursPlanet(r.idPlaneti(), r.lloji(),
                        prodhim, r.konsumiDitor(), r.stoku(), r.kapacitetiMagazinimit(), r.rendesia()));
            }
            // Kryen llogaritjet dhe commit-in e grafit/planeve para statusit.
            kontrollues.perditesoResursetPasNdertimit(pasNdertimeve);
            for (Ndertim n : perfundime) {
                ndertimet.put(n.projekti().id(), new Ndertim(n.projekti(),
                        n.nisjeOre(), n.perfundimOre(), true));
            }
        }
        oraAktuale = ora;
        return perfundime.stream().map(n -> n.projekti().id()).toList();
    }

    public List<Ndertim> ndertimet() { return List.copyOf(ndertimet.values()); }
    public double oraAktuale() { return oraAktuale; }
}
