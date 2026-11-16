package model;

/** Parashikimi matematik, jo stoku fizik pas dergesave. */
public record ParashikimResursi(
        ResursPlanet resurs,
        long rezervaSigurise,
        long stokuFund,
        long mungesa,
        double diteDeriNenRezerve,
        double diteDeriPaStok) {
    public ParashikimResursi {
        if (resurs == null || rezervaSigurise < 0 || mungesa < 0
                || Double.isNaN(diteDeriNenRezerve) || diteDeriNenRezerve < 0
                || Double.isNaN(diteDeriPaStok) || diteDeriPaStok < 0) {
            throw new IllegalArgumentException("Parashikim i pavlefshem");
        }
    }

    public String celesi() {
        return resurs.idPlaneti() + ":" + resurs.lloji();
    }
}
