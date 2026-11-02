package graf;

import java.util.List;

/**
 * Rruga e gjetur dhe matjet e saj. Nese rruga nuk ekziston,
 * planetet/idRrugeve jane bosh dhe kostoja eshte +Infinity.
 */
public record RezultatRruge(
        List<Integer> planetet,
        List<Integer> idRrugeve,
        double kosto,
        double distanca,
        double koha,
        double karburanti,
        double besueshmeria,
        int nyjeEksploruara) {

    public RezultatRruge {
        planetet = List.copyOf(planetet);
        idRrugeve = List.copyOf(idRrugeve);
    }

    public boolean uGjet() {
        return !planetet.isEmpty();
    }

    public static RezultatRruge paRruge(int nyjeEksploruara) {
        return new RezultatRruge(List.of(), List.of(),
                Double.POSITIVE_INFINITY, 0, 0, 0, 0, nyjeEksploruara);
    }
}
