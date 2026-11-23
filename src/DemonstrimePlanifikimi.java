// Demonstrime te organizuara sipas funksionalitetit.
import algoritme.KnapsackDP;
import algoritme.KnapsackGreedy;
import algoritme.LexuesAnijesh;
import algoritme.LexuesInfrastrukture;
import algoritme.MenaxhimInfrastrukture;
import algoritme.RiplanifikimSelektiv;
import algoritme.ParashikimResursesh;
import algoritme.PlanifikimMisioneve;
import algoritme.RezultatKnapsack;
import algoritme.RezultatMisioneve;
import algoritme.RezultatShperndarjeje;
import algoritme.ShperndarjeGreedy;
import graf.Graf;
import graf.LexuesIDhenave;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;
import model.Anije;
import model.CaktimMisioni;
import model.Infrastrukture;
import model.Mision;
import model.ParashikimResursi;
import model.PlanTransferimi;

/** Hyrje e vecante per Fazën 3; nuk zevendeson Main.java. */
class DemoInfrastrukture {
    public static void main(String[] args) {
        try {
            if (args.length > 3) {
                throw new IllegalArgumentException("Perdor: DemoInfrastrukture [buxheti] [infrastruktura.csv] [planetet.csv]");
            }
            int buxheti = args.length >= 1 ? Integer.parseInt(args[0]) : 100;
            Path skedari = args.length >= 2 ? Path.of(args[1])
                    : Path.of("data", "test5", "infrastruktura.csv");
            Path planetet = args.length >= 3 ? Path.of(args[2])
                    : Path.of("data", "test5", "planetet.csv");
            List<Infrastrukture> projektet = LexuesInfrastrukture.lexo(skedari, planetet);

            long t0 = System.nanoTime();
            RezultatKnapsack dp = KnapsackDP.zgjidh(projektet, buxheti);
            long dpNs = System.nanoTime() - t0;
            t0 = System.nanoTime();
            RezultatKnapsack greedy = KnapsackGreedy.zgjidh(projektet, buxheti);
            long greedyNs = System.nanoTime() - t0;

            System.out.println("=== CHRONOS NEXUS - FAZA 3: KNAPSACK 0/1 ===");
            System.out.println("Projekte: " + projektet.size() + " | Buxheti: " + buxheti);
            shtyp("DP (optimale per kete model)", dp, dpNs);
            shtyp("GREEDY (vlera/kosto)", greedy, greedyNs);
            System.out.printf(Locale.US, "%nDallimi i pikeve (DP - GREEDY): %.1f%n",
                    dp.pike() - greedy.pike());

            Path raporti = Path.of("rezultate", "faza3_knapsack.csv");
            Files.createDirectories(raporti.getParent());
            String csv = "algoritmi,buxheti,kostoPerdorur,pike,projekteId,kohaMs\n"
                    + rreshti("DP", dp, dpNs) + rreshti("GREEDY", greedy, greedyNs);
            Files.writeString(raporti, csv, StandardCharsets.UTF_8);
            System.out.println("Rezultati u ruajt ne: " + raporti);
        } catch (IOException | IllegalArgumentException gabimi) {
            System.err.println("GABIM: " + gabimi.getMessage());
            System.err.println("Perdorimi: java -cp out DemoInfrastrukture 100 data\\test5\\infrastruktura.csv data\\test5\\planetet.csv");
            System.exit(1);
        }
    }

    private static void shtyp(String emri, RezultatKnapsack r, long ns) {
        System.out.println("\n" + emri);
        System.out.println("  Projektet: " + r.projektet().stream()
                .map(p -> p.id() + " (" + p.emri() + ")")
                .collect(Collectors.joining(", ")));
        System.out.println("  ID: " + r.projektet().stream()
                .map(p -> String.valueOf(p.id())).collect(Collectors.joining(";")));
        System.out.printf(Locale.US, "  Kosto: %d/%d | Pike: %.1f | Koha: %.3f ms%n",
                r.kostoPerdorur(), r.buxheti(), r.pike(), ns / 1_000_000.0);
    }

    private static String rreshti(String emri, RezultatKnapsack r, long ns) {
        String ids = r.projektet().stream()
                .map(p -> String.valueOf(p.id())).collect(Collectors.joining(";"));
        return String.format(Locale.US, "%s,%d,%d,%.1f,%s,%.3f%n",
                emri, r.buxheti(), r.kostoPerdorur(), r.pike(), ids, ns / 1_000_000.0);
    }
}

/** Ekzekutim i vecante i Fazes 4; nuk ndryshon Main.java. */
class DemoResurse {
    public static void main(String[] args) {
        try {
            if (args.length > 3) {
                throw new IllegalArgumentException("Perdor: DemoResurse [horizontDite] [diteRezerve] [dosjaCSV]");
            }
            int horizont = args.length >= 1 ? Integer.parseInt(args[0]) : 7;
            int rezerve = args.length >= 2 ? Integer.parseInt(args[1]) : 2;
            Path dosja = args.length >= 3 ? Path.of(args[2]) : Path.of("data", "test5");
            Graf graf = LexuesIDhenave.lexo(dosja);
            var parashikimet = ParashikimResursesh.llogarit(graf, horizont, rezerve);
            RezultatShperndarjeje baze = ShperndarjeGreedy.baze(graf, horizont, rezerve);
            RezultatShperndarjeje urgjence = ShperndarjeGreedy.meUrgjence(graf, horizont, rezerve);
            System.out.println("=== CHRONOS NEXUS - FAZA 4: RESURSET ===");
            System.out.println("Horizonti: " + horizont + " dite | Rezerva: " + rezerve + " dite konsumi");
            System.out.println("Parashikime: " + parashikimet.size());
            for (ParashikimResursi p : parashikimet) {
                if (p.mungesa() > 0) {
                    System.out.println("  Planet " + p.resurs().idPlaneti() + " " + p.resurs().lloji()
                            + " | Stoku fund: " + p.stokuFund() + " | Rezerva: "
                            + p.rezervaSigurise() + " | Mungesa: " + p.mungesa());
                }
            }
            shtyp(baze);
            shtyp(urgjence);
            Path output = Path.of("rezultate");
            Files.createDirectories(output);
            Files.writeString(output.resolve("faza4_parashikim.csv"), csvParashikimet(parashikimet), StandardCharsets.UTF_8);
            Files.writeString(output.resolve("faza4_transfere_baze.csv"), csvTransfere(baze), StandardCharsets.UTF_8);
            Files.writeString(output.resolve("faza4_transfere_urgjence.csv"), csvTransfere(urgjence), StandardCharsets.UTF_8);
            Files.writeString(output.resolve("faza4_mungesa.csv"), csvMungesat(baze, urgjence), StandardCharsets.UTF_8);
            System.out.println("U ruajten 4 raporte CSV ne dosjen rezultate/. Keto jane PLANE, jo dergesa reale.");
        } catch (IOException | IllegalArgumentException gabimi) {
            System.err.println("GABIM: " + gabimi.getMessage());
            System.err.println("Perdorimi: java -cp out DemoResurse 7 2 data\\test5");
            System.exit(1);
        }
    }

    private static void shtyp(RezultatShperndarjeje r) {
        System.out.println("\n" + r.varianti() + " | Plane: " + r.planet().size()
                + " | Sasia e planifikuar: " + r.sasiaPlanifikuar()
                + " | Mungesa pa mbuluar: " + r.mungesaTotale()
                + " | Kerkime Dijkstra: " + r.kerkimeDijkstra());
        for (PlanTransferimi p : r.planet()) {
            System.out.printf(Locale.US, "  %d -> %d | %s | %d njesi | rruga %s | %.2f ore%n",
                    p.nga(), p.te(), p.lloji(), p.sasia(), p.planetet(), p.kohaOre());
        }
    }

    private static String csvParashikimet(List<ParashikimResursi> ps) {
        StringBuilder b = new StringBuilder("idPlaneti,lloji,stokuFillim,prodhimDitor,konsumDitor,rezervaSigurise,stokuFundTeorik,mungesa,diteDeriNenRezerve,diteDeriPaStok\n");
        for (ParashikimResursi p : ps) {
            b.append(String.format(Locale.US, "%d,%s,%d,%d,%d,%d,%d,%d,%.6f,%.6f%n",
                    p.resurs().idPlaneti(), p.resurs().lloji(), p.resurs().stoku(),
                    p.resurs().prodhimiDitor(), p.resurs().konsumiDitor(),
                    p.rezervaSigurise(), p.stokuFund(), p.mungesa(),
                    p.diteDeriNenRezerve(), p.diteDeriPaStok()));
        }
        return b.toString();
    }

    private static String csvTransfere(RezultatShperndarjeje r) {
        StringBuilder b = new StringBuilder("varianti,nga,te,lloji,sasia,planetet,idRrugeve,kostoRruges,kohaOre,besueshmeria,status\n");
        for (PlanTransferimi p : r.planet()) {
            String planete = p.planetet().stream().map(String::valueOf).collect(Collectors.joining("->"));
            String rruge = p.idRrugeve().stream().map(String::valueOf).collect(Collectors.joining(";"));
            b.append(String.format(Locale.US, "%s,%d,%d,%s,%d,%s,%s,%.6f,%.6f,%.6f,PLANIFIKUAR%n",
                    r.varianti(), p.nga(), p.te(), p.lloji(), p.sasia(), planete,
                    rruge, p.kostoRruges(), p.kohaOre(), p.besueshmeria()));
        }
        return b.toString();
    }

    private static String csvMungesat(RezultatShperndarjeje... rezultatet) {
        StringBuilder b = new StringBuilder("varianti,idPlaneti,lloji,mungesaPaMbuluar\n");
        for (RezultatShperndarjeje r : rezultatet) {
            for (Map.Entry<String, Long> e : r.mungesaPaMbuluara().entrySet().stream()
                    .sorted(Map.Entry.comparingByKey()).toList()) {
                String[] p = e.getKey().split(":");
                b.append(r.varianti()).append(',').append(p[0]).append(',')
                        .append(p[1]).append(',').append(e.getValue()).append('\n');
            }
        }
        return b.toString();
    }
}

/** Demonstrim i pavarur: Faza 4 -> misionet -> caktimi ne anije. */
class DemoMisione {
    public static void main(String[] args) {
        try {
            if (args.length > 3) {
                throw new IllegalArgumentException("Perdor: DemoMisione [horizontDite] [diteRezerve] [dosjaCSV]");
            }
            int horizont = args.length > 0 ? Integer.parseInt(args[0]) : 7;
            int rezerve = args.length > 1 ? Integer.parseInt(args[1]) : 2;
            Path dosja = args.length > 2 ? Path.of(args[2]) : Path.of("data", "test5");
            Graf graf = LexuesIDhenave.lexo(dosja);
            List<Anije> anijet = LexuesAnijesh.lexo(dosja.resolve("anijet.csv"), graf);
            RezultatShperndarjeje shperndarja = ShperndarjeGreedy.meUrgjence(graf, horizont, rezerve);
            RezultatMisioneve radhe = PlanifikimMisioneve.sipasRadhes(
                    graf, shperndarja, anijet, horizont);
            RezultatMisioneve prioritet = PlanifikimMisioneve.mePrioritet(
                    graf, shperndarja, anijet, horizont);

            System.out.println("=== CHRONOS NEXUS - FAZA 5: MISIONET DHE ANIJET ===");
            System.out.println("Horizonti: " + horizont + " dite | Rezerva: " + rezerve + " dite");
            System.out.println("Anije: " + anijet.size() + " | Plane te Fazes 4 (URGJENCE): "
                    + shperndarja.planet().size() + " | Sasia: " + shperndarja.sasiaPlanifikuar());
            shtyp(radhe);
            shtyp(prioritet);
            Path dosjaRezultateve = Path.of("rezultate");
            Files.createDirectories(dosjaRezultateve);
            Files.writeString(dosjaRezultateve.resolve("faza5_misione_radhe.csv"),
                    neCSV(radhe), StandardCharsets.UTF_8);
            Files.writeString(dosjaRezultateve.resolve("faza5_misione_prioritet.csv"),
                    neCSV(prioritet), StandardCharsets.UTF_8);
            System.out.println("U ruajten 2 CSV ne rezultate/. CAKTUAR do te thote vetem orar i propozuar.");
        } catch (IOException | IllegalArgumentException gabimi) {
            System.err.println("GABIM: " + gabimi.getMessage());
            System.err.println("Perdorimi: java -cp out DemoMisione 7 2 data\\test5");
            System.exit(1);
        }
    }

    private static void shtyp(RezultatMisioneve r) {
        System.out.println("\n" + r.varianti() + " | Caktuar: " + r.caktimet().size()
                + " (" + r.sasiaCaktuar() + " njesi) | Shtyre: "
                + r.arsyetEShtyrjes().size() + " (" + r.sasiaShtyre() + " njesi)");
        Map<Integer, CaktimMisioni> sipasId = new HashMap<>();
        for (CaktimMisioni c : r.caktimet()) sipasId.put(c.mision().id(), c);
        for (Mision m : r.misionet()) {
            CaktimMisioni c = sipasId.get(m.id());
            String baza = "  M" + m.id() + " " + m.transferimi().nga()
                    + "->" + m.transferimi().te() + " " + m.transferimi().lloji()
                    + " " + m.transferimi().sasia() + " njesi";
            if (c == null) {
                System.out.println(baza + " | SHTYRE | " + r.arsyetEShtyrjes().get(m.id()));
            } else {
                System.out.printf(Locale.US,
                        "%s | anija %d | nisje %.2f h | mberritje %.2f h | karburant %.2f | status CAKTUAR%n",
                        baza, c.idAnije(), c.nisjeOre(), c.mberritjeOre(), c.karburantPerdorur());
            }
        }
    }

    private static String neCSV(RezultatMisioneve r) {
        StringBuilder b = new StringBuilder("varianti,idMisioni,nga,te,lloji,sasia,prioritet,afatiOre,afatStrikt,idAnije,nisjeOre,mberritjeOre,karburant,kostoOperative,besueshmeriaTotale,status,arsye\n");
        Map<Integer, CaktimMisioni> sipasId = new HashMap<>();
        for (CaktimMisioni c : r.caktimet()) sipasId.put(c.mision().id(), c);
        for (Mision m : r.misionet()) {
            var t = m.transferimi();
            b.append(String.format(Locale.US, "%s,%d,%d,%d,%s,%d,%.8f,%.6f,%s,",
                    r.varianti(), m.id(), t.nga(), t.te(), t.lloji(),
                    t.sasia(), m.prioritet(0), m.afatiOre(), m.afatStrikt()));
            CaktimMisioni c = sipasId.get(m.id());
            if (c == null) {
                b.append(",,,,,,SHTYRE,").append(r.arsyetEShtyrjes().get(m.id())).append('\n');
            } else {
                b.append(String.format(Locale.US, "%d,%.6f,%.6f,%.6f,%.6f,%.6f,CAKTUAR,%n",
                        c.idAnije(), c.nisjeOre(), c.mberritjeOre(),
                        c.karburantPerdorur(), c.kostoOperative(), c.besueshmeriaTotale()));
            }
        }
        return b.toString();
    }
}

/** Demonstron dallimin ndermjet perzgjedhjes, ndertimit dhe efektit mbi prodhimin. */
class DemoNdertime {
    public static void main(String[] args) throws IOException {
        if (args.length > 2)
            throw new IllegalArgumentException("Perdor: DemoNdertime [buxheti] [dosjaCSV]");
        int buxheti = args.length == 0 ? 100 : Integer.parseInt(args[0]);
        Path dosja = args.length < 2 ? Path.of("data", "test5") : Path.of(args[1]);
        Graf graf = LexuesIDhenave.lexo(dosja);
        var projekte = LexuesInfrastrukture.lexo(dosja.resolve("infrastruktura.csv"),
                dosja.resolve("planetet.csv"));
        RezultatKnapsack zgjedhja = KnapsackDP.zgjidh(projekte, buxheti);
        RiplanifikimSelektiv kontrollues = new RiplanifikimSelektiv(graf,
                LexuesAnijesh.lexo(dosja.resolve("anijet.csv"), graf), 7, 2);
        MenaxhimInfrastrukture ndertimet = new MenaxhimInfrastrukture(kontrollues);
        ndertimet.fillo(zgjedhja, 0);
        System.out.println("=== NDERTIMET E INFRASTRUKTURES ===");
        System.out.println("Knapsack: " + zgjedhja.kostoPerdorur() + "/"
                + zgjedhja.buxheti() + " buxhet; " + zgjedhja.projektet().size() + " projekte");
        for (var n : ndertimet.ndertimet()) {
            System.out.printf(Locale.US, "Projekti %d, planet %d, perfundon ne oren %.0f%n",
                    n.projekti().id(), n.projekti().planetId(), n.perfundimOre());
        }
        shtypGjendjen("Para ndertimit", kontrollues.gjendjaGrafit());
        var afatet = ndertimet.ndertimet().stream().map(n -> n.perfundimOre()).distinct().sorted().toList();
        for (double ore : afatet) {
            List<Integer> perfunduar = ndertimet.avancoDeriNe(ore);
            System.out.println("Ora " + ore + ": perfunduan " + perfunduar);
            shtypGjendjen("Pas perfundimit", kontrollues.gjendjaGrafit());
        }
        System.out.println("Stoku nuk shtohet nga ndertimi; prodhimi ndryshon vetem pas afatit.");
    }

    private static void shtypGjendjen(String titulli, Graf g) {
        System.out.println(titulli + ":");
        for (var r : g.resurset())
            System.out.println("  " + r.idPlaneti() + "/" + r.lloji()
                    + " prodhimDitor=" + r.prodhimiDitor() + " stok=" + r.stoku());
    }
}
