import algoritme.CacheRrugesh;
import algoritme.Knapsack.RezultatKnapsack;
import algoritme.Knapsack;
import algoritme.KostoRruges;
import algoritme.MenaxhimInfrastrukture;
import algoritme.MenaxhimVendndodhjesh;
import algoritme.ParashikimResursesh;
import algoritme.PlanifikimMisioneve.RezultatMisioneve;
import algoritme.PlanifikimMisioneve;
import algoritme.ProcesuesNgjarjeshKohore;
import algoritme.RiplanifikimSelektiv;
import algoritme.ShperndarjeGreedy.RezultatShperndarjeje;
import algoritme.ShperndarjeGreedy;
import graf.Dijkstra.RezultatRruge;
import graf.Dijkstra;
import graf.Graf;
import graf.LexuesCSV;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import model.Anije;
import model.CaktimMisioni;
import model.Infrastrukture;
import model.KerkeseMisioni;
import model.Mision;
import model.NgjarjeGalaktike;
import model.ParashikimResursi;
import model.PlanTransferimi;
import model.Planet;
import model.ResursPlanet;
import model.Rruge;

/** Demonstrime te aksesueshme permes Main, pa pika hyrjeje te vecanta. */
final class Demonstrime {
    private Demonstrime() {}

    static void ekzekuto(String menyra, String[] args) throws Exception {
        switch (menyra) {
            case "graf" -> DemoGraf.ekzekuto(args);
            case "rruge" -> DemoRruge.ekzekuto(args);
            case "infrastrukture" -> DemoInfrastrukture.ekzekuto(args);
            case "resurse" -> DemoResurse.ekzekuto(args);
            case "misione" -> DemoMisione.ekzekuto(args);
            case "ndertime" -> DemoNdertime.ekzekuto(args);
            case "riplanifikim" -> DemoRiplanifikim.ekzekuto(args);
            case "ngjarje" -> DemoNgjarje.ekzekuto(args);
            case "vendndodhje" -> DemoVendndodhje.ekzekuto(args);
            default -> throw new IllegalArgumentException("Menyre e panjohur: " + menyra);
        }
    }

    // Demonstrime te organizuara sipas funksionalitetit.

    /** Demonstrimi i leximit te grafit. */
    private static final class DemoGraf {
        static void ekzekuto(String[] args) {
            Path dosja = args.length > 0 ? Path.of(args[0]) : Path.of("data", "test5");
            long fillimi = System.nanoTime();
            try {
                Graf graf = LexuesCSV.lexoGraf(dosja);
                long kohaMs = (System.nanoTime() - fillimi) / 1_000_000;
                long aktive = graf.rruget().stream().filter(Rruge::disponueshme).count();

                System.out.println("=== CHRONOS NEXUS - FAZA 1 ===");
                System.out.println("Dosja: " + dosja);
                System.out.println("Planete: " + graf.numriPlanetave());
                System.out.println("Rruge: " + graf.numriRrugeve()
                        + " (aktive: " + aktive + ", te bllokuara: "
                        + (graf.numriRrugeve() - aktive) + ")");
                System.out.println("Regjistrime resursesh: " + graf.numriResurseve());
                System.out.println();

                for (Planet planet : graf.planetet()) {
                    System.out.print("Planeti " + planet.id() + " -> ");
                    for (Rruge rruge : graf.rrugetNga(planet.id())) {
                        System.out.print(rruge.te()
                                + (rruge.disponueshme() ? " [aktive] " : " [bllokuar] "));
                    }
                    System.out.println();
                }
                System.out.println();
                ResursPlanet ushqimi = graf.gjejResurs(1, "USHQIM");
                if (ushqimi != null) {
                    System.out.println("Ushqimi ne planetin 1: stok=" + ushqimi.stoku()
                            + ", prodhim/dite=" + ushqimi.prodhimiDitor()
                            + ", konsum/dite=" + ushqimi.konsumiDitor());
                }
                System.out.println("Koha e leximit/ndertimit: " + kohaMs + " ms");
                System.out.println("STATUS: OK. Nuk eshte ekzekutuar ende Dijkstra.");
            } catch (IOException | IllegalArgumentException gabimi) {
                System.err.println("STATUS: GABIM - " + gabimi.getMessage());
                System.exit(1);
            }
        }
    }

    /**
     * nuk ndryshon Main.java ose Faza1Main.java.
     * Perdorimi: java -cp out Main rruge [nga] [te] [EMERGJENCE|FURNIZIM|NORMAL] [dosjaCSV]
     */
    private static final class DemoRruge {
        static void ekzekuto(String[] args) {
            try {
                if (args.length > 4) {
                    throw new IllegalArgumentException("Shume argumente. Perdor: Main rruge [nga] [te] [profili] [dosjaCSV]");
                }
                int nga = args.length >= 1 ? Integer.parseInt(args[0]) : 1;
                int te = args.length >= 2 ? Integer.parseInt(args[1]) : 5;
                KostoRruges.Profili profili = args.length >= 3
                        ? KostoRruges.Profili.valueOf(args[2].toUpperCase(Locale.ROOT))
                        : KostoRruges.Profili.FURNIZIM;
                Path dosja = args.length >= 4 ? Path.of(args[3]) : Path.of("data", "test5");

                Graf graf = LexuesCSV.lexoGraf(dosja);
                long fillimi = System.nanoTime();
                RezultatRruge rruga = Dijkstra.gjejRrugen(graf, nga, te, profili);
                long nanosekonda = System.nanoTime() - fillimi;

                System.out.println("=== CHRONOS NEXUS - FAZA 2: DIJKSTRA ===");
                System.out.println("Nga planeti " + nga + " te planeti " + te);
                System.out.println("Profili: " + profili);
                System.out.println("Nyje eksploruara: " + rruga.nyjeEksploruara());
                System.out.printf(Locale.US, "Koha e kerkimit: %.3f ms%n", nanosekonda / 1_000_000.0);
                if (rruga.uGjet()) {
                    String planetet = rruga.planetet().stream()
                            .map(String::valueOf).collect(Collectors.joining(" -> "));
                    System.out.println("Rruga: " + planetet);
                    System.out.println("ID-te e rrugeve: " + rruga.idRrugeve());
                    System.out.printf(Locale.US, "Kosto: %.4f%n", rruga.kosto());
                    System.out.printf(Locale.US, "Distanca: %.2f | Kohe: %.2f | Karburant: %.2f%n",
                            rruga.distanca(), rruga.koha(), rruga.karburanti());
                    System.out.printf(Locale.US, "Besueshmeri e rruges (supozim pavaresie): %.4f%n",
                            rruga.besueshmeria());
                } else {
                    System.out.println("Rruga: NUK EKZISTON");
                }

                Path raporti = Path.of("rezultate", "faza2_rruge.csv");
                Files.createDirectories(raporti.getParent());
                String rrugaCSV = rruga.planetet().stream()
                        .map(String::valueOf).collect(Collectors.joining("->"));
                String idCSV = rruga.idRrugeve().stream()
                        .map(String::valueOf).collect(Collectors.joining(";"));
                String kryetitull = "nga,te,profili,uGjet,planetet,idRrugeve,kosto,distanca,koha,karburanti,besueshmeria,nyjeEksploruara,kohaMs\n";
                String rreshti = String.format(Locale.US,
                        "%d,%d,%s,%s,%s,%s,%.6f,%.6f,%.6f,%.6f,%.6f,%d,%.3f%n",
                        nga, te, profili, rruga.uGjet(), rrugaCSV, idCSV,
                        rruga.kosto(), rruga.distanca(), rruga.koha(), rruga.karburanti(),
                        rruga.besueshmeria(), rruga.nyjeEksploruara(), nanosekonda / 1_000_000.0);
                Files.writeString(raporti, kryetitull + rreshti, StandardCharsets.UTF_8);
                System.out.println("Rezultati u ruajt ne: " + raporti);
            } catch (IOException | IllegalArgumentException gabimi) {
                System.err.println("GABIM: " + gabimi.getMessage());
                System.err.println("Perdorimi: java -cp out Main rruge 1 5 FURNIZIM data\\test5");
                System.exit(1);
            }
        }
    }

    // Demonstrime te organizuara sipas funksionalitetit.

    /** Hyrje e vecante per Fazën 3; nuk zevendeson Main.java. */
    private static final class DemoInfrastrukture {
        static void ekzekuto(String[] args) {
            try {
                if (args.length > 3) {
                    throw new IllegalArgumentException("Perdor: Main infrastrukture [buxheti] [infrastruktura.csv] [planetet.csv]");
                }
                int buxheti = args.length >= 1 ? Integer.parseInt(args[0]) : 100;
                Path skedari = args.length >= 2 ? Path.of(args[1])
                        : Path.of("data", "test5", "infrastruktura.csv");
                Path planetet = args.length >= 3 ? Path.of(args[2])
                        : Path.of("data", "test5", "planetet.csv");
                List<Infrastrukture> projektet = LexuesCSV.lexoInfrastrukture(skedari, planetet);

                long t0 = System.nanoTime();
                RezultatKnapsack dp = Knapsack.dp(projektet, buxheti);
                long dpNs = System.nanoTime() - t0;
                t0 = System.nanoTime();
                RezultatKnapsack greedy = Knapsack.greedy(projektet, buxheti);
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
                System.err.println("Perdorimi: java -cp out Main infrastrukture 100 data\\test5\\infrastruktura.csv data\\test5\\planetet.csv");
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
    private static final class DemoResurse {
        static void ekzekuto(String[] args) {
            try {
                if (args.length > 3) {
                    throw new IllegalArgumentException("Perdor: Main resurse [horizontDite] [diteRezerve] [dosjaCSV]");
                }
                int horizont = args.length >= 1 ? Integer.parseInt(args[0]) : 7;
                int rezerve = args.length >= 2 ? Integer.parseInt(args[1]) : 2;
                Path dosja = args.length >= 3 ? Path.of(args[2]) : Path.of("data", "test5");
                Graf graf = LexuesCSV.lexoGraf(dosja);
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
                System.err.println("Perdorimi: java -cp out Main resurse 7 2 data\\test5");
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
    private static final class DemoMisione {
        static void ekzekuto(String[] args) {
            try {
                if (args.length > 3) {
                    throw new IllegalArgumentException("Perdor: Main misione [horizontDite] [diteRezerve] [dosjaCSV]");
                }
                int horizont = args.length > 0 ? Integer.parseInt(args[0]) : 7;
                int rezerve = args.length > 1 ? Integer.parseInt(args[1]) : 2;
                Path dosja = args.length > 2 ? Path.of(args[2]) : Path.of("data", "test5");
                Graf graf = LexuesCSV.lexoGraf(dosja);
                List<Anije> anijet = LexuesCSV.lexoAnije(dosja.resolve("anijet.csv"), graf);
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
                System.err.println("Perdorimi: java -cp out Main misione 7 2 data\\test5");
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
    private static final class DemoNdertime {
        static void ekzekuto(String[] args) throws IOException {
            if (args.length > 2)
                throw new IllegalArgumentException("Perdor: Main ndertime [buxheti] [dosjaCSV]");
            int buxheti = args.length == 0 ? 100 : Integer.parseInt(args[0]);
            Path dosja = args.length < 2 ? Path.of("data", "test5") : Path.of(args[1]);
            Graf graf = LexuesCSV.lexoGraf(dosja);
            var projekte = LexuesCSV.lexoInfrastrukture(dosja.resolve("infrastruktura.csv"),
                    dosja.resolve("planetet.csv"));
            RezultatKnapsack zgjedhja = Knapsack.dp(projekte, buxheti);
            RiplanifikimSelektiv kontrollues = new RiplanifikimSelektiv(graf,
                    LexuesCSV.lexoAnije(dosja.resolve("anijet.csv"), graf), 7, 2);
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

    // Demonstrime te organizuara sipas funksionalitetit.

    /** Demonstrim: ngjarjet, cache-i selektiv dhe verifikimi kunder Dijkstra te plote. */
    private static final class DemoRiplanifikim {
        static void ekzekuto(String[] args) {
            try {
                if (args.length > 3)
                    throw new IllegalArgumentException("Perdor: Main riplanifikim [horizontDite] [diteRezerve] [dosjaCSV]");
                int horizont = args.length > 0 ? Integer.parseInt(args[0]) : 7;
                int rezerve = args.length > 1 ? Integer.parseInt(args[1]) : 2;
                Path dosja = args.length > 2 ? Path.of(args[2]) : Path.of("data", "test5");
                Graf graf = LexuesCSV.lexoGraf(dosja);
                List<Anije> anijet = LexuesCSV.lexoAnije(dosja.resolve("anijet.csv"), graf);
                RiplanifikimSelektiv kontrollues = new RiplanifikimSelektiv(graf, anijet, horizont, rezerve);
                Set<CacheRrugesh.Celes> kerkesat = new LinkedHashSet<>();
                for (PlanTransferimi p : kontrollues.shperndarja().planet())
                    kerkesat.add(new CacheRrugesh.Celes(p.nga(), p.te(), KostoRruges.Profili.FURNIZIM));
                if (graf.gjejPlanet(1) != null && graf.gjejPlanet(5) != null) {
                    kerkesat.add(new CacheRrugesh.Celes(1, 5, KostoRruges.Profili.FURNIZIM));
                    kerkesat.add(new CacheRrugesh.Celes(5, 1, KostoRruges.Profili.NORMAL));
                    kerkesat.add(new CacheRrugesh.Celes(4, 1, KostoRruges.Profili.EMERGJENCE));
                }
                if (kerkesat.isEmpty()) throw new IllegalArgumentException("Mungojne kerkesat e rrugeve per demonstrim");
                for (var c : kerkesat) kontrollues.kerkoRrugen(c.nga(), c.te(), c.profili());
                System.out.println("=== CHRONOS NEXUS - FAZA 6: NGJARJET DHE RI-PLANIFIKIMI ===");
                System.out.println("Kerkesa rrugeve te ruajtura: " + kerkesat.size());
                System.out.println("Fillimisht: " + kontrollues.shperndarja().sasiaPlanifikuar()
                        + " njesi ne Fazen 4; " + kontrollues.misionet().sasiaCaktuar()
                        + " njesi me anije te caktuar ne Fazen 5.");

                List<NgjarjeGalaktike> ngjarjet = List.of(
                        NgjarjeGalaktike.blloko(5),
                        NgjarjeGalaktike.hap(4),
                        NgjarjeGalaktike.prishAnije(1),
                        NgjarjeGalaktike.ndryshoProdhim(2, "ENERGJI", 40));
                StringBuilder csv = new StringBuilder("ngjarja,invalidimGlobal,cacheInvaliduar,kerkimeSelektiveDijkstra,kerkimePlotaDijkstra,nyjeSelektive,nyjePlota,koheSelektiveNs,kohePloteNs,resurseRillogaritur,misioneRillogaritur,misioneNdryshuara,sasiaPlanPara,sasiaPlanPas,sasiaCaktuarPara,sasiaCaktuarPas\n");
                for (NgjarjeGalaktike ngjarja : ngjarjet) {
                    RiplanifikimSelektiv.Raport r = kontrollues.perpuno(ngjarja);
                    CacheRrugesh.Statistika para = kontrollues.statistikaCache();
                    long fillim = System.nanoTime();
                    List<RezultatRruge> selektive = new ArrayList<>();
                    for (var c : kerkesat)
                        selektive.add(kontrollues.kerkoRrugen(c.nga(), c.te(), c.profili()));
                    long koheSelektive = System.nanoTime() - fillim;
                    CacheRrugesh.Statistika pas = kontrollues.statistikaCache();
                    Graf pasNgjarjes = kontrollues.gjendjaGrafit();
                    long fillimPlote = System.nanoTime();
                    long nyjePlota = 0;
                    int i = 0;
                    for (var c : kerkesat) {
                        RezultatRruge iPlote = Dijkstra.gjejRrugen(
                                pasNgjarjes, c.nga(), c.te(), c.profili());
                        nyjePlota += iPlote.nyjeEksploruara();
                        RezultatRruge iCache = selektive.get(i++);
                        if (iPlote.uGjet() != iCache.uGjet()
                                || !iPlote.planetet().equals(iCache.planetet())
                                || !iPlote.idRrugeve().equals(iCache.idRrugeve())
                                || Double.compare(iPlote.kosto(), iCache.kosto()) != 0
                                || Double.compare(iPlote.koha(), iCache.koha()) != 0)
                            throw new IllegalStateException("Rruga ne cache ndryshon nga Dijkstra i plote");
                    }
                    long kohePlote = System.nanoTime() - fillimPlote;
                    long selektiveDijkstra = pas.misses() - para.misses();
                    long nyjeSelektive = pas.nyjeEksploruara() - para.nyjeEksploruara();
                    System.out.printf(Locale.US,
                            "%s | cache: %s / %d invaliduar | Dijkstra: %d selektiv vs %d plote | nyje: %d vs %d | resurse: %s | misione: %s | ndryshuar %s | sasia caktuar %d -> %d%n",
                            r.ngjarja(), r.cacheInvaliduar() == 0 ? "PA INVALIDIM"
                                    : (r.invalidimGlobal() ? "GLOBAL" : "SELEKTIV"),
                            r.cacheInvaliduar(), selektiveDijkstra, kerkesat.size(),
                            nyjeSelektive, nyjePlota, r.resurseRillogaritur(),
                            r.misioneRillogaritur(), r.misioneNdryshuara(),
                            r.sasiaCaktuarPara(), r.sasiaCaktuarPas());
                    csv.append(String.format(Locale.US,
                            "%s,%s,%d,%d,%d,%d,%d,%d,%d,%s,%s,\"%s\",%d,%d,%d,%d%n",
                            r.ngjarja(), r.invalidimGlobal(), r.cacheInvaliduar(),
                            selektiveDijkstra, kerkesat.size(), nyjeSelektive, nyjePlota,
                            koheSelektive, kohePlote, r.resurseRillogaritur(),
                            r.misioneRillogaritur(), r.misioneNdryshuara(),
                            r.sasiaPara(), r.sasiaPas(), r.sasiaCaktuarPara(), r.sasiaCaktuarPas()));
                }
                Files.createDirectories(Path.of("rezultate"));
                Files.writeString(Path.of("rezultate", "faza6_ngjarje.csv"),
                        csv.toString(), StandardCharsets.UTF_8);
                System.out.println("Raporti u ruajt ne rezultate/faza6_ngjarje.csv. Kohet jane matje demonstrimi, jo benchmark perfundimtar.");
                System.out.println("Caktimet jane vetem ORARE TE PROPOZUARA, jo dergesa te kryera.");
            } catch (Exception gabimi) {
                System.err.println("GABIM: " + gabimi.getMessage());
                System.exit(1);
            }
        }
    }

    /** Demonstrim i rrjedhes kohore te ngjarjeve; nuk ekzekuton fizikisht misionet. */
    private static final class DemoNgjarje {
        private DemoNgjarje() { }
        static void ekzekuto(String[] args) {
            try {
                if (args.length > 3) throw new IllegalArgumentException("Shume argumente");
                Path dosja = args.length > 0 ? Path.of(args[0]) : Path.of("data", "test5");
                Path csv = args.length > 1 ? Path.of(args[1]) : dosja.resolve("ngjarjet.csv");
                int horizont = args.length > 2 ? Integer.parseInt(args[2]) : 7;
                var graf = LexuesCSV.lexoGraf(dosja);
                var anijet = LexuesCSV.lexoAnije(dosja.resolve("anijet.csv"), graf);
                Path csvMisione = dosja.resolve("kerkesat_misioneve.csv");
                List<KerkeseMisioni> kerkesat = Files.exists(csvMisione)
                        ? LexuesCSV.lexoKerkesaMisioni(csvMisione, graf) : List.of();
                var kontrollues = new RiplanifikimSelektiv(graf, anijet, horizont, 2, kerkesat);
                var ngjarjet = LexuesCSV.lexoNgjarje(csv, graf);
                var hapat = ProcesuesNgjarjeshKohore.perpuno(kontrollues, ngjarjet);
                System.out.println("Ngjarje te perpunuara: " + hapat.size());
                for (var h : hapat)
                    System.out.printf(Locale.US, "ora=%.2f tipi=%s resurse=%s misione=%s invalidime=%d sasiaCaktuar=%d%n",
                            h.ora(), h.tipi(), h.resurseRillogaritur(), h.misioneRillogaritur(),
                            h.cacheInvaliduar(), h.sasiaCaktuarPas());
                System.out.println("KUFIZIM: Ora rendit ngjarjet; misionet mbeten plane, jo dergesa te kryera.");
            } catch (Exception e) {
                System.err.println("GABIM FAZA 8: " + e.getMessage());
                System.exit(1);
            }
        }
    }

    /** Demonstrim i kolonive, stacioneve dhe ndryshimit te popullsise. */
    private static final class DemoVendndodhje {
        private DemoVendndodhje() { }
        static void ekzekuto(String[] args) throws Exception {
            Path dosja = args.length > 0 ? Path.of(args[0]) : Path.of("data", "test5");
            var graf = LexuesCSV.lexoGraf(dosja);
            var anijet = LexuesCSV.lexoAnije(dosja.resolve("anijet.csv"), graf);
            var kontrollues = new RiplanifikimSelektiv(graf, anijet, 7, 2);
            var menaxhues = new MenaxhimVendndodhjesh(kontrollues);
            long vjeter = kontrollues.gjendjaGrafit().gjejPlanet(1).popullsia();
            menaxhues.ndryshoPopullsi(1, Math.addExact(vjeter, 100));
            menaxhues.shtoVendndodhje(new Planet(1001, 100, 100, 200, 2, 2, 4),
                    MenaxhimVendndodhjesh.Lloji.KOLONI,
                    List.of(new ResursPlanet(1001, "USHQIM", 2, 1, 40, 200)), List.of());
            menaxhues.shtoVendndodhje(new Planet(1002, 101, 101, 0, 2, 2, 3),
                    MenaxhimVendndodhjesh.Lloji.STACION, List.of(), List.of());
            System.out.println("Popullsia e planetit 1: " + kontrollues.gjendjaGrafit().gjejPlanet(1).popullsia());
            System.out.println("Nyje gjithsej: " + kontrollues.gjendjaGrafit().numriPlanetave());
            System.out.println("1001=" + menaxhues.lloji(1001) + " 1002=" + menaxhues.lloji(1002));
            System.out.println("KUFIZIM: Ky demonstrim eshte ne memorie; stacioni nuk ka popullsi civile. Per ngjarje CSV perdorni Main ngjarje ose Main simulim.");
        }
    }
}
