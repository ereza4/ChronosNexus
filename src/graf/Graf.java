package graf;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import model.Planet;
import model.ResursPlanet;
import model.Rruge;

/** Graf i drejtuar, i ruajtur me lista fqinjesie. */
public class Graf {
    private final Map<Integer, Planet> planetet = new LinkedHashMap<>();
    private final Map<Integer, Rruge> rruget = new LinkedHashMap<>();
    private final Map<Integer, List<Rruge>> daljet = new HashMap<>();
    private final Map<String, ResursPlanet> resurset = new LinkedHashMap<>();

    private Dijkstra.Indeks indeksDijkstra;
    synchronized Dijkstra.Indeks indeksDijkstra() {
        if (indeksDijkstra == null) indeksDijkstra = new Dijkstra.Indeks(this);
        return indeksDijkstra;
    }

    public void shtoPlanet(Planet planet) {
        if (planetet.containsKey(planet.id())) {
            throw new IllegalArgumentException("ID e planetit e perseritur: " + planet.id());
        }
        planetet.put(planet.id(), planet);
        daljet.put(planet.id(), new ArrayList<>());
        indeksDijkstra = null;
    }

    public void shtoRruge(Rruge rruge) {
        if (rruget.containsKey(rruge.id())) {
            throw new IllegalArgumentException("ID e rruges e perseritur: " + rruge.id());
        }
        if (!planetet.containsKey(rruge.nga()) || !planetet.containsKey(rruge.te())) {
            throw new IllegalArgumentException("Rruga " + rruge.id() + " referon planet qe nuk ekziston");
        }
        rruget.put(rruge.id(), rruge);
        daljet.get(rruge.nga()).add(rruge);
        indeksDijkstra = null;
    }

    public void shtoResurs(ResursPlanet resurs) {
        if (!planetet.containsKey(resurs.idPlaneti())) {
            throw new IllegalArgumentException("Resursi referon planet qe nuk ekziston: " + resurs.idPlaneti());
        }
        String celesi = resurs.idPlaneti() + ":" + resurs.lloji();
        if (resurset.containsKey(celesi)) {
            throw new IllegalArgumentException("Resurs i perseritur per planetin: " + celesi);
        }
        resurset.put(celesi, resurs);
    }

    public Planet gjejPlanet(int id) {
        return planetet.get(id);
    }

    /** Kerkim sipas ID-se, O(1) mesatarisht; kthen null kur mungon. */
    public Rruge gjejRruge(int id) { return rruget.get(id); }

    public Collection<Planet> planetet() {
        return Collections.unmodifiableCollection(planetet.values());
    }

    public Collection<Rruge> rruget() {
        return Collections.unmodifiableCollection(rruget.values());
    }

    public Collection<ResursPlanet> resurset() {
        return Collections.unmodifiableCollection(resurset.values());
    }

    /** Kthen edhe rruget e bllokuara; filtrimi i tyre behet gjate kerkeses se rruges. */
    public List<Rruge> rrugetNga(int idPlaneti) {
        if (!planetet.containsKey(idPlaneti)) {
            throw new IllegalArgumentException("Planet i panjohur: " + idPlaneti);
        }
        return Collections.unmodifiableList(daljet.get(idPlaneti));
    }

    public ResursPlanet gjejResurs(int idPlaneti, String lloji) {
        return resurset.get(idPlaneti + ":" + lloji.trim().toUpperCase(java.util.Locale.ROOT));
    }

    public int numriPlanetave() { return planetet.size(); }
    public int numriRrugeve() { return rruget.size(); }
    public int numriResurseve() { return resurset.size(); }
}
