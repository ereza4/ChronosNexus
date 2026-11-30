package model;

/** Nje lidhje e drejtuar nga planeti 'nga' te planeti 'te'. */
public record Rruge(
        int id,
        int nga,
        int te,
        double distanca,
        double koha,
        double karburanti,
        double rreziku,
        long kapaciteti,
        double besueshmeria,
        boolean disponueshme, boolean wormhole) {
    public Rruge(int id, int nga, int te, double distanca, double koha, double karburanti,
            double rreziku, long kapaciteti, double besueshmeria, boolean disponueshme) {
        this(id, nga, te, distanca, koha, karburanti, rreziku, kapaciteti, besueshmeria, disponueshme, false);
    }

    public Rruge {
        if (id <= 0 || nga <= 0 || te <= 0) {
            throw new IllegalArgumentException("ID-te e rruges dhe planeteve duhet te jene pozitive");
        }
        if (nga == te) {
            throw new IllegalArgumentException("Rruga nuk mund te lidhe planetin me vetveten");
        }
        if (!Double.isFinite(distanca) || distanca <= 0
                || !Double.isFinite(koha) || koha <= 0
                || !Double.isFinite(karburanti) || karburanti < 0) {
            throw new IllegalArgumentException("Distanca/koha duhet te jene > 0; karburanti >= 0");
        }
        if (!Double.isFinite(rreziku) || rreziku < 0 || rreziku > 1
                || !Double.isFinite(besueshmeria) || besueshmeria < 0 || besueshmeria > 1) {
            throw new IllegalArgumentException("Rreziku dhe besueshmeria duhet te jene ne [0,1]");
        }
        if (kapaciteti <= 0) {
            throw new IllegalArgumentException("Kapaciteti i rruges duhet te jete > 0");
        }
    }
}
