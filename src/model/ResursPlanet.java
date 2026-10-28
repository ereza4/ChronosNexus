package model;

import java.util.Locale;

/** Gjendja e nje lloji resursi ne nje planet. */
public record ResursPlanet(
        int idPlaneti,
        String lloji,
        long prodhimiDitor,
        long konsumiDitor,
        long stoku,
        long kapacitetiMagazinimit) {

    public ResursPlanet {
        if (idPlaneti <= 0) {
            throw new IllegalArgumentException("ID e planetit duhet te jete pozitive");
        }
        if (lloji == null || lloji.isBlank()) {
            throw new IllegalArgumentException("Lloji i resursit nuk mund te jete bosh");
        }
        lloji = lloji.trim().toUpperCase(Locale.ROOT);
        if (prodhimiDitor < 0 || konsumiDitor < 0 || stoku < 0 || kapacitetiMagazinimit < 0) {
            throw new IllegalArgumentException("Sasite e resurseve nuk mund te jene negative");
        }
        if (stoku > kapacitetiMagazinimit) {
            throw new IllegalArgumentException("Stoku nuk mund te kaloje kapacitetin e magazinimit");
        }
    }
}
