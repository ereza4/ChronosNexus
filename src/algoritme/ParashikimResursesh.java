package algoritme;

import graf.Graf;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import model.ParashikimResursi;
import model.ResursPlanet;

/** Parashikim linear per H dite, me ritme konstante prodhimi dhe konsumi. */
public final class ParashikimResursesh {
    private ParashikimResursesh() { }

    public static List<ParashikimResursi> llogarit(Graf graf, int horizontDite, int diteRezerve) {
        Objects.requireNonNull(graf, "Grafi nuk mund te jete null");
        if (horizontDite <= 0 || diteRezerve < 0) {
            throw new IllegalArgumentException("Horizonti duhet > 0; ditet e rezerves >= 0");
        }
        List<ParashikimResursi> rezultati = new ArrayList<>();
        for (ResursPlanet r : graf.resurset()) {
            try {
                long siguria = Math.multiplyExact(r.konsumiDitor(), diteRezerve);
                long ndryshimi = Math.subtractExact(r.prodhimiDitor(), r.konsumiDitor());
                long fundi = Math.addExact(r.stoku(), Math.multiplyExact(horizontDite, ndryshimi));
                long mungesa = fundi >= siguria ? 0 : Math.subtractExact(siguria, fundi);
                long shpenzimiNeto = ndryshimi < 0 ? -ndryshimi : 0;
                double deriTeRezerva = r.stoku() <= siguria ? 0.0
                        : shpenzimiNeto == 0 ? Double.POSITIVE_INFINITY
                        : (r.stoku() - (double) siguria) / shpenzimiNeto;
                double deriTeZero = shpenzimiNeto == 0 ? Double.POSITIVE_INFINITY
                        : r.stoku() / (double) shpenzimiNeto;
                rezultati.add(new ParashikimResursi(r, siguria, fundi, mungesa,
                        deriTeRezerva, deriTeZero));
            } catch (ArithmeticException gabimi) {
                throw new IllegalArgumentException("Tejkalim i kufirit long per planetin "
                        + r.idPlaneti() + " / " + r.lloji(), gabimi);
            }
        }
        return List.copyOf(rezultati);
    }
}
