package algoritme;

import graf.Graf;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import model.Planet;
import model.ResursPlanet;
import model.Rruge;

/** Klasifikim minimal i nyjeve, pa ndryshuar kontraten ekzistuese te Planet. */
public final class MenaxhimVendndodhjesh {
    public enum Lloji { PLANET, KOLONI, STACION }
    private final RiplanifikimSelektiv kontrollues;
    private final Map<Integer, Lloji> llojet = new HashMap<>();

    public MenaxhimVendndodhjesh(RiplanifikimSelektiv kontrollues) {
        this.kontrollues = Objects.requireNonNull(kontrollues, "Kontrolluesi mungon");
        for (Planet p : kontrollues.gjendjaGrafit().planetet()) llojet.put(p.id(), Lloji.PLANET);
    }

    public Lloji lloji(int id) {
        Lloji r = llojet.get(id);
        if (r == null) throw new IllegalArgumentException("Vendndodhje e panjohur: " + id);
        return r;
    }

    /** Ndryshimi i popullsise nuk prek topologjine as resurset per capita: nuk riplanifikon. */
    public void ndryshoPopullsi(int id, long popullsia) {
        if (popullsia < 0) throw new IllegalArgumentException("Popullsia negative");
        Graf origjinal = kontrollues.gjendjaGrafit();
        Planet p = origjinal.gjejPlanet(id);
        if (p == null) throw new IllegalArgumentException("Vendndodhje e panjohur");
        if (lloji(id) == Lloji.STACION && popullsia != 0)
            throw new IllegalArgumentException("Stacioni nuk ka popullsi civile ne kete model");
        if (p.popullsia() == popullsia) return;
        Planet ri = new Planet(p.id(), p.x(), p.y(), popullsia,
                p.teknologjia(), p.mbrojtja(), p.rendesiaStrategjike());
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
        Graf iRi = kopjo(origjinal, nyja, resurset, lidhjet);
        boolean rrugeAktive = lidhjet.stream().anyMatch(Rruge::disponueshme);
        kontrollues.perditesoVendndodhjet(iRi, true, rrugeAktive);
        llojet.put(nyja.id(), lloji);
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
