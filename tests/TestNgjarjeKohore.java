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
        Graf g = LexuesCSV.lexoGraf(Path.of("data/test5"));
        var anijet = LexuesCSV.lexoAnije(Path.of("data/test5/anijet.csv"), g);
        Path csv = Files.createTempFile("ngjarjet-kohore-", ".csv");
        try {
            Files.writeString(csv, "ora,tipi,parametra\n"
                    + "4,MISION_URGJENT,88:1:2:USHQIM:1:24:10\n"
                    + "2,PRISH_ANIJE,1\n"
                    + "2,NDRYSHO_PRODHIM,1:USHQIM:1\n");
            var n = LexuesCSV.lexoNgjarje(csv, g);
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
            try { LexuesCSV.lexoNgjarje(csv, g); } catch (IllegalArgumentException e) { header = true; }
            ok(header, "Kryetitulli i gabuar");
            Files.writeString(csv, "ora,tipi,parametra\n1,MISION_URGJENT,2:1:999:USHQIM:1:24:10\n");
            boolean planet = false;
            try { LexuesCSV.lexoNgjarje(csv, g); } catch (IllegalArgumentException e) { planet = true; }
            ok(planet, "Planet i panjohur refuzohet");
            Files.writeString(csv, "ora,tipi,parametra\n1,PRISH_ANIJE,notanumber\n");
            boolean numer = false;
            try { LexuesCSV.lexoNgjarje(csv, g); } catch (IllegalArgumentException e) { numer = true; }
            ok(numer, "Numer i pavlefshem refuzohet");
        } finally { Files.deleteIfExists(csv); }
        testoVendndodhjetDheRruget();
        System.out.println("TE GJITHA TESTET E NGJARJEVE KOHORE KALUAN: " + teste + "/" + teste);
    }
    private static void testoVendndodhjetDheRruget() throws Exception {
        Graf g = new Graf();
        g.shtoPlanet(new Planet(1,0,0,100,5,5,5));
        g.shtoResurs(new ResursPlanet(1,"USHQIM",0,0,30,100,7));
        Anije a = new Anije(1,1,10,10,10,1,0,1,1,Set.of("USHQIM"));
        Path csv = Files.createTempFile("ngjarjet-model-", ".csv");
        String header = "ora,tipi,parametra\n";
        String koloni = "2,SHTO_VENDNDODHJE,2:1:1:20:5:5:5:KOLONI:USHQIM;0;0;5;100;9|ENERGJI;24;0;0;100;8:1;1;2;1;1;1;0;100;1;true;true\n";
        String mision = "3,MISION_URGJENT,7:1:2:USHQIM:3:20:4:8\n";
        try {
            Files.writeString(csv, header + mision + koloni
                    + "5,NDRYSHO_POPULLSI,2:25\n"
                    + "6,PERDITESO_RRUGE,1:1:2:1:1:1:0.2:100:0.95:true:true\n"
                    + "7,BLLOKO_RRUGE,1\n"
                    + "8,SHTO_RRUGE,2:2:1:1:1:1:0:100:1:true:false\n"
                    + "9,HAP_RRUGE,1\n"
                    + "10,SHTO_VENDNDODHJE,3:2:2:0:5:5:5:STACION:-:-\n"
                    + "11,NDRYSHO_PRODHIM,1:USHQIM:1\n"
                    + "12,NDRYSHO_POPULLSI,1:90\n");
            var ngjarjet = LexuesCSV.lexoNgjarje(csv,g);
            ok(ngjarjet.size() == 10 && ngjarjet.getFirst().tipi().equals("SHTO_VENDNDODHJE"),
                    "Referencat e misionit validohen pas shtimit kronologjik te kolonise");
            var kon = new RiplanifikimSelektiv(g,List.of(a),1,0);
            var raport = ProcesuesNgjarjeshKohore.perpuno(kon,ngjarjet);
            ok(raport.size() == 10 && raport.getFirst().resurseRillogaritur()
                    && !raport.get(2).resurseRillogaritur(), "Perdorimi i kontrolluesit per vendndodhjet");
            ok(kon.gjendjaGrafit().gjejPlanet(2).popullsia() == 25
                    && kon.gjendjaGrafit().gjejPlanet(3).lloji() == Planet.Lloji.STACION, "Shtim dhe popullsi ne gjendje");
            ok(kon.gjendjaGrafit().gjejRruge(1).wormhole() && kon.gjendjaGrafit().gjejRruge(1).disponueshme()
                    && kon.gjendjaGrafit().gjejRruge(1).rreziku() == 0.2
                    && kon.gjendjaGrafit().gjejRruge(2) != null, "Wormhole ruhet pas bllokimit dhe hapjes; rruget e reja lexohen");
            ok(kon.misionet().misionet().stream().anyMatch(m -> m.id() == 1_000_007 && m.prioriteti() == 8),
                    "Prioriteti i misionit urgjent bartet");
            ok(kon.gjendjaGrafit().gjejResurs(1,"USHQIM").rendesia() == 7, "Prodhimi nuk humb rendesine");
            var sim = SimulimEkzekutimi.ekzekutoIntegruar(g,List.of(a),1,0,Knapsack.dp(List.of(),0),ngjarjet,24);
            ok(sim.ngjarjeTePerpunuara() == 10 && sim.gjendjaFinale().numriPlanetave() == 3,
                    "Simulimi i plote pranon ngjarjet e vendndodhjes");
            ok(sim.ekzekutimi().njesiDorezuara() == 3 && sim.ekzekutimi().stokuFinal().get("2:USHQIM") == 8,
                    "Misioni drejt kolonise realizohet fizikisht");
            ok(sim.ekzekutimi().stokuFinal().get("2:ENERGJI") == 22,
                    "Prodhimi i kolonise akumulohet vetem pas ores se shtimit");
            ok(sim.gjendjaFinale().gjejPlanet(1).popullsia() == 90 && sim.gjendjaFinale().gjejPlanet(2).popullsia() == 25
                    && sim.gjendjaFinale().gjejResurs(2,"ENERGJI").rendesia() == 8, "Gjendja fizike ruan atributet");
            var dem = SimulimEkzekutimi.ekzekutoCivilizim(g,List.of(a),1,0,Knapsack.dp(List.of(),0),List.of(),
                    ngjarjet,24,false,null,new ModelCivilizimi.Konfigurim(.1));
            ok(dem.demografia().fillestare() == 100 && dem.demografia().perfundimtare() == 115
                    && dem.demografia().hyrjePopullsie() == 25 && dem.demografia().daljePopullsie() == 10,
                    "Bilanci demografik dallon hyrjet dhe daljet eksplicite");
            ok(dem.demografia().humbje() == 0 && dem.demografia().mbijetesa() == 1,
                    "Daljet nuk raportohen si vdekje dhe hyrjet nuk krijojne mbijetese mbi 100%");
            ok(dem.gjendjaFinale().gjejPlanet(2).lloji() == Planet.Lloji.KOLONI
                    && dem.gjendjaFinale().gjejResurs(2,"USHQIM").rendesia() == 9, "Modeli demografik ruan metadata");
            ok(g.numriPlanetave() == 1 && g.numriRrugeve() == 0 && g.gjejPlanet(1).popullsia() == 100,
                    "Hyrja origjinale nuk ndryshohet");
            for (String keq : List.of(mision.replace("3,", "1,") + koloni,
                    koloni + koloni, koloni + "4,SHTO_RRUGE,1:1:2:1:1:1:0:100:1:true\n",
                    "1,NDRYSHO_POPULLSI,99:2\n", koloni.replace("KOLONI", "STACION"),
                    koloni.replace("USHQIM;0;0;5;100;9", "USHQIM;0;0;5;100;11"),
                    "1,SHTO_RRUGE,1:1:9:1:1:1:0:100:1:true\n")) {
                Files.writeString(csv,header + keq);
                boolean refuzoi = false;
                try { LexuesCSV.lexoNgjarje(csv,g); } catch (IllegalArgumentException e) { refuzoi = true; }
                ok(refuzoi, "Ngjarje e pavlefshme refuzohet pa ndryshuar grafikun");
            }
        } finally { Files.deleteIfExists(csv); }
    }

}
