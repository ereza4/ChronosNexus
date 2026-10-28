package model;

/** Te dhenat baze te nje planeti. */
public record Planet(
        int id,
        double x,
        double y,
        long popullsia,
        int teknologjia,
        int mbrojtja,
        int rendesiaStrategjike) {

    public Planet {
        if (id <= 0) {
            throw new IllegalArgumentException("ID e planetit duhet te jete pozitive");
        }
        if (!Double.isFinite(x) || !Double.isFinite(y)) {
            throw new IllegalArgumentException("Koordinatat duhet te jene numra te fundme");
        }
        if (popullsia < 0) {
            throw new IllegalArgumentException("Popullsia nuk mund te jete negative");
        }
        if (teknologjia < 0 || teknologjia > 10
                || mbrojtja < 0 || mbrojtja > 10
                || rendesiaStrategjike < 0 || rendesiaStrategjike > 10) {
            throw new IllegalArgumentException("Teknologjia, mbrojtja dhe rendesia duhet te jene 0..10");
        }
    }
}
