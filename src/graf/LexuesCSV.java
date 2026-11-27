package graf;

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
import java.util.function.Consumer;
import model.Anije;
import model.Infrastrukture;
import model.KerkeseMisioni;
import model.NgjarjeGalaktike;
import model.NgjarjeKohore;
import model.Planet;
import model.ResursPlanet;
import model.Rruge;

/** Leximi dhe validimi i CSV-ve te galaktikes. */
public final class LexuesCSV {
    private LexuesCSV() {}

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

    public static Graf lexoGraf(Path dosja) throws IOException {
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

    private static final String[] KOLONAT_ANIJE = {
        "id", "planetiAktual", "kapacitetiNgarkeses", "karburantiAktual",
        "kapacitetiKarburantit", "shpejtesia", "eLireNgaOra", "besueshmeria",
        "kostoPerOre", "resursetLejuara"
    };

    public static List<Anije> lexoAnije(Path skedari, Graf graf) throws IOException {
        Objects.requireNonNull(skedari, "Skedari nuk mund te jete null");
        Objects.requireNonNull(graf, "Grafi nuk mund te jete null");
        List<Anije> anijet = new ArrayList<>();
        Set<Integer> idTe = new HashSet<>();
        try (BufferedReader lexuesi = Files.newBufferedReader(skedari, StandardCharsets.UTF_8)) {
            String titulli = lexuesi.readLine();
            if (titulli == null) throw new IllegalArgumentException("CSV i anijeve eshte bosh");
            if (titulli.startsWith("\uFEFF")) titulli = titulli.substring(1);
            if (!Arrays.equals(ndaj(titulli), KOLONAT_ANIJE)) {
                throw new IllegalArgumentException("Kolonat e anijeve nuk perputhen me formatin e kerkuar");
            }
            String rreshti;
            int nr = 1;
            while ((rreshti = lexuesi.readLine()) != null) {
                nr++;
                if (rreshti.isBlank()) continue;
                try {
                    String[] v = ndaj(rreshti);
                    if (v.length != KOLONAT_ANIJE.length) throw new IllegalArgumentException("Numri i kolonave");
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

    private static final String KOLONAT_INFRASTRUKTURE = "id,planetId,emri,kosto,ndikimResurse,ndikimPopullsi,ndikimEnergji,vleraStrategjike,kohaNdertimit";

    public static List<Infrastrukture> lexoInfrastrukture(Path infrastrukturaCsv, Path planetetCsv)
            throws IOException {
        return lexoInfrastrukture(infrastrukturaCsv, lexoIdPlanetesh(planetetCsv));
    }

    public static List<Infrastrukture> lexoInfrastrukture(Path infrastrukturaCsv, Set<Integer> planetet)
            throws IOException {
        if (planetet == null) {
            throw new IllegalArgumentException("Lista e ID-ve te planeteve mungon");
        }
        List<String> rreshtat = Files.readAllLines(infrastrukturaCsv, StandardCharsets.UTF_8);
        if (rreshtat.isEmpty() || !paBom(rreshtat.get(0)).trim().equals(KOLONAT_INFRASTRUKTURE)) {
            throw new IllegalArgumentException("Kryetitull i pasakte te " + infrastrukturaCsv
                    + ". Pritet: " + KOLONAT_INFRASTRUKTURE);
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

    public static List<KerkeseMisioni> lexoKerkesaMisioni(Path skedari, Graf graf) throws IOException {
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

    public static List<NgjarjeKohore> lexoNgjarje(Path skedari, Graf graf) throws IOException {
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
