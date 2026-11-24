# Chronos Nexus

**Autonomous Interstellar Civilization Optimization**  
Projekt individual — **Dizajni dhe Analiza e Algoritmeve**  
**Java 25 · Python 3.14 · CSV · Windows · pa Maven/Gradle**

Chronos Nexus optimizon vendime për një civilizim ndëryjor mbi një **graf të drejtuar, të peshuar dhe dinamik**. Sistemi planifikon rrugë, parashikon mungesa, shpërndan resurse, cakton anije, zgjedh projekte infrastrukturore, trajton ngjarje dhe vlerëson veçmas cilësinë e planit dhe rezultatet faktike të simuluara. Përfshin simulimin e një plani statik (determinist ose me pasiguri), si dhe një mënyrë të veçantë kronologjike deterministe që ndërthur stokun, misionet, ngjarjet dhe ndërtimet. Nuk synohet ndërfaqe grafike dhe **nuk pretendohet optimum global**.

**Gjendja e verifikuar (24 nëntor 2026):** `testo_gjithcka.bat` kaloi **621/621 teste në Windows (614 Java, 7 Python)**. Simulimi kronologjik për `data/test5` (336 orë) ruan `CivilizationScoreFaktik=55.47/100`; ky është tregues i modelit dhe jo normë mbijetese. Në matjen 24-orëshe me buxhet 30 s dhe heap 2 GiB, varianti heuristik me ri-planifikim të grupuar përfundoi në Medium për **16.388 s**, ndërsa Large raportoi **TIMEOUT**. Kufijtë e eksperimentit janë shpjeguar në seksionin 7; Extreme nuk është verifikuar. Analiza Monte Carlo e planit statik të misioneve u verifikua në `test5` dhe `small` me 100–200 përsëritje për skenar.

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
10. [Supozimet, kufizimet dhe puna e mbetur](#10-supozimet-kufizimet-dhe-puna-e-mbetur)
11. [Përfundimet](#11-përfundimet)

## 1. Përdorimi i projektit

Projektit i nevojiten `javac` dhe `java` në `PATH`, si dhe Python për gjenerimin dhe testet e dataset-eve. Për grafikë nevojitet `matplotlib`. Ekzekuto komandat nga rrënja e projektit:

```bat
.\kompilo.bat
.\testo_gjithcka.bat
java -cp out Main data\test5 7 2 100 pa
java -cp out Main data\test5 7 2 100 blloko:5
java -cp out DemoKronologji data\test5 336 100
```

Argumentet e `Main` janë `[dosjaCSV] [horizontDite] [diteRezerve] [buxheti] [ngjarja]`. Ngjarja mund të jetë `demo`, `pa`, `blloko:ID`, `hap:ID`, `prish:ID` ose `prodhim:ID:LLOJ:VLERE`. `Main` integron optimizimin e planit, por **nuk** e ekzekuton automatikisht simulimin kohor të misioneve. Simulimi kronologjik nis veçmas me `DemoKronologji [dosjaCSV] [orë] [buxheti]` (horizont parashikimi 7 ditë dhe rezervë 2 ditë të fiksuara në demonstrim).

Demonstrimet e veçanta janë grupuar në **pesë skedarë sipas funksionalitetit**, ku secili përmban hyrjet që përdorin komponentët ekzistues:

| Qëllimi | Komanda pas kompilimit | Skedari burimor |
|---|---|---|
| Leximi i grafit | `java -cp out DemoGraf data\test5` | `src/DemonstrimeGrafi.java` |
| Kërkimi i rrugëve | `java -cp out DemoRruge 1 5 FURNIZIM data\test5` | `src/DemonstrimeGrafi.java` |
| Infrastruktura — krahasimi DP/Greedy | `java -cp out DemoInfrastrukture 100` | `src/DemonstrimePlanifikimi.java` |
| Ndërtimet me afat dhe efektet | `java -cp out DemoNdertime 100 data\test5` | `src/DemonstrimePlanifikimi.java` |
| Resurset | `java -cp out DemoResurse 7 2 data\test5` | `src/DemonstrimePlanifikimi.java` |
| Misionet | `java -cp out DemoMisione 7 2 data\test5` | `src/DemonstrimePlanifikimi.java` |
| Cache dhe ri-planifikim | `java -cp out DemoRiplanifikim 7 2 data\test5` | `src/DemonstrimeNgjarjesh.java` |
| Ngjarjet me kohë | `java -cp out DemoNgjarje data\test5 data\shembuj\ngjarjet_kohore.csv 7` | `src/DemonstrimeNgjarjesh.java` |
| Kolonitë dhe stacionet | `java -cp out DemoVendndodhje data\test5` | `src/DemonstrimeNgjarjesh.java` |
| Simulimi determinist | `java -cp out DemoEkzekutim data\test5 168` | `src/DemonstrimeSimulimi.java` |
| Simulimi me pasiguri | `java -cp out DemoPasiguri data\test5 168 2026 4` | `src/DemonstrimeSimulimi.java` |
| Eksperimenti Monte Carlo mbi plan statik | `java -cp out MatjePasigurie data\test5 6 200 2026 0,4,8 rezultate\pasiguri_prova.csv rezultate\pasiguri_permbledhje.csv` | `src/MatjePasigurie.java` |
| Simulimi kronologjik i integruar | `java -cp out DemoKronologji data\test5 336 100` | `src/DemonstrimeSimulimi.java` |
| Krahasimi i algoritmeve | `java -cp out DemoEksperimente rruge data\test5 6 0 1 2026` | `src/DemonstrimeEksperimentesh.java` |
| Kontributi algoritmik — 3 skenarë të cache-it | `java -cp out DemoEksperimente cache_skenare data\small 80 2 5 2026` | `src/DemonstrimeEksperimentesh.java` |
| Shkallëzueshmëria me buxhet kohor/memorie | `java -cp out MatjeShkallezueshmerie integruar_grupuar data\medium 30 2048 24 100 40 2026 rezultate\shkallezueshmeri.csv` | `src/MatjeShkallezueshmerie.java` |

Për eksperimentet e përsëritura:

```bat
.\eksperimente_algoritme.bat
.\eksperimente_shkallezueshmeri.bat
```

Këto skripte krijojnë ose përditësojnë skedarë te `rezultate/`, `docs/rezultate/` dhe `docs/grafike/`. **Emra historikë si `faza7_matje.csv` dhe `faza7_*.png` mbeten emra realë të artefakteve**, jo ndarje e kodit në faza. Emrat e artefakteve nuk janë ndryshuar për të ruajtur përputhshmërinë e skripteve Python.

## 2. Arkitektura dhe funksionalitetet

### Rrjedha e përpunimit

```text
CSV -> Lexuesit -> Grafi dhe modelet
    -> Parashikimi i mungesave -> Greedy i resurseve
    -> Misionet nga transferimet + kërkesat e jashtme -> Greedy i anijeve
    -> CivilizationScore i planit (bashkë me zgjedhjet Knapsack të infrastrukturës)
    -> Ngjarje -> Invalidim i cache-it / ri-planifikim i nevojshëm

Menaxhimi i ndërtimeve (hyrje e veçantë DemoNdertime):
    Knapsack DP -> nisja e projekteve -> afati i ndërtimit
    -> përditësimi i normës së prodhimit -> rillogaritja e planeve

DemoKronologji (i ndarë nga Main, por brenda SimulimEkzekutimi):
    Graf + anije + Knapsack + kërkesa/ngjarje opsionale
    -> përpunimi i momenteve kohore -> stok / nisje / mbërritje
    -> përfundimi i ndërtimeve dhe ngjarjet -> ri-planifikim i nisjeve të ardhshme
    -> gjendja përfundimtare dhe statistikat e ekzekutimit
    -> VleresimCivilizimi.llogaritFaktik() -> CivilizationScore faktik

Demonstrime të tjera:
    Plani statik + gjendja e kopjuar -> SimulimEkzekutimi (+ PasiguriMisioneve)
    Dataset-et -> DemoEksperimente -> CSV -> Python -> grafikë
```

### Komponentët

| Funksionaliteti | Klasat kryesore | Zgjidhja dhe kufijtë |
|---|---|---|
| Grafi dhe rrugët | `Graf`, `LexuesIDhenave`, `Dijkstra`, `KostoRruges` | Lista fqinjësie, rrugë të drejtuara, tri profile peshe; **një implementim Dijkstra** me/pa ndalim të hershëm |
| Parashikimi i resurseve | `ParashikimResursesh`, `ParashikimResursi` | Bilanci determinist i stokut, prodhimit dhe konsumit |
| Shpërndarja | `ShperndarjeGreedy`, `PlanTransferimi` | Greedy bazë/me urgjencë, rezervim stoku e kapacitetesh; krijon **plane**, jo dërgesa |
| Anijet dhe misionet | `PlanifikimMisioneve`, `Anije`, `Mision`, `CaktimMisioni` | Greedy sipas radhës/prioritetit me kufizime kapaciteti, karburanti, pozicioni dhe afati |
| Kërkesa të jashtme | `LexuesKerkesashMisioni`, `KerkeseMisioni` | Lexohen nga CSV; rezervohen pa dyfishim me transferimet e resurseve |
| Infrastruktura | `KnapsackDP`, `KnapsackGreedy`, `MenaxhimInfrastrukture`, `Infrastrukture` | DP ekzakt për Knapsack 0/1; përfundimi i ndërtimit rrit normën ekzistuese të prodhimit, jo stokun e menjëhershëm; mund të integrohet në rrjedhën kronologjike |
| Ngjarjet dhe cache-i | `CacheRrugesh`, `RiplanifikimSelektiv`, `ProcesuesNgjarjeshKohore` | Invalidim selektiv ose global dhe ri-planifikim; ngjarjet CSV përpunohen sipas orës logjike |
| Simulimi | `SimulimEkzekutimi`, `RezultatEkzekutimi`, `PasiguriMisioneve` | Plani statik determinist/probabilistik dhe mënyra kronologjike deterministe: stok ditor, nisje/mbërritje, ndërtime, ngjarje, ri-planifikim, gjendje përfundimtare e anijeve |
| Vendndodhjet | `MenaxhimVendndodhjesh`, `Planet` | `PLANET`, `KOLONI`, `STACION` mbi të njëjtin model grafi |
| Vlerësimi | `VleresimCivilizimi`, `RezultatCivilizimi`, `VleresimCivilizimi.RezultatFaktik` | `llogarit()` vlerëson **planin**; `llogaritFaktik()` përdor **rezultatet e ekzekutuara** nga simulimi kronologjik. Treguesit e popullsisë janë proxy, jo mbijetesë e matur |
| Eksperimentet | `DemoEksperimente`, `MatjeMemorieLarge`, `scripts/` | Seed i fiksuar, ngrohje, mediana, CSV dhe grafikë |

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
Priority(m)=\frac{Importance(m)}{\max(1,DeadlineHours(m)-0)}
$$
`Importance(m)` është rëndësia strategjike e planetit marrës dhe `DeadlineHours(m)` afati në orë, i nxjerrë nga koha deri nën rezervë ose deri në shterim (brenda horizontit). Afatet që lidhen me pragun e rezervës ose shterimin janë **strikte**; mbërritja pikërisht në kufi nuk pranohet.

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
Funksioni `VleresimCivilizimi` vlerëson **planin e propozuar**, jo përfundimin real të dërgesave. Rezultati është tregues krahasues i përkufizuar për këtë projekt; **nuk është formulë zyrtare e profesorit** dhe nuk garanton optimum global:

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

Në këtë formulë **shkenca dhe zgjerimi territorial janë të pamatura** dhe nuk marrin kontribut të shpikur. Shuma e peshave pozitive të mbështetura është `0.90`, prandaj tavani i këtij modeli, para penaliteteve, është **90/100**. Koeficientët janë supozime eksplicite të projektit, jo peshat zyrtare të profesorit. **Score-i faktik dhe ai i planit nuk krahasohen numerikisht drejtpërdrejt**: kanë emërues dhe penalitete të ndryshme.

*Përkufizim i rëndësishëm:* `nevojaNeto` mat vetëm bilancin pozitiv `max(0, konsum − prodhim)` në mbylljet 24-orëshe; nuk është konsumi bruto total. Mungesat dhe mbetjet janë shuma të akumuluara gjatë simulimit. Vlerësimi faktik është një **metrikë e modelit determinist**, jo provë që mbijetesa, ekonomia, shkenca ose zgjerimi janë matur plotësisht.

## 4. Projektimi i algoritmeve dhe korrektësia
### Dijkstra
```text
Dijkstra(G, burim, destinacion, profil):
    dist[burim] = 0
    fut (0, burim) ne PriorityQueue
    derisa radha nuk eshte bosh:
        u = nxirr planetin me koston me te vogel
        nese u eshte perfunduar: vazhdo
        sheno u si perfunduar
        nese u == destinacion: ndalo
        per cdo rruge aktive (u, v):
            kostoRe = dist[u] + kosto(rruge, profil)
            nese v s'eshte perfunduar dhe kostoRe < dist[v]:
                dist[v] = kostoRe
                paraardhesi[v] = rruge
                fut (kostoRe, v) ne radhe
    nese destinacioni nuk u arrit: kthe "pa rruge"
    kthe rrugen e rindertuar dhe statistikat
```
**Argument korrektësie:** të gjitha kostot janë jonegative. Kur një nyje përpunohet për herë të parë nga radha në rend të kostos minimale, distanca më e lirë drejt saj është përcaktuar. Prandaj është e sigurt të ndalemi kur përpunohet destinacioni.

### Knapsack 0/1 me programim dinamik

```text
KnapsackDP(projektet, buxheti B):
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

`SimulimEkzekutimi.ekzekutoIntegruar(...)` e zgjeron simulatorin ekzistues; nuk krijohet një simulator i dytë i pavarur. Përdor `RiplanifikimSelektiv` për planet e ardhshme dhe `MenaxhimInfrastrukture` për afatet e ndërtimeve. Gjendja e hyrjes kopjohet, kurse rezultatet përfshijnë `RezultatEkzekutimi`, grafikun fizik përfundimtar, gjendjet e anijeve dhe statistikat e mungesave, mbetjeve, ngjarjeve, ndërtimeve e ri-planifikimeve.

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

**Supozim kohor:** bilanci i stokut nga prodhimi/konsumi aplikohet në fund të çdo 24-orëshi; në kufirin e ditës përdoren normat e intervalit paraprak. Misionet nisen dhe mbërrijnë në orët e tyre. Mënyra kronologjike është **deterministe**, ndërsa pasiguria probabilistike mbetet te simulimi i veçantë i planit statik. Testet e kaluara vërtetojnë sjelljen për skenarët e testuar, jo optimalitetin e të gjitha vendimeve.

### Shpërndarja greedy
```text
parashiko mungesat per cdo planet dhe lloj resursi
BAZE: rendit nevojat sipas ID-se se planetit dhe llojit
URGJENCE: rendit sipas kohes deri nen rezerve / shterim,
           rendesise strategjike dhe ID-se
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
PRIORITET: rendit sipas rendesise / afatit, afatit dhe ID-se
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
për çdo kërkesë të jashtme, sipas rendit të hyrjes:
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

Në skenarin e parë, raporti i medianave është `3.14×`; në të tretin, varianti me cache është më i ngadalshëm. Mbushja fillestare e cache-it matet veçmas dhe **nuk përfshihet** në këto kohë. Gjithashtu, nuk maten leximi CSV, kopjimi i grafit apo ri-planifikimi i plotë i resurseve dhe misioneve. Rezultatet ruhen në `rezultate/kontributi_riplanifikim.csv` dhe riprodhohen me `java -cp out DemoEksperimente cache_skenare data\small 80 2 5 2026`.

**Kufiri i kontributit.** Mekanizmi optimizon ripërdorimin e kërkimeve të rrugëve, por nuk është algoritëm *shortest-path* plotësisht inkremental dhe nuk garanton optimalitetin global të planeve Greedy. Selektiviteti i cache-it nuk nënkupton ri-planifikim individual të çdo misioni; kufizimet e përbashkëta mund të kërkojnë rillogaritje të plotë.

## 5. Kompleksiteti teorik
| Pjesa | Koha në rastin më të keq | Hapësira | Statusi |
|---|---|---|---|
| Grafi me lista fqinjësie | Ndërtimi `O(V + E)` | `O(V + E)` | Implementuar |
| Dijkstra me `PriorityQueue` dhe hyrje të dyfishta | `O((V + E) log(V + E))` | `O(V + E)` shtesë | Implementuar |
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
| Simulimi kronologjik i integruar | Deri `O(U·(V+E+P+A·M+M·E+C_plan))` si kufi konservativ për `U` momente të përpunuara, përfshirë validimin e rrugëve; `C_plan` është kostoja e një ri-planifikimi të plotë kur nevojitet | `O(V+E+P+A+M+L_r)` plus cache-i i planifikuesit dhe gjatësitë e rrugëve të ruajtura | Medium grupuar: OK; Large: TIMEOUT 30 s |
| `CivilizationScore` i planit (mesatarisht, me harta hash) | `O(V+E+P+T+M+I+L_r)` | `O(V+E+P+T+M)` shtesë | Implementuar |
| `CivilizationScore` faktik (mbi rezultatet e gatshme) | `O(P+V+I+M)` mesatarisht, me harta hash | `O(P+V+I)` shtesë për agregimet/indekset | Implementuar; matje të veçanta Large mungojnë |

`K` në rreshtin e rezervimeve të jashtme nënkupton numrin e kërkesave CSV; kompleksiteti është një kufi i sipërm konservativ dhe nuk përfshin në mënyrë të fshehur koston e Greedy të anijeve. Në rreshtin për shpërndarjen e resurseve, `K` nënkupton kërkimet Dijkstra, siç përkufizohet më poshtë.

`n` në rreshtin e ndërtimit tregon numrin e projekteve të regjistruara; kostoja `nP` është kufi i sipërm konservativ për projektet që përfundojnë gjatë atij avancimi. Kopjimi i grafit dhe përditësimi i `P` regjistrimeve të resurseve bëhen vetëm kur ka përfundime. Nuk përfshihet nën një konstante kostoja e algoritmeve të thirrura për ri-planifikim.

`C`: çelësa të ndryshëm në cache; `L_c`: numri total i skajeve të rrugëve të ruajtura; `k`: kërkesat e invaliduara; `L_k`: skajet e këtyre rrugëve. `V`: planetë; `E`: skaje; `P`: regjistrime resursesh; `Q`: nevoja me mungesë; `T`: raunde të përpunimit për këto nevoja; `K`: kërkime Dijkstra; `L`: numri i planeve transferimi (për shpërndarjen e resurseve); `R`: shuma e skajeve të rrugëve të planeve (për planifikimin e misioneve); `n`: projekte; `B`: buxhet i plotë; `M`: misione; `A`: anije. Për greedy, kufiri i mësipërm përfshin skanimin e furnizuesve dhe rindërtimin e grafit të filtruar; rrugët e ruajtura mund të shtojnë deri `O(L(V+E))` hapësirë në një kufi shumë konservativ. **Kostoja e Dijkstra është përfshirë, jo fshehur.** Për `CivilizationScore` të planit, `T` është numri i transferimeve, `I` kandidatët e infrastrukturës dhe `L_r` shuma e gjatësive të rrugëve të caktuara. Për score-in faktik, `P` numëron regjistrimet e resurseve, `V` nyjet/planetët, `I` kandidatët dhe `M` statuset e misioneve; supozohet se `RezultatIntegruar` është llogaritur më parë, pra **kostoja e simulimit nuk përfshihet në funksionin e vlerësimit**. Kompleksiteti mesatar mbështetet te operacionet me kosto mesatare `O(1)` të `HashMap`/`HashSet`; nuk është garanci për hash collisions në rastin më të keq. Kontrolli i magazinës në planifikimin e misioneve mund të analizojë deri në `M` mbërritje të tjera dhe t’i rendisë për çdo kandidat anije; prej këtej vjen faktori `M² A log M`. Matjet e kohës nuk përcaktojnë kompleksitetin teorik.

**Knapsack** është NP-hard në formulimin e përgjithshëm, ndërsa DP `O(nB)` është pseudo-polinomial. Caktimi i kombinuar i misioneve/anijeve me afate dhe kapacitete mund të jetë kombinatorikisht i vështirë; për këtë përdoret një heuristikë greedy dhe nuk pretendohet optimum global.

`U` është numri i momenteve kohore të shqyrtuara (kufij ditorë, nisje, mbërritje, përfundime ndërtimesh dhe ngjarje). `M` është numri i caktimeve të mbajtura në plan dhe `L_r` gjatësia totale e rrugëve të ruajtura. Formula është një **kufi konservativ strukturor**, jo një matje; për raste të caktuara ka më pak ri-planifikime dhe kostoja e tyre nuk hiqet nga kompleksiteti. Indekset hash llogariten me kosto mesatare `O(1)`.

**Përpunimi i ngjarjeve kronologjike:** Për `N` ngjarje, leximi dhe renditja stabile kërkojnë `O(N log N)` kohë dhe `O(N)` hapësirë. Përpunimi i ngjarjeve shton koston e algoritmeve ekzistuese të ri-planifikimit; kjo kosto nuk është konstante dhe varet nga ndryshimet, grafi, resurset, anijet dhe misionet.

**Simulimi determinist:** Për `M` caktime, `R` regjistrime resursesh dhe `A` anije, ndërtimi i gjendjes kërkon `O(R+A+M)`, renditja e deri `2M` veprimeve kërkon `O(M log M)`, ndërsa përpunimi `O(M)` në rastin mesatar me `HashMap`. Gjithsej: **`O(R+A+M log M)` kohë** dhe **`O(R+A+M)` hapësirë**. Operacionet hash konsiderohen `O(1)` mesatarisht, jo në rastin më të keq.

**Simulimi me pasiguri:** Gjenerimi i ndikimeve për `M` misione kërkon `O(M)` kohë dhe hapësirë; simulimi ruan renditjen e deri `2M` veprimeve me `O(M log M)` kohë dhe `O(M+A+R)` hapësirë për `A` anije dhe `R` regjistrime resursesh, me supozimin e operacioneve hash mesatarisht `O(1)`.

**Ndryshimi dhe shtimi i vendndodhjeve:** Kopjimi i grafit në `MenaxhimVendndodhjesh` kërkon `O(V+E+P+E_r+P_r)` kohë dhe hapësirë për `V` nyje, `E` rrugë, `P` regjistrime resursesh dhe `E_r`/`P_r` lidhjet/resurset e reja (me supozimin e operacioneve të hartave mesatarisht `O(1)`). Shtimi i vendndodhjes përfshin edhe koston e ri-planifikimit të algoritmeve të resurseve dhe misioneve, e cila **nuk** është konstante; ndryshimi i popullsisë nuk i thërret këta algoritme. Klasifikimi kërkon `O(V)` hapësirë dhe kërkimi i tipit është mesatarisht `O(1)` me `HashMap`.

## 6. Të dhënat dhe riprodhueshmëria
**`data/small/kerkesat_misioneve.csv`** (edhe në dataset-et e tjera sintetike ku është gjeneruar)

```csv
id,nga,te,lloji,sasia,afatiOre
```

`id` identifikon kërkesën; `nga` dhe `te` janë ID planetësh; `lloji` është resursi, `sasia` është sasia që kërkohet të transportohet, ndërsa `afatiOre` është afati në orë. Nuk ka kolonë të veçantë për prioritetin ose aftësitë speciale të anijes. `LexuesKerkesashMisioni` përdor validimet dhe rëndësinë strategjike të destinacionit si rëndësi fillestare.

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
**`data/test5/infrastruktura.csv`**

```csv
id,planetId,emri,kosto,ndikimResurse,ndikimPopullsi,ndikimEnergji,vleraStrategjike,kohaNdertimit
```
Ky skedar përmban 6 projekte infrastrukturore dhe lexohet nga `LexuesInfrastrukture`.

**`data/test5/anijet.csv`**

```csv
id,planetiAktual,kapacitetiNgarkeses,karburantiAktual,kapacitetiKarburantit,shpejtesia,eLireNgaOra,besueshmeria,kostoPerOre,resursetLejuara
```

Skedari përmban 7 anije. `shpejtesia` është faktor ndaj kohës bazë (p.sh. `2.0` e përgjysmon kohën); `resursetLejuara` ndan llojet me `|`. Misionet krijohen nga planet e shpërndarjes së resurseve dhe, kur ekziston `kerkesat_misioneve.csv`, shtohen edhe kërkesat e jashtme duke respektuar rezervimet; rezultatet shkruhen në CSV. Ngjarjet e ri-planifikimit selektiv krijohen në kodin e demonstrimit; Skedari i ngjarjeve kronologjike lexohet veçmas nga `DemoNgjarje`.

**Ngjarjet kohore (Ngjarjet kronologjike)** ruhen veçmas nga të dhënat bazë të galaktikës te `data/shembuj/ngjarjet_kohore.csv`:

```csv
ora,tipi,parametra
2,PRISH_ANIJE,1
4,NDRYSHO_PRODHIM,1:USHQIM:1
6,MISION_URGJENT,88:1:2:USHQIM:1:24:10
```

Për `MISION_URGJENT`, parametrat janë `id:nga:te:lloji:sasia:afatiOre:rendesia`. Orët duhet të jenë numra jonegativë të fundëm. Ngjarjet e ndryshimit të grafit ose flotës përdorin validimet ekzistuese gjatë zbatimit.

### Madhësitë dhe gjenerimi i dataset-eve
| Dataset-i | Planetë | Rrugë | Kërkesa sintetike misioni | Anije | Projekte | Statusi |
|---|---:|---:|---:|---:|---:|---|
| `test5` | 5 | 8 | 7 plane misioni nga Shpërndarja e resurseve | 7 | 6 | Teste dhe integrim |
| Small | 100 | 500 | 50 | 40 | 30 | **Gjeneruar dhe matur** |
| Medium | 1,000 | 10,000 | 500 | 200 | 100 | **Gjeneruar dhe matur** (rrugë, Knapsack, cache) |
| Large | 10,000 | 100,000 | 5,000 | 500 | 200 | **Gjeneruar dhe matur për Dijkstra, cache dhe Java heap**; jo integrim i plotë |
| Extreme | 100,000 | 1,000,000 | 50,000 | 800 | 300 | I parashikuar; **nuk është ekzekutuar në këtë seri** |

Gjeneratori Python përdor **seed `2026`** dhe krijon një cikël të orientuar aktiv për lidhshmëri, me skaje të tjera shtesë; testet kontrollojnë determinueshmërinë dhe strukturën. `kerkesat_misioneve.csv` përmban kërkesa **sintetike** që tashmë mund të lexohen nga `LexuesKerkesashMisioni` dhe integrohen në `Main.java`; kjo nuk përbën provë të benchmark-ut të plotë në Large/Extreme. Integrimi kronologjik është matur edhe në `data/medium` dhe `data/large`, me kufizimet e shënuara në seksionin 7.

Komandat për gjenerimin opsional të dataset-eve të tjera:

```bat
python scripts\gjenero_dataset.py large --seed 2026
python scripts\gjenero_dataset.py extreme --seed 2026
```

Dataset-i **Large** është gjeneruar dhe testuar në Windows me seed `2026` për 40 kërkesa rrugësh; **Extreme** mbetet i paekzekutuar. Gjenerimi i kërkesave sintetike nuk nënkupton se ato janë përmbushur: leximi dhe planifikimi janë implementuar, por ekzekutimi fizik dhe matjet e plota në Large/Extreme mungojnë.

## 7. Eksperimentet dhe rezultatet
### Rezultate funksionale që janë verifikuar
| Kërkesa | Profili | Rruga e gjetur | Kosto | Nyje të eksploruara |
|---|---|---|---:|---:|
| 1 → 5 | `FURNIZIM` | 1 → 3 → 5 | 1.0760 | 5 |
| 4 → 1 | `NORMAL` | 4 → 5 → 1 | 1.0440 | 3 |
| 2 → 4 | `EMERGJENCE` | 2 → 3 → 4 | 0.6790 | 3 |

Rruga direkte **2 → 4** është e bllokuar, prandaj Dijkstra zgjedh një rrugë alternative. Për kërkesën **1 → 5**, distanca totale është `12`, koha `14` orë, karburanti `19` njësi dhe besueshmëria e llogaritur `0.8460` nën supozimin e pavarësisë.

Në ekzekutimet fillestare në Windows u regjistruan rreth **10–13 ms për kërkim**, por këto janë **matje individuale**, jo krahasime statistikore ose prova të shkallëzueshmërisë. Benchmark-et e eksperimenteve janë kryer më pas në seri të përsëritura; shih seksionin 11.6. Matjet individuale të mëparshme ruhen vetëm si referencë historike.

### Knapsack DP kundrejt Greedy

| Buxheti | DP: projekte | DP: pikë | Greedy: projekte | Greedy: pikë | Diferenca |
|---:|---|---:|---|---:|---:|
| 100 | 1, 3, 6 | 148.0 | 3, 2, 4 | 146.0 | +2.0 |
| 70 | 1, 2 | 106.0 | 3, 4 | 100.0 | +6.0 |

Të dy algoritmet respektojnë buxhetin. **DP është optimal për këtë model të Knapsack 0/1**, ndërsa Greedy sipas raportit vlerë/kosto nuk garanton optimalitet. Në optimizimin e infrastrukturës dhe menaxhimin e ndërtimeve kaluan **48/48 teste**; përfshihet kontrolli i DP me kërkim shterues (*brute force*) në 50 raste të vogla me `seed = 2026`.

Matje individuale me buxhet 100: DP `1.946 ms`, Greedy `11.736 ms`; me buxhet 70: DP `1.937 ms`, Greedy `12.658 ms`. Këto janë **ekzekutime fillestare**, jo provë se DP është përgjithësisht më i shpejtë se Greedy.

### Ndërtimet infrastrukturore në `test5`

Në demonstrimin `java -cp out DemoNdertime 100 data\test5`, DP shpenzon buxhetin `100/100` dhe zgjedh projektet `1, 3, 6`. Koha e nisjes është ora zero. Rezultatet e kontrolluara në Windows:

| Projekti | Planeti | Përfundimi | Ndryshimi i prodhimit ditor pas përfundimit |
|---|---:|---:|---|
| 6 | 2 | Ora 72 (dita 3) | USHQIM `50 → 55`; ENERGJI `120 → 144` |
| 1 | 1 | Ora 168 (dita 7) | USHQIM `120 → 222`; ENERGJI `70 → 112` |
| 3 | 3 | Ora 288 (dita 12) | USHQIM `200 → 340`; ENERGJI `80 → 160` |

Vlerat janë rezultat i përqindjeve të modelit. **Stoku fizik nuk ndryshon** në këtë demonstrim: prodhimi i rritur ndikon parashikimet dhe planet e rillogaritura, por nuk akumulohet në një simulim kohor të integruar. Demonstrimi `DemoNdertime` është i veçantë nga `Main` dhe simulimi i ekzekutimit. Testet kontrollojnë afatet, aktivizimin vetëm një herë, përputhjen e planeve pas rillogaritjes, cache-in dhe mosndryshimin e grafit fillestar.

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

Të dy variantet planifikojnë `575/840 ≈ 68.45%` të mungesave të parashikuara. Urgjenca ndryshon renditjen dhe shpërndarjen sipas planetëve, por **nuk rrit sasinë totale** në këtë dataset. Varianti me urgjencë kryen **3 kërkime Dijkstra më shumë**, pa qenë kjo provë për kohën e përgjithshme. `testo_gjithcka.bat` kaloi **34/34 teste në Windows**, përfshirë rastet kufitare të stokut, kapacitetit, drejtimit të rrugëve dhe afateve. Këto janë rezultate funksionale, jo eksperimente performance.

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

`testo_gjithcka.bat` kaloi **58/58 teste në Windows me Java 25**, përfshirë afatet strikte, mungesën e anijes në origjinë, ngarkesën, karburantin, misionet zinxhir, magazinën në orën reale të mbërritjes dhe rastet e pavlefshme CSV. Këto janë **teste funksionale në shembuj të vegjël**, jo benchmark. Statusi `CAKTUAR` është orar i propozuar, jo mision i kryer.

### Ri-planifikimi dhe cache-i në `test5`
Demonstrimi përdor `data/test5/` dhe **10 kërkesa rrugësh të ruajtura**. Para ngjarjeve, Shpërndarja e resurseve planifikon **575 njësi** dhe Planifikimi i misioneve cakton anije për **560 njësi**. Ngjarjet më poshtë ekzekutohen **në rendin e dhënë**, prandaj sasitë pas secilës ngjarje nuk janë skenarë të pavarur.

| Ngjarja | Invalidimi | Dijkstra selektiv / nga zero | Nyje selektive / nga zero | Sasi e caktuar para → pas |
|---|---|---:|---:|---:|
| Bllokimi i rrugës 5 | Selektiv, 4 nga 10 kërkesa | 4 / 10 | 16 / 32 | 560 → 225 |
| Hapja e rrugës 4 | Global, 10 nga 10 | 10 / 10 | 34 / 34 | 225 → 405 |
| Prishja e anijes 1 | Pa invalidim | 0 / 10 | 0 / 34 | 405 → 225 |
| Ndryshimi i prodhimit | Pa invalidim | 0 / 10 | 0 / 34 | 225 → 235 |

Për bllokimin, janë kryer **60% më pak kërkime Dijkstra** dhe janë eksploruar **50% më pak nyje** në grupin e kërkesave të cache-it. Kjo **nuk** do të thotë ulje 60% e kohës së të gjithë planifikimit, sepse algoritmet e resurseve dhe misioneve mund të rillogariten plotësisht. Invalidimi global me 10 kërkime tregon një rast ku cache-i nuk kursen kërkime. Në testet automatike, **80 skenarë me seed 2026** verifikuan përputhjen e cache-it me Dijkstra nga zero për **60 kërkesa për skenar**. U verifikua gjithashtu përputhja e planeve të algoritmeve të resurseve dhe misioneve me rillogaritjen e plotë për ngjarjet e testuara.

`testo_gjithcka.bat` kaloi **73/73 teste të ri-planifikimit selektiv** dhe regresionin për komponentët fillestarë, **210/210** në Windows me Java 25. Rezultatet demonstrative ruhen te `rezultate/faza6_ngjarje.csv` (emërtim historik); kohët e demonstrimit nuk janë benchmark përfundimtar. Statuset `CAKTUAR` janë orare të propozuara.

### Matjet Small/Medium dhe krahasimet algoritmike (20.11.2026)

Metoda: seed fiks **2026**, **2 ngrohje JVM** dhe **5 përsëritje** për variant. Tabelat japin **medianën** e kohës në milisekonda, të nxjerrë nga rezultati i terminalit. Leximi i CSV-së dhe ndërtimi i grafit **nuk përfshihen** në kohën e matur. Për Dijkstra, Knapsack dhe integrim rendi i varianteve alternohet; te cache-i rendi i matjeve është gjithmonë selektiv, pastaj nga zero. Kjo është një seri matjesh, jo një studim statistikor i mjaftueshëm për përgjithësime në të gjitha makinat.

**Dijkstra – 80 kërkesa në Small, 100 kërkesa në Medium**

| Dataset | Me ndalim të hershëm | Pa ndalim | Përshpejtim i raportit të medianave |
|---|---:|---:|---:|
| Small | 2.963 ms | 10.012 ms | 3.38× |
| Medium | 41.410 ms | 70.662 ms | 1.71× |

Rezultatet e rrugëve ishin identike për të dy variantet. Ndalimi i hershëm përmirësoi kohën në këto grupe kërkesash, por **nuk ndryshon kompleksitetin e rastit më të keq** të Dijkstra.

**Knapsack DP kundrejt Greedy**

| Dataset | Projekte / buxhet | Mediana DP | Mediana Greedy | Vlera DP | Vlera Greedy |
|---|---:|---:|---:|---:|---:|
| Small | 30 / 500 | 0.378 ms | 0.106 ms | 858.5 | 858.5 |
| Medium | 100 / 1500 | 1.544 ms | 0.187 ms | 2689.0 | 2688.6 |

Greedy ishte më i shpejtë në këtë eksperiment. Në Small të dy arritën vlerë të barabartë; në Medium DP ishte **0.4 pikë** më i mirë. DP është optimal për modelin e këtij nënproblemi, ndërsa Greedy nuk e garanton këtë.

**Cache selektiv kundrejt Dijkstra nga zero pas bllokimit**

| Dataset | Mediana selektive | Mediana nga zero | Kërkime selektive / nga zero | Përshpejtim i raportit të medianave |
|---|---:|---:|---:|---:|
| Small | 1.499 ms | 4.199 ms | 11 / 80 | 2.80× |
| Medium | 2.474 ms | 39.417 ms | 5 / 100 | 15.93× |

Në Small u bllokua skaji `269` (11/80 kërkesa të invaliduara); në Medium skaji `1623` (5/100). Matjet përfshijnë **invalidimin dhe rillogaritjen pas ngjarjes** me një **cache të ngrohtë**; **nuk përfshijnë mbushjen fillestare të cache-it** dhe nuk matin ri-planifikimin e plotë të resurseve dhe anijeve. Korrektësia e rrugëve u krahasua me Dijkstra nga zero **jashtë pjesës së matur**. Kolona `rezultat` në CSV për eksperimentin `cache` është numërimi i kërkesave të invaliduara (selektiv) ose të gjitha kërkesave (nga zero), **jo vlerësimi i cilësisë së rrugëve**. Përfitimi i matur nuk duhet të paraqitet si përshpejtim i gjithë civilizimit.

**Integrimi Shpërndarja e resurseve dhe Planifikimi i misioneve**

| Dataset | Resurse bazë | Resurse me urgjencë | Njësi të planifikuara (të dyja) | Misione sipas radhës | Misione me prioritet | Njësi të caktuara: radhë / prioritet |
|---|---:|---:|---:|---:|---:|---:|
| `test5` | 1.193 ms | 1.303 ms | 575 | 0.337 ms | 0.378 ms | 560 / 560 |
| Small | 68.916 ms | 66.339 ms | 2998 | 0.821 ms | 1.002 ms | 787 / 886 |

Në Small, prioritizimi i misioneve caktoi **99 njësi më shumë** se renditja bazë (886 kundrejt 787, rreth **12.6%** mbi variantin bazë). Të dy Greedy të resurseve planifikuan të njëjtën sasi totale (2998), edhe pse renditja mund të ndikojë shpërndarjen. Këto janë **plane dhe orare paraprake**, jo dërgesa fizike. Në `test5` rezultati i misioneve ishte 560 njësi për të dy variantet; prandaj nuk ka garanci për përmirësim në çdo dataset.

**Artefaktet e krijuara:** `rezultate/faza7_matje.csv` (matje të veçanta), `docs/rezultate/faza7_permbledhje.csv` (20 grupe medianash), `docs/grafike/faza7_*.png` (10 grafikë). Skripti `eksperimente_algoritme.bat` e fshin CSV-n e matjeve para serisë së re. `heapPerdorurByte` paraqet memorien e përdorur në çastin e regjistrimit, **jo memorien pik**; nga logu i terminalit nuk mund të nxirren përfundime të verifikuara për pikun e memories.

**Kufijtë e kësaj serie Small/Medium:** rezultatet e mësipërme nuk përfshijnë Large; testimi Large është dokumentuar veçmas në seksionin 11.7. Misionet sintetike nuk trajtohen si misione të ekzekutuara; nuk matet kostoja totale e mbushjes fillestare të cache-it ose e sistemit të plotë. Për riprodhueshmërinë duhen ruajtur CSV-të dhe specifikimet e CPU/RAM/JVM. 

### Shkallëzueshmëria Large dhe Java heap (21.11.2026)

Dataset-i **Large** u gjenerua me seed `2026`: **10,000 planetë, 100,000 rrugë**, 5,000 kërkesa sintetike misioni, 500 anije dhe 200 projekte. Për benchmark-et u përdorën **40 kërkesa rrugësh**. Matjet u kryen me **Java 25.0.2**, me kufi maksimal të heap-it `-Xmx2g`, **2 përsëritje ngrohjeje** dhe **5 përsëritje të matura** për variant. Koha e leximit të CSV-ve nuk përfshihet; në eksperimentin e cache-it nuk përfshihet as mbushja fillestare e cache-it. Tabelat paraqesin medianën e pesë matjeve, jo një ekzekutim të vetëm.

**Dijkstra me dhe pa ndalim të hershëm (40 kërkesa)**

| Varianti | Koha mediane | Nyje të eksploruara | Kërkime Dijkstra | Shuma e kostove |
|---|---:|---:|---:|---:|
| Me ndalim të hershëm | 475.3304 ms | 207,181 | 40 | 190.232915 |
| Pa ndalim | 921.7208 ms | 400,000 | 40 | 190.232915 |

Ndalimi i hershëm arriti **1.94×** përshpejtim (raporti i medianave) dhe **48.2%** më pak nyje të eksploruara në këtë grup kërkesash. Kostot e gjetura ishin të njëjta; ndalimi i hershëm nuk ndryshon kompleksitetin e rastit më të keq të Dijkstra.

**Invalidimi selektiv i cache-it kundrejt kërkimit nga zero**

| Varianti | Koha mediane | Nyje të eksploruara | Kërkime Dijkstra |
|---|---:|---:|---:|
| Cache selektiv | 32.0952 ms | 16,294 | 2 |
| Nga zero | 433.5051 ms | 207,111 | 40 |

U bllokua skaji me ID `97312`; **2 nga 40** kërkesat e ruajtura u invaliduan. Për këtë ngjarje, cache-i selektiv arriti **13.51×** përshpejtim, **95%** më pak kërkime Dijkstra dhe rreth **92.1%** më pak nyje të eksploruara. Rezultatet e rrugëve pas ngjarjes u kontrolluan kundrejt Dijkstra nga zero. Këto shifra përfaqësojnë vetëm **invalidimin dhe kërkimet pas ngjarjes me cache të ngrohtë**, jo kohën totale të ri-planifikimit të misioneve apo ndërtimin fillestar të cache-it.

**Matja e memories Java heap**

| Treguesi | Matja |
|---|---:|
| Heap pas leximit të grafit | 55.85 MiB |
| Heap pas mbushjes së cache-it | 92.05 MiB |
| Heap pas kopjimit të grafit | 112.05 MiB |
| Heap pas rillogaritjes | 59.95 MiB |
| Piku maksimal i kampionuar | **176.05 MiB** |
| Kufiri i konfiguruar i Java heap (`-Xmx2g`) | 2,048 MiB |

Piku është marrë nga **kampionimi i heap-it afërsisht çdo 5 ms**, në një ekzekutim të veçantë nga benchmark-et e kohës. Ai **nuk është maksimumi absolut** dhe **nuk mat RAM-in total të procesit (RSS)**. Snapshot-et e heap-it ndikohen edhe nga pastrimi automatik i memories (Garbage Collector). Kufiri prej 2,048 MiB është kufi i konfiguruar, jo konsum real.

**Artefaktet e krijuara:** `rezultate/large_matje.csv`, `rezultate/large_memorie.csv`, `docs/rezultate/large_permbledhje.csv`, `docs/grafike/large_rruge_koha.png` dhe `docs/grafike/large_cache_koha.png`. Ekzekutimi riprodhohet me `.\eksperimente_shkallezueshmeri.bat` në Windows; parametrat e matjeve përshkruhen më sipër.

**Kufizime:** Në Large janë matur Dijkstra, cache-i dhe Java heap, **jo** planifikimi i plotë i resurseve, misioneve dhe infrastrukturës. Dataset-i Extreme nuk është testuar. Rezultatet varen nga grafi dhe grupi i kërkesave të gjeneruara; pesë përsëritje nuk justifikojnë një garanci universale performance.

### Shkallëzueshmëria e simulimit të integruar (24.11.2026)

Matjet në Windows, me dataset-e të gjeneruara me `seed=2026`, kufi 30 s për proces dhe `-Xmx2048m`, dallojnë 40 kërkime Dijkstra nga simulimi kronologjik 24-orësh. Koha totale përfshin nisjen e JVM-së dhe leximin e CSV-ve; `heapPik` është maksimum i kampionuar i Java heap, jo RAM-i total.

| Dataset | Dijkstra: 40 kërkesa | Heap Dijkstra | Simulimi i zakonshëm, 24 h | Simulimi i grupuar (1 h), 24 h | Heap i grupuar |
|---|---:|---:|---|---|---:|
| Small | — | — | OK, pa matje të re në këtë seri | 0.527 s | 45.15 MiB |
| Medium | 0.342 s | 40.15 MiB | TIMEOUT, 30 s | **16.388 s** | 218.90 MiB |
| Large | 1.253 s | 101.53 MiB | TIMEOUT, 30 s | **TIMEOUT, 30 s** | N/A |

Varianti i grupuar konsolidon ri-planifikimet e shkaktuara nga mbërritjet në intervale njëorëshe; ngjarjet dhe ndërtimet trajtohen në orët përkatëse. Ky është **kompromis heuristik cilësi–kohë**, jo transformim që ruan detyrimisht vendimet: në provën lokale Small, score-i ndryshoi nga 56.85 në 56.97. Për `test5`, mënyra e zakonshme ruan rezultatin faktik 55.47. Në Medium, grupimi përfundon brenda buxhetit të testuar; për Large nuk është vërtetuar përfundimi i sistemit të integruar brenda 30 s. `N/A` për heap-in e Large do të thotë se ekzekutimi u ndërpre nga timeout-i, **jo** se u tejkalua kufiri i memories. Rezultatet janë prova individuale, jo mediana të përsëritura. CSV: `rezultate/shkallezueshmeri.csv`.

### `CivilizationScore` para dhe pas bllokimit (21.11.2026)

Në Windows me **Java 25**, skripti `testo_gjithcka.bat` kaloi **310/310 teste** (41 teste të reja për komponentin e pikëzimit). Në `data/test5` u krahasua plani fillestar me planin pas ngjarjes demonstrative `BLLOKO_RRUGE`.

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

Rënia prej **28.26 pikësh** pasqyron përkeqësimin e planit të furnizimit dhe caktimit pas bllokimit, sipas formulës dhe peshave të përcaktuara. Distanca, karburanti dhe kostoja më të ulëta pas ngjarjes nuk duhen interpretuar si përmirësim global: ka më pak misione të caktuara. **Asnjë statistikë nuk përfaqëson dërgesa të kryera fizikisht.** Nuk është kryer ende kalibrim eksperimental i peshave dhe nuk është testuar rezultati global i këtij modeli në Large/Extreme.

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

`MatjePasigurie` kryen prova Monte Carlo mbi **të njëjtin plan statik** me `seed`-e të njëjta për vonesa maksimale 0, 4 dhe 8 orë. Modeli përdor dështime Bernoulli sipas besueshmërisë së misionit dhe vonesa të kampionuara uniformisht. Raportohen mesatarja, devijimi standard, percentilat P05/P50/P95 dhe intervali i besimit 95% për mesataren (`mes ± 1.96·s/√n`); diferencat kundrejt vonesës zero llogariten në çifte sipas `seed`-it.

| Dataset / horizonti | Përsëritje | Vonesa maks. | Dorëzuara, mes. | IC 95% | Diferenca mes. kundrejt 0 h |
|---|---:|---:|---:|---|---:|
| `test5` / 6 h | 200 | 0 h | 316.11 | [310.09, 322.13] | 0.00 |
| `test5` / 6 h | 200 | 4 h | 157.38 | [143.84, 170.91] | −158.74 |
| `test5` / 6 h | 200 | 8 h | 85.24 | [73.57, 96.90] | −230.88 |
| `small` / 24 h | 100 | 0 h | 1270.92 | [1236.28, 1305.56] | 0.00 |
| `small` / 24 h | 100 | 4 h | 1047.28 | [1020.35, 1074.21] | −223.64 |
| `small` / 24 h | 100 | 8 h | 1020.04 | [992.59, 1047.49] | −250.88 |

Në `test5` me horizont **168 h** dhe 200 përsëritje, të tre skenarët dhanë mesataren **316.11** njësi të dorëzuara (IC 95%: [310.09, 322.13]), me diferencë të çiftuar zero. Kjo tregon ndikim të vonesave në dorëzimet brenda horizontit, jo domosdoshmërisht në totalin përfundimtar. `HumburaMes` në horizonte të shkurtra nuk përfshin ngarkesat ende në udhëtim; nuk duhet interpretuar si ulje e riskut prej vonesës.

**Kufizimet:** intervalet e besimit janë përafrime normale, jo garanci; probabilitetet nuk janë kalibruar me të dhëna empirike. Provat nuk përfshijnë ri-planifikim kronologjik, ndryshimin e burimeve ose `CivilizationScoreFaktik`. Rezultatet e verifikuara në Windows ruhen te `rezultate/pasiguri_prova.csv` dhe `rezultate/pasiguri_permbledhje.csv`; ekzekutimet e përsëritura u shtojnë rreshta CSV-ve.

### Simulimi kronologjik i integruar në `test5`

Komanda e verifikuar në Windows: `java -cp out DemoKronologji data\test5 336 100`. Horizonti i ekzekutimit është **336 orë (14 ditë)**. Në këtë dataset **nuk është lexuar asnjë ngjarje dinamike** (`Ngjarje=0`), prandaj shifra e ri-planifikimeve **nuk** është shpejtësi e përpunimit të ngjarjeve.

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

Tabela burimore: [Përmbledhja Small/Medium](docs/rezultate/faza7_permbledhje.csv), [Përmbledhja Large](docs/rezultate/large_permbledhje.csv). CSV-të e papërpunuara gjenerohen në `rezultate/`; mund të mos jenë në Git për shkak të `.gitignore`.

## 8. Testet automatike

Skripti `testo_gjithcka.bat` kompilon të gjitha klasat dhe ekzekuton testet Java dhe Python. Rezultati i konfirmuar në Windows pas eksperimenteve të pasigurisë: **621/621 teste** (614 Java, 7 Python).

| Funksionaliteti | Testet | Numri |
|---|---|---:|
| Grafi dhe leximi | `TestGraf` | 9 |
| Rrugët | `TestRruge` | 14 |
| Infrastruktura | `TestInfrastrukture` | 48 |
| Resurset | `TestResurse` | 38 |
| Misionet | `TestMisione` | 58 |
| Ri-planifikimi | `TestRiplanifikim` | 73 |
| Eksperimentet | `TestEksperimente` | 34 |
| Integrimi i `Main` | `TestIntegrimFinal` | 36 |
| `CivilizationScore` — plani dhe rezultatet faktike | `TestCivilizationScore` | 86 |
| Misionet e jashtme | `TestMisioneJashtme` | 14 |
| Ngjarjet kohore | `TestNgjarjeKohore` | 19 |
| Simulimi statik dhe kronologjik | `TestSimulimEkzekutimi` | 90 |
| Pasiguria dhe analiza statistikore | `TestPasiguriMisioneve` | 69 |
| Përgatitja e demonstrimeve | `TestPergatitjeDemonstrimi` | 5 |
| Vendndodhjet | `TestVendndodhje` | 21 |
| Gjenerimi i dataset-eve, Python | `scripts/testo_gjenerim.py` | 7 |
| **Gjithsej** | | **621** |

Testet mbulojnë validimin e hyrjeve, ruajtjen e resurseve, kufizimet fizike të misioneve, korrektësinë e ri-planifikimit, `CivilizationScoreFaktik`, grupimin heuristik dhe statistikat e provave Monte Carlo. Kalimi i tyre vërteton skenarët e testuar, **jo** përfundimin e simulimit Large/Extreme brenda një buxheti të caktuar.

## 9. Struktura e projektit

```text
ChronosNexus/
├── README.md
├── kompilo.bat
├── testo_gjithcka.bat
├── eksperimente_algoritme.bat
├── eksperimente_shkallezueshmeri.bat
├── src/
│   ├── Main.java                         # pika hyrëse e integruar
│   ├── DemonstrimeGrafi.java             # DemoGraf, DemoRruge
│   ├── DemonstrimePlanifikimi.java       # DemoInfrastrukture, DemoNdertime, DemoResurse, DemoMisione
│   ├── DemonstrimeNgjarjesh.java         # DemoRiplanifikim, DemoNgjarje, DemoVendndodhje
│   ├── DemonstrimeSimulimi.java          # DemoEkzekutim, DemoPasiguri, DemoKronologji
│   ├── DemonstrimeEksperimentesh.java    # DemoEksperimente
│   ├── PergatitjeDemonstrimi.java
│   ├── MatjeMemorieLarge.java
│   ├── MatjeShkallezueshmerie.java   # JVM e izoluar, timeout, heap, CSV
│   ├── MatjePasigurie.java           # Monte Carlo i planit statik dhe dy CSV
│   ├── model/                             # entitete dhe record të të dhënave
│   ├── graf/                              # Graf, Dijkstra, LexuesIDhenave, RezultatRruge
│   └── algoritme/                         # planifikim, ndertime, optimizim, simulim, vlerësim
├── tests/                                # teste të emërtuara sipas funksionalitetit
├── data/
│   ├── test5/
│   ├── shembuj/
│   └── small/                             # dataset-e të tjera gjenerohen sipas nevojës
├── scripts/                              # gjenerim, testim Python, grafikë, përmbledhje
├── docs/
│   ├── grafike/
│   └── rezultate/
└── rezultate/                             # skedarë të gjeneruar; mund të injorohen nga Git
```

Klasat `Demo...` janë hyrje *package-private* në skedarët `Demonstrime...java` dhe ekzekutohen me `java -cp out EmriKlases`. Nuk ekzistojnë më hyrjet `FazaXMain` ose `DijkstraEksperimental.java` në strukturën e konsoliduar. **Algoritmet nuk janë bashkuar artificialisht në `Main.java`;** janë ruajtur si komponentë të testueshëm. Programi ruan ende disa emra historikë në tekstet e testeve dhe në CSV-të e eksperimentit; kjo nuk ndikon në funksionimin e tyre.

## 10. Supozimet, kufizimet dhe puna e mbetur
- Grafi është i drejtuar. Rrugët e bllokuara ruhen në të dhëna, por nuk përdoren nga Dijkstra.

- Distanca matet në njësi galaktike, koha në orë, karburanti në njësi të përcaktuara nga dataset-i.

- Rreziku dhe besueshmëria janë në `[0,1]`. Produkti i besueshmërive supozon pavarësi të dështimeve.

- Dijkstra i algoritmit Dijkstra optimizon koston e rrugës pa kufizime të stokut ose të anijes. Në shpërndarjen e resurseve kontrollohen stoku, kapacitetet dhe koha e mbërritjes së planeve paraprake; në planifikimin e misioneve kontrollohen kapaciteti, karburanti, pozicioni, disponueshmëria dhe afati i anijes. **Rruga më e lirë nuk është domosdoshmërisht dërgesë e realizueshme.**

- Modeli fillestar i resurseve përdor `USHQIM` dhe `ENERGJI`; shpërndarja e shpërndarjes së resurseve trajton të dyja llojet dhe i rezervon kapacitetet e përbashkëta të rrugëve pa dyfishim.

- Parashikimi i shpërndarjes së resurseve supozon prodhim/konsum ditorë konstantë ndërmjet ngjarjeve dhe nuk përdor prodhimin e ardhshëm si stok fizik sot. Planet e shpërndarjes së resurseve supozojnë nisje në `t=0`; Planifikimi i misioneve llogarit nisjet dhe mbërritjet e anijeve, pa ndryshuar stokun fizik ose rezervimet e shpërndarjes së resurseve.

- `LexuesIDhenave` lexon CSV të thjeshta; nuk mbështet ende fusha me presje të futura brenda thonjëzave.

- Kërkesat e jashtme kërkojnë stok ekzistues dhe rezervohen në mënyrë konservative; nuk ka rifreskim dinamik të rezervimeve pas shtyrjes, ose kolonë eksplicite prioriteti në CSV. Misionet urgjente të shtuara përmes API-së rishqyrtojnë flotën e përbashkët, pa rivlerësuar shpërndarjen e resurseve.

- Ekzistojnë dy metrika të ndryshme: `CivilizationScore` i **planit** dhe `CivilizationScoreFaktik` nga **rezultatet e simuluara**. Vlerësimi faktik përfshin misionet e kryera, ndërtesat e përfunduara dhe deficitet e regjistruara, por **mbulimi i popullsisë është vetëm proxy i deficitit neto**, jo normë reale e mbijetesës; shkenca dhe zgjerimi territorial nuk maten. Peshat dhe referencat e penaliteteve janë supozime të deklaruara; score-et nuk krahasohen numerikisht drejtpërdrejt.

- Versioni aktual ka caktim paraprak të anijeve, **ri-planifikim pas ngjarjeve** dhe **simulim statik determinist/me pasiguri**. Mënyra `DemoKronologji` bashkon stokun ditor, ndërtimet, nisjet/mbërritjet dhe ngjarjet dinamike në një rrjedhë deterministe; ajo llogarit edhe `CivilizationScoreFaktik`, por nuk përfshin ende ndryshimet dinamike të popullsisë, matjen e mbijetesës ose pasigurinë probabilistike në të njëjtën rrjedhë. Cache-i kursen disa kërkime rrugësh, ndërsa planet me kufizime të përbashkëta mund të rillogariten më gjerë. Greedy nuk ndan misione, nuk dërgon anije bosh drejt origjinës dhe nuk garanton optimum global.

### Çështjet ende të hapura për përputhjen me specifikimin

- **Infrastruktura:** përfundimi i ndërtimit dhe efekti mbi normën e prodhimit janë lidhur me simulimin kronologjik; mbeten efektet e justifikuara për llojet e tjera të ndikimit (popullsi, teknologji, mbrojtje).
- **Koha dhe ngjarjet:** ngjarjet, ndërtimet dhe udhëtimet ndërthuren në mënyrën kronologjike deterministe; stoku i prodhimit/konsumit mbyllet çdo 24 orë, jo në çdo çast. Nuk ka ende pasiguri probabilistike të integruar në këtë mënyrë.
- **Vendndodhjet:** kolonitë dhe stacionet ekzistojnë në memorie; ndryshimet e popullsisë nuk përditësojnë automatikisht ritmet e konsumit.
- **Shkallëzueshmëria:** simulimi i integruar 24-orësh u verifikua në Medium me grupim njëorësh (16.388 s), por Large tejkaloi 30 s dhe Extreme nuk është testuar. Ulja e kostos së kërkimeve të përsëritura dhe të planifikimit të misioneve mbetet objektiv i hapur; grupimi është heuristik, jo garanci cilësie.
- **Vlerësimi:** `CivilizationScoreFaktik` tani përdor mungesat, mbetjet, dështimet, dorëzimet dhe investimet e përfunduara. Mbeten pa u matur drejtpërdrejt mbijetesa e popullsisë, progresi shkencor, zgjerimi territorial dhe efektet afatgjata ekonomike; për këto kërkohen të dhëna/mekanizma shtesë, jo tregues artificialë.
- **Raporti akademik:** kontributi algoritmik personal dokumentohet me pseudokod, korrektësi, kompleksitet dhe tri skenarë kontrolli në Small. Matjet Medium/Large dhe eksperimentet shumë-`seed` të pasigurisë së planit statik janë raportuar; mbeten testet e rasteve të vështira, pasiguria e integruar kronologjike dhe auditimi final.

## 11. Përfundimet

Zgjidhja ndan nënproblemet në rrugëtim me Dijkstra, optimizim investimesh me Knapsack DP, shpërndarje dhe planifikim me Greedy, si dhe përditësim pas ngjarjeve me cache dhe ri-planifikim selektiv. Arkitektura ruan një implementim të vetëm Dijkstra dhe demonstrime të organizuara sipas funksionalitetit, duke ulur përsëritjet pa ndryshuar matematikën apo rezultatet e testeve.

Rezultatet Small/Medium/Large tregojnë përfitime në **nënproblemet e matura**; sidomos cache-i selektiv redukton kërkimet e përsëritura në skenarët përkatës. Kjo **nuk provon optimizim global ose përmbushjen e plotë të ngarkesës Extreme**. Raporti dallon qartë planet e transferimit, caktimet e anijeve, rezultatet faktike të simuluara, `CivilizationScore` të planit dhe `CivilizationScoreFaktik`. Mënyra kronologjike lidh aktivizimin e ndërtimeve, bilancin ditor të stokut, ekzekutimin e misioneve dhe ri-planifikimin. Vlerësimi faktik përdor rezultatet e kësaj rrjedhe, por nuk pretendon vlerësim të plotë të mbijetesës ose zhvillimit shkencor/territorial. Kontributi algoritmik i ri-planifikimit selektiv tani është analizuar dhe verifikuar me skenarë ku fiton dhe ku nuk fiton kohë; mbetet i kufizuar te kërkesat e ruajtura të rrugëve. Zhvillimi i mëtejshëm fokusohet te pasiguria e integruar kronologjike, shkallëzueshmëria Large/Extreme, analiza teorike përfundimtare dhe auditimi kundrejt specifikimit të profesorit.
