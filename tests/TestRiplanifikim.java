import algoritme.CacheRrugesh;
import algoritme.KostoRruges;
import graf.LexuesCSV;
import algoritme.PlanifikimMisioneve;
import algoritme.PlanifikimMisioneve.RezultatMisioneve;
import algoritme.ShperndarjeGreedy.RezultatShperndarjeje;
import algoritme.RiplanifikimSelektiv;
import algoritme.ShperndarjeGreedy;
import graf.Dijkstra;
import graf.Graf;
import graf.Dijkstra.RezultatRruge;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import model.Anije;
import model.NgjarjeGalaktike;
import model.Planet;
import model.Rruge;

/** Teste funksionale dhe krahasime me Dijkstra / planifikimin e plote. */
public class TestRiplanifikim {
    private static int kaluan = 0;
    private static final KostoRruges.Profili F = KostoRruges.Profili.FURNIZIM;

    private static void ok(String pershkrim, boolean kushti) {
        if (!kushti) throw new AssertionError("DESHTOI: " + pershkrim);
        kaluan++;
        System.out.println("OK: " + pershkrim);
    }
    private static void gabim(String pershkrim, Runnable veprimi) {
        boolean refuzuar = false;
        try { veprimi.run(); } catch (IllegalArgumentException | NullPointerException e) {
            refuzuar = true;
        }
        ok(pershkrim, refuzuar);
    }
    private static Rruge ndrysho(Rruge r, double distanca, long kapacitet,
                                 boolean disponueshme) {
        return new Rruge(r.id(), r.nga(), r.te(), distanca, r.koha(), r.karburanti(),
                r.rreziku(), kapacitet, r.besueshmeria(), disponueshme);
    }
    private static Rruge skaj(Graf g, int id) {
        return g.rruget().stream().filter(r -> r.id() == id).findFirst().orElseThrow();
    }
    private static void barazoRrugen(RezultatRruge aktual, RezultatRruge plote) {
        if (!aktual.planetet().equals(plote.planetet())
                || !aktual.idRrugeve().equals(plote.idRrugeve())
                || Double.compare(aktual.kosto(), plote.kosto()) != 0
                || Double.compare(aktual.koha(), plote.koha()) != 0
                || Double.compare(aktual.karburanti(), plote.karburanti()) != 0
                || Double.compare(aktual.besueshmeria(), plote.besueshmeria()) != 0) {
            throw new AssertionError("Rezultati ne cache nuk perputhet me Dijkstra te plote");
        }
    }
    private static void bazaEPlote(RiplanifikimSelektiv sistem) {
        Graf g = sistem.gjendjaGrafit();
        RezultatShperndarjeje s = ShperndarjeGreedy.meUrgjence(g, 7, 2);
        if (!s.planet().equals(sistem.shperndarja().planet())
                || !s.stokRezervuar().equals(sistem.shperndarja().stokRezervuar())
                || !s.kapacitetRezervuar().equals(sistem.shperndarja().kapacitetRezervuar())
                || !s.mungesaPaMbuluara().equals(sistem.shperndarja().mungesaPaMbuluara())) {
            throw new AssertionError("Faza 4 ndryshon nga rillogaritja e plote");
        }
        RezultatMisioneve m = PlanifikimMisioneve.mePrioritet(g, s, sistem.anijet(), 7);
        if (!m.misionet().equals(sistem.misionet().misionet())
                || !m.caktimet().equals(sistem.misionet().caktimet())
                || !m.arsyetEShtyrjes().equals(sistem.misionet().arsyetEShtyrjes())) {
            throw new AssertionError("Faza 5 ndryshon nga rillogaritja e plote");
        }
    }
    private static RiplanifikimSelektiv test5() throws Exception {
        Graf graf = LexuesCSV.lexoGraf(Path.of("data", "test5"));
        List<Anije> flota = LexuesCSV.lexoAnije(
                Path.of("data", "test5", "anijet.csv"), graf);
        return new RiplanifikimSelektiv(graf, flota, 7, 2);
    }
    private static Graf grafIVogel() {
        Graf g = new Graf();
        for (int i = 1; i <= 5; i++) g.shtoPlanet(new Planet(i, i, i, 10, 1, 1, 5));
        g.shtoRruge(new Rruge(1, 1, 2, 2, 2, 2, 0, 100, 1, true));
        g.shtoRruge(new Rruge(2, 2, 4, 2, 2, 2, 0, 100, 1, true));
        g.shtoRruge(new Rruge(3, 1, 3, 8, 8, 8, 0, 100, 1, true));
        g.shtoRruge(new Rruge(4, 3, 4, 3, 3, 3, 0, 100, 1, true));
        g.shtoRruge(new Rruge(5, 4, 5, 2, 2, 2, 0, 100, 1, true));
        return g;
    }
    private static Graf kopjeMeSkaj(Graf origjinal, Rruge eRe) {
        Graf g = new Graf();
        for (var p : origjinal.planetet()) g.shtoPlanet(p);
        boolean ekziston = false;
        for (Rruge r : origjinal.rruget()) {
            if (r.id() == eRe.id()) { g.shtoRruge(eRe); ekziston = true; }
            else g.shtoRruge(r);
        }
        if (!ekziston) g.shtoRruge(eRe);
        return g;
    }

    public static void main(String[] args) throws Exception {
        Graf g = grafIVogel();
        CacheRrugesh c = new CacheRrugesh(g);
        RezultatRruge a = c.kerko(1, 4, F);
        ok("Rruga e pare perdor skajet 1, 2", a.idRrugeve().equals(List.of(1, 2)));
        ok("Cache fillestar: nje miss", c.statistika().misses() == 1);
        ok("Rruga e njejte merret nga cache", c.kerko(1, 4, F) == a);
        ok("Cache hit numerohen", c.statistika().hits() == 1);
        c.kerko(3, 4, F);
        c.kerko(4, 1, F);
        c.kerko(2, 4, F);
        ok("Cache permban edhe rezultatin pa rruge", c.statistika().hyrjeNeCache() == 4);
        Graf pasBllokimit = kopjeMeSkaj(g, ndrysho(skaj(g, 2), 2, 100, false));
        var bllokim = c.perditesoGraf(pasBllokimit, 2, false);
        ok("Bllokimi invalidon vetem 2 kerkesa", bllokim.numri() == 2 && !bllokim.global());
        ok("Rruget e paprekura mbeten hit", c.kerko(3, 4, F).idRrugeve().equals(List.of(4)));
        ok("Rruga pa zgjidhje nuk invalidohet nga bllokimi", !c.kerko(4, 1, F).uGjet());
        ok("Rruga e prekur kalon nga alternativa", c.kerko(1, 4, F).idRrugeve().equals(List.of(3, 4)));
        ok("Rezultati selektiv pas bllokimit perputhet me te plotin",
                c.kerko(2, 4, F).uGjet() == Dijkstra.gjejRrugen(pasBllokimit, 2, 4, F).uGjet());
        ok("Dy kerkime shtese, jo kater", c.statistika().misses() == 6);

        Graf meTeLire = kopjeMeSkaj(pasBllokimit, ndrysho(skaj(pasBllokimit, 3), 1, 100, true));
        var ulje = c.perditesoGraf(meTeLire, 3, true);
        ok("Ulja e kostos invalidon globalisht cache-in", ulje.global() && ulje.numri() == 4);
        ok("Rruga e re me e lire gjendet", c.kerko(1, 4, F).idRrugeve().equals(List.of(3, 4)));
        ok("Bllokimi ruhet edhe pas ndryshimit tjeter", !c.kerko(2, 4, F).uGjet());
        Graf meRrugeRe = kopjeMeSkaj(meTeLire,
                new Rruge(6, 4, 1, 1, 1, 1, 0, 100, 1, true));
        var shtim = c.perditesoGraf(meRrugeRe, 6, true);
        ok("Shtimi i rruges invalidon cache-in", shtim.global());
        ok("Destinacioni me pare i paarritshem behet i arritshem",
                c.kerko(4, 1, F).idRrugeve().equals(List.of(6)));
        ok("Rruga e re ruan te njejten optimalitet si Dijkstra",
                c.kerko(4, 1, F).equals(Dijkstra.gjejRrugen(meRrugeRe, 4, 1, F)));
        ok("Profili eshte pjese e celesit", c.kerko(4, 1, KostoRruges.Profili.NORMAL).uGjet()
                && c.statistika().hyrjeNeCache() == 2);

        var sistemi = test5();
        ok("Dataset test5: 575 njesi plane", sistemi.shperndarja().sasiaPlanifikuar() == 575);
        ok("Dataset test5: 560 njesi me anije", sistemi.misionet().sasiaCaktuar() == 560);
        var statFillim = sistemi.statistikaAnijesh();
        ok("Inicializimi numeron nje planifikim real", sistemi.planifikimeAnijesh() == 1
                && statFillim.equals(sistemi.misionet().statistikaAnijesh()));
        ok("Leximi i planit nuk shton vizita", sistemi.planifikimeAnijesh() == 1
                && sistemi.statistikaAnijesh().equals(statFillim));
        var origjinali = sistemi.gjendjaGrafit();
        var flotaOrigjinale = List.copyOf(sistemi.anijet());
        for (var p : sistemi.shperndarja().planet())
            sistemi.kerkoRrugen(p.nga(), p.te(), F);
        var statistikatePara = sistemi.statistikaCache();
        var b = sistemi.perpuno(NgjarjeGalaktike.blloko(5));
        ok("Bllokim skaji te perdorur -> invalidim selektiv", !b.invalidimGlobal()
                && b.cacheInvaliduar() > 0 && b.cacheInvaliduar() < statistikatePara.hyrjeNeCache());
        ok("Statistikat e planifikimit te ri akumulohen", sistemi.planifikimeAnijesh() == 2
                && sistemi.statistikaAnijesh().equals(statFillim.plus(sistemi.misionet().statistikaAnijesh())));
        ok("Bllokimi rillogarit resurset dhe misionet", b.resurseRillogaritur() && b.misioneRillogaritur());
        ok("Bllokimi ul sasine e caktuar ne test5", b.sasiaCaktuarPas() < b.sasiaCaktuarPara());
        ok("Origjinali nuk u ndryshua nga ngjarja", skaj(origjinali, 5).disponueshme());
        ok("Grafi aktiv pas ngjarjes ka skajin e bllokuar", !skaj(sistemi.gjendjaGrafit(), 5).disponueshme());
        bazaEPlote(sistemi);
        ok("Pas bllokimit, Fazat 4/5 perputhen me rillogaritjen e plote", true);
        for (var p : List.of(new int[]{1, 4}, new int[]{2, 4}, new int[]{1, 5}, new int[]{5, 1}))
            barazoRrugen(sistemi.kerkoRrugen(p[0], p[1], F),
                    Dijkstra.gjejRrugen(sistemi.gjendjaGrafit(), p[0], p[1], F));
        ok("Rruget e cache-it pas bllokimit jane korrekte", true);
        var rihap = sistemi.perpuno(NgjarjeGalaktike.hap(5));
        ok("Hapja e skajit invalidon globalisht", rihap.invalidimGlobal());
        ok("Kthimi i rruges rikthen planin fillestar", sistemi.shperndarja().sasiaPlanifikuar() == 575);
        bazaEPlote(sistemi);
        ok("Pas hapjes Fazat 4/5 jane te sakta", true);
        var ndryshimiKost = sistemi.perpuno(NgjarjeGalaktike.perditeso(
                ndrysho(skaj(sistemi.gjendjaGrafit(), 5), 50, 350, true)));
        ok("Rritja e kostos nuk jep invalidim global", !ndryshimiKost.invalidimGlobal());
        bazaEPlote(sistemi);
        ok("Kosto e rritur riplanifikon pa rezultate te vjetra", true);
        var uljeKosto = sistemi.perpuno(NgjarjeGalaktike.perditeso(
                ndrysho(skaj(sistemi.gjendjaGrafit(), 5), 1, 350, true)));
        ok("Ulja e kostos ne skaj aktiv => invalidim global", uljeKosto.invalidimGlobal());
        bazaEPlote(sistemi);
        ok("Ulja e kostos perputhet me Fazen 4/5 nga zero", true);

        var kapacitet = test5();
        var kap = kapacitet.perpuno(NgjarjeGalaktike.perditeso(
                ndrysho(skaj(kapacitet.gjendjaGrafit(), 5), 4, 30, true)));
        ok("Kapacitet i ulur kontrollon rezervimet e rrugeve", kap.resurseRillogaritur());
        ok("Kapaciteti nuk tejkalohet ne planin e ri",
                kapacitet.shperndarja().kapacitetRezervuar().getOrDefault(5, 0L) <= 30);
        bazaEPlote(kapacitet);
        ok("Riplanifikimi pas uljes se kapacitetit perputhet me te plote", true);
        var rritje = kapacitet.perpuno(NgjarjeGalaktike.perditeso(
                ndrysho(skaj(kapacitet.gjendjaGrafit(), 5), 4, 500, true)));
        ok("Kapacitet me i madh rishqyrton planin e resurseve", rritje.resurseRillogaritur());
        bazaEPlote(kapacitet);
        ok("Rritja e kapacitetit perputhet me te plote", true);

        var skajIPaperdorur = test5();
        var ePaPrekur = skajIPaperdorur.perpuno(NgjarjeGalaktike.perditeso(
                ndrysho(skaj(skajIPaperdorur.gjendjaGrafit(), 6), 80, 220, true)));
        ok("Rritja e kostos ne skaj te paperdorur nuk kerkon Fazat 4/5",
                !ePaPrekur.resurseRillogaritur() && !ePaPrekur.misioneRillogaritur());
        bazaEPlote(skajIPaperdorur);
        ok("Kalimi pa rillogaritje jep te njejtin plan si nga zero", true);
        var skajIMundesishem = test5();
        Rruge rr = skaj(skajIMundesishem.gjendjaGrafit(), 6);
        var shpejtesi = skajIMundesishem.perpuno(NgjarjeGalaktike.perditeso(
                new Rruge(rr.id(), rr.nga(), rr.te(), 200, 2, rr.karburanti(),
                        rr.rreziku(), rr.kapaciteti(), rr.besueshmeria(), true)));
        ok("Ulja e kohes rishqyrton Fazat 4/5 edhe nese kostoja e rruges u rrit",
                !shpejtesi.invalidimGlobal() && shpejtesi.resurseRillogaritur());
        bazaEPlote(skajIMundesishem);
        ok("Rishqyrtimi i rruges me kohe me te mire jep plan korrekt", true);

        var shtimRruge = test5();
        var sht = shtimRruge.perpuno(NgjarjeGalaktike.shto(
                new Rruge(9, 2, 4, 1, 2, 2, 0, 200, 1, true)));
        ok("Shtimi i rruges se lire -> invalidim global", sht.invalidimGlobal());
        ok("Skaji i ri ekziston vetem ne grafikun e ri", skaj(shtimRruge.gjendjaGrafit(), 9).id() == 9);
        bazaEPlote(shtimRruge);
        ok("Pas shtimit te rruges Fazat 4/5 jane identike me te plota", true);
        var eBllokuar = test5();
        var hap = eBllokuar.perpuno(NgjarjeGalaktike.hap(4));
        ok("Hapja e rruges fillimisht te bllokuar => globale", hap.invalidimGlobal());
        bazaEPlote(eBllokuar);
        ok("Hapja e skajit te bllokuar ruan korrektesine", true);

        var ePrishur = test5();
        var prish = ePrishur.perpuno(NgjarjeGalaktike.prishAnije(1));
        ok("Prishja e anijes 1 riplanifikon misionet, jo resurset",
                !prish.resurseRillogaritur() && prish.misioneRillogaritur());
        ok("Prishja e anijes nuk invalidon rruget", prish.cacheInvaliduar() == 0);
        ok("Anija e prishur nuk merr misione",
                ePrishur.misionet().caktimet().stream().noneMatch(cakt -> cakt.idAnije() == 1));
        ok("Flota dhe grafi origjinal mbeten te pandryshuar",
                flotaOrigjinale.size() == 7 && origjinali.numriRrugeve() == 8);
        bazaEPlote(ePrishur);
        ok("Pas prishjes se anijes Fazat 4/5 perputhen me te plota", true);
        var paprekur = test5();
        var sP = paprekur.perpuno(NgjarjeGalaktike.prishAnije(7));
        ok("Prishja e anijes se paperdorur nuk kerkon riplanifikim misioni",
                !sP.misioneRillogaritur());
        bazaEPlote(paprekur);
        ok("Heqja e anijes se paperdorur ruan planin", true);

        var prodhimi = test5();
        var prod = prodhimi.perpuno(NgjarjeGalaktike.ndryshoProdhim(2, "enerGJi", 0));
        ok("Renia e prodhimit normalizon emrin e resursit", prod.resurseRillogaritur());
        ok("Prodhimi i ri gjendet vetem te kopja e grafit",
                prodhimi.gjendjaGrafit().gjejResurs(2, "ENERGJI").prodhimiDitor() == 0
                && origjinali.gjejResurs(2, "ENERGJI").prodhimiDitor() == 120);
        ok("Prodhimi nuk invalidon rrugen ne cache", prod.cacheInvaliduar() == 0);
        bazaEPlote(prodhimi);
        ok("Pas renies se prodhimit Fazat 4/5 perputhen me te plota", true);

        var refuzime = test5();
        var paraRefuzimit = refuzime.shperndarja();
        gabim("Rruga e panjohur nuk bllokohet", () -> refuzime.perpuno(NgjarjeGalaktike.blloko(999)));
        gabim("Skaji i bllokuar nuk bllokohet serish", () -> refuzime.perpuno(NgjarjeGalaktike.blloko(4)));
        gabim("Nuk shtohet dy here e njejta ID rruge", () -> refuzime.perpuno(
                NgjarjeGalaktike.shto(new Rruge(1, 1, 3, 2, 2, 2, 0, 100, 1, true))));
        gabim("Nuk ndryshohet origjina/destinacioni i te njejtes ID", () -> refuzime.perpuno(
                NgjarjeGalaktike.perditeso(new Rruge(1, 3, 4, 3, 4, 2, 0, 100, 1, true))));
        gabim("Nuk shtohet rruge me planet te panjohur", () -> refuzime.perpuno(
                NgjarjeGalaktike.shto(new Rruge(99, 99, 1, 1, 1, 1, 0, 10, 1, true))));
        gabim("Anija e panjohur nuk prishet", () -> refuzime.perpuno(NgjarjeGalaktike.prishAnije(999)));
        gabim("Prodhim te resursit te panjohur nuk pranohet", () -> refuzime.perpuno(
                NgjarjeGalaktike.ndryshoProdhim(2, "MINERAL", 4)));
        gabim("Prodhim negativ refuzohet", () -> NgjarjeGalaktike.ndryshoProdhim(2, "ENERGJI", -1));
        gabim("Ngjarja null refuzohet", () -> refuzime.perpuno(null));
        ok("Ngjarja e refuzuar nuk ndryshon gjendjen", refuzime.shperndarja() == paraRefuzimit
                && skaj(refuzime.gjendjaGrafit(), 4).disponueshme() == false);
        gabim("Horizonti zero refuzohet", () -> new RiplanifikimSelektiv(origjinali,
                flotaOrigjinale, 0, 2));
        gabim("Rezerva negative refuzohet", () -> new RiplanifikimSelektiv(origjinali,
                flotaOrigjinale, 7, -1));
        gabim("Celesi i cache-it pa profil refuzohet", () -> c.kerko(1, 4, null));

        // Kontroll i perseritur (seed fiks) kundrejt Dijkstra nga zero: bllokim,
        // rritje dhe ulje kostoje, 3 profile, raste me/pa rruge.
        Random rast = new Random(2026);
        for (int here = 0; here < 80; here++) {
            Graf prov = grafIVogel();
            CacheRrugesh cache = new CacheRrugesh(prov);
            List<CacheRrugesh.Celes> kerkesat = new ArrayList<>();
            for (int nga = 1; nga <= 5; nga++) {
                for (int te = 1; te <= 5; te++) {
                    if (nga == te) continue;
                    for (KostoRruges.Profili profil : KostoRruges.Profili.values()) {
                        var ky = new CacheRrugesh.Celes(nga, te, profil);
                        kerkesat.add(ky);
                        cache.kerko(nga, te, profil);
                    }
                }
            }
            int skaji = 1 + rast.nextInt(5);
            int tipi = rast.nextInt(3);
            Rruge para = skaj(prov, skaji);
            Rruge pas = tipi == 0 ? ndrysho(para, para.distanca(), para.kapaciteti(), false)
                    : ndrysho(para, tipi == 1 ? para.distanca() + 20 : 0.5,
                            para.kapaciteti(), true);
            Graf pasProv = kopjeMeSkaj(prov, pas);
            cache.perditesoGraf(pasProv, skaji, tipi == 2);
            for (var k : kerkesat) {
                barazoRrugen(cache.kerko(k.nga(), k.te(), k.profili()),
                        Dijkstra.gjejRrugen(pasProv, k.nga(), k.te(), k.profili()));
            }
        }
        ok("80 raste me seed 2026: cache selektiv = Dijkstra i plote per 60 kerkesa", true);

        System.out.println("TE GJITHA TESTET E FAZES 6 KALUAN: " + kaluan + "/" + kaluan);
    }
}
