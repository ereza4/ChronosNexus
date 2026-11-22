import algoritme.*;
import graf.*;
import java.nio.file.*;
import java.util.*;
import model.*;

public final class TestNgjarjeKohore {
    private static int teste;
    private static void ok(boolean v, String s) {
        teste++;
        if (!v) throw new AssertionError(s);
    }
    private static void gabim(Runnable r) {
        boolean refuzoi = false;
        try { r.run(); } catch (IllegalArgumentException e) { refuzoi = true; }
        ok(refuzoi, "Pritej refuzim");
    }
    public static void main(String[] args) throws Exception {
        Graf g = LexuesIDhenave.lexo(Path.of("data/test5"));
        var anijet = LexuesAnijesh.lexo(Path.of("data/test5/anijet.csv"), g);
        Path csv = Files.createTempFile("ngjarjet-kohore-", ".csv");
        try {
            Files.writeString(csv, "ora,tipi,parametra\n"
                    + "4,MISION_URGJENT,88:1:2:USHQIM:1:24:10\n"
                    + "2,PRISH_ANIJE,1\n"
                    + "2,NDRYSHO_PRODHIM,1:USHQIM:1\n");
            var n = LexuesNgjarjeshKohore.lexo(csv, g);
            ok(n.size() == 3, "Tre ngjarje");
            ok(n.get(0).ora() == 2 && n.get(1).ora() == 2 && n.get(2).ora() == 4,
                    "Renditje kronologjike");
            ok(n.get(0).tipi().equals("PRISH_ANIJE"), "Rend stabil ne ore te barabarta");
            var kontrollues = new RiplanifikimSelektiv(g, anijet, 7, 2);
            var shperndarja = kontrollues.shperndarja();
            var h = ProcesuesNgjarjeshKohore.perpuno(kontrollues, n);
            ok(h.size() == 3, "Te gjitha ngjarjet u perpunuan");
            ok(!h.get(0).resurseRillogaritur(), "Prishja e anijes nuk prek resurset");
            ok(h.get(1).resurseRillogaritur(), "Prodhimi rillogarit resurset");
            ok(!h.get(2).resurseRillogaritur() && h.get(2).misioneRillogaritur(),
                    "Misioni urgjent nuk rillogarit Fazën 4");
            ok(kontrollues.misionet().misionet().size() > 0, "Ekziston plan misioni");
            ok(kontrollues.anijet().size() == anijet.size() - 1, "Anije e prishur u hoq");
            ok(g.gjejResurs(1, "USHQIM").prodhimiDitor() != 1,
                    "Grafi origjinal nuk ndryshon");
            ok(kontrollues.misionet().misionet().stream().anyMatch(m -> m.id() == 1_000_088),
                    "Misioni urgjent shtohet");
            ok(shperndarja != null, "Plani fillestar mbetet reference e vlefshme");
            gabim(() -> ProcesuesNgjarjeshKohore.perpuno(
                    new RiplanifikimSelektiv(g, anijet, 7, 2), List.of(n.get(2), n.get(0))));
            gabim(() -> new NgjarjeKohore(Double.NaN, NgjarjeGalaktike.prishAnije(1), null));
            gabim(() -> new NgjarjeKohore(0, null, null));
            gabim(() -> new NgjarjeKohore(0, NgjarjeGalaktike.prishAnije(1),
                    new KerkeseMisioni(1,1,2,"USHQIM",1,2,1)));
            Files.writeString(csv, "gabim,tipi,parametra\n");
            boolean header = false;
            try { LexuesNgjarjeshKohore.lexo(csv, g); } catch (IllegalArgumentException e) { header = true; }
            ok(header, "Kryetitulli i gabuar");
            Files.writeString(csv, "ora,tipi,parametra\n1,MISION_URGJENT,2:1:999:USHQIM:1:24:10\n");
            boolean planet = false;
            try { LexuesNgjarjeshKohore.lexo(csv, g); } catch (IllegalArgumentException e) { planet = true; }
            ok(planet, "Planet i panjohur refuzohet");
            Files.writeString(csv, "ora,tipi,parametra\n1,PRISH_ANIJE,notanumber\n");
            boolean numer = false;
            try { LexuesNgjarjeshKohore.lexo(csv, g); } catch (IllegalArgumentException e) { numer = true; }
            ok(numer, "Numer i pavlefshem refuzohet");
        } finally { Files.deleteIfExists(csv); }
        System.out.println("TE GJITHA TESTET E NGJARJEVE KOHORE KALUAN: " + teste + "/" + teste);
    }
}
