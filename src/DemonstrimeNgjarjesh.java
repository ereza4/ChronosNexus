// Demonstrime te organizuara sipas funksionalitetit.
import algoritme.CacheRrugesh;
import algoritme.KostoRruges;
import algoritme.LexuesAnijesh;
import algoritme.LexuesKerkesashMisioni;
import algoritme.LexuesNgjarjeshKohore;
import algoritme.MenaxhimVendndodhjesh;
import algoritme.ProcesuesNgjarjeshKohore;
import algoritme.RiplanifikimSelektiv;
import graf.Dijkstra;
import graf.Graf;
import graf.LexuesIDhenave;
import graf.RezultatRruge;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import model.Anije;
import model.KerkeseMisioni;
import model.NgjarjeGalaktike;
import model.PlanTransferimi;
import model.Planet;
import model.ResursPlanet;
import model.Rruge;

/** Demonstrim: ngjarjet, cache-i selektiv dhe verifikimi kunder Dijkstra te plote. */
class DemoRiplanifikim {
    public static void main(String[] args) {
        try {
            if (args.length > 3)
                throw new IllegalArgumentException("Perdor: DemoRiplanifikim [horizontDite] [diteRezerve] [dosjaCSV]");
            int horizont = args.length > 0 ? Integer.parseInt(args[0]) : 7;
            int rezerve = args.length > 1 ? Integer.parseInt(args[1]) : 2;
            Path dosja = args.length > 2 ? Path.of(args[2]) : Path.of("data", "test5");
            Graf graf = LexuesIDhenave.lexo(dosja);
            List<Anije> anijet = LexuesAnijesh.lexo(dosja.resolve("anijet.csv"), graf);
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
final class DemoNgjarje {
    private DemoNgjarje() { }
    public static void main(String[] args) {
        try {
            if (args.length > 3) throw new IllegalArgumentException("Shume argumente");
            Path dosja = args.length > 0 ? Path.of(args[0]) : Path.of("data", "test5");
            Path csv = args.length > 1 ? Path.of(args[1]) : dosja.resolve("ngjarjet.csv");
            int horizont = args.length > 2 ? Integer.parseInt(args[2]) : 7;
            var graf = LexuesIDhenave.lexo(dosja);
            var anijet = LexuesAnijesh.lexo(dosja.resolve("anijet.csv"), graf);
            Path csvMisione = dosja.resolve("kerkesat_misioneve.csv");
            List<KerkeseMisioni> kerkesat = Files.exists(csvMisione)
                    ? LexuesKerkesashMisioni.lexo(csvMisione, graf) : List.of();
            var kontrollues = new RiplanifikimSelektiv(graf, anijet, horizont, 2, kerkesat);
            var ngjarjet = LexuesNgjarjeshKohore.lexo(csv, graf);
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
final class DemoVendndodhje {
    private DemoVendndodhje() { }
    public static void main(String[] args) throws Exception {
        Path dosja = args.length > 0 ? Path.of(args[0]) : Path.of("data", "test5");
        var graf = LexuesIDhenave.lexo(dosja);
        var anijet = LexuesAnijesh.lexo(dosja.resolve("anijet.csv"), graf);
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
        System.out.println("KUFIZIM: Shembull ne memorie; stacioni nuk ka popullsi dhe nuk ka ngjarje CSV te kesaj faze.");
    }
}
