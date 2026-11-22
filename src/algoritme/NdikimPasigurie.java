package algoritme;

/** Ndikim i paracaktuar i pasigurise per nje mision; vonesa nuk mund te jete negative. */
public record NdikimPasigurie(double vonesaOre, boolean deshton) {
    public static final NdikimPasigurie PA_NDIKIM = new NdikimPasigurie(0, false);

    public NdikimPasigurie {
        if (!Double.isFinite(vonesaOre) || vonesaOre < 0)
            throw new IllegalArgumentException("Vonesa e pavlefshme");
    }
}
