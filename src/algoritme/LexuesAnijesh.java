package algoritme;

import graf.Graf;
import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import model.Anije;

/** CSV i thjeshte: pa presje brenda fushave; llojet ndahen me |. */
public final class LexuesAnijesh {
    private static final String[] KOLONAT = {
        "id", "planetiAktual", "kapacitetiNgarkeses", "karburantiAktual",
        "kapacitetiKarburantit", "shpejtesia", "eLireNgaOra", "besueshmeria",
        "kostoPerOre", "resursetLejuara"
    };

    private LexuesAnijesh() { }

    public static List<Anije> lexo(Path skedari, Graf graf) throws IOException {
        Objects.requireNonNull(skedari, "Skedari nuk mund te jete null");
        Objects.requireNonNull(graf, "Grafi nuk mund te jete null");
        List<Anije> anijet = new ArrayList<>();
        Set<Integer> idTe = new HashSet<>();
        try (BufferedReader lexuesi = Files.newBufferedReader(skedari, StandardCharsets.UTF_8)) {
            String titulli = lexuesi.readLine();
            if (titulli == null) throw new IllegalArgumentException("CSV i anijeve eshte bosh");
            if (titulli.startsWith("\uFEFF")) titulli = titulli.substring(1);
            if (!Arrays.equals(ndaj(titulli), KOLONAT)) {
                throw new IllegalArgumentException("Kolonat e anijeve nuk perputhen me formatin e kerkuar");
            }
            String rreshti;
            int nr = 1;
            while ((rreshti = lexuesi.readLine()) != null) {
                nr++;
                if (rreshti.isBlank()) continue;
                try {
                    String[] v = ndaj(rreshti);
                    if (v.length != KOLONAT.length) throw new IllegalArgumentException("Numri i kolonave");
                    Set<String> llojet = new HashSet<>(Arrays.asList(v[9].split("\\|", -1)));
                    Anije a = new Anije(Integer.parseInt(v[0]), Integer.parseInt(v[1]),
                            Long.parseLong(v[2]), Double.parseDouble(v[3]),
                            Double.parseDouble(v[4]), Double.parseDouble(v[5]),
                            Double.parseDouble(v[6]), Double.parseDouble(v[7]),
                            Double.parseDouble(v[8]), llojet);
                    if (graf.gjejPlanet(a.planetiAktual()) == null) {
                        throw new IllegalArgumentException("Anija ne planet te panjohur");
                    }
                    if (!idTe.add(a.id())) throw new IllegalArgumentException("ID e anijes e perseritur");
                    anijet.add(a);
                } catch (IllegalArgumentException gabimi) {
                    throw new IllegalArgumentException("anijet.csv, rreshti " + nr + ": "
                            + gabimi.getMessage(), gabimi);
                }
            }
        }
        return List.copyOf(anijet);
    }

    private static String[] ndaj(String rreshti) {
        String[] v = rreshti.split(",", -1);
        for (int i = 0; i < v.length; i++) v[i] = v[i].trim();
        return v;
    }
}
