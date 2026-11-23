# Chronos Nexus
**Autonomous Interstellar Civilization Optimization**  

Projekt individual për lëndën **Dizajni dhe Analiza e Algoritmeve**.

> **Gjendja aktuale (23.11.2026):** Fazat **1–11**, integrimi në `Main.java`, `CivilizationScore` dhe refaktorimi i demonstrimeve janë verifikuar në Windows me Java 25. Komanda `testo_gjithcka.bat` përfundoi me **428/428 teste të kaluara** (421 Java dhe 7 Python), pas kompilimit të plotë. Dijkstra, Knapsack DP, Greedy, ri-planifikimi selektiv, misionet nga CSV, ngjarjet kronologjike, simulimi determinist dhe pasiguria kanë teste të veçanta. Faza 11 shton klasifikimin `PLANET`/`KOLONI`/`STACION` dhe ndryshimet e popullsisë në memorie. Eksperimentet përfshijnë Small dhe Medium; Large është matur për rrugë, cache dhe Java heap, **jo për planifikimin e plotë**. **Extreme nuk është ekzekutuar.** `CivilizationScore` mat cilësinë e planit, jo rezultatet faktike të simulimit. Ngjarjet kronologjike nuk përpunohen ende gjatë ekzekutimit fizik të udhëtimeve.

## 1. Ideja dhe qëllimi
Chronos Nexus modelon një civilizim ndëryjor si **graf të drejtuar me pesha**: planetët janë nyje dhe rrugët e udhëtimit janë skaje. Planetët prodhojnë, konsumojnë dhe ruajnë resurse; anijet planifikohen për transportin e furnizimeve; ngjarjet mund të bllokojnë rrugë ose të ndryshojnë nevojat e planetëve.

Qëllimi është të krijohet një sistem që merr **vendime të realizueshme**, ul kostot e transportit dhe shmang mungesat e resurseve, pa bërë rillogaritje të panevojshme. Projekti fokusohet tek algoritmet, analiza e kompleksitetit dhe eksperimentet, jo tek simulimi grafik.

**Rrjedha e implementuar e sistemit:**

1. Lexohen të dhënat nga CSV dhe ndërtohet grafi.

2. Parashikohen mungesat e ushqimit dhe energjisë.

3. Algoritmi **greedy** i Fazës 4 krijon **plane paraprake transferimi** nga planetët furnizues te planetët me mungesa; dërgesat nuk realizohen fizikisht në këtë fazë.

4. **Dijkstra** gjen rrugët me kosto të peshuar; Faza 4 kontrollon stokun, rezervat, kapacitetin e rrugëve, kohën e mbërritjes dhe hapësirën e magazinës. Faza 5 kontrollon veçmas realizueshmërinë me anije dhe orarin e mbërritjes.

5. Dy variante **greedy** caktojnë anijet për misionet e krijuara nga Faza 4: sipas radhës ose sipas prioritetit, duke kontrolluar pozicionin, kapacitetin, karburantin, orarin, afatin dhe magazinën.

6. **Knapsack 0/1 me programim dinamik** zgjedh projektet infrastrukturore brenda buxhetit.

7. Pas ngjarjeve, **cache-i i Fazës 6** invalidon në mënyrë selektive rrugët kur është matematikisht e sigurt; Fazat 4–5 rillogariten plotësisht vetëm kur preken varësitë e tyre të përbashkëta.

8. `VleresimCivilizimi` raporton një `CivilizationScore` të normalizuar në shkallën 0–100 për cilësinë e planit.

9. `SimulimEkzekutimi` (Faza 9, demonstrim i pavarur) përpunon nisjet dhe mbërritjet sipas kohës, përditëson kopjen e gjendjes dhe raporton veçmas rezultatet faktike të simuluara.

10. Faza 10 zgjeron simulimin me vonesa uniforme dhe dështime Bernoulli sipas besueshmërisë, duke përdorur `seed` dhe pa dyfishuar algoritmin e Fazës 9.

11. Faza 11 zgjeron modelin e nyjeve me koloni dhe stacione dhe lejon ndryshimin e popullsisë, pa ndryshuar klasën bazë `Planet` ose algoritmet e rrugëtimit.

12. `PergatitjeDemonstrimi` centralizon përgatitjen e planit që përdorin Fazat 9–10; skriptet `kompilo.bat` dhe `testo_gjithcka.bat` centralizojnë verifikimin.

11. Rezultatet ruhen në CSV; Python gjeneron dataset-e të riprodhueshme, përmbledh medianat dhe krijon grafikë krahasues (Faza 7).

Sistemi **nuk premton optimum global** të të gjithë civilizimit. Dijkstra dhe Knapsack zgjidhin saktë nënprobleme të përcaktuara; greedy jep zgjidhje heuristike.

## 2. Algoritmet e zgjedhura
| Nënproblemi | Zgjidhja | Krahasimi (baseline) | Statusi |
|---|---|---|---|
| Rrugëtimi | Dijkstra me `PriorityQueue` dhe kosto të peshuar | Dijkstra pa ndalim të hershëm (për eksperimente) | **Implementuar** |
| Parashikimi i mungesave | Llogaritje e bilancit të resurseve në një horizont kohor | — | **Implementuar (Faza 4)** |
| Shpërndarja e resurseve | Greedy me urgjencë dhe kontrolle kapaciteti | Greedy bazë sipas ID-së së nevojës, pa urgjencë; të dyja zgjedhin furnizues sipas kostos së rrugës | **Implementuar (34/34 teste të Fazës 4)** |
| Planifikimi i misioneve | Greedy me prioritet/afat dhe kontrolle realizueshmërie | Greedy sipas radhës së planeve të Fazës 4 | **Implementuar (58/58 teste të Fazës 5)** |
| Infrastruktura | Knapsack 0/1 me programim dinamik | Greedy sipas raportit vlerë/kosto | **Implementuar (22/22 teste)** |
| Ngjarjet | Cache rrugësh me indeks varësish; invalidim selektiv/global dhe rishikim i Fazave 4–5 | Kërkime Dijkstra nga zero dhe rillogaritje e plotë e fazave të prekura | **Implementuar (73/73 teste të Fazës 6)** |
| Vlerësimi i planit | `CivilizationScore` me tregues të normalizuar dhe penalitete | Krahasimi para/pas ngjarjes | **Implementuar (41/41 teste)** |

Tri teknikat kryesore janë **algoritmet në graf**, **programimi dinamik** dhe **greedy**. Komponenti dallues i implementimit është **politika e invalidimit të cache-it sipas llojit të ngjarjes dhe varësive të rrugëve**, e koordinuar me rillogaritjen e planeve të resurseve dhe misioneve. Cache-i dhe invalidimi selektiv janë teknika të njohura; në këtë projekt ato përshtaten me kufizimet e grafit dinamik dhe të planifikimit.

**Kufijtë e zgjidhjes:** Versioni i implementuar përdor Dijkstra, programim dinamik dhe algoritme greedy. A\*, Min-Cost Flow dhe Local Search nuk përfshihen në arkitekturën aktuale; kjo zgjedhje kufizon kompleksitetin e zbatimit dhe lehtëson verifikimin e algoritmeve.

## 3. Çfarë është implementuar deri tani?
### Faza 1 — Modeli, grafi dhe leximi i CSV-ve
- Klasat `Planet`, `Rruge`, `ResursPlanet`, të përfaqësuara me `record` në Java.

- `Graf` me **lista fqinjësie** dhe lidhje **të drejtuara**; ruhen edhe rrugët e bllokuara.

- `LexuesIDhenave` lexon `planetet.csv`, `rruget.csv` dhe `resurset.csv`.

- Validohen ndër të tjera ID-të e përsëritura, lidhjet me planetë që nuk ekzistojnë, kufijtë e rrezikut/besueshmërisë, vlerat negative, stoku mbi kapacitetin dhe fushat `true`/`false`.

- Dataset-i fillestar përmban **5 planetë, 8 rrugë (7 aktive, 1 e bllokuar) dhe 10 regjistrime resursesh**.

- **Rezultat i testimit: 9/9 teste të kaluara.**

### Faza 2 — Dijkstra dhe kostoja e rrugës
- `KostoRruges` përcakton koston sipas profilit `EMERGJENCE`, `FURNIZIM` ose `NORMAL`.

- `Dijkstra` përdor `PriorityQueue`, injoron rrugët e bllokuara, respekton drejtimin dhe rindërton rrugën me ID-të e skajeve.

- `RezultatRruge` ruan rrugën, koston, distancën, kohën, karburantin, besueshmërinë dhe nyjet e eksploruara.

- `Faza2Main` mat kohën e një kërkimi dhe e shkruan rezultatin në `rezultate/faza2_rruge.csv`.

- **Rezultat i testimit: 14/14 teste të kaluara.**

Këto teste kontrollojnë edhe skajet paralele, planetët e panjohur, burimin e njëjtë me destinacionin, rrugët e pamundura dhe ndryshimin e zgjedhjes sipas profilit të misionit.

### Faza 3 — Infrastruktura me Knapsack 0/1 (implementuar)
- Modeli `Infrastrukture` dhe lexuesi i `data/test5/infrastruktura.csv` përfshijnë validimin e ID-së së planetit ndaj `planetet.csv`, kostos, ndikimeve dhe ID-ve të projekteve.

- **Knapsack 0/1 (DP)** gjen kombinimin me vlerën më të lartë brenda buxhetit, me tabelë dydimensionale dhe rikonstruktim të projekteve.

- **Greedy (baseline)** rendit projektet sipas raportit vlerë/kosto. Nuk garanton optimumin.

- Vlera e një projekti: `0.4*resurse + 0.3*strategjike + 0.2*popullsi + 0.1*energji` (ndikimet 0–100). Kodi përdor pikëzim të shumëzuar me 10 për llogaritje ekzakte me numra të plotë.

- Me 6 projekte dhe buxhet 100, **DP zgjedh ID 1, 3, 6 (148.0 pikë, kosto 100)**, ndërsa **Greedy ID 3, 2, 4 (146.0 pikë, kosto 100)**.

- Kompleksiteti DP: `O(nB)` kohë dhe `O(nB)` memorie (pseudo-polinomial). Greedy: `O(n log n)` kohë dhe `O(n)` memorie.

- `testo_faza3.bat` kryen **22 teste**, përfshirë krahasimin e DP me enumerimin ekzakt në 50 raste të vogla me seed fiks 2026.

- `Faza3Main` mund te ekzekutohet me `java -cp out Faza3Main 100`; eksporton një CSV të përkohshëm të krahasimit ne `rezultate/faza3_knapsack.csv`.

**Kufizimi aktual:** projektet supozohen të pavarura; modeli zgjedh cilat të ndërtohen, por nuk e simulon ende ndërtimin apo ndikimin e tyre në prodhim dhe nuk optimizon kohën e ndërtimit. Matjet individuale të kohës nuk konsiderohen eksperimente përfundimtare.

### Faza 4 — Parashikimi dhe shpërndarja Greedy e resurseve (implementuar)
- `ParashikimResursesh` llogarit stokun teorik dhe mungesën për secilin regjistrim resursi. Vlerat e demonstrimit janë **7 ditë horizont** dhe rezervë sigurie prej **2 ditësh konsum**. Këto janë parametra, jo kufizime fikse të detyrës.

- `ShperndarjeGreedy` ofron **dy variante me të njëjtat kontrolle**: `baze`, që përpunon nevojat sipas ID-së së planetit/llojit të resursit, dhe `meUrgjence`, që rendit fillimisht sipas kohës deri nën rezervë, pastaj kohës deri në shterim, rëndësisë strategjike dhe ID-së. Të dyja zgjedhin kandidatët e realizueshëm duke përdorur koston e rrugës me Dijkstra (`FURNIZIM`).

- Për çdo plan kontrollohen: furnizimi real në stok sot, rezerva e furnizuesit gjatë horizontit, kapacitetet e përbashkëta të skajeve, mbërritja në kohë dhe hapësira në magazinën pritëse. Skajet me kapacitet të shteruar filtrohen para kërkimeve të tjera Dijkstra; grafi burimor nuk ndryshohet.

- `ParashikimResursi`, `PlanTransferimi` dhe `RezultatShperndarjeje` mbajnë parashikimet, transferimet e propozuara dhe rezervimet **brenda planit**. **Vetëm Faza 4 nuk cakton anije dhe nuk ndryshon stokun fizik**: caktimi i anijeve kryhet veçmas nga Faza 5, ndërsa ekzekutimi fizik nuk është implementuar ende.

- `Faza4Main` ruan katër CSV në `rezultate/`: `faza4_parashikim.csv`, `faza4_transfere_baze.csv`, `faza4_transfere_urgjence.csv` dhe `faza4_mungesa.csv`. Dokumentacioni më i hollësishëm gjendet në `docs/Faza4_Udhezime.md`.

- **Rezultati i konfirmuar në Windows:** `testo_faza4.bat` kaloi **34/34 teste**. Në `test5` rezultuan **4 mungesa**, gjithsej **840 njësi**; të dy variantet planifikuan **575 njësi** dhe lanë **265 njësi** pa mbuluar. Varianti bazë krijoi **6 plane / 24 kërkime Dijkstra**, ai me urgjencë **7 plane / 27 kërkime Dijkstra**. Këto shifra janë test funksional në dataset të vogël, jo benchmark.

**Kufizim i Fazës 4:** planet supozojnë nisje të menjëhershme (`t=0`), pa caktuar anije; kërkimi i rrugës më të lirë nuk garanton rrugën më të shpejtë të mundshme. Faza 5 i kontrollon më pas këto plane me flotën, pa garantuar optimum global.

### Faza 5 — Planifikimi Greedy i misioneve dhe anijeve (implementuar)
- `Anije`, `Mision` dhe `CaktimMisioni` modelojnë përkatësisht flotën, misionin e prejardhur nga një transferim dhe caktimin e një anijeje me nisje, mbërritje, karburant, kosto dhe besueshmëri.

- `LexuesAnijesh` lexon dhe validon `data/test5/anijet.csv`; në demonstrim përdoren **7 anije**. `PlanifikimMisioneve` merr **7 plane nga `ShperndarjeGreedy.meUrgjence`** (575 njësi) dhe i shndërron në misione, pa ndryshuar rezervimet e Fazës 4.

- Janë implementuar dy variante: **`RADHE`**, sipas rendit të planeve të Fazës 4, dhe **`PRIORITET`**, sipas rëndësisë strategjike / kohës deri në afat. Të dyja kërkojnë vendndodhje të përshtatshme të anijes, kapacitet për ngarkesën e plotë, karburant të mjaftueshëm, përputhshmëri të resursit, respektim të kohës/afatit dhe hapësirë në magazinë në orën reale të mbërritjes.

- Zgjidhet anija me mbërritjen më të hershme; në barazi përdoret kostoja operative më e vogël, besueshmëria më e lartë dhe ID-ja më e vogël. Një anije mund të përdoret në misione pasuese nga destinacioni i fundit, pa mbivendosje dhe pa rigjenerim automatik të karburantit.

- Para caktimit, rishikohen rrugët dhe rezervimet e Fazës 4. Nëse plani nuk është më i vlefshëm, refuzohet; ri-planifikimi pas ngjarjeve koordinohet tashmë nga Faza 6. Misionet pa anije të realizueshme shënohen `SHTYRE`, jo të kryera.

- `Faza5Main` gjeneron `rezultate/faza5_misione_radhe.csv` dhe `rezultate/faza5_misione_prioritet.csv`. Për detajet e implementimit dhe kufizimet shih `docs/Faza5_Udhezime.md`.

- **Rezultati i konfirmuar në Windows me Java 25:** `testo_faza5.bat` kaloi **58/58 teste**. Në dataset-in `test5`, të dy variantet caktuan **5 misione (560 njësi)** dhe shtynë **2 misione (15 njësi)**. Prioritizimi është provuar të ndryshojë caktimin në një test konkurrimi për anije, por **nuk përmirësoi sasinë totale në demonstrim**.

**Kufizimet:** nuk modelohen udhëtimi bosh për të marrë ngarkesë, ndarja e një misioni mes disa anijeve, furnizimi i ndërmjetëm me karburant ose kërkimi i rrugëve alternative për çdo anije. Kontrolli i magazinës është konservativ. Statusi `CAKTUAR` nënkupton **orar të propozuar**, jo transport të realizuar.

### Shtesa — Misionet e jashtme dhe urgjente nga CSV (testuar)
- `LexuesKerkesashMisioni` importon kërkesa nga `kerkesat_misioneve.csv` me gjashtë kolona dhe kontrollon ID-të, planetët, llojin e resursit, sasinë dhe afatin. `KerkeseMisioni` ruan kërkesën si të dhënë të pavarur nga transferimet e Fazës 4.
- Për çdo kërkesë, kontrollohet **stoku ekzistues në planetin e nisjes**, pasi zbriten rezervimet e Fazës 4 dhe rezervimet e kërkesave të mëparshme. Kontrollohen edhe kapacitetet e rrugëve. Kërkesat pa stok ose rrugë të realizueshme shtyhen; nuk krijohen resurse imagjinare.
- Kërkesat e jashtme shndërrohen në misione me ID `1_000_000 + id` dhe bashkohen me misionet e Fazës 4 në **të njëjtën planifikim Greedy të anijeve**. Ato konkurrojnë për pozicionin, kohën, karburantin dhe kapacitetin e njëjtë të flotës. Rëndësia fillestare merret nga `rendesiaStrategjike` e planetit pritës, sepse CSV-ja nuk përmban kolonë prioriteti.
- `Main.java` lexon CSV-në nëse ajo ndodhet në dosjen e dataset-it; mungesa e saj ruan sjelljen e mëparshme për `data/test5`.
- `RiplanifikimSelektiv.shtoMisionUrgjent(KerkeseMisioni)` pranon mision të ri gjatë ekzekutimit dhe rillogarit caktimet Greedy të flotës, pa ribërë Fazën 4 ose invalidimin e cache-it të rrugëve vetëm për këtë shtim. Kjo **nuk nënkupton ri-planifikim selektiv të çdo caktimi individual**.
- **Rezultati i konfirmuar në Windows:** `testo_misionet_jashtme.bat` kaloi **14/14 teste të reja** dhe **208/208 teste regresioni** të Fazave 5–6, integrimit final dhe `CivilizationScore`: **222/222 teste të ekzekutuara**. Në kohën e kësaj shtese, totali i pritshëm ishte **324** (310 historike + 14 të reja); me 19 testet e Fazës 8, totali atëherë ishte **343** (pas Fazës 9 **368**, pas Fazës 10 **402**). Të gjitha testet janë riekzekutuar bashkë më vonë: 428/428 pas Fazës 11.

**Semantika dhe kufizimet:** Rezervimet e jashtme janë konservative dhe mund të mbeten të zëna në plan kur një mision shtyhet për mungesë anijeje. Një itinerar shënues për kërkesën pa rrugë shërben vetëm për raportim, jo si rrugë e ekzekutueshme. CSV-ja e ngjarjeve me kohë është shtuar në Fazën 8, por nuk ka ende simulim të përfundimit/dështimit fizik të misioneve ose benchmark të plotë të 5,000 misioneve në Large. `CAKTUAR` nuk do të thotë `PERFUNDUAR`. Dokumentacioni shtesë gjendet te `docs/MisionetJashtme_Udhezime.md`.

### Faza 6 — Ngjarjet dinamike dhe ri-planifikimi selektiv (implementuar)
- `NgjarjeGalaktike` përfaqëson bllokimin, hapjen, ndryshimin ose shtimin e rrugës, prishjen e anijes dhe ndryshimin e prodhimit të resursit. Ngjarjet aplikohen mbi një **kopje** të gjendjes; grafi dhe flota origjinale nuk ndryshohen.

- `CacheRrugesh` ruan rezultatet e Dijkstra me çelës `(nga, te, profili)` dhe mban indeksin e kundërt `ID skaji → kërkesat që e përdorin`. Ruhet edhe rezultati kur nuk ka rrugë. Një `hit` kthen rezultatin e ruajtur, ndërsa `miss` thërret Dijkstra.

- Kur skaji bllokohet ose shtrenjtohet, invalidohen kërkesat që përdorin atë skaj; kur mund të shfaqet rrugë më e lirë (p.sh. ulje kostoje, hapje ose shtim rruge), cache-i invalidohet globalisht. Kapacitetet dhe ndryshimet e kohës kontrollohen veçmas për realizueshmërinë e transportit.

- `RiplanifikimSelektiv` mban konsistencën e planeve të transferimit dhe misioneve. **Selektiviteti në nivel rruge nuk do të thotë ri-planifikim i izoluar i çdo misioni**: kur ndryshon një varësi e përbashkët, ri-ekzekutohet Faza 4 dhe/ose 5; nëse një anije e caktuar prishet, Faza 4 ruhet dhe Faza 5 rillogaritet.

- `Faza6Main` demonstron katër ngjarje të njëpasnjëshme dhe eksporton `rezultate/faza6_ngjarje.csv`; hollësitë janë në `docs/Faza6_Udhezime.md`.

- **Rezultati i konfirmuar në Windows me Java 25:** `testo_faza6.bat` ekzekutoi regresionin e Fazave 1–6, gjithsej **210/210 teste**; vetë Faza 6 kaloi **73/73**. Në një bllokim rruge u invaliduan **4 nga 10 kërkesa**, me **4 kërkime Dijkstra kundrejt 10** dhe **16 nyje kundrejt 32**. Për 80 skenarë me seed 2026, rezultati i cache-it përputhej me Dijkstra nga zero në 60 kërkesat e testuara për skenar.

**Kufizime të Fazës 6:** Hyrja e misioneve urgjente dhe skenarët CSV me orë logjike u shtuan më pas; nuk ka ende ekzekutim fizik të dërgesave ose simulim të rrjedhës së kohës. Testimi Large mat rrugëtimin dhe cache-in, **jo** përmirësimin e performancës totale të planifikimit të resurseve dhe misioneve. Krahasimet e demonstrimit të Fazës 6 nuk janë benchmark përfundimtar.

### Faza 8 — Ngjarjet dinamike me kohë logjike (testuar)
- `NgjarjeKohore` modelon një veprim të shoqëruar me orën logjike; `LexuesNgjarjeshKohore` lexon CSV-në dhe i rendit ngjarjet në mënyrë stabile sipas orës. Për ngjarje në të njëjtën orë ruhet rendi i skedarit.
- `ProcesuesNgjarjeshKohore` përdor `RiplanifikimSelektiv` të Fazës 6 për të përditësuar planet. Nuk janë kopjuar implementimet e Dijkstra, Greedy ose mekanizmat e invalidimit.
- Mbështeten `BLLOKO_RRUGE`, `HAP_RRUGE`, `PRISH_ANIJE`, `NDRYSHO_PRODHIM` dhe `MISION_URGJENT`; për këtë të fundit përdoret API-ja ekzistuese `shtoMisionUrgjent` pa rilogaritur Fazën 4 vetëm për shtimin e kërkesës.
- `Faza8Main.java` është demonstrim i pavarur. `Main.java` nuk është ndryshuar nga kjo shtesë; hyrja e ngjarjeve kohore nuk është ende pjesë e pikës hyrëse të integruar.
- **Verifikimi në Windows, Java 25:** 19/19 teste të reja kaluan. Skripti ekzekutoi gjithashtu 14/14 testet e misioneve të jashtme, 73/73 të Fazës 6, 36/36 të integrimit dhe 41/41 të `CivilizationScore`: **183/183** teste në ekzekutimin e raportuar. Testet e Fazës 5 janë konfirmuar më parë, por nuk janë ekzekutuar nga ky skript.

**Demonstrimi në `data/test5` me `data/shembuj/ngjarjet_kohore.csv`:**

| Ora logjike | Ngjarja | Rillogaritje resursesh | Rillogaritje misionesh | Invalidime cache | Njësi të caktuara |
|---:|---|---|---|---:|---:|
| 2 | `PRISH_ANIJE` | Jo | Po | 0 | 337 |
| 4 | `NDRYSHO_PRODHIM` | Po | Po | 0 | 194 |
| 6 | `MISION_URGJENT` | Jo | Po | 0 | 193 |

**Kufizimi kryesor:** ora shërben për renditjen e ngjarjeve, jo për avancimin fizik të simulimit. Misionet mbeten plane; në këtë fazë nuk ka dorëzime reale, karburant të shpenzuar fizikisht ose statistika misionesh të përfunduara/dështuara. Afatet e misioneve mbeten të lidhura me bazën kohore të planifikuesit, jo me një orë të simuluar që avancon. Nuk trajtohen ende nga CSV ndryshimet e popullsisë, kolonitë e reja ose ashpërsia e ngjarjeve. Për hollësi dhe kufizime të tjera shih `docs/NgjarjetKohore_Udhezime.md`.

### Faza 9 — Simulimi determinist i ekzekutimit të misioneve (testuar)
- `SimulimEkzekutimi` merr caktimet e Fazës 5 dhe përpunon **nisjet dhe mbërritjet sipas orës**, pa ndryshuar grafikun ose flotën origjinale. `RezultatEkzekutimi` ruan statuset, arsyet, stokun final dhe statistikat faktike të simulimit.
- Statuset janë `CAKTUAR` (ende pa nisur), `NE_UDHETIM`, `PERFUNDUAR`, `DESHTUAR` dhe `SHTYRE`. Një mision i caktuar nuk raportohet si i përfunduar para dorëzimit.
- Në nisje kontrollohen pozicioni, koha e disponueshmërisë, karburanti dhe stoku. Vetëm nisja reale në simulim zbrit ngarkesën dhe karburantin dhe regjistron koston operative. Në mbërritje, ngarkesa dorëzohet nëse magazina ka hapësirë.
- **Supozim i modelit:** nëse magazina është e mbushur në mbërritje, misioni konsiderohet i dështuar dhe e gjithë ngarkesa e tij shënohet e humbur; nuk aplikohet pritje apo ridrejtim. Për mbërritje dhe nisje me të njëjtën orë, mbërritjet përpunohen të parat.
- `Faza9Main.java` është demonstrim i veçantë. `Main.java`, `PlanifikimMisioneve.java`, `RiplanifikimSelektiv.java` dhe `CivilizationScore` nuk ndryshohen nga kjo shtesë. **Simulimi nuk është i integruar ende me ngjarjet e Fazës 8 gjatë udhëtimit.**
- **Verifikimi në Windows me Java 25:** 25/25 teste të reja dhe 266/266 teste të ekzekutuara nga `testo_simulim_ekzekutimi.bat`, bashkë me regresionet e Fazës 8, misioneve të jashtme, Fazave 5–6, integrimit dhe `CivilizationScore`.

**Demonstrimi i konfirmuar në `data/test5`:**

| Matja | Deri në orën 1 | Deri në orën 168 |
|---|---:|---:|
| Misione të caktuara në plan | 5 | 5 |
| Misione të shtyra | 2 | 2 |
| Misione në udhëtim | 5 | 0 |
| Misione të përfunduara | 0 | 4 |
| Misione të dështuara | 0 | 1 |
| Njësi të dorëzuara | 0 | 337 |
| Njësi të humbura | 0 | 223 |
| Karburant i shpenzuar në simulim | 40.00 | 40.00 |
| Kosto operative e regjistruar | 242.30 | 242.30 |

Në orën 1 të pesë anijet kanë nisur; për këtë arsye karburanti dhe kostoja e regjistruar janë të njëjta në të dy horizontet. Këto rezultate janë **të simuluara**, jo transport fizik i kryer jashtë programit; asnjë dështim probabilistik nuk është gjeneruar. Shih `docs/SimulimEkzekutimi_Udhezime.md`.

### Faza 10 — Pasiguria, vonesat dhe dështimet e misioneve (testuar)
- `NdikimPasigurie` ruan vonesën jonegative dhe treguesin e dështimit. `PasiguriMisioneve` gjeneron një ndikim për çdo mision nga `seed` dhe ID-ja, duke përdorur `SplittableRandom` për riprodhueshmëri të pavarur nga renditja e caktimeve.
- Për një mision me besueshmëri totale `p`, dështimi përcaktohet nga `U1 >= p`, ku `U1` është uniform në `[0,1)`. Vonesa është `U2 * vonesaMaksOre`, ku `U2` është uniform në `[0,1)`. Ky është **model i thjeshtuar probabilistik**, jo model i kalibruar fizik.
- `SimulimEkzekutimi` është zgjeruar në të njëjtën klasë: metoda e vjetër pa skenar ruan sjelljen deterministe, kurse varianti i ri pranon ndikimet për mision. Mbërritja reale merr parasysh vonesën; një anije e vonuar nuk mund të fillojë një mision pasues përpara se të jetë e lirë dhe në origjinën e duhur.
- Në dështim ose humbje të afatit strikt, ngarkesa regjistrohet si e humbur sipas supozimit konservativ; pas një dështimi anija nuk ripërdoret në atë skenar. Regjistrimi i karburantit dhe i kostos bëhet në nisje. Grafi dhe flota fillestare nuk ndryshojnë.
- `Faza10Main.java` demonstron skenarë probabilistikë; `Main.java` nuk ndryshon. **Nuk ka ende ri-planifikim të integruar gjatë udhëtimit** ose përpunim të ngjarjeve të Fazës 8 në këtë simulim.
- **Verifikimi në Windows, Java 25:** 34/34 teste të reja dhe **300/300** teste të ekzekutuara nga `testo_pasiguri_misioneve.bat` bashkë me regresionin e Fazave 5, 6, 8, 9, misioneve të jashtme, integrimit final dhe `CivilizationScore`.

**Demonstrimet e konfirmuara në `data/test5`, deri në orën 168:**

| Parametri / matja | `seed=2026`, vonesa maks. 4 h | `seed=2027`, vonesa maks. 8 h |
|---|---:|---:|
| Misione të përfunduara | 4 | 4 |
| Misione të dështuara | 1 | 1 |
| Misione të shtyra | 2 | 2 |
| Misione në udhëtim | 0 | 0 |
| Njësi të dorëzuara | 337 | 337 |
| Njësi të humbura | 223 | 223 |
| Karburanti | 40.00 | 40.00 |
| Kostoja operative | 242.30 | 242.30 |

Të dy skenarët prodhuan **të njëjtat statistika përmbledhëse** në demonstrim; kjo nuk provon se vonesat e gjeneruara ishin të njëjta, as që modeli probabilistik nuk ka ndikim në raste të tjera. Nevojiten shumë përsëritje dhe përmbledhje statistikore për të vlerësuar ndjeshmërinë ndaj pasigurisë. Hollësitë teknike janë në `docs/PasiguriMisioneve_Udhezime.md`.

### Faza 11 — Kolonitë, stacionet dhe ndryshimet e popullsisë (testuar)
- `MenaxhimVendndodhjesh` mban klasifikimin e nyjeve `PLANET`, `KOLONI` dhe `STACION` mbi objektet ekzistuese `Planet`, pa ndryshuar konstruktorin dhe pa futur model paralel të grafit. Nyjet fillestare klasifikohen `PLANET`.
- `ndryshoPopullsi(id, popullsia)` krijon gjendje të re të grafit me popullsinë e ndryshuar. Nuk ndryshon topologjinë, nuk invalidon cache-in e rrugëve dhe nuk rillogarit planin; konsumi ditor në `ResursPlanet` **nuk** ndryshon automatikisht.
- `shtoVendndodhje(...)` shton nyjën, resurset dhe lidhjet e saj pas validimit. Ri-planifikon resurset dhe misionet; cache-i invalidohet globalisht vetëm kur shtohen rrugë aktive. Në rast gabimi, gjendja dhe cache-i nuk ndryshohen.
- Stacionet kanë popullsi civile zero në këtë model. Tipet e nyjeve dhe ndryshimet ruhen në menaxhuesin e Fazës 11; **nuk** lexohen ende nga CSV dhe nuk janë integruar në ngjarjet kronologjike të Fazës 8 ose në `Main.java`.
- **Verifikimi në Windows, Java 25:** `testo_faza11.bat` kaloi **21/21**; `testo_gjithcka.bat` kaloi **428/428** teste në projektin e përditësuar.
- **Demonstrimi `java -cp out Faza11Main data\test5`:** popullsia e nyjës 1 është **1300**, grafi ka **7 nyje**, ku `1001=KOLONI` dhe `1002=STACION`. Ky është demonstrim në memorie; nuk përfaqëson zhvillim fizik të një kolonie gjatë kohës.

Detajet e validimeve dhe supozimeve: `docs/Faza11_Udhezime.md`.

### Mirëmbajtja — refaktorimi i kontrolluar i demonstrimeve (testuar)
- `PergatitjeDemonstrimi.java` centralizon leximin e dataset-it dhe ndërtimin e planit statik që më parë përsëritej në `Faza9Main.java` dhe `Faza10Main.java`. Algoritmet e planifikimit dhe të simulimit nuk janë ndryshuar nga ky refaktorim.
- `kompilo.bat` kompilon burimet dhe testet; `testo_gjithcka.bat` ekzekuton regresionin Java dhe testet Python, duke ndaluar kur ndodh gabim. Skriptet individuale ruhen për demonstrim të secilës fazë.
- `TestPergatitjeDemonstrimi.java` shton **5 teste**. Në Windows u konfirmuan **407/407** pas pastrimit dhe **428/428** pas Fazës 11.
- Lexuesit CSV mbeten të veçantë për shkak të validimeve specifike. Nuk janë fshirë klasa, demonstrime apo teste vetëm për zvogëlimin e numrit të skedarëve.

Shih `docs/PastrimKodi_Udhezime.md`.

### Faza 7 — Dataset-et dhe eksperimentet e përsëritura (testuar)
- `DijkstraEksperimental` krahason të njëjtën logjikë Dijkstra me dhe pa ndalim të hershëm, duke verifikuar përputhjen me Fazën 2.
- `Faza7Main` mat `rruge`, `knapsack`, `cache` dhe `integrim`, me ngrohje JVM dhe pesë përsëritje për variant.
- `scripts/gjenero_dataset.py` gjeneron dataset-e deterministe (seed `2026`); `scripts/grafike_faza7.py` shkruan medianat CSV dhe 10 grafikë PNG.
- `testo_faza7.bat` kaloi regresionin 1–7: **233/233 teste** në Windows, ku **16/16** janë Java të Fazës 7 dhe **7/7** Python të Fazës 7.
- `eksperimente_faza7.bat` u ekzekutua në Windows për Small, Medium dhe integrimet e përmendura më poshtë. `eksperimente_large.bat` u ekzekutua veçmas për Dijkstra, cache-in dhe memorien në Large, me Java **25.0.2**. CSV-të, grafikët dhe përmbledhjet përkatëse u prodhuan.

### Integrimi i sistemit — `Main.java` (testuar)
- `src/Main.java` është pika e përbashkët e hyrjes. Ai lexon pesë skedarët CSV të dataset-it (`planetet`, `rruget`, `resurset`, `anijet`, `infrastruktura`), ndërton grafin, ekzekuton Dijkstra, krahason Knapsack DP me Greedy, parashikon mungesat, planifikon transferimet dhe cakton anijet.
- Për ngjarjet dinamike përdor `RiplanifikimSelektiv` të Fazës 6. Rrugët nga cache verifikohen kundrejt Dijkstra; planet e reja të resurseve dhe misioneve kontrollohen me rillogaritjen nga zero në testet e integrimit.
- Demonstrimi përdor si standard `data/test5`, horizont 7 ditë, rezervë 2 ditë, buxhet 100 dhe një ngjarje `demo`. Pas ngjarjes, ruhet përmbledhja në `rezultate/integrim_final.csv`.
- `tests/TestIntegrimFinal.java` kontrollon konsistencën midis fazave, ruajtjen e të dhënave origjinale, rezultatet pas ngjarjeve dhe hyrjet e pavlefshme. Në Windows me Java 25 kaluan **36/36 testet e reja**, ndërsa regresioni i Fazave 1–7 kaloi **233/233**; gjithsej **269/269**.
- Në `test5`, gjendja fillestare ka **5 planetë, 8 rrugë, 10 regjistrime resursesh dhe 7 anije**. Knapsack DP jep **148.0 pikë** (kosto 100), parashikimi identifikon **840 njësi mungesash**, Faza 4 planifikon **575 njësi**, ndërsa Faza 5 cakton anije për **560 njësi**. Në ngjarjen demonstrative `BLLOKO_RRUGE`, plani i ri përmban **507 njësi transferimesh** dhe **257 njësi të caktuara për transport**.
- `Main` demonstron integrimin funksional dhe nuk është benchmark; koha e një ekzekutimi demonstrues nuk përdoret për krahasime të përgjithshme performance. Algoritmet nuk janë kopjuar ose rishkruar në `Main`.

### Vlerësimi i planit — `CivilizationScore` (testuar)
- `VleresimCivilizimi` llogarit një **tregues të cilësisë së planit** në `[0,100]` nga mbulimi i mungesave, mbulimi i nevojave të peshuara me popullsinë, potenciali i investimeve, realizueshmëria e misioneve dhe penalitetet e riskut, kostos e karburantit.
- `RezultatCivilizimi` ruan mungesat e parashikuara, sasitë e planifikuara, sasitë me anije të caktuara, mungesat që mbeten pas caktimeve, numrin e misioneve të caktuara/shtyra, distancën, karburantin, koston dhe riskun **e planifikuar**. Transferimet pa anije nuk njihen si mbulim i realizueshëm i mungesave.
- Pikëzimi integrohet në `Main.java` dhe në `rezultate/integrim_final.csv` **para dhe pas ngjarjes**. Formula dhe supozimet shpjegohen në seksionin 4.6 dhe në `docs/CivilizationScore_Udhezime.md`.
- **Rezultati i konfirmuar në Windows me Java 25:** `testo_civilization_score.bat` kaloi **310/310 teste** (269 teste ekzistuese + **41/41** teste të këtij komponenti). Në `test5`, rezultati ishte **69.02/100** fillimisht dhe **40.76/100** pas ngjarjes demonstrative të bllokimit të rrugës.
- Nuk simulohet përfundimi fizik i misioneve apo ndërtimi i infrastrukturës. Shkenca dhe zgjerimi territorial janë **të pamatshme** në modelin aktual; nuk raportohen si arritje.

## 4. Modeli matematik dhe formulat
### 4.1. Grafi
$$
G=(V,E)
$$
Çdo skaj `e = (u, v)` ka distancë `d`, kohë `t`, karburant `f`, rrezik `r`, kapacitet, besueshmëri `p` dhe disponueshmëri. Rruga `u → v` **nuk** nënkupton automatikisht rrugën `v → u`.

### 4.2. Kostoja e rrugës — **e implementuar**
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
### 4.3. Parashikimi i mungesave — **implementuar në Fazën 4**
Për një horizont fillestar `H = 7` ditë dhe ritme konstante ditore:
$$
S_H=S_0+H(P-C),\qquad D=\max(0,S_{\text{sigurise}}-S_H)
$$
Ku `S_0` është stoku fizik fillestar, `P` prodhimi ditor, `C` konsumi ditor dhe `D` mungesa e parashikuar. Në demonstrim, `S_sigurise = 2*C` dhe `H = 7`. `S_H` mund të jetë negativ: ai është **deficit teorik**, jo stok fizik negativ. Llogariten edhe koha deri nën rezervë dhe koha deri në shterim. Për një planet që është ende mbi rezervë, plani duhet të mbërrijë para rënies nën rezervë; për një planet tashmë nën rezervë, para shterimit fizik. Dërgesat që kalojnë horizontin nuk pranohen. Furnizuesi nuk mund të dërgojë prodhim të ardhshëm si stok të sotëm.

### 4.4. Knapsack 0/1 — **implementuar**
$$
\max\sum_{i=1}^{n}v_i x_i \quad

\text{me kushtin}\quad \sum_{i=1}^{n}c_i x_i\le B,

\quad x_i\in\{0,1\}
$$
`B` është buxheti, `c_i` kostoja e plotë e projektit dhe `v_i` vlera e tij. Implementimi përdor tabelë DP dydimensionale dhe rindërton listën e projekteve të zgjedhura. Vlera e secilit projekt llogaritet paraprakisht nga ndikimi në resurse, popullsi, energji dhe rëndësi strategjike; një projekt mund të zgjidhet vetëm një herë. Kostoja e çdo projekti dhe buxheti janë numra të plotë.

### 4.5. Misionet, prioriteti dhe koha — **implementuar në Fazën 5**
Në fillim të planifikimit (`oraAktuale = 0`), misionet mund të renditen sipas heuristikës:
$$
Priority(m)=\frac{Importance(m)}{\max(1,DeadlineHours(m)-0)}
$$
`Importance(m)` është rëndësia strategjike e planetit marrës dhe `DeadlineHours(m)` afati në orë, i nxjerrë nga koha deri nën rezervë ose deri në shterim (brenda horizontit). Afatet që lidhen me pragun e rezervës ose shterimin janë **strikte**; mbërritja pikërisht në kufi nuk pranohet.

Për anijen `a` dhe misionin `m`, me rrugën e paracaktuar nga Faza 4:
$$
T(a,m)=\frac{\sum_{e\in route(m)}time(e)}{speed(a)},\qquad
Arrival=Departure+T(a,m)
$$
$$
OperatingCost(a,m)=T(a,m)\cdot costPerHour(a)
$$
Karburanti i kërkuar është **shuma e karburantit të skajeve** dhe nuk ndryshon me shpejtësinë në këtë model. Besueshmëria e raportuar është produkti i besueshmërisë së rrugës me atë të anijes, duke supozuar pavarësi. Anija duhet të ndodhet në origjinën e misionit kur është e lirë; pas një caktimi, pozicioni dhe karburanti përditësohen vetëm në gjendjen e brendshme të planifikuesit.

### 4.6. Rezervimi dhe planifikimi i misioneve të jashtme — **implementuar**
Për secilin resurs dhe planet burimor, kërkesa e jashtme pranohet për planifikim vetëm nëse:

\[
q_{k} \le S_{\text{real}}(p,r)-R_{\text{Faza4}}(p,r)-R_{\text{jashtme}}(p,r)
\]

Ku `q_k` është sasia e kërkesës, `S_real` stoku i regjistruar dhe `R` rezervimet e planit. Po ashtu kontrollohet kapaciteti i mbetur i çdo skaji të itinerarit. Kërkesat e rezervuara dërgohen te planifikuesi Greedy ekzistues, i cili merr vendimet për anije dhe afatet; rezervimi nuk përbën kryerje fizike. Ky proces është heuristik dhe varet nga rendi i kërkesave.

### 4.7. `CivilizationScore` — cilësia e planit (**implementuar**)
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

**Shembulli i verifikuar (`data/test5`, Java 25):** `69.02/100` para ngjarjes dhe `40.76/100` pas bllokimit të rrugës. Mungesa teorike ishte `840` njësi; para ngjarjes u planifikuan `575` dhe iu caktuan anije `560` njësive, ndërsa pas ngjarjes u planifikuan `507` dhe iu caktuan anije `257` njësive. Këto janë **kapacitete të planifikuara**, jo dërgesa të kryera. Shih `docs/CivilizationScore_Udhezime.md` për formulat e detajuara dhe pseudokodin.

## 5. Pseudokodi
### Dijkstra — **implementuar**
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

### Knapsack 0/1 me programim dinamik — **implementuar**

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

### Shpërndarja greedy — **implementuar në Fazën 4**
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

### Caktimi Greedy i misioneve — **implementuar në Fazën 5**
```text
kthe planet e Fazes 4 ne misione dhe valido rruget/rezervimet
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

### Kërkesat e jashtme — rezervimi pa dyfishim (**implementuar**)
```text
lexo kerkesat_misioneve.csv dhe valido secilën kërkesë
ruaj rezervimet e Fazës 4 për stokun dhe skajet
për çdo kërkesë të jashtme, sipas rendit të hyrjes:
    nëse nuk ka stok të lirë ose itinerar: shty kërkesën
    përndryshe nëse kapaciteti i rrugës nuk mjafton: shty kërkesën
    përndryshe: rezervo stokun dhe skajet; krijo mision të jashtëm
bashko misionet e jashtme me misionet e Fazës 4
ekzekuto Greedy ekzistues për caktimin e anijeve
```
Korrektësia e rezervimeve mbështetet te invariantet: sasia totale e rezervuar nga i njëjti stok nuk e tejkalon stokun e regjistruar dhe skajet nuk marrin rezervime mbi kapacitetin; kjo **nuk** garanton një renditje optimale të misioneve.

### `CivilizationScore` — vlerësimi i planit (**implementuar**)

```text
VleresimCivilizimi(graf, kandidatet, investimet, shperndarja, misionet):
    per cdo parashikim: regjistro mungesen sipas planetit dhe resursit
    per cdo transferim: regjistro sasine e planifikuar (jo te derguar)
    per cdo mision me anije te caktuar:
        regjistro sasine, distancen, karburantin, koston dhe riskun
        nese misioni i perket planeve te Fazes 4:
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

## 6. Ri-planifikimi selektiv dhe politika e invalidimit (Faza 6)
Qëllimi është të mos përsëriten kërkimet Dijkstra të ruajtura kur një ngjarje **nuk** ndikon në optimalitetin e tyre, duke ruajtur korrektësinë e planeve të resurseve dhe të anijeve.

**Strukturat kryesore:**

- `cacheRrugesh`: `(burim, destinacion, profil) → RezultatRruge`, përfshirë përgjigjet pa rrugë.
- `perdoruesitESkajit`: `ID e skajit → kërkesat e ruajtura që e përdorin`, për identifikim selektiv.
- Kontrolli i varësive të resurseve, rezervimeve dhe anijeve bëhet te `RiplanifikimSelektiv`, jo me një indeks të pavarur të çdo misioni.

| Ngjarja | Cache-i | Rillogaritja e planit |
|---|---|---|
| Rruga bllokohet / kostoja rritet | Invalidim selektiv i kërkesave që përdorin skajin | Fazat 4–5 vetëm nëse preket realizueshmëria / plani |
| Kostoja ulet, rruga hapet ose shtohet lidhje aktive | Invalidim global | Rishikohen Fazat 4–5 |
| Ndryshon kapaciteti / koha e skajit | Invalidim sipas rastit; kontroll i veçantë i kufizimeve | Ri-ekzekutohen fazat e prekura sipas realizueshmërisë |
| Prishet anije e caktuar | Nuk invalidohet rrugëtimi | Rillogaritet Faza 5; ruhet Faza 4 |
| Ndryshon prodhimi i resursit | Nuk invalidohet rrugëtimi | Rillogariten Fazat 4–5 |

**Argument i shkurtër korrektësie:** nëse një skaj bllokohet ose shtrenjtohet dhe rruga optimale e ruajtur nuk e përdorte atë skaj, ajo ruan të njëjtën kosto dhe asnjë alternativë nuk bëhet më e lirë vetëm prej atij ndryshimi. Prandaj mund të mbahet në cache. Në të kundërt, një skaj i shtuar ose me kosto më të ulët mund të krijojë një rrugë më të mirë edhe për kërkesat që nuk e përdornin më parë; ndaj kërkohet invalidim global. Ky arsyetim supozon peshat jonegative të Dijkstra, formulën fikse të kostos dhe ngjarjet e trajtuara njëra pas tjetrës.

**Pseudokodi:**

```text
per cdo ngjarje:
    valido ngjarjen dhe krijo kopjen e gjendjes
    nese ngjarja mund te krijoje rruge me kosto me te ulet:
        invalido globalisht cache-in
    ndryshe nese nje skaj ndryshon ne menyre kufizuese:
        invalido kerkesat e ruajtura qe e perdorin

    nese preken transferimet ose kufizimet e perbashketa:
        rillogarit Fazen 4 dhe Fazen 5 nga gjendja e re
    ndryshe nese preket anije e caktuar:
        rillogarit vetem Fazen 5

    nese llogaritjet kalojne: aktivizo gjendjen e re
    ndryshe: ruaj gjendjen e meparshme
```

Rrugët e ruajtura **nuk garantojnë** stok, kapacitet rruge, karburant ose afat. Për këto, Fazat 4–5 kontrollohen sërish. Dërgesat mbeten orare të propozuara. Hyrja e një misioni të ri urgjent të pavarur nga transferimet e Fazës 4 **nuk është implementuar**.

## 7. Kompleksiteti teorik
| Pjesa | Koha në rastin më të keq | Hapësira | Statusi |
|---|---|---|---|
| Grafi me lista fqinjësie | Ndërtimi `O(V + E)` | `O(V + E)` | Implementuar |
| Dijkstra me `PriorityQueue` dhe hyrje të dyfishta | `O((V + E) log(V + E))` | `O(V + E)` shtesë | Implementuar |
| Parashikimi për `P` regjistrime resursesh | `O(P)` | `O(P)` për rezultatet | **Implementuar (Faza 4)** |
| Greedy për resurse (përfshin Dijkstra) | `O(P + Q log Q + T(V+E+P) + K(V+E)log(V+E))`, kufi konservativ | `O(P+V+E+L)` për strukturat dhe rezultatet, pa përfshirë përmbajtjen e çdo rruge të ruajtur | **Implementuar (Faza 4)** |
| Knapsack DP dydimensional | `O(nB)` | `O(nB)` | **Implementuar** |
| Greedy për misionet (duke përfshirë kontrollin e magazinës) | `O(E + R + M log M + M² A log M)` kufi konservativ | `O(E + R + M + A)` shtesë | **Implementuar (Faza 5)** |
| Cache i Fazës 6: `hit` / `miss` | Mesatarisht `O(1)` / `O((V+E) log(V+E))` + indeksimi i rrugës | `O(C+L_c)` për cache/indeks, plus rezultatet | **Implementuar** |
| Invalidimi selektiv / global | Mesatarisht `O(k+L_k)` / konservativisht `O(C+L_c)` | Nuk shton hapësirë asimptotike mbi cache-in | **Implementuar** |
| Ri-planifikimi i Fazës 6 | Kopja `O(V+E+P)`, invalidimi dhe kostoja e plotë e Fazës 4/5 kur thirren | Kopja `O(V+E+P)` + struktura e fazave | **Implementuar** |
| Leximi i `K` kërkesave të jashtme nga CSV | `O(K)` me kërkime mesatare në harta hash | `O(K)` për kërkesat dhe ID-të | **Implementuar** |
| Rezervimi i misioneve të jashtme | Deri `O(K(V+E)log(V+E) + K(E+P))` si kufi konservativ për Dijkstra dhe kontrollin e rezervimeve; plus planifikimi Greedy i misioneve | `O(K+V+E+P)` pa numëruar rrugët e ruajtura dhe strukturat e Greedy | **Implementuar; matje Large ende mungojnë** |
| `CivilizationScore` (mesatarisht, me harta hash) | `O(V+E+P+T+M+I+L_r)` | `O(V+E+P+T+M)` shtesë | **Implementuar** |

`K` në rreshtin e rezervimeve të jashtme nënkupton numrin e kërkesave CSV; kompleksiteti është një kufi i sipërm konservativ dhe nuk përfshin në mënyrë të fshehur koston e Greedy të anijeve. Në rreshtin për Fazën 4, `K` nënkupton kërkimet Dijkstra, siç përkufizohet më poshtë.

`C`: çelësa të ndryshëm në cache; `L_c`: numri total i skajeve të rrugëve të ruajtura; `k`: kërkesat e invaliduara; `L_k`: skajet e këtyre rrugëve. `V`: planetë; `E`: skaje; `P`: regjistrime resursesh; `Q`: nevoja me mungesë; `T`: raunde të përpunimit për këto nevoja; `K`: kërkime Dijkstra; `L`: numri i planeve transferimi (për Fazën 4); `R`: shuma e skajeve të rrugëve të planeve (për Fazën 5); `n`: projekte; `B`: buxhet i plotë; `M`: misione; `A`: anije. Për greedy, kufiri i mësipërm përfshin skanimin e furnizuesve dhe rindërtimin e grafit të filtruar; rrugët e ruajtura mund të shtojnë deri `O(L(V+E))` hapësirë në një kufi shumë konservativ. **Kostoja e Dijkstra është përfshirë, jo fshehur.** Për `CivilizationScore`, `T` është numri i transferimeve, `I` kandidatët e infrastrukturës dhe `L_r` shuma e gjatësive të rrugëve të caktuara. Kompleksiteti mesatar mbështetet te operacionet me kosto mesatare `O(1)` të `HashMap`/`HashSet`; nuk është garanci për hash collisions në rastin më të keq. Kontrolli i magazinës në Fazën 5 mund të analizojë deri në `M` mbërritje të tjera dhe t’i rendisë për çdo kandidat anije; prej këtej vjen faktori `M² A log M`. Matjet e kohës nuk përcaktojnë kompleksitetin teorik.

**Knapsack** është NP-hard në formulimin e përgjithshëm, ndërsa DP `O(nB)` është pseudo-polinomial. Caktimi i kombinuar i misioneve/anijeve me afate dhe kapacitete mund të jetë kombinatorikisht i vështirë; për këtë përdoret një heuristikë greedy dhe nuk pretendohet optimum global.

**Faza 8 — përpunimi kronologjik:** Për `N` ngjarje, leximi dhe renditja stabile kërkojnë `O(N log N)` kohë dhe `O(N)` hapësirë. Përpunimi i ngjarjeve shton koston e algoritmeve ekzistuese të ri-planifikimit; kjo kosto nuk është konstante dhe varet nga ndryshimet, grafi, resurset, anijet dhe misionet.

**Faza 9 — simulimi i ekzekutimit:** Për `M` caktime, `R` regjistrime resursesh dhe `A` anije, ndërtimi i gjendjes kërkon `O(R+A+M)`, renditja e deri `2M` veprimeve kërkon `O(M log M)`, ndërsa përpunimi `O(M)` në rastin mesatar me `HashMap`. Gjithsej: **`O(R+A+M log M)` kohë** dhe **`O(R+A+M)` hapësirë**. Operacionet hash konsiderohen `O(1)` mesatarisht, jo në rastin më të keq.

**Faza 10 — pasiguria:** Gjenerimi i ndikimeve për `M` misione kërkon `O(M)` kohë dhe hapësirë; simulimi ruan renditjen e deri `2M` veprimeve me `O(M log M)` kohë dhe `O(M+A+R)` hapësirë për `A` anije dhe `R` regjistrime resursesh, me supozimin e operacioneve hash mesatarisht `O(1)`.

**Faza 11 — ndryshimi dhe shtimi i nyjeve:** Kopjimi i grafit në `MenaxhimVendndodhjesh` kërkon `O(V+E+P+E_r+P_r)` kohë dhe hapësirë për `V` nyje, `E` rrugë, `P` regjistrime resursesh dhe `E_r`/`P_r` lidhjet/resurset e reja (me supozimin e operacioneve të hartave mesatarisht `O(1)`). Shtimi i vendndodhjes përfshin edhe koston e ri-planifikimit të Fazave 4–5, e cila **nuk** është konstante; ndryshimi i popullsisë nuk i thërret këta algoritme. Klasifikimi kërkon `O(V)` hapësirë dhe kërkimi i tipit është mesatarisht `O(1)` me `HashMap`.

## 8. Supozimet dhe kufizimet
- Grafi është i drejtuar. Rrugët e bllokuara ruhen në të dhëna, por nuk përdoren nga Dijkstra.

- Distanca matet në njësi galaktike, koha në orë, karburanti në njësi të përcaktuara nga dataset-i.

- Rreziku dhe besueshmëria janë në `[0,1]`. Produkti i besueshmërive supozon pavarësi të dështimeve.

- Dijkstra i Fazës 2 optimizon koston e rrugës pa kufizime të stokut ose të anijes. Në Fazën 4 kontrollohen stoku, kapacitetet dhe koha e mbërritjes së planeve paraprake; në Fazën 5 kontrollohen kapaciteti, karburanti, pozicioni, disponueshmëria dhe afati i anijes. **Rruga më e lirë nuk është domosdoshmërisht dërgesë e realizueshme.**

- Modeli fillestar i resurseve përdor `USHQIM` dhe `ENERGJI`; shpërndarja e Fazës 4 trajton të dyja llojet dhe i rezervon kapacitetet e përbashkëta të rrugëve pa dyfishim.

- Parashikimi i Fazës 4 supozon prodhim/konsum ditorë konstantë ndërmjet ngjarjeve dhe nuk përdor prodhimin e ardhshëm si stok fizik sot. Planet e Fazës 4 supozojnë nisje në `t=0`; Faza 5 llogarit nisjet dhe mbërritjet e anijeve, pa ndryshuar stokun fizik ose rezervimet e Fazës 4.

- `LexuesIDhenave` lexon CSV të thjeshta; nuk mbështet ende fusha me presje të futura brenda thonjëzave.

- Kërkesat e jashtme kërkojnë stok ekzistues dhe rezervohen në mënyrë konservative; nuk ka rifreskim dinamik të rezervimeve pas shtyrjes, ose kolonë eksplicite prioriteti në CSV. Misionet urgjente të shtuara përmes API-së rishqyrtojnë flotën e përbashkët, pa rivlerësuar Fazën 4.

- `CivilizationScore` mat cilësinë e planit, jo normën faktike të mbijetesës, suksesin e misioneve, progresin shkencor ose zgjerimin territorial. Peshat dhe referencat e penaliteteve janë supozime të deklaruara të këtij modeli; krahasimet kanë kuptim vetëm nëse ruhen të njëjtat parametra.

- Versioni aktual ka caktim paraprak të anijeve, **ri-planifikim pas ngjarjeve në Fazën 6** dhe **simulim të një plani statik në Fazat 9–10 (determinist ose me pasiguri)**, por **jo simulim të integruar të gjithë civilizimit me ngjarje gjatë ekzekutimit**. Cache-i kursen disa kërkime rrugësh, ndërsa planet me kufizime të përbashkëta rillogariten sipas nevojës. Greedy nuk ndan misione, nuk dërgon anije bosh drejt origjinës dhe nuk garanton optimum global. Knapsack zgjedh projekte infrastrukturore, por ndikimi i tyre në prodhimin e resurseve ende nuk aplikohet në simulim.

## 9. Formati i të dhënave (aktual)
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

Skedari përmban 7 anije. `shpejtesia` është faktor ndaj kohës bazë (p.sh. `2.0` e përgjysmon kohën); `resursetLejuara` ndan llojet me `|`. Misionet krijohen nga planet e Fazës 4 dhe, kur ekziston `kerkesat_misioneve.csv`, shtohen edhe kërkesat e jashtme duke respektuar rezervimet; rezultatet shkruhen në CSV. Ngjarjet e Fazës 6 krijohen në kodin e demonstrimit; **nuk ka CSV hyrëse të pavarur për ngjarjet**.

**Ngjarjet kohore (Faza 8)** ruhen veçmas nga të dhënat bazë të galaktikës te `data/shembuj/ngjarjet_kohore.csv`:

```csv
ora,tipi,parametra
2,PRISH_ANIJE,1
4,NDRYSHO_PRODHIM,1:USHQIM:1
6,MISION_URGJENT,88:1:2:USHQIM:1:24:10
```

Për `MISION_URGJENT`, parametrat janë `id:nga:te:lloji:sasia:afatiOre:rendesia`. Orët duhet të jenë numra jonegativë të fundëm. Ngjarjet e ndryshimit të grafit ose flotës përdorin validimet ekzistuese gjatë zbatimit.

## 10. Dataset-et dhe riprodhueshmëria
| Dataset-i | Planetë | Rrugë | Kërkesa sintetike misioni | Anije | Projekte | Statusi |
|---|---:|---:|---:|---:|---:|---|
| `test5` | 5 | 8 | 7 plane misioni nga Faza 4 | 7 | 6 | Teste dhe integrim |
| Small | 100 | 500 | 50 | 40 | 30 | **Gjeneruar dhe matur** |
| Medium | 1,000 | 10,000 | 500 | 200 | 100 | **Gjeneruar dhe matur** (rrugë, Knapsack, cache) |
| Large | 10,000 | 100,000 | 5,000 | 500 | 200 | **Gjeneruar dhe matur për Dijkstra, cache dhe Java heap**; jo integrim i plotë |
| Extreme | 100,000 | 1,000,000 | 50,000 | 800 | 300 | Opsional; **nuk është ekzekutuar në këtë seri** |

Gjeneratori Python përdor **seed `2026`** dhe krijon një cikël të orientuar aktiv për lidhshmëri, me skaje të tjera shtesë; testet kontrollojnë determinueshmërinë dhe strukturën. `kerkesat_misioneve.csv` përmban kërkesa **sintetike** që tashmë mund të lexohen nga `LexuesKerkesashMisioni` dhe integrohen në `Main.java`; kjo nuk përbën provë të benchmark-ut të plotë në Large/Extreme. Integrimi i Fazave 4–5 matet në `data/test5` dhe `data/small`, jo në `data/medium` (kufiri i implementimit: deri në 200 planetë).

Komandat për gjenerimin opsional të dataset-eve të tjera:

```bat
python scripts\gjenero_dataset.py large --seed 2026
python scripts\gjenero_dataset.py extreme --seed 2026
```

Dataset-i **Large** është gjeneruar dhe testuar në Windows me seed `2026` për 40 kërkesa rrugësh; **Extreme** mbetet i paekzekutuar. Gjenerimi i kërkesave sintetike nuk nënkupton se ato janë përmbushur: leximi dhe planifikimi janë implementuar, por ekzekutimi fizik dhe matjet e plota në Large/Extreme mungojnë.

## 11. Eksperimentet
### 11.1. Rezultate funksionale që janë verifikuar
| Kërkesa | Profili | Rruga e gjetur | Kosto | Nyje të eksploruara |
|---|---|---|---:|---:|
| 1 → 5 | `FURNIZIM` | 1 → 3 → 5 | 1.0760 | 5 |
| 4 → 1 | `NORMAL` | 4 → 5 → 1 | 1.0440 | 3 |
| 2 → 4 | `EMERGJENCE` | 2 → 3 → 4 | 0.6790 | 3 |

Rruga direkte **2 → 4** është e bllokuar, prandaj Dijkstra zgjedh një rrugë alternative. Për kërkesën **1 → 5**, distanca totale është `12`, koha `14` orë, karburanti `19` njësi dhe besueshmëria e llogaritur `0.8460` nën supozimin e pavarësisë.

Në ekzekutimet fillestare në Windows u regjistruan rreth **10–13 ms për kërkim**, por këto janë **matje individuale**, jo krahasime statistikore ose prova të shkallëzueshmërisë. Benchmark-et e Fazës 7 janë kryer më pas në seri të përsëritura; shih seksionin 11.6. Matjet individuale të mëparshme ruhen vetëm si referencë historike.

### 11.2. Knapsack DP kundrejt Greedy — rezultatet e Fazës 3

| Buxheti | DP: projekte | DP: pikë | Greedy: projekte | Greedy: pikë | Diferenca |
|---:|---|---:|---|---:|---:|
| 100 | 1, 3, 6 | 148.0 | 3, 2, 4 | 146.0 | +2.0 |
| 70 | 1, 2 | 106.0 | 3, 4 | 100.0 | +6.0 |

Të dy algoritmet respektojnë buxhetin. **DP është optimal për këtë model të Knapsack 0/1**, ndërsa Greedy sipas raportit vlerë/kosto nuk garanton optimalitet. Në Fazën 3 kaluan **22/22 teste**; përfshihet kontrolli i DP me kërkim shterues (*brute force*) në 50 raste të vogla me `seed = 2026`.

Matje individuale me buxhet 100: DP `1.946 ms`, Greedy `11.736 ms`; me buxhet 70: DP `1.937 ms`, Greedy `12.658 ms`. Këto janë **ekzekutime fillestare**, jo provë se DP është përgjithësisht më i shpejtë se Greedy.

### 11.3. Greedy i resurseve — rezultatet funksionale të Fazës 4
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

Të dy variantet planifikojnë `575/840 ≈ 68.45%` të mungesave të parashikuara. Urgjenca ndryshon renditjen dhe shpërndarjen sipas planetëve, por **nuk rrit sasinë totale** në këtë dataset. Varianti me urgjencë kryen **3 kërkime Dijkstra më shumë**, pa qenë kjo provë për kohën e përgjithshme. `testo_faza4.bat` kaloi **34/34 teste në Windows**, përfshirë rastet kufitare të stokut, kapacitetit, drejtimit të rrugëve dhe afateve. Këto janë rezultate funksionale, jo eksperimente performance.

### 11.4. Greedy për misionet — rezultatet funksionale të Fazës 5
Për `data/test5/`, me 7 anije, horizont 7 ditë dhe rezervë 2 ditë konsumi, Faza 5 përdori **7 plane me urgjencë nga Faza 4** (575 njësi):

| Matja | `RADHE` | `PRIORITET` |
|---|---:|---:|
| Misione gjithsej | 7 | 7 |
| Misione `CAKTUAR` | 5 | 5 |
| Misione `SHTYRE` | 2 | 2 |
| Njësi me anije të caktuar | 560 | 560 |
| Njësi të shtyra | 15 | 15 |

Të dyja variantet caktuan **560/575 ≈ 97.39%** të sasisë së planifikuar nga Faza 4, jo të mungesës së përgjithshme në galaktikë. Dy misionet e shtyra janë transferimet `1 → 4, ENERGJI, 2 njësi` dhe `5 → 4, ENERGJI, 13 njësi`. Në demonstrim variantet dhanë të njëjtin rezultat; **një test konkurrimi për të njëjtën anije** verifikon që prioritizimi mund ta ndryshojë vendimin.

`testo_faza5.bat` kaloi **58/58 teste në Windows me Java 25**, përfshirë afatet strikte, mungesën e anijes në origjinë, ngarkesën, karburantin, misionet zinxhir, magazinën në orën reale të mbërritjes dhe rastet e pavlefshme CSV. Këto janë **teste funksionale në shembuj të vegjël**, jo benchmark. Statusi `CAKTUAR` është orar i propozuar, jo mision i kryer.

### 11.5. Ngjarjet dhe cache-i — rezultatet funksionale të Fazës 6
Demonstrimi përdor `data/test5/` dhe **10 kërkesa rrugësh të ruajtura**. Para ngjarjeve, Faza 4 planifikon **575 njësi** dhe Faza 5 cakton anije për **560 njësi**. Ngjarjet më poshtë ekzekutohen **në rendin e dhënë**, prandaj sasitë pas secilës ngjarje nuk janë skenarë të pavarur.

| Ngjarja | Invalidimi | Dijkstra selektiv / nga zero | Nyje selektive / nga zero | Sasi e caktuar para → pas |
|---|---|---:|---:|---:|
| Bllokimi i rrugës 5 | Selektiv, 4 nga 10 kërkesa | 4 / 10 | 16 / 32 | 560 → 225 |
| Hapja e rrugës 4 | Global, 10 nga 10 | 10 / 10 | 34 / 34 | 225 → 405 |
| Prishja e anijes 1 | Pa invalidim | 0 / 10 | 0 / 34 | 405 → 225 |
| Ndryshimi i prodhimit | Pa invalidim | 0 / 10 | 0 / 34 | 225 → 235 |

Për bllokimin, janë kryer **60% më pak kërkime Dijkstra** dhe janë eksploruar **50% më pak nyje** në grupin e kërkesave të cache-it. Kjo **nuk** do të thotë ulje 60% e kohës së të gjithë planifikimit, sepse Fazat 4–5 mund të rillogariten plotësisht. Invalidimi global me 10 kërkime tregon një rast ku cache-i nuk kursen kërkime. Në testet automatike, **80 skenarë me seed 2026** verifikuan përputhjen e cache-it me Dijkstra nga zero për **60 kërkesa për skenar**. U verifikua gjithashtu përputhja e planeve të Fazave 4–5 me rillogaritjen e plotë për ngjarjet e testuara.

`testo_faza6.bat` kaloi **73/73 teste të Fazës 6** dhe regresionin për të gjitha Fazat 1–6, **210/210** në Windows me Java 25. Rezultatet ruhen te `rezultate/faza6_ngjarje.csv`; kohët e demonstrimit nuk janë benchmark përfundimtar. Statuset `CAKTUAR` janë orare të propozuara.

### 11.6. Matjet e Fazës 7 – rezultate reale në Windows (20.11.2026)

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

**Integrimi Faza 4 dhe Faza 5**

| Dataset | Resurse bazë | Resurse me urgjencë | Njësi të planifikuara (të dyja) | Misione sipas radhës | Misione me prioritet | Njësi të caktuara: radhë / prioritet |
|---|---:|---:|---:|---:|---:|---:|
| `test5` | 1.193 ms | 1.303 ms | 575 | 0.337 ms | 0.378 ms | 560 / 560 |
| Small | 68.916 ms | 66.339 ms | 2998 | 0.821 ms | 1.002 ms | 787 / 886 |

Në Small, prioritizimi i misioneve caktoi **99 njësi më shumë** se renditja bazë (886 kundrejt 787, rreth **12.6%** mbi variantin bazë). Të dy Greedy të resurseve planifikuan të njëjtën sasi totale (2998), edhe pse renditja mund të ndikojë shpërndarjen. Këto janë **plane dhe orare paraprake**, jo dërgesa fizike. Në `test5` rezultati i misioneve ishte 560 njësi për të dy variantet; prandaj nuk ka garanci për përmirësim në çdo dataset.

**Artefaktet e krijuara:** `rezultate/faza7_matje.csv` (matje të veçanta), `docs/rezultate/faza7_permbledhje.csv` (20 grupe medianash), `docs/grafike/faza7_*.png` (10 grafikë). Skripti `eksperimente_faza7.bat` e fshin CSV-n e matjeve para serisë së re. `heapPerdorurByte` paraqet memorien e përdorur në çastin e regjistrimit, **jo memorien pik**; nga logu i terminalit nuk mund të nxirren përfundime të verifikuara për pikun e memories.

**Kufijtë e kësaj serie Small/Medium:** rezultatet e mësipërme nuk përfshijnë Large; testimi Large është dokumentuar veçmas në seksionin 11.7. Misionet sintetike nuk trajtohen si misione të ekzekutuara; nuk matet kostoja totale e mbushjes fillestare të cache-it ose e sistemit të plotë. Për riprodhueshmërinë duhen ruajtur CSV-të dhe specifikimet e CPU/RAM/JVM. Shih `docs/Faza7_Udhezime.md`.

### 11.7. Eksperimentet Large dhe memoria Java heap – rezultate në Windows (21.11.2026)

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

**Artefaktet e krijuara:** `rezultate/large_matje.csv`, `rezultate/large_memorie.csv`, `docs/rezultate/large_permbledhje.csv`, `docs/grafike/large_rruge_koha.png` dhe `docs/grafike/large_cache_koha.png`. Ekzekutimi riprodhohet me `.\eksperimente_large.bat` në Windows; hollësitë metodologjike janë në `docs/Large_Memorie_Udhezime.md`.

**Kufizime:** Në Large janë matur Dijkstra, cache-i dhe Java heap, **jo** planifikimi i plotë i resurseve, misioneve dhe infrastrukturës. Dataset-i Extreme nuk është testuar. Rezultatet varen nga grafi dhe grupi i kërkesave të gjeneruara; pesë përsëritje nuk justifikojnë një garanci universale performance.

### 11.8. `CivilizationScore` — demonstrim i cilësisë së planit (21.11.2026)

Në Windows me **Java 25**, skripti `testo_civilization_score.bat` kaloi **310/310 teste** (41 teste të reja për komponentin e pikëzimit). Në `data/test5` u krahasua plani fillestar me planin pas ngjarjes demonstrative `BLLOKO_RRUGE`.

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

## 12. Struktura aktuale e projektit

```text
ChronosNexus/
├── README.md
├── .gitignore
├── src/
│   ├── Main.java                 # pika hyrëse e integruar
│   ├── Faza1Main.java
│   ├── Faza2Main.java
│   ├── Faza3Main.java
│   ├── Faza4Main.java
│   ├── Faza5Main.java
│   ├── Faza6Main.java
│   ├── Faza7Main.java
│   ├── Faza8Main.java
│   ├── Faza9Main.java
│   ├── Faza10Main.java
│   ├── Faza11Main.java
│   ├── PergatitjeDemonstrimi.java
│   ├── MatjeMemorieLarge.java
│   ├── model/
│   │   ├── Planet.java
│   │   ├── Rruge.java
│   │   ├── ResursPlanet.java
│   │   ├── Infrastrukture.java
│   │   ├── ParashikimResursi.java
│   │   ├── PlanTransferimi.java
│   │   ├── Anije.java
│   │   ├── Mision.java
│   │   ├── KerkeseMisioni.java
│   │   ├── NgjarjeKohore.java
│   │   ├── CaktimMisioni.java
│   │   └── NgjarjeGalaktike.java
│   ├── graf/
│   │   ├── Graf.java
│   │   ├── LexuesIDhenave.java
│   │   ├── Dijkstra.java
│   │   └── RezultatRruge.java
│   └── algoritme/
│       ├── KostoRruges.java
│       ├── LexuesInfrastrukture.java
│       ├── KnapsackDP.java
│       ├── KnapsackGreedy.java
│       ├── RezultatKnapsack.java
│       ├── ParashikimResursesh.java
│       ├── ShperndarjeGreedy.java
│       ├── RezultatShperndarjeje.java
│       ├── LexuesAnijesh.java
│       ├── LexuesKerkesashMisioni.java
│       ├── LexuesNgjarjeshKohore.java
│       ├── ProcesuesNgjarjeshKohore.java
│       ├── PlanifikimMisioneve.java
│       ├── RezultatMisioneve.java
│       ├── VleresimCivilizimi.java
│       ├── RezultatCivilizimi.java
│       ├── NdikimPasigurie.java
│       ├── PasiguriMisioneve.java
│       ├── SimulimEkzekutimi.java
│       ├── RezultatEkzekutimi.java
│       ├── MenaxhimVendndodhjesh.java
│       ├── CacheRrugesh.java
│       ├── RiplanifikimSelektiv.java
│       └── DijkstraEksperimental.java
├── data/
│   ├── shembuj/
│   │   └── ngjarjet_kohore.csv
│   └── test5/
│       ├── planetet.csv
│       ├── rruget.csv
│       ├── resurset.csv
│       ├── infrastruktura.csv
│       └── anijet.csv
├── tests/
│   ├── TestFaza1.java
│   ├── TestFaza2.java
│   ├── TestFaza3.java
│   ├── TestFaza4.java
│   ├── TestFaza5.java
│   ├── TestFaza6.java
│   ├── TestFaza7.java
│   ├── TestIntegrimFinal.java
│   ├── TestCivilizationScore.java
│   ├── TestMisioneJashtme.java
│   ├── TestNgjarjeKohore.java
│   ├── TestSimulimEkzekutimi.java
│   ├── TestPasiguriMisioneve.java
│   ├── TestPergatitjeDemonstrimi.java
│   └── TestFaza11.java
├── kompilo.bat
├── testo_gjithcka.bat
├── testo_faza11.bat
├── testo_faza1.bat
├── testo_faza2.bat
├── testo_faza3.bat
├── testo_faza4.bat
├── testo_faza5.bat
├── testo_faza6.bat
├── testo_faza7.bat
├── eksperimente_faza7.bat
├── eksperimente_large.bat
├── testo_integrim_final.bat
├── testo_civilization_score.bat
├── testo_misionet_jashtme.bat
├── testo_ngjarje_kohore.bat
├── testo_simulim_ekzekutimi.bat
├── testo_pasiguri_misioneve.bat
├── scripts/
│   ├── gjenero_dataset.py
│   ├── grafike_faza7.py
│   ├── permbledh_large.py
│   └── testo_gjenerim.py
├── docs/
│   ├── Faza4_Udhezime.md
│   ├── Faza5_Udhezime.md
│   ├── Faza6_Udhezime.md
│   ├── Faza7_Udhezime.md
│   ├── IntegrimFinal_Udhezime.md
│   ├── Large_Memorie_Udhezime.md
│   ├── CivilizationScore_Udhezime.md
│   ├── MisionetJashtme_Udhezime.md
│   ├── NgjarjetKohore_Udhezime.md
│   ├── SimulimEkzekutimi_Udhezime.md
│   ├── PasiguriMisioneve_Udhezime.md
│   ├── PastrimKodi_Udhezime.md
│   ├── Faza11_Udhezime.md
│   ├── grafike/                # 10 grafikë të Fazës 7
│   └── rezultate/              # përmbledhja CSV e Fazës 7
└── rezultate/                  # CSV-të e gjeneruara
```
`Main.java` është pika hyrëse e integruar dhe përfshin vlerësimin e planit; `Faza1Main.java` deri `Faza6Main.java` janë programe demonstrimi; `Faza7Main.java` shërben për benchmark-et, ndërsa `Faza8Main.java` demonstron ngjarjet e renditura kronologjikisht dhe `Faza9Main.java` demonstron ekzekutimin determinist të një plani statik, ndërsa `Faza10Main.java` demonstron variante me pasiguri. `Faza11Main.java` demonstron llojet e reja të nyjeve dhe ndryshimin e popullsisë; `PergatitjeDemonstrimi.java` ripërdoret nga Fazat 9–10. `MatjeMemorieLarge.java` mat Java heap në Large. Dosjet `data/small/`, `data/medium/` dhe `data/large/` u krijuan me gjeneratorin; Extreme mbetet i paekzekutuar; është i përfshirë në specifikimin e profesorit dhe kërkon vlerësim të veçantë.

## 13. Ekzekutimi dhe testet
**Kërkesat:** JDK 17 ose më i ri (testuar në Windows me Java 25), Python 3 për dataset-et dhe `matplotlib` për grafikët, Windows për skriptet `.bat`.

Hap terminalin në dosjen kryesore të projektit. Për kompilimin dhe regresionin e plotë përdor:

```bat
.\kompilo.bat
.\testo_gjithcka.bat
```

Për testet ose eksperimentet individuale mund të përdoren edhe:

```bat
.\testo_faza1.bat
.\testo_faza2.bat
.\testo_faza3.bat
.\testo_faza4.bat
.\testo_faza5.bat
.\testo_faza6.bat
.\testo_faza7.bat
.\eksperimente_faza7.bat
.\eksperimente_large.bat
.\testo_integrim_final.bat
.\testo_civilization_score.bat
.\testo_misionet_jashtme.bat
.\testo_ngjarje_kohore.bat
.\testo_simulim_ekzekutimi.bat
.\testo_pasiguri_misioneve.bat
.\testo_faza11.bat
```
**Rezultatet e paketës së mëparshme në Windows me Java 25 (`testo_civilization_score.bat`):** Fazat 1–6 `210/210`, Faza 7 Java `16/16`, Faza 7 Python `7/7`, integrimi final `36/36`, `CivilizationScore` `41/41`: **310/310 teste të kaluara**. `eksperimente_faza7.bat` përsërit regresionin, gjeneron Small/Medium, ekzekuton matjet, krijon 10 grafikë dhe përmbledh 20 grupe. Për gjenerimin e grafikëve kërkohet `matplotlib` (`python -m pip install matplotlib`).

**Testimi i shtesës së misioneve të jashtme në Windows (`testo_misionet_jashtme.bat`):** **14/14 teste të reja**, plus **58/58** për Fazën 5, **73/73** për Fazën 6, **36/36** për integrimin dhe **41/41** për `CivilizationScore`, pra **222/222 të ekzekutuara**. Historikisht ishin **310/310** teste; pas kësaj shtese nën-totali ishte **324**, ndërsa pas Fazës 8 totali ishte **343** (pas Fazës 9 **368**; pas Fazës 10 **402**). Skripti i misioneve të jashtme nuk i ekzekuton testet e Fazave 1–4 dhe Fazës 7. Ky dallim duhet ruajtur në interpretimin e raportit.

**Testimi i Fazës 8 në Windows (`testo_ngjarje_kohore.bat`):** **19/19** teste të reja, plus **14/14** misione të jashtme, **73/73** Faza 6, **36/36** integrimi final dhe **41/41** `CivilizationScore`, gjithsej **183/183** të ekzekutuara nga ky skript. Ky ekzekutim nuk përfshin Fazën 5, Fazat 1–4 ose Fazën 7. Totali pas Fazës 8 ishte **343** (= 310 historike + 14 misione të jashtme + 19 ngjarje kohore); pas Fazës 9 totali i pritshëm ishte **368**; pas Fazës 10 ishte **402**; më vonë u konfirmua ekzekutimi i plotë **428/428** pas Fazës 11.

**Testimi i Fazës 9 në Windows (`testo_simulim_ekzekutimi.bat`):** 25/25 teste të reja, plus 19/19 Faza 8, 14/14 misionet e jashtme, 58/58 Faza 5, 73/73 Faza 6, 36/36 integrimi dhe 41/41 `CivilizationScore`: **266/266 të ekzekutuara dhe të kaluara**. Skripti nuk përfshin Fazat 1–4 dhe Fazën 7. Totali i pritshëm i testeve të dallueshme të projektit pas Fazës 9 ishte **368** (= 310 historike + 14 + 19 + 25), **jo** një paketë e vetme prej 368 testesh të ekzekutuara së bashku.

**Testimi i Fazës 10 në Windows (`testo_pasiguri_misioneve.bat`):** 34/34 teste të reja, plus 25/25 Faza 9, 19/19 Faza 8, 14/14 misionet e jashtme, 58/58 Faza 5, 73/73 Faza 6, 36/36 integrimi dhe 41/41 `CivilizationScore`: **300/300 të ekzekutuara dhe të kaluara**. Ky skript nuk përfshin Fazat 1–4 dhe Fazën 7. Totali pas Fazës 10 ishte **402** (= 310 historike + 14 + 19 + 25 + 34), ndërsa ekzekutimi i plotë u konfirmua më vonë me **428/428** pas Fazës 11.

Demonstrimet e konfirmuara të Fazës 10:

```bat
java -cp out Faza10Main data\test5 168 2026 4
java -cp out Faza10Main data\test5 168 2027 8
```

Të dyja raportuan `PERFUNDUAR=4`, `DESHTUAR=1`, `SHTYRE=2`, `Dorezuar=337`, `Humbur=223`, `Karburant=40.00` dhe `Kosto=242.30`. Këto janë rezultate të dy skenarëve, jo statistika të një studimi me shumë përsëritje.

Demonstrimet e konfirmuara në Windows, pas kompilimit:

```bat
java -cp out Faza9Main data\test5 168
java -cp out Faza9Main data\test5 1
```

Në orën 168: 4 misione të përfunduara, 1 i dështuar dhe 2 të shtyra; 337 njësi të dorëzuara, 223 të humbura, 40.00 karburant dhe 242.30 kosto. Në orën 1: 5 misione në udhëtim dhe 0 njësi të dorëzuara. Kjo mat vetëm një plan statik të simuluar, jo ngjarje gjatë udhëtimit.

Demonstrimi i veçantë, pas kompilimit të Fazës 8:

```bat
java -cp out Faza8Main data\test5 data\shembuj\ngjarjet_kohore.csv 7
```

Komanda proceson tri ngjarje në orët 2, 4 dhe 6 dhe raporton përkatësisht 337, 194 dhe 193 njësi të caktuara. Ora është logjike dhe nuk nënkupton se transportet u kryen fizikisht.

`testo_integrim_final.bat` ekzekuton testet e mëparshme, testet e integrimit dhe demonstrimin e `Main.java`. `testo_civilization_score.bat` ekzekuton të njëjtat teste, më pas **41 testet shtesë** të pikëzimit; `Main.java` raporton `CivilizationScore` para dhe pas ngjarjes dhe shton statistikat e planit në `rezultate/integrim_final.csv`. Për ekzekutimin manual pas kompilimit:

```bat
java -cp out Main
java -cp out Main data\test5 7 2 100 pa
java -cp out Main data\test5 7 2 100 blloko:5
java -cp out Main data\test5 7 2 100 prish:1
```

Argumentet janë `[dosjaCSV] [horizontDite] [diteRezerve] [buxheti] [ngjarja]`; ngjarja mund të jetë `demo`, `pa`, `blloko:ID`, `hap:ID`, `prish:ID` ose `prodhim:ID:LLOJ:VLERE`. Shih `docs/IntegrimFinal_Udhezime.md` për formatin e plotë. Raporti gjenerohet në `rezultate/integrim_final.csv` dhe nuk paraqet dërgesa të realizuara.

Pas kompilimit të Fazës 2, kërkimet e rrugëve mund të ekzekutohen me:

```bat
java -cp out Faza2Main 1 5 FURNIZIM
java -cp out Faza2Main 4 1 NORMAL
java -cp out Faza2Main 2 4 EMERGJENCE
```
Argumentet janë `[nga] [te] [profili] [dosjaCSV - opsionale]`. Nëse mungon dosja e të dhënave, përdoret `data/test5`.

Demonstrimi i Fazës 11: `java -cp out Faza11Main data\test5`. Në Windows me Java 25, `kompilo.bat` dhe `testo_gjithcka.bat` përfunduan me sukses: **428/428** (përfshirë **21/21** testet e Fazës 11 dhe **5/5** testet e refaktorimit).

Skedari **`rezultate/faza2_rruge.csv` mbishkruhet pas çdo kërkimi** dhe përmban vetëm rezultatin e fundit. Pas Fazës 3 mund të ekzekutohen edhe `java -cp out Faza3Main 100` ose `java -cp out Faza3Main 70`; krahasimi ruhet te `rezultate/faza3_knapsack.csv`. Faza 4 demonstrohet me `java -cp out Faza4Main 7 2 data\test5` pas kompilimit; `rezultate/` merr edhe katër CSV të Fazës 4 (parashikimi, dy variantet e planeve dhe mungesat). Faza 5 demonstrohet me `java -cp out Faza5Main 7 2 data\test5` pas kompilimit; shton `rezultate/faza5_misione_radhe.csv` dhe `rezultate/faza5_misione_prioritet.csv`. Faza 6 demonstrohet me `java -cp out Faza6Main 7 2 data\test5` pas kompilimit; shton `rezultate/faza6_ngjarje.csv`. Këto CSV të Fazave 1–6 janë demonstrime. **Matjet eksperimentale** janë në `rezultate/faza7_matje.csv`, `docs/rezultate/faza7_permbledhje.csv` dhe `docs/grafike/`. Për Large, skripti `eksperimente_large.bat` gjeneron `rezultate/large_matje.csv`, `rezultate/large_memorie.csv`, `docs/rezultate/large_permbledhje.csv` dhe dy grafikë të veçantë; koha e rrugëve dhe cache-it nuk përfshin leximin e CSV-ve.

## 14. Statusi i implementimit

| Faza | Funksionaliteti kryesor | Testet |
|---|---|---:|
| 1 | Modelet e të dhënave, grafi i drejtuar, CSV dhe validimi | 9/9 |
| 2 | Kostoja e peshuar e rrugës dhe Dijkstra | 14/14 |
| 3 | Knapsack 0/1 me DP dhe krahasimi Greedy | 22/22 |
| 4 | Parashikimi dhe shpërndarja Greedy e resurseve | 34/34 |
| 5 | Misionet, anijet dhe caktimi Greedy | 58/58 |
| 6 | Ngjarjet dinamike, cache-i dhe ri-planifikimi selektiv | 73/73 |
| 7 | Testet Java/Python; benchmark-et Small, Medium dhe Large (rrugë/cache/memorie) | 23/23 |
| Integrimi final | `Main.java`, lidhja e fazave dhe ngjarjet dinamike | 36/36 |
| `CivilizationScore` | Pikëzimi i planit, statistikat dhe validimi i rezultateve | 41/41 |
| Misionet e jashtme | Leximi CSV, rezervimet, integrimi me Greedy dhe misionet urgjente | 14/14 |
| 8 | Ngjarjet nga CSV me orë logjike dhe ri-planifikimi pas tyre | 19/19 |
| 9 | Simulimi determinist i ekzekutimit të një plani statik | 25/25 |
| 10 | Pasiguria dhe dështimet e simuluara mbi Fazën 9 | 34/34 |
| Refaktorimi | Përgatitja e përbashkët për Fazat 9–10 dhe testimi qendror | 5/5 |
| 11 | Kolonitë, stacionet dhe ndryshimi i popullsisë | 21/21 |
| **Gjithsej të verifikuara në Windows** | **Testet Java dhe Python në një ekzekutim të plotë `testo_gjithcka.bat`** | **428/428** |

Eksperimentet Small/Medium përfshijnë 10 grafikë dhe 20 grupe përmbledhëse; Large ka dy grafikë dhe një raport të veçantë të memories. **Punë e pambuluar nga testimi aktual:** dataset-i Extreme, integrimi i plotë i resurseve/anijeve në Large dhe matja e maksimumit absolut/RSS të procesit. Integrimi funksional në `Main.java` është verifikuar në `test5`; nuk pretendohet ekzekutim i plotë në galaktika Large/Extreme.

## 15. Rezultatet, vështirësitë dhe përfundimet
**Rezultatet e konfirmuara:** Në testimin historik Fazat 1–7, integrimi final dhe `CivilizationScore` kaluan **310/310 teste** në Windows me Java 25 (përfshirë **36 teste të integrimit**). Dataset-et Small, Medium dhe Large u gjeneruan me seed `2026`. Në Medium, Dijkstra me ndalim të hershëm arriti medianë 41.410 ms kundrejt 70.662 ms pa ndalim; cache-i selektiv 2.474 ms kundrejt 39.417 ms nga zero. Në **Large**, Dijkstra me ndalim arriti **475.3304 ms** kundrejt **921.7208 ms** (1.94×), ndërsa cache-i selektiv **32.0952 ms** kundrejt **433.5051 ms** (13.51×) pas invalidimit të 2 nga 40 kërkesat e ruajtura. Piku i kampionuar i Java heap ishte **176.05 MiB**, me kufi të konfiguruar 2,048 MiB. Në Knapsack Medium, DP fitoi 2689.0 pikë kundrejt 2688.6 për Greedy, por mori më shumë kohë. Në integrimin Small, variantet e resurseve planifikuan nga 2998 njësi; prioriteti i misioneve caktoi 886 kundrejt 787 njësive sipas radhës. Demonstrimi i `Main.java` në `test5` kaloi nga 560 njësi me anije të caktuara në 257 pas bllokimit të një rruge. `CivilizationScore` i planit zbriti nga **69.02/100** në **40.76/100**, pa numëruar asnjë dërgesë si të realizuar.

**Interpretimi:** Përfitimi i cache-it vlen për ngjarjen dhe grupin e kërkesave të testuar me cache të ngrohtë, **jo** për kohën totale të ri-planifikimit të gjithë civilizimit. Knapsack DP është optimal vetëm për nënproblemin e projekteve të pavarura me buxhet të plotë; Greedy dhe koordinimi i misioneve nuk garantojnë optimum global. `CAKTUAR` është orar i propozuar, **jo** dërgesë e kryer. `CivilizationScore` është vlerësim i planit me pesha të përcaktuara në projekt; nuk është rezultat empirik i një simulimi ose pikëzim zyrtar i profesorit.

**Shtesa e misioneve të jashtme:** leximi i CSV-së, rezervimet pa dyfishim dhe integrimi me Greedy janë testuar në Windows: **14/14 teste të reja** dhe **222/222 në ekzekutimin e skriptit përkatës me regresion**. Kjo shtesë nuk është matur ende në ngarkesën e plotë Large ose Extreme dhe nuk simulon përfundimin fizik të misioneve.

**Faza 8 — ngjarjet kohore:** Në Windows me Java 25, **19/19** testet e reja kaluan; skripti ekzekutoi **183/183** teste duke përfshirë regresionet e përzgjedhura. Demonstrimi me tri ngjarje nga CSV raportoi 337, 194 dhe 193 njësi të caktuara pas secilës ngjarje dhe zero invalidime të cache-it të rrugëve. Këto rezultate përfaqësojnë ri-planifikim të caktimeve, jo rezultate fizike të misioneve. Totali i pritshëm pas Fazës 8 ishte **343**; pas Fazës 9 ishte **368** dhe pas Fazës 10 është **402**; më vonë u konfirmuan **428/428** së bashku pas Fazës 11.

**Vështirësitë dhe kufizimet:** Dataset-i **Extreme** nuk është matur; në Large janë matur vetëm rrugëtimi, cache-i dhe heap-i, jo i gjithë sistemi. `kerkesat_misioneve.csv` i dataset-eve sintetike lexohet nga shtesa e misioneve të jashtme dhe integrohet me planifikuesin ekzistues. Memoria heap e kampionuar nuk provon maksimumin absolut dhe nuk përfaqëson RAM-in total të procesit. Matjet janë nga pesë përsëritje dhe nuk lejojnë përgjithësime statistikore të forta. Cache-i i Fazës 6 nuk eliminon rillogaritjen e plotë të Fazave 4–5 kur ekzistojnë kufizime të përbashkëta; misionet urgjente mund të futen edhe në CSV-në e ngjarjeve të Fazës 8, por ora logjike nuk është simulim fizik i kohës. Integrimi në `Main.java` është testuar për funksionalitetin demonstrues në `test5`, jo si eksperiment shkallëzueshmërie.

**Faza 9 — rezultatet faktike të simulimit:** Në Windows me Java 25 kaluan 25/25 testet e reja dhe 266/266 testet e skriptit me regresion. Në `test5` deri në orën 168 përfunduan 4 misione, dështoi 1 dhe u shtynë 2; u dorëzuan 337 njësi dhe u humbën 223 sipas rregullit të magazinës së mbushur. Në orën 1 ishin 5 misione në udhëtim dhe nuk kishte dorëzime. Këto statistika të simuluara nuk janë zëvendësim i `CivilizationScore` të planit dhe nuk provojnë rezultate në Large/Extreme.


**Faza 10 — pasiguria e misioneve:** Në Windows me Java 25 kaluan **34/34 testet e reja** dhe **300/300 testet e skriptit me regresion**. Demonstrimet `seed=2026`, vonesë maksimale 4 orë, dhe `seed=2027`, vonesë maksimale 8 orë, dhanë secili 4 misione të përfunduara, 1 të dështuar, 2 të shtyra, 337 njësi të dorëzuara dhe 223 të humbura. Përfundimet nuk përgjithësohen pa eksperimente me shumë skenarë; modeli vazhdon të trajtojë një plan statik, pa ngjarje të Fazës 8 gjatë udhëtimit.


**Faza 11 dhe refaktorimi:** Refaktorimi i demonstrimeve kaloi 5/5 teste të reja dhe verifikimi i plotë në Windows arriti 407/407. Pas shtimit të kolonive, stacioneve dhe ndryshimit të popullsisë, 21/21 testet e Fazës 11 kaluan dhe regresioni i plotë arriti **428/428**. Demonstrimi `Faza11Main` raportoi 7 nyje, `1001=KOLONI`, `1002=STACION` dhe popullsinë 1300 për nyjën 1. Llojet e vendndodhjeve menaxhohen në memorie, jo në CSV; ndryshimi i popullsisë nuk modifikon automatikisht konsumin dhe ngjarjet e kësaj faze nuk integrohen ende në rrjedhën kohore.
