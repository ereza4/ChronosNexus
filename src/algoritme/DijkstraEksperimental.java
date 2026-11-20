package algoritme;
import graf.Graf;
import graf.RezultatRruge;
import model.Rruge;
import java.util.*;

/** Dy variante identike te Dijkstra; ndryshon vetem ndalimi i hershem. */
public final class DijkstraEksperimental {
    private record Gjendje(int id, double kosto) {}
    private DijkstraEksperimental() {}
    public static RezultatRruge kerko(Graf graf, int nga, int te, KostoRruges.Profili profil, boolean hershem) {
        Objects.requireNonNull(graf); Objects.requireNonNull(profil);
        if (graf.gjejPlanet(nga) == null || graf.gjejPlanet(te) == null) throw new IllegalArgumentException("Planet i panjohur");
        Map<Integer,Double> d = new HashMap<>();
        Map<Integer,Rruge> para = new HashMap<>();
        Set<Integer> fiks = new HashSet<>();
        PriorityQueue<Gjendje> pq = new PriorityQueue<>(Comparator.comparingDouble(Gjendje::kosto).thenComparingInt(Gjendje::id));
        pq.add(new Gjendje(nga,0)); d.put(nga,0.0); int nyje=0;
        while (!pq.isEmpty()) {
            Gjendje x=pq.poll(); int u=x.id();
            if (!fiks.add(u)) continue;
            nyje++;
            if (hershem && u==te) break;
            for (Rruge r:graf.rrugetNga(u)) {
                if (!r.disponueshme()) continue;
                double nd=d.get(u)+KostoRruges.llogarit(r,profil);
                if (!fiks.contains(r.te()) && nd<d.getOrDefault(r.te(),Double.POSITIVE_INFINITY)) {
                    d.put(r.te(),nd); para.put(r.te(),r); pq.add(new Gjendje(r.te(),nd));
                }
            }
        }
        if (!fiks.contains(te)) return RezultatRruge.paRruge(nyje);
        List<Integer> ids=new ArrayList<>(), planets=new ArrayList<>();
        double dist=0,kohe=0,karburant=0,besim=1;
        int u=te; planets.add(u);
        while(u!=nga) {
            Rruge r=para.get(u); if (r==null) throw new IllegalStateException("Rruga nuk rindertohet");
            ids.add(r.id()); dist+=r.distanca(); kohe+=r.koha(); karburant+=r.karburanti(); besim*=r.besueshmeria();
            u=r.nga(); planets.add(u);
        }
        Collections.reverse(ids); Collections.reverse(planets);
        return new RezultatRruge(planets,ids,d.get(te),dist,kohe,karburant,besim,nyje);
    }
}
