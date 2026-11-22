package algoritme;

import graf.Graf;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import model.KerkeseMisioni;
import model.NgjarjeGalaktike;
import model.NgjarjeKohore;

/** CSV: ora,tipi,parametra. Parametrat ndahen me dy pika. */
public final class LexuesNgjarjeshKohore {
    private LexuesNgjarjeshKohore() { }

    public static List<NgjarjeKohore> lexo(Path skedari, Graf graf) throws IOException {
        Objects.requireNonNull(skedari, "Skedari mungon");
        Objects.requireNonNull(graf, "Grafi mungon");
        List<NgjarjeKohore> ngjarjet = new ArrayList<>();
        try (var reader = Files.newBufferedReader(skedari, StandardCharsets.UTF_8)) {
            String titull = reader.readLine();
            if (titull == null || !titull.replace("\uFEFF", "").trim().equals("ora,tipi,parametra"))
                throw new IllegalArgumentException("Kryetitulli i ngjarjeve eshte i pavlefshem");
            String rresht;
            int nr = 1;
            while ((rresht = reader.readLine()) != null) {
                nr++;
                if (rresht.isBlank()) continue;
                try {
                    String[] f = rresht.split(",", -1);
                    if (f.length != 3) throw new IllegalArgumentException("Duhet te kete 3 kolona");
                    double ora = Double.parseDouble(f[0].trim());
                    String tipi = f[1].trim();
                    String[] p = f[2].trim().split(":", -1);
                    NgjarjeKohore n;
                    switch (tipi) {
                        case "BLLOKO_RRUGE" -> {
                            kerkoGjatesi(p, 1);
                            n = new NgjarjeKohore(ora, NgjarjeGalaktike.blloko(integer(p[0])), null);
                        }
                        case "HAP_RRUGE" -> {
                            kerkoGjatesi(p, 1);
                            n = new NgjarjeKohore(ora, NgjarjeGalaktike.hap(integer(p[0])), null);
                        }
                        case "PRISH_ANIJE" -> {
                            kerkoGjatesi(p, 1);
                            n = new NgjarjeKohore(ora, NgjarjeGalaktike.prishAnije(integer(p[0])), null);
                        }
                        case "NDRYSHO_PRODHIM" -> {
                            kerkoGjatesi(p, 3);
                            n = new NgjarjeKohore(ora, NgjarjeGalaktike.ndryshoProdhim(
                                    integer(p[0]), p[1], Long.parseLong(p[2].trim())), null);
                        }
                        case "MISION_URGJENT" -> {
                            // id:nga:te:lloji:sasia:afatiOre:rendesia
                            kerkoGjatesi(p, 7);
                            KerkeseMisioni m = new KerkeseMisioni(integer(p[0]), integer(p[1]),
                                    integer(p[2]), p[3], Long.parseLong(p[4].trim()),
                                    Double.parseDouble(p[5].trim()), integer(p[6]));
                            if (graf.gjejPlanet(m.nga()) == null || graf.gjejPlanet(m.te()) == null
                                    || graf.gjejResurs(m.nga(), m.lloji()) == null
                                    || graf.gjejResurs(m.te(), m.lloji()) == null)
                                throw new IllegalArgumentException("Planeti ose resursi i misionit mungon");
                            n = new NgjarjeKohore(ora, null, m);
                        }
                        default -> throw new IllegalArgumentException("Lloj ngjarjeje i panjohur");
                    }
                    ngjarjet.add(n);
                } catch (IllegalArgumentException e) {
                    throw new IllegalArgumentException("ngjarjet.csv, rreshti " + nr + ": " + e.getMessage(), e);
                }
            }
        }
        // Renditje stabile: ngjarjet ne te njejten ore ruajne rendin e CSV-se.
        ngjarjet.sort(java.util.Comparator.comparingDouble(NgjarjeKohore::ora));
        return List.copyOf(ngjarjet);
    }

    private static int integer(String s) { return Integer.parseInt(s.trim()); }
    private static void kerkoGjatesi(String[] f, int nr) {
        if (f.length != nr) throw new IllegalArgumentException("Numer i gabuar parametrash");
    }
}
