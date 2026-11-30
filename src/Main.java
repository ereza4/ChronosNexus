import algoritme.Knapsack;
import algoritme.KostoRruges;
import graf.LexuesCSV;
import algoritme.ParashikimResursesh;
import algoritme.Knapsack.RezultatKnapsack;
import algoritme.PlanifikimMisioneve.RezultatMisioneve;
import algoritme.ShperndarjeGreedy.RezultatShperndarjeje;
import algoritme.VleresimCivilizimi.RezultatCivilizimi;
import algoritme.VleresimCivilizimi;
import algoritme.RiplanifikimSelektiv;
import graf.Dijkstra;
import graf.Graf;
import graf.Dijkstra.RezultatRruge;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;
import model.Anije;
import model.NgjarjeGalaktike;
import model.ParashikimResursi;
import model.PlanTransferimi;
import model.Planet;
import model.Rruge;

/**
 * Pika e vetme hyrese e Chronos Nexus.
 * Lidh fazat ekzistuese pa kopjuar ose modifikuar algoritmet e tyre.
 * Transferimet dhe caktimet e anijeve jane PLANE, jo veprime te kryera.
 */
public final class Main {
    private Main() { }

    /** Rezultat i lexueshem edhe nga testet automatike, pa shkrim skedaresh. */
    public record RezultatIntegrimi(
            Graf grafFillestar, Graf grafPasNgjarjes, int nrAnijesh,
            int nrAnijeshPasNgjarjes, int nrProjektesh,
            int horizontDite, int diteRezerve, int buxheti,
            List<ParashikimResursi> parashikimet,
            RezultatRruge rrugaFillestare, RezultatRruge rrugaPasNgjarjes,
            RezultatKnapsack dp, RezultatKnapsack greedy,
            RezultatShperndarjeje shperndarjaFillestare,
            RezultatMisioneve misionetFillestare,
            NgjarjeGalaktike ngjarja, RiplanifikimSelektiv.Raport raportNgjarjeje,
            RezultatShperndarjeje shperndarjaPasNgjarjes,
            RezultatMisioneve misionetPasNgjarjes,
            RezultatCivilizimi vleresimiFillestar,
            RezultatCivilizimi vleresimiPasNgjarjes) {
        public RezultatIntegrimi {
            parashikimet = List.copyOf(parashikimet);
        }
    }

    /**
     * Rrjedha: CSV -> Graf -> Dijkstra -> Knapsack -> Parashikimi ->
     * Greedy i resurseve -> Greedy i misioneve -> Ngjarja -> Ri-planifikimi.
     * Nuk shkruan ne disk dhe nuk ndryshon grafikun/objektet fillestare.
     * Specifikimi i ngjarjes: demo, pa, blloko:ID, hap:ID,
     * prish:ID ose prodhim:ID:LLOJ:VLERE.
     */
    public static RezultatIntegrimi ekzekuto(Path dosja, int horizontDite,
            int diteRezerve, int buxheti, String specifikimiNgjarjes) throws IOException {
        if (dosja == null || horizontDite <= 0 || diteRezerve < 0 || buxheti < 0
                || specifikimiNgjarjes == null) {
            throw new IllegalArgumentException("Dosja, horizonti, rezerva, buxheti ose ngjarja jane te pavlefshme");
        }

        Graf graf = LexuesCSV.lexoGraf(dosja);
        List<Anije> anijet = LexuesCSV.lexoAnije(dosja.resolve("anijet.csv"), graf);
        var projektet = LexuesCSV.lexoInfrastrukture(
                dosja.resolve("infrastruktura.csv"), dosja.resolve("planetet.csv"));
        // Mbron tabelen dydimensionale te Knapsack nga buxhetet jorealiste.
        if (((long) projektet.size() + 1) * ((long) buxheti + 1) > 8_000_000L) {
            throw new IllegalArgumentException("Tabela Knapsack DP do te ishte shume e madhe");
        }
        RezultatKnapsack dp = Knapsack.dp(projektet, buxheti);
        RezultatKnapsack greedy = Knapsack.greedy(projektet, buxheti);
        List<ParashikimResursi> parashikimet =
                ParashikimResursesh.llogarit(graf, horizontDite, diteRezerve);

        // Konstruktorit i takon lidhja e Fazes 4 me Fazen 5. Keshtu nuk i
        // llogarisim dy here te njejtat plane gjate integrimit.
        Path csvMisione = dosja.resolve("kerkesat_misioneve.csv");
        var kerkesatJashtme = Files.exists(csvMisione)
                ? LexuesCSV.lexoKerkesaMisioni(csvMisione, graf) : List.<model.KerkeseMisioni>of();
        RiplanifikimSelektiv kontrollues = new RiplanifikimSelektiv(
                graf, anijet, horizontDite, diteRezerve, kerkesatJashtme);
        RezultatShperndarjeje shperndarja = kontrollues.shperndarja();
        RezultatMisioneve misionet = kontrollues.misionet();
        RezultatCivilizimi scoreFillestar = VleresimCivilizimi.llogarit(
                graf, projektet, dp, shperndarja, misionet);

        // Kerkimi demonstrues lidhet me nje transferim real nese ekziston.
        // Per dataset pa transferime, perdoren dy planetet e pare.
        int nga, te;
        if (!shperndarja.planet().isEmpty()) {
            PlanTransferimi transferimi = shperndarja.planet().get(0);
            nga = transferimi.nga();
            te = transferimi.te();
        } else {
            List<Integer> id = graf.planetet().stream().map(Planet::id).limit(2).toList();
            nga = id.get(0);
            te = id.size() == 2 ? id.get(1) : id.get(0);
        }
        RezultatRruge rruga = Dijkstra.gjejRrugen(graf, nga, te, KostoRruges.Profili.FURNIZIM);
        RezultatRruge ngaCache = kontrollues.kerkoRrugen(nga, te, KostoRruges.Profili.FURNIZIM);
        kontrolloRruget(rruga, ngaCache);

        NgjarjeGalaktike ngjarja = lexoNgjarjen(
                specifikimiNgjarjes, graf, shperndarja);
        RiplanifikimSelektiv.Raport raport = null;
        if (ngjarja != null) {
            raport = kontrollues.perpuno(ngjarja);
        }
        Graf grafPas = kontrollues.gjendjaGrafit();
        RezultatRruge rrugaPas = kontrollues.kerkoRrugen(nga, te, KostoRruges.Profili.FURNIZIM);
        kontrolloRruget(rrugaPas,
                Dijkstra.gjejRrugen(grafPas, nga, te, KostoRruges.Profili.FURNIZIM));

        RezultatCivilizimi scorePas = ngjarja == null ? scoreFillestar
                : VleresimCivilizimi.llogarit(grafPas, projektet, dp,
                        kontrollues.shperndarja(), kontrollues.misionet());

        return new RezultatIntegrimi(graf, grafPas, anijet.size(),
                kontrollues.anijet().size(), projektet.size(),
                horizontDite, diteRezerve, buxheti, parashikimet,
                rruga, rrugaPas, dp, greedy, shperndarja, misionet,
                ngjarja, raport, kontrollues.shperndarja(), kontrollues.misionet(),
                scoreFillestar, scorePas);
    }

    private static NgjarjeGalaktike lexoNgjarjen(String specifikimi, Graf graf,
            RezultatShperndarjeje shperndarja) {
        if (specifikimi.equalsIgnoreCase("pa")) return null;
        if (specifikimi.equalsIgnoreCase("demo")) {
            for (PlanTransferimi p : shperndarja.planet()) {
                if (!p.idRrugeve().isEmpty()) return NgjarjeGalaktike.blloko(p.idRrugeve().get(0));
            }
            for (Rruge r : graf.rruget()) {
                if (r.disponueshme()) return NgjarjeGalaktike.blloko(r.id());
            }
            return null; // Nuk ka rruge aktive per t'u bllokuar.
        }
        String[] f = specifikimi.split(":", -1);
        try {
            if (f.length == 2) {
                int id = Integer.parseInt(f[1]);
                return switch (f[0].toLowerCase(Locale.ROOT)) {
                    case "blloko" -> NgjarjeGalaktike.blloko(id);
                    case "hap" -> NgjarjeGalaktike.hap(id);
                    case "prish" -> NgjarjeGalaktike.prishAnije(id);
                    default -> throw new IllegalArgumentException("Lloj ngjarjeje i panjohur");
                };
            }
            if (f.length == 4 && f[0].equalsIgnoreCase("prodhim")) {
                return NgjarjeGalaktike.ndryshoProdhim(
                        Integer.parseInt(f[1]), f[2], Long.parseLong(f[3]));
            }
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Parametri numerik i ngjarjes eshte i pavlefshem", e);
        }
        throw new IllegalArgumentException("Ngjarje e pavlefshme. Perdor: demo | pa | blloko:ID | hap:ID | prish:ID | prodhim:ID:LLOJ:VLERE");
    }

    private static void kontrolloRruget(RezultatRruge a, RezultatRruge b) {
        if (a.uGjet() != b.uGjet() || !a.planetet().equals(b.planetet())
                || !a.idRrugeve().equals(b.idRrugeve())
                || Double.compare(a.kosto(), b.kosto()) != 0
                || Double.compare(a.koha(), b.koha()) != 0) {
            throw new IllegalStateException("Cache dhe Dijkstra dhane rruge te ndryshme");
        }
    }

    private static void shtyp(RezultatIntegrimi r) {
        System.out.println("=== CHRONOS NEXUS - INTEGRIMI PERFUNDIMTAR ===");
        System.out.printf("Galaktika: %d planete | %d rruge | %d resurse | %d anije%n",
                r.grafFillestar().numriPlanetave(), r.grafFillestar().numriRrugeve(),
                r.grafFillestar().numriResurseve(), r.nrAnijesh());
        System.out.printf("Parametrat: %d dite | rezerve %d dite | buxheti %d%n",
                r.horizontDite(), r.diteRezerve(), r.buxheti());

        System.out.println("\n1. Dijkstra (profili FURNIZIM)");
        shtypRrugen(r.rrugaFillestare());

        System.out.println("\n2. Infrastruktura (Knapsack 0/1)");
        System.out.printf(Locale.US, "Projekte: %d | DP: %.1f pike, kosto %d | Greedy: %.1f pike, kosto %d%n",
                r.nrProjektesh(), r.dp().pike(), r.dp().kostoPerdorur(),
                r.greedy().pike(), r.greedy().kostoPerdorur());
        System.out.println("ID e projekteve DP: " + r.dp().projektet().stream()
                .map(p -> String.valueOf(p.id())).collect(Collectors.joining(", ")));
        System.out.println("Zgjedhja eshte plan investimi, jo ndertim i kryer.");

        System.out.println("\n3. Parashikimi i resurseve");
        long regjistrimeMeMungese = r.parashikimet().stream().filter(p -> p.mungesa() > 0).count();
        long mungesa = r.parashikimet().stream().mapToLong(ParashikimResursi::mungesa).sum();
        System.out.println("Regjistrime: " + r.parashikimet().size()
                + " | Me mungese: " + regjistrimeMeMungese
                + " | Mungese teorike totale: " + mungesa);

        System.out.println("\n4. Greedy i resurseve (URGJENCE)");
        shtypShperndarjen(r.shperndarjaFillestare());

        System.out.println("\n5. Planifikimi Greedy i misioneve (PRIORITET)");
        shtypMisionet(r.misionetFillestare());

        System.out.println("\n6. Ngjarja dinamike dhe ri-planifikimi");
        if (r.ngjarja() == null) {
            System.out.println("Nuk u aplikua ngjarje.");
        } else {
            var n = r.raportNgjarjeje();
            System.out.println("Ngjarja: " + r.ngjarja().tipi());
            System.out.println("Anije te mbetura pas ngjarjes: " + r.nrAnijeshPasNgjarjes());
            System.out.println("Invalidim cache: " + n.cacheInvaliduar()
                    + (n.invalidimGlobal() ? " (global)" : " (jo global)"));
            System.out.println("Resurset u rillogariten: " + n.resurseRillogaritur()
                    + " | Misionet u rillogariten: " + n.misioneRillogaritur());
            System.out.println("Misione te ndryshuara (ID te planit): " + n.misioneNdryshuara());
            System.out.println("Rruga pas ngjarjes:");
            shtypRrugen(r.rrugaPasNgjarjes());
            System.out.println("Plani i ri i resurseve:");
            shtypShperndarjen(r.shperndarjaPasNgjarjes());
            System.out.println("Plani i ri i misioneve:");
            shtypMisionet(r.misionetPasNgjarjes());
        }
        System.out.println("\n7. CivilizationScore - CILESIA E PLANIT (jo rezultat i realizuar)");
        shtypScore("Fillestar", r.vleresimiFillestar());
        if (r.ngjarja() != null) shtypScore("Pas ngjarjes", r.vleresimiPasNgjarjes());
        System.out.println("Shkenca dhe zgjerimi territorial: te pamatshme (0 pike ne kete model).");
        System.out.println("Asnje mision nuk shenohet si i perfunduar; rezultati vlereson vetem planin.");

        System.out.println("\nSHENIM: Transferimet dhe misionet jane PLANE / ORARE TE PROPOZUARA, jo dergesa reale.");
    }

    private static void shtypScore(String gjendja, RezultatCivilizimi score) {
        System.out.printf(Locale.US,
                "%s: %.2f / 100 | siguria resurseve %.1f%% | mbulimi popullsise %.1f%% "
                + "| misionet %.1f%% | potencial infrastrukture %.1f%%%n",
                gjendja, score.civilizationScore(), 100 * score.siguriaEResurseve(),
                100 * score.mbulimiIPopullsise(), 100 * score.realizueshmeriaEMisioneve(),
                100 * score.potencialiIInfrastruktures());
        System.out.printf(Locale.US,
                "Mungesa: %d | pas transferimeve: %d | pas caktimeve: %d "
                + "| distance e planifikuar: %.2f | karburant: %.2f | kosto: %.2f "
                + "| risk mesatar: %.4f%n",
                score.mungesaParashikuar(), score.mungesaPasPlaneve(),
                score.mungesaPasCaktimeve(), score.distancaEPlanifikuar(),
                score.karburantiIPlanifikuar(), score.kostoOperativeEPlanifikuar(),
                score.riskMesatarIPonderuar());
    }

    private static void shtypRrugen(RezultatRruge r) {
        if (!r.uGjet()) System.out.println("Rruge e paarritshme ne graf.");
        else System.out.printf(Locale.US, "Planetet: %s | Kosto: %.4f | Koha: %.2f ore%n",
                r.planetet(), r.kosto(), r.koha());
    }

    private static void shtypShperndarjen(RezultatShperndarjeje r) {
        System.out.println("Plane: " + r.planet().size() + " | Sasi: " + r.sasiaPlanifikuar()
                + " | Mungesa pa mbuluar: " + r.mungesaTotale()
                + " | Dijkstra: " + r.kerkimeDijkstra());
    }

    private static void shtypMisionet(RezultatMisioneve r) {
        System.out.println("Caktuar: " + r.caktimet().size() + " (" + r.sasiaCaktuar()
                + " njesi) | Shtyre: " + r.arsyetEShtyrjes().size() + " ("
                + r.sasiaShtyre() + " njesi)");
    }

    private static void ruajRaport(RezultatIntegrimi r, Path skedari) throws IOException {
        Files.createDirectories(skedari.getParent());
        StringBuilder csv = new StringBuilder("gjendja,planetet,rruget,resurset,anije,projekte,buxheti,pikeDP,pikeGreedy,planeTransferimi,sasiaPlanifikuar,mungesaPaMbuluar,misioneCaktuar,sasiaCaktuar,misioneShtyra,sasiaShtyre,ngjarja,scorePlani,mbulimResursesh,mbulimPopullsie,realizueshmeriMisionesh,potencialInfrastrukture,shkencePaModel,territorPaModel,mungesaPasCaktimeve,distancaPlan,kostoOperativePlan,karburantPlan,riskMesatarPlan\n");
        shtoRresht(csv, "FILLESTAR", r.grafFillestar(), r, r.shperndarjaFillestare(),
                r.misionetFillestare(), r.nrAnijesh(), "PA");
        if (r.ngjarja() != null) {
            shtoRresht(csv, "PAS_NGJARJES", r.grafPasNgjarjes(), r,
                    r.shperndarjaPasNgjarjes(), r.misionetPasNgjarjes(),
                    r.nrAnijeshPasNgjarjes(), r.ngjarja().tipi().name());
        }
        Files.writeString(skedari, csv.toString(), StandardCharsets.UTF_8);
    }

    private static void shtoRresht(StringBuilder csv, String etiketa, Graf g,
            RezultatIntegrimi r, RezultatShperndarjeje s, RezultatMisioneve m,
            int numriAnijeve, String ngjarja) {
        RezultatCivilizimi sc = etiketa.equals("FILLESTAR")
                ? r.vleresimiFillestar() : r.vleresimiPasNgjarjes();
        csv.append(String.format(Locale.US,
                "%s,%d,%d,%d,%d,%d,%d,%.1f,%.1f,%d,%d,%d,%d,%d,%d,%d,%s,"
                + "%.4f,%.6f,%.6f,%.6f,%.6f,%.1f,%.1f,%d,%.4f,%.4f,%.4f,%.6f%n",
                etiketa, g.numriPlanetave(), g.numriRrugeve(), g.numriResurseve(),
                numriAnijeve, r.nrProjektesh(), r.buxheti(), r.dp().pike(), r.greedy().pike(),
                s.planet().size(), s.sasiaPlanifikuar(), s.mungesaTotale(),
                m.caktimet().size(), m.sasiaCaktuar(), m.arsyetEShtyrjes().size(),
                m.sasiaShtyre(), ngjarja, sc.civilizationScore(),
                sc.siguriaEResurseve(), sc.mbulimiIPopullsise(),
                sc.realizueshmeriaEMisioneve(), sc.potencialiIInfrastruktures(),
                sc.progresiShkencor(), sc.zgjerimiTerritorial(),
                sc.mungesaPasCaktimeve(), sc.distancaEPlanifikuar(),
                sc.kostoOperativeEPlanifikuar(), sc.karburantiIPlanifikuar(),
                sc.riskMesatarIPonderuar()));
    }

    /** Nje pike hyrjeje per demonstrimet, simulimin dhe eksperimentet. */
    public static void main(String[] args) {
        if (args.length == 0) { integrim(args); return; }
        String menyra = args[0];
        String[] parametra = java.util.Arrays.copyOfRange(args, 1, args.length);
        try {
            switch (menyra) {
                case "--help", "-h", "ndihme" -> ndihme();
                case "integrim" -> integrim(parametra);
                case "graf", "rruge", "infrastrukture", "resurse", "misione", "ndertime",
                        "riplanifikim", "ngjarje", "vendndodhje" -> Demonstrime.ekzekuto(menyra, parametra);
                case "ekzekutim", "pasiguri", "simulim" -> DemonstrimeSimulimi.ekzekuto(menyra, parametra);
                case "hibrid" -> DemonstrimeHibride.ekzekuto(parametra);
                case "eksperimente" -> DemonstrimeEksperimentesh.ekzekuto(parametra);
                case "matje-pasigurie" -> MatjePasigurie.main(parametra);
                case "matje-shkallezueshmeri" -> MatjeShkallezueshmerie.main(parametra);
                case "matje-memorie" -> MatjeMemorieLarge.main(parametra);
                default -> {
                    // Kompatibilitet me sintaksen e vjeter Main <dosja> ...
                    if (Files.isDirectory(Path.of(menyra))) integrim(args);
                    else throw new IllegalArgumentException("Komande ose dosje e panjohur: " + menyra);
                }
            }
        } catch (Exception gabimi) {
            System.err.println("GABIM: " + gabimi.getMessage());
            System.err.println("Per ndihme: java -cp out Main --help");
            System.exit(1);
        }
    }

    private static void ndihme() {
        System.out.println("ChronosNexus - java -cp out Main <komanda> [argumentet]");
        System.out.println("integrim [dosja] [horizontDite] [diteRezerve] [buxheti] [ngjarja]");
        System.out.println("simulim [dosja] [ore] [buxheti] [ripozicionim | pasiguri seed vonesaMaksOre [ripozicionim]] [--civilizim norma] [--auto kufiDPMiB] [--csv skedari]");
        System.out.println("graf [dosja] | rruge [nga] [te] [profili] [dosja]");
        System.out.println("resurse | misione | riplanifikim [horizontDite] [diteRezerve] [dosja]");
        System.out.println("infrastrukture [buxheti] [infrastruktura.csv] [planetet.csv] | ndertime [buxheti] [dosja]");
        System.out.println("ngjarje [dosja] [csv] [horizontDite] | vendndodhje [dosja]");
        System.out.println("ekzekutim [dosja] [ore] | pasiguri [dosja] [ore] [seed] [vonesaMaksOre]");
        System.out.println("eksperimente <rruge|cache|cache_skenare|knapsack|integrim> <dosja> [nr] [ngrohje] [perseritje] [seed]");
        System.out.println("hibrid <dosja> <baseline|hybrid|adaptive> <horizontDite> <diteRezerve> <ngrohje> <perseritje> <csv>");
        System.out.println("matje-pasigurie | matje-shkallezueshmeri | matje-memorie (argumentet ekzistuese)");
    }

    private static void integrim(String[] args) {
        try {
            if (args.length > 5) throw new IllegalArgumentException("Numer i tepert argumentesh");
            Path dosja = args.length > 0 ? Path.of(args[0]) : Path.of("data", "test5");
            int horizont = args.length > 1 ? Integer.parseInt(args[1]) : 7;
            int rezerve = args.length > 2 ? Integer.parseInt(args[2]) : 2;
            int buxheti = args.length > 3 ? Integer.parseInt(args[3]) : 100;
            String ngjarja = args.length > 4 ? args[4] : "demo";
            long t0 = System.nanoTime();
            RezultatIntegrimi rezultat = ekzekuto(dosja, horizont, rezerve, buxheti, ngjarja);
            long nanos = System.nanoTime() - t0;
            shtyp(rezultat);
            Path raport = Path.of("rezultate", "integrim_final.csv");
            ruajRaport(rezultat, raport);
            System.out.printf(Locale.US, "%nKoha e integrimit (demonstrim): %.3f ms%n", nanos / 1e6);
            System.out.println("Raporti u ruajt te: " + raport);
        } catch (IOException | IllegalArgumentException | IllegalStateException gabimi) {
            System.err.println("GABIM INTEGRIMI: " + gabimi.getMessage());
            System.err.println("Perdorimi: java -cp out Main integrim [dosjaCSV] [horizontDite] [diteRezerve] [buxheti] [ngjarja]");
            System.err.println("Ngjarja: demo | pa | blloko:ID | hap:ID | prish:ID | prodhim:ID:LLOJ:VLERE");
            System.exit(1);
        }
    }
}
