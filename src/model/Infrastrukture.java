package model;

/** Nje projekt ndertimi qe mund te zgjidhet maksimumi nje here. */
public record Infrastrukture(
        int id,
        int planetId,
        String emri,
        int kosto,
        int ndikimResurse,
        int ndikimPopullsi,
        int ndikimEnergji,
        int vleraStrategjike,
        int kohaNdertimit) {

    public Infrastrukture {
        if (id <= 0 || planetId <= 0) {
            throw new IllegalArgumentException("ID-te duhet te jene pozitive");
        }
        if (emri == null || emri.isBlank()) {
            throw new IllegalArgumentException("Emri i projektit nuk mund te jete bosh");
        }
        emri = emri.strip();
        if (kosto <= 0) {
            throw new IllegalArgumentException("Kostoja e projektit duhet te jete > 0");
        }
        if (kohaNdertimit < 0) {
            throw new IllegalArgumentException("Koha e ndertimit nuk mund te jete negative");
        }
        kontrolloNdikimin(ndikimResurse, "ndikimResurse");
        kontrolloNdikimin(ndikimPopullsi, "ndikimPopullsi");
        kontrolloNdikimin(ndikimEnergji, "ndikimEnergji");
        kontrolloNdikimin(vleraStrategjike, "vleraStrategjike");
    }

    private static void kontrolloNdikimin(int numer, String emri) {
        if (numer < 0 || numer > 100) {
            throw new IllegalArgumentException(emri + " duhet te jete ne [0,100]");
        }
    }

    /**
     * Vlera me shkalle 10: 4*resurse + 3*strategjike + 2*popullsi + 1*energji.
     * Vlera e lexueshme = pike10()/10.0, pra ne [0,100].
     * Llogaritja me numra te plote shmang gabimet e krahasimit me double.
     */
    public int pike10() {
        return 4 * ndikimResurse + 3 * vleraStrategjike
                + 2 * ndikimPopullsi + ndikimEnergji;
    }
}
