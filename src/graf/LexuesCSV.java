package graf;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.Map;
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

        lexoCSV(dosja.resolve("planetet.csv"), KOLONAT_PLANET, "lloji", v ->
            graf.shtoPlanet(new Planet(
                numerInt(v[0]), numerDouble(v[1]), numerDouble(v[2]), numerLong(v[3]),
                numerInt(v[4]), numerInt(v[5]), numerInt(v[6]), v.length == 8 ? Planet.Lloji.valueOf(v[7]) : Planet.Lloji.PLANET)));

        lexoCSV(dosja.resolve("rruget.csv"), KOLONAT_RRUGE, "wormhole", v ->
            graf.shtoRruge(new Rruge(
                numerInt(v[0]), numerInt(v[1]), numerInt(v[2]),
                numerDouble(v[3]), numerDouble(v[4]), numerDouble(v[5]), numerDouble(v[6]),
                numerLong(v[7]), numerDouble(v[8]), booleanStrict(v[9]), v.length == 11 && booleanStrict(v[10], "wormhole"))));

        lexoCSV(dosja.resolve("resurset.csv"), KOLONAT_RESURS, "rendesia", v ->
            graf.shtoResurs(new ResursPlanet(
                numerInt(v[0]), v[1], numerLong(v[2]), numerLong(v[3]),
                numerLong(v[4]), numerLong(v[5]), v.length == 7 ? numerInt(v[6]) : 5)));

        if (graf.numriPlanetave() == 0) {
            throw new IllegalArgumentException("Duhet te kete te pakten nje planet");
        }
        return graf;
    }

    private static void lexoCSV(Path skedari, String[] kolonat, String shtese, Consumer<String[]> veprimi)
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
            boolean zgjeruar = shtese != null && kolonatAktuale.length == kolonat.length + 1
                    && Arrays.equals(kolonat, Arrays.copyOf(kolonatAktuale, kolonat.length))
                    && shtese.equals(kolonatAktuale[kolonat.length]);
            if (!Arrays.equals(kolonat, kolonatAktuale) && !zgjeruar) {
                throw new IllegalArgumentException("Kolonat e gabuara te " + skedari.getFileName()
                        + ". Priten: " + String.join(",", kolonat)
                        + (shtese == null ? "" : " (me ose pa kolonen " + shtese + ")"));
            }

            String rreshti;
            int numerRreshti = 1;
            while ((rreshti = lexuesi.readLine()) != null) {
                numerRreshti++;
                if (rreshti.isBlank()) continue;
                try {
                    String[] v = ndaj(rreshti);
                    if (v.length != kolonatAktuale.length) {
                        throw new IllegalArgumentException("Priten " + kolonatAktuale.length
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

    private static boolean booleanStrict(String teksti) { return booleanStrict(teksti, "disponueshme"); }
    private static boolean booleanStrict(String teksti, String fusha) {
        if (teksti.equalsIgnoreCase("true")) return true;
        if (teksti.equalsIgnoreCase("false")) return false;
        throw new IllegalArgumentException(fusha + " duhet te jete true ose false");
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
            String header = titulli == null ? "" : paBom(titulli).trim();
            String baze = "id,nga,te,lloji,sasia,afatiOre";
            boolean teDyja = header.equals(baze + ",rendesia,prioriteti");
            boolean kaRendesi = teDyja || header.equals(baze + ",rendesia");
            boolean kaPrioritet = teDyja || header.equals(baze + ",prioriteti");
            if (!header.equals(baze) && !kaRendesi && !kaPrioritet)
                throw new IllegalArgumentException("Kolonat e misioneve nuk perputhen");
            String rresht;
            int nr = 1;
            while ((rresht = reader.readLine()) != null) {
                nr++;
                if (rresht.isBlank()) continue;
                try {
                    String[] f = ndaj(rresht);
                    if (f.length != 6 + (kaRendesi ? 1 : 0) + (kaPrioritet ? 1 : 0)) throw new IllegalArgumentException("Numri i kolonave");
                    int nga = Integer.parseInt(f[1]), te = Integer.parseInt(f[2]);
                    if (graf.gjejPlanet(nga) == null || graf.gjejPlanet(te) == null)
                        throw new IllegalArgumentException("Planet i panjohur");
                    KerkeseMisioni k = new KerkeseMisioni(Integer.parseInt(f[0]), nga, te,
                            f[3], Long.parseLong(f[4]), Double.parseDouble(f[5]),
                            kaRendesi ? numerInt(f[6]) : graf.gjejPlanet(te).rendesiaStrategjike(),
                            kaPrioritet ? numerInt(f[kaRendesi ? 7 : 6]) : 0);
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
        Map<NgjarjeKohore, Integer> rreshtat = new IdentityHashMap<>();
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
                    String[] p = ndajParametra(f[2], ":");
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
                        case "PERDITESO_RRUGE", "SHTO_RRUGE" -> {
                            Rruge r = rrugeNgaParametrat(p);
                            n = new NgjarjeKohore(ora, tipi.equals("SHTO_RRUGE") ? NgjarjeGalaktike.shto(r) : NgjarjeGalaktike.perditeso(r), null);
                        }
                        case "NDRYSHO_POPULLSI" -> {
                            kerkoGjatesi(p, 2);
                            n = new NgjarjeKohore(ora, null, null,
                                    new NgjarjeKohore.Popullsi(integer(p[0]), numerLong(p[1])));
                        }
                        case "SHTO_VENDNDODHJE" -> {
                            // id:x:y:popullsia:teknologjia:mbrojtja:rendesiaStrategjike:lloji:resurse:rruge
                            kerkoGjatesi(p, 10);
                            Planet nyja = new Planet(integer(p[0]), numerDouble(p[1]), numerDouble(p[2]),
                                    numerLong(p[3]), integer(p[4]), integer(p[5]), integer(p[6]), Planet.Lloji.valueOf(p[7]));
                            List<ResursPlanet> resurset = new ArrayList<>();
                            if (!p[8].equals("-")) for (String tekst : ndajParametra(p[8], "\\|")) {
                                String[] r = ndajParametra(tekst, ";");
                                if (r.length != 5 && r.length != 6) throw new IllegalArgumentException("Numer i gabuar fushash te resursit");
                                resurset.add(new ResursPlanet(nyja.id(), r[0], numerLong(r[1]), numerLong(r[2]),
                                        numerLong(r[3]), numerLong(r[4]), r.length == 6 ? integer(r[5]) : 5));
                            }
                            List<Rruge> rruget = new ArrayList<>();
                            if (!p[9].equals("-")) for (String tekst : ndajParametra(p[9], "\\|"))
                                rruget.add(rrugeNgaParametrat(ndajParametra(tekst, ";")));
                            n = new NgjarjeKohore(ora, null, null, new NgjarjeKohore.VendndodhjeRe(nyja, resurset, rruget));
                        }
                        case "MISION_URGJENT" -> {
                            // id:nga:te:lloji:sasia:afatiOre:rendesia
                            if (p.length != 7 && p.length != 8) throw new IllegalArgumentException("Numer i gabuar parametrash");
                            KerkeseMisioni m = new KerkeseMisioni(integer(p[0]), integer(p[1]),
                                    integer(p[2]), p[3], Long.parseLong(p[4].trim()),
                                    Double.parseDouble(p[5].trim()), integer(p[6]), p.length == 8 ? integer(p[7]) : 0);
                            n = new NgjarjeKohore(ora, null, m);
                        }
                        default -> throw new IllegalArgumentException("Lloj ngjarjeje i panjohur");
                    }
                    ngjarjet.add(n);
                    rreshtat.put(n, nr);
                } catch (IllegalArgumentException e) {
                    throw new IllegalArgumentException("ngjarjet.csv, rreshti " + nr + ": " + e.getMessage(), e);
                }
            }
        }
        // Renditje stabile: ngjarjet ne te njejten ore ruajne rendin e CSV-se.
        ngjarjet.sort(java.util.Comparator.comparingDouble(NgjarjeKohore::ora));
        validoReferencatKohore(graf, ngjarjet, rreshtat);
        return List.copyOf(ngjarjet);
    }

    /** Referencat kontrollohen ne rend kronologjik, pa ndryshuar grafikun e hyrjes. */
    private static void validoReferencatKohore(Graf graf, List<NgjarjeKohore> ngjarjet,
            Map<NgjarjeKohore, Integer> rreshtat) {
        if (ngjarjet.isEmpty()) return;
        Map<Integer, Planet.Lloji> nyjet = new HashMap<>();
        Set<String> resurset = new HashSet<>();
        Map<Integer, Rruge> rruget = new HashMap<>();
        // Vetem ndryshimet e ngjarjeve ruhen ketu; leximet e grafit baze jane O(1) mesatarisht.
        for (NgjarjeKohore n : ngjarjet) {
            try {
                if (n.vendndodhje() instanceof NgjarjeKohore.VendndodhjeRe v) {
                    if (graf.gjejPlanet(v.nyja().id()) != null
                            || nyjet.putIfAbsent(v.nyja().id(), v.nyja().lloji()) != null)
                        throw new IllegalArgumentException("ID ekzistuese e nyjes");
                    for (ResursPlanet r : v.resurset()) resurset.add(r.idPlaneti() + ":" + r.lloji());
                    for (Rruge r : v.rruget()) regjistroRruge(graf, nyjet, rruget, r, false);
                } else if (n.vendndodhje() instanceof NgjarjeKohore.Popullsi p) {
                    Planet.Lloji lloji = llojiNeKohe(graf, nyjet, p.idPlaneti());
                    if (lloji == null || (lloji == Planet.Lloji.STACION && p.popullsia() != 0))
                        throw new IllegalArgumentException("Vendndodhje ose popullsi stacioni e pavlefshme");
                } else if (n.misionUrgjent() != null) {
                    KerkeseMisioni m = n.misionUrgjent();
                    if (!kaResursNeKohe(graf, resurset, m.nga(), m.lloji())
                            || !kaResursNeKohe(graf, resurset, m.te(), m.lloji()))
                        throw new IllegalArgumentException("Planeti ose resursi i misionit mungon ne oren e ngjarjes");
                } else if (n.ndryshim().rrugeRe() != null) {
                    regjistroRruge(graf, nyjet, rruget, n.ndryshim().rrugeRe(),
                            n.ndryshim().tipi() == NgjarjeGalaktike.Tipi.PERDITESO_RRUGE);
                }
            } catch (IllegalArgumentException e) {
                throw new IllegalArgumentException("ngjarjet.csv, rreshti " + rreshtat.get(n) + ": " + e.getMessage(), e);
            }
        }
    }

    private static Planet.Lloji llojiNeKohe(Graf graf, Map<Integer, Planet.Lloji> nyjet, int id) {
        Planet.Lloji lloji = nyjet.get(id);
        if (lloji != null) return lloji;
        Planet p = graf.gjejPlanet(id);
        return p == null ? null : p.lloji();
    }

    private static boolean kaResursNeKohe(Graf graf, Set<String> resurset, int id, String lloji) {
        return graf.gjejResurs(id, lloji) != null || resurset.contains(id + ":" + lloji);
    }

    private static void regjistroRruge(Graf graf, Map<Integer, Planet.Lloji> nyjet,
            Map<Integer, Rruge> rruget, Rruge r, boolean perditesim) {
        if (llojiNeKohe(graf, nyjet, r.nga()) == null || llojiNeKohe(graf, nyjet, r.te()) == null)
            throw new IllegalArgumentException("Rruga referon nyje te panjohur ne oren e ngjarjes");
        Rruge eVjeter = rruget.getOrDefault(r.id(), graf.gjejRruge(r.id()));
        if (perditesim ? eVjeter == null || eVjeter.nga() != r.nga() || eVjeter.te() != r.te() : eVjeter != null)
            throw new IllegalArgumentException("ID ose skaje te pavlefshme te rruges");
        rruget.put(r.id(), r);
    }

    private static String[] ndajParametra(String tekst, String regex) {
        String[] f = tekst.split(regex, -1);
        for (int i = 0; i < f.length; i++) f[i] = f[i].trim();
        return f;
    }

    private static Rruge rrugeNgaParametrat(String[] p) {
        if (p.length != 10 && p.length != 11) throw new IllegalArgumentException("Numer i gabuar parametrash te rruges");
        return new Rruge(integer(p[0]), integer(p[1]), integer(p[2]),
                numerDouble(p[3]), numerDouble(p[4]), numerDouble(p[5]), numerDouble(p[6]),
                numerLong(p[7]), numerDouble(p[8]), booleanStrict(p[9]),
                p.length == 11 && booleanStrict(p[10], "wormhole"));
    }

    private static int integer(String s) { return Integer.parseInt(s.trim()); }
    private static void kerkoGjatesi(String[] f, int nr) {
        if (f.length != nr) throw new IllegalArgumentException("Numer i gabuar parametrash");
    }
}
