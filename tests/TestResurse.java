import graf.Dijkstra;
import algoritme.KostoRruges;
import java.util.Map;
import algoritme.ParashikimResursesh;
import algoritme.ShperndarjeGreedy.RezultatShperndarjeje;
import algoritme.ShperndarjeGreedy;
import graf.Graf;
import graf.LexuesCSV;
import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import model.ParashikimResursi;
import model.PlanTransferimi;
import model.Planet;
import model.ResursPlanet;
import model.Rruge;

/** Teste funksionale te Fazes 4 pa JUnit. */
public class TestResurse {
    private static int teste = 0;

    public static void main(String[] args) throws IOException {
        Graf original = LexuesCSV.lexoGraf(Path.of("data", "test5"));
        List<ParashikimResursi> parashikime = ParashikimResursesh.llogarit(original, 7, 2);
        kontrollo(parashikime.size() == 10, "Parashikim per 10 regjistrime CSV");
        kontrollo(gjej(parashikime, 2, "USHQIM").stokuFund() == 5
                && gjej(parashikime, 2, "USHQIM").mungesa() == 145,
                "Planeti 2 USHQIM: stoku 5, mungesa 145");
        kontrollo(gjej(parashikime, 4, "USHQIM").stokuFund() == -170
                && gjej(parashikime, 4, "USHQIM").mungesa() == 310,
                "Stoku negativ eshte deficit teorik, jo stok fizik");
        kontrollo(gjej(parashikime, 3, "ENERGJI").mungesa() == 80
                && gjej(parashikime, 4, "ENERGJI").mungesa() == 305,
                "Parashikimi i mungesave te energjise");
        kontrollo(parashikime.stream().filter(p -> p.mungesa() > 0).count() == 4,
                "Kater mungesa ne dataset-in ekzistues");
        kontrollo(gjej(parashikime, 1, "USHQIM").mungesa() == 0,
                "Planeti me teprice nuk ka mungese");
        kontrollo(gjej(parashikime, 4, "USHQIM").diteDeriNenRezerve() == 0
                && gjej(parashikime, 4, "USHQIM").diteDeriPaStok() > 2.7,
                "Emergjenca nen rezerve ka kohe te kufizuar deri ne shterim");

        RezultatShperndarjeje baze = ShperndarjeGreedy.baze(original, 7, 2);
        RezultatShperndarjeje urgjence = ShperndarjeGreedy.meUrgjence(original, 7, 2);
        kontrollo(baze.kerkimeDijkstra() > 0 && urgjence.kerkimeDijkstra() > 0,
                "Te dy variantet perdorin Dijkstra ekzistues");
        kontrollo(ruanKufizimet(baze, original, 7, 2)
                && ruanKufizimet(urgjence, original, 7, 2),
                "Dataset-i test5: stok dhe kapacitete pa shkelje");
        kontrollo(baze.planet().stream().map(t -> t.nga() + ">" + t.te()
                + ":" + t.lloji() + ":" + t.sasia() + ":" + t.idRrugeve()).toList()
                .equals(List.of("1>2:USHQIM:145:[1]", "2>3:ENERGJI:80:[3]",
                        "2>4:ENERGJI:220:[3, 5]", "1>4:ENERGJI:5:[2, 5]",
                        "5>4:ENERGJI:13:[8, 2, 5]", "3>4:USHQIM:112:[5]")),
                "Rruget dhe sasite baze jane identike me variantin origjinal test5");
        kontrollo(urgjence.planet().stream().map(t -> t.nga() + ">" + t.te()
                + ":" + t.lloji() + ":" + t.sasia() + ":" + t.idRrugeve()).toList()
                .equals(List.of("2>4:ENERGJI:223:[3, 5]", "1>4:ENERGJI:2:[2, 5]",
                        "5>4:ENERGJI:13:[8, 2, 5]", "3>4:USHQIM:112:[5]",
                        "1>2:USHQIM:145:[1]", "2>3:ENERGJI:77:[3]",
                        "1>3:ENERGJI:3:[2]")),
                "Rruget dhe sasite urgjente jane identike me variantin origjinal test5");
        kontrollo(baze.kerkimeDijkstra() <= 10 && urgjence.kerkimeDijkstra() <= 10,
                "Kerkimi ne graf te kthyer ul numrin e ekzekutimeve Dijkstra ne test5");

        Graf meBarazi = planetet(4);
        res(meBarazi, 1, "USHQIM", 100, 0, 0, 100);
        res(meBarazi, 4, "USHQIM", 10, 0, 20, 100);
        rruga(meBarazi, 1, 1, 2, 1, 1, 100, true);
        rruga(meBarazi, 2, 1, 3, 1, 1, 100, true);
        rruga(meBarazi, 3, 2, 4, 1, 1, 100, true);
        rruga(meBarazi, 4, 3, 4, 1, 1, 100, true);
        kontrollo(ShperndarjeGreedy.baze(meBarazi, 1, 0).planet().get(0)
                .idRrugeve().equals(List.of(1, 3)),
                "Barazia e kostove ruan zgjedhjen e Dijkstra origjinal");

        kontrollo(original.gjejResurs(3, "USHQIM").stoku() == 650
                && original.rrugetNga(3).get(0).kapaciteti() == 350,
                "Grafi dhe stoku real nuk modifikohen nga planifikimi");
        kontrollo(baze.planet().stream().allMatch(p -> p.sasia() > 0
                && !p.idRrugeve().isEmpty()), "Planet kane sasi pozitive dhe rruge");

        Graf f = planetet(2);
        res(f, 1, "USHQIM", 100, 0, 0, 100);
        res(f, 2, "USHQIM", 10, 0, 20, 100);
        rruga(f, 1, 1, 2, 1, 1, 100, true);
        RezultatShperndarjeje p = ShperndarjeGreedy.baze(f, 1, 0);
        kontrollo(p.sasiaPlanifikuar() == 10 && p.mungesaTotale() == 0,
                "Transferimi mbulon mungesen pa krijuar resurse");
        kontrollo(p.stokRezervuar().get("1:USHQIM") == 10
                && p.kapacitetRezervuar().get(1) == 10,
                "Stoku dhe kapaciteti rezervohen ne plan");
        kontrollo(f.gjejResurs(1, "USHQIM").stoku() == 100,
                "Rezervimi nuk eshte dergese e kryer");

        Graf mungon = planetet(2);
        res(mungon, 1, "USHQIM", 100, 0, 0, 100);
        res(mungon, 2, "USHQIM", 10, 0, 20, 100);
        kontrollo(ShperndarjeGreedy.baze(mungon, 1, 0).mungesaTotale() == 10,
                "Pa rruge ne graf te drejtuar => mungesa nuk mbulohet");
        rruga(mungon, 1, 2, 1, 1, 1, 100, true);
        kontrollo(ShperndarjeGreedy.baze(mungon, 1, 0).planet().isEmpty(),
                "Nuk perdoret drejtimi i kundert i rruges");
        Graf bllok = planetet(2);
        res(bllok, 1, "USHQIM", 100, 0, 0, 100);
        res(bllok, 2, "USHQIM", 10, 0, 20, 100);
        rruga(bllok, 1, 1, 2, 1, 1, 100, false);
        kontrollo(ShperndarjeGreedy.baze(bllok, 1, 0).planet().isEmpty(),
                "Rruget e bllokuara nuk japin transferime");

        Graf alternativa = planetet(3);
        res(alternativa, 1, "USHQIM", 100, 0, 0, 100);
        res(alternativa, 3, "USHQIM", 10, 0, 20, 100);
        rruga(alternativa, 1, 1, 3, 1, 1, 5, true);
        rruga(alternativa, 2, 1, 2, 2, 1, 20, true);
        rruga(alternativa, 3, 2, 3, 2, 1, 20, true);
        RezultatShperndarjeje alt = ShperndarjeGreedy.baze(alternativa, 1, 0);
        kontrollo(alt.sasiaPlanifikuar() == 10 && alt.planet().size() == 2,
                "Pas mbushjes se rruges, perdoret nje rruge alternative");
        kontrollo(alt.planet().get(0).idRrugeve().equals(List.of(1))
                && alt.planet().get(1).idRrugeve().equals(List.of(2, 3)),
                "Dijkstra gjen perseri rrugen pas rezervimit");
        kontrollo(alt.kapacitetRezervuar().get(1) == 5
                && alt.kapacitetRezervuar().get(2) == 5,
                "Kapacitetet e rrugeve alternative nuk tejkalohen");

        Graf teDyLlojet = planetet(2);
        res(teDyLlojet, 1, "USHQIM", 20, 0, 0, 30);
        res(teDyLlojet, 1, "ENERGJI", 20, 0, 0, 30);
        res(teDyLlojet, 2, "USHQIM", 5, 0, 15, 50);
        res(teDyLlojet, 2, "ENERGJI", 5, 0, 15, 50);
        rruga(teDyLlojet, 1, 1, 2, 1, 1, 10, true);
        RezultatShperndarjeje kapShared = ShperndarjeGreedy.baze(teDyLlojet, 1, 0);
        kontrollo(kapShared.sasiaPlanifikuar() == 10 && kapShared.mungesaTotale() == 10,
                "Kapaciteti ndahet mes USHQIM dhe ENERGJI");

        Graf prioritet = planetet(3);
        res(prioritet, 1, "USHQIM", 6, 0, 0, 20);
        res(prioritet, 2, "USHQIM", 20, 0, 26, 100);
        res(prioritet, 3, "USHQIM", 5, 0, 11, 100);
        rruga(prioritet, 1, 1, 2, 1, 1, 20, true);
        rruga(prioritet, 2, 1, 3, 1, 1, 20, true);
        RezultatShperndarjeje bazaPrioritet = ShperndarjeGreedy.baze(prioritet, 1, 0);
        RezultatShperndarjeje urgjPrioritet = ShperndarjeGreedy.meUrgjence(prioritet, 1, 0);
        kontrollo(bazaPrioritet.planet().get(0).te() == 2
                && urgjPrioritet.planet().get(0).te() == 3,
                "Urgjenca ndryshon renditjen kur furnizimi eshte i kufizuar");
        kontrollo(bazaPrioritet.mungesaTotale() == 6 && urgjPrioritet.mungesaTotale() == 6,
                "Greedy nuk shpik furnizim as me urgjence");

        Graf prodhimiNeser = planetet(2);
        res(prodhimiNeser, 1, "USHQIM", 5, 100, 0, 200);
        res(prodhimiNeser, 2, "USHQIM", 5, 0, 15, 100);
        rruga(prodhimiNeser, 1, 1, 2, 1, 1, 30, true);
        kontrollo(ShperndarjeGreedy.baze(prodhimiNeser, 1, 0).sasiaPlanifikuar() == 5,
                "Nuk perdoret prodhimi i ardhshem si stok sot");
        Graf furnizuesiNeMungese = planetet(2);
        res(furnizuesiNeMungese, 1, "USHQIM", 10, 0, 10, 100);
        res(furnizuesiNeMungese, 2, "USHQIM", 5, 0, 15, 100);
        rruga(furnizuesiNeMungese, 1, 1, 2, 1, 1, 100, true);
        kontrollo(ShperndarjeGreedy.baze(furnizuesiNeMungese, 1, 0).planet().isEmpty(),
                "Furnizuesi nuk lejohet te mbetet ne mungese ne fund te horizontit");

        Graf vone = planetet(2);
        res(vone, 1, "USHQIM", 100, 0, 0, 100);
        res(vone, 2, "USHQIM", 2, 0, 10, 100);
        rruga(vone, 1, 1, 2, 1, 10, 100, true);
        kontrollo(ShperndarjeGreedy.meUrgjence(vone, 1, 0).planet().isEmpty(),
                "Dergesa qe mberrin pas shterimit nuk planifikohet");
        Graf shpejtPorVone = planetet(2);
        res(shpejtPorVone, 1, "USHQIM", 100, 0, 0, 100);
        res(shpejtPorVone, 2, "USHQIM", 31, 0, 30, 100);
        // Rezerva=30, stoku=31: bie nen rezerve pas 1/30 dite.
        rruga(shpejtPorVone, 1, 1, 2, 1, 12, 100, true);
        kontrollo(ShperndarjeGreedy.baze(shpejtPorVone, 5, 1).planet().isEmpty(),
                "Dergesa pas renies nen rezerve refuzohet kur ende s'ka emergjence");

        Graf alternative = planetet(3);
        res(alternative, 1, "USHQIM", 100, 0, 0, 100);
        res(alternative, 2, "USHQIM", 2, 0, 10, 100);
        rruga(alternative, 1, 1, 2, 1, 10, 100, true);
        rruga(alternative, 2, 1, 3, 30, 1, 3, true);
        rruga(alternative, 3, 3, 2, 30, 1, 3, true);
        rruga(alternative, 4, 1, 2, 100, 3, 100, true);
        rruga(alternative, 5, 1, 2, 100, 0.1, 100, false);
        var planAlternativ = ShperndarjeGreedy.baze(alternative, 1, 0);
        kontrollo(planAlternativ.sasiaPlanifikuar() == 8
                && planAlternativ.planet().size() == 2,
                "Rruga me e shpejte mbulon mungesen edhe kur rruga e lire vonohet");
        kontrollo(planAlternativ.kapacitetRezervuar().equals(Map.of(2, 3L, 3, 3L, 4, 5L)),
                "Pas shterimit te rruges se shpejte cache per kohen perditesohet");
        kontrollo(ruanKufizimet(planAlternativ, alternative, 1, 0),
                "Alternativat ruajne stokun dhe kapacitetin");
        kontrollo(ShperndarjeGreedy.meUrgjence(alternative, 1, 0).sasiaPlanifikuar() == 8,
                "Alternativa funksionon edhe me urgjence");

        Graf magazine = planetet(2);
        res(magazine, 1, "USHQIM", 100, 0, 0, 100);
        res(magazine, 2, "USHQIM", 90, 0, 120, 100);
        rruga(magazine, 1, 1, 2, 1, 1, 100, true);
        RezultatShperndarjeje kufiMagazine = ShperndarjeGreedy.baze(magazine, 1, 0);
        kontrollo(kufiMagazine.sasiaPlanifikuar() == 15
                && kufiMagazine.mungesaTotale() == 15,
                "Nuk tejkalohet kapaciteti i magazines ne mberritje");

        Graf bosh = planetet(1);
        kontrollo(ParashikimResursesh.llogarit(bosh, 1, 0).isEmpty()
                && ShperndarjeGreedy.baze(bosh, 1, 0).planet().isEmpty(),
                "Pa regjistrime resursesh nuk krijohen plane");
        Graf zero = planetet(2);
        res(zero, 1, "USHQIM", 100, 0, 0, 100);
        res(zero, 2, "USHQIM", 0, 0, 10, 100);
        rruga(zero, 1, 1, 2, 1, 1, 100, true);
        kontrollo(ShperndarjeGreedy.baze(zero, 1, 0).planet().isEmpty(),
                "Stoku zero dhe konsum neto pozitiv: mbrritja nuk parandalon shterimin");
        deshtoSiDuhet(() -> ParashikimResursesh.llogarit(original, 0, 1),
                "Horizonti zero refuzohet");
        deshtoSiDuhet(() -> ParashikimResursesh.llogarit(original, 1, -1),
                "Rezerva negative refuzohet");
        deshtoSiDuhet(() -> ParashikimResursesh.llogarit(null, 1, 1),
                "Graf null refuzohet", NullPointerException.class);
        Graf overflow = planetet(1);
        res(overflow, 1, "USHQIM", Long.MAX_VALUE, 1, 0, Long.MAX_VALUE);
        deshtoSiDuhet(() -> ParashikimResursesh.llogarit(overflow, 2, 0),
                "Tejkalimi numerik i long refuzohet");
        Graf rralla = new Graf();
        for (int id : new int[]{Integer.MAX_VALUE, 1000000000, 7, 42, 3})
            rralla.shtoPlanet(new Planet(id, 0, 0, 100, 1, 1, 1));
        res(rralla, 3, "USHQIM", 100, 0, 0, 100);
        res(rralla, Integer.MAX_VALUE, "USHQIM", 10, 0, 20, 100);
        rruga(rralla, 1, 3, 7, 10, 1, 100, true);
        rruga(rralla, 2, 3, 42, 1, 1, 100, true);
        rruga(rralla, 3, 42, 7, 1, 1, 100, true);
        rruga(rralla, 4, 7, Integer.MAX_VALUE, 1, 1, 100, true);
        rruga(rralla, 5, 3, Integer.MAX_VALUE, 1, 1, 100, false);
        var rralle = ShperndarjeGreedy.meUrgjence(rralla, 1, 0);
        kontrollo(rralle.planet().size() == 1 && rralle.planet().get(0).idRrugeve().equals(List.of(2, 3, 4)),
                "Indeks i dendur me ID te rralla dhe decrease-key");
        kontrollo(rralle.nyjeEksploruara() == 4 && rralle.kerkimeDijkstra() == 1,
                "Nyja e izoluar nuk numerohet si e eksploruar");
        kontrollo(rralle.equals(ShperndarjeGreedy.meUrgjence(rralla, 1, 0)),
                "Heap i indeksuar ruan riprodhueshmerine");

        Graf indeksuar = planetet(4);
        res(indeksuar, 1, "USHQIM", 6, 0, 0, 100);
        res(indeksuar, 1, "ENERGJI", 4, 0, 0, 100);
        res(indeksuar, 4, "USHQIM", 8, 0, 0, 100);
        res(indeksuar, 2, "USHQIM", 5, 0, 9, 100);
        res(indeksuar, 2, "ENERGJI", 5, 0, 9, 100);
        res(indeksuar, 3, "USHQIM", 5, 0, 9, 100);
        rruga(indeksuar, 1, 1, 2, 1, 1, 100, true);
        rruga(indeksuar, 2, 1, 3, 1, 1, 100, true);
        rruga(indeksuar, 3, 4, 2, 5, 1, 100, true);
        rruga(indeksuar, 4, 4, 3, 5, 1, 100, true);
        var pi = ShperndarjeGreedy.baze(indeksuar, 1, 0);
        kontrollo(pi.planet().stream().map(t -> t.nga() + ">" + t.te() + ":" + t.lloji() + ":" + t.sasia()).toList()
                .equals(List.of("1>2:ENERGJI:4", "1>2:USHQIM:4", "1>3:USHQIM:2", "4>3:USHQIM:2")),
                "Indeksi i furnizuesve ndan llojet dhe heq stokun e shteruar mes marresve");
        kontrollo(pi.stokRezervuar().equals(Map.of("1:ENERGJI", 4L, "1:USHQIM", 6L, "4:USHQIM", 2L))
                && pi.mungesaTotale() == 0 && ruanKufizimet(pi, indeksuar, 1, 0),
                "Indeksi ruan rezervimet e sakta dhe kufizimet fizike");
        kontrollo(pi.kandidateVleresuar() == 4 && pi.furnizuesArritshem() == 6,
                "Heap-i i furnizuesve ruan numerimin e kandidateve dhe pruning");

        Graf baraziFurnizues = planetet(4);
        res(baraziFurnizues, 1, "USHQIM", 3, 0, 0, 100);
        res(baraziFurnizues, 2, "USHQIM", 5, 0, 0, 100);
        res(baraziFurnizues, 3, "USHQIM", 5, 0, 0, 100);
        res(baraziFurnizues, 4, "USHQIM", 5, 0, 11, 100);
        for (int id = 1; id <= 3; id++) rruga(baraziFurnizues, id, id, 4, 1, 1, 100, true);
        var pb = ShperndarjeGreedy.baze(baraziFurnizues, 1, 0);
        kontrollo(pb.planet().stream().map(t -> t.nga() + ":" + t.sasia()).toList().equals(List.of("2:5", "1:1")),
                "Heap-i ruan tie-break sipas sasise dhe ID-se se furnizuesit");

        Graf paLloj = planetet(2);
        res(paLloj, 1, "ENERGJI", 100, 0, 0, 100);
        res(paLloj, 2, "USHQIM", 5, 0, 10, 100);
        rruga(paLloj, 1, 1, 2, 1, 1, 100, true);
        var pl = ShperndarjeGreedy.meUrgjence(paLloj, 1, 0);
        kontrollo(pl.kerkimeDijkstra() == 0 && pl.furnizuesArritshem() == 0 && pl.mungesaTotale() == 5,
                "Pa furnizues te llojit perkates nuk niset Dijkstra");

        Graf selektiv = planetet(4);
        res(selektiv, 1, "USHQIM", 30, 0, 0, 100);
        res(selektiv, 1, "UJE", 30, 0, 0, 100);
        res(selektiv, 2, "ENERGJI", 30, 0, 0, 100);
        res(selektiv, 3, "USHQIM", 1, 0, 10, 100);
        res(selektiv, 4, "ENERGJI", 2, 0, 10, 100);
        res(selektiv, 3, "UJE", 3, 0, 10, 100);
        rruga(selektiv, 1, 1, 3, 1, 1, 100, true);
        rruga(selektiv, 2, 2, 4, 1, 1, 8, true);
        var ps = ShperndarjeGreedy.meUrgjence(selektiv, 1, 0);
        kontrollo(ps.planet().stream().map(t -> t.te() + ":" + t.lloji()).toList()
                .equals(List.of("3:USHQIM", "4:ENERGJI", "3:UJE")),
                "Shterimi ne komponent tjeter nuk ndryshon rendin e transfereve");
        kontrollo(ps.kerkimeDijkstra() == 2 && ps.nyjeEksploruara() == 4,
                "Cache selektiv ruan pemen e paprekur per marresin e meparshem");
        kontrollo(ps.riperdorimePemeKosto() == 1, "Riperdorimi i pemes nuk numeron kerkim te ri");
        kontrollo(ps.kapacitetRezervuar().equals(Map.of(1, 16L, 2, 8L))
                && ps.mungesaTotale() == 0 && ruanKufizimet(ps, selektiv, 1, 0)
                && selektiv.gjejRruge(2).disponueshme(),
                "Shterimi virtual ruan graf-in dhe rezervimet fizike");
        Graf filter = planetet(4);
        rruga(filter, 1, 1, 2, 1, 1, 10, true);
        rruga(filter, 2, 2, 4, 1, 1, 10, true);
        rruga(filter, 3, 1, 3, 2, 2, 10, true);
        rruga(filter, 4, 3, 4, 2, 2, 10, true);
        var filtruar = Dijkstra.gjejRrugen(filter, 1, 4, KostoRruges.Profili.FURNIZIM,
                true, r -> r.id() != 2);
        kontrollo(filtruar.idRrugeve().equals(List.of(3, 4))
                && Dijkstra.gjejRrugen(filter, 1, 4, KostoRruges.Profili.FURNIZIM)
                        .idRrugeve().equals(List.of(1, 2)),
                "Dijkstra me filter shmang skajin pa modifikuar graf-in");

        // Graf i lidhur forte: ndalimi i kerkimit nuk ndryshon statistiken e arritshmerise.
        Graf cikel = planetet(20);
        for (int i = 1; i <= 20; i++) rruga(cikel, i, i, i % 20 + 1, 1, 1, 100, true);
        res(cikel, 1, "USHQIM", 100, 0, 0, 100);
        res(cikel, 10, "USHQIM", 100, 0, 0, 100);
        res(cikel, 2, "USHQIM", 10, 0, 20, 100);
        var pc = ShperndarjeGreedy.baze(cikel, 1, 0);
        kontrollo(pc.planet().size() == 1 && pc.planet().get(0).nga() == 1
                && pc.planet().get(0).idRrugeve().equals(List.of(1))
                && pc.nyjeEksploruara() < 20 && pc.furnizuesArritshem() == 2,
                "Ndalimi ne graf te lidhur ruan furnizuesit e arritshem dhe planin");

        Graf afat = planetet(20);
        for (int i = 1; i <= 20; i++) rruga(afat, i, i, i % 20 + 1, 1, 2, 100, true);
        res(afat, 1, "USHQIM", 100, 0, 0, 100);
        res(afat, 10, "USHQIM", 100, 0, 0, 100);
        res(afat, 2, "USHQIM", 1, 0, 24, 100);
        var pa = ShperndarjeGreedy.baze(afat, 1, 0);
        kontrollo(pa.planet().isEmpty() && pa.furnizuesArritshem() == 2
                && pa.nyjeEksploruara() < 20 && pa.kandidateVleresuar() == 1,
                "Kufiri kohor shmang furnizuesit e paarritshem brenda afatit");

        Graf koheAlternative = planetet(5);
        for (int i = 1; i <= 5; i++) rruga(koheAlternative, i, i, i % 5 + 1, 1, 4, 100, true);
        rruga(koheAlternative, 6, 1, 2, 20, 0.5, 100, true);
        res(koheAlternative, 1, "USHQIM", 100, 0, 0, 100);
        res(koheAlternative, 2, "USHQIM", 2, 0, 24, 100);
        var pka = ShperndarjeGreedy.baze(koheAlternative, 1, 0);
        kontrollo(pka.planet().size() == 1 && pka.planet().get(0).idRrugeve().equals(List.of(6))
                && pka.sasiaPlanifikuar() == 22,
                "Pruning kohor nuk humb rrugen alternative me te shpejte");

        Graf cikelShterim = planetet(5);
        for (int i = 1; i <= 5; i++) rruga(cikelShterim, i, i, i % 5 + 1, 1, 1, i == 1 ? 3 : 100, true);
        res(cikelShterim, 1, "USHQIM", 100, 0, 0, 100);
        res(cikelShterim, 5, "USHQIM", 100, 0, 0, 100);
        res(cikelShterim, 2, "USHQIM", 10, 0, 20, 100);
        var pcs = ShperndarjeGreedy.baze(cikelShterim, 1, 0);
        kontrollo(pcs.sasiaPlanifikuar() == 3 && pcs.mungesaTotale() == 7
                && pcs.furnizuesArritshem() == 2 && pcs.kapacitetRezervuar().equals(Map.of(1, 3L)),
                "Shterimi i skajit deshmues kalon ne kerkimin e plote");

        Graf vazhdim = planetet(12);
        for (int i = 1; i <= 12; i++) rruga(vazhdim, i, i, i % 12 + 1, 1, 1, 100, true);
        res(vazhdim, 1, "ENERGJI", 100, 0, 0, 100);
        res(vazhdim, 12, "USHQIM", 100, 0, 0, 100);
        res(vazhdim, 2, "ENERGJI", 10, 0, 20, 100);
        res(vazhdim, 2, "USHQIM", 10, 0, 20, 100);
        var pv = ShperndarjeGreedy.baze(vazhdim, 1, 0);
        kontrollo(pv.sasiaPlanifikuar() == 20 && pv.planet().get(1).idRrugeve().equals(List.of(12, 1))
                && pv.kerkimeDijkstra() == 1 && pv.nyjeEksploruara() < 12,
                "Cache-i vazhdon pemen e pjesshme per llojin tjeter te resursit");

        Graf baraziCikel = planetet(6);
        for (int i = 1; i <= 6; i++) rruga(baraziCikel, i, i, i % 6 + 1, 10, 10, 100, true);
        rruga(baraziCikel, 7, 1, 6, 1, 1, 100, true);
        rruga(baraziCikel, 8, 2, 6, 1, 1, 100, true);
        res(baraziCikel, 1, "USHQIM", 3, 0, 0, 100);
        res(baraziCikel, 2, "USHQIM", 5, 0, 0, 100);
        res(baraziCikel, 6, "USHQIM", 5, 0, 11, 100);
        var pbc = ShperndarjeGreedy.baze(baraziCikel, 1, 0);
        kontrollo(pbc.planet().stream().map(t -> t.nga() + ":" + t.sasia()).toList()
                .equals(List.of("2:5", "1:1")), "Ndalimi ruan barazine e kostos dhe tie-break te sasise");

        Graf meRendesi = planetet(2);
        for (String lloj : List.of("ENERGJI", "USHQIM")) {
            meRendesi.shtoResurs(new ResursPlanet(1, lloj, 0, 0, 100, 100));
            meRendesi.shtoResurs(new ResursPlanet(2, lloj, 0, 20, 10, 100,
                    lloj.equals("USHQIM") ? 10 : 1));
        }
        rruga(meRendesi, 1, 1, 2, 1, 1, 10, true);
        var pr = ShperndarjeGreedy.meUrgjence(meRendesi, 1, 0);
        kontrollo(pr.planet().size() == 1 && pr.planet().get(0).lloji().equals("USHQIM"),
                "Rendesia e resursit zgjidh barazine e urgjences dhe rendesise strategjike");
        kontrollo(pr.sasiaPlanifikuar() == 10 && ruanKufizimet(pr, meRendesi, 1, 0),
                "Rendesia nuk shkel rezervimet fizike");
        kontrollo(ShperndarjeGreedy.baze(meRendesi, 1, 0).planet().get(0).lloji().equals("ENERGJI"),
                "Varianti baze ruan rendin historik");
        var referenca = ShperndarjeGreedy.baseline(original, 7, 2, true);
        kontrollo(referenca.sasiaPlanifikuar() == urgjence.sasiaPlanifikuar()
                && referenca.mungesaPaMbuluara().equals(urgjence.mungesaPaMbuluara()), "Baseline dhe hybrid: mbulim identik ne test5");
        kontrollo(referenca.stokRezervuar().equals(urgjence.stokRezervuar())
                && referenca.kapacitetRezervuar().equals(urgjence.kapacitetRezervuar()), "Baseline dhe hybrid: rezervime identike");
        kontrollo(referenca.planet().stream().map(t -> t.nga()+":"+t.te()+":"+t.lloji()+":"+t.sasia()+":"+t.idRrugeve()).toList()
                .equals(urgjence.planet().stream().map(t -> t.nga()+":"+t.te()+":"+t.lloji()+":"+t.sasia()+":"+t.idRrugeve()).toList()), "Baseline dhe hybrid: rruge identike ne test5");
        kontrollo(referenca.kerkimeDijkstra() > urgjence.kerkimeDijkstra()
                && referenca.nyjeEksploruara() > urgjence.nyjeEksploruara()
                && referenca.riperdorimePemeKosto() == 0, "Baseline nuk riperdor peme dhe eksploron me shume");
        kontrollo(ruanKufizimet(referenca, original, 7, 2), "Baseline ruan kufizimet e stokut dhe kapacitetit");
        kontrollo(ShperndarjeGreedy.baseline(mungon,1,0,false).planet().isEmpty()
                && ShperndarjeGreedy.baseline(bllok,1,0,false).planet().isEmpty(), "Baseline respekton drejtimin dhe bllokimin");
        kontrollo(ShperndarjeGreedy.baseline(alternative,1,0,false).sasiaPlanifikuar() == planAlternativ.sasiaPlanifikuar(), "Baseline ruan alternativen kohore");
        kontrollo(ShperndarjeGreedy.baseline(meBarazi,1,0,false).planet().get(0).idRrugeve().equals(List.of(1,3)), "Baseline ruan tie-break ne graf me barazi");
        System.out.println("TE GJITHA TESTET E FAZES 4 KALUAN: " + teste + "/" + teste);
    }

    private static boolean ruanKufizimet(RezultatShperndarjeje r, Graf g,
            int dite, int rezerve) {
        var parashikimet = ParashikimResursesh.llogarit(g, dite, rezerve);
        for (var e : r.kapacitetRezervuar().entrySet()) {
            boolean ekziston = false;
            for (Rruge skaj : g.rruget()) {
                if (skaj.id() == e.getKey()) {
                    if (e.getValue() < 0 || e.getValue() > skaj.kapaciteti()) return false;
                    ekziston = true;
                }
            }
            if (!ekziston) return false;
        }
        for (var e : r.stokRezervuar().entrySet()) {
            ParashikimResursi p = parashikimet.stream()
                    .filter(x -> x.celesi().equals(e.getKey())).findFirst().orElse(null);
            if (p == null || e.getValue() < 0
                    || e.getValue() > p.resurs().stoku() - p.rezervaSigurise()
                    || e.getValue() > p.stokuFund() - p.rezervaSigurise()) return false;
        }
        for (PlanTransferimi t : r.planet()) {
            if (t.sasia() <= 0 || t.nga() == t.te()) return false;
        }
        return true;
    }

    private static ParashikimResursi gjej(List<ParashikimResursi> ps, int id, String lloji) {
        return ps.stream().filter(p -> p.resurs().idPlaneti() == id
                && p.resurs().lloji().equals(lloji)).findFirst().orElseThrow();
    }

    private static Graf planetet(int n) {
        Graf g = new Graf();
        for (int i = 1; i <= n; i++) {
            g.shtoPlanet(new Planet(i, i, i, 100, 1, 1, 1));
        }
        return g;
    }

    private static void res(Graf g, int id, String lloji, long stok,
            long prodhim, long konsum, long kapacitet) {
        g.shtoResurs(new ResursPlanet(id, lloji, prodhim, konsum, stok, kapacitet));
    }

    private static void rruga(Graf g, int id, int nga, int te,
            double dist, double ore, long kapacitet, boolean aktive) {
        g.shtoRruge(new Rruge(id, nga, te, dist, ore, 0, 0, kapacitet, 1, aktive));
    }

    private static void kontrollo(boolean kushti, String emri) {
        if (!kushti) throw new AssertionError("DESHTOI: " + emri);
        teste++;
        System.out.println("OK: " + emri);
    }

    private static void deshtoSiDuhet(Runnable v, String shpjegimi) {
        deshtoSiDuhet(v, shpjegimi, IllegalArgumentException.class);
    }

    private static void deshtoSiDuhet(Runnable v, String shpjegimi,
            Class<? extends Throwable> tipi) {
        try {
            v.run();
        } catch (Throwable e) {
            kontrollo(tipi.isInstance(e), shpjegimi);
            return;
        }
        kontrollo(false, shpjegimi);
    }
}
