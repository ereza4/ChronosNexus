# Chronos Nexus

**Autonomous Interstellar Civilization Optimization**  
Projekt individual — **Dizajni dhe Analiza e Algoritmeve**  
**Java 25 · Python 3.14 · CSV · Windows · pa Maven/Gradle**

Chronos Nexus optimizon vendime për një civilizim ndëryjor mbi një **graf të drejtuar, të peshuar dhe dinamik**. Sistemi planifikon rrugë, parashikon mungesa, shpërndan resurse, cakton anije, zgjedh projekte infrastrukturore, trajton ngjarje dhe vlerëson veçmas cilësinë e planit dhe rezultatet faktike të simuluara. Përfshin simulimin e një plani statik (determinist ose me pasiguri), si dhe një mënyrë të veçantë kronologjike deterministe që ndërthur stokun, misionet, ngjarjet dhe ndërtimet. Sistemi përdoret nga linja e komandave dhe përmes një dashboard-i lokal opsional për vizualizimin dhe analizën e algoritmeve. **Nuk pretendohet optimum global**.

## Përmbledhje

Qëllimi i projektit është të ndërtojë një sistem autonom vendimmarrjeje që balancon cilësinë e planeve me koston llogaritëse në një galaktikë dinamike. Zgjidhja kombinon Dijkstra, programimin dinamik për Knapsack 0/1 dhe heuristikat Greedy, të zgjeruara me kërkim në grafin e kthyer, indekse, pruning, cache dhe ri-planifikim selektiv. Politika adaptive zgjedh strategjinë sipas karakteristikave të problemit dhe kufizimeve të memories.

Vlerësimi eksperimental përfshin pesë madhësi grafi, nga 5 deri në 100 000 planetë, 525 regjistrime kohore të konsoliduara nga seri të dallueshme matjesh dhe katër prova shtesë të shkallëzueshmërisë. Në skenarët e matur, cache-i selektiv redukton deri në 95% kërkimet Dijkstra, ndërsa indeksi i anijeve shmang deri në 99.70% të vizitave ndaj kandidatëve potencialë. Programimi dinamik jep vlerë të barabartë ose më të lartë se Greedy në të 12 skenarët Knapsack. Këto rezultate karakterizojnë komponentët e matur dhe nuk përbëjnë garanci për optimum global.

Kompilimi dhe të 854 kontrollet automatike (826 Java dhe 28 Python) kanë kaluar në një kopje të pastër lokale të repository-t në Windows, me Java 25.0.2 dhe Python 3.14.3, pa rezultatet eksperimentale lokale. Integrimi statik është verifikuar deri në Large; simulimi kronologjik me grupim përfundon në Large në 38.537 s. Në Extreme, 40 kërkime rrugësh përfundojnë në 4.581 s, ndërsa simulimi i integruar tejkalon kufijtë eksperimentalë prej 120 dhe 600 s.

## Përmbajtja

1. [Përdorimi i projektit](#1-përdorimi-i-projektit)
2. [Arkitektura dhe funksionalitetet](#2-arkitektura-dhe-funksionalitetet)
3. [Modeli matematik](#3-modeli-matematik)
4. [Projektimi i algoritmeve dhe korrektësia](#4-projektimi-i-algoritmeve-dhe-korrektësia)
5. [Kompleksiteti teorik](#5-kompleksiteti-teorik)
6. [Të dhënat dhe riprodhueshmëria](#6-të-dhënat-dhe-riprodhueshmëria)
7. [Eksperimentet dhe rezultatet](#7-eksperimentet-dhe-rezultatet)
8. [Testet automatike](#8-testet-automatike)
9. [Struktura e projektit](#9-struktura-e-projektit)
10. [Supozimet dhe kufizimet](#10-supozimet-dhe-kufizimet)
11. [Përfundimet](#11-përfundimet)

## 1. Përdorimi i projektit

Projektit i nevojiten `javac` dhe `java` në `PATH`, si dhe Python për gjenerimin dhe testet e dataset-eve. Për grafikë nevojitet `matplotlib`. Ekzekuto komandat nga rrënja e projektit:

```bat
.\kompilo.bat
.\testo_gjithcka.bat
java -cp out Main --help
java -cp out Main integrim data\test5 7 2 100 pa
java -cp out Main integrim data\test5 7 2 100 blloko:5
java -cp out Main simulim data\test5 336 100
```

Argumentet e `Main integrim` janë `[dosjaCSV] [horizontDite] [diteRezerve] [buxheti] [ngjarja]`. Ngjarja mund të jetë `demo`, `pa`, `blloko:ID`, `hap:ID`, `prish:ID` ose `prodhim:ID:LLOJ:VLERE`. `Main` integron optimizimin e planit, por **nuk** e ekzekuton automatikisht simulimin kohor të misioneve. Simulimi kronologjik nis veçmas me `Main simulim [dosjaCSV] [orë] [buxheti]` (horizont parashikimi 7 ditë dhe rezervë 2 ditë të fiksuara në demonstrim).

Të gjitha demonstrimet nisen nga `Main` me nënkomanda. Shih `java -cp out Main --help`. Sintaksa e mëparshme `Main <dosja> ...` ruhet për dosje ekzistuese. Klasat e matjeve mbeten të disponueshme edhe drejtpërdrejt për skriptet ekzistuese.

| Qëllimi | Komanda pas kompilimit | Skedari burimor |
|---|---|---|
| Leximi i grafit | `java -cp out Main graf data\test5` | `src/Demonstrime.java` |
| Kërkimi i rrugëve | `java -cp out Main rruge 1 5 FURNIZIM data\test5` | `src/Demonstrime.java` |
| Infrastruktura — krahasimi DP/Greedy | `java -cp out Main infrastrukture 100` | `src/Demonstrime.java` |
| Ndërtimet me afat dhe efektet | `java -cp out Main ndertime 100 data\test5` | `src/Demonstrime.java` |
| Resurset | `java -cp out Main resurse 7 2 data\test5` | `src/Demonstrime.java` |
| Misionet | `java -cp out Main misione 7 2 data\test5` | `src/Demonstrime.java` |
| Cache dhe ri-planifikim | `java -cp out Main riplanifikim 7 2 data\test5` | `src/Demonstrime.java` |
| Ngjarjet me kohë | `java -cp out Main ngjarje data\test5 data\shembuj\ngjarjet_kohore.csv 7` | `src/Demonstrime.java` |
| Kolonitë dhe stacionet | `java -cp out Main vendndodhje data\test5` | `src/Demonstrime.java` |
| Simulimi determinist | `java -cp out Main ekzekutim data\test5 168` | `src/DemonstrimeSimulimi.java` |
| Simulimi me pasiguri | `java -cp out Main pasiguri data\test5 168 2026 4` | `src/DemonstrimeSimulimi.java` |
| Eksperimenti Monte Carlo mbi plan statik | `java -cp out Main matje-pasigurie data\test5 6 200 2026 0,4,8 rezultate\pasiguri_prova.csv rezultate\pasiguri_permbledhje.csv` | `src/MatjePasigurie.java` |
| Simulimi kronologjik i integruar | `java -cp out Main simulim data\test5 336 100` | `src/DemonstrimeSimulimi.java` |
| Krahasimi i algoritmeve | `java -cp out Main eksperimente rruge data\test5 6 0 1 2026` | `src/DemonstrimeEksperimentesh.java` |
| Kontributi algoritmik — 3 skenarë të cache-it | `java -cp out Main eksperimente cache_skenare data\small 80 2 5 2026` | `src/DemonstrimeEksperimentesh.java` |
| Shkallëzueshmëria me buxhet kohor/memorie | `java -cp out Main matje-shkallezueshmeri integruar_grupuar data\medium 30 2048 24 100 40 2026 rezultate\shkallezueshmeri.csv` | `src/MatjeShkallezueshmerie.java` |

Për eksperimentet e përsëritura:

```bat
.\eksperimente.bat algoritme
.\eksperimente.bat large
```

Këto skripte krijojnë ose përditësojnë skedarë te `rezultate/`, `docs/rezultate/` dhe `docs/grafike/`. `scripts/raport_perfundimtar.py` verifikon dhe konsolidon CSV-të, pa i riekzekutuar algoritmet; komandat e sakta jepen në seksionin 7.

### Dashboard-i interaktiv

Dashboard-i është një ndërfaqe lokale opsionale që ekzekuton komandat ekzistuese Java dhe paraqet rezultatet CSV, grafikun e galaktikës, itineraret dhe statistikat me njësitë matëse përkatëse. Nuk kërkon biblioteka shtesë Python ose lidhje interneti.

Nisja nga rrënja e projektit në Windows CMD:

```bat
.\kompilo.bat
dashboard\hap_dashboard.bat
```

Alternativisht, pas kompilimit:

```bat
python dashboard\server.py
```

Shfletuesi hapet automatikisht; adresa lokale shfaqet edhe në CMD. Serveri dëgjon vetëm në `127.0.0.1`. Ndalimi bëhet me `Ctrl+C`. Rikompilimi nevojitet kur ndryshon kodi Java ose mungon dosja `out/`.

Dashboard-i mbështet kërkimin e rrugëve në të pesë dataset-et; Medium dhe Large mbështesin edhe integrimin dhe simulimin. Për grafet e mëdha paraqitet një pamje e kufizuar, ndërsa Java punon mbi grafin e plotë. Dataset-et që mungojnë gjenerohen sipas seksionit 6. Simulimi i integruar Extreme nuk aktivizohet në ndërfaqe për shkak të TIMEOUT-it të dokumentuar. Gjurmimi i Dijkstra-s kufizohet në `test5`, ndërsa tabela vizuale Knapsack DP në `test5` me buxhet 0–200. Gjurmët prodhohen nga kopje të përkohshme të kodit Java me dalje diagnostikuese, pa ndryshuar `src/` ose `out/`; kohët me instrumentim nuk përdoren si benchmark. Rrugët e bllokuara përfaqësojnë gjendjen e grafit, jo dështime të testeve automatike.

## 2. Arkitektura dhe funksionalitetet

### Rrjedha e përpunimit

```text
CSV -> Lexuesit -> Grafi dhe modelet
    -> Parashikimi i mungesave -> Greedy i resurseve
    -> Misionet nga transferimet + kërkesat e jashtme -> Greedy i anijeve
    -> CivilizationScore i planit (bashkë me zgjedhjet Knapsack të infrastrukturës)
    -> Ngjarje -> Invalidim i cache-it / ri-planifikim i nevojshëm

Menaxhimi i ndërtimeve (hyrje e veçantë Main ndertime):
    Knapsack DP -> nisja e projekteve -> afati i ndërtimit
    -> përditësimi i normës së prodhimit -> rillogaritja e planeve

Main simulim (nënkomandë e Main, logjika në SimulimEkzekutimi):
    Graf + anije + Knapsack + kërkesa/ngjarje opsionale
    -> përpunimi i momenteve kohore -> stok / nisje / mbërritje
    -> përfundimi i ndërtimeve dhe ngjarjet -> ri-planifikim i nisjeve të ardhshme
    -> gjendja përfundimtare dhe statistikat e ekzekutimit
    -> VleresimCivilizimi.llogaritFaktik() -> CivilizationScore faktik

Demonstrime të tjera:
    Plani statik + gjendja e kopjuar -> SimulimEkzekutimi (+ PasiguriMisioneve)
    Dataset-et -> Main eksperimente -> CSV -> Python -> grafikë
```

### Komponentët

| Funksionaliteti | Klasat kryesore | Zgjidhja dhe kufijtë |
|---|---|---|
| Grafi dhe rrugët | `Graf`, `LexuesCSV.lexoGraf`, `Dijkstra`, `KostoRruges` | Lista fqinjësie, rrugë të drejtuara, tri profile peshe; **një implementim Dijkstra** me/pa ndalim të hershëm |
| Parashikimi i resurseve | `ParashikimResursesh`, `ParashikimResursi` | Bilanci determinist i stokut, prodhimit dhe konsumit |
| Shpërndarja | `ShperndarjeGreedy`, `PlanTransferimi` | Greedy bazë/me urgjencë, rezervim stoku e kapacitetesh; krijon **plane**, jo dërgesa |
| Anijet dhe misionet | `PlanifikimMisioneve`, `Anije`, `Mision`, `CaktimMisioni` | Greedy sipas radhës/prioritetit me kufizime kapaciteti, karburanti, pozicioni dhe afati |
| Kërkesa të jashtme | `LexuesCSV.lexoKerkesaMisioni`, `KerkeseMisioni` | Lexohen nga CSV; rezervohen pa dyfishim me transferimet e resurseve |
| Infrastruktura | `Knapsack.dp`, `Knapsack.greedy`, `MenaxhimInfrastrukture`, `Infrastrukture` | DP ekzakt për Knapsack 0/1; përfundimi i ndërtimit rrit normën ekzistuese të prodhimit, jo stokun e menjëhershëm; mund të integrohet në rrjedhën kronologjike |
| Ngjarjet dhe cache-i | `CacheRrugesh`, `RiplanifikimSelektiv`, `ProcesuesNgjarjeshKohore` | Invalidim selektiv ose global dhe ri-planifikim; ngjarjet CSV përpunohen sipas orës logjike |
| Simulimi | `SimulimEkzekutimi`, `SimulimEkzekutimi.RezultatEkzekutimi`, `PasiguriMisioneve` | Plani statik determinist/probabilistik dhe mënyra kronologjike deterministe: stok ditor, nisje/mbërritje, ndërtime, ngjarje, ri-planifikim, gjendje përfundimtare e anijeve |
| Vendndodhjet | `MenaxhimVendndodhjesh`, `Planet` | `PLANET`, `KOLONI`, `STACION` mbi të njëjtin model grafi |
| Vlerësimi | `VleresimCivilizimi`, `VleresimCivilizimi.RezultatCivilizimi`, `VleresimCivilizimi.RezultatFaktik` | `llogarit()` vlerëson **planin**; `llogaritFaktik()` përdor **rezultatet e ekzekutuara** nga simulimi kronologjik. Treguesit e popullsisë janë proxy, jo mbijetesë e matur |
| Eksperimentet | `Main eksperimente`, `MatjeMemorieLarge`, `scripts/` | Seed i fiksuar, ngrohje, mediana, CSV dhe grafikë |

Algoritmet bazohen në **tri teknika thelbësisht të ndryshme**: algoritme grafësh (Dijkstra), programim dinamik (Knapsack 0/1) dhe heuristika Greedy (shpërndarje dhe caktim). Politika e invalidimit të cache-it dhe e varësive të planeve është përshtatja algoritmike e projektit; nuk paraqitet si shpikje e një teknike të re shkencore.

Pikat e hyrjes `Demo...` përdoren për demonstrim dhe eksperimente. `Main.java` mbetet pika hyrëse e integruar. Nuk përdoren algoritme të jashtme optimizimi, as Maven/Gradle.

## 3. Modeli matematik
### Grafi
$$
G=(V,E)
$$
Çdo skaj `e = (u, v)` ka distancë `d`, kohë `t`, karburant `f`, rrezik `r`, kapacitet, besueshmëri `p` dhe disponueshmëri. Rruga `u → v` **nuk** nënkupton automatikisht rrugën `v → u`.

### Kostoja e rrugës
$$
c(e)=w_d\frac{d_e}{10}+w_f\frac{f_e}{20}+w_t\frac{t_e}{10}+w_r r_e+0.20(1-p_e)
$$
Numrat **10, 20, 10** janë konstante fikse shkallëzimi, jo maksimume që ndryshojnë pas një ngjarjeje. Pjesa `0.20(1-p)` është **penalitet i thjeshtuar për pasigurinë**, jo probabiliteti i dështimit të të gjithë rrugës. Rreziku dhe besueshmëria trajtohen si atribute të ndryshme.

| Profili | `w_d` | `w_f` | `w_t` | `w_r` |
|---|---:|---:|---:|---:|
| `EMERGJENCE` | 0.10 | 0.10 | 0.50 | 0.30 |
| `FURNIZIM` | 0.20 | 0.20 | 0.40 | 0.20 |
| `NORMAL` | 0.30 | 0.50 | 0.10 | 0.10 |

Kostot e skajeve janë jonegative, prandaj Dijkstra mund të përdoret. Algoritmi minimizon **shumën e kostove të skajeve**, jo domosdoshmërisht distancën ose kohën veçmas.

Besueshmëria e rrugës llogaritet si produkti i besueshmërive të skajeve, **duke supozuar dështime të pavarura**:
$$
P(\text{sukses i rruges})=\prod_{e\in\text{rruge}}p_e
$$
### Parashikimi i mungesave
Për një horizont fillestar `H = 7` ditë dhe ritme konstante ditore:
$$
S_H=S_0+H(P-C),\qquad D=\max(0,S_{\text{sigurise}}-S_H)
$$
Ku `S_0` është stoku fizik fillestar, `P` prodhimi ditor, `C` konsumi ditor dhe `D` mungesa e parashikuar. Në demonstrim, `S_sigurise = 2*C` dhe `H = 7`. `S_H` mund të jetë negativ: ai është **deficit teorik**, jo stok fizik negativ. Llogariten edhe koha deri nën rezervë dhe koha deri në shterim. Për një planet që është ende mbi rezervë, plani duhet të mbërrijë para rënies nën rezervë; për një planet tashmë nën rezervë, para shterimit fizik. Dërgesat që kalojnë horizontin nuk pranohen. Furnizuesi nuk mund të dërgojë prodhim të ardhshëm si stok të sotëm.

### Knapsack 0/1
$$
\max\sum_{i=1}^{n}v_i x_i \quad

\text{me kushtin}\quad \sum_{i=1}^{n}c_i x_i\le B,

\quad x_i\in\{0,1\}
$$
`B` është buxheti, `c_i` kostoja e plotë e projektit dhe `v_i` vlera e tij. Implementimi përdor tabelë DP dydimensionale dhe rindërton listën e projekteve të zgjedhura. Vlera e secilit projekt llogaritet paraprakisht nga ndikimi në resurse, popullsi, energji dhe rëndësi strategjike; një projekt mund të zgjidhet vetëm një herë. Kostoja e çdo projekti dhe buxheti janë numra të plotë.

### Ndërtimet infrastrukturore dhe efekti mbi prodhimin

Për projektin e zgjedhur `i`, me nisje në orën `t₀` dhe `kohaNdertimitᵢ` ditë, përfundimi planifikohet në `t₀ + 24 × kohaNdertimitᵢ` orë. Para asaj ore nuk ndryshon prodhimi. Pas përfundimit, norma ditore **ekzistuese** e resursit përkatës përditësohet sipas:

```text
prodhimiIRi = prodhimiAktual + floor(prodhimiAktual * ndikimiPerqindje / 100)
```

Për `ENERGJI` merret `ndikimEnergji`; për resurset e tjera ekzistuese merret `ndikimResurse`. Nëse në të njëjtin planet përfundojnë disa projekte, ndikimet aplikohen një nga një në rendin e afateve (dhe ID-së për afate të barabarta). Kjo është **politikë modelimi**, jo efekt empirik i kalibruar për çdo lloj ndërtese. `ndikimPopullsi` dhe `vleraStrategjike` ndikojnë në pikëzimin Knapsack, por nuk rrisin fizikisht popullsinë, nivelin teknologjik apo stokun.

### Misionet, prioriteti dhe koha
Në fillim të planifikimit (`oraAktuale = 0`), misionet mund të renditen sipas heuristikës:
$$
Priority(m)=\frac{Importance(m)+ExplicitPriority(m)}{\max(1,DeadlineHours(m)-0)}
$$
`Importance(m)` është rëndësia e dhënë e misionit (si parazgjedhje, rëndësia strategjike e planetit marrës); `ExplicitPriority(m)` është prioriteti eksplicit në [0,10], me parazgjedhje 0. `DeadlineHours(m)` është afati në orë, i nxjerrë nga koha deri nën rezervë ose deri në shterim për transferimet e resurseve, ose i dhënë nga hyrja për kërkesat e jashtme. Afatet që lidhen me pragun e rezervës ose shterimin janë **strikte**; mbërritja pikërisht në kufi nuk pranohet.

Për anijen `a` dhe misionin `m`, me rrugën e paracaktuar nga Shpërndarja e resurseve:
$$
T(a,m)=\frac{\sum_{e\in route(m)}time(e)}{speed(a)},\qquad
Arrival=Departure+T(a,m)
$$
$$
OperatingCost(a,m)=T(a,m)\cdot costPerHour(a)
$$
Karburanti i kërkuar është **shuma e karburantit të skajeve** dhe nuk ndryshon me shpejtësinë në këtë model. Besueshmëria e raportuar është produkti i besueshmërisë së rrugës me atë të anijes, duke supozuar pavarësi. Anija duhet të ndodhet në origjinën e misionit kur është e lirë; pas një caktimi, pozicioni dhe karburanti përditësohen vetëm në gjendjen e brendshme të planifikuesit.

### Rezervimi dhe planifikimi i misioneve të jashtme
Për secilin resurs dhe planet burimor, kërkesa e jashtme pranohet për planifikim vetëm nëse:

\[
q_{k} \le S_{\text{real}}(p,r)-R_{\text{Faza4}}(p,r)-R_{\text{jashtme}}(p,r)
\]

Ku `q_k` është sasia e kërkesës, `S_real` stoku i regjistruar dhe `R` rezervimet e planit. Po ashtu kontrollohet kapaciteti i mbetur i çdo skaji të itinerarit. Kërkesat e rezervuara dërgohen te planifikuesi Greedy ekzistues, i cili merr vendimet për anije dhe afatet; rezervimi nuk përbën kryerje fizike. Ky proces është heuristik dhe varet nga rendi i kërkesave.

### `CivilizationScore` — cilësia e planit
Funksioni `VleresimCivilizimi` vlerëson **planin e propozuar**, jo përfundimin real të dërgesave. Rezultati është tregues krahasues i përkufizuar për këtë projekt; **nuk është funksioni zyrtar i vlerësimit të konkurrimit** dhe nuk garanton optimum global:

$$
\operatorname{CivilizationPlanScore}=100\cdot\operatorname{clip}_{[0,1]}\left(
0.25P+0.30R+0.15I+0.20M+0.05S+0.05X
-0.04Risk-0.03K-0.03F\right)
$$

Ku të gjithë komponentët janë normalizuar në `[0,1]`:

- **`P`** — mbulimi i nevojave të parashikuara, i ponderuar sipas popullsisë së planetëve me të dhëna resursesh; **nuk është normë faktike mbijetese**. Për çdo planet mbulimi është `1` nëse s'ka mungesë, përndryshe raporti i mungesës së mbuluar nga misione me anije ndaj mungesës së parashikuar, i kufizuar në `1`.
- **`R`** — siguria e resurseve sipas planit: `min(mungesa, sasia me anije të caktuar)` e përmbledhur sipas planetit/llojit të resursit, pjesëtuar me mungesën totale. Nëse ka të dhëna dhe s'ka mungesa, `R=1`; pa të dhëna, `R=0`.
- **`I`** — potenciali i investimeve: raporti i vlerës së projekteve të zgjedhura nga Knapsack ndaj vlerës së të gjithë kandidatëve; **nuk mat rritje ekonomike të realizuar**.
- **`M`** — realizueshmëria e misioneve sipas ngarkesës: njësitë me anije të caktuara ndaj njësive të kërkuara. Misionet e shtyra mbeten të pambuluara.
- **`S` dhe `X`** — progresi shkencor dhe zgjerimi territorial: aktualisht të pamatshme dhe prandaj kanë kontribut `0` në formulë; kjo **nuk nënkupton** se progresi real i tyre është zero.
- **`Risk`** — probabiliteti mesatar i dështimit `1 - besueshmeriaTotale`, i ponderuar sipas ngarkesës së caktuar.
- **`K`** — `min(1, kosto operative e planifikuar / (njësi të caktuara × 1.0))`; **`F`** — `min(1, karburant i planifikuar / (njësi të caktuara × 1.0))`. Kur nuk ka caktime, këta penalitete janë `0`.

Peshat e përfitimit bëjnë shumën `1.00` dhe janë zgjedhur për t'i dhënë përparësi sigurisë së resurseve (`0.30`), nevojave të popullsisë (`0.25`) dhe misioneve (`0.20`). Kostot e transportit, karburanti dhe risku trajtohen si penalitete; referencat `1.0` janë parametra fiksë modelimi, jo standarde universale. Me `S=X=0`, kufiri teorik i pikëve të modelit aktual është **90/100** para penaliteteve.

**Shembulli i verifikuar (`data/test5`, Java 25):** `69.02/100` para ngjarjes dhe `40.76/100` pas bllokimit të rrugës. Mungesa teorike ishte `840` njësi; para ngjarjes u planifikuan `575` dhe iu caktuan anije `560` njësive, ndërsa pas ngjarjes u planifikuan `507` dhe iu caktuan anije `257` njësive. Këto janë **kapacitete të planifikuara**, jo dërgesa të kryera. Pseudokodi dhe argumentet e korrektësisë jepen në seksionin vijues.

### `CivilizationScore` — rezultatet faktike të simuluara

Metoda `VleresimCivilizimi.llogaritFaktik(kandidatet, investimet, rezultatIntegruar)` lexon **gjendjen dhe statistikat e ekzekutimit kronologjik** (`SimulimEkzekutimi.RezultatIntegruar`). Kthen `RezultatFaktik` dhe nuk ndryshon funksionin `llogarit()` të score-it të planit. Pikët llogariten vetëm nga tregues të disponueshëm në këtë model:

$$
\operatorname{CivilizationScoreFaktik}=100\cdot\operatorname{clip}_{[0,1]}\left(
0.25P_f+0.30R_f+0.15I_f+0.20M_f
-0.04D_f-0.03K_f-0.03F_f-0.02H_f-0.02W_f
\right)
$$

- **`P_f`** — *proxy* i mbulimit të nevojave të popullsisë, i ponderuar sipas popullsisë së planetëve me regjistrime resursesh. Për çdo planet përdoret `1 − mungesa/deficitiNeto` (ose `1` kur deficiti neto është zero). **Nuk është normë e vëzhguar mbijetese** dhe nuk mat mortalitetin.
- **`R_f`** — siguria e resurseve: `1 − mungesaTotale/nevojaNetoTotale`, kur ka deficit neto. Me mbyllje ditore dhe pa deficit neto është `1`; nëse nuk ka ende ditë të mbyllur ose nuk ka regjistrime resursesh është `0`, pra e pamatur.
- **`I_f`** — vlera `pike10` e **ndërtimeve të përfunduara** pjesëtuar me vlerën e të gjithë projekteve kandidate; zgjedhja nga Knapsack pa përfunduar ndërtimin nuk shton pikë.
- **`M_f`** — numri i misioneve **të përfunduara** kundrejt misioneve të regjistruara dhe të shtyra në planin final. Misionet në udhëtim, të caktuara ose të dështuara nuk llogariten si suksese.
- **`D_f`** — misionet e dështuara / (misionet e përfunduara + të dështuara); kur s'ka statuse terminale është `0`. Mat dështimet e ndodhura, **jo rrezikun probabilistik**.
- **`K_f`, `F_f`** — penalitetet e kostos operative dhe karburantit të konsumuar për njësi **të dorëzuar**, të kufizuara në `[0,1]`, me referenca fikse `1.0` për njësi. Kur nuk ka dërgesa por ka shpenzim pozitiv, penaliteti është `1`.
- **`H_f`** — njësitë e humbura gjatë transportit / (njësi të humbura + të dorëzuara).
- **`W_f`** — mbetjet nga kapaciteti i magazinës / (mbetje + njësi të dorëzuara). Ky është tregues i veçantë nga humbjet gjatë transportit.

Në këtë formulë **shkenca dhe zgjerimi territorial janë të pamatura** dhe nuk marrin kontribut të shpikur. Shuma e peshave pozitive të mbështetura është `0.90`, prandaj tavani i këtij modeli, para penaliteteve, është **90/100**. Koeficientët janë supozime eksplicite të projektit, jo koeficientët zyrtarë të konkurrimit. **Score-i faktik dhe ai i planit nuk krahasohen numerikisht drejtpërdrejt**: kanë emërues dhe penalitete të ndryshme.

*Përkufizim i rëndësishëm:* `nevojaNeto` mat vetëm bilancin pozitiv `max(0, konsum − prodhim)` në mbylljet 24-orëshe; nuk është konsumi bruto total. Mungesat dhe mbetjet janë shuma të akumuluara gjatë simulimit. Vlerësimi faktik është një **metrikë e modelit determinist**, jo provë që mbijetesa, ekonomia, shkenca ose zgjerimi janë matur plotësisht.

## 4. Projektimi i algoritmeve dhe korrektësia
### Dijkstra
```text
Dijkstra(G, burim, destinacion, profil):
    dist[burim] = 0
    fut (0, burim) ne heap-in e indeksuar
    derisa radha nuk eshte bosh:
        u = nxirr planetin me koston me te vogel
        sheno u si perfunduar
        nese u == destinacion: ndalo
        per cdo rruge aktive (u, v):
            kostoRe = dist[u] + kosto(rruge, profil)
            nese v s'eshte perfunduar dhe kostoRe < dist[v]:
                dist[v] = kostoRe
                paraardhesi[v] = rruge
                fut v ose bej decrease-key(v) ne heap
    nese destinacioni nuk u arrit: kthe "pa rruge"
    kthe rrugen e rindertuar dhe statistikat
```
**Argument korrektësie:** të gjitha kostot janë jonegative. Kur një nyje përpunohet për herë të parë nga radha në rend të kostos minimale, distanca më e lirë drejt saj është përcaktuar. Prandaj është e sigurt të ndalemi kur përpunohet destinacioni.

### Optimizimi i kërkimit

- **Dijkstra përpara:** `Graf` ndërton me kërkesë një indeks të dendur (ID të renditura dhe vargje të skajeve dalëse, CSR). Peshat e secilit profil dhe hapësira e punës ripërdoren; shtimi i një planeti ose skaji invalidon indeksin. Rendi i skajeve, krahasimi kosto/ID, relaksimi strikt dhe rendi i mbledhjes së metrikave gjatë rikonstruktimit ruhen. Filtrat e skajeve zbatohen në çdo kërkim. Heap-i i indeksuar është i përbashkët me kërkimin e kthyer, me `decrease-key` dhe maksimumi `V` hyrje.
- **Dijkstra i kthyer:** për graf të lidhur fort, dy pemë të arritshmërisë (nga dhe drejt një rrënje) certifikojnë që të gjithë furnizuesit aktivë janë të arritshëm. Certifikata rishikohet vetëm kur shterohet një skaj dëshmues. Kërkimi ruan kufirin e heap-it dhe zgjerohet sipas nevojës; furnizuesit aktivë gjenden sipas ID-së. Kur ekziston kandidat i realizueshëm, kërkimi ndalon sapo kufiri minimal tejkalon koston e tij plus tolerancën ekzistuese `1e-9`. Alternativat brenda tolerancës finalizohen para rikonstruktimit, dhe barazitë vazhdojnë të përdorin Dijkstra përpara. Cache-i LRU ruan pemë edhe të pjesshme; shterimi i një skaji të pemës (edhe i një rruge ende provizore) e invalidon atë. Nëse nuk provohet lidhja e fortë ose kufijtë numerikë, përdoret kërkimi i plotë i mëparshëm.
- **Afatet:** kur rruga e lirë është tepër e ngadaltë, kërkimi i kthyer sipas kohës kufizohet në një afat të relaksuar: `nextUp((24*dite + 1e-7)*(1 + V*1e-12))`. `dite` është minimumi i horizontit (me tolerancën ekzistuese), shterimit dhe, kur aplikohet, rënies nën rezervë. Marzhi konservativ mbulon rrumbullakimin e shumave para/mbrapa të deri `V-1` peshave jonegative; **kontrolli origjinal i afatit mbetet vendimtar**. Furnizuesit jashtë këtij kufiri nuk mund të japin dërgesë në afat. `furnizuesArritshem` vazhdon të numërojë furnizuesit e arritshëm në graf (jo vetëm brenda afatit); `kandidateVleresuar` numëron kandidatët që realisht hyjnë në vlerësim. Nyjet numërohen kur finalizohen, edhe gjatë vazhdimit të një peme; kërkimet numërohen kur inicializohet një pemë ose kryhet një Dijkstra përpara.
- **Cache i misioneve të jashtme:** rrugët e llogaritura në konstruktorin e ri-planifikuesit futen në të njëjtin cache të kufizuar që përdoret nga ri-planifikimet. Nuk ndryshon politika e invalidimit pas ndryshimit të topologjisë.

Korrektësia e ndalimit mbështetet në rendin jozbritës të distancave: kostoja minimale nga një furnizues ende i papërpunuar është kufi i poshtëm për çdo rrugë të tij. Nuk ndërpriten kandidatët në barazi. Dy pemët dëshmuese garantojnë arritshmërinë e plotë, pa pasur nevojë të eksplorohet i gjithë grafi vetëm për ta numëruar atë. Në rastin më të keq kërkimi i kthyer vazhdon deri në të gjitha nyjet/skajet, me `O(V + (V+E) log V)` dhe `O(V)` hapësirë për pemë; tetë pemët e cache-it mbeten `O(V)`. Certifikimi ose ricertifikimi kushton `O(V+E)` për kontroll (në rastin më të keq deri në një kontroll për shterim të skajit dëshmues); nuk garanton përshpejtim në çdo graf. Indeksi i kundërt dhe indeksi CSR kanë `O(V+E)` hapësirë. Matjet historike që përdornin PriorityQueue dhe kërkim të plotë mbeten referencë për versionet e tyre, jo matje të implementimit të ri.

### Knapsack 0/1 me programim dinamik

```text
Knapsack.dp(projektet, buxheti B):
    per b nga 0 deri B: DP[0][b] = 0
    per i nga 1 deri n:
        per b nga 0 deri B:
            DP[i][b] = DP[i-1][b]  # mos zgjidh projektin i
            nese kosto[i] <= b:
                DP[i][b] = max(DP[i][b], DP[i-1][b-kosto[i]] + vlere[i])
    rikonstrukto projektet e zgjedhura duke u kthyer nga DP[n][B]
    kthe vleren optimale dhe projektet
```

**Argument korrektësie:** për çdo projekt `i` dhe buxhet `b`, zgjidhja optimale ose e përfshin projektin `i`, ose jo. Tabela shqyrton të dy rastet duke përdorur zgjidhjet optimale për `i-1` projektet e para. Duke filluar nga rreshti bazë me zero projekte, kjo jep optimumin për modelin 0/1 pa varësi ndërmjet projekteve.

### Aktivizimi i ndërtimeve pas afatit

```text
fillo(planKnapsack, oraNisjes):
    valido buxhetin, projektet, planetet dhe oraret
    regjistro cdo projekt si te nisur, jo te perfunduar

avancoDeriNe(ora):
    refuzo kthimin e kohes prapa
    gjej projektet e papërfunduara me afat <= ora
    renditi sipas afatit dhe ID-se
    krijo nje kopje te grafit me normat e reja te prodhimit
    rillogarit shperndarjen dhe caktimet nga kopja
    vetem pas suksesit aktivizo grafikun dhe sheno perfundimet
```

**Invarianti:** nisja nuk ndryshon gjendjen fizike; çdo projekt e ndryshon prodhimin vetëm një herë dhe vetëm pas afatit; stoku, konsumi, popullsia dhe rrugët ruhen. Në rast gabimi gjatë përditësimit, nuk aktivizohet gjendja e re. Ruhet cache-i i rrugëve, sepse ndryshimi vetëm i prodhimit nuk ndryshon koston ose lidhshmërinë e tyre. Ky mekanizëm përdor orë logjike dhe **nuk** simulon akumulimin e stokut gjatë pritjes apo ekzekutimin e misioneve.

### Simulimi kronologjik i integruar — korrektësia e gjendjes

`SimulimEkzekutimi.ekzekutoIntegruar(...)` e zgjeron simulatorin ekzistues; nuk krijohet një simulator i dytë i pavarur. Përdor `RiplanifikimSelektiv` për planet e ardhshme dhe `MenaxhimInfrastrukture` për afatet e ndërtimeve. Gjendja e hyrjes kopjohet, kurse rezultatet përfshijnë `SimulimEkzekutimi.RezultatEkzekutimi`, grafikun fizik përfundimtar, gjendjet e anijeve dhe statistikat e mungesave, mbetjeve, ngjarjeve, ndërtimeve e ri-planifikimeve.

```text
krijo gjendjen fizike te kopjuar (stok, anije, ngjarje, ndertime)
planifiko nga gjendja fillestare
ndersa ora <= fundi:
    akumulo neton e prodhimit/konsumit per intervalin e kaluar
    perpuno mberritjet dhe dorezimet e mundshme
    nese arrihet kufiri 24-oresh: mbyll stokun fizik dhe regjistro mungesa/mbetje
    nese perfundon ndertim: apliko efektin mbi normen e prodhimit
    perpuno ngjarjet e asaj ore (perfshire misione urgjente)
    nese ndryshoi gjendja: rillogarit vetem planet ende te panisura
    nis misionet e realizueshme nga stoku dhe flota aktuale
    kalo te momenti me i afert (mberritje, nisje, dite, ndertim, ngjarje, fund)
kthe rezultatet e ekzekutuara dhe gjendjen perfundimtare
```

**Invariante të testuara:** nisja e misionit heq sasinë nga stoku i origjinës dhe konsumon karburantin; vetëm mbërritja e suksesshme e shton sasinë në stokun e destinacionit. Dërgesat e dështuara nuk numërohen si të dorëzuara. Misionet e nisura nuk anulohen nga një ri-planifikim i zakonshëm i planeve të ardhshme; shkatërrimi i anijes trajtohet si ngjarje e veçantë. Ndryshimi i normës së prodhimit në mes të ditës peshohet sipas intervalit ku ishte në fuqi. Pjesa fraksionale e bilancit mbartet për të shmangur krijimin e njësive nga rrumbullakimi.

**Supozim kohor:** bilanci i stokut nga prodhimi/konsumi aplikohet në fund të çdo 24-orëshi; në kufirin e ditës përdoren normat e intervalit paraprak. Misionet nisen dhe mbërrijnë në orët e tyre. Mënyra kronologjike mbështet ekzekutimin determinist dhe variantin probabilistik me seed. Testet e kaluara vërtetojnë sjelljen për skenarët e testuar, jo optimalitetin e të gjitha vendimeve.

### Shpërndarja greedy
```text
parashiko mungesat per cdo planet dhe lloj resursi
BAZE: rendit nevojat sipas ID-se se planetit dhe llojit
URGJENCE: rendit sipas kohes deri nen rezerve / shterim,
           rendesise strategjike, rendesise se resursit dhe ID-se
per cdo nevoje:
    derisa ka sasi te pambuluar:
        filtro skajet me kapacitet te shteruar
        per cdo furnizues te te njejtit resurs:
            kontrollo stokun e lire sot dhe rezervat ne horizont
            gjej rrugen me Dijkstra (profili FURNIZIM)
            kontrollo kohen e mberritjes, kapacitetin e skajeve
            dhe hapesiren ne magazine
        zgjidh kandidatin e realizueshem me kosto rruge me te ulet
        nese nuk ka kandidat: ndalo per kete nevoje
        cakto sasine <= stok, kapacitet, magazine, mungese
        regjistro planin dhe rezervo stok/kapacitete vetem ne rezultat
    regjistro mungesen e mbetur
```
**Argument i shkurtër korrektësie për kufizimet lokale:** çdo plan përdor vetëm sasi pozitive që nuk tejkalon stokun e disponueshëm, kapacitetin e lirë të skajeve dhe hapësirën e llogaritur në magazinë; rezervimet kumulative kontrollohen para planeve pasuese. Kjo nuk provon realizueshmërinë me anije, as optimum global. **Nuk kryhet transport fizik, nuk rezervohet anije, nuk krijohet furnizues imagjinar.**

### Caktimi Greedy i misioneve
```text
kthe planet e shperndarjes se resurseve ne misione dhe valido rruget/rezervimet
RADHE: mbaj rendin e hyrjes
PRIORITET: rendit sipas (rendesise + prioritetit eksplicit) / max(1, afati), afatit dhe ID-se
kopjo gjendjen e anijeve ne planifikues
per cdo mision:
    per cdo anije:
        kontrollo planetin e nisjes, llojin e resursit,
        kapacitetin, karburantin dhe disponueshmerine
        llogarit oren e nisjes dhe mberritjes sipas shpejtesise
        kontrollo afatin dhe magazinen ne kohen e mberritjes
    zgjidh anijen e realizueshme me mberritjen me te hershme
    (ne barazi: kosto, besueshmeri, ID)
    nese nuk ka anije: sheno SHTYRE
    ndryshe: sheno CAKTUAR dhe perditeso vetem gjendjen e planit
```
**Argument për realizueshmërinë lokale:** çdo caktim bëhet vetëm pas kontrolleve për pozicionin, ngarkesën, karburantin, afatin, magazinën dhe mospërplasjen e orareve. Gjendja e simuluar e anijes përditësohet pas çdo caktimi, kështu që caktimet pasuese respektojnë misionet e mëparshme. **Kjo nuk provon optimalitet global dhe nuk nënkupton dërgesë fizike.**

### Kërkesat e jashtme — rezervimi pa dyfishim
```text
lexo kerkesat_misioneve.csv dhe valido secilën kërkesë
ruaj rezervimet e shpërndarjes së resurseve për stokun dhe skajet
nëse ka prioritet eksplicit pozitiv: rendit sipas heuristikës së prioritetit, afatit, ID-së
për çdo kërkesë të jashtme, sipas këtij rendi (ndryshe rendit të hyrjes):
    nëse nuk ka stok të lirë ose itinerar: shty kërkesën
    përndryshe nëse kapaciteti i rrugës nuk mjafton: shty kërkesën
    përndryshe: rezervo stokun dhe skajet; krijo mision të jashtëm
bashko misionet e jashtme me misionet e shpërndarjes së resurseve
ekzekuto Greedy ekzistues për caktimin e anijeve
```
Korrektësia e rezervimeve mbështetet te invariantet: sasia totale e rezervuar nga i njëjti stok nuk e tejkalon stokun e regjistruar dhe skajet nuk marrin rezervime mbi kapacitetin; kjo **nuk** garanton një renditje optimale të misioneve.

### `CivilizationScore` — vlerësimi i planit
```text
VleresimCivilizimi(graf, kandidatet, investimet, shperndarja, misionet):
    per cdo parashikim: regjistro mungesen sipas planetit dhe resursit
    per cdo transferim: regjistro sasine e planifikuar (jo te derguar)
    per cdo mision me anije te caktuar:
        regjistro sasine, distancen, karburantin, koston dhe riskun
        nese misioni i perket planeve te shperndarjes se resurseve:
            regjistro sasine e caktuar per planetin dhe resursin
    per cdo planet dhe resurs:
        mbulim = min(mungesa, sasiaMeAnije)
    llogarit P, R, I, M dhe penalitetet Risk, K, F
    S = 0; X = 0  # te pamatshme ne modelin aktual
    score = 100 * clamp(0.25*P + 0.30*R + 0.15*I + 0.20*M
                        + 0.05*S + 0.05*X - 0.04*Risk - 0.03*K - 0.03*F, 0, 1)
    kthe statistikat dhe score te planit
```

Kufizimi i mbulimit sipas mungesës shmang numërimin e tepërt; vetëm misionet me anije kontribuojnë në sigurinë e resurseve. Formula nuk zëvendëson një simulim të realizimit fizik.

### `CivilizationScore` — vlerësimi i ekzekutimit

```text
llogaritFaktik(kandidatet, investimet, simulimi):
    valido te dhenat dhe konsistencen e investimeve
    per cdo regjistrim resursi ne gjendjen finale:
        lexo deficitin neto dhe mungesat e akumuluara sipas planetit/resursit
        sigurohu qe 0 <= mungesa <= deficitNeto
    P_f = mbulimi i deficitit neto per planet, i peshuar sipas popullsise
    R_f = mbulimi total i deficitit neto, kur ka matje ditore
    I_f = vlera e projekteve te PERFUNDUARA / vlera e kandidateve
    M_f = misionet PERFUNDUARA / te gjitha misionet e regjistruara e te shtyra
    D_f = deshtimet / (perfundimet + deshtimet), nese ka rezultate terminale
    K_f, F_f = min(1, shpenzimi faktik / njesite e dorezuara / referenca)
    H_f = humbjeTransporti / (humbjeTransporti + dorezuar)
    W_f = mbetjeMagazinimi / (mbetjeMagazinimi + dorezuar)
    kthe 100 * clamp(0.25*P_f + 0.30*R_f + 0.15*I_f + 0.20*M_f
                     - 0.04*D_f - 0.03*K_f - 0.03*F_f
                     - 0.02*H_f - 0.02*W_f, 0, 1)
```

**Argument i korrektësisë së metrikës:** statistikat e mungesave kontrollohen kundrejt deficitit dhe regjistrimeve të grafit; përfitimi i infrastrukturës numërohet vetëm për ID të zgjedhura dhe të përfunduara; misionet jo të përfunduara nuk trajtohen si suksese. Përbërësit dhe rezultati kufizohen në `[0,1]` dhe `[0,100]`. Këto kontrolle mbështesin konsistencën e llogaritjes, por **nuk provojnë optimalitetin** e vendimeve dhe as vërtetësinë e supozimeve të modelit.

### Kontributi algoritmik: ri-planifikimi selektiv me indeks varësish

Kontributi është përshtatja e planifikimit të rrugëve për një graf dinamik, përmes `CacheRrugesh` dhe `RiplanifikimSelektiv`. Rezultatet Dijkstra ruhen sipas çelësit `(burim, destinacion, profil)`, ndërsa indeksi i kundërt `ID skaji → kërkesat që e përdorin` identifikon kërkimet e prekura nga ndryshimet. Ruhen edhe rezultatet kur nuk ekziston rrugë.

| Lloji i ndryshimit | Politika e ri-planifikimit |
|---|---|
| Bllokim ose rritje e kostos së skajit | Invalidohen vetëm kërkesat e ruajtura që përdorin atë skaj. |
| Hapje, shtim lidhjeje ose ulje e kostos | Invalidim global konservativ, sepse mund të krijohen rrugë më të mira. |
| Ndryshim në prodhim ose në disponueshmërinë e anijes | Cache-i i rrugëve ruhet; rillogariten nënproblemet përkatëse sipas ndikimit. |

**Pseudokodi i politikës së përditësimit:**

```text
PERPUNO_NGJARJE(ngjarja):
    valido ngjarjen dhe krijo gjendjen kandidate
    nese ndryshimi mund te krijoje rruge me kosto me te ulet:
        invalido te gjithe cache-in
    perndryshe, nese nje skaj bllokohet ose shtrenjtohet:
        invalido kerkesat ne perdoruesitESkajit[skaj]
    rillogarit planet e resurseve/misioneve kur preken kufizimet
    ekzekuto Dijkstra per kerkesat e invaliduara kur kerkohen serish
    aktivizo gjendjen kandidate vetem nese validimet kalojne
```

**Korrektësia.** Me kosto jonegative dhe peshëzim të pandryshuar, bllokimi ose shtrenjtimi i një skaji nuk mund të përmirësojë një rrugë alternative; për këtë arsye, një rrugë optimale që nuk e përdor atë mbetet optimale. Në të kundërt, një skaj i hapur ose më i lirë mund të përmirësojë çdo kërkesë, ndaj invalidimi global ruan korrektësinë. Kërkesat e invaliduara zgjidhen sërish me Dijkstra në grafikun e përditësuar.

**Kompleksiteti.** Për `C` kërkesa të ruajtura, `L` referenca skaj–kërkesë, `k` kërkesa të invaliduara dhe `L_k` referencat e tyre, invalidimi selektiv ka kosto mesatare `O(k + L_k)`, ndërsa invalidimi global `O(C + L)`. Çdo kërkim që riekzekutohet ka kufirin e Dijkstra `O((V + E) log(V + E))`. Hapësira e cache-it dhe e indeksit është `O(C + L)`; në rastin më të keq `k = C`, prandaj nuk garantohet përshpejtim. Këto kosto nuk përfshijnë kopjimin e grafit ose ri-planifikimin e resurseve/misioneve.

**Vlerësimi eksperimental.** Në Windows, me `data/small`, 80 kërkesa, `seed=2026`, dy ngrohje dhe pesë përsëritje, u matën medianat e mëposhtme:

| Skenari | Invalidime | Selektiv, cache e ngrohtë | Dijkstra nga zero |
|---|---:|---:|---:|
| Bllokim i skajit të përdorur | 11/80 | 1.683 ms | 5.291 ms |
| Bllokim i skajit të papërdorur | 0/80 | 0.083 ms | 3.694 ms |
| Përmirësim me invalidim global | 80/80 | 4.613 ms | 3.666 ms |

Në skenarin e parë, raporti i medianave është `3.14×`; në të tretin, varianti me cache është më i ngadalshëm. Mbushja fillestare e cache-it matet veçmas dhe **nuk përfshihet** në këto kohë. Gjithashtu, nuk maten leximi CSV, kopjimi i grafit apo ri-planifikimi i plotë i resurseve dhe misioneve. Rezultatet ruhen në `rezultate/kontributi_riplanifikim.csv` dhe riprodhohen me `java -cp out Main eksperimente cache_skenare data\small 80 2 5 2026`.

**Kufiri i kontributit.** Mekanizmi optimizon ripërdorimin e kërkimeve të rrugëve, por nuk është algoritëm *shortest-path* plotësisht inkremental dhe nuk garanton optimalitetin global të planeve Greedy. Selektiviteti i cache-it nuk nënkupton ri-planifikim individual të çdo misioni; kufizimet e përbashkëta mund të kërkojnë rillogaritje të plotë.

### Përzgjedhja adaptive e algoritmeve (Meta-Optimization Layer)

Modaliteti opsional `--auto kufiDPMiB` i simulimit kronologjik perdor
`MetaOptimizues`. Pa kete opsion, sjellja e meparshme (DP, Greedy me
urgjence, misione me prioritet) mbetet e pandryshuar.

```cmd
java -cp out Main simulim data/test5 24 100 --auto 64
java -cp out Main simulim data/test5 168 100 pasiguri 2026 4 ripozicionim --civilizim 0.1 --auto 0
```

Politika deterministe:

| Komponenti | Rregulli |
| --- | --- |
| Infrastruktura | DP kur `(n+1)*(B+1) <= 8 000 000` dhe vleresimi `8*qeliza + 32*(n+1) + 32` byte eshte brenda kufirit DP; perndryshe Greedy. |
| Resurset | Greedy me urgjence kur te pakten nje mungese e parashikuar bie nen rezerve brenda `diteRezerve`; perndryshe Greedy baze. |
| Misionet | Prioritet kur numri i transfereve dhe kerkesave te jashtme kalon numrin e anijeve, ose nje kerkese e jashtme ka prioritet eksplicit pozitiv apo afat deri ne 24 ore; perndryshe radha. |
| Rruget | Per kerkesat e jashtme: EMERGJENCE kur prioriteti >= 7 ose afati <= 24 ore; FURNIZIM kur rendesia >= 5; NORMAL per rastet e tjera. |
| Ri-planifikimi | Ruhet mekanizmi i sigurt ekzistues: invalidim global kur mund te permiresohet nje rruge ose shtohet topologji aktive; selektiv per perkeqesim. |

Pragjet jane heuristike dhe nuk jane kalibruar ne menyre shteruese. Kufiri DP (0..2048 MiB) vlen per vleresimin
konservativ te tabeles, jo per heap-in total apo kohen e procesit; 0
zgjedh gjithmone Greedy. Politika e misioneve perdor nje proxy te
konkurrences, jo nje analize ekzakte te disponueshmerise per cdo mision.
Per resurset kryhet nje parashikim shtese O(R) per zgjedhjen e strategjise.
Profilet e transfereve te resurseve dhe ripozicionimit bosh mbeten ato te
algoritmeve ekzistuese. Prioriteti eksplicit i rezervimeve te kerkesave te
jashtme mbetet i respektuar edhe kur zgjidhet radha e caktimit te anijeve.
Invalidimi selektiv/global nuk zgjidhet arbitrarisht ne kurriz te
korrektesise; cache i misioneve te jashtme vazhdon te pastrohet kur
ndryshojne rruget. Ndertimet perzgjidhen ne fillim; resurset dhe misionet
rishqyrtohen ne cdo planifikim real.

`MetaOptimizim` raporton numrin e zgjedhjeve sipas strategjise dhe arsyes,
jo nje log te pakufizuar per cdo veprim. Mund te kete disa planifikime
brenda nje riplanifikimi. CSV adaptiv ka prapashtesen `_adaptiv` ne
`varianti` dhe kolonen shtese `metaVendime`; CSV manual ruan skemen e vjeter.
Rendi i opsioneve: `--civilizim norma`, `--auto kufiDPMiB`, `--csv skedari`.
Skedari CSV duhet te jete i ri. `TestMetaOptimizues` kontrollon zgjedhjet,
pragjet, invalidimin dhe integrimin me simulimin. Nuk pretendohet optimum
global ose permiresim i garantuar.

## 5. Kompleksiteti teorik
| Pjesa | Koha në rastin më të keq | Hapësira | Statusi |
|---|---|---|---|
| Grafi me lista fqinjësie | Ndërtimi `O(V + E)` | `O(V + E)` | Implementuar |
| Dijkstra me heap të indeksuar, maksimumi një hyrje për nyje | `O(V + (V + E) log V)` për kërkim; ndërtimi i indeksit `O(V log V + E)` një herë për topologji | `O(V)` hapësirë pune; `O(V + E)` indeks i ripërdorshëm | Implementuar |
| Parashikimi për `P` regjistrime resursesh | `O(P)` | `O(P)` për rezultatet | Implementuar |
| Greedy për resurse (përfshin Dijkstra) | `O(P + Q log Q + T(V+E+P) + K(V+E)log(V+E))`, kufi konservativ | `O(P+V+E+L)` për strukturat dhe rezultatet, pa përfshirë përmbajtjen e çdo rruge të ruajtur | Implementuar |
| Knapsack DP dydimensional | `O(nB)` | `O(nB)` | Implementuar |
| Aktivizimi i ndërtimeve (`avancoDeriNe`) | `O(V+E+P + n log n + nP)`, plus kostoja e rillogaritjes së resurseve dhe misioneve | `O(V+E+P+n)`, plus strukturat e rillogaritjes | Implementuar; matje të veçanta të performancës mungojnë |
| Greedy për misionet (duke përfshirë kontrollin e magazinës) | `O(E + R + M log M + M² A log M)` kufi konservativ | `O(E + R + M + A)` shtesë | Implementuar |
| Cache: `hit` / `miss` | Mesatarisht `O(1)` / `O((V+E) log(V+E))` + indeksimi i rrugës | `O(C+L_c)` për cache/indeks, plus rezultatet | Implementuar |
| Invalidimi selektiv / global | Mesatarisht `O(k+L_k)` / konservativisht `O(C+L_c)` | Nuk shton hapësirë asimptotike mbi cache-in | Implementuar |
| Ri-planifikimi | Kopjimi `O(V+E+P)`, invalidimi dhe kostoja e plotë e algoritmeve të resurseve/misioneve kur thirren | Kopja `O(V+E+P)` + strukturat e algoritmeve të thirrura | Implementuar |
| Leximi i `K` kërkesave të jashtme nga CSV | `O(K)` me kërkime mesatare në harta hash | `O(K)` për kërkesat dhe ID-të | Implementuar |
| Rezervimi i misioneve të jashtme | Deri `O(K(V+E)log(V+E) + K(E+P))` si kufi konservativ për Dijkstra dhe kontrollin e rezervimeve; plus planifikimi Greedy i misioneve | `O(K+V+E+P)` pa numëruar rrugët e ruajtura dhe strukturat e Greedy | Matje Large ende mungojnë |
| Simulimi kronologjik i integruar | Deri `O(U·(V+E+P+A·M+M·E+C_plan))` si kufi konservativ për `U` momente të përpunuara, përfshirë validimin e rrugëve; `C_plan` është kostoja e një ri-planifikimi të plotë kur nevojitet | `O(V+E+P+A+M+L_r)` plus cache-i i planifikuesit dhe gjatësitë e rrugëve të ruajtura | Medium grupuar: OK; Large grupuar: OK në 38.537 s (kufi 120 s); Extreme grupuar: TIMEOUT 120/600 s |
| `CivilizationScore` i planit (mesatarisht, me harta hash) | `O(V+E+P+T+M+I+L_r)` | `O(V+E+P+T+M)` shtesë | Implementuar |
| `CivilizationScore` faktik (mbi rezultatet e gatshme) | `O(P+V+I+M)` mesatarisht, me harta hash | `O(P+V+I)` shtesë për agregimet/indekset | Implementuar; matje të veçanta Large mungojnë |

`K` në rreshtin e rezervimeve të jashtme nënkupton numrin e kërkesave CSV; kompleksiteti është një kufi i sipërm konservativ dhe nuk përfshin në mënyrë të fshehur koston e Greedy të anijeve. Në rreshtin për shpërndarjen e resurseve, `K` nënkupton kërkimet Dijkstra, siç përkufizohet më poshtë.

`n` në rreshtin e ndërtimit tregon numrin e projekteve të regjistruara; kostoja `nP` është kufi i sipërm konservativ për projektet që përfundojnë gjatë atij avancimi. Kopjimi i grafit dhe përditësimi i `P` regjistrimeve të resurseve bëhen vetëm kur ka përfundime. Nuk përfshihet nën një konstante kostoja e algoritmeve të thirrura për ri-planifikim.

`C`: çelësa të ndryshëm në cache; `L_c`: numri total i skajeve të rrugëve të ruajtura; `k`: kërkesat e invaliduara; `L_k`: skajet e këtyre rrugëve. `V`: planetë; `E`: skaje; `P`: regjistrime resursesh; `Q`: nevoja me mungesë; `T`: raunde të përpunimit për këto nevoja; `K`: kërkime Dijkstra; `L`: numri i planeve transferimi (për shpërndarjen e resurseve); `R`: shuma e skajeve të rrugëve të planeve (për planifikimin e misioneve); `n`: projekte; `B`: buxhet i plotë; `M`: misione; `A`: anije. Për greedy, kufiri i mësipërm përfshin skanimin e furnizuesve dhe rindërtimin e grafit të filtruar; rrugët e ruajtura mund të shtojnë deri `O(L(V+E))` hapësirë në një kufi shumë konservativ. **Kostoja e Dijkstra është përfshirë, jo fshehur.** Për `CivilizationScore` të planit, `T` është numri i transferimeve, `I` kandidatët e infrastrukturës dhe `L_r` shuma e gjatësive të rrugëve të caktuara. Për score-in faktik, `P` numëron regjistrimet e resurseve, `V` nyjet/planetët, `I` kandidatët dhe `M` statuset e misioneve; supozohet se `RezultatIntegruar` është llogaritur më parë, pra **kostoja e simulimit nuk përfshihet në funksionin e vlerësimit**. Kompleksiteti mesatar mbështetet te operacionet me kosto mesatare `O(1)` të `HashMap`/`HashSet`; nuk është garanci për hash collisions në rastin më të keq. Kontrolli i magazinës në planifikimin e misioneve mund të analizojë deri në `M` mbërritje të tjera dhe t’i rendisë për çdo kandidat anije; prej këtej vjen faktori `M² A log M`. Matjet e kohës nuk përcaktojnë kompleksitetin teorik.

**Knapsack** është NP-hard në formulimin e përgjithshëm, ndërsa DP `O(nB)` është pseudo-polinomial. Caktimi i kombinuar i misioneve/anijeve me afate dhe kapacitete mund të jetë kombinatorikisht i vështirë; për këtë përdoret një heuristikë greedy dhe nuk pretendohet optimum global.

`U` është numri i momenteve kohore të shqyrtuara (kufij ditorë, nisje, mbërritje, përfundime ndërtimesh dhe ngjarje). `M` është numri i caktimeve të mbajtura në plan dhe `L_r` gjatësia totale e rrugëve të ruajtura. Formula është një **kufi konservativ strukturor**, jo një matje; për raste të caktuara ka më pak ri-planifikime dhe kostoja e tyre nuk hiqet nga kompleksiteti. Indekset hash llogariten me kosto mesatare `O(1)`.

**Përpunimi i ngjarjeve kronologjike:** Për `N` ngjarje dhe `J` regjistrime të reja të nyjeve/resurseve/rrugëve brenda tyre, leximi, renditja stabile dhe validimi kronologjik kërkojnë mesatarisht `O(N log N + J)` kohë dhe `O(N+J)` hapësirë, pa kopjuar të gjithë grafikun për validimin. Përpunimi i ngjarjeve shton koston e algoritmeve ekzistuese të ri-planifikimit; kjo kosto nuk është konstante dhe varet nga ndryshimet, grafi, resurset, anijet dhe misionet.

**Simulimi determinist:** Për `M` caktime, `R` regjistrime resursesh dhe `A` anije, ndërtimi i gjendjes kërkon `O(R+A+M)`, renditja e deri `2M` veprimeve kërkon `O(M log M)`, ndërsa përpunimi `O(M)` në rastin mesatar me `HashMap`. Gjithsej: **`O(R+A+M log M)` kohë** dhe **`O(R+A+M)` hapësirë**. Operacionet hash konsiderohen `O(1)` mesatarisht, jo në rastin më të keq.

**Simulimi me pasiguri:** Gjenerimi i ndikimeve për `M` misione kërkon `O(M)` kohë dhe hapësirë; simulimi ruan renditjen e deri `2M` veprimeve me `O(M log M)` kohë dhe `O(M+A+R)` hapësirë për `A` anije dhe `R` regjistrime resursesh, me supozimin e operacioneve hash mesatarisht `O(1)`.

**Ndryshimi dhe shtimi i vendndodhjeve:** Kopjimi i grafit në `MenaxhimVendndodhjesh` kërkon `O(V+E+P+E_r+P_r)` kohë dhe hapësirë për `V` nyje, `E` rrugë, `P` regjistrime resursesh dhe `E_r`/`P_r` lidhjet/resurset e reja (me supozimin e operacioneve të hartave mesatarisht `O(1)`). Shtimi i vendndodhjes përfshin edhe koston e ri-planifikimit të algoritmeve të resurseve dhe misioneve, e cila **nuk** është konstante; ndryshimi i popullsisë nuk i thërret këta algoritme. Tipi ruhet në vetë nyjen, pa hartë të dytë; leximi i tipit nga indeksi i grafit është mesatarisht `O(1)`. Në simulimin kronologjik, ndryshimi i popullsisë mund të shkaktojë ri-planifikim fizik dhe, në modelin demografik, ndryshim të konsumit.

### Rastet kufitare dhe analiza e zgjeruar

Kufijtë më poshtë plotësojnë tabelën e mësipërme. Për algoritmet që varen nga topologjia, renditja e kërkesave ose shpërndarja e të dhënave, nuk supozohet një shpërndarje probabilistike e hyrjeve: një kompleksitet mesatar asimptotik më i ngushtë nuk nxirret nga matjet me një seed. Operacionet hash trajtohen me kosto mesatare konstante; kufijtë strukturorë nuk janë garanci për përplasje arbitrare hash.

| Algoritmi | Rasti më i mirë / puna e pashmangshme | Rasti mesatar ose varësia nga hyrja | Rasti më i keq / hapësira shtesë |
|---|---|---|---|
| Dijkstra me ndalim | Inicializimi i strukturave `O(V)` për kërkim jo trivial me indeks të gatshëm | Varet nga nyjet e finalizuara dhe skajet e shqyrtuara | `O(V+(V+E)log V)` / `O(V)`; indeksi `O(V+E)` |
| Parashikimi | `Θ(P)` | `Θ(P)` | `Θ(P)` / `O(P)` |
| Knapsack DP | `Θ((n+1)(B+1))` për alokimin dhe mbushjen | I njëjti rend, pavarësisht renditjes | `Θ((n+1)(B+1))` / `Θ((n+1)(B+1))` |
| Knapsack Greedy | `Θ(n)` për lista tashmë të renditura (sort adaptiv dhe skanim) | Varet nga renditja e raporteve | `O(n log n)` / `O(n)` |
| Cache i rrugëve | Hit mesatarisht `O(1)` | Varet nga raporti hit/miss dhe gjatësia e rrugëve | Miss: Dijkstra + indeksim i rrugës; `O(C+L_c)` për ruajtjen |
| Invalidimi | Pa varësi të prekura, kontroll mesatarisht `O(1)` për cache-in | `O(k+L_k)` për fshirjen selektive | `O(C+L_c)` globalisht; nuk përfshin rillogaritjet pasuese |
| Resurset hibride | Edhe pa mungesa, parashikimi dhe ndërtimi i indekseve kanë kosto | Varet nga nevojat, kandidatët, pemët e ripërdorura dhe kapacitetet e shteruara | Kufiri parametrik më poshtë; ruajtje e pemëve të kufizuara dhe e rrugëve të rezultateve |
| Misionet Greedy | Pa kërkesa për caktim, mbetet ndërtimi i strukturave hyrëse | Varet nga kandidatët realë, ndarja, magazina dhe afatet | Kufiri i tabelës kryesore për caktimin bazë; shtesat më poshtë për ripozicionim |
| MetaOptimizues | Vendimi DP/Greedy dhe profili: `O(1)` | Parashikim për urgjencën `O(P)`; kontroll i kërkesave deri `O(K)` | Të njëjtat kufij për vendimet, plus algoritmet e zgjedhura; numërues me numër kategorish të kufizuar |
| Gjenerimi i pasigurisë | `Θ(M)` për M caktime | `Θ(M)` me harta hash mesatare | `O(M)` nën të njëjtin supozim; `O(M)` hapësirë |

**Kufij parametrikë për variantet e zgjeruara.** Le të jetë `D=O(V+(V+E)log V)` kostoja e një kërkimi të plotë me indeks të gatshëm. Në `ShperndarjeGreedy`, `T` numëron raundet, `F` kandidatët e shqyrtuar gjithsej, `K` kërkimet/pemët e nisura (duke përfshirë fallback-et) dhe `S` rindërtimet ose kontrollet e certifikatës së lidhshmërisë. Një kufi konservativ nën koston mesatare hash është `O(P+Q log(Q+1)+V+E+T(P+V+E+P log(P+1))+K D+S(V+E)+F(V+E))`, duke numëruar rindërtimin dhe kontrollin e rrugëve. Parametrat janë numërues të punës reale, jo konstante të pavarura nga hyrja. Cache LRU i pemëve të kostos mban deri 8 marrës; hapësira e tyre është `O(V)` për këtë kufi fiks, përveç indeksit `O(V+E)`, pemës kohore lokale, furnizuesve `O(P)` dhe rrugëve të ruajtura në rezultate. Nuk pretendohet që çdo furnizues vlerësohet vetëm një herë gjatë gjithë planifikimit.

Për `PlanifikimMisioneve`, kufiri bazë në tabelën kryesore nuk mbulon vetvetiu kërkimet e rrugëve të misioneve të jashtme apo ripozicionimin bosh. Me `H` tentativa kandidatësh (përfshirë ndarjet), `J` kërkime të reja rrugësh dhe `M_f` caktime të mbajtura pas ndarjes, shtohet një kufi konservativ `O(J D + H(V+E+M_f log(M_f+1)))` për kërkimin, kontrollin e rrugëve dhe magazinës, përveç përgatitjes, rezervimeve dhe renditjes. Rrugët e ruajtura shtojnë hapësirë sipas gjatësisë totale të tyre. Indeksi sipas vendndodhjes ul kandidatët e vizituar në praktikë; në rastin e keq mund të shqyrtohen shumë anije dhe nuk garantohet reduktim konstant.

Për `MatjePasigurie`, me `s` kufij vonese dhe `r` prova për kufi, kostoja përfshin ndërtimin e planit një herë, `s*r` simulime statike dhe përmbledhjen statistikore (renditja e mostrave për percentila deri `O(s*r log(r+1))` për numër fiks metrikash). Nuk është optimizim stokastik i planit. Simulimi kronologjik dhe ri-planifikimi trashëgojnë kostot e komponentëve të thirrur; në mungesë të një modeli probabilistik të ngjarjeve nuk deklarohet një rast mesatar më i ngushtë.

**Korrektësia dhe vështirësia llogaritëse.** Për Dijkstra, finalizimi i nyjës me distancën minimale është i vlefshëm për peshat jo-negative; ndalimi kur finalizohet destinacioni ruan optimumin për profilin skalar. Reverse Dijkstra përdor skajet e kthyera, prandaj distancat nga marrësi në grafin e kthyer korrespondojnë me distancat drejt marrësit në grafin origjinal. Kufijtë e kostos vlejnë për renditjen e kandidatëve në grafin e mbetur; kontrolli i afatit, stokut, kapacitetit dhe magazinës mbetet i domosdoshëm. Kjo nuk është provë e optimumit global të shpërndarjes. Për cache-in, nëse vetëm një skaj përkeqësohet dhe një rrugë optimale e ruajtur nuk e përdor atë, ajo mbetet optimale për koston e mëparshme; përmirësimi ose hapja mund të krijojë rrugë më të mira edhe për çelësa të paprekur, ndaj përdoret invalidimi global. Ky argument vlen për rrugët me profil të fiksuar dhe nuk garanton optimum të planit të përbashkët.

Knapsack 0/1 është NP-hard: formulimi përmban problemin klasik me kosto dhe vlerë të çdo projekti. DP zgjidh nënproblemin e modeluar me rekurrencën për marrjen/mosmarrjen e projektit, me buxhet të plotë dhe pikë të shkallëzuara, jo të gjithë civilizimin. Kompleksiteti pseudo-polinomial varet nga vlera numerike e B, jo vetëm nga numri i biteve të saj. Edhe caktimi i përgjithshëm me kapacitete dhe afate përmban variante kombinatorike të vështira: p.sh. vendosja e ngarkesave të pandashme në anije me kapacitete të kufizuara përfshin vendosjen në kontejnerë (bin packing). Ky është argument për një nënproblem të përgjithësuar, jo provë NP-hard për çdo variant të kufizuar të implementimit. Greedy shmang enumerimin e kombinimeve; ruan kufizimet e kontrolluara gjatë ndërtimit, por nuk ka raport të provuar aproksimimi për problemin e integruar. Shembujt e test5 ku hapja e rrugës ul sasinë e caktuar dhe ku Greedy humb ndaj DP janë kundërshembuj ndaj pretendimit të optimumit universal.

**Kontributi i projektit.** Kontributi është përshtatja dhe integrimi i teknikave standarde në `ShperndarjeGreedy`, `CacheRrugesh`, `RiplanifikimSelektiv` dhe `PlanifikimMisioneve`: kërkim i kthyer sipas marrësit, zgjerim sipas kufirit të kostos, ripërdorim i kufizuar i pemëve, kontroll i afateve dhe rezervimeve, indeks i varësive të skajeve dhe indeks i anijeve sipas vendndodhjes. Nuk pretendohet shpikja e Dijkstra-s, DP-së ose Greedy-t. Pseudokodi dhe argumentet në seksionin 4, krahasimet në seksionin 7 dhe krahasimi baseline/hybrid/adaptive në seksionin 7 mbështesin këtë kontribut.

## 6. Të dhënat dhe riprodhueshmëria
**`data/small/kerkesat_misioneve.csv`** (edhe në dataset-et e tjera sintetike ku është gjeneruar)

```csv
id,nga,te,lloji,sasia,afatiOre
```

`id` identifikon kërkesën; `nga` dhe `te` janë ID planetësh; `lloji` është resursi, `sasia` është sasia që kërkohet të transportohet, ndërsa `afatiOre` është afati në orë. Formati i vjetër mbetet i vlefshëm. Pas `afatiOre` mund të shtohen `rendesia`, `prioriteti`, ose të dyja në rendin `rendesia,prioriteti` (0–10). Pa kolonën `rendesia` merret rëndësia strategjike e destinacionit; pa `prioriteti` merret 0. Kur të paktën një kërkesë e jashtme ka prioritet pozitiv, rezervimet mes kërkesave të jashtme renditen sipas heuristikës, afatit dhe ID-së. Rezervimet ekzistuese të shpërndarjes së resurseve ruhen. Aftësitë e anijes nxirren nga lloji/sasia e ngarkesës, karburanti dhe afati; nuk ka kolonë për aftësi të tjera të specializuara.

**`data/test5/planetet.csv`**

```csv
id,x,y,popullsia,teknologjia,mbrojtja,rendesiaStrategjike
```
**`data/test5/rruget.csv`**

```csv
id,nga,te,distanca,koha,karburanti,rreziku,kapaciteti,besueshmeria,disponueshme
```
**`data/test5/resurset.csv`**

```csv
idPlaneti,lloji,prodhimiDitor,konsumiDitor,stoku,kapacitetiMagazinimit
```

**Zgjerime opsionale të formateve:** `planetet.csv` mund të ketë kolonën e fundit `lloji` (`PLANET`, `KOLONI`, `STACION`; parazgjedhje `PLANET`). Në këtë model stacionet nuk kanë popullsi civile. `rruget.csv` mund të ketë kolonën e fundit `wormhole` (`true`/`false`; parazgjedhje `false`). Wormhole përdor të njëjtat kufizime e kosto si çdo skaj; shembja realizohet me `BLLOKO_RRUGE`. `resurset.csv` mund të ketë kolonën e fundit `rendesia` (0–10; parazgjedhje 5). Rëndësia e resursit zgjidh barazitë pas urgjencës dhe rëndësisë strategjike, para ID-së/llojit. Çdo rresht duhet të ketë saktësisht kolonat e deklaruara. Dataset-et ekzistuese nuk kërkojnë konvertim.
**`data/test5/infrastruktura.csv`**

```csv
id,planetId,emri,kosto,ndikimResurse,ndikimPopullsi,ndikimEnergji,vleraStrategjike,kohaNdertimit
```
Ky skedar përmban 6 projekte infrastrukturore dhe lexohet nga `LexuesCSV.lexoInfrastrukture`.

**`data/test5/anijet.csv`**

```csv
id,planetiAktual,kapacitetiNgarkeses,karburantiAktual,kapacitetiKarburantit,shpejtesia,eLireNgaOra,besueshmeria,kostoPerOre,resursetLejuara
```

Skedari përmban 7 anije. `shpejtesia` është faktor ndaj kohës bazë (p.sh. `2.0` e përgjysmon kohën); `resursetLejuara` ndan llojet me `|`. Misionet krijohen nga planet e shpërndarjes së resurseve dhe, kur ekziston `kerkesat_misioneve.csv`, shtohen edhe kërkesat e jashtme duke respektuar rezervimet; rezultatet shkruhen në CSV. Ngjarjet kronologjike lexohen nga `Main ngjarje` dhe nga `Main simulim` kur ekziston `ngjarjet.csv` në dosjen e dataset-it.

**Ngjarjet kohore (Ngjarjet kronologjike)** ruhen veçmas nga të dhënat bazë të galaktikës te `data/shembuj/ngjarjet_kohore.csv`:

```csv
ora,tipi,parametra
2,PRISH_ANIJE,1
4,NDRYSHO_PRODHIM,1:USHQIM:1
6,MISION_URGJENT,88:1:2:USHQIM:1:24:10
```

Për `MISION_URGJENT`, parametrat janë `id:nga:te:lloji:sasia:afatiOre:rendesia[:prioriteti]`. Afati i kërkesës në simulimin kronologjik është orë absolute; `Main ngjarje` vetëm rendit ngjarjet dhe krijon plane. Orët duhet të jenë numra jonegativë të fundëm. Ngjarjet në të njëjtën orë ruajnë rendin në CSV.

Formate të tjera të mbështetura (parametrat ndahen me `:`):

| Tipi | Parametrat |
|---|---|
| `BLLOKO_RRUGE`, `HAP_RRUGE` | `idRruge` |
| `PRISH_ANIJE` | `idAnije` |
| `NDRYSHO_PRODHIM` | `idPlaneti:llojiResursi:prodhimIRi` |
| `PERDITESO_RRUGE`, `SHTO_RRUGE` | `id:nga:te:distanca:koha:karburanti:rreziku:kapaciteti:besueshmeria:disponueshme[:wormhole]` |
| `NDRYSHO_POPULLSI` | `idPlaneti:popullsiaRe` |
| `SHTO_VENDNDODHJE` | `id:x:y:popullsia:teknologjia:mbrojtja:rendesiaStrategjike:lloji:resurse:rruge` |

`PERDITESO_RRUGE` zëvendëson atributet e skajit të identifikuar, jo origjinën/destinacionin. Në përditësim të një wormhole, shënoni `true` edhe për atributin e fundit. Për `SHTO_VENDNDODHJE`, `resurse` dhe `rruge` janë lista me ndarës `|`, ose `-` për listë boshe. Çdo resurs ka fushat `lloji;prodhimi; konsumi;stoku;kapaciteti[;rendesia]`; çdo rrugë ka fushat e mësipërme të rrugës me `;` në vend të `:`. Resurset i përkasin nyjes së re dhe lidhjet duhet ta prekin atë. Për shembull, me nyjen 1 ekzistuese dhe ID-të 1001/1002/10001 të lira:

```csv
ora,tipi,parametra
2,SHTO_VENDNDODHJE,1001:10:20:50:5:4:6:KOLONI:USHQIM;0;0;5;100;9:10001;1;1001;1;1;1;0;100;1;true;true
3,MISION_URGJENT,88:1:1001:USHQIM:3:20:4:8
4,NDRYSHO_POPULLSI,1001:55
5,SHTO_VENDNDODHJE,1002:11:20:0:5:4:6:STACION:-:-
6,BLLOKO_RRUGE,10001
```

Referencat e misioneve urgjente, nyjeve dhe rrugëve të reja kontrollohen sipas rendit kronologjik; një nyje e zbuluar nuk mund të përdoret para ngjarjes së shtimit. Ngjarjet e flotës dhe skajeve përdorin gjithashtu validimet ekzistuese gjatë zbatimit. Stoku fillestar i kolonisë së re vjen nga hyrja e ngjarjes, jo nga prodhimi artificial i algoritmit; normat e saj integrohen vetëm pas orës së shtimit.

Në simulimin pa `--civilizim`, popullsia ndryshon nga ngjarjet eksplicite, pa ndryshim automatik të konsumit. Me `--civilizim`, ruhet modeli hipotetik ditor me konsum të shkallëzuar sipas popullsisë së referencës së çdo nyjeje. Për referencë me popullsi zero, konsumi i dhënë ruhet sepse nuk ka normë të kalibruar për frymë. Le të jenë `P0` popullsia fillestare, `A` hyrjet (edhe popullsia e kolonisë së zbuluar), `D` daljet eksplicite dhe `Pf` popullsia përfundimtare: humbjet e modeluara janë `P0+A-D-Pf`; treguesi i mbijetesës është `(Pf+D)/(P0+A)` kur emëruesi është pozitiv. Daljet e jashtme nuk trajtohen si vdekje dhe nuk ndiqen pas largimit. Ky është bilanc agregat, jo model i individëve, lindjeve apo migrimit të kalibruar. Resurset e kolonive të shtuara pas mbylljes së fundit ditore nuk marrin mbulim të pamatur në score-in faktik. CSV i zgjeruar i simulimit shton në fund `hyrjePopullsie,daljePopullsie` (51 kolona me civilizim; 38 pa të).

### Madhësitë dhe gjenerimi i dataset-eve

Tabela paraqet konfigurimet e dataset-eve dhe shtrirjen e verifikimit eksperimental.
| Dataset-i | Planetë | Rrugë | Kërkesa sintetike misioni | Anije | Projekte | Statusi |
|---|---:|---:|---:|---:|---:|---|
| `test5` | 5 | 8 | 7 plane misioni nga Shpërndarja e resurseve | 7 | 6 | Teste dhe integrim |
| Small | 100 | 500 | 50 | 40 | 30 | **Gjeneruar dhe matur** |
| Medium | 1,000 | 10,000 | 500 | 200 | 100 | **Gjeneruar dhe matur** (rrugë, Knapsack, cache) |
| Large | 10,000 | 100,000 | 5,000 | 500 | 200 | **Gjeneruar dhe matur** (rrugë, cache, Knapsack, integrim statik dhe simulim kronologjik me grupim) |
| Extreme | 100,000 | 1,000,000 | 50,000 | 800 | 300 | **Gjeneruar dhe matur** (40 kërkime rrugësh: OK; simulimi kronologjik me grupim: TIMEOUT) |

Gjeneratori Python përdor **seed `2026`** dhe krijon një cikël të orientuar aktiv për lidhshmëri, me skaje të tjera shtesë; testet kontrollojnë determinueshmërinë dhe strukturën. `kerkesat_misioneve.csv` përmban kërkesa **sintetike** që tashmë mund të lexohen nga `LexuesCSV.lexoKerkesaMisioni` dhe integrohen në `Main.java`; kjo nuk përbën provë të benchmark-ut të plotë në Large/Extreme. Integrimi kronologjik është matur edhe në `data/medium`, `data/large` dhe `data/extreme`, me kufizimet e shënuara në seksionin 7.

Komandat për gjenerimin opsional të dataset-eve të tjera:

```bat
python scripts\gjenero_dataset.py large --seed 2026
python scripts\gjenero_dataset.py extreme --seed 2026
```

Dataset-et **Large** dhe **Extreme** janë gjeneruar dhe testuar në Windows me seed `2026`. Gjenerimi i kërkesave sintetike nuk nënkupton përpunimin ose përmbushjen e tyre. Numrat 5 000 dhe 50 000 përshkruajnë skedarët e hyrjes; provat e shkallëzueshmërisë nuk konfirmojnë ekzekutimin e të gjitha kërkesave të jashtme. Rezultatet e simulimit raportohen veçmas në seksionin 7.

## 7. Eksperimentet dhe rezultatet
### Rezultate funksionale që janë verifikuar
| Kërkesa | Profili | Rruga e gjetur | Kosto | Nyje të eksploruara |
|---|---|---|---:|---:|
| 1 → 5 | `FURNIZIM` | 1 → 3 → 5 | 1.0760 | 5 |
| 4 → 1 | `NORMAL` | 4 → 5 → 1 | 1.0440 | 3 |
| 2 → 4 | `EMERGJENCE` | 2 → 3 → 4 | 0.6790 | 3 |

Rruga direkte **2 → 4** është e bllokuar, prandaj Dijkstra zgjedh një rrugë alternative. Për kërkesën **1 → 5**, distanca totale është `12`, koha `14` orë, karburanti `19` njësi dhe besueshmëria e llogaritur `0.8460` nën supozimin e pavarësisë.

Në ekzekutimet fillestare në Windows u regjistruan rreth **10–13 ms për kërkim**, por këto janë **matje individuale**, jo krahasime statistikore ose prova të shkallëzueshmërisë. Benchmark-et e eksperimenteve janë kryer më pas në seri të përsëritura; shih krahasimet eksperimentale në këtë seksion. Matjet individuale të mëparshme ruhen vetëm si referencë historike.

### Knapsack DP kundrejt Greedy

| Buxheti | DP: projekte | DP: pikë | Greedy: projekte | Greedy: pikë | Diferenca |
|---:|---|---:|---|---:|---:|
| 100 | 1, 3, 6 | 148.0 | 3, 2, 4 | 146.0 | +2.0 |
| 70 | 1, 2 | 106.0 | 3, 4 | 100.0 | +6.0 |

Të dy algoritmet respektojnë buxhetin. **DP është optimal për këtë model të Knapsack 0/1**, ndërsa Greedy sipas raportit vlerë/kosto nuk garanton optimalitet. Në optimizimin e infrastrukturës dhe menaxhimin e ndërtimeve kaluan **51/51 teste** në verifikimin përfundimtar; përfshihet kontrolli i DP me kërkim shterues (*brute force*) në 50 raste të vogla me `seed = 2026`.

Matje individuale me buxhet 100: DP `1.946 ms`, Greedy `11.736 ms`; me buxhet 70: DP `1.937 ms`, Greedy `12.658 ms`. Këto janë **ekzekutime fillestare**, jo provë se DP është përgjithësisht më i shpejtë se Greedy.

### Ndërtimet infrastrukturore në `test5`

Në demonstrimin `java -cp out Main ndertime 100 data\test5`, DP shpenzon buxhetin `100/100` dhe zgjedh projektet `1, 3, 6`. Koha e nisjes është ora zero. Rezultatet e kontrolluara në Windows:

| Projekti | Planeti | Përfundimi | Ndryshimi i prodhimit ditor pas përfundimit |
|---|---:|---:|---|
| 6 | 2 | Ora 72 (dita 3) | USHQIM `50 → 55`; ENERGJI `120 → 144` |
| 1 | 1 | Ora 168 (dita 7) | USHQIM `120 → 222`; ENERGJI `70 → 112` |
| 3 | 3 | Ora 288 (dita 12) | USHQIM `200 → 340`; ENERGJI `80 → 160` |

Vlerat janë rezultat i përqindjeve të modelit. **Stoku fizik nuk ndryshon** në këtë demonstrim: prodhimi i rritur ndikon parashikimet dhe planet e rillogaritura, por nuk akumulohet në një simulim kohor të integruar. Demonstrimi `Main ndertime` është i veçantë nga nënkomandat `Main integrim` dhe `Main simulim`. Testet kontrollojnë afatet, aktivizimin vetëm një herë, përputhjen e planeve pas rillogaritjes, cache-in dhe mosndryshimin e grafit fillestar.

### Shpërndarja e resurseve në `test5`
Në `data/test5/` me horizont **7 ditë** dhe rezervë **2 ditë konsumi**, parashikimi identifikoi:

| Planeti | Resursi | Stoku teorik në fund | Rezerva | Mungesa |
|---|---|---:|---:|---:|
| 2 | USHQIM | 5 | 150 | 145 |
| 3 | ENERGJI | 120 | 200 | 80 |
| 4 | USHQIM | -170 | 140 | 310 |
| 4 | ENERGJI | -155 | 150 | 305 |
| **Totali** | | | | **840** |

Vlerat negative të stokut final paraqesin **deficit teorik**. Rezultatet e planeve (jo dërgesave të kryera):

| Varianti | Plane | Sasi e planifikuar | Mungesa e pambuluar | Kërkime Dijkstra |
|---|---:|---:|---:|---:|
| `BAZE` | 6 | 575 | 265 | 24 |
| `URGJENCE` | 7 | 575 | 265 | 27 |

Të dy variantet planifikojnë `575/840 ≈ 68.45%` të mungesave të parashikuara. Urgjenca ndryshon renditjen dhe shpërndarjen sipas planetëve, por **nuk rrit sasinë totale** në këtë dataset. Varianti me urgjencë kryen **3 kërkime Dijkstra më shumë**, pa qenë kjo provë për kohën e përgjithshme. `TestResurse` kaloi **72/72 kontrolle në Windows**, përfshirë rastet kufitare të stokut, kapacitetit, drejtimit të rrugëve dhe afateve. Këto janë rezultate funksionale, jo eksperimente performance.

### Planifikimi i misioneve në `test5`
Për `data/test5/`, me 7 anije, horizont 7 ditë dhe rezervë 2 ditë konsumi, Planifikimi i misioneve përdori **7 plane me urgjencë nga Shpërndarja e resurseve** (575 njësi):

| Matja | `RADHE` | `PRIORITET` |
|---|---:|---:|
| Misione gjithsej | 7 | 7 |
| Misione `CAKTUAR` | 5 | 5 |
| Misione `SHTYRE` | 2 | 2 |
| Njësi me anije të caktuar | 560 | 560 |
| Njësi të shtyra | 15 | 15 |

Të dyja variantet caktuan **560/575 ≈ 97.39%** të sasisë së planifikuar nga Shpërndarja e resurseve, jo të mungesës së përgjithshme në galaktikë. Dy misionet e shtyra janë transferimet `1 → 4, ENERGJI, 2 njësi` dhe `5 → 4, ENERGJI, 13 njësi`. Në demonstrim variantet dhanë të njëjtin rezultat; **një test konkurrimi për të njëjtën anije** verifikon që prioritizimi mund ta ndryshojë vendimin.

`TestMisione` kaloi **68/68 kontrolle në Windows me Java 25**, përfshirë afatet strikte, mungesën e anijes në origjinë, ngarkesën, karburantin, misionet zinxhir, magazinën në orën reale të mbërritjes dhe rastet e pavlefshme CSV. Këto janë **teste funksionale në shembuj të vegjël**, jo benchmark. Statusi `CAKTUAR` është orar i propozuar, jo mision i kryer.

### Ri-planifikimi dhe cache-i në `test5`
Demonstrimi përdor `data/test5/` dhe **10 kërkesa rrugësh të ruajtura**. Para ngjarjeve, Shpërndarja e resurseve planifikon **575 njësi** dhe Planifikimi i misioneve cakton anije për **560 njësi**. Ngjarjet më poshtë ekzekutohen **në rendin e dhënë**, prandaj sasitë pas secilës ngjarje nuk janë skenarë të pavarur.

| Ngjarja | Invalidimi | Dijkstra selektiv / nga zero | Nyje selektive / nga zero | Sasi e caktuar para → pas |
|---|---|---:|---:|---:|
| Bllokimi i rrugës 5 | Selektiv, 4 nga 10 kërkesa | 4 / 10 | 16 / 32 | 560 → 225 |
| Hapja e rrugës 4 | Global, 10 nga 10 | 10 / 10 | 34 / 34 | 225 → 405 |
| Prishja e anijes 1 | Pa invalidim | 0 / 10 | 0 / 34 | 405 → 225 |
| Ndryshimi i prodhimit | Pa invalidim | 0 / 10 | 0 / 34 | 225 → 235 |

Për bllokimin, janë kryer **60% më pak kërkime Dijkstra** dhe janë eksploruar **50% më pak nyje** në grupin e kërkesave të cache-it. Kjo **nuk** do të thotë ulje 60% e kohës së të gjithë planifikimit, sepse algoritmet e resurseve dhe misioneve mund të rillogariten plotësisht. Invalidimi global me 10 kërkime tregon një rast ku cache-i nuk kursen kërkime. Në testet automatike, **80 skenarë me seed 2026** verifikuan përputhjen e cache-it me Dijkstra nga zero për **60 kërkesa për skenar**. U verifikua gjithashtu përputhja e planeve të algoritmeve të resurseve dhe misioneve me rillogaritjen e plotë për ngjarjet e testuara.

`TestRiplanifikim` kaloi **76/76 kontrolle** në Windows me Java 25. Rezultatet demonstrative ruhen te `rezultate/faza6_ngjarje.csv` (emërtim historik); kohët e demonstrimit nuk janë benchmark përfundimtar. Statuset `CAKTUAR` janë orare të propozuara.

### Matjet Small/Medium dhe krahasimet algoritmike (24.11.2026)

Metodologjia: dataset-e të gjeneruara me `seed=2026`, dy përsëritje ngrohjeje dhe pesë përsëritje të matura për variant. Vlerat kohore janë **mediana në ms**, nga seria e matjeve në Windows e datës 24.11.2026. Leximi i CSV-së nuk përfshihet në kohët e algoritmeve; për cache-in përdoret cache e ngrohtë dhe mbushja fillestare nuk përfshihet.

| Algoritmi dhe dataset-i | Varianti i parë | Mediana | Varianti krahasues | Mediana | Rezultati |
|---|---|---:|---|---:|---|
| Dijkstra, Small (80 kërkesa) | Me ndalim | 4.439 | Pa ndalim | 10.258 | Kosto identike |
| Dijkstra, Medium (100 kërkesa) | Me ndalim | 50.261 | Pa ndalim | 81.850 | Kosto identike |
| Knapsack, Small (30 projekte, B=500) | DP | 0.298 | Greedy | 0.108 | 858.5 / 858.5 |
| Knapsack, Medium (100 projekte, B=1500) | DP | 1.859 | Greedy | 0.222 | 2689.0 / 2688.6 |
| Cache, Small (80 kërkesa) | Selektiv | 0.859 | Nga zero | 3.702 | 11 / 80 kërkime |
| Cache, Medium (100 kërkesa) | Selektiv | 3.760 | Nga zero | 42.547 | 5 / 100 kërkime |

Ndalimi i hershëm ruajti rezultatin e Dijkstra-s pa ndryshuar kompleksitetin e rastit më të keq. Knapsack DP dha vlerë optimale për modelin 0/1; Greedy ishte më i shpejtë, por në Medium dha vlerë 0.4 më të ulët. Invalidimi selektiv i cache-it përfshiu vetëm kërkesat e prekura nga bllokimi i skajit `269` (Small) ose `1623` (Medium). Korrektësia e rrugëve u kontrollua kundrejt rillogaritjes nga zero, ndërsa kostot e krijimit të cache-it, kopjimit të grafit dhe ri-planifikimit të resurseve/misioneve nuk përfshihen në këto mediana.

**Planifikimi i resurseve dhe misioneve.** Në `test5`, të dy variantet e shpërndarjes planifikuan 575 njësi, ndërsa të dy variantet e caktimit të misioneve caktuan 560 njësi. Në Small, të dy variantet e resurseve planifikuan 2,998 njësi; caktimi sipas radhës realizoi një plan prej 787 njësish dhe ai me prioritet prej 886 njësish. Medianat në `test5`: resurse bazë/urgjencë `0.765/0.859 ms`, misione sipas radhës/prioritetit `0.402/0.370 ms`. Në Small: resurse `9.291/9.271 ms`, misione `1.201/1.889 ms`. Këto janë **sasi të planifikuara e të caktuara**, jo dorëzime faktike.

Artefaktet: `rezultate/faza7_matje.csv`, `docs/rezultate/faza7_permbledhje.csv` dhe `docs/grafike/faza7_*.png`. Përdorimi i pesë matjeve dhe një `seed` të vetëm kufizon përgjithësimin statistikor të rezultateve.

### Shkallëzueshmëria Large dhe Java heap (24.11.2026)

Dataset-i Large përmban **10,000 planetë**, **100,000 rrugë**, 5,000 kërkesa sintetike të misioneve, 500 anije dhe 200 projekte (`seed=2026`). Eksperimentet me **40 kërkesa rrugësh**, Java 25.0.2, `-Xmx2g`, dy përsëritje ngrohjeje dhe pesë matje prodhuan:

| Varianti | Mediana e kohës | Kërkime Dijkstra |
|---|---:|---:|
| Dijkstra me ndalim të hershëm | 370.667 ms | 40 |
| Dijkstra pa ndalim | 745.294 ms | 40 |
| Cache selektiv pas bllokimit | 28.970 ms | 2 |
| Dijkstra nga zero pas bllokimit | 355.275 ms | 40 |

Kostot e rrugëve përputheshin ndërmjet varianteve të Dijkstra-s. Bllokimi i skajit `97312` invalidonte **2 nga 40** kërkesat; rrugët e cache-it pas ngjarjes u kontrolluan kundrejt Dijkstra-s nga zero. Raporti i medianave ishte rreth **2.01×** për ndalimin e hershëm dhe **12.26×** për cache-in selektiv. Koha e leximit të të dhënave dhe e mbushjes fillestare të cache-it nuk përfshihet.

Në matjen e veçantë të memories, heap-i pas leximit të grafit ishte **55.96 MiB**, ndërsa piku i kampionuar **180.16 MiB** me kufi `-Xmx2048m`. Piku i kampionuar nuk është maksimumi absolut dhe nuk përfaqëson memorien totale RAM (RSS). Këto eksperimente historike Large verifikojnë performancën e kërkimeve, **jo** përfundimin e simulimit të integruar Large, i cili është verifikuar veçmas më 03.12.2026.

Artefaktet: `rezultate/large_matje.csv`, `rezultate/large_memorie.csv`, `docs/rezultate/large_permbledhje.csv`, `docs/grafike/large_rruge_koha.png` dhe `docs/grafike/large_cache_koha.png`.

### Shkallëzueshmëria e simulimit të integruar (24.11.2026)

Matjet në Windows, me dataset-e të gjeneruara me `seed=2026`, kufi eksperimental të vetëpërcaktuar 30 s për proces dhe `-Xmx2048m`, dallojnë 40 kërkime Dijkstra nga simulimi kronologjik 24-orësh. Koha totale përfshin nisjen e JVM-së dhe leximin e CSV-ve; `heapPik` është maksimum i kampionuar i Java heap, jo RAM-i total.

| Dataset | Dijkstra: 40 kërkesa | Heap Dijkstra | Simulimi i zakonshëm, 24 h | Simulimi i grupuar (1 h), 24 h | Heap i grupuar |
|---|---:|---:|---|---|---:|
| Small | — | — | OK, pa matje të re në këtë seri | 0.527 s (matje historike) | 45.15 MiB |
| Medium | 0.342 s | 40.15 MiB | TIMEOUT, 30 s | **20.059 s** | 215.56 MiB |
| Large | 1.253 s | 101.53 MiB | TIMEOUT, 30 s | **TIMEOUT, 30 s** | N/A |

Varianti i grupuar konsolidon ri-planifikimet e shkaktuara nga mbërritjet në intervale njëorëshe; ngjarjet dhe ndërtimet trajtohen në orët përkatëse. Ky është **kompromis heuristik cilësi–kohë**, jo transformim që ruan detyrimisht vendimet: në provën lokale Small, score-i ndryshoi nga 56.85 në 56.97. Për `test5`, mënyra e zakonshme ruan rezultatin faktik 55.47. Në Medium, grupimi përfundon brenda buxhetit të testuar (matja e 24.11.2026); në këtë seri historike nuk u vërtetua përfundimi i sistemit të integruar Large brenda 30 s. `N/A` për heap-in e Large do të thotë se ekzekutimi u ndërpre nga timeout-i, **jo** se u tejkalua kufiri i memories. Rezultatet janë prova individuale, jo mediana të përsëritura. CSV: `rezultate/hapi8_shkallezueshmeri.csv` (seria e 24.11.2026); rezultatet e mëparshme ruhen te `rezultate/shkallezueshmeri.csv`.

### `CivilizationScore` para dhe pas bllokimit (21.11.2026)

Në verifikimin përfundimtar në Windows me Java 25, `TestCivilizationScore` kaloi 86/86 kontrolle. Në `data/test5` u krahasua plani fillestar me planin pas ngjarjes demonstrative `BLLOKO_RRUGE`.

| Treguesi i planit | Fillimisht | Pas ngjarjes |
|---|---:|---:|
| `CivilizationScore` | **69.02/100** | **40.76/100** |
| Siguria e resurseve sipas caktimeve | 66.7% | 30.6% |
| Mbulimi i nevojave sipas popullsisë | 93.6% | 58.1% |
| Realizueshmëria e misioneve sipas njësive | 97.4% | 50.7% |
| Potenciali i infrastrukturës | 53.0% | 53.0% |
| Mungesat e parashikuara | 840 | 840 |
| Transferimet e planifikuara | 575 | 507 |
| Njësitë me anije të caktuara | 560 | 257 |
| Mungesat pas caktimeve | 280 | 583 |
| Distanca e planifikuar | 24.00 | 7.00 |
| Karburanti i planifikuar | 40.00 | 12.00 |
| Kostoja operative e planifikuar | 242.30 | 58.17 |
| Risku mesatar i ponderuar | 0.0726 | 0.0579 |

Rënia prej **28.26 pikësh** pasqyron përkeqësimin e planit të furnizimit dhe caktimit pas bllokimit, sipas formulës dhe peshave të përcaktuara. Distanca, karburanti dhe kostoja më të ulëta pas ngjarjes nuk duhen interpretuar si përmirësim global: ka më pak misione të caktuara. **Asnjë statistikë nuk përfaqëson dërgesa të kryera fizikisht.** Nuk është kryer ende kalibrim eksperimental i peshave; një score faktik për simulimin Large raportohet veçmas në provat e 03.12.2026, ndërsa Extreme nuk ka rezultat përfundimtar të integruar.

### Ngjarjet kronologjike, simulimi dhe vendndodhjet

Në demonstrimin e ngjarjeve nga `data/shembuj/ngjarjet_kohore.csv`, përpunimi ruan rendin kronologjik dhe ndryshon caktimet pas çdo ngjarjeje:

| Ora | Ngjarja | Resurset u rillogaritën? | Misionet u rillogaritën? | Njësi të caktuara |
|---:|---|---|---|---:|
| 2 | `PRISH_ANIJE` | Jo | Po | 337 |
| 4 | `NDRYSHO_PRODHIM` | Po | Po | 194 |
| 6 | `MISION_URGJENT` | Jo | Po | 193 |

Numri i invalidimeve të rrugëve ishte zero në këtë demonstrim. Orët e ngjarjeve përcaktojnë **radhën logjike**, jo lëvizjen reale të anijeve.

Simulimi determinist mbi `test5` dallon planin e caktuar nga rezultatet faktike **të simuluara**:

| Treguesi | Deri në orën 1 | Deri në orën 168 |
|---|---:|---:|
| Misione të caktuara në plan | 5 | 5 |
| Misione të shtyra | 2 | 2 |
| Misione në udhëtim | 5 | 0 |
| Misione të përfunduara | 0 | 4 |
| Misione të dështuara | 0 | 1 |
| Njësi të dorëzuara | 0 | 337 |
| Njësi të humbura | 0 | 223 |
| Karburanti | 40.00 | 40.00 |
| Kosto operative | 242.30 | 242.30 |

Humbja prej 223 njësish vjen nga rregulli determinist i kapacitetit të magazinës në mbërritje. Karburanti/kostoja për regjistrimin në orën 1 janë të njëjta sepse të pesë misionet kanë nisur deri atëherë. Prodhimi dhe konsumi nuk evoluojnë gjatë udhëtimit.

Dy demonstrimet fillestare me `seed=2026/2027` ishin prova individuale dhe nuk përbëjnë vlerësim statistikor. Eksperimenti i përsëritur paraqitet më poshtë.

Demonstrimi i menaxhimit të vendndodhjeve krijoi 7 nyje gjithsej: `1001=KOLONI`, `1002=STACION`; popullsia e nyjës 1 u bë 1300. Këto ndryshime menaxhohen në memorie, jo nga një CSV e përgjithshme e ngjarjeve.

### Analiza statistikore e pasigurisë së misioneve (24.11.2026)

`MatjePasigurie` kryen prova Monte Carlo mbi **të njëjtin plan statik** me `seed`-e të njëjta për vonesa maksimale 0, 4 dhe 8 orë. Modeli përdor dështime Bernoulli sipas besueshmërisë së misionit dhe vonesa të kampionuara uniformisht. Mesatarja, devijimi standard, percentilat P05/P50/P95 dhe intervali i besimit 95% llogariten nga provat individuale; diferencat kundrejt vonesës zero llogariten në çifte sipas `seed`-it.

| Dataset / horizonti | Përsëritje | Vonesa maks. | Dorëzuara, mes. | IC 95% | Diferenca mes. kundrejt 0 h |
|---|---:|---:|---:|---|---:|
| `test5` / 6 h | 200 | 0 h | 316.11 | [310.09, 322.13] | 0.00 |
| `test5` / 6 h | 200 | 4 h | 157.38 | [143.84, 170.91] | −158.74 |
| `test5` / 6 h | 200 | 8 h | 85.24 | [73.57, 96.90] | −230.88 |
| `small` / 24 h | 100 | 0 h | 1270.92 | [1236.28, 1305.56] | 0.00 |
| `small` / 24 h | 100 | 4 h | 1047.28 | [1020.35, 1074.21] | −223.64 |
| `small` / 24 h | 100 | 8 h | 1020.04 | [992.59, 1047.49] | −250.88 |

Në `test5` me horizont **168 h** dhe 200 përsëritje, të tre skenarët dhanë mesataren **316.11** njësi të dorëzuara (IC 95%: [310.09, 322.13]), me diferencë të çiftuar zero. Vonesat ndikojnë dorëzimet brenda horizontit, jo domosdoshmërisht totalin përfundimtar. Modeli nuk është kalibruar mbi të dhëna empirike dhe **nuk** përfshin ri-planifikim kronologjik ose `CivilizationScoreFaktik`. Rezultatet ruhen në `rezultate/pasiguri_prova.csv` dhe `rezultate/pasiguri_permbledhje.csv`; përsëritja e komandës shton rreshta.

### Përmbledhja statistikore e serisë së 24.11.2026

Skripti `scripts/raport_perfundimtar.py` konsolidon matjet e Dijkstra-s, Knapsack, cache-it, resurseve, misioneve, shkallëzueshmërisë dhe analizës Monte Carlo. Ai kontrollon përputhjen e kostove të Dijkstra-s, vlerën DP ≥ Greedy, saktësinë e intervaleve statistikore dhe mungesën e përsëritjeve të dyfishuara sipas konfigurimit. **`TIMEOUT` raportohet si status, jo si kohë përfundimi;** matjet nga konfigurime të ndryshme mbahen të ndara.

Ekzekutimi i verifikuar në Windows prodhoi **45 grupe matjesh dhe 15 krahasime algoritmike**, të ruajtura në `rezultate/hapi8_matje.csv` dhe `rezultate/hapi8_krahasime.csv`. Kopjet e konsoliduara publikohen te [`docs/rezultate/hapi8_matje.csv`](docs/rezultate/hapi8_matje.csv) dhe [`docs/rezultate/hapi8_krahasime.csv`](docs/rezultate/hapi8_krahasime.csv). Për ri-ekzekutim, pasi të jenë gjeneruar CSV-të burimore:

```bat
python scripts\raport_perfundimtar.py --algoritme rezultate\faza7_matje.csv --large rezultate\large_matje.csv --cache rezultate\kontributi_riplanifikim.csv --shkalle rezultate\hapi8_shkallezueshmeri.csv --prova rezultate\pasiguri_prova.csv --statistika rezultate\pasiguri_permbledhje.csv --dalja rezultate
```

Mediana e kohës nuk është interval besimi; Monte Carlo mat vetëm planin statik dhe rezultatet varen nga dataset-et/parametrat. CSV-të e performancës duhet të jenë nga i njëjti version i kodit.

### Simulimi kronologjik i integruar në `test5`

Komanda për riprodhimin e matjes së mëparshme në Windows: `java -cp out Main simulim data\test5 336 100`. Horizonti i ekzekutimit është **336 orë (14 ditë)**. Në këtë dataset **nuk është lexuar asnjë ngjarje dinamike** (`Ngjarje=0`), prandaj shifra e ri-planifikimeve **nuk** është shpejtësi e përpunimit të ngjarjeve.

| Statistika | Rezultati |
|---|---:|
| Ndërtime të përfunduara | 3 |
| Ngjarje të përpunuara | 0 |
| Ri-planifikime gjithsej | 22 |
| Misione të përfunduara | 6 |
| Misione të dështuara | 1 |
| Misione në udhëtim në fund | 0 |
| Misione të caktuara, pa nisur, në fund | 0 |
| Misione të shtyra në planin e fundit | 1 |
| Njësi të dorëzuara | 372 |
| Njësi të humbura gjatë transportit | 223 |
| Mungesa reale të akumuluara në mbylljet ditore | 728 |
| Mbetje nga tejkalimi i kapacitetit të magazinimit | 2117 |
| Karburant i konsumuar | 59.00 |
| Kosto operative e simuluar | 341.63 |

**Interpretim:** këto janë statistika të ekzekutimit të **modelit determinist**, jo një krahasim eksperimental i algoritmeve. `ShtyreNePlan=1` është numër nga plani i fundit, jo domosdoshmërisht shuma historike e të gjitha shtyrjeve. Mungesat dhe mbetjet janë akumulime të bilanceve ditore; nuk duhen ngatërruar me stokun përfundimtar. Për verifikimin e ngjarjeve gjatë udhëtimit përdoren testet e dedikuara; ky demonstrim konkret nuk përmban ngjarje.

### Rezultati i `CivilizationScore` faktik në `test5` (23.11.2026)

Pas 336 orëve, `VleresimCivilizimi.llogaritFaktik()` përdor **vetëm rezultatet e simuluara**:

| Treguesi faktik | Rezultati |
|---|---:|
| `CivilizationScoreFaktik` | **55.47/100** |
| Mbulimi i nevojave të popullsisë (*proxy*, jo mbijetesë e matur) | 90.20% |
| Siguria e resurseve sipas deficitit neto | 54.07% |
| Infrastruktura e përfunduar ndaj vlerës së kandidatëve | 53.05% |
| Realizimi i misioneve | 75.00% |
| Misione të përfunduara / të dështuara | 6 / 1 |
| Njësi të dorëzuara / të humbura në transport | 372 / 223 |
| Mungesa reale të akumuluara | 728 |
| Ndërtime të përfunduara | 3 |
| Ngjarje dinamike të përpunuara në këtë demonstrim | 0 |

Vlerat janë të riprodhueshme për këtë skenar determinist të projektit; nuk dëshmojnë mbijetesë reale, efikasitet në dataset-e të mëdha ose optimum të përgjithshëm. **Mos e interpreto `55.47` si përmirësim apo përkeqësim kundrejt `69.02` të score-it të planit** — formulat dhe popullatat e krahasimit ndryshojnë.

### Grafikët dhe tabelat e publikuara

Grafikët e mëposhtëm janë krijuar nga matjet e ruajtura; emrat historikë të skedarëve mbeten të pandryshuar për të ruajtur përputhshmërinë e skripteve.

| Krahasimi | Koha | Statistika tjetër |
|---|---|---|
| Rrugët | [Koha](docs/grafike/faza7_rruge_koha.png) | [Nyjet e eksploruara](docs/grafike/faza7_rruge_nyje.png) |
| Cache | [Koha](docs/grafike/faza7_cache_koha.png) | [Nyjet e eksploruara](docs/grafike/faza7_cache_nyje.png) |
| Knapsack | [Koha](docs/grafike/faza7_knapsack_koha.png) | [Vlera](docs/grafike/faza7_knapsack_rezultat.png) |
| Resurset | [Koha](docs/grafike/faza7_resurse_koha.png) | [Sasia e planifikuar](docs/grafike/faza7_resurse_rezultat.png) |
| Misionet | [Koha](docs/grafike/faza7_misione_koha.png) | [Sasia e caktuar](docs/grafike/faza7_misione_rezultat.png) |
| Large | [Dijkstra](docs/grafike/large_rruge_koha.png) | [Cache](docs/grafike/large_cache_koha.png) |

Tabela burimore: [Përmbledhja Small/Medium](docs/rezultate/faza7_permbledhje.csv), [Përmbledhja Large](docs/rezultate/large_permbledhje.csv). Raporti statistikor i serisë së 24.11.2026: [grupet e matjeve](docs/rezultate/hapi8_matje.csv) dhe [krahasimet](docs/rezultate/hapi8_krahasime.csv). CSV-të e papërpunuara gjenerohen në `rezultate/`, dosje lokale e përjashtuar nga versionimi; përmbledhjet e publikuara ruhen në `docs/rezultate/`.

### Vlerësimi eksperimental i konsoliduar

Ky vlerësim përmbledh seritë e matjeve të komponentëve kryesorë. Evidenca numerike publikohet në [`docs/rezultate/faza86_permbledhje.csv`](docs/rezultate/faza86_permbledhje.csv); CSV-të e papërpunuara në `rezultate/` mbeten lokale. Raportet dhe grafikët historikë ruhen veçmas. Matjet nuk bashkohen ndërmjet konfigurimeve ose versioneve të ndryshme.

**Metodologjia.** Windows, Intel Core i5-1135G7 (4 bërthama fizike, 8 logjike), RAM 7.76 GiB, heap i konfiguruar 2048 MiB, seed 2026, 3 ngrohje sipas planit dhe 10 përsëritje për variant në seritë e reja. Benchmark-u historik i cache-it përdor 5 përsëritje. Koha raportohet në ms (1 ms = 1 000 000 ns); mediana dhe mesatarja përshkruajnë përsëritje të të njëjtit konfigurim, jo intervale besimi. Nuk hiqen matjet ekstreme. Heap-i i kampionuar nuk është maksimumi i saktë i memories së procesit. Seria e re përmban 480 matje kohore (160 rrugë/cache, 240 Knapsack, 80 resurse/misione), 40 regjistrime të kërkimit të anijeve dhe demonstrime statike/dinamike. Seria historike ka 45 matje (përfshirë mbushjen fillestare të cache-it); nuk numërohet si eksperiment i ri.

**Dijkstra me ndalim të hershëm.** 40 kërkesa për dataset; 10 përsëritje për variant. Vlera agregate e kostos është identike në secilin çift.

| Dataset | Pa ndalim mes./med. ms | Hershëm mes./med. ms | Nyje pa ndalim | Nyje hershëm | Reduktim nyjesh |
|---|---:|---:|---:|---:|---:|
| test5 | 0.206 / 0.157 | 0.130 / 0.108 | 200 | 141 | 29.50% |
| small | 1.007 / 0.829 | 0.482 / 0.465 | 4000 | 1972 | 50.70% |
| medium | 11.070 / 8.904 | 5.724 / 4.575 | 40000 | 19499 | 51.25% |
| large | 83.980 / 83.296 | 51.183 / 51.548 | 400000 | 207181 | 48.20% |

Ndalimi shmang eksplorime të panevojshme pa ndryshuar kufirin asimptotik të rastit më të keq. Barazia e kostos së agreguar është evidencë eksperimentale, jo provë formale e korrektësisë.

**Cache dhe invalidimi selektiv.** 40 kërkesa, 10 përsëritje për variant.

| Dataset | Nga zero mes./med. ms | Selektiv mes./med. ms | Kërkime nga zero / selektiv | Reduktim kërkimesh | Reduktim nyjesh |
|---|---:|---:|---:|---:|---:|
| test5 | 0.085 / 0.060 | 0.303 / 0.286 | 40 / 21 | 47.50% | 58.25% |
| small | 0.500 / 0.418 | 0.356 / 0.296 | 40 / 6 | 85.00% | 75.12% |
| medium | 4.385 / 3.675 | 0.701 / 0.682 | 40 / 4 | 90.00% | 88.94% |
| large | 45.023 / 44.295 | 3.598 / 3.598 | 40 / 2 | 95.00% | 92.13% |

Në Large përshpejtimi sipas mesatares është 12.51×. Në test5 cache-i është më i ngadalshëm, megjithëse kryen më pak kërkime: mirëmbajtja e strukturave ka kosto.

**Knapsack DP/Greedy.** 12 kombinime dataset/buxhet, 10 përsëritje për variant.

| Dataset | Buxheti | DP pikë | Greedy pikë | DP mes./med. ms | Greedy mes./med. ms | Humbje Greedy ndaj DP |
|---|---:|---:|---:|---:|---:|---:|
| test5 | 20 | 20.0 | 20.0 | 0.043 / 0.042 | 0.104 / 0.070 | 0.000% |
| test5 | 100 | 148.0 | 146.0 | 0.159 / 0.141 | 0.105 / 0.099 | 1.351% |
| test5 | 200 | 271.0 | 271.0 | 0.173 / 0.157 | 0.077 / 0.061 | 0.000% |
| small | 100 | 316.9 | 316.9 | 0.332 / 0.301 | 0.095 / 0.092 | 0.000% |
| small | 500 | 858.5 | 858.5 | 0.448 / 0.399 | 0.157 / 0.112 | 0.000% |
| small | 1000 | 1257.6 | 1250.8 | 0.519 / 0.418 | 0.158 / 0.118 | 0.541% |
| medium | 500 | 1432.4 | 1411.0 | 0.597 / 0.592 | 0.227 / 0.206 | 1.494% |
| medium | 2000 | 3155.7 | 3155.7 | 2.570 / 2.567 | 0.257 / 0.246 | 0.000% |
| medium | 5000 | 4911.3 | 4911.3 | 5.983 / 3.712 | 0.270 / 0.208 | 0.000% |
| large | 1000 | 3130.5 | 3129.7 | 7.513 / 2.126 | 0.488 / 0.389 | 0.026% |
| large | 5000 | 7222.3 | 7221.8 | 7.412 / 6.065 | 0.424 / 0.401 | 0.007% |
| large | 10000 | 10159.6 | 10153.6 | 13.044 / 12.407 | 0.358 / 0.296 | 0.059% |

DP është më i mirë në 6 skenarë dhe i barabartë në 6; Greedy është më i shpejtë sipas mesatares në 11/12. Humbja maksimale e vëzhguar e Greedy është 1.494% ndaj DP, jo garanci teorike. DP zgjidh modelin 0/1 në mënyrë ekzakte; Greedy është heuristikë. Disa kohë individuale të DP janë dukshëm më të larta se mediana.

**Resurset dhe misionet.** Matjet e përsëritura mbulojnë test5 dhe Small; Medium/Large kanë demonstrime integrimi, jo benchmark të përsëritur në këtë seri.

| Dataset | Eksperiment | Variant | Mes./med. ms | Sasia |
|---|---|---|---:|---:|
| test5 | resurse | baze | 1.496 / 0.706 | 575 |
| test5 | resurse | urgjence | 0.826 / 0.722 | 575 |
| test5 | misione | radhe | 2.520 / 0.550 | 560 |
| test5 | misione | prioritet | 0.583 / 0.564 | 560 |
| small | resurse | baze | 1.855 / 1.887 | 2998 |
| small | resurse | urgjence | 2.122 / 1.999 | 2998 |
| small | misione | radhe | 1.043 / 0.936 | 787 |
| small | misione | prioritet | 1.120 / 0.987 | 886 |

Në Small, PRIORITET cakton 886 kundrejt 787 njësive (+12.58%); në test5 sasia është e barabartë. Këto janë caktime, jo dorëzime faktike. Në Small statistikat e kërkimit tregojnë 11 vizita nga 3320 kandidatë potencialë për PRIORITET (99.67% shmangie) dhe 10 nga 3360 për RADHE (99.70%). Në test5 përkatësisht 17/63 (73.02%) dhe 18/63 (71.43%). Ky është reduktim vizitash ndaj kandidatëve potencialë, jo përqindje përshpejtimi ose reduktim i gjithë hapësirës së gjendjeve.

**Ri-planifikimi dinamik.** Benchmark historik Small, 80 kërkesa, 5 përsëritje, cache i ngrohtë; mbushja fillestare përjashtohet nga krahasimi.

| Skenari | Nga zero mes./med. ms | Selektiv mes./med. ms | Kërkime nga zero / selektiv | Nyje nga zero / selektiv |
|---|---:|---:|---:|---:|
| bllokim_perdorur | 3.515 / 3.340 | 1.557 / 1.045 | 80 / 11 | 3887 / 875 |
| bllokim_paprekur | 4.022 / 3.864 | 0.090 / 0.053 | 80 / 0 | 3754 / 0 |
| permiresim_global | 3.351 / 3.308 | 3.030 / 2.487 | 80 / 80 | 3758 / 3758 |

Bllokimi i rrugës së përdorur redukton kërkimet 86.25% dhe eksplorimet 77.49%; rruga e paprekur nuk kërkon Dijkstra të re. Përmirësimi global kërkon invalidim të plotë dhe nuk redukton kërkimet. Në demonstrimin sekuencial test5 (katër ngjarje), kërkimet ranë 40 → 14 (65%) dhe eksplorimet 134 → 50 (62.69%); koha selektive ishte 1.074 ms kundrejt 0.834 ms nga zero. Prishja e anijes nuk rillogarit resurset ose cache-in në këtë skenar. Hapja e rrugës në test5 rrit sasinë e planifikuar 575 → 735, por ul sasinë e caktuar 560 → 450; heuristikat nuk garantojnë përmirësim monoton të planit. Këto janë demonstrime individuale, jo shpërndarje statistikore.

**Integrimi statik dhe shkallëzueshmëria.** Një demonstrim për dataset, buxhet 100. Nuk barazohet me simulimin kronologjik.

| Dataset | Planetë | Rrugë | Regjistrime resursesh | Anije | Plane transferimi | Sasi planifikuar | Misione caktuar | Sasi caktuar | Score plani |
|---|---:|---:|---:|---:|---:|---:|---:|---:|---:|
| test5 | 5 | 8 | 10 | 7 | 7 | 575 | 5 | 560 | 69.0230 |
| small | 100 | 500 | 200 | 40 | 46 | 2998 | 19 | 1599 | 32.6526 |
| medium | 1000 | 10000 | 2000 | 200 | 497 | 42421 | 121 | 10648 | 24.4167 |
| large | 10000 | 100000 | 20000 | 500 | 4814 | 396722 | 315 | 25887 | 17.5621 |

Integrimi statik përfundon në Large; kjo nuk provon përfundimin e simulimit kronologjik Large brenda 30 s. Matja historike e simulimit të grupuar Medium është 20.059 s; Large kishte status TIMEOUT me kufi 30 s. Provat shtesë të 03.12.2026 konfirmojnë Large në 38.537 s dhe kërkimet e rrugëve Extreme në 4.581 s, por jo përfundimin e simulimit të integruar Extreme. Ulja e score-it ndërmjet dataseteve nuk izolon efektin e madhësisë: ndryshojnë edhe flotat, kërkesat dhe kufizimet. Nuk ka buxhet zyrtar të konfirmuar për konkurrimin final.

**Pasiguria dhe hibridi.** Ripërdoret evidenca historike e seksionit të pasigurisë (Monte Carlo për plan statik) dhe seksionit të vlerësimit të qasjes hibride (baseline/hybrid/adaptive në Linux). Në Small diagnostikues hibridi ruajti sasinë 3397 dhe mungesën 404, uli kërkimet 4403 → 36 dhe medianën 47.160 → 4.120 ms; në test5 koha u rrit. Këto matje i përkasin një konfigurimi të veçantë dhe nuk provojnë optimum global, konvergjencë iterative ose avantazh universal.

**Riprodhueshmëria.** Për shembull, nga rrënja e projektit në Windows CMD, pas `kompilo.bat`, mund të gjenerohen datasetet dhe të përsëriten matjet e një nënproblemi në një dosje pune të izoluar (CSV-të e benchmark-ut shtojnë rreshta; përdorni dosje të re për seri të reja):

```bat
python scripts\gjenero_dataset.py medium --seed 2026
python scripts\gjenero_dataset.py large --seed 2026
set "BAZA=%CD%"
mkdir rezultate\riprodhim86
pushd rezultate\riprodhim86
java -Xmx2048m -cp "%BAZA%\out" Main eksperimente rruge "%BAZA%\data\large" 40 3 10 2026
java -Xmx2048m -cp "%BAZA%\out" Main eksperimente cache "%BAZA%\data\large" 40 3 10 2026
java -Xmx2048m -cp "%BAZA%\out" Main eksperimente knapsack "%BAZA%\data\large" 10000 3 10 2026
java -Xmx2048m -cp "%BAZA%\out" Main eksperimente integrim "%BAZA%\data\small" 1 3 10 2026
popd
```

Kohët e riprodhuara varen nga pajisja dhe konfigurimi i mjedisit të ekzekutimit. Përmbledhja e publikuar nuk zëvendëson matjet e papërpunuara për auditim të çdo përsëritjeje. Matjet e izoluara shtesë nuk janë përfshirë në këtë konsolidim.

### Verifikimi përfundimtar i shkallëzueshmërisë (03.12.2026)

Katër prova individuale shtesë u kryen në Windows me dataset-e të gjeneruara me `seed=2026`, kufi Java heap 2048 MiB dhe kufij kohorë eksperimentalë prej 120 ose 600 sekondash. Kufijtë u përcaktuan për të karakterizuar performancën dhe nuk përfaqësojnë buxhetin zyrtar të konkurrimit. Simulimi i integruar përdori horizont 24 orë, buxhet infrastrukture 100 dhe grupim të mbërritjeve në intervale njëorëshe; varianti `rruge` përdori 40 kërkime. Matjet janë të ndara nga 525 regjistrimet e konsoliduara më parë dhe nuk janë mediana.

| Dataset | Varianti | Kufiri (s) | Statusi | Koha totale (s) | Pas leximit të grafit (s) | Heap pik (MiB) | Kërkime Dijkstra | Vizita nyjesh |
|---|---|---:|---|---:|---:|---:|---:|---:|
| Large | Integruar me grupim | 120 | OK | 38.537 | 37.511 | 1104.50 | 97 042 | 25 341 805 |
| Extreme | Rrugë | 120 | OK | 4.581 | 1.503 | 481.61 | 40 | 1 844 282 |
| Extreme | Integruar me grupim | 120 | TIMEOUT | 120.252 | N/A | N/A | N/A | N/A |
| Extreme | Integruar me grupim | 600 | TIMEOUT | 600.295 | N/A | N/A | N/A | N/A |

Në Large (10 000 planetë, 100 000 rrugë, 20 000 regjistrime resursesh dhe 500 anije), simulimi përfundoi me 312 misione të përfunduara, 0 misione të dështuara të raportuara, 25 124 njësi të dorëzuara, 25 ri-planifikime dhe `CivilizationScoreFaktik = 53.080764`. Këto janë rezultate të modelit të simuluar, jo dëshmi se të gjitha 5 000 kërkesat sintetike janë përpunuar ose përmbushur.

Në Extreme (100 000 planetë, 1 000 000 rrugë, 200 000 regjistrime resursesh dhe 800 anije), 40 kërkime Dijkstra përfunduan në 4.581 s gjithsej, përfshirë nisjen e procesit dhe leximin e të dhënave. Koha pas leximit të grafit ishte 1.503 s, rreth 37.57 ms për kërkim mesatarisht, përfshirë overhead-in e matjes. Numëruesit e nyjeve matin vizita gjatë kërkimeve, jo nyje unike.

Simulimi i integruar Extreme nuk përfundoi as me kufirin 600 s. Kohët e timeout-it janë kohë deri në ndërprerje, jo kohë përfundimi; metrikat e paobservuara mbeten `N/A`, ndaj nuk mund të konkludohet tejkalim i memories ose cilësi e rezultatit. Numri i lartë i kërkimeve Dijkstra në Large sugjeron një burim të mundshëm të kostos, por nuk identifikon shkakun dominues të timeout-it pa profilizim të dedikuar. Heap-i i kampionuar nuk përfaqëson peak RSS.

Komandat e riprodhimit (Windows CMD, pas kompilimit dhe gjenerimit të dataset-eve):

```bat
java -cp out Main matje-shkallezueshmeri integruar_grupuar data\large 120 2048 24 100 40 2026 rezultate\verifikim_final\large_integruar.csv
java -cp out Main matje-shkallezueshmeri rruge data\extreme 120 2048 24 100 40 2026 rezultate\verifikim_final\extreme_rruge.csv
java -cp out Main matje-shkallezueshmeri integruar_grupuar data\extreme 120 2048 24 100 40 2026 rezultate\verifikim_final\extreme_integruar.csv
java -cp out Main matje-shkallezueshmeri integruar_grupuar data\extreme 600 2048 24 100 40 2026 rezultate\verifikim_final\extreme_integruar_600s.csv
```

Evidenca e publikuar: [Large — integruar](docs/rezultate/large_integruar.csv), [Extreme — rrugë](docs/rezultate/extreme_rruge.csv), [Extreme — integruar, 120 s](docs/rezultate/extreme_integruar.csv), [Extreme — integruar, 600 s](docs/rezultate/extreme_integruar_600s.csv).

### Vlerësimi i qasjes hibride

Qasja hibride ekzistuese kombinon parashikimin e mungesave, ndërtimin
Greedy, kërkimin e kthyer me heap të indeksuar, kufizimin e kërkimit sipas
kostos/afatit, ripërdorimin e pemëve dhe validimin e kufizimeve fizike.
Kontrolluesi kronologjik shton ri-planifikimin dhe invalidimin selektiv.
Nuk është një metaheuristikë iterative që përmirëson një zgjidhje globale.

Komanda `hibrid` izolon planifikimin e resurseve, me tre variante:

- `baseline`: e njëjta renditje urgjente, furnizues aktivë të të njëjtit lloj,
  kërkim Dijkstra përpara për secilin kandidat (me ndalim në destinacion),
  pa pruning ndërmjet furnizuesve dhe pa ripërdorim të pemëve. Kur rruga
  sipas kostos humb afatin, ndërtohet një pemë e plotë e kthyer sipas kohës
  për atë kandidat, pa cache. Indeksi i përbashkët i skajeve dhe rezervimet
  mbeten të njëjta. Nuk është një implementim qëllimisht i ngadalësuar i heap-it.
- `hybrid`: Greedy me urgjencë, Reverse Dijkstra, pruning dhe cache ekzistues.
- `adaptive`: zgjedh renditjen bazë/urgjente me politikën MetaOptimizues,
  pastaj përdor planifikuesin e optimizuar. Vetëm politika e resurseve
  krahasohet nga kjo komandë; për gjithë civilizimin përdoret `simulim --auto`.

```cmd
java -Xmx2048m -cp out Main hibrid data/test5 baseline 7 2 1 3 rezultate/hibrid_test5_b.csv
java -Xmx2048m -cp out Main hibrid data/test5 hybrid 7 2 1 3 rezultate/hibrid_test5_h.csv
java -Xmx2048m -cp out Main hibrid data/test5 adaptive 7 2 1 3 rezultate/hibrid_test5_a.csv
python scripts/gjenero_dataset.py small --seed 8532027 --dalja rezultate/galaktika854
```

Pas gjenerimit përdoren të njëjtat tre komanda me dosjen e re dhe emra
CSV të ndryshëm. Argumentet janë dosja, varianti, horizonti në ditë,
rezerva në ditë, ngrohja, përsëritjet e matura dhe CSV i ri. Një JVM për
variant; leximi CSV nuk përfshihet në kohën e planifikimit. Indekset e
Graf-it mund të mbeten të ngrohura ndërmjet provave. Heap-i i kampionuar
përfshin gjendjen e JVM-së, jo vetëm alokimet e algoritmit; nuk është RSS.
Numri i kufizuar i përsëritjeve dhe proceset e përdorura kufizojnë përgjithësimin statistikor.

`kostoFurnizimPonderuar` është shuma e sasisë shumëzuar me koston e
ponderuar të profilit FURNIZIM të skajeve të planifikuara; nuk është kosto
monetare. Numëruesit `nyjeEksploruara` përfshijnë vizitat Dijkstra, jo
traversimet e certifikatave të lidhshmërisë. `transferime` numëron hapat e
pranuar të ndërtimit (jo iteracionet e një metaheuristike); konvergjenca
iterative nuk aplikohet. Cilësia matet me sasi të planifikuara, mungesa të
pambuluara dhe kosto të ponderuar. Nuk paraqiten si dorëzime faktike.
Të dy algoritmet ndajnë kontrollin e stokut, kapacitetit, afatit dhe
magazinës; nuk garantohet barazi e rrugëve në çdo graf (tie-break,
rrumbullakime dhe heuristika). Varianti hibrid ruan sjelljen historike.

**Provë diagnostikuese në Linux**, Java 21, një ngrohje + tri përsëritje,
heap 2048 MiB. Dataset i ri Small: seed 8532027, 100 planetë, 500 rrugë,
50 kërkesa të jashtme (nuk përdoren në krahasimin vetëm të resurseve).

| Dataset | Variant | Sasi në plan | Mungesë | Kërkime | Nyje | Kandidatë | Medianë ms | Medianë heap MiB |
|---|---|---:|---:|---:|---:|---:|---:|---:|
| test5 | baseline | 575 | 265 | 27 | 97 | 23 | 0.748 | 4.049 |
| test5 | hybrid | 575 | 265 | 5 | 20 | 13 | 0.996 | 4.049 |
| test5 | adaptive | 575 | 265 | 5 | 20 | 13 | 1.215 | 4.049 |
| Small i ri | baseline | 3397 | 404 | 4403 | 241161 | 3794 | 47.160 | 36.752 |
| Small i ri | hybrid | 3397 | 404 | 36 | 115 | 52 | 4.120 | 6.049 |
| Small i ri | adaptive | 3397 | 404 | 36 | 115 | 52 | 3.739 | 6.049 |

Kostoja e ponderuar ishte e njëjtë për të tre variantet në secilin dataset:
291.078 dhe 3248.41554. Në test5 koha e hibridit nuk u përmirësua; në
Small diagnostikues kërkimet dhe koha ranë ndjeshëm. Këto janë prova
paraprake, jo rezultate përfundimtare të shkallëzueshmërisë.

Për testimin dinamik të dataset-it të ri shto `ngjarjet.csv` me:

```csv
ora,tipi,parametra
2,BLLOKO_RRUGE,1
4,HAP_RRUGE,1
6,NDRYSHO_PRODHIM,1:USHQIM:5
8,MISION_URGJENT,99999:1:2:USHQIM:1:24:10:8
```

```cmd
java -Xmx2048m -cp out Main simulim rezultate/galaktika854 168 100 pasiguri 2026 4 ripozicionim --civilizim 0.1 --auto 64 --csv rezultate/hibrid_skenar.csv
```

Prova Linux përpunoi 4 ngjarje, dha 217 misione të përfunduara,
35 të dështuara, 10945 njësi të dorëzuara, 133 mungesa reale dhe
CivilizationScore të zgjeruar 64.424529. U regjistruan invalidimi selektiv,
ai global dhe të tre profilet e rrugës. Ky është një skenar i krijuar për
verifikim, jo dataset i fshehtë i vlerësimit.

### Statistikat e kërkimit

`Main eksperimente knapsack` dhe `Main eksperimente integrim` shkruajne edhe
`rezultate/statistika_kerkimi.csv` per perseritjet e matura, jo ngrohjen.
Skema e CSV-ve te krahasimeve algoritmike dhe shkallezueshmerise mbetet e pandryshuar. Matjet e integruara te shkallezueshmerise plotesojne kolonat ekzistuese te kerkimeve Dijkstra dhe nyjeve. DP numeron perditesimet e qelizave
(te gjitha rreshtat pervec rreshtit baze), qelizat e alokuara dhe payload-in
`8 * qelizaDP` ne byte; kjo nuk eshte heap-i real ose overhead-i i JVM-se.
Greedy ka zero qeliza DP. Kolonat jo te aplikueshme jane boshe.
Per anijet, potenciali eshte madhesia e flotes per cdo kalim te ekzekutuar
(lokal, ndarje, ripozicionim); vizitat numerojne iterimet faktike, jo ID unike.
Pranuar do te thote se kandidati kaloi filtrat e kalimit (ne ndarje filtri
paraprak, jo rezervimi final i magazines); refuzuar = vizita - pranuar.
Shmangur = potencial - vizita; reduktimi = 100 * shmangur / potencial.
Ne `Main simulim` statistikat e anijeve akumulohen per cdo planifikim real
te kontrolluesit, perfshire inicializimin, sinkronizimet, ngjarjet dhe
ripozicionimin; leximi i nje plani te ruajtur nuk numeron pune te re.
Statistikat DP i perkasin perzgjedhjes fillestare te infrastruktures.
CSV i simulimit perfshin 10 kolona statistikore te kerkimit (38 standard / 49 me civilizim) dhe dy kolona demografike shtese (51 me civilizim);
kolonat e meparshme mbeten ne te njejtin rend. Keto numerime nuk pretendojne
te mbulojne te gjitha gjendjet e mundshme te optimizimit. Statistikat e
Dijkstra per resurset ruajne metodologjine ekzistuese.
`MatjeMemorieLarge` mbetet klase e ekzekutueshme brenda `MatjeShkallezueshmerie.java`;
ndarja e proceseve dhe intervalet e kampionimit 5/10 ms ruhen.


### Metrikat e simulimit dhe përkufizimet e tyre

Komandat e mëposhtme ruajnë rezultatet në CSV të reja (eksporti nuk mbishkruan një skedar ekzistues):

```bat
if not exist rezultate mkdir rezultate
java -cp out Main simulim data/test5 24 100 --csv rezultate/faza852_determinist.csv
java -cp out Main simulim data/test5 168 100 pasiguri 2026 4 ripozicionim --civilizim 0.1 --csv rezultate/faza852_zgjeruar.csv
```

CSV ruan prefiksin e vjetër të kolonave dhe shton 32 kolona në fund: 70 gjithsej në modalitetin standard, 83 me model civilizimi. `mbijetesaModel` është bosh kur modeli demografik nuk aktivizohet; `civilizationScoreRaportuar` zgjedh score-in faktik bazë ose të zgjeruar sipas modalitetit. Kolonat historike të score-it nuk ndryshojnë formulë.

| Nr. | Statistika e kërkuar | Fusha në CSV / përkufizimi |
|---:|---|---|
| 1 | Total CivilizationScore | `civilizationScoreRaportuar`; `civilizationScore` dhe, kur aktivizohet, `civilizationScoreZgjeruar` ruhen veçmas |
| 2 | Population survival rate | `mbijetesaModel`, vetëm me `--civilizim`; model hipotetik, jo normë empirike |
| 3 | Resources successfully delivered | `dorezuar`, vetëm dorëzime të kryera |
| 4 | Resource shortages | `mungesaReale`, deficit i pambuluar në mbylljet ditore |
| 5 | Resource waste | `mbetjeTotal = mbetje + humbur`; mbetje nga magazinimi dhe humbje të ngarkesës dallohen |
| 6 | Completed missions | `misionePerfunduara`, misione të ngarkuara me dorëzim të kryer |
| 7 | Failed missions | `misioneDeshtuara`; dështimet e udhëtimeve bosh raportohen veçmas në `deshtimBosh` |
| 8 | Total distance traveled | `distanceTotalVleresuar = distanceBoshVleresuar + distanceNgarkuarVleresuar`; distancat e konfirmuara nga mbërritjet ruhen në kolonat `distanceBoshPerf` dhe `distanceNgarkuarPerf` |
| 9 | Total fuel consumed | `karburant`, shpenzimi i rezervuar në nisjet fizike sipas modelit |
| 10 | Total transportation cost | `kosto`, kosto operative e ngarkuar në nisje, përfshirë vonesën e caktuar |
| 11 | Total risk | `riskTotalParashikuar`, `riskMesatarParashikuar`, `rrezikSkajeshNisur` dhe `deshtimeFaktikePct`, me kuptime të ndryshme (shih më poshtë) |
| 12 | Graph nodes explored | `nyjeDijkstraTotal = nyjeDijkstraResurse + nyjeDijkstraJashtme + nyjeDijkstraBosh` |
| 13 | Candidate solutions evaluated | `kandidateTotal = kandidateResurse + anijeVizita`, numër vlerësimesh të dy fazave, jo zgjidhje globale unike |
| 14 | States explored | `gjendjeDP` për përditësimet e gjendjeve të Knapsack DP; nyjet e grafit raportohen veçmas |
| 15 | Search-space reduction | `reduktimKandidatePct` dhe `reduktimAnijePct`, secila me bazën përkatëse, jo një përqindje globale e sajuar |
| 16 | Dynamic events handled | `ngjarjeTePerpunuara` |
| 17 | Average re-planning time | `riplanifikimMesatarGjithsejNs` (për operacion), plus `riplanifikimMesatarNs` me përkufizimin e vjetër |
| 18 | Total execution time | `koheTotaleNs`, nga hyrja në komandën e simulimit deri te përfundimi i matjes, pa nisjen e JVM-së dhe eksportin CSV; `koheNs` vetëm ekzekutimi i simulimit |
| 19 | Peak memory consumption | `heapPikMiB`, maksimumi i kampionuar i heap-it me interval nominal 10 ms; jo maksimumi i saktë i RSS-it |

**Distanca dhe risku.** Në nisjen fizike ruhen distanca e rrugës, koha e nisjes dhe ora e planifikuar e mbërritjes pas vonesës së caktuar. Me distancë `D`, nisje `s` dhe fund `f`, distanca e vlerësuar në orën `t` është `D * clamp((t-s)/(f-s), 0, 1)`. Një udhëtim aktiv në horizont ose i ndërprerë nga një ngjarje numëron vetëm fraksionin përkatës. Një dështim probabilistik që konstatohet në orën e planifikuar të mbërritjes numëron `D` në vlerësim, por jo në distancën e konfirmuar. Nuk simulohet pozicioni i saktë brenda skajit dhe nuk pretendohet distancë fizike e matur. Ndryshimet e mëvonshme të rrugës nuk rishkruajnë distancën e ruajtur në nisje. Çdo udhëtim (bosh ose me ngarkesë) regjistrohet një herë; matja nuk ndryshon stokun, konsumin e karburantit ose vendimet e planifikimit.

`riskTotalParashikuar = sum(1 - besueshmeria)` mbi nisjet fizike, duke përdorur të njëjtën besueshmëri si modeli ekzistues i pasigurisë (rruga për udhëtim bosh; rruga dhe anija për udhëtim me ngarkesë). Është shuma e ekspozimit ndaj probabilitetit të dështimit / numri i pritur i dështimeve sipas këtij modeli, jo probabiliteti i dështimit të të gjithë sistemit. Mund të kalojë 1. `riskMesatarParashikuar` pjesëton me numrin e nisjeve (0 nëse nuk ka nisje). `rrezikSkajeshNisur` është shuma e niveleve `rreziku` të skajeve në rrugët e nisura, pa u interpretuar si probabilitet. `deshtimeFaktikePct` është 100 herë raporti i misioneve të dështuara ndaj misioneve terminale (të përfunduara + të dështuara); udhëtimet bosh të dështuara raportohen veçmas. Rreziku i parashikuar nuk ndryshon formulën e CivilizationScore dhe nuk barazohet me dështimet faktike.

**Statistikat algoritmike.** Numëruesit e resurseve tani regjistrohen në kontrolluesin `RiplanifikimSelektiv` sa herë ndërtohet një plan i ri, duke përfshirë inicializimin, sinkronizimet, ngjarjet dhe ndërtimet. Një plan i ruajtur nuk rinumërohet. `kerkimeDijkstraResurse` ruan kuptimin e mëparshëm: pemë të reja të kërkimit të kthyer dhe kërkime direkte korrigjuese; vazhdimi i një peme nuk është kërkim i ri. `riperdorimePemeResurse` numëron gjetjet e pemës së kostos në cache, jo domosdoshmërisht kërkime pa punë: vazhdimi mund të eksplorojë nyje të reja. `cacheHitJashtme` dhe `cacheHitBosh` numërojnë gjetjet e rezultateve të rrugëve në cache, përfshirë rezultatet pa rrugë. Hit-et nuk shtojnë ekzekutime Dijkstra apo nyje të eksploruara. Nyjet janë vizita të përfunduara në kërkimet Dijkstra, jo ID unike ose të gjitha vizitat e strukturave ndihmëse të grafit. Kërkimi i furnizuesve dhe vizitat e anijeve kanë emërues të ndryshëm, ndaj reduktimet nuk bashkohen në një përqindje artificiale.

**Koha dhe memoria.** `riplanifikimNs` mat rindërtimin e planit kronologjik (përfshirë sinkronizimin e tij). `kohePerditesimeshShteseNs` mat veçmas sinkronizimin dhe përpunimin për çdo ngjarje dhe grup ndërtimesh që përfundon. `koheRiplanifikimiGjithsejNs` është shuma e tyre; `operacioneRiplanifikimi` është numri i rindërtimeve kronologjike plus numri i përditësimeve shtesë. Mesatarja e konsoliduar pjesëton kohën me këtë numër. Nuk përfshin inicializimin e kontrolluesit, i cili përfshihet në kohën e simulimit. Për matje të izoluara përdoret `Main matje-shkallezueshmeri`; në variantet `integruar` dhe `integruar_grupuar` kolonat ekzistuese `kerkimeDijkstra` dhe `nyjeEksploruara` tani përfshijnë të tre burimet. Buxheti, timeout-i dhe skema e CSV-së nuk ndryshojnë. Rezultatet e dështimeve/timeout nuk mbushen me metrika të paobservuara. Peak heap i kampionuar mund të humbë kulme ndërmjet kampioneve dhe nuk përfshin memorien native.

Kontrollet automatike mbulojnë distancën e pjesshme dhe dështimet, riskun, ripërdorimin e pemëve, kërkimet e jashtme, ripozicionimin, numërimin kumulativ, raportimin e matjeve të izoluara dhe CSV-në në të dy modalitetet. Matjet historike të fazave të mëparshme përdorin përkufizimet e vjetra të numëruesve dhe nuk duhen krahasuar drejtpërdrejt me numëruesit e konsoliduar pa rimatje.

## 8. Testet automatike

Skripti `testo_gjithcka.bat` kompilon të gjitha klasat dhe ekzekuton testet Java dhe Python. Në kopjen e pastër lokale të repository-t, kompilimi dhe **854/854 kontrolle** kaluan në Windows (Java/Javac 25.0.2, Python 3.14.3). Verifikimi u krye pa datasetet Medium/Large dhe pa rezultatet eksperimentale lokale.

| Testet | Numri |
|---|---:|
| `TestGraf` | 20 |
| `TestRruge` | 18 |
| `TestInfrastrukture` | 51 |
| `TestResurse` | 72 |
| `TestMisione` | 68 |
| `TestRiplanifikim` | 76 |
| `TestEksperimente` | 35 |
| `TestIntegrimFinal` | 59 |
| `TestCivilizationScore` | 86 |
| `TestMisioneJashtme` | 36 |
| `TestNgjarjeKohore` | 40 |
| `TestSimulimEkzekutimi` | 150 |
| `TestPasiguriMisioneve` | 69 |
| `TestPergatitjeDemonstrimi` | 5 |
| `TestVendndodhje` | 23 |
| `TestMetaOptimizues` | 18 |
| `scripts/testo_gjenerim.py` | 7 |
| `scripts/testo_raport_perfundimtar.py` | 16 |
| `scripts/testo_profilizim.py` | 5 |
| **Gjithsej** | **854** |

Testet mbulojnë validimin e hyrjeve, ruajtjen e resurseve, kufizimet fizike të misioneve, korrektësinë e ri-planifikimit, `CivilizationScoreFaktik`, grupimin heuristik dhe statistikat e provave Monte Carlo. Raporti final ka gjithashtu kontrolle për rezultate jokonsistente dhe `seed` të dyfishuara. Kalimi i testeve vërteton skenarët e testuar, **jo** përfundimin e simulimit Large/Extreme brenda një buxheti të caktuar.

## 9. Struktura e projektit

```text
ChronosNexus/
├── README.md
├── kompilo.bat
├── testo_gjithcka.bat
├── eksperimente.bat
├── src/
│   ├── Main.java                         # pika hyrëse e integruar
│   ├── Demonstrime.java                 # graf, planifikim, ngjarje
│   ├── DemonstrimeSimulimi.java          # Main ekzekutim, Main pasiguri, Main simulim
│   ├── DemonstrimeEksperimentesh.java    # Main eksperimente
│   ├── PergatitjeDemonstrimi.java
│   ├── MatjeShkallezueshmerie.java   # JVM e izoluar, timeout, heap, CSV dhe MatjeMemorieLarge
│   ├── MatjePasigurie.java           # Monte Carlo i planit statik dhe dy CSV
│   ├── model/                             # entitete dhe record të të dhënave
│   ├── graf/                              # Graf, Dijkstra, LexuesCSV.lexoGraf, Dijkstra.RezultatRruge
│   └── algoritme/                         # planifikim, ndertime, optimizim, simulim, vlerësim
├── tests/                                # teste të emërtuara sipas funksionalitetit
├── data/
│   ├── test5/
│   ├── shembuj/
│   └── small/                             # dataset-e të tjera gjenerohen sipas nevojës
├── scripts/                              # gjenerim, raporte CSV, testim dhe grafikë
├── dashboard/                            # ndërfaqe lokale opsionale
│   ├── index.html                         # vizualizime dhe analiza CSV
│   ├── server.py                          # ekzekutimi Java dhe serveri lokal
│   ├── cntrace.py                         # gjurmimi diagnostikues
│   └── hap_dashboard.bat                  # nisja në Windows
├── docs/
│   ├── grafike/
│   └── rezultate/
└── rezultate/                             # skedarë të gjeneruar; mund të injorohen nga Git
```

Demonstrimet janë komponentë të brendshëm të `Demonstrime.java` dhe `DemonstrimeSimulimi.java`; ekzekutohen përmes nënkomandave të `Main`. Eksperimentet përdorin `Main eksperimente`; klasat e matjeve ruajnë hyrjet ekzistuese për proceset dhe skriptet ndihmëse. Algoritmet janë organizuar në komponentë të pavarur dhe të testueshëm; `Main.java` koordinon ekzekutimin e tyre.

## 10. Supozimet dhe kufizimet
- Grafi është i drejtuar. Rrugët e bllokuara ruhen në të dhëna, por nuk përdoren nga Dijkstra.

- Distanca matet në njësi galaktike, koha në orë, karburanti në njësi të përcaktuara nga dataset-i.

- Rreziku dhe besueshmëria janë në `[0,1]`. Produkti i besueshmërive supozon pavarësi të dështimeve.

- Algoritmi Dijkstra optimizon koston e rrugës pa kufizime të stokut ose të anijes. Në shpërndarjen e resurseve kontrollohen stoku, kapacitetet dhe koha e mbërritjes së planeve paraprake; në planifikimin e misioneve kontrollohen kapaciteti, karburanti, pozicioni, disponueshmëria dhe afati i anijes. **Rruga më e lirë nuk është domosdoshmërisht dërgesë e realizueshme.**

- Modeli fillestar i resurseve përdor `USHQIM` dhe `ENERGJI`; algoritmi i shpërndarjes së resurseve trajton të dyja llojet dhe i rezervon kapacitetet e përbashkëta të rrugëve pa dyfishim.

- Parashikimi i shpërndarjes së resurseve supozon prodhim/konsum ditorë konstantë ndërmjet ngjarjeve dhe nuk përdor prodhimin e ardhshëm si stok fizik sot. Planet e shpërndarjes së resurseve supozojnë nisje në `t=0`; Planifikimi i misioneve llogarit nisjet dhe mbërritjet e anijeve, pa ndryshuar stokun fizik ose rezervimet e shpërndarjes së resurseve.

- `LexuesCSV.lexoGraf` lexon CSV të thjeshta; nuk mbështet ende fusha me presje të futura brenda thonjëzave.

- Kërkesat e jashtme kërkojnë stok ekzistues dhe rezervohen në mënyrë konservative; rezervimet në një kalim mbeten konservative pas shtyrjes; prioriteti eksplicit nga CSV ndikon te konkurrimi mes kërkesave të jashtme, por nuk anulon transferimet e resurseve të rezervuara më parë. Misionet urgjente të shtuara përmes API-së rishqyrtojnë flotën e përbashkët, pa rivlerësuar shpërndarjen e resurseve.

- Ekzistojnë dy metrika të ndryshme: `CivilizationScore` i **planit** dhe `CivilizationScoreFaktik` nga **rezultatet e simuluara**. Vlerësimi faktik përfshin misionet e kryera, ndërtesat e përfunduara dhe deficitet e regjistruara, por **mbulimi i popullsisë është vetëm proxy i deficitit neto**, jo normë reale e mbijetesës; shkenca dhe zgjerimi territorial nuk maten. Peshat dhe referencat e penaliteteve janë supozime të deklaruara; score-et nuk krahasohen numerikisht drejtpërdrejt.

- Versioni aktual ka caktim paraprak, ri-planifikim, ndarje të transferimeve të resurseve, variant me ripozicionim dhe simulim statik/kronologjik determinist ose probabilistik. `Main simulim` përfshin ngjarjet e vendndodhjeve dhe, opsionalisht, modelin demografik hipotetik. Cache-i kursen disa kërkime rrugësh; planet me kufizime të përbashkëta mund të rillogariten më gjerë. Heuristikat nuk garantojnë optimum global.

### Kufijtë e modelit dhe të verifikimit

- **Infrastruktura:** përfundimi i ndërtimit dhe efekti mbi normën e prodhimit janë lidhur me simulimin kronologjik; efektet e tjera (popullsi, teknologji, mbrojtje) nuk modelohen plotësisht.
- **Koha dhe ngjarjet:** ngjarjet, ndërtimet dhe udhëtimet ndërthuren në mënyrën kronologjike deterministe; stoku i prodhimit/konsumit mbyllet çdo 24 orë, jo në çdo çast. Pasiguria probabilistike e integruar mbështetet; nuk optimizohet ndaj një shpërndarjeje të plotë të vonesave.
- **Vendndodhjet:** kolonitë dhe stacionet lexohen dhe mund të shtohen me ngjarje; konsumi shkallëzohet me popullsinë vetëm në variantin `--civilizim`, sipas supozimeve të modelit.
- **Shkallëzueshmëria:** simulimi i integruar 24-orësh me grupim njëorësh përfundoi në Medium (20.059 s, 24.11.2026) dhe Large (38.537 s, 03.12.2026, kufi 120 s). Në Extreme, 40 kërkime rrugësh përfunduan në 4.581 s, ndërsa simulimi i integruar tejkaloi 120 dhe 600 s. Buxheti zyrtar nuk dihet; përpunimi i plotë i kërkesave sintetike nuk është demonstruar. Kërkimet e përsëritura janë kandidat për profilizim; grupimi është heuristik, jo garanci cilësie.
- **Vlerësimi:** `CivilizationScoreFaktik` tani përdor mungesat, mbetjet, dështimet, dorëzimet dhe investimet e përfunduara. Mbeten pa u matur drejtpërdrejt mbijetesa e popullsisë, progresi shkencor, zgjerimi territorial dhe efektet afatgjata ekonomike; për këto kërkohen të dhëna/mekanizma shtesë, jo tregues artificialë.

### Mbulimi i specifikimit

Tabela përmbledh mekanizmat e implementuar, evidencën e verifikimit dhe kufijtë e modelit.

| Nr. | Kërkesa funksionale ose analitike | Mbulimi | Evidenca dhe kufizimi |
|---:|---|:---:|---|
| 1 | Graf dinamik i peshuar | Zbatuar | Graf, indeksi i Dijkstra, ngjarjet dhe TestGraf/TestRiplanifikim |
| 2 | Modelet e galaktikës | Zbatuar | Planet me lloj, wormhole, Anije, ResursPlanet, Mision, NgjarjeKohore; aftësitë përmes ngarkesave/kufizimeve, jo një fushë arbitrare për çdo aftësi |
| 3 | Planifikim efikas i rrugëve | Zbatuar | Dijkstra me heap të indeksuar, ndalim, Reverse Dijkstra, teste dhe prova diagnostikuese |
| 4 | Objektiva të shumëfishta | Zbatuar | KostoRruges: distancë, karburant, kohë, risk, besueshmëri; optimizim me peshë, jo frontier Pareto |
| 5 | Shpërndarje e kufizuar | Zbatuar | ShperndarjeGreedy me rezervime; heuristikë, jo optimum global |
| 6 | Planifikim i anijeve/misioneve | Zbatuar | PlanifikimMisioneve, ndarje, afate, ripozicionim dhe TestMisione |
| 7 | Infrastrukturë me buxhet | Zbatuar | Knapsack DP/Greedy; efekt fizik kryesisht në prodhim, jo model i plotë ekonomik |
| 8 | Ndryshime dinamike | Zbatuar | NgjarjeGalaktike/NgjarjeKohore, simulator dhe skenari me katër ngjarje |
| 9 | Detektimi i pavlefshmërisë | Zbatuar | CacheRrugesh, kontroll i rezervimeve dhe ngjarjeve |
| 10 | Ri-planifikim selektiv | Zbatuar | Indeks varësish për rrugët; planet me kufizime të përbashkëta mund të rillogariten; cache i misioneve të jashtme pastrohet kur ndryshojnë rrugët |
| 11 | Parashikim proaktiv | Zbatuar | ParashikimResursesh dhe validimi i mbërritjes para afatit |
| 12 | Pasiguria | Zbatuar me kufizime | Risk/besueshmëri në zgjedhje dhe vonesë/dështim në simulim; 69 kontrolle dhe prova Monte Carlo; jo optimizim ndaj shpërndarjes së plotë të vonesave |
| 13 | Tri teknika algoritmike | Zbatuar | Dijkstra, DP, Greedy; zbatim i brendshëm |
| 14 | Algoritëm i modifikuar | Zbatuar | Reverse Dijkstra me pruning/cache dhe ri-planifikim me indeks; argumentimi në seksionin 4 |
| 15 | Kompleksitet kohor/hapësinor | Zbatuar | Seksioni 5: kufij teorikë, hapësirë, supozime dhe varësi nga hyrja; matjet praktike në seksionin 7 |
| 16 | Eksperimente me madhësi në rritje | Zbatuar me kufizime | Seksioni 7: matje test5/Small/Medium/Large/Extreme; Large grupuar OK, Extreme rrugë OK, Extreme integruar TIMEOUT në 120 dhe 600 s; ngarkesa e plotë e kërkesave sintetike nuk është verifikuar |
| 17 | Reduktim i hapësirës së kërkimit | Zbatuar | Pruning, ndalim, indekse, cache; krahasimi baseline/hybrid |
| 18 | Buxhet kompjuterik i paracaktuar | I pakonfirmuar | Buxheti zyrtar nuk dihet; Large grupuar dhe Extreme rrugë respektojnë kufirin eksperimental 120 s dhe 2048 MiB heap; Extreme integruar tejkalon 120 dhe 600 s; heap i kampionuar nuk është RSS |

- 19 statistikat: tabela e statistikave të simulimit është hartë e fushave; mbijetesa është model
  opsional, distanca e udhëtimeve të ndërprera është vlerësim, risku dhe
  reduktimi kanë përkufizime të deklaruara. Nuk pretendohet metrikë globale
  ekzakte ose konsum peak RSS. Cilësia dhe kostoja kompjuterike mbahen veç.
- Hyrjet: shtatë kategoritë lexohen nga CSV-të dhe madhësitë nxirren nga
  të dhënat; ngjarjet/kërkesat janë opsionale në simulim. Daljet: planet,
  caktimet, rrugët, investimet dhe parashikimet jepen nga demonstrimet e
  integruara; simulimi jep rezultatet faktike/statistikat dhe CSV. Nuk ka
  një format unik të eksportit për të dhjetë kategoritë e daljes.
- CivilizationScore: peshat e deklaruara, kosto/risk/deficit/realizim;
  shkenca dhe zhvillimi strategjik janë proxy, jo zbulime/kolonizim;
  ekonomia nuk simulohet plotësisht. Kostoja kompjuterike raportohet veçmas
  (koeficientët zyrtarë të konkurrimit mungojnë).
- Advanced 1: politika adaptive ekziston; pragjet mbeten heuristike dhe nuk janë kalibruar në mënyrë exhaustive. Advanced 2: kombinimi i teknikave dhe referenca e matshme ekzistojnë; evidenca historike krahason cilësinë, kohën, heap-in e kampionuar dhe numëruesit e kërkimit. Nuk matet konvergjencë iterative, sepse hibridi është konstruktiv; nuk pretendohet ulje e provuar e peak RSS.

## 11. Përfundimet

Zgjidhja e propozuar e dekompozon optimizimin e civilizimit ndëryjor në nënprobleme me karakteristika të ndryshme llogaritëse. Dijkstra siguron rrugën optimale për profilin skalar me pesha jonegative, ndërsa programimi dinamik zgjidh në mënyrë ekzakte modelin Knapsack 0/1. Për shpërndarjen e resurseve dhe caktimin e misioneve, strategjitë Greedy ofrojnë një kompromis ndërmjet cilësisë së planit dhe kostos së kërkimit, duke respektuar kufizimet fizike të modelit.

Kontributi algoritmik i projektit qëndron në kombinimin e kërkimit të kthyer, pruning-ut, ripërdorimit të pemëve, indeksimit të kandidatëve dhe invalidimit selektiv të cache-it. Këto mekanizma reduktojnë punën e panevojshme pa kërkuar enumerimin e hapësirës së plotë të zgjidhjeve. Në Large, cache-i selektiv uli numrin e kërkimeve Dijkstra nga 40 në 2; në demonstrimin sekuencial të ri-planifikimit, kërkimet u reduktuan me 65% dhe eksplorimet e nyjeve me 62.69%. Reduktimi maksimal i vizitave ndaj kandidatëve potencialë të anijeve ishte 99.70%. Këto përqindje matin operacione të përcaktuara algoritmike dhe jo përshpejtimin e të gjithë sistemit.

Krahasimi i DP-së me Greedy-n në 12 skenarë konfirmon se një zgjidhje ekzakte mund të ketë kosto kohore më të lartë edhe kur përfitimi në cilësi është i vogël. Qasja hibride dhe politika adaptive adresojnë këtë kompromis. Rezultatet në grafe të vogla tregojnë gjithashtu se kostoja e mirëmbajtjes së indekseve dhe cache-it mund të tejkalojë kursimin nga reduktimi i kërkimeve; përfitimi nuk është universal.

Simulimi kronologjik ndërthur prodhimin dhe konsumin, misionet, ndërtimet dhe ngjarjet dinamike. Ndarja ndërmjet `CivilizationScore` të planit dhe `CivilizationScoreFaktik` lejon vlerësimin e vendimeve të propozuara veçmas nga rezultatet e ekzekutimit të simuluar. Trajtimi i pasigurisë përfshin riskun, besueshmërinë dhe skenarët probabilistikë, por nuk optimizon ndaj një shpërndarjeje të plotë stokastike. Modeli nuk pretendon matje të plotë të mbijetesës, ekonomisë, shkencës ose zgjerimit territorial.

Analiza teorike dhe 525 regjistrimet kohore të konsoliduara mbështesin përfundimin se dekompozimi dhe reduktimi i kërkimit përmirësojnë efikasitetin e nënproblemeve të matura. Integrimi statik është realizuar deri në 10 000 planetë dhe 100 000 rrugë. Katër provat shtesë konfirmojnë simulimin kronologjik Large me grupim në 38.537 s dhe 40 kërkime rrugësh Extreme në 4.581 s për graf me 100 000 planetë dhe 1 000 000 rrugë. Simulimi i integruar Extreme tejkalon edhe kufirin eksperimental 600 s; përfundimi i tij dhe përpunimi i plotë i kërkesave sintetike mbeten të pakonfirmuara. Kjo dallon shkallëzueshmërinë e komponentit të rrugëve nga ajo e sistemit të integruar. Kompilimi dhe kalimi i 854 kontrolleve automatike nga një kopje e pastër dokumentojnë riprodhueshmërinë funksionale për rastet e testuara, pa përbërë provë të optimumit global ose të përmbushjes së një buxheti zyrtar ende të papërcaktuar.
