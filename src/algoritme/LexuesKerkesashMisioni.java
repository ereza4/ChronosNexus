package algoritme;

import graf.Graf;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import model.KerkeseMisioni;

/** Lexon formatin ekzistues te gjeneratorit Python (6 kolona). */
public final class LexuesKerkesashMisioni {
    private LexuesKerkesashMisioni() { }

    public static List<KerkeseMisioni> lexo(Path skedari, Graf graf) throws IOException {
        Objects.requireNonNull(skedari);
        Objects.requireNonNull(graf);
        List<KerkeseMisioni> kerkesat = new ArrayList<>();
        Set<Integer> idTe = new HashSet<>();
        try (var reader = Files.newBufferedReader(skedari, StandardCharsets.UTF_8)) {
            String titulli = reader.readLine();
            if (titulli == null || !titulli.replace("\uFEFF", "").trim()
                    .equals("id,nga,te,lloji,sasia,afatiOre"))
                throw new IllegalArgumentException("Kolonat e misioneve nuk perputhen");
            String rresht;
            int nr = 1;
            while ((rresht = reader.readLine()) != null) {
                nr++;
                if (rresht.isBlank()) continue;
                try {
                    String[] f = rresht.split(",", -1);
                    if (f.length != 6) throw new IllegalArgumentException("Numri i kolonave");
                    for (int i = 0; i < f.length; i++) f[i] = f[i].trim();
                    int nga = Integer.parseInt(f[1]), te = Integer.parseInt(f[2]);
                    if (graf.gjejPlanet(nga) == null || graf.gjejPlanet(te) == null)
                        throw new IllegalArgumentException("Planet i panjohur");
                    KerkeseMisioni k = new KerkeseMisioni(Integer.parseInt(f[0]), nga, te,
                            f[3], Long.parseLong(f[4]), Double.parseDouble(f[5]),
                            graf.gjejPlanet(te).rendesiaStrategjike());
                    if (graf.gjejResurs(nga, k.lloji()) == null
                            || graf.gjejResurs(te, k.lloji()) == null)
                        throw new IllegalArgumentException("Resurs i panjohur");
                    if (!idTe.add(k.id())) throw new IllegalArgumentException("ID e perseritur");
                    kerkesat.add(k);
                } catch (IllegalArgumentException e) {
                    throw new IllegalArgumentException("kerkesat_misioneve.csv, rreshti "
                            + nr + ": " + e.getMessage(), e);
                }
            }
        }
        return List.copyOf(kerkesat);
    }
}
