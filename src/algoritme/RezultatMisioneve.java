package algoritme;

import java.util.List;
import java.util.Map;
import model.CaktimMisioni;
import model.Mision;

/** Misionet e caktuara dhe ato qe duhen rishqyrtuar, pa ekzekutim fizik. */
public record RezultatMisioneve(String varianti, List<Mision> misionet,
        List<CaktimMisioni> caktimet, Map<Integer, String> arsyetEShtyrjes) {
    public RezultatMisioneve {
        if (varianti == null || varianti.isBlank() || misionet == null
                || caktimet == null || arsyetEShtyrjes == null) {
            throw new IllegalArgumentException("Rezultat i pavlefshem");
        }
        misionet = List.copyOf(misionet);
        caktimet = List.copyOf(caktimet);
        arsyetEShtyrjes = Map.copyOf(arsyetEShtyrjes);
        if (misionet.size() != caktimet.size() + arsyetEShtyrjes.size()) {
            throw new IllegalArgumentException("Cdo mision duhet te kete nje vendim");
        }
    }

    public long sasiaCaktuar() {
        long shuma = 0;
        for (CaktimMisioni c : caktimet) {
            shuma = Math.addExact(shuma, c.mision().transferimi().sasia());
        }
        return shuma;
    }

    public long sasiaShtyre() {
        long shuma = 0;
        for (Mision m : misionet) {
            if (arsyetEShtyrjes.containsKey(m.id())) {
                shuma = Math.addExact(shuma, m.transferimi().sasia());
            }
        }
        return shuma;
    }
}
