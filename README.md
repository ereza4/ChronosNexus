# Chronos Nexus

Optimizimi autonom i një civilizimi ndëryjor. Projekt individual për lëndën
**Dizajni dhe Analiza e Algoritmeve**.

## 1. Ideja

Galaktika është një graf i drejtuar: planetët janë kulme, rrugët janë skaje.
Disa planetë kanë tepricë resursesh, të tjerët kanë mungesë. Sistemi punon në
këtë varg:

1. **Parashikimi** gjen planetët që do të mbeten pa resurse dhe sa ditë kanë.
2. **Min-Cost Flow** vendos sa njësi i dërgohen çdo planeti nga cili furnizues.
3. Çdo transferim bëhet një **mision** (origjinë, destinacion, sasi, afat).
4. **Greedy + Local Search** vendos cilës anije i caktohet çdo mision.
5. **A\*** gjen rrugën për çdo mision.
6. **Knapsack** zgjedh çfarë infrastrukture ndërtohet me buxhetin e dhënë.
7. Kur ndodh një ngjarje, **ri-planifikimi me cache** rillogarit vetëm çfarë
   preket.

Dallimi mes dy pjesëve që duken të ngjashme:
- **Min-Cost Flow** vendos *sa* dërgohet *nga kush te kush* (sasitë).
- **Planifikimi i misioneve** vendos *cila anije* e bën çdo transferim dhe *kur*
  (kapaciteti, afati, disponueshmëria).

Nuk përdor asnjë librari të jashtme optimizimi. Çdo algoritëm është shkruar nga
unë.

## 2. Algoritmet dhe pse i zgjodha

| Nënproblemi | Algoritmi | Baseline | Pse |
|---|---|---|---|
| Gjetja e rrugës | A* | Dijkstra | Kosto e njëjtë optimale, por synon të eksplorojë më pak nyje falë koordinatave |
| Shpërndarja e resurseve | Min-Cost Flow (Successive Shortest Paths me potentials) | Greedy: dërgo nga burimi më i afërt | Transporti është problem flow, zgjidhet optimalisht në kohë polinomiale |
| Infrastruktura | Knapsack 0/1 (programim dinamik) | Greedy sipas vlerës/kostos | Zgjidhje ekzakte, e thjeshtë për t'u provuar |
| Misionet (NP-hard) | Greedy sipas prioritetit + Local Search | Greedy pa Local Search | Zgjidhja ekzakte është e pamundur për mijëra misione |
| Ngjarjet | Ri-planifikim me cache dhe invalidim selektiv | Rillogaritje e plotë e të gjitha kërkesave | Adaptimi im (shih 8) |

## 3. Formulat

### 3.1 Kosto e një rruge (multi-objektiv)

    kosto(e) = w1*d' + w2*f' + w3*t' + w4*r

ku `d'`, `f'`, `t'` janë distanca, karburanti dhe koha e skajit të normalizuara
duke u pjesëtuar me maksimumin përkatës në gjithë grafin (konstante fikse për
dataset-in), dhe `r` është rreziku, që është tashmë në [0,1]. Kështu asnjë njësi
nuk dominon. Peshat mbeten fikse gjatë një kërkimi.

| Lloji i misionit | w1 distanca | w2 karburanti | w3 koha | w4 rreziku |
|---|---|---|---|---|
| Mjekësor (urgjent) | 0.1 | 0.1 | 0.5 | 0.3 |
| Ushqim / ujë | 0.2 | 0.2 | 0.4 | 0.2 |
| Ngarkesë e zakonshme | 0.3 | 0.5 | 0.1 | 0.1 |

Arsyeja: misionet urgjente kujdesen për kohën dhe sigurinë, ngarkesat e
zakonshme për karburantin. Peshat janë vlera fillestare dhe mund të ndryshojnë
pas eksperimenteve.

### 3.2 Kosto e pritur me pasiguri

    kostoPritur(e) = kosto(e) + (1 - besueshmeria(e)) * P_rruge

`P_rruge` është penaliteti për një rrugë që dështon, në të njëjtat njësi të
normalizuara (vlera fillestare: 1.0). Kosto e pritur është gjithmonë ≥ 0.
Pasiguria e kohës së udhëtimit (p.sh. 8-15 orë) trajtohet duke përdorur kohën e
pritur si `t` dhe duke mbajtur intervalin për raportim.

### 3.3 Heuristika e A*

    h(u) = k * distancaEuklidiane(u, destinacioni)

    k = min mbi të gjitha rrugët e disponueshme e:  kostoPritur(e) / distancaEuklidiane(e)

Pra `k` është **minimumi** i raporteve, jo mesatarja. Kushtet që e bëjnë
`h` të pranueshme (kufi i poshtëm i kostos reale):

1. Çdo kosto është ≥ 0.
2. Gjatësia e çdo rruge ≥ distanca Euklidiane mes dy skajeve (e garanton
   gjeneratori).
3. Nuk ka lidhje "teleportuese" me koordinata që nuk përputhen (për wormhole-t,
   koordinatat e skajeve vendosen vetë në gjenerator, ose `h = 0` për ta).

Nën këto kushte, çdo rrugë nga `u` te destinacioni ka kosto ≥ `h(u)`, prandaj
A* kthen koston optimale. Nëse një ngjarje ul koston e një skaji, `k` rillogaritet.
Provë praktike: për shumë çifte burim-destinacion, kostoja e A* duhet të jetë
identike me Dijkstra; ky është një test i detyrueshëm.

### 3.4 Parashikimi i mungesës

    nëse konsumi <= prodhimi:  nuk ka mungesë (stoku nuk bie)
    përndryshe:  ditet = (stoku - stokuSigurise) / (konsumi - prodhimi)

Nëse `ditet` < pragu (fillimisht 30 ditë, më i madh se koha tipike e udhëtimit
plus buferi), krijohet mision furnizimi. Supozim: konsumi dhe prodhimi janë të
qëndrueshëm; kur një ngjarje i ndryshon (p.sh. prodhimi bie 60%), parashikimi
rillogaritet për atë planet.

### 3.5 Min-Cost Flow (një rrjet për çdo lloj resursi)

Për çdo lloj resursi (ushqim, ujë, ilaçe...) ndërtohet një rrjet i veçantë.

    minimizo   Σ kosto(u,v) * rrjedha(u,v)
    me kushtet 0 <= rrjedha(u,v) <= kapaciteti(u,v)
               ruajtje rrjedhe në çdo kulm të ndërmjetëm

Rrjeti:
- **Burim S** → planetët me tepricë, kapaciteti = tepricës së tyre, kosto 0.
- **Planetët me tepricë ... planetët me mungesë**: rrugët reale, me kosto
  `kostoPritur` dhe kapacitetin e rrugës.
- **Planetët me mungesë → shkarkues T**, kapaciteti = nevojës së tyre, kosto 0.
- **Burim rezervë R → planetët me mungesë**, kapaciteti = nevojës, kosto `P`
  (penaliteti i mungesës për njësi, shumë më i lartë se çdo rrugë reale).

Kërkohet të dërgohet rrjedhë totale = gjithë nevoja. Nëse rrugët reale nuk e
mbulojnë një nevojë, flow-ja merr nga R me koston `P`. Mungesa e pambuluar e matur
është rrjedha që vjen nga R. Kështu problemi ka gjithmonë zgjidhje dhe mungesat
ndëshkohen brenda flow-t.

Metoda: Successive Shortest Paths. Kostot fillestare janë ≥ 0, prandaj Dijkstra
punon që nga fillimi; në rrjetin rezidual përdoren **potentials** (kosto të
reduktuara) që mbeten jonegative.

### 3.6 Knapsack (infrastruktura)

    maksimizo   Σ vlera_i * x_i
    me kushtin  Σ kosto_i * x_i <= buxheti,   x_i ∈ {0,1}

    vlera_i = 0.4*ndikimiResurse + 0.3*vleraStrategjike
            + 0.2*ndikimiPopullsi + 0.1*ndikimiEnergji

(të katër ndikimet normalizohen në [0,1]). Kostot janë numra të plotë, që DP të
mund të përdorë buxhetin si dimension. Peshat: resurset peshojnë më shumë sepse
mungesa është rreziku kryesor.

### 3.7 Prioriteti i misionit

    prioriteti = rendesia * 100 / max(1, afati - kohaAktuale)

Sa më e madhe rëndësia dhe sa më afër afati, aq më lart renditet misioni.

### 3.8 Piketimi total

    Score =  0.35*mbijetesa + 0.25*siguriaResurseve + 0.20*suksesiMisioneve
           + 0.10*zhvillimiInfrastruktures
           - 0.05*kostoTransportit - 0.03*rreziku - 0.02*humbjaResurseve

Çdo komponent është në [0,1]:

| Komponenti | Përkufizimi |
|---|---|
| mbijetesa | popullsia e planetëve pa mungesë kritike / popullsia totale |
| siguriaResurseve | 1 - mungesa e pambuluar / nevoja totale |
| suksesiMisioneve | misione të përfunduara në afat / misione gjithsej |
| zhvillimiInfrastruktures | vlera e ndërtuar / vlera e të gjitha objekteve të mundshme |
| kostoTransportit | kosto reale / kosto e planit baseline (e kufizuar në 1) |
| rreziku | rreziku mesatar i rrugëve të përdorura |
| humbjaResurseve | resurse të humbura (dështime, tejkalim magazinimi) / të transportuara |

Mbijetesa peshon më shumë sepse humbja e njerëzve nuk rikuperohet. Peshat
pozitive bëjnë 0.90, penalitetet 0.10.

## 4. Pseudokod

**A\***

    A*(burimi, dest, pesha):
        g[burimi] = 0; radha = {burimi me f = h(burimi)}
        sa kohë radha nuk është bosh:
            u = nxirr nyjen me f më të vogël
            nëse u == dest: kthe rrugën
            për çdo rrugë të disponueshme (u, v):
                c = g[u] + kostoPritur(u,v)
                nëse c < g[v]: g[v] = c; prindi[v] = u; vendos v me f = c + h(v)

**Greedy + Local Search për misionet**

    renditi misionet sipas prioritetit (zbritës)
    për çdo mision: cakto anijen e lirë që plotëson kapacitetin, afatin dhe
                    karburantin, me koston më të vogël; nëse s'ka, mision i shtyrë
    përsërit deri në I iteracione, ose deri sa N herë radhazi pa përmirësim:
        zgjidh dy misione m1, m2 rastësisht
        ndërro anijet e tyre (ose zhvendos m1 te një anije tjetër e lirë)
        nëse të dy caktimet e reja plotësojnë kapacitetin, afatin dhe karburantin
           dhe Score përmirësohet: ruaje
        përndryshe: kthe mbrapsht

Lloji i ndërrimit të lejuar: ndërrim anijesh mes dy misioneve ose zhvendosje e një
misioni te anije tjetër. Kufizimet kontrollohen para pranimit, prandaj zgjidhja
mbetet gjithmonë e vlefshme.

**Cache me invalidim selektiv**

    cache: (burim, dest, lloj) -> (rruga, kosto)
    indeks: skaj -> bashkësia e hyrjeve të cache që e përdorin

    kur një skaj e ndryshon:
        për çdo hyrje në indeks[e]: shëno si të prekur dhe fshije
        rillogarit me A* vetëm kërkesat e prekura kur kërkohen
        hyrjet e tjera mbeten të pandryshuara

## 5. Kompleksiteti (teorik)

| Algoritmi | Koha (më e keqja) | Hapësira |
|---|---|---|
| Dijkstra | O((V + E) log V) | O(V) |
| A* | O((V + E) log V) në rastin më të keq; numri real i nyjeve varet nga heuristika, prandaj matet | O(V) |
| Min-Cost Flow (SSP, potentials, Dijkstra) | O(F * (V + E) log V), F = numri i iteracioneve (rrugëve shtuese), që varet nga kapacitetet dhe rrjedha totale | O(V + E) |
| Knapsack DP | O(n * B), B = buxheti (pseudo-polinomial) | O(B) |
| Greedy | O(M log M + M * S), M misione, S anije | O(M + S) |
| Local Search | O(I * kontrolli i kufizimeve) | O(M) |
| Cache | gjetja e hyrjeve të prekura O(k), rillogaritja O(k * (V + E) log V) për k kërkesa të prekura | O(R * L) |

Korrektësia: A* me heuristikë të pranueshme jep koston optimale; Knapsack DP dhe
Min-Cost Flow janë ekzakte. Greedy + Local Search është heuristikë dhe nuk garanton
optimumin; krahasohet me Greedy të thjeshtë.

## 6. Supozimet

- Koha matet në orë, distanca në njësi galaktike, ditët për parashikim.
- Një anije bart një lloj ngarkese për një mision.
- Resurset prodhohen dhe konsumohen me ritëm konstant ditor.
- Grafi është i drejtuar.
- Ngjarjet vijnë njëra pas tjetrës.
- Peshat dhe pragjet janë vlera fillestare të justifikuara, jo të vërteta absolute.

## 7. NP-hard dhe pse përdor heuristika

Caktimi i misioneve te anijet me afate, kapacitete dhe prioritete i ngjan
job-shop scheduling dhe bin packing, që janë NP-hard. Për mijëra misione, zgjidhja
ekzakte kërkon kohë eksponenciale, prandaj përdor Greedy për zgjidhje fillestare
dhe Local Search për përmirësim.

## 8. Ngjarjet dhe ri-planifikimi

Cache ruan rrugën dhe koston për kërkesat e përsëritura burim-destinacion. Një
indeks `skaj -> hyrjet e cache` lejon të gjendet menjëherë çfarë preket.

| Ngjarja | Lloji | Trajtimi |
|---|---|---|
| Rruga bllokohet, vrima e krimbit shembet | Rritje kostoje / heqje | Invalido vetëm hyrjet që përdorin skajin (e sigurt) |
| Rruga bëhet më e rrezikshme | Rritje kostoje | Njëlloj |
| Anija prishet | Burim | Misionet e saj ri-caktohen te anije të tjera |
| Prodhimi bie 60% | Të dhëna planeti | Rillogaritet parashikimi dhe flow-ja e atij resursi |
| Mision i ri urgjent | Hyrje e re | Futet sipas prioritetit; Local Search vetëm lokalisht |
| Rruga shtohet ose bëhet më e lirë | Ulje kostoje | **Kufizim:** rrugët e tjera mund të mos jenë më optimale, prandaj invalidohet më gjerë (cache pastrohet plotësisht) |

**Kufizim i hapur:** invalidimi vetëm i rrugëve që përmbajnë skajin është i sigurt
kur skaji hiqet ose shtrenjtohet. Kur kostoja bie ose shtohet rrugë e re, cache
pastrohet plotësisht. Pra përfitimi i ri-planifikimit selektiv vlen për ngjarjet
që e rrisin koston, dhe këtë e masin në eksperimente.

Çfarë nuk rillogaritet: rrugët që nuk e prekin skajin e ndryshuar, infrastruktura
e vendosur dhe misionet që nuk varen nga objekti i prekur.

## 9. Formati i të dhënave (CSV)

Njësitë: distanca në njësi galaktike, koha në orë, karburanti në njësi karburanti,
rreziku dhe besueshmëria në [0,1].

| Skedari | Kolonat |
|---|---|
| planetet.csv | id, x, y, popullsia, prodhimi, konsumi, stoku, kapacitetiMagazinimit, teknologjia, mbrojtja, rendesiaStrategjike |
| rruget.csv | id, nga, te, distanca, koha, karburanti, rreziku, kapaciteti, besueshmeria, disponueshme |
| anijet.csv | id, vendndodhja, kapacitetiNgarkeses, kapacitetiKarburantit, karburantiAktual, shpejtesia, disponueshmeriaNeOre, besueshmeria, kostoOperimi |
| misionet.csv | id, nga, te, lloji, sasia, afati, prioriteti, rendesia |
| infrastruktura.csv | id, emri, kostoja, ndikimiResurse, ndikimiPopullsi, ndikimiEnergji, vleraStrategjike, kohaNdertimit |
| ngjarjet.csv | koha, lloji, objekti, ashpersia |

## 10. Dataset-et dhe riprodhueshmëria

| Madhësia | Planetë | Rrugë | Misione |
|---|---|---|---|
| Small | 100 | 500 | 50 |
| Medium | 1,000 | 10,000 | 500 |
| Large | 10,000 | 100,000 | 5,000 |

Dataset-et gjenerohen me `scripts/gjenero_dataset.py` me **seed fiks** (pjesë e
konfigurimit të çdo eksperimenti): planetët vendosen në grumbuj (klasterë) me disa
hub-e që i lidhin ato, dhe gjatësia e rrugës është gjithmonë ≥ distanca Euklidiane.
Vetëm Small ruhet në repo. Çdo eksperiment ruan seed-in, peshat dhe parametrat.

## 11. Eksperimentet e planifikuara

1. Nyje të eksploruara dhe kohë: A* kundrejt Dijkstra (Small, Medium, Large), me
   test që kostot janë identike.
2. Si ndryshon numri i nyjeve të eksploruara dhe kostoja kur rritet pesha e
   rrezikut `w4`.
3. Koha e ri-planifikimit: cache selektive kundrejt rillogaritjes së plotë.
4. Cilësia: Greedy + Local Search kundrejt Greedy të thjeshtë.
5. Knapsack DP kundrejt Greedy sipas vlerës/kostos.
6. Min-Cost Flow kundrejt Greedy "burimi më i afërt".
7. Koha dhe memoria sipas madhësisë së dataset-it.

## 12. Struktura e projektit

    src/
      Main.java
      model/         Planet, Rruge, Anije, Mision, Infrastrukture, Ngjarje
      graf/          Graf, LexuesIDhenave
      algoritme/     KostoRruges, Dijkstra, AStar, MinCostFlow, KnapsackDP,
                     KnapsackGreedy, Parashikuesi, Greedy, LocalSearch,
                     CacheRrugesh, RiPlanifikimi
      statistika/    Matesi, Piketimi
    scripts/         gjenero_dataset.py, grafike.py
    data/small/
    tests/
    docs/ideja.md

## 13. Ekzekutimi

    javac -d out src/Main.java
    java -cp out Main

Kërkon JDK 17 ose më të ri. Skriptet Python kërkojnë Python 3 dhe matplotlib.

## 14. Statusi

- [x] Struktura e repos
- [ ] Formati CSV dhe gjeneratori me seed
- [ ] Graf dhe leximi i të dhënave
- [ ] Dijkstra dhe A* (me test A* = Dijkstra)
- [ ] Knapsack
- [ ] Parashikimi i mungesave
- [ ] Min-Cost Flow
- [ ] Misionet (Greedy + Local Search)
- [ ] Cache dhe ri-planifikimi
- [ ] Eksperimentet dhe grafikët

## 15. Rezultate

Do të plotësohen vetëm me numra të matur (tabela dhe grafikë).

## 16. Provova dhe dështova

Do të shtohet gjatë punës, vetëm me gjëra që i kam provuar vërtet: çfarë provova,
çfarë rezultoi, pse zgjodha zgjidhjen aktuale.

## 17. Kufizimet

- Cache selektive është e sigurt vetëm për ngjarje që e rrisin koston.
- Parashikimi supozon konsum dhe prodhim të qëndrueshëm.
- Greedy + Local Search nuk garanton optimumin.
- Peshat e piketimit janë të zgjedhura me arsyetim, jo të provuara si optimale.