import algoritme.*;
import graf.*;
import java.nio.file.*;
import java.util.*;
import model.*;

public class TestMisioneJashtme {
    private static int teste;
    private static void kontrollo(boolean kusht, String tekst) {
        teste++;
        if (!kusht) throw new AssertionError(tekst);
    }
    private static void pretGabim(Runnable r) {
        boolean gabim = false;
        try { r.run(); } catch (IllegalArgumentException e) { gabim = true; }
        kontrollo(gabim, "Pritej gabim validimi");
    }
    public static void main(String[] args) throws Exception {
        Graf graf = LexuesCSV.lexoGraf(Path.of("data/test5"));
        List<Anije> anije = LexuesCSV.lexoAnije(Path.of("data/test5/anijet.csv"), graf);
        var plan = ShperndarjeGreedy.meUrgjence(graf, 7, 2);
        var orig = PlanifikimMisioneve.mePrioritet(graf, plan, anije, 7);
        var bosh = PlanifikimMisioneve.mePrioritet(graf, plan, anije, 7, List.of());
        kontrollo(orig.equals(bosh), "Regresion pa kerkesa");
        Path skedar = Files.createTempFile("misione-", ".csv");
        try {
            Files.writeString(skedar, "id,nga,te,lloji,sasia,afatiOre\n1,1,2,USHQIM,1,24\n");
            var kerkesat = LexuesCSV.lexoKerkesaMisioni(skedar, graf);
            kontrollo(kerkesat.size() == 1, "Leximi i kerkeses");
            kontrollo(kerkesat.get(0).rendesia() == graf.gjejPlanet(2).rendesiaStrategjike(), "Prioriteti");
            var rezultat = PlanifikimMisioneve.mePrioritet(graf, plan, anije, 7, kerkesat);
            kontrollo(rezultat.misionet().size() == orig.misionet().size() + 1, "Bashkimi");
            kontrollo(rezultat.misionet().stream().anyMatch(m -> m.id() == 1_000_001), "ID e jashtme");
            kontrollo(rezultat.caktimet().size() + rezultat.arsyetEShtyrjes().size()
                    == rezultat.misionet().size(), "Vendim per cdo mision");
            var menaxher = new RiplanifikimSelektiv(graf, anije, 7, 2);
            var pas = menaxher.shtoMisionUrgjent(kerkesat.get(0));
            kontrollo(pas.misionet().size() == orig.misionet().size() + 1, "Urgjenca");
            kontrollo(pas.statistikaRrugesh().kerkimeJashtme() == 1 && pas.statistikaRrugesh().nyjeJashtme() > 0, "Kerkimi real i misionit te jashtem");
            long kerkimePara = menaxher.kerkimeResurse();
            var pasDyte = menaxher.shtoMisionUrgjent(new KerkeseMisioni(2,1,2,"USHQIM",1,24,5));
            kontrollo(pasDyte.statistikaRrugesh().kerkimeJashtme() == 0 && pasDyte.statistikaRrugesh().hitJashtme() == 2 && pasDyte.statistikaRrugesh().nyjeJashtme() == 0, "Cache hits nuk numerohen si Dijkstra ose nyje");
            kontrollo(menaxher.kerkimeResurse() == kerkimePara && menaxher.statistikaRrugesh().kerkimeJashtme() == 1 && menaxher.statistikaRrugesh().hitJashtme() == 2, "Statistika kumulative pa rinumerim te planit te ruajtur");
            pretGabim(() -> menaxher.shtoMisionUrgjent(kerkesat.get(0)));
            pretGabim(() -> PlanifikimMisioneve.mePrioritet(graf, plan, anije, 7,
                    List.of(kerkesat.get(0), kerkesat.get(0))));
            Files.writeString(skedar, "id,nga,te,lloji,sasia,afatiOre\n1,999,2,USHQIM,1,24\n");
            pretGabim(() -> {
                try { LexuesCSV.lexoKerkesaMisioni(skedar, graf); }
                catch (java.io.IOException e) { throw new RuntimeException(e); }
            });
            Files.writeString(skedar, "id,nga,te,lloji,sasia,afatiOre\n1,1,2,USHQIM,1,24\n1,1,2,USHQIM,2,24\n");
            pretGabim(() -> {
                try { LexuesCSV.lexoKerkesaMisioni(skedar, graf); }
                catch (java.io.IOException e) { throw new RuntimeException(e); }
            });
            Files.writeString(skedar, "id,nga,te,lloji,sasia,afatiOre,rendesia,prioriteti\n1,1,2,USHQIM,1,24,3,9\n");
            var zgjeruar = LexuesCSV.lexoKerkesaMisioni(skedar, graf).getFirst();
            kontrollo(zgjeruar.rendesia() == 3 && zgjeruar.prioriteti() == 9, "Rendesia dhe prioriteti eksplicit");
            Files.writeString(skedar, "id,nga,te,lloji,sasia,afatiOre,prioriteti\n1,1,2,USHQIM,1,24,8\n");
            var vetemPrioritet = LexuesCSV.lexoKerkesaMisioni(skedar, graf).getFirst();
            kontrollo(vetemPrioritet.rendesia() == graf.gjejPlanet(2).rendesiaStrategjike() && vetemPrioritet.prioriteti() == 8,
                    "Prioritet opsional pa ndryshuar rendesine e parazgjedhur");
            Files.writeString(skedar, "id,nga,te,lloji,sasia,afatiOre,rendesia\n1,1,2,USHQIM,1,24,2\n");
            var vetemRendesi = LexuesCSV.lexoKerkesaMisioni(skedar, graf).getFirst();
            kontrollo(vetemRendesi.rendesia() == 2 && vetemRendesi.prioriteti() == 0, "Rendesi opsionale pa prioritet");
            Files.writeString(skedar, "id,nga,te,lloji,sasia,afatiOre,rendesia,prioriteti\n1,1,2,USHQIM,1,24,3,11\n");
            pretGabim(() -> { try { LexuesCSV.lexoKerkesaMisioni(skedar, graf); } catch (java.io.IOException e) { throw new RuntimeException(e); } });
            pretGabim(() -> new KerkeseMisioni(1, 1, 2, "USHQIM", 1, 24, 5, -1));
            var paStok = new KerkeseMisioni(9, 1, 2, "USHQIM", Long.MAX_VALUE, 24, 10);
            var refuzuar = PlanifikimMisioneve.mePrioritet(graf, plan, anije, 7, List.of(paStok));
            kontrollo(refuzuar.arsyetEShtyrjes().containsKey(1_000_009), "Pa stok");
            kontrollo(refuzuar.sasiaCaktuar() <= orig.sasiaCaktuar() + 1, "Pa furnizim imagjinar");
            // Ne graf dinamik te njejtat kerkesa rishqyrtohen pas ngjarjes.
            var kon = new RiplanifikimSelektiv(graf, anije, 7, 2, kerkesat);
            kontrollo(kon.misionet().misionet().size() == orig.misionet().size() + 1, "Inicializimi");
        } finally { Files.deleteIfExists(skedar); }
        testoRiplanifikiminJashtePlanit();
        testoPrioritetinEksplicit();
        System.out.println("OK: " + teste + "/" + teste + " teste per misionet e jashtme");
    }
    private static void testoPrioritetinEksplicit() {
        Graf g = new Graf();
        for (int i = 1; i <= 3; i++) {
            g.shtoPlanet(new Planet(i, i, 0, 100, 5, 5, 5));
            g.shtoResurs(new ResursPlanet(i, "USHQIM", 0, 0, i == 1 ? 10 : 0, 100));
        }
        g.shtoRruge(new Rruge(1,1,2,1,1,1,0,100,1,true));
        g.shtoRruge(new Rruge(2,1,3,1,1,1,0,100,1,true));
        Anije a = new Anije(1,1,10,10,10,1,0,1,1,Set.of("USHQIM"));
        var k1 = new KerkeseMisioni(1,1,2,"USHQIM",10,24,5,0);
        var k2 = new KerkeseMisioni(2,1,3,"USHQIM",10,24,5,10);
        var plan = ShperndarjeGreedy.meUrgjence(g,1,0);
        var rezultat = PlanifikimMisioneve.mePrioritet(g,plan,List.of(a),1,List.of(k1,k2));
        kontrollo(rezultat.caktimet().size() == 1 && rezultat.caktimet().getFirst().mision().id() == 1_000_002,
                "Prioriteti i larte rezervon stokun para kerkeses se pare me prioritet te ulet");
        kontrollo(rezultat.arsyetEShtyrjes().containsKey(1_000_001)
                && rezultat.caktimet().getFirst().mision().prioriteti() == 10, "Prioriteti bartet ne misionin e caktuar");
        var sim = SimulimEkzekutimi.ekzekutoIntegruar(g,List.of(a),1,0,Knapsack.dp(List.of(),0),
                List.of(k1,k2),List.of(),3);
        kontrollo(sim.ekzekutimi().stokuFinal().get("3:USHQIM") == 10
                && sim.ekzekutimi().stokuFinal().get("2:USHQIM") == 0,
                "Prioriteti eksplicit ruhet gjate sinkronizimit kronologjik");
    }
    private static void testoRiplanifikiminJashtePlanit() {
        Graf g = new Graf();
        for (int i = 1; i <= 3; i++) {
            g.shtoPlanet(new Planet(i, i * 10, 0, 100, 5, 5, 5));
            g.shtoResurs(new ResursPlanet(i, "USHQIM", 0, 0, i == 1 ? 100 : 0, 200));
        }
        g.shtoRruge(new Rruge(1, 1, 2, 10, 10, 5, .01, 100, .99, true));
        g.shtoRruge(new Rruge(2, 1, 3, 10, 10, 5, .01, 100, .99, true));
        g.shtoRruge(new Rruge(3, 3, 2, 10, 10, 5, .01, 100, .99, true));
        g.shtoRruge(new Rruge(4, 2, 1, 10, 10, 5, .01, 100, .99, true));
        Anije a = new Anije(1, 1, 100, 100, 100, 1, 0, 1, 1, Set.of("USHQIM"));
        var k = new KerkeseMisioni(1, 1, 2, "USHQIM", 5, 100, 5);
        var p = new RiplanifikimSelektiv(g, List.of(a), 1, 0, List.of(k));
        var plan = p.shperndarja();
        kontrollo(plan.planet().isEmpty(), "Pa transferime automatike");
        kontrollo(p.misionet().caktimet().get(0).mision().transferimi().idRrugeve().equals(List.of(1)), "Rruga fillestare");
        var paprekur = p.misionet();
        var raport = p.perpuno(NgjarjeGalaktike.blloko(4));
        kontrollo(!raport.resurseRillogaritur() && !raport.misioneRillogaritur() && p.misionet() == paprekur, "Skaj i paperdorur");
        raport = p.perpuno(NgjarjeGalaktike.blloko(1));
        kontrollo(!raport.resurseRillogaritur() && p.shperndarja() == plan, "Ruaj planin e resurseve");
        kontrollo(raport.misioneRillogaritur() && raport.misioneNdryshuara().contains(1_000_001), "Invalidim i misionit te jashtem");
        kontrollo(p.misionet().caktimet().size() == 1 && p.misionet().caktimet().get(0).mision().transferimi().idRrugeve().equals(List.of(2, 3)), "Rruge alternative");
        VleresimCivilizimi.llogarit(p.gjendjaGrafit(), List.of(), Knapsack.dp(List.of(), 0), p.shperndarja(), p.misionet());
        raport = p.perpuno(NgjarjeGalaktike.perditeso(new Rruge(2, 1, 3, 10, 10, 5, .01, 4, .99, true)));
        kontrollo(!raport.resurseRillogaritur() && raport.misioneRillogaritur(), "Ulje kapaciteti");
        kontrollo(p.misionet().caktimet().isEmpty() && p.misionet().arsyetEShtyrjes().containsKey(1_000_001), "Kapacitet i pamjaftueshem");
        raport = p.perpuno(NgjarjeGalaktike.blloko(2));
        kontrollo(raport.misioneRillogaritur() && !raport.resurseRillogaritur(), "Edhe misioni i shtyre rishqyrtohet");
        kontrollo(p.misionet().arsyetEShtyrjes().get(1_000_001).equals("Nuk ekziston rruge aktive"), "Pa rruge alternative");
        VleresimCivilizimi.llogarit(p.gjendjaGrafit(), List.of(), Knapsack.dp(List.of(), 0), p.shperndarja(), p.misionet());
        raport = p.perpuno(NgjarjeGalaktike.hap(1));
        kontrollo(raport.misioneRillogaritur() && p.misionet().caktimet().size() == 1, "Rihapja rikthen misionin");
    }
}
