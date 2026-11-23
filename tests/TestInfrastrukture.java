import algoritme.KnapsackDP;
import algoritme.KnapsackGreedy;
import algoritme.LexuesInfrastrukture;
import algoritme.RezultatKnapsack;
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

/** Teste te thjeshta pa JUnit: ekzekutohen me java -cp out TestInfrastrukture. */
public class TestInfrastrukture {
    private static int teste = 0;
    private static final String HEADER = "id,planetId,emri,kosto,ndikimResurse,ndikimPopullsi,ndikimEnergji,vleraStrategjike,kohaNdertimit\n";

    public static void main(String[] args) throws IOException {
        List<Infrastrukture> p = LexuesInfrastrukture.lexo(
                Path.of("data", "test5", "infrastruktura.csv"),
                Path.of("data", "test5", "planetet.csv"));
        kontrollo(p.size() == 6, "Leximi i 6 projekteve nga CSV");
        kontrollo(p.get(0).pike10() == 600 && p.get(1).pike10() == 460
                && p.get(2).pike10() == 800, "Formula e pikezimit te infrastruktures");
        RezultatKnapsack dp = KnapsackDP.zgjidh(p, 100);
        RezultatKnapsack greedy = KnapsackGreedy.zgjidh(p, 100);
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
        kontrollo(KnapsackDP.zgjidh(p, 0).projektet().isEmpty()
                && KnapsackGreedy.zgjidh(p, 0).projektet().isEmpty(),
                "Buxheti zero");
        kontrollo(KnapsackDP.zgjidh(p, 5).pike10() == 0,
                "Asnje projekt nuk futet brenda buxhetit 5");
        kontrollo(ids(KnapsackDP.zgjidh(p, 20)).equals(List.of(4)),
                "Buxheti 20: zgjidhet vetem laboratori");
        kontrollo(KnapsackDP.zgjidh(List.of(), 100).pike10() == 0
                && KnapsackGreedy.zgjidh(List.of(), 100).pike10() == 0,
                "Lista boshe e projekteve");
        kontrollo(KnapsackDP.zgjidh(p, 100).projektet().size() == 3
                && new HashSet<>(ids(dp)).size() == dp.projektet().size(),
                "Cdo projekt zgjidhet maksimumi nje here");
        deshtoSiDuhet(() -> KnapsackDP.zgjidh(p, -1),
                "Buxheti negativ refuzohet");
        deshtoSiDuhet(() -> KnapsackGreedy.zgjidh(p, -1),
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
            if (KnapsackDP.zgjidh(raste, buxheti).pike10()
                    != bruteforce(raste, buxheti)) {
                teGjithaSakta = false;
                break;
            }
        }
        kontrollo(teGjithaSakta, "DP perputhet me brute force ne 50 raste te vogla (seed 2026)");
        System.out.println("TE GJITHA TESTET E FAZES 3 KALUAN: " + teste + "/" + teste);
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
            LexuesInfrastrukture.lexo(temp, Set.of(1, 2, 3, 4, 5));
        } finally {
            Files.deleteIfExists(temp);
        }
    }

    private static void deshtoSiDuhet(Veprim veprim, String shpjegimi) throws IOException {
        boolean deshtoi = false;
        try {
            veprim.kryej();
        } catch (IllegalArgumentException gabimi) {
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
