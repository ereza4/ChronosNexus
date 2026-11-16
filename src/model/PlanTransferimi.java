package model;

import java.util.List;

/** KERKESE paraprake: asnje anije nuk eshte caktuar dhe asgje nuk eshte derguar. */
public record PlanTransferimi(
        int nga, int te, String lloji, long sasia,
        List<Integer> planetet, List<Integer> idRrugeve,
        double kostoRruges, double kohaOre, double besueshmeria) {
    public PlanTransferimi {
        if (nga <= 0 || te <= 0 || nga == te || lloji == null || lloji.isBlank()
                || sasia <= 0 || planetet == null || idRrugeve == null
                || planetet.size() < 2 || idRrugeve.size() != planetet.size() - 1
                || planetet.get(0) != nga || planetet.get(planetet.size() - 1) != te
                || !Double.isFinite(kostoRruges) || kostoRruges < 0
                || !Double.isFinite(kohaOre) || kohaOre < 0
                || !Double.isFinite(besueshmeria) || besueshmeria < 0 || besueshmeria > 1) {
            throw new IllegalArgumentException("Plan transferimi i pavlefshem");
        }
        planetet = List.copyOf(planetet);
        idRrugeve = List.copyOf(idRrugeve);
    }
}
