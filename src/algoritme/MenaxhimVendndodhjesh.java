package algoritme;

import graf.Graf;
import java.util.List;
import java.util.Objects;
import model.Planet;
import model.NgjarjeKohore;
import model.ResursPlanet;
import model.Rruge;

/** Klasifikim dhe perditesim i nyjeve; tipi ruhet ne Planet. */
public final class MenaxhimVendndodhjesh {
    public enum Lloji { PLANET, KOLONI, STACION }
    private final RiplanifikimSelektiv kontrollues;

    public MenaxhimVendndodhjesh(RiplanifikimSelektiv kontrollues) {
        this.kontrollues = Objects.requireNonNull(kontrollues, "Kontrolluesi mungon");
    }

    public Lloji lloji(int id) {
        Planet p = kontrollues.lexoPlanet(id);
        if (p == null) throw new IllegalArgumentException("Vendndodhje e panjohur: " + id);
        return Lloji.valueOf(p.lloji().name());
    }

    /** Ndryshimi i popullsise nuk prek topologjine as resurset per capita: nuk riplanifikon. */
    public void ndryshoPopullsi(int id, long popullsia) {
        if (popullsia < 0) throw new IllegalArgumentException("Popullsia negative");
        Graf origjinal = kontrollues.gjendjaGrafit();
        Planet p = origjinal.gjejPlanet(id);
        if (p == null) throw new IllegalArgumentException("Vendndodhje e panjohur");
        if (p.lloji() == Planet.Lloji.STACION && popullsia != 0)
            throw new IllegalArgumentException("Stacioni nuk ka popullsi civile ne kete model");
        if (p.popullsia() == popullsia) return;
        Planet ri = new Planet(p.id(), p.x(), p.y(), popullsia,
                p.teknologjia(), p.mbrojtja(), p.rendesiaStrategjike(), p.lloji());
        Graf iRi = kopjo(origjinal, ri, List.of(), List.of());
        kontrollues.perditesoVendndodhjet(iRi, false, false);
    }

    /** Koloni/stacion i ri; lidhjet dhe resurset duhet t'i referohen nyjeve ekzistuese ose nyjes se re. */
    public void shtoVendndodhje(Planet nyja, Lloji lloji,
            List<ResursPlanet> resurset, List<Rruge> lidhjet) {
        Objects.requireNonNull(nyja, "Nyja mungon");
        Objects.requireNonNull(lloji, "Lloji mungon");
        Objects.requireNonNull(resurset, "Resurset mungojne");
        Objects.requireNonNull(lidhjet, "Lidhjet mungojne");
        if (lloji == Lloji.STACION && nyja.popullsia() != 0)
            throw new IllegalArgumentException("Stacioni ka popullsi zero ne kete model");
        Graf origjinal = kontrollues.gjendjaGrafit();
        if (origjinal.gjejPlanet(nyja.id()) != null)
            throw new IllegalArgumentException("ID ekzistuese e nyjes");
        for (ResursPlanet r : resurset) if (r.idPlaneti() != nyja.id())
            throw new IllegalArgumentException("Resursi nuk i perket nyjes se re");
        for (Rruge r : lidhjet) if (r.nga() != nyja.id() && r.te() != nyja.id())
            throw new IllegalArgumentException("Lidhja duhet te preke nyjen e re");
        Planet eTipizuar = new Planet(nyja.id(), nyja.x(), nyja.y(), nyja.popullsia(),
                nyja.teknologjia(), nyja.mbrojtja(), nyja.rendesiaStrategjike(), Planet.Lloji.valueOf(lloji.name()));
        Graf iRi = kopjo(origjinal, eTipizuar, resurset, lidhjet);
        boolean rrugeAktive = lidhjet.stream().anyMatch(Rruge::disponueshme);
        kontrollues.perditesoVendndodhjet(iRi, true, rrugeAktive);
    }

    void apliko(NgjarjeKohore.NdryshimVendndodhjeje ngjarja) {
        if (ngjarja instanceof NgjarjeKohore.Popullsi p)
            ndryshoPopullsi(p.idPlaneti(), p.popullsia());
        else if (ngjarja instanceof NgjarjeKohore.VendndodhjeRe v)
            shtoVendndodhje(v.nyja(), Lloji.valueOf(v.nyja().lloji().name()), v.resurset(), v.rruget());
        else throw new IllegalArgumentException("Ngjarje e panjohur vendndodhjeje");
    }

    private static Graf kopjo(Graf origjinal, Planet nyja, List<ResursPlanet> reja, List<Rruge> lidhjet) {
        Graf iRi = new Graf();
        boolean uZevendesua = false;
        for (Planet p : origjinal.planetet()) {
            if (p.id() == nyja.id()) { iRi.shtoPlanet(nyja); uZevendesua = true; }
            else iRi.shtoPlanet(p);
        }
        if (!uZevendesua) iRi.shtoPlanet(nyja);
        for (Rruge r : origjinal.rruget()) iRi.shtoRruge(r);
        for (Rruge r : lidhjet) iRi.shtoRruge(r);
        for (ResursPlanet r : origjinal.resurset()) iRi.shtoResurs(r);
        for (ResursPlanet r : reja) iRi.shtoResurs(r);
        return iRi;
    }
}
