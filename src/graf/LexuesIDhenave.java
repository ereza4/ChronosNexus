package graf;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.function.Consumer;
import model.Planet;
import model.ResursPlanet;
import model.Rruge;

/** Lexon tri CSV te thjeshta: pa fusha me presje brenda thonjezave. */
public class LexuesIDhenave {
    private static final String[] KOLONAT_PLANET = {
        "id", "x", "y", "popullsia", "teknologjia", "mbrojtja", "rendesiaStrategjike"
    };
    private static final String[] KOLONAT_RRUGE = {
        "id", "nga", "te", "distanca", "koha", "karburanti", "rreziku",
        "kapaciteti", "besueshmeria", "disponueshme"
    };
    private static final String[] KOLONAT_RESURS = {
        "idPlaneti", "lloji", "prodhimiDitor", "konsumiDitor", "stoku", "kapacitetiMagazinimit"
    };

    private LexuesIDhenave() { }

    public static Graf lexo(Path dosja) throws IOException {
        if (!Files.isDirectory(dosja)) {
            throw new IllegalArgumentException("Dosja e te dhenave nuk ekziston: " + dosja);
        }
        Graf graf = new Graf();

        lexoCSV(dosja.resolve("planetet.csv"), KOLONAT_PLANET, v ->
            graf.shtoPlanet(new Planet(
                numerInt(v[0]), numerDouble(v[1]), numerDouble(v[2]), numerLong(v[3]),
                numerInt(v[4]), numerInt(v[5]), numerInt(v[6]))));

        lexoCSV(dosja.resolve("rruget.csv"), KOLONAT_RRUGE, v ->
            graf.shtoRruge(new Rruge(
                numerInt(v[0]), numerInt(v[1]), numerInt(v[2]),
                numerDouble(v[3]), numerDouble(v[4]), numerDouble(v[5]), numerDouble(v[6]),
                numerLong(v[7]), numerDouble(v[8]), booleanStrict(v[9]))));

        lexoCSV(dosja.resolve("resurset.csv"), KOLONAT_RESURS, v ->
            graf.shtoResurs(new ResursPlanet(
                numerInt(v[0]), v[1], numerLong(v[2]), numerLong(v[3]),
                numerLong(v[4]), numerLong(v[5]))));

        if (graf.numriPlanetave() == 0) {
            throw new IllegalArgumentException("Duhet te kete te pakten nje planet");
        }
        return graf;
    }

    private static void lexoCSV(Path skedari, String[] kolonat, Consumer<String[]> veprimi)
            throws IOException {
        try (BufferedReader lexuesi = Files.newBufferedReader(skedari, StandardCharsets.UTF_8)) {
            String kryetitulli = lexuesi.readLine();
            if (kryetitulli == null) {
                throw new IllegalArgumentException("Skedari bosh: " + skedari);
            }
            // Heq BOM-in, nese CSV-ja eshte ruajtur si UTF-8 me BOM.
            if (kryetitulli.startsWith("\uFEFF")) {
                kryetitulli = kryetitulli.substring(1);
            }
            String[] kolonatAktuale = ndaj(kryetitulli);
            if (!Arrays.equals(kolonat, kolonatAktuale)) {
                throw new IllegalArgumentException("Kolonat e gabuara te " + skedari.getFileName()
                        + ". Priten: " + String.join(",", kolonat));
            }

            String rreshti;
            int numerRreshti = 1;
            while ((rreshti = lexuesi.readLine()) != null) {
                numerRreshti++;
                if (rreshti.isBlank()) continue;
                try {
                    String[] v = ndaj(rreshti);
                    if (v.length != kolonat.length) {
                        throw new IllegalArgumentException("Priten " + kolonat.length
                                + " kolona, u gjeten " + v.length);
                    }
                    veprimi.accept(v);
                } catch (IllegalArgumentException gabimi) {
                    throw new IllegalArgumentException(skedari.getFileName()
                            + ", rreshti " + numerRreshti + ": " + gabimi.getMessage(), gabimi);
                }
            }
        }
    }

    private static String[] ndaj(String rreshti) {
        String[] v = rreshti.split(",", -1);
        for (int i = 0; i < v.length; i++) v[i] = v[i].trim();
        return v;
    }

    private static int numerInt(String teksti) {
        try { return Integer.parseInt(teksti); }
        catch (NumberFormatException ex) { throw new IllegalArgumentException("Numer i plote i pavlefshem: '" + teksti + "'"); }
    }

    private static long numerLong(String teksti) {
        try { return Long.parseLong(teksti); }
        catch (NumberFormatException ex) { throw new IllegalArgumentException("Numer i plote i pavlefshem: '" + teksti + "'"); }
    }

    private static double numerDouble(String teksti) {
        try { return Double.parseDouble(teksti); }
        catch (NumberFormatException ex) { throw new IllegalArgumentException("Numer dhjetor i pavlefshem: '" + teksti + "'"); }
    }

    private static boolean booleanStrict(String teksti) {
        if (teksti.equalsIgnoreCase("true")) return true;
        if (teksti.equalsIgnoreCase("false")) return false;
        throw new IllegalArgumentException("disponueshme duhet te jete true ose false");
    }
}
