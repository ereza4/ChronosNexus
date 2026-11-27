import algoritme.Knapsack;
import algoritme.KostoRruges;
import graf.LexuesCSV;
import algoritme.MenaxhimInfrastrukture;
import algoritme.RiplanifikimSelektiv;
import graf.Graf;
import model.Planet;
import model.ResursPlanet;
import algoritme.Knapsack.RezultatKnapsack;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;
import model.Infrastrukture;
import model.NgjarjeGalaktike;

/** Teste te thjeshta pa JUnit: ekzekutohen me java -cp out TestInfrastrukture. */
public class TestInfrastrukture {
    private static int teste = 0;
    private static final String HEADER = "id,planetId,emri,kosto,ndikimResurse,ndikimPopullsi,ndikimEnergji,vleraStrategjike,kohaNdertimit\n";

    public static void main(String[] args) throws IOException {
        List<Infrastrukture> p = LexuesCSV.lexoInfrastrukture(
                Path.of("data", "test5", "infrastruktura.csv"),
                Path.of("data", "test5", "planetet.csv"));
        kontrollo(p.size() == 6, "Leximi i 6 projekteve nga CSV");
        kontrollo(p.get(0).pike10() == 600 && p.get(1).pike10() == 460
                && p.get(2).pike10() == 800, "Formula e pikezimit te infrastruktures");
        RezultatKnapsack dp = Knapsack.dp(p, 100);
        RezultatKnapsack greedy = Knapsack.greedy(p, 100);
        kontrollo(dp.gjendjeDP() == 606 && dp.qelizaDP() == 707 && dp.byteDP() == 5656, "DP numeron gjendjet dhe payload e tabeles");
        kontrollo(greedy.gjendjeDP() == 0 && greedy.qelizaDP() == 0 && greedy.byteDP() == 0, "Greedy nuk alokon tabele DP");
        kontrollo(Knapsack.dp(List.of(), 0).gjendjeDP() == 0 && Knapsack.dp(List.of(), 0).qelizaDP() == 1, "DP bosh: vetem qeliza baze");
        kontrollo(dp.pike10() == 1480 && dp.kostoPerdorur() == 100,
                "DP: vlere optimale 148.0 me buxhet 100");
        kontrollo(ids(dp).equals(List.of(1, 3, 6)),
                "DP: rikonstruktimi i projekteve 1, 3, 6");
        kontrollo(greedy.pike10() == 1460 && greedy.kostoPerdorur() == 100,
                "Greedy: vlere 146.0 me buxhet 100");
        kontrollo(ids(greedy).equals(List.of(3, 2, 4)),
                "Greedy: renditja sipas raportit vlere/kosto");
        kontrollo(dp.pike10() > greedy.pike10(),
                "Shembull ku Greedy NUK eshte optimal");
        kontrollo(Knapsack.dp(p, 0).projektet().isEmpty()
                && Knapsack.greedy(p, 0).projektet().isEmpty(),
                "Buxheti zero");
        kontrollo(Knapsack.dp(p, 5).pike10() == 0,
                "Asnje projekt nuk futet brenda buxhetit 5");
        kontrollo(ids(Knapsack.dp(p, 20)).equals(List.of(4)),
                "Buxheti 20: zgjidhet vetem laboratori");
        kontrollo(Knapsack.dp(List.of(), 100).pike10() == 0
                && Knapsack.greedy(List.of(), 100).pike10() == 0,
                "Lista boshe e projekteve");
        kontrollo(Knapsack.dp(p, 100).projektet().size() == 3
                && new HashSet<>(ids(dp)).size() == dp.projektet().size(),
                "Cdo projekt zgjidhet maksimumi nje here");
        deshtoSiDuhet(() -> Knapsack.dp(p, -1),
                "Buxheti negativ refuzohet");
        deshtoSiDuhet(() -> Knapsack.greedy(p, -1),
                "Buxheti negativ refuzohet edhe nga Greedy");
        deshtoSiDuhet(() -> new Infrastrukture(10, 1, "Gabim", 0,
                10, 10, 10, 10, 2), "Kosto zero refuzohet");
        deshtoSiDuhet(() -> new Infrastrukture(10, 1, "Gabim", 20,
                101, 10, 10, 10, 2), "Ndikimi jashte [0,100] refuzohet");
        deshtoSiDuhet(() -> new Infrastrukture(10, 1, "Gabim", 20,
                10, 10, 10, 10, -1), "Koha negative e ndertimit refuzohet");
        deshtoSiDuhet(() -> lexoProvizor(HEADER
                + "1,99,Test,10,10,10,10,10,1\n"),
                "Referenca drejt nje planeti qe nuk ekziston refuzohet");
        deshtoSiDuhet(() -> lexoProvizor(HEADER
                + "1,1,A,10,10,10,10,10,1\n"
                + "1,2,B,10,10,10,10,10,1\n"),
                "ID e perseritur e projektit refuzohet");
        deshtoSiDuhet(() -> lexoProvizor("id,kosto\n1,10\n"),
                "Kryetitulli i gabuar refuzohet");
        deshtoSiDuhet(() -> lexoProvizor(HEADER
                + "1,1,A,10,10,10,10\n"),
                "Rreshti me kolona te mangeta refuzohet");

        // Verifikim ekzakt ndaj enumerimit te te gjitha kombinimeve (vetem dataset-e te vogla).
        Random rastesor = new Random(2026);
        boolean teGjithaSakta = true;
        for (int r = 0; r < 50; r++) {
            int n = 1 + rastesor.nextInt(9);
            int buxheti = rastesor.nextInt(55);
            List<Infrastrukture> raste = new ArrayList<>();
            for (int i = 0; i < n; i++) {
                raste.add(new Infrastrukture(i + 1, 1, "Projekti " + (i + 1),
                        1 + rastesor.nextInt(25), rastesor.nextInt(101),
                        rastesor.nextInt(101), rastesor.nextInt(101),
                        rastesor.nextInt(101), rastesor.nextInt(10)));
            }
            if (Knapsack.dp(raste, buxheti).pike10()
                    != bruteforce(raste, buxheti)) {
                teGjithaSakta = false;
                break;
            }
        }
        kontrollo(teGjithaSakta, "DP perputhet me brute force ne 50 raste te vogla (seed 2026)");
        testoNdertimet(p, dp);
        System.out.println("TE GJITHA TESTET E INFRASTRUKTURES KALUAN: " + teste + "/" + teste);
    }

    /** Teste per afatet, efektet ne prodhim, riplanifikimin dhe atomizimin. */
    private static void testoNdertimet(List<Infrastrukture> kandidat, RezultatKnapsack dp)
            throws IOException {
        Graf baza = LexuesCSV.lexoGraf(Path.of("data", "test5"));
        RiplanifikimSelektiv kontrollues = new RiplanifikimSelektiv(baza, List.of(), 7, 2);
        MenaxhimInfrastrukture m = new MenaxhimInfrastrukture(kontrollues);
        long stoku = baza.gjejResurs(1, "USHQIM").stoku();
        long popullsia = baza.gjejPlanet(1).popullsia();
        var parashikimiPara = kontrollues.shperndarja().parashikimet();
        m.fillo(dp, 0);
        kontrollo(m.ndertimet().size() == 3 && m.ndertimet().stream()
                .noneMatch(MenaxhimInfrastrukture.Ndertim::perfunduar),
                "Projektet e DP nisin, por nuk perfundojne menjehere");
        kontrollo(kontrollues.gjendjaGrafit().gjejResurs(2, "USHQIM").prodhimiDitor() == 50,
                "Nisja e investimit nuk ndryshon prodhimin");
        kontrollo(m.avancoDeriNe(71).isEmpty() && m.oraAktuale() == 71,
                "Para afatit asnje projekt nuk perfundon");
        kontrollo(m.avancoDeriNe(72).equals(List.of(6)),
                "Depoja perfundon pas 3 diteve (72 ore)");
        kontrollo(kontrollues.gjendjaGrafit().gjejResurs(2, "USHQIM").prodhimiDitor() == 55
                && kontrollues.gjendjaGrafit().gjejResurs(2, "ENERGJI").prodhimiDitor() == 144,
                "Ndikimi pas afatit ndryshon vetem ritmet ekzistuese te prodhimit");
        kontrollo(!kontrollues.shperndarja().parashikimet().equals(parashikimiPara),
                "Perfundimi nxit perllogaritjen e re te parashikimeve");
        kontrollo(m.avancoDeriNe(167).isEmpty()
                && kontrollues.gjendjaGrafit().gjejResurs(1, "USHQIM").prodhimiDitor() == 120,
                "Ferma nuk ka efekt para dites se shtate");
        kontrollo(m.avancoDeriNe(168).equals(List.of(1))
                && kontrollues.gjendjaGrafit().gjejResurs(1, "USHQIM").prodhimiDitor() == 222
                && kontrollues.gjendjaGrafit().gjejResurs(1, "ENERGJI").prodhimiDitor() == 112,
                "Ferma prodhon efekt vetem ne oren 168");
        kontrollo(m.avancoDeriNe(288).equals(List.of(3))
                && kontrollues.gjendjaGrafit().gjejResurs(3, "USHQIM").prodhimiDitor() == 340
                && kontrollues.gjendjaGrafit().gjejResurs(3, "ENERGJI").prodhimiDitor() == 160,
                "Centrali perfundon ne diten 12");
        kontrollo(m.ndertimet().stream().allMatch(MenaxhimInfrastrukture.Ndertim::perfunduar),
                "Te gjitha statuset pasqyrojne perfundimin");
        kontrollo(m.avancoDeriNe(400).isEmpty()
                && kontrollues.gjendjaGrafit().gjejResurs(3, "USHQIM").prodhimiDitor() == 340,
                "Efektet nuk dyfishohen ne avancimet pasuese");
        kontrollo(kontrollues.gjendjaGrafit().gjejResurs(1, "USHQIM").stoku() == stoku
                && kontrollues.gjendjaGrafit().gjejPlanet(1).popullsia() == popullsia,
                "Ndertimi nuk krijon stok ose popullsi artificiale");
        kontrollo(baza.gjejResurs(1, "USHQIM").prodhimiDitor() == 120,
                "Grafi fillestar nuk modifikohet");
        deshtoSiDuhet(() -> m.fillo(dp, 401),
                "Plani i dyte mbi te njejtin buxhet refuzohet");
        deshtoSiDuhet(() -> m.avancoDeriNe(300),
                "Koha nuk mund te kthehet prapa");
        deshtoSiDuhet(() -> m.avancoDeriNe(Double.NaN),
                "Koha NaN nuk pranohet");
        deshtoSiDuhet(() -> m.avancoDeriNe(Double.POSITIVE_INFINITY),
                "Koha infinite nuk pranohet");

        MenaxhimInfrastrukture provizor = new MenaxhimInfrastrukture(
                new RiplanifikimSelektiv(baza, List.of(), 7, 2));
        deshtoSiDuhet(() -> provizor.fillo(new RezultatKnapsack(dp.projektet(),
                        dp.buxheti(), dp.kostoPerdorur() - 1, dp.pike10()), 0),
                "Kostoja e deklaruar gabim refuzohet pa nisur ndertimet");
        provizor.fillo(dp, 0);
        kontrollo(provizor.ndertimet().size() == 3,
                "Gabimi i validimit nuk e ndryshon gjendjen");

        Infrastrukture eMenjehershme = new Infrastrukture(77, 1,
                "Test koha zero", 10, 10, 0, 20, 0, 0);
        RiplanifikimSelektiv c0 = new RiplanifikimSelektiv(baza, List.of(), 7, 2);
        MenaxhimInfrastrukture m0 = new MenaxhimInfrastrukture(c0);
        m0.fillo(new RezultatKnapsack(List.of(eMenjehershme), 10, 10,
                eMenjehershme.pike10()), 120);
        kontrollo(c0.gjendjaGrafit().gjejResurs(1, "USHQIM").prodhimiDitor() == 120,
                "Edhe projekti me kohe zero pret nje avanco te ores");
        kontrollo(m0.avancoDeriNe(120).equals(List.of(77))
                && c0.gjendjaGrafit().gjejResurs(1, "USHQIM").prodhimiDitor() == 132,
                "Projekti zero-dite perfundon ne oren e nisjes");

        // Ndryshimi i prodhimit nga ngjarja para perfundimit duhet te ruhet.
        RiplanifikimSelektiv cEvent = new RiplanifikimSelektiv(baza, List.of(), 7, 2);
        MenaxhimInfrastrukture mEvent = new MenaxhimInfrastrukture(cEvent);
        Infrastrukture ferma = kandidat.get(0);
        mEvent.fillo(new RezultatKnapsack(List.of(ferma), ferma.kosto(),
                ferma.kosto(), ferma.pike10()), 0);
        cEvent.perpuno(NgjarjeGalaktike.ndryshoProdhim(1, "USHQIM", 200));
        mEvent.avancoDeriNe(168);
        kontrollo(cEvent.gjendjaGrafit().gjejResurs(1, "USHQIM").prodhimiDitor() == 370,
                "Ndertimi respekton ndryshimet dinamike te prodhimit para afatit");

        // Cache e rruges mbetet e vlefshme: rruget nuk ndryshojne.
        RiplanifikimSelektiv cCache = new RiplanifikimSelektiv(baza, List.of(), 7, 2);
        var rrugaFillestare = cCache.kerkoRrugen(1, 3, KostoRruges.Profili.FURNIZIM);
        MenaxhimInfrastrukture mCache = new MenaxhimInfrastrukture(cCache);
        mCache.fillo(new RezultatKnapsack(List.of(ferma), ferma.kosto(),
                ferma.kosto(), ferma.pike10()), 0);
        mCache.avancoDeriNe(168);
        var statsParaHit = cCache.statistikaCache();
        var rrugaPas = cCache.kerkoRrugen(1, 3, KostoRruges.Profili.FURNIZIM);
        kontrollo(rrugaPas.equals(rrugaFillestare)
                && cCache.statistikaCache().hits() == statsParaHit.hits() + 1,
                "Cache-i i rrugeve mbetet i vlefshem pas ndryshimit te prodhimit");

        // Ndertimet qe perfundojne gjate nje kercimi kohor aplikohen sipas afatit.
        Infrastrukture p10 = new Infrastrukture(91, 1, "Prodhimi +10%", 1, 10, 0, 0, 0, 1);
        Infrastrukture p20 = new Infrastrukture(92, 1, "Prodhimi +20%", 1, 20, 0, 0, 0, 2);
        RiplanifikimSelektiv cRend = new RiplanifikimSelektiv(baza, List.of(), 7, 2);
        MenaxhimInfrastrukture mRend = new MenaxhimInfrastrukture(cRend);
        mRend.fillo(new RezultatKnapsack(List.of(p20, p10), 2, 2,
                p20.pike10() + p10.pike10()), 0);
        kontrollo(mRend.avancoDeriNe(48).equals(List.of(91, 92))
                && cRend.gjendjaGrafit().gjejResurs(1, "USHQIM").prodhimiDitor() == 158,
                "Kercimi kohor ruan rendin e perfundimit per projektet ne nje planet");

        // Nese nje norme e re kalon kufirin long, kontrolluesi/statusi mbeten te pandryshuar.
        Graf gMax = new Graf();
        gMax.shtoPlanet(new Planet(1, 0, 0, 100, 1, 1, 1));
        long prodhimMax = Long.MAX_VALUE / 2 + 1;
        gMax.shtoResurs(new ResursPlanet(1, "USHQIM", prodhimMax, 0, 0, 0));
        RiplanifikimSelektiv cMax = new RiplanifikimSelektiv(gMax, List.of(), 1, 0);
        MenaxhimInfrastrukture mMax = new MenaxhimInfrastrukture(cMax);
        Infrastrukture eMadhe = new Infrastrukture(88, 1, "Test overflow",
                1, 100, 0, 0, 0, 0);
        mMax.fillo(new RezultatKnapsack(List.of(eMadhe), 1, 1, eMadhe.pike10()), 0);
        boolean tejkalim = false;
        try { mMax.avancoDeriNe(24); } catch (ArithmeticException e) { tejkalim = true; }
        kontrollo(tejkalim, "Tejkalimi numerik refuzohet");
        kontrollo(cMax.gjendjaGrafit().gjejResurs(1, "USHQIM").prodhimiDitor() == prodhimMax
                && !mMax.ndertimet().get(0).perfunduar() && mMax.oraAktuale() == 0,
                "Tejkalimi nuk len gjendje te ndryshuar pjeserisht");
    }

    private static long bruteforce(List<Infrastrukture> lista, int buxheti) {
        long meEMira = 0;
        for (int mask = 0; mask < (1 << lista.size()); mask++) {
            long pike = 0;
            int kosto = 0;
            for (int i = 0; i < lista.size(); i++) {
                if ((mask & (1 << i)) != 0) {
                    kosto += lista.get(i).kosto();
                    pike += lista.get(i).pike10();
                }
            }
            if (kosto <= buxheti) meEMira = Math.max(meEMira, pike);
        }
        return meEMira;
    }

    private static List<Integer> ids(RezultatKnapsack r) {
        return r.projektet().stream().map(Infrastrukture::id).toList();
    }

    private static void lexoProvizor(String permbajtja) throws IOException {
        Path temp = Files.createTempFile("chronos-infra-", ".csv");
        try {
            Files.writeString(temp, permbajtja, StandardCharsets.UTF_8);
            LexuesCSV.lexoInfrastrukture(temp, Set.of(1, 2, 3, 4, 5));
        } finally {
            Files.deleteIfExists(temp);
        }
    }

    private static void deshtoSiDuhet(Veprim veprim, String shpjegimi) throws IOException {
        boolean deshtoi = false;
        try {
            veprim.kryej();
        } catch (IllegalArgumentException | IllegalStateException gabimi) {
            deshtoi = true;
        }
        kontrollo(deshtoi, shpjegimi);
    }

    @FunctionalInterface
    private interface Veprim {
        void kryej() throws IOException;
    }

    private static void kontrollo(boolean kushti, String emri) {
        if (!kushti) {
            throw new AssertionError("DESHTOI: " + emri);
        }
        teste++;
        System.out.println("OK: " + emri);
    }
}
