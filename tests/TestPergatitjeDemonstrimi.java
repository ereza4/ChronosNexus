import java.nio.file.Path;

/** Kontrollon pergatitjen e perbashket pa prekur algoritmet ekzistuese. */
public final class TestPergatitjeDemonstrimi {
    private TestPergatitjeDemonstrimi() { }
    public static void main(String[] args) throws Exception {
        var r = PergatitjeDemonstrimi.lexoDhePlanifiko(Path.of("data", "test5"));
        if (r.graf().planetet().size() != 5) throw new AssertionError("Graf i gabuar");
        if (r.anijet().size() != 7) throw new AssertionError("Flote e gabuar");
        if (r.plani().caktimet().size() != 5) throw new AssertionError("Caktime te gabuara");
        if (r.plani().sasiaCaktuar() != 560) throw new AssertionError("Sasi e gabuar");
        var t = PergatitjeDemonstrimi.lexoDhePlanifiko(Path.of("data", "test5"));
        if (t.graf() == r.graf()) throw new AssertionError("Gjendje e ndare mes demonstrimeve");
        System.out.println("TE GJITHA TESTET E PERGATITJES KALUAN: 5/5");
    }
}
