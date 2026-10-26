# Chronos Nexus

Optimizimi autonom i një civilizimi ndëryjor. Projekt individual për lëndën
**Dizajni dhe Analiza e Algoritmeve**.

## 1. Ideja

Galaktika është një graf: planetët janë kulme, rrugët janë skaje. Disa planetë
kanë tepricë resursesh, të tjerët kanë mungesë. Anijet i bartin resurset mes
tyre. Sistemi:

1. gjen rrugët më të mira mes planetëve,
2. vendos kush i dërgon çfarë kujt,
3. zgjedh çfarë infrastrukture ndërtohet me buxhet të kufizuar,
4. cakton misionet te anijet,
5. parashikon mungesat para se të ndodhin,
6. kur ndodh një ngjarje (rrugë e bllokuar, anije e prishur), rillogarit
   vetëm pjesën e prekur dhe jo gjithçka nga e para.

## 2. Algoritmet dhe pse i zgjodha

| Nënproblemi | Algoritmi | Baseline për krahasim | Pse |
|---|---|---|---|
| Gjetja e rrugës | A* | Dijkstra | Njëlloj optimal, por eksploron më pak nyje falë koordinatave |
| Shpërndarja e resurseve | Min-Cost Flow (Successive Shortest Paths) | Greedy: dërgo nga burimi më i afërt | Transporti është problem flow, zgjidhet optimalisht në kohë polinomiale |
| Infrastruktura | Knapsack 0/1 (programim dinamik) | Greedy sipas vlerës/kostos | Zgjidhje ekzakte, e thjeshtë për t'u provuar |
| Misionet (NP-hard) | Greedy + Local Search | Greedy pa Local Search | Zgjidhje ekzakte është e pamundur për mijëra misione |
| Ngjarjet | Ri-planifikim inkremental me cache | Rillogaritje e plotë | Pjesa ime origjinale |



## 3. Formulat

### 3.1 Kosto e një rruge (multi-objektiv)

    kosto = w1*distanca + w2*karburanti + w3*koha + w4*rreziku

Peshat ndryshojnë sipas llojit të misionit:

| Lloji i misionit | w1 distanca | w2 karburanti | w3 koha | w4 rreziku |
|---|---|---|---|---|
| Mjekësor (urgjent) | 0.1 | 0.1 | 0.5 | 0.3 |
| Ushqim / ujë | 0.2 | 0.2 | 0.4 | 0.2 |
| Ngarkesë e zakonshme | 0.3 | 0.5 | 0.1 | 0.1 |

Arsyeja: misionet urgjente kujdesen për kohën dhe sigurinë, ndërsa ngarkesat e
zakonshme kujdesen për koston e karburantit. Vlerat e të katër përbërësve
normalizohen në intervalin [0,1] para se të peshohen, që asnjë njësi (p.sh.
distanca me vlera të mëdha) të mos dominojë.

### 3.2 Kosto e pritur me pasiguri

    kostoPritur = kosto + (1 - besueshmeria) * penaliteti

Një rrugë me besueshmëri 0.97 dhe një me 0.90 kanë kosto bazë të njëjtë, por e
dyta ndëshkohet më shumë. `penaliteti` është një konstante e madhe (fillimisht
përafërsisht kostoja e një misioni të dështuar).

### 3.3 Heuristika e A*

    h(u) = k * distancaEuklidiane(u, destinacioni)

ku `k` është raporti më i vogël `kostoPritur / distancë` mes të gjitha rrugëve
të grafit. Kështu `h` nuk e mbivlerëson kurrë koston reale, pra është e
**pranueshme**, dhe A* garanton rrugën optimale (të njëjtën kosto si Dijkstra).
Kusht: gjeneratori siguron që gjatësia e çdo rruge është ≥ distanca Euklidiane
mes dy skajeve të saj.

### 3.4 Parashikimi i mungesës

    ditetDerisaMbaron = stoku / (konsumi - prodhimi)      kur konsumi > prodhimi

Nëse rezultati është më i vogël se pragu **30 ditë**, krijohet automatikisht një
mision furnizimi. Pragu është më i madh se koha tipike e udhëtimit, kështu
dërgesa mbërrin para se stoku të mbarojë.

### 3.5 Min-Cost Flow

    minimizo   Σ kosto(u,v) * rrjedha(u,v)
    me kushtet 0 <= rrjedha(u,v) <= kapaciteti(u,v)
               rrjedha që hyn = rrjedha që del (për çdo kulm të ndërmjetëm)

Modelimi: një burim fiktiv lidhet me planetët me tepricë (kapaciteti = tepricës),
planetët me mungesë lidhen me një shkarkues fiktiv (kapaciteti = nevojës).
Mungesa e pambuluar modelohet si skaj me kosto shumë të lartë direkt nga burimi
te shkarkuesi, kështu mungesat ndëshkohen brenda vetë flow-t.

### 3.6 Knapsack (infrastruktura)

    maksimizo   Σ vlera_i * x_i
    me kushtin  Σ kosto_i * x_i <= buxheti,   x_i ∈ {0,1}

    vlera_i = 0.4*ndikimiResurse + 0.3*vleraStrategjike + 0.2*ndikimiPopullsi + 0.1*ndikimiEnergji

Peshat: resurset peshojnë më shumë sepse mungesa është rreziku kryesor.

### 3.7 Prioriteti i misionit

    prioriteti = rendesia * 100 / max(1, afati - kohaAktuale)

Sa më e madhe rëndësia dhe sa më afër afati, aq më lart renditet misioni.
Misionet e renditura zbresin nga prioriteti më i lartë te më i ulëti.

### 3.8 Piketimi total

    Score =  0.35*mbijetesaPopullsise
           + 0.25*sigurimiResurseve
           + 0.20*suksesiMisioneve
           + 0.10*zhvillimiInfrastruktures
           - 0.05*kostoTransportit
           - 0.03*rreziku
           - 0.02*humbjaResurseve

Të gjitha komponentët normalizohen në [0,1]. Mbijetesa e popullsisë ka peshën
më të madhe sepse humbja e njerëzve nuk rikuperohet.

## 4. Pseudokod i shkurtër

**A\***

    A*(burimi, destinacioni, pesha):
        g[burimi] = 0; vendos burimin në radhën me prioritet sipas g + h
        sa kohë radha nuk është bosh:
            u = nxirr nyjen me f më të vogël
            nëse u == destinacioni: kthe rrugën
            për çdo rrugë të disponueshme (u, v):
                nëse g[u] + kostoPritur(u,v) < g[v]:
                    g[v] = g[u] + kostoPritur(u,v); prindi[v] = u
                    vendos v në radhë me f = g[v] + h(v)

**Greedy + Local Search për misionet**

    renditi misionet sipas prioritetit (zbritës)
    për çdo mision:
        cakto anijen e lirë me kapacitet të mjaftueshëm dhe kosto më të vogël
    përsërit N herë:
        zgjidh dy misione rastësisht dhe këmbeji anijet
        nëse piketimi përmirësohet dhe kufizimet plotësohen: ruaje ndërrimin
        përndryshe: kthe mbrapsht

**Ri-planifikimi inkremental**

    gjatë llogaritjes: për çdo rrugë të ruajtur, regjistro cilat skaje përdor
    kur ndodh ngjarje që prek skajin e:
        gjej rrugët e cache-uara që përmbajnë e
        fshiji vetëm ato dhe rillogariti me A*
        rrugët e tjera mbeten të pandryshuara

## 5. Kompleksiteti (teorik)

| Algoritmi | Koha (më e keqja) | Hapësira |
|---|---|---|
| Dijkstra | O((V + E) log V) | O(V) |
| A* | O((V + E) log V) në rastin më të keq, praktikisht shumë më pak nyje | O(V) |
| Min-Cost Flow (SSP me Dijkstra) | O(F * (V + E) log V), F = njësitë e flow-t | O(V + E) |
| Knapsack DP | O(n * B), B = buxheti | O(B) |
| Greedy | O(M log M + M * S), M misione, S anije | O(M + S) |
| Local Search | O(I * M), I = numri i iteracioneve | O(M) |
| Ri-planifikim inkremental | O(k * (V + E) log V), k = rrugët e prekura, k << gjithë rrugët | O(R * L), R rrugë në cache, L gjatësia mesatare |

Korrektësia: A* me heuristikë të pranueshme jep koston optimale; Knapsack DP dhe
Min-Cost Flow janë ekzakte. Greedy + Local Search nuk garanton optimumin: është
heuristikë, dhe do ta krahasoj me Greedy të thjeshtë.

## 6. Supozimet

- Koha matet në orë, distanca në njësi galaktike.
- Një anije bart një lloj ngarkese për një mision.
- Resurset konsumohen dhe prodhohen me ritëm konstant ditor.
- Grafi është i drejtuar (një rrugë A→B nuk do të thotë domosdoshmërisht B→A).
- Ngjarjet vijnë njëra pas tjetrës, jo njëkohësisht.

## 7. NP-hard dhe pse përdor heuristika

Caktimi i misioneve te anijet me afate, kapacitete dhe prioritete është
probleme i llojit të job-shop scheduling / bin packing, që janë NP-hard. Për
mijëra misione, algoritmi ekzakt do të kërkonte kohë eksponenciale, prandaj
përdor Greedy për zgjidhje fillestare dhe Local Search për ta përmirësuar.

## 8. Ngjarjet dinamike që trajtoj

| Ngjarja | Çfarë rillogaritet |
|---|---|
| Rruga bllokohet / vrima e krimbit shembet | Vetëm rrugët në cache që e përdorin atë skaj |
| Anija prishet | Misionet e saj ri-caktohen te anije të tjera |
| Prodhimi bie 60% | Parashikimi i planetit dhe flow-ja e tij |
| Mision i ri urgjent | Futet në radhën e prioritetit; Local Search vetëm lokalisht |
| Rruga bëhet më e rrezikshme | Rishikohet pesha e skajit dhe rrugët që e përdorin |

Çfarë **nuk** rillogaritet: rrugët që nuk e prekin skajin e ndryshuar,
infrastruktura e vendosur dhe misionet që nuk varen nga objekti i prekur.

## 9. Datasets

| Madhësia | Planetë | Rrugë | Misione |
|---|---|---|---|
| Small | 100 | 500 | 50 |
| Medium | 1,000 | 10,000 | 500 |
| Large | 10,000 | 100,000 | 5,000 |

Dataset-et gjenerohen me `scripts/gjenero_dataset.py`: planetët vendosen në
grumbuj (klasterë) me disa hub-e që i lidhin ato. Vetëm Small ruhet në repo.

## 10. Eksperimentet e planifikuara

1. Nyje të eksploruara: A* kundrejt Dijkstra (Small, Medium, Large).
2. Koha e ri-planifikimit: inkremental kundrejt rillogaritjes së plotë.
3. Cilësia: Greedy + Local Search kundrejt Greedy të thjeshtë.
4. Knapsack DP kundrejt Greedy sipas vlerës/kostos.
5. Koha dhe memoria sipas madhësisë së dataset-it.
6. Si ndryshon numri i nyjeve të eksploruara kur rritet pesha e rrezikut `w4`.

## 11. Struktura e projektit

    src/
      Main.java
      graf/            Graf, Planet, Rruge
      rrugezim/        Dijkstra, AStar
      flow/            MinCostFlow
      infrastrukture/  Knapsack
      misione/         Greedy, LocalSearch
      ngjarje/         RiPlanifikimi, Cache
    scripts/           gjenero_dataset.py, grafike.py
    data/small/
    docs/ideja.md

## 12. Ekzekutimi

    javac -d out src/Main.java
    java -cp out Main

Kërkon JDK 17 ose më të ri. Skriptet Python kërkojnë Python 3 dhe matplotlib.

## 13. Statusi

- [x] Struktura e repos
- [ ] Graf dhe gjeneratori i dataset-eve
- [ ] Dijkstra dhe A*
- [ ] Knapsack
- [ ] Min-Cost Flow
- [ ] Misionet (Greedy + Local Search)
- [ ] Parashikimi i mungesave
- [ ] Ri-planifikimi inkremental
- [ ] Eksperimentet dhe grafikët

## 14. Rezultate

Do të plotësohen pas eksperimenteve (tabela dhe grafikë).

## 15. Provova dhe dështova

Do të shtohet gjatë punës: çfarë provova, çfarë rezultoi, pse ndryshova.

## 16. Kufizimet

Do të shtohen në fund.