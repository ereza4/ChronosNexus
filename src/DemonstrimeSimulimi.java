import algoritme.Knapsack;
import algoritme.PasiguriMisioneve;
import algoritme.SimulimEkzekutimi;
import algoritme.VleresimCivilizimi;
import graf.LexuesCSV;
import java.nio.file.Path;
import java.util.Locale;

/** Demonstrime te aksesueshme permes Main, pa pika hyrjeje te vecanta. */
final class DemonstrimeSimulimi {
    private DemonstrimeSimulimi() {}

    static void ekzekuto(String menyra, String[] args) throws Exception {
        switch (menyra) {
            case "ekzekutim" -> DemoEkzekutim.ekzekuto(args);
            case "pasiguri" -> DemoPasiguri.ekzekuto(args);
            case "simulim" -> DemoKronologji.ekzekuto(args);
            default -> throw new IllegalArgumentException("Menyre e panjohur: " + menyra);
        }
    }

    // Demonstrime te organizuara sipas funksionalitetit.

    /** Demonstrim i ekzekutimit determinist, pa modifikuar gjendjen origjinale. */
    private static final class DemoEkzekutim {
        private DemoEkzekutim() { }
        static void ekzekuto(String[] args) {
            try {
                if (args.length > 2) throw new IllegalArgumentException("Argumente te teperta");
                Path dosja = args.length > 0 ? Path.of(args[0]) : Path.of("data", "test5");
                double deri = args.length > 1 ? Double.parseDouble(args[1]) : 168;
                var teDhenat = PergatitjeDemonstrimi.lexoDhePlanifiko(dosja);
                var graf = teDhenat.graf();
                var anijet = teDhenat.anijet();
                var plani = teDhenat.plani();
                var r = SimulimEkzekutimi.ekzekuto(graf, anijet, plani, deri);
                System.out.printf(Locale.US, "CAKTUAR_NE_PLAN=%d SHTYRE=%d PERFUNDUAR=%d DESHTUAR=%d NE_UDHETIM=%d CAKTUAR_PA_NISUR=%d%n",
                        plani.caktimet().size(), r.numero("SHTYRE"), r.numero("PERFUNDUAR"),
                        r.numero("DESHTUAR"), r.numero("NE_UDHETIM"), r.numero("CAKTUAR"));
                System.out.printf(Locale.US, "Dorezuar=%d Humbur=%d Karburant=%.2f Kosto=%.2f DeriOra=%.2f%n",
                        r.njesiDorezuara(), r.njesiHumbura(), r.karburantPerdorur(),
                        r.kostoOperative(), deri);
                System.out.println("KUFIZIM: Simulim determinist i nje plani statik; pa ngjarje ne mes te udhetimit dhe pa prodhim/konsum gjate kohes.");
            } catch (Exception e) {
                System.err.println("GABIM FAZA 9: " + e.getMessage());
                System.exit(1);
            }
        }
    }

    /** Demonstrim i pasigurise ne nje plan statik, me seed te riprodhueshem. */
    private static final class DemoPasiguri {
        private DemoPasiguri() { }
        static void ekzekuto(String[] args) {
            try {
                if (args.length > 4) throw new IllegalArgumentException("Argumente te teperta");
                Path dosja = args.length > 0 ? Path.of(args[0]) : Path.of("data/test5");
                double deri = args.length > 1 ? Double.parseDouble(args[1]) : 168;
                long seed = args.length > 2 ? Long.parseLong(args[2]) : 2026;
                double vonesa = args.length > 3 ? Double.parseDouble(args[3]) : 4;
                var teDhenat = PergatitjeDemonstrimi.lexoDhePlanifiko(dosja);
                var graf = teDhenat.graf();
                var anijet = teDhenat.anijet();
                var plani = teDhenat.plani();
                var ndikimet = PasiguriMisioneve.gjenero(plani.caktimet(), seed, vonesa);
                var r = SimulimEkzekutimi.ekzekuto(graf, anijet, plani, deri, ndikimet);
                System.out.printf(Locale.US,
                        "Seed=%d VonesaMaks=%.2f Skenare=%d PERFUNDUAR=%d DESHTUAR=%d SHTYRE=%d NE_UDHETIM=%d%n",
                        seed, vonesa, ndikimet.size(), r.numero("PERFUNDUAR"),
                        r.numero("DESHTUAR"), r.numero("SHTYRE"), r.numero("NE_UDHETIM"));
                System.out.printf(Locale.US, "Dorezuar=%d Humbur=%d Karburant=%.2f Kosto=%.2f%n",
                        r.njesiDorezuara(), r.njesiHumbura(), r.karburantPerdorur(), r.kostoOperative());
                System.out.println("KUFIZIM: Plan statik; vonesa uniforme [0,max], deshtim Bernoulli sipas besueshmerise; pa ngjarje dinamike gjate udhetimit.");
            } catch (Exception e) {
                System.err.println("GABIM FAZA 10: " + e.getMessage());
                System.exit(1);
            }
        }
    }

    /** Demonstrim i nje rrjedhe kohore me stok, ngjarje dhe ndertime. */
    private static final class DemoKronologji {
        private DemoKronologji() { }

        static void ekzekuto(String[] args) {
            long fillimTotal = System.nanoTime();
            try (var monitor = new MatjeShkallezueshmerie.Monitor(10)) {
                Path eksport = null;
                if (args.length >= 2 && args[args.length-2].equals("--csv")) {
                    eksport = Path.of(args[args.length-1]);
                    args = java.util.Arrays.copyOf(args, args.length-2);
                }
                algoritme.MetaOptimizues meta = null;
                if (args.length >= 2 && args[args.length-2].equals("--auto")) {
                    meta = new algoritme.MetaOptimizues(Long.parseLong(args[args.length-1]));
                    args = java.util.Arrays.copyOf(args, args.length-2);
                }
                algoritme.ModelCivilizimi.Konfigurim civilizim = null;
                if (args.length >= 2 && args[args.length-2].equals("--civilizim")) {
                    civilizim = new algoritme.ModelCivilizimi.Konfigurim(Double.parseDouble(args[args.length-1]));
                    args = java.util.Arrays.copyOf(args, args.length-2);
                }
                boolean probabilistik = args.length == 6 || args.length == 7;
                if (args.length > 7 || (args.length == 4 && !args[3].equals("ripozicionim"))
                        || args.length == 5 || (probabilistik && (!args[3].equals("pasiguri")
                        || (args.length == 7 && !args[6].equals("ripozicionim")))))
                    throw new IllegalArgumentException("Perdor: Main simulim [dosjaCSV] [ore] [buxheti] [ripozicionim | pasiguri seed vonesaMaksOre [ripozicionim]]");
                boolean ripoziciono = args.length == 4 || args.length == 7;
                Path dosja = args.length > 0 ? Path.of(args[0]) : Path.of("data", "test5");
                double ore = args.length > 1 ? Double.parseDouble(args[1]) : 336;
                int buxheti = args.length > 2 ? Integer.parseInt(args[2]) : 100;
                graf.Graf grafi = LexuesCSV.lexoGraf(dosja);
                var anijet = LexuesCSV.lexoAnije(dosja.resolve("anijet.csv"), grafi);
                var projektet = LexuesCSV.lexoInfrastrukture(
                        dosja.resolve("infrastruktura.csv"), dosja.resolve("planetet.csv"));
                var investimet = meta == null ? Knapsack.dp(projektet, buxheti) : meta.investo(projektet, buxheti);
                Path csv = dosja.resolve("ngjarjet.csv");
                var ngjarjet = java.nio.file.Files.exists(csv)
                        ? LexuesCSV.lexoNgjarje(csv, grafi)
                        : java.util.List.<model.NgjarjeKohore>of();
                Path kerkesatCsv = dosja.resolve("kerkesat_misioneve.csv");
                var kerkesat = java.nio.file.Files.exists(kerkesatCsv)
                        ? LexuesCSV.lexoKerkesaMisioni(kerkesatCsv, grafi)
                        : java.util.List.<model.KerkeseMisioni>of();
                long fillimi = System.nanoTime();
                var rezultat = meta != null ? SimulimEkzekutimi.ekzekutoAdaptiv(grafi, anijet, 7, 2, investimet, kerkesat, ngjarjet, ore, ripoziciono,
                        probabilistik ? new SimulimEkzekutimi.PasiguriKronologjike(Long.parseLong(args[4]), Double.parseDouble(args[5])) : null, civilizim, meta)
                        : civilizim != null ? SimulimEkzekutimi.ekzekutoCivilizim(grafi, anijet, 7, 2, investimet, kerkesat, ngjarjet, ore, ripoziciono,
                        probabilistik ? new SimulimEkzekutimi.PasiguriKronologjike(Long.parseLong(args[4]), Double.parseDouble(args[5])) : null, civilizim)
                        : probabilistik ? SimulimEkzekutimi.ekzekutoProbabilistik(grafi, anijet,
                        7, 2, investimet, kerkesat, ngjarjet, ore, ripoziciono,
                        new SimulimEkzekutimi.PasiguriKronologjike(Long.parseLong(args[4]), Double.parseDouble(args[5])))
                        : SimulimEkzekutimi.ekzekutoIntegruar(grafi, anijet,
                        7, 2, investimet, kerkesat, ngjarjet, ore, 0, ripoziciono);
                long kohaNs = System.nanoTime() - fillimi;
                if (meta != null) System.out.println("MetaOptimizim=" + meta.vendimet());
                var ek = rezultat.ekzekutimi();
                System.out.printf(Locale.US,
                        "=== SIMULIMI KRONOLOGJIK ===%n" +
                        "DeriOra=%.2f Ngjarje=%d Ndertime=%d Riplanifikime=%d%n" +
                        "Perfunduara=%d Deshtuara=%d NeUdhetim=%d Caktuar=%d ShtyreNePlan=%d%n" +
                        "Dorezuar=%d HumburNeTransport=%d MungesaReale=%d Mbetje=%d%n" +
                        "Karburant=%.2f Kosto=%.2f%n",
                        ore, rezultat.ngjarjeTePerpunuara(), rezultat.ndertimeTePerfunduara(),
                        rezultat.riplanifikime(), ek.numero("PERFUNDUAR"), ek.numero("DESHTUAR"),
                        ek.numero("NE_UDHETIM") + ek.numero("NE_RIPOZICIONIM"), ek.numero("CAKTUAR"),
                        rezultat.misioneTeShtyraNePlan(), ek.njesiDorezuara(),
                        ek.njesiHumbura(), rezultat.mungesaReale(),
                        rezultat.humbjeNgaKapaciteti(), ek.karburantPerdorur(), ek.kostoOperative());
                var vleresimi = VleresimCivilizimi.llogaritFaktik(projektet, investimet, rezultat);
                System.out.printf(Locale.US,
                        "CivilizationScoreFaktik=%.2f MbulimPopullsie=%.4f SiguriResursesh=%.4f "
                        + "Infrastrukture=%.4f RealizimMisionesh=%.4f%n",
                        vleresimi.civilizationScore(), vleresimi.mbulimiIPopullsise(),
                        vleresimi.siguriaEResurseve(), vleresimi.infrastrukturaERealizuar(),
                        vleresimi.realizimiIMisioneve());
                var st = rezultat.statistika();
                System.out.printf(Locale.US, "Statistika: koheNs=%d RiplanifikimNs=%d DijkstraResurse=%d NyjeResurse=%d Kandidate=%d Arritshem=%d Reduktim=%.2f%%%n",
                        kohaNs, st.riplanifikimNs(), st.kerkimeDijkstraResurse(), st.nyjeDijkstraResurse(), st.kandidateResurse(), st.furnizuesTeArritshem(), st.reduktimKandidate());
                var sa = st.statistikaAnijesh();
                System.out.printf(Locale.US, "KerkimAnijesh: Planifikime=%d Potencial=%d Vizita=%d Pranuar=%d Refuzuar=%d Shmangur=%d Reduktim=%.2f%%%n",
                        st.planifikimeAnijesh(), sa.potencial(), sa.vizita(), sa.pranuar(), sa.refuzuar(), sa.shmangur(), sa.reduktimPct());
                System.out.printf(Locale.US, "KnapsackDP: Gjendje=%d Qeliza=%d BytePayload=%d%n",
                        investimet.gjendjeDP(), investimet.qelizaDP(), investimet.byteDP());
                System.out.printf(Locale.US, "Ripozicionime: nisur=%d sukses=%d deshtim=%d aktive=%d DistancaBoshPerf=%.2f DistancaNgarkuarPerf=%.2f%n",
                        st.nisjeBosh(), st.suksesBosh(), st.deshtimBosh(), st.boshAktive(), st.distanceBoshPerf(), st.distanceNgarkuarPerf());
                System.out.printf(Locale.US, "NisjeNgarkuar=%d DeshtimeProbNgarkuar=%d UdhetimeMeVonese=%d VonesaCaktuarOre=%.6f%n",
                        st.nisjeNgarkuar(), st.deshtimProbabilistikNgarkuar(), st.udhetimeMeVonese(), st.vonesaCaktuarOre());
                var zgjeruar = civilizim == null ? null : VleresimCivilizimi.llogaritZgjeruar(projektet, investimet, rezultat);
                if (zgjeruar != null) {
                    var d = rezultat.demografia();
                    System.out.printf(Locale.US, "Civilizim: PopullsiaFillestare=%d PopullsiaFinale=%d Humbje=%d Mbijetesa=%.6f Dite=%d PlaneteMeResurseKritike=%d%n",
                            d.fillestare(), d.perfundimtare(), d.humbje(), d.mbijetesa(), d.dite(), d.planeteMeResurseKritike());
                    System.out.printf(Locale.US, "PopullsiNgaNgjarjet: Hyrje=%d Dalje=%d%n", d.hyrjePopullsie(), d.daljePopullsie());
                    System.out.printf(Locale.US, "CivilizationScoreZgjeruar=%.6f MbijetesaNeScore=%.6f ShkencaProxy=%.6f ZhvillimiStrategjikProxy=%.6f%n",
                            zgjeruar.civilizationScore(), zgjeruar.mbijetesa(), zgjeruar.progresiShkencorProxy(), zgjeruar.zhvillimiStrategjikProxy());
                }
                monitor.mbyll();
                long koheTotaleNs = System.nanoTime() - fillimTotal;
                double heapPikMiB = monitor.piku()/1048576.0;
                var sr = st.statistikaRrugesh();
                double riplanMes = rezultat.riplanifikime() == 0 ? 0 : (double) st.riplanifikimNs()/rezultat.riplanifikime();
                long kandidateTotal = Math.addExact(st.kandidateResurse(), sa.vizita());
                long mbetjeTotal = Math.addExact(ek.njesiHumbura(), rezultat.humbjeNgaKapaciteti());
                long operacioneRiplan = rezultat.riplanifikime() + st.perditesimeShtese();
                double riplanMesGjithsej = operacioneRiplan == 0 ? 0 : (double) st.koheRiplanifikimiGjithsejNs()/operacioneRiplan;
                System.out.printf(Locale.US, "DistancaTotalVleresuar=%.6f DistancaBoshVleresuar=%.6f DistancaNgarkuarVleresuar=%.6f%n",
                        st.distanceTotalVleresuar(), st.distanceBoshVleresuar(), st.distanceNgarkuarVleresuar());
                System.out.printf(Locale.US, "RiskTotalParashikuar=%.6f RiskMesatarParashikuar=%.6f RrezikSkajeshNisur=%.6f DeshtimeFaktikePct=%.6f%n",
                        st.riskTotalParashikuar(), st.riskMesatarParashikuar(), st.rrezikSkajeshNisur(), 100*vleresimi.perqindjaEDeshtimeve());
                System.out.printf(Locale.US, "DijkstraTotal=%d NyjeTotal=%d DijkstraJashtme=%d NyjeJashtme=%d CacheHitJashtme=%d DijkstraBosh=%d NyjeBosh=%d CacheHitBosh=%d%n",
                        st.kerkimeDijkstraTotal(), st.nyjeDijkstraTotal(), sr.kerkimeJashtme(), sr.nyjeJashtme(), sr.hitJashtme(), sr.kerkimeBosh(), sr.nyjeBosh(), sr.hitBosh());
                System.out.printf(Locale.US, "KandidateTotal=%d RiplanifikimMesatarNs=%.2f KoheTotaleNs=%d HeapPikMiB=%.6f%n",
                        kandidateTotal, riplanMes, koheTotaleNs, heapPikMiB);
                System.out.printf(Locale.US, "RiperdorimePemeResurse=%d MbetjeTotal=%d RiplanifikimGjithsejNs=%d OperacioneRiplanifikimi=%d RiplanifikimMesatarGjithsejNs=%.2f%n",
                        st.riperdorimePemeResurse(), mbetjeTotal, st.koheRiplanifikimiGjithsejNs(), operacioneRiplan, riplanMesGjithsej);
                System.out.println("KUFIZIM STATISTIKASH: Distanca e vleresuar supozon progres linear ne kohe; risku i nisjeve nuk eshte deshtim faktik; heap-i eshte i kampionuar, jo RSS.");
                if (eksport != null) {
                    String header = "varianti,seed,vonesaMaksOre,ore,koheNs,riplanifikime,riplanifikimNs,riplanifikimMesatarNs,kerkimeDijkstraResurse,nyjeDijkstraResurse,kandidateResurse,furnizuesTeArritshem,reduktimKandidatePct,nisjeBosh,suksesBosh,deshtimBosh,boshAktive,nisjeNgarkuar,deshtimProbNgarkuar,udhetimeMeVonese,vonesaCaktuarOre,distanceBoshPerf,distanceNgarkuarPerf,dorezuar,humbur,karburant,kosto,civilizationScore";
                    String row = String.join(",", java.util.stream.Stream.of(
                            (probabilistik ? "probabilistik" : "determinist") + (ripoziciono ? "_ripozicionim" : "") + (meta != null ? "_adaptiv" : ""),
                            probabilistik ? args[4] : "", probabilistik ? args[5] : "", ore, kohaNs,
                            rezultat.riplanifikime(), st.riplanifikimNs(), rezultat.riplanifikime() == 0 ? 0 : (double) st.riplanifikimNs()/rezultat.riplanifikime(),
                            st.kerkimeDijkstraResurse(), st.nyjeDijkstraResurse(), st.kandidateResurse(), st.furnizuesTeArritshem(),
                            st.reduktimKandidate(), st.nisjeBosh(), st.suksesBosh(), st.deshtimBosh(), st.boshAktive(), st.nisjeNgarkuar(),
                            st.deshtimProbabilistikNgarkuar(), st.udhetimeMeVonese(), st.vonesaCaktuarOre(), st.distanceBoshPerf(), st.distanceNgarkuarPerf(),
                            ek.njesiDorezuara(), ek.njesiHumbura(), ek.karburantPerdorur(), ek.kostoOperative(), vleresimi.civilizationScore())
                            .map(String::valueOf).toList());
                    if (zgjeruar != null) {
                        var d = rezultat.demografia();
                        header += ",humbjeMaksDitore,popullsiaFillestare,popullsiaFinale,humbjePopullsie,mbijetesa,diteDemografike,planeteMeResurseKritike,mbijetesaNeScore,shkencaProxy,zhvillimiStrategjikProxy,civilizationScoreZgjeruar";
                        row += "," + String.join(",", java.util.stream.Stream.of(civilizim.humbjeMaksDitore(), d.fillestare(), d.perfundimtare(), d.humbje(), d.mbijetesa(), d.dite(), d.planeteMeResurseKritike(), zgjeruar.mbijetesa(), zgjeruar.progresiShkencorProxy(), zgjeruar.zhvillimiStrategjikProxy(), zgjeruar.civilizationScore()).map(String::valueOf).toList());
                    }
                    header += ",planifikimeAnijesh,anijePotencial,anijeVizita,anijePranuar,anijeRefuzuar,anijeShmangur,reduktimAnijePct,gjendjeDP,qelizaDP,bytePayloadDP";
                    row += "," + String.join(",", java.util.stream.Stream.of(st.planifikimeAnijesh(),
                            sa.potencial(), sa.vizita(), sa.pranuar(), sa.refuzuar(), sa.shmangur(), sa.reduktimPct(),
                            investimet.gjendjeDP(), investimet.qelizaDP(), investimet.byteDP()).map(String::valueOf).toList());
                    if (zgjeruar != null) {
                        header += ",hyrjePopullsie,daljePopullsie";
                        row += "," + rezultat.demografia().hyrjePopullsie() + "," + rezultat.demografia().daljePopullsie();
                    }
                    header += ",distanceTotalVleresuar,distanceBoshVleresuar,distanceNgarkuarVleresuar,riskTotalParashikuar,riskMesatarParashikuar,rrezikSkajeshNisur,deshtimeFaktikePct,kerkimeDijkstraTotal,nyjeDijkstraTotal,kerkimeDijkstraJashtme,nyjeDijkstraJashtme,cacheHitJashtme,kerkimeDijkstraBosh,nyjeDijkstraBosh,cacheHitBosh,kandidateTotal,mungesaReale,mbetje,misionePerfunduara,misioneDeshtuara,ngjarjeTePerpunuara,koheTotaleNs,heapPikMiB,riperdorimePemeResurse,mbetjeTotal,kohePerditesimeshShteseNs,perditesimeShtese,koheRiplanifikimiGjithsejNs,operacioneRiplanifikimi,riplanifikimMesatarGjithsejNs,mbijetesaModel,civilizationScoreRaportuar";
                    row += "," + String.join(",", java.util.stream.Stream.of(st.distanceTotalVleresuar(), st.distanceBoshVleresuar(), st.distanceNgarkuarVleresuar(),
                            st.riskTotalParashikuar(), st.riskMesatarParashikuar(), st.rrezikSkajeshNisur(), 100*vleresimi.perqindjaEDeshtimeve(),
                            st.kerkimeDijkstraTotal(), st.nyjeDijkstraTotal(), sr.kerkimeJashtme(), sr.nyjeJashtme(), sr.hitJashtme(),
                            sr.kerkimeBosh(), sr.nyjeBosh(), sr.hitBosh(), kandidateTotal, rezultat.mungesaReale(), rezultat.humbjeNgaKapaciteti(),
                            ek.numero("PERFUNDUAR"), ek.numero("DESHTUAR"), rezultat.ngjarjeTePerpunuara(), koheTotaleNs, heapPikMiB, st.riperdorimePemeResurse(), mbetjeTotal,
                            st.kohePerditesimeshShteseNs(), st.perditesimeShtese(), st.koheRiplanifikimiGjithsejNs(), operacioneRiplan, riplanMesGjithsej,
                            zgjeruar == null ? "" : rezultat.demografia().mbijetesa(), zgjeruar == null ? vleresimi.civilizationScore() : zgjeruar.civilizationScore()).map(String::valueOf).toList());
                    if (meta != null) {
                        header += ",metaVendime";
                        row += ",\"" + meta.vendimet() + "\"";
                    }
                    java.nio.file.Files.writeString(eksport, header + "\n" + row + "\n", java.nio.file.StandardOpenOption.CREATE_NEW);
                }
                System.out.println((civilizim == null ? "KUFIZIM: Mbulimi i popullsise eshte proxy i deficitit neto, JO mbijetese e matur; shkenca/zgjerimi te pamatura; popullsia ndryshon vetem nga ngjarjet."
                        : "KUFIZIM: Model demografik hipotetik, humbje ditore dhe hyrje/dalje eksplicite; shkenca dhe zhvillimi strategjik jane proxy, jo zbulime ose kolonizim. MbulimPopullsie mbetet treguesi i vjeter.")
                        + (probabilistik ? " Pasiguri: seed=" + args[4] + ", vonesaMaksOre=" + args[5]
                        : " Pa pasiguri probabilistike."));
            } catch (Exception e) {
                System.err.println("GABIM: " + e.getMessage());
                System.exit(1);
            }
        }
    }
}
