import graf.Graf;
import graf.LexuesIDhenave;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import model.Rruge;

/** Teste pa JUnit, qe ekzekutohen me java -cp out TestGraf. */
public class TestGraf {
    private static final Path BAZA = Path.of("data", "test5");
    private static int teste = 0;

    public static void main(String[] args) throws IOException {
        Graf graf = LexuesIDhenave.lexo(BAZA);
        kontrollo(graf.numriPlanetave() == 5 && graf.numriRrugeve() == 8
                && graf.numriResurseve() == 10, "Numrat e objekteve");
        kontrollo(graf.rrugetNga(1).size() == 2
                && graf.rrugetNga(4).get(0).te() == 5,
                "Drejtimi i rrugeve");
        kontrollo(graf.rruget().stream().filter(Rruge::disponueshme).count() == 7,
                "Rruga e bllokuar ruhet si e tille");
        kontrollo(graf.gjejResurs(2, "USHQIM").stoku() == 180,
                "Leximi i resursit");

        kontrollo(graf.rruget().stream().allMatch(r -> graf.gjejRruge(r.id()).equals(r)),
                "Indeksi sipas ID ruan cdo rruge, edhe te bllokuarat");
        kontrollo(graf.gjejRruge(-1) == null, "ID e panjohur kthen null");

        provoGabim("planetet.csv", "2,3,0,900,6,5,7", "1,3,0,900,6,5,7",
                "ID e planetit e perseritur");
        provoGabim("rruget.csv", "1,1,2,3,4,6,0.05,400,0.98,true",
                "1,1,99,3,4,6,0.05,400,0.98,true", "referon planet qe nuk ekziston");
        provoGabim("rruget.csv", "0.05,400,0.98,true", "1.25,400,0.98,true",
                "Rreziku dhe besueshmeria");
        provoGabim("resurset.csv", "1,USHQIM,120,80,500,1000",
                "1,USHQIM,120,80,1500,1000", "Stoku nuk mund te kaloje");
        provoGabim("rruget.csv", "0.98,true", "0.98,po",
                "disponueshme duhet te jete true ose false");

        System.out.println("TE GJITHA TESTET KALUAN: " + teste + "/" + teste);
    }

    private static void kontrollo(boolean sakte, String pershkrim) {
        if (!sakte) throw new AssertionError("DESHTOI: " + pershkrim);
        teste++;
        System.out.println("OK: " + pershkrim);
    }

    private static void provoGabim(String emri, String tekstOrigjinal,
            String tekstGabim, String mesazhIPritur) throws IOException {
        Path temp = Files.createTempDirectory("chronos-test-");
        try {
            for (String csv : List.of("planetet.csv", "rruget.csv", "resurset.csv")) {
                Files.copy(BAZA.resolve(csv), temp.resolve(csv));
            }
            Path skedari = temp.resolve(emri);
            String permbajtja = Files.readString(skedari, StandardCharsets.UTF_8);
            if (!permbajtja.contains(tekstOrigjinal)) {
                throw new AssertionError("Testi nuk gjeti rreshtin qe duhet ndryshuar");
            }
            Files.writeString(skedari, permbajtja.replace(tekstOrigjinal, tekstGabim), StandardCharsets.UTF_8);
            try {
                LexuesIDhenave.lexo(temp);
                throw new AssertionError("DESHTOI: u pranua e dhena e pavlefshme");
            } catch (IllegalArgumentException ex) {
                kontrollo(ex.getMessage().contains(mesazhIPritur),
                        "Validimi: " + mesazhIPritur);
            }
        } finally {
            for (String csv : List.of("planetet.csv", "rruget.csv", "resurset.csv")) {
                Files.deleteIfExists(temp.resolve(csv));
            }
            Files.deleteIfExists(temp);
        }
    }
}
