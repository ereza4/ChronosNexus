
import algoritme.LexuesAnijesh;
import algoritme.MenaxhimVendndodhjesh;
import algoritme.RiplanifikimSelektiv;
import graf.LexuesIDhenave;
import java.nio.file.Path;
import java.util.List;
import model.Planet;
import model.ResursPlanet;
import model.Rruge;

/** Demonstrim i kolonive, stacioneve dhe ndryshimit te popullsise. */
public final class Faza11Main {
    private Faza11Main() { }
    public static void main(String[] args) throws Exception {
        Path dosja = args.length > 0 ? Path.of(args[0]) : Path.of("data", "test5");
        var graf = LexuesIDhenave.lexo(dosja);
        var anijet = LexuesAnijesh.lexo(dosja.resolve("anijet.csv"), graf);
        var kontrollues = new RiplanifikimSelektiv(graf, anijet, 7, 2);
        var menaxhues = new MenaxhimVendndodhjesh(kontrollues);
        long vjeter = kontrollues.gjendjaGrafit().gjejPlanet(1).popullsia();
        menaxhues.ndryshoPopullsi(1, Math.addExact(vjeter, 100));
        menaxhues.shtoVendndodhje(new Planet(1001, 100, 100, 200, 2, 2, 4),
                MenaxhimVendndodhjesh.Lloji.KOLONI,
                List.of(new ResursPlanet(1001, "USHQIM", 2, 1, 40, 200)), List.of());
        menaxhues.shtoVendndodhje(new Planet(1002, 101, 101, 0, 2, 2, 3),
                MenaxhimVendndodhjesh.Lloji.STACION, List.of(), List.of());
        System.out.println("Popullsia e planetit 1: " + kontrollues.gjendjaGrafit().gjejPlanet(1).popullsia());
        System.out.println("Nyje gjithsej: " + kontrollues.gjendjaGrafit().numriPlanetave());
        System.out.println("1001=" + menaxhues.lloji(1001) + " 1002=" + menaxhues.lloji(1002));
        System.out.println("KUFIZIM: Shembull ne memorie; stacioni nuk ka popullsi dhe nuk ka ngjarje CSV te kesaj faze.");
    }
}
