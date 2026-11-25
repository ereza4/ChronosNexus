package algoritme;

import java.util.List;
import java.util.Map;
import model.ParashikimResursi;
import model.PlanTransferimi;

/** Rezervime VETEM ne plan; grafi dhe stoku real mbeten te pandryshuar. */
public record RezultatShperndarjeje(
        String varianti,
        List<ParashikimResursi> parashikimet,
        List<PlanTransferimi> planet,
        Map<String, Long> mungesaPaMbuluara,
        Map<String, Long> stokRezervuar,
        Map<Integer, Long> kapacitetRezervuar,
        int kerkimeDijkstra, long nyjeEksploruara, long kandidateVleresuar, long furnizuesArritshem) {
    public RezultatShperndarjeje(String varianti, List<ParashikimResursi> parashikimet,
            List<PlanTransferimi> planet, Map<String, Long> mungesaPaMbuluara,
            Map<String, Long> stokRezervuar, Map<Integer, Long> kapacitetRezervuar, int kerkimeDijkstra) {
        this(varianti, parashikimet, planet, mungesaPaMbuluara, stokRezervuar, kapacitetRezervuar, kerkimeDijkstra, 0, 0, 0);
    }
    public RezultatShperndarjeje {
        parashikimet = List.copyOf(parashikimet);
        planet = List.copyOf(planet);
        mungesaPaMbuluara = Map.copyOf(mungesaPaMbuluara);
        stokRezervuar = Map.copyOf(stokRezervuar);
        kapacitetRezervuar = Map.copyOf(kapacitetRezervuar);
    }

    public long sasiaPlanifikuar() {
        return planet.stream().mapToLong(PlanTransferimi::sasia).sum();
    }

    public long mungesaTotale() {
        return mungesaPaMbuluara.values().stream().mapToLong(Long::longValue).sum();
    }
}
