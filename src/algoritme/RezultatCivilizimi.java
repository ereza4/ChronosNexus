package algoritme;

/**
 * Tregues te PLANIT, jo statistika te dergesave/misioneve te kryera.
 * Raporti i mbulimit ka vlere ne [0,1], ndersa sasite jane ne njesi resursi.
 */
public record RezultatCivilizimi(
        long mungesaParashikuar,
        long sasiaTransferimeveNePlan,
        long sasiaMeAnijeTeCaktuar,
        long mungesaPasPlaneve,
        long mungesaPasCaktimeve,
        int misioneGjithsej,
        int misioneCaktuar,
        int misioneShtyra,
        int projekteZgjedhura,
        double distancaEPlanifikuar,
        double karburantiIPlanifikuar,
        double kostoOperativeEPlanifikuar,
        double riskMesatarIPonderuar,
        double mbulimiIPopullsise,
        double siguriaEResurseve,
        double potencialiIInfrastruktures,
        double realizueshmeriaEMisioneve,
        double progresiShkencor,
        double zgjerimiTerritorial,
        double penalitetiIRiskut,
        double penalitetiIKostos,
        double penalitetiIKarburantit,
        double civilizationScore) {

    public RezultatCivilizimi {
        if (mungesaParashikuar < 0 || sasiaTransferimeveNePlan < 0
                || sasiaMeAnijeTeCaktuar < 0 || mungesaPasPlaneve < 0
                || mungesaPasCaktimeve < 0 || misioneGjithsej < 0
                || misioneCaktuar < 0 || misioneShtyra < 0 || projekteZgjedhura < 0
                || misioneGjithsej != misioneCaktuar + misioneShtyra
                || !pozitivFundem(distancaEPlanifikuar)
                || !pozitivFundem(karburantiIPlanifikuar)
                || !pozitivFundem(kostoOperativeEPlanifikuar)) {
            throw new IllegalArgumentException("Statistika te pavlefshme te planit");
        }
        for (double v : new double[] {riskMesatarIPonderuar, mbulimiIPopullsise,
                siguriaEResurseve, potencialiIInfrastruktures, realizueshmeriaEMisioneve,
                progresiShkencor, zgjerimiTerritorial, penalitetiIRiskut,
                penalitetiIKostos, penalitetiIKarburantit}) {
            if (!Double.isFinite(v) || v < 0 || v > 1 + 1e-10) {
                throw new IllegalArgumentException("Tregues i panormalizuar i planit");
            }
        }
        if (!Double.isFinite(civilizationScore) || civilizationScore < 0
                || civilizationScore > 100 + 1e-10) {
            throw new IllegalArgumentException("CivilizationScore duhet te jete ne [0,100]");
        }
    }

    private static boolean pozitivFundem(double v) {
        return Double.isFinite(v) && v >= 0;
    }
}
