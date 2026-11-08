package algoritme;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import model.Infrastrukture;

/** Lexon CSV te thjeshta (pa presje te cituara ne fusha) dhe validon projektet. */
public final class LexuesInfrastrukture {
    private LexuesInfrastrukture() {}

    private static final String KOLONAT = "id,planetId,emri,kosto,ndikimResurse,ndikimPopullsi,ndikimEnergji,vleraStrategjike,kohaNdertimit";

    public static List<Infrastrukture> lexo(Path infrastrukturaCsv, Path planetetCsv)
            throws IOException {
        return lexo(infrastrukturaCsv, lexoIdPlanetesh(planetetCsv));
    }

    public static List<Infrastrukture> lexo(Path infrastrukturaCsv, Set<Integer> planetet)
            throws IOException {
        if (planetet == null) {
            throw new IllegalArgumentException("Lista e ID-ve te planeteve mungon");
        }
        List<String> rreshtat = Files.readAllLines(infrastrukturaCsv, StandardCharsets.UTF_8);
        if (rreshtat.isEmpty() || !paBom(rreshtat.get(0)).trim().equals(KOLONAT)) {
            throw new IllegalArgumentException("Kryetitull i pasakte te " + infrastrukturaCsv
                    + ". Pritet: " + KOLONAT);
        }
        Set<Integer> idTeLexuara = new HashSet<>();
        List<Infrastrukture> projektet = new ArrayList<>();
        for (int i = 1; i < rreshtat.size(); i++) {
            String tekst = rreshtat.get(i).trim();
            if (tekst.isEmpty()) continue;
            String[] f = tekst.split(",", -1);
            if (f.length != 9) {
                throw new IllegalArgumentException("Gabim te " + infrastrukturaCsv
                        + " rreshti " + (i + 1) + ": duhen 9 kolona");
            }
            try {
                Infrastrukture projekti = new Infrastrukture(
                        nr(f[0]), nr(f[1]), f[2].trim(), nr(f[3]),
                        nr(f[4]), nr(f[5]), nr(f[6]), nr(f[7]), nr(f[8]));
                if (!planetet.contains(projekti.planetId())) {
                    throw new IllegalArgumentException("planetId " + projekti.planetId()
                            + " nuk ekziston te planetet.csv");
                }
                if (!idTeLexuara.add(projekti.id())) {
                    throw new IllegalArgumentException("ID e perseritur: " + projekti.id());
                }
                projektet.add(projekti);
            } catch (IllegalArgumentException gabimi) {
                throw new IllegalArgumentException("Gabim te " + infrastrukturaCsv
                        + " rreshti " + (i + 1) + ": " + gabimi.getMessage(), gabimi);
            }
        }
        return List.copyOf(projektet);
    }

    private static Set<Integer> lexoIdPlanetesh(Path planetetCsv) throws IOException {
        List<String> rreshtat = Files.readAllLines(planetetCsv, StandardCharsets.UTF_8);
        if (rreshtat.isEmpty()
                || !paBom(rreshtat.get(0)).split(",", -1)[0].trim().equals("id")) {
            throw new IllegalArgumentException("planetet.csv duhet te filloje me kolonen id");
        }
        Set<Integer> ids = new HashSet<>();
        for (int i = 1; i < rreshtat.size(); i++) {
            String s = rreshtat.get(i).trim();
            if (s.isEmpty()) continue;
            String id = s.split(",", -1)[0].trim();
            try {
                int nr = Integer.parseInt(id);
                if (nr <= 0 || !ids.add(nr)) {
                    throw new IllegalArgumentException("ID planeti jo valide ose e perseritur");
                }
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("ID planeti e pavlefshme te "
                        + planetetCsv + " rreshti " + (i + 1), e);
            }
        }
        return ids;
    }

    private static int nr(String s) {
        return Integer.parseInt(s.trim());
    }

    private static String paBom(String s) {
        return s.startsWith("\uFEFF") ? s.substring(1) : s;
    }
}
