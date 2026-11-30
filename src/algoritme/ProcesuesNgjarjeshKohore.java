package algoritme;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import model.NgjarjeKohore;

/** Aplikon ngjarje kronologjikisht duke riperdorur politiken e Fazes 6. */
public final class ProcesuesNgjarjeshKohore {
    private ProcesuesNgjarjeshKohore() { }

    public record Hapi(double ora, String tipi, boolean resurseRillogaritur,
            boolean misioneRillogaritur, int cacheInvaliduar, long sasiaCaktuarPas) { }

    public static List<Hapi> perpuno(RiplanifikimSelektiv kontrollues, List<NgjarjeKohore> ngjarjet) {
        Objects.requireNonNull(kontrollues, "Kontrolluesi mungon");
        Objects.requireNonNull(ngjarjet, "Ngjarjet mungojne");
        List<Hapi> raport = new ArrayList<>();
        var vendndodhjet = new MenaxhimVendndodhjesh(kontrollues);
        double oraFundit = -1;
        for (NgjarjeKohore n : ngjarjet) {
            Objects.requireNonNull(n, "Ngjarja mungon");
            if (n.ora() < oraFundit) throw new IllegalArgumentException("Ngjarjet nuk jane kronologjike");
            oraFundit = n.ora();
            if (n.misionUrgjent() != null) {
                var m = kontrollues.shtoMisionUrgjent(n.misionUrgjent());
                raport.add(new Hapi(n.ora(), n.tipi(), false, true, 0, m.sasiaCaktuar()));
            } else if (n.vendndodhje() != null) {
                int para = kontrollues.statistikaCache().hyrjeNeCache();
                vendndodhjet.apliko(n.vendndodhje());
                boolean shtim = n.vendndodhje() instanceof NgjarjeKohore.VendndodhjeRe;
                raport.add(new Hapi(n.ora(), n.tipi(), shtim, shtim,
                        para - kontrollues.statistikaCache().hyrjeNeCache(), kontrollues.misionet().sasiaCaktuar()));
            } else {
                var r = kontrollues.perpuno(n.ndryshim());
                raport.add(new Hapi(n.ora(), n.tipi(), r.resurseRillogaritur(),
                        r.misioneRillogaritur(), r.cacheInvaliduar(), r.sasiaCaktuarPas()));
            }
        }
        return List.copyOf(raport);
    }
}
