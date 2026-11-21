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
        Graf graf = LexuesIDhenave.lexo(Path.of("data/test5"));
        List<Anije> anije = LexuesAnijesh.lexo(Path.of("data/test5/anijet.csv"), graf);
        var plan = ShperndarjeGreedy.meUrgjence(graf, 7, 2);
        var orig = PlanifikimMisioneve.mePrioritet(graf, plan, anije, 7);
        var bosh = PlanifikimMisioneve.mePrioritet(graf, plan, anije, 7, List.of());
        kontrollo(orig.equals(bosh), "Regresion pa kerkesa");
        Path skedar = Files.createTempFile("misione-", ".csv");
        try {
            Files.writeString(skedar, "id,nga,te,lloji,sasia,afatiOre\n1,1,2,USHQIM,1,24\n");
            var kerkesat = LexuesKerkesashMisioni.lexo(skedar, graf);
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
            pretGabim(() -> menaxher.shtoMisionUrgjent(kerkesat.get(0)));
            pretGabim(() -> PlanifikimMisioneve.mePrioritet(graf, plan, anije, 7,
                    List.of(kerkesat.get(0), kerkesat.get(0))));
            Files.writeString(skedar, "id,nga,te,lloji,sasia,afatiOre\n1,999,2,USHQIM,1,24\n");
            pretGabim(() -> {
                try { LexuesKerkesashMisioni.lexo(skedar, graf); }
                catch (java.io.IOException e) { throw new RuntimeException(e); }
            });
            Files.writeString(skedar, "id,nga,te,lloji,sasia,afatiOre\n1,1,2,USHQIM,1,24\n1,1,2,USHQIM,2,24\n");
            pretGabim(() -> {
                try { LexuesKerkesashMisioni.lexo(skedar, graf); }
                catch (java.io.IOException e) { throw new RuntimeException(e); }
            });
            var paStok = new KerkeseMisioni(9, 1, 2, "USHQIM", Long.MAX_VALUE, 24, 10);
            var refuzuar = PlanifikimMisioneve.mePrioritet(graf, plan, anije, 7, List.of(paStok));
            kontrollo(refuzuar.arsyetEShtyrjes().containsKey(1_000_009), "Pa stok");
            kontrollo(refuzuar.sasiaCaktuar() <= orig.sasiaCaktuar() + 1, "Pa furnizim imagjinar");
            // Ne graf dinamik te njejtat kerkesa rishqyrtohen pas ngjarjes.
            var kon = new RiplanifikimSelektiv(graf, anije, 7, 2, kerkesat);
            kontrollo(kon.misionet().misionet().size() == orig.misionet().size() + 1, "Inicializimi");
        } finally { Files.deleteIfExists(skedar); }
        System.out.println("OK: " + teste + "/" + teste + " teste per misionet e jashtme");
    }
}
