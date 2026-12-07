# ASAP — plan rada

Radni cilj je operativan AI MVP. Plan je izveden iz beleški `sept_3.pdf` (arhivirane, `docs/ARCHIVE.md`) i početnog projektnog izveštaja, uz izmene D-024/D-025 od 2026-10-06: klasterizacija, personalizacija, PCA, MMR i doteran UI neophodni su za prihvatanje MVP-a. Sve AI/statističke komponente zahtevaju notebook verifikaciju i stvarne rezultate za izveštaj (`docs/CURRENT_REQUIREMENTS.md`, `docs/NOTEBOOK_VALIDATION.md`). Stara granica 80/95% više nije kriterijum prihvatanja.

## Najnoviji zahtev i predaja sesije — D-024

- [x] Evidentirati novi obim i pripremiti predaju drugom agentu; bez promene aplikacije.
- [x] Predložiti sažet revidirani plan sa obaveznom klasterizacijom, personalizacijom, PCA, MMR, doteranim UI-em i notebook dokazima; tražiti odobrenje pre implementacije. (T-011 plan odobren 2026-10-06, D-026.)
- [ ] Posle završenog PoC/MVP-a zameniti samo skenerski deo: CNN treniran na dokumentovanom skupu EAN/UPC slika, TFLite na telefonu i ZXing/drugi dekoder ili posebno odobren end-to-end pristup. Google Code Scanner ostaje privremeno.
- [x] U revidiranom dizajnu dopuniti kanonske dijagrame klasterizacijom i kasnijom zamenom skenera. Prezentaciju ostaviti za kraj. (T-011/S1: arhitektura + novi cevovod preporuka; prezentacijski renderi odloženi.)

T-010/S1 je prihvaćen kao nacrt; T-009/S1 čeka prihvatanje. Detalji su u `docs/SESSION_HANDOFF.md`.

## T-012: dorade posle pregleda MVP-a (D-043) — završeno

Plan odobren 2026-11-29 (`docs/PLANS.md`); svaki podzadatak zahteva posebno odobrenje i pregled korisnika pre commit-a.

- [x] S0: čišćenje repozitorijuma u lokalni `.archive/` (`docs/ARCHIVE.md`).
- [x] S1: dokumentacija i dijagrami u planiranom konačnom stanju (bez `[...]` oznaka), dijagram slučajeva upotrebe i apstraktni dijagram raspoređivanja, `docs/USE_CASES.md`.
- [x] S2: merljivi kriterijumi uspeha (`docs/SUCCESS_CRITERIA.md`).
- [x] S3: automatski UI testovi na telefonu (Espresso + MockWebServer).
- [x] S4: ručni unos barkoda.
- [x] S5: pretraga po nazivu, u tri dela: S5a notebook 04, S5b backend, S5c aplikacija (jedno polje za barkod ili naziv; pretraga nije personalizovana).
- [x] S6: objašnjenje preporuke („zašto ovo“), u dva dela: S6a notebook 05 + backend, S6b aplikacija.
- [x] S7: povratna informacija sviđa mi se / ne sviđa mi se, u tri dela: S7a notebook 06, S7b backend + novi bundle, S7c aplikacija.
- [x] S8: „Dodaj u Open Food Facts“ za nepoznate proizvode.
- [ ] Kasnije: bogatiji detalji proizvoda po kategoriji (hrana, kozmetika, …) — rizično zbog nepoznate strukture podataka.

## Redosled do kraja (D-048, 2026-12-05)

1. Završiti T-012 (S7b, S7c, S8).
2. Vektorska baza i veći katalog; ponovo pokrenuti notebook-e i pregledati nazive tema (D-041).
3. Novi izveštaj na srpskom, od nule; CNN skener dobija jednu posebnu sekciju, prazno mesto dok se ne uradi.
4. Prezentacija i demo.
5. Deployment (najniži prioritet).

## T-014: novi izveštaj (LaTeX, po šablonu predmeta; posle T-013)

- [x] S1: kostur, naslovna strana, Izveštaji 1–3 (nacrt; izabrana puna verzija, jedan dokument `mihajlo-madic-2119-is-izvestaj-asap`).
- [ ] S2: Izveštaj 2 prerađen po beleškama korisnika (problem, rešenje, ciljne grupe i prednosti u pasusima, detaljan opis KAKO i ZAŠTO, CNN kao deo rešenja).
- [ ] S3: Izveštaj 3 — tehnologije u prozi sa dijagramima (izvor naveden), skupovi podataka detaljno, verovatno i izmereni rezultati. Nacrt napisan 2026-12-06 (≈ 7 strana, budžet celog izveštaja ≤ 35 strana), čeka pregled korisnika.
- [ ] S4: Izveštaj 4 — razvoj kroz vreme, promene odluka sa obrazloženjem (bez CNN-a). Nacrt napisan 2026-12-06, dorađen 2026-12-07 (slike faza, prvog AI MVP-a i ciklusa razvoja u TikZ-u, primer praga pretrage, tri snimka ekrana; izveštaj 33 strane), čeka pregled korisnika.
- [ ] S5: Izveštaj 5 — prezentacija: tokovi za live demo sa snimcima ekrana, objašnjenja na tehničkom, poslovnom i prodajnom nivou. Nacrt napisan 2026-12-07 (četiri toka, četiri snimka ekrana uključujući Google Code Scanner označen za zamenu CNN-om, upotrebljivost i vrednost aplikacije, provera funkcionalnosti i ograničenja; ≈ 2,5 strane), čeka pregled korisnika.
- [ ] S6: literatura i završni prolaz.

## T-015: CNN čitač barkoda iz gotovih BarBeR modela (D-048, tačka 6; plan u `docs/PLANS.md`)

- [x] C1: evaluacija u notebook-u 09 (podela identična BarBeR-ovoj, svaka slika samo za model koji je nije video). Izabran Zharkov 480 (184 KB) → ceo kadar, glasanje zxing-cpp + ZBar. Test: 87,3 % pročitano, 0,47 % pogrešno, 66 ms; cilj 95 % na BarBeR-u nije dostignut (i referentni YOLOv8m/RT-DETR ≈ 84 %).
- [x] C2: ONNX izvoz i Android čitač (CameraX, ONNX Runtime, zxing-cpp + ZBar glasanje, potvrda u 2 od 5 kadrova; GCS samo ako model ne može da se učita; D-054). 73 jedinična i 11 UI testova prolaze. Prvo skeniranje korisnika: 11 od 13 pokušaja potvrđeno (0,3–2,4 s), jedan proizvod nije pročitan ni u jednom kadru.
- [x] C3: merenje na telefonu, samo naš čitač (`-Pasap.cnnOnly=true`): 15–20 proizvoda, uspešnost i vreme do vrednosti (18/18, medijana 0,73 s).
- [x] Sveska 09b: dodatni dekoderi (OpenCV, podešavanja zxing-cpp, uvećani isečci) izmereni; ne ugrađuju se (više pogrešnih čitanja, +34 MB).
- [ ] C4: izveštaj (`sec:cnn`) i dokumentacija. Urađeno: `sec:cnn` (Izv 2) prepisan sa tabelom `tab:cnn`, Izv 3 (ONNX Runtime umesto TFLite, red u `tab:rezultati`), Izv 5 (testovi, ograničenje čitača), dijagrami komponenti i raspoređivanja. Ostaje: snimci ekrana skenera (uz odobrenje), naslovi slika u Izv 5, uklanjanje `\cnnhl`.

## T-013: vektorska baza i veći katalog — zatvoren 2026-12-05 (lean varijanta; proširenje ispod ostaje otvoreno)

- [x] S1: katalog 40k (+ Open Products Facts kao četvrti izvor), ponovo notebook-i 00–06 (k = 150, recency), paket `20261205-ed566a4c`.
- [x] S2: nazivi 150 kategorija odobreni (2026-12-05), paket `20261205-65f6b0dd`.
- [x] S3: pgvector u Docker-u kao prva faza pretrage, notebook 07 (K = 100), egzaktna pretraga ostaje referenca (D-051).
- [x] S4: ekran Analytics pregledan i sa 150 kategorija: podrazumevano samo korisnikove kategorije + 10 najvećih kao mehurići; "Show all" sve kao male tačke, preklopljene oznake se preskaču.
- [ ] Proširenje (ako ostane vremena, posle lean varijante): do ~100k, (pgvector vs Qdrant tek posle izveštaja, odluka korisnika 2026-12-05), istražiti još izvora (i scraping lokalnih marketa uz proveru uslova korišćenja).
- [x] Proširenje (urađeno 2026-12-06, D-053): 336 proizvoda (0,8 %) imali su naziv baze kao kategoriju (npr. "Open-beauty-facts") iz izvoza; očistiti u `catalog.py` (menja tekst za embedding, pa traži ponovno pokretanje notebook-a).
6. CNN/TFLite skener samo ako ostane vremena, pa popuniti njegovu sekciju izveštaja.

Bez testiranja sa korisnicima.

## T-011: AI MVP (D-026) — završeno

Plan je odobren 2026-10-06; svaki podzadatak zahteva posebno odobrenje. Detalji u `docs/PLANS.md`. Izveštaj se temeljno prerađuje posle MVP-a, zatim prezentacija.

- [x] S1: projektne odluke (skup podataka, embedding model, skladište, uloge klasterizacije/PCA/MMR, profil istorije, notebook matrica, UI pravac) — samo dokumentacija. (`docs/AI_MVP_DESIGN.md`, D-027; prihvaćeno 2026-10-06 uz D-028.)
- [x] S1a: tekst aplikacije i fixture podaci prevedeni na engleski (D-028); 32 Android testa, lint 0, 23 backend testa.
- [x] S2: ograničene probe (26 poziva), ruter spajanjem polja daje 100 % naziv/brend/kategorija naspram 58–67 %; izabran redosled izvora i offline katalog od 10.000 proizvoda (D-029, notebook 00).
- [x] S3: notebook 01 — skup podataka, embedding i top-N pretraga. (e5-small > MiniLM; hibrid 0,9·e5 + 0,1·TF-IDF značajno bolji od oba; ONNX paritet 0,9999999; D-030.)
- [x] S4: notebook 02 — klasterizacija i PCA. (Prostor tipa proizvoda, k = 60, čistoća 0,78; PCA redukcija nije usvojena; mapa PCA(2); D-031.)
- [x] S5: notebook 03 — personalizacija i MMR. (Višeinteresni profil, β = 0,4, +0,007 nDCG@10 značajno; MMR λ = 0,6: −4,9 % nDCG, +21 % raznovrsnost; D-032.)
- [x] S6: backend pipeline i v2 API ugovor sa proverom saglasnosti sa notebook-ovima.
  - [x] S6a: verzionisani paket artefakata + parity fiksture; nezavisna provera prolazi (D-034).
  - [x] S6b: Java učitavanje paketa, ONNX enkoder, char TF-IDF, hibridna pretraga, parity testovi. (32/32 testova; D-035.)
  - [x] S6c: Java profil, MMR, klasteri/PCA; v2 ugovor i endpoint; v1 ostaje. (46/46 testova; `docs/V2_CONTRACT.md`.)
  - [x] S6c.1: sažimanje duplikata istog naziva i brenda u rezultatima (4,1 % kataloga); provera u notebook-u 03 i nove parity fiksture. (5,2 % → 0 % lista sa varijantama; MMR λ = 0,7; D-036.)
  - [x] Ručno pregledati i ispraviti nazive 60 tema pre S7. (Predlog u `ml/theme_labels.json`, paket `20261006-07904a7f`; korisnik može izmeniti pojedinačne nazive.)
  - [x] S6d: ruter izvora (OFF, UPCitemdb) sa keširanjem; testovi sa simuliranim odgovorima. (54/54 testova; živa provera 4 stvarna proizvoda; D-037.)
- [x] S7: Android istorija i doteran UI. (Odluke o UI-u: D-038, D-039, D-042.)
  - [x] S7a: v2 klijent sa striktnom validacijom, lokalna istorija (50/90 dana/brisanje), slanje najnovijih 20 događaja. (41 test, lint 0.)
  - [x] S7b: Material 3 okvir, donja navigacija, tema. (34 testa, lint 0; zelena tema svetla/tamna.)
  - [x] S7c: ekran proizvoda i rezultata sa svim stanjima. (38 testova, lint 0; vizuelna provera na telefonu sledi.)
  - [x] S7c.1: slike proizvoda (OFF CC BY-SA, 97,4 % kataloga; telefon učitava direktno).
  - [x] S7d: ekran „Analytics“ (ikona grafikona): PCA „ti naspram tema“ kao glavni grafikon + dodatna lična analitika (D-039), i ekran istorije. (41 test, lint 0; vizuelna provera i izmene po želji korisnika slede.)
  - [x] S7e: pristupačnost i provera na telefonu. (Kontrast ≥ 5,5:1, automatska provera oznaka/48 dp, font 200 %, svetla/tamna tema.)
- [x] S8: end-to-end provera na telefonu (`docs/MVP_VERIFICATION.md`); izveštaj se piše iznova posle CNN-a i vektorske baze (D-040/D-041).

## T-010: mock MVP i nacrt izveštaja (S2–S3 odloženi, D-026)

Korisnik je 2026-10-06 odobrio plan T-010 i S1 za ubrzanu pripremu nacrta izveštaja; realizacija narednih koraka i dalje zahteva posebno odobrenje. T-009 je pauziran, bez zatvaranja ili gubitka postojećeg rada. Puni AI MVP ostaje cilj nakon ovog ograničenog odstupanja. Prezentacija se završava tek na kraju. Nacrt izveštaja i registar markera su arhivirani (`docs/ARCHIVE.md`); izveštaj se piše iznova (D-040).

- [x] T-010/S1: napisati celovit srpski nacrt izveštaja sa vidljivim markerima i spiskom nedostajućih dokaza. (Prihvaćen kao radni nacrt 2026-10-06; biće prerađen posle MVP-a.)
- [ ] T-010/S2: pripremiti minimalan ponovljiv mock demo na postojećem Android/backend toku.
- [ ] T-010/S3: uskladiti izveštaj, prezentaciju i README sa proverenim demo stanjem i pripremiti predaju.

## 0. Osnova projekta i dokumentacija

- [x] Postaviti repozitorijum i osnovnu strukturu projekta.
- [x] Preneti postojeći DOCX izveštaj u LaTeX.
- [x] Postaviti Beamer prezentaciju koja će se dopunjavati tokom projekta.
- [x] Usvojiti PlantUML kao glavni alat za softverske dijagrame.
- [x] Koristiti Mermaid za jednostavnije dijagrame pogodne za Markdown dokumentaciju.
- [x] Inicijalizovati `AGENTS.md` i operativnu dokumentaciju za rad kroz nezavisne sesije.
- [x] Definisati izvore istine, pravila predaje konteksta i kriterijum završetka zadatka.
- [x] Dodati izvorne PlantUML dijagrame arhitekture i tokova podataka.
- [ ] (Kontinualno) Dopunjavati status, odluke, predaju sesije, izveštaj, slučajeve upotrebe, dijagrame i prezentaciju posle svake značajne promene.

## 1. Razvojno okruženje

- [x] Izabrati Java ili Kotlin kao jezik mobilne aplikacije i dokumentovati odluku.
- [x] Instalirati i proveriti JDK/JVM, Android Studio i Android SDK.
- [x] Izdvojiti potrebne biblioteke i njihove verzije.
- [x] Napraviti mali tehnički eksperiment sa Google Code Scanner API-jem iz ML Kit ponude.
- [x] Definisati ponovljiv lokalni postupak za pokretanje, testiranje i izgradnju projekta.

## 2. Arhitektura i izvori podataka

- [x] Precizirati arhitekturu mobilne aplikacije, API servisa, servisa preporuka i skladišta podataka.
- [x] Definisati granice MVP-a i plan implementacije po iteracijama.
- [x] Postaviti početne projekte za mobilnu aplikaciju i backend.
- [x] Definisati modele proizvoda, korisničke interakcije i preporuke. (T-008 je prihvaćen i zatvoren: model proizvoda, interakcija, istorije i preporuka, AI granica i dva kanonska dijagrama.)
- [x] Pronaći i proceniti API-je za podatke o proizvodima na osnovu barkoda. (T-009 zatvoren kroz T-011/S2, D-029.)
- [x] Izabrati rezervni izvor ili skup podataka za razvoj bez zavisnosti od eksternog API-ja. (OFF/OBF/OPFF izvoz, 10.000 proizvoda, D-029.)
- [ ] Definisati način čuvanja metapodataka i vektorskih reprezentacija proizvoda.
- [ ] Dokumentovati slučajeve upotrebe i tok podataka od skeniranja do preporuke.

## 3. Data-driven PoC

- [x] Pripremiti reprezentativan skup proizvoda sa barkodom, nazivom, opisom i kategorijom. (T-011/S2–S3)
- [x] Izabrati model za generisanje semantičkih vektorskih reprezentacija. (T-011/S2–S3)
- [x] Implementirati generisanje i čuvanje embedding vektora. (T-011/S2–S3)
- [ ] Implementirati top-N semantičku pretragu kosinusnom sličnošću.
- [ ] Definisati i implementirati obaveznu klasterizaciju. (Definisano i provereno u notebook-u 02, D-031; integracija u S6.)
- [ ] Implementirati i notebook eksperimentima proveriti obaveznu MMR diversifikaciju rezultata.
- [x] Definisati i testirati korisnički profil kao centroid istorije interakcija. (Notebook 03; usvojen višeinteresni profil, D-032.)
- [ ] Izmeriti kvalitet i odziv PoC-a pre integracije u sistem.
- [ ] Odlučiti da li će PoC biti zasebno postavljen ili simuliran lokalno na završnoj prezentaciji.

## 4. MVP implementacija i integracija

- [x] Implementirati kameru i skeniranje barkoda na mobilnom uređaju.
- [x] Povezati barkod sa kontrolisanim metapodacima proizvoda preko backend API-ja i fizički potvrditi I1 tok.
- [x] Integrisati semantičku pretragu i preporuke. (Backend v2, T-011/S6; Android u S7.)
- [x] Implementirati osnovni UI za proizvod, slične proizvode i personalizovane preporuke. (T-011/S7.)
- [ ] Dodati obradu grešaka, praznih rezultata i nedostupnosti eksternih servisa. (I1 stanja skenera, veze i domenskih ishoda su implementirana i relevantni fizički slučajevi potvrđeni; budući stvarni provider mora proširiti ovu proveru.)
- [ ] Dodati automatske testove za ključne tokove.
- [ ] Predstaviti radnu verziju nastavniku i drugim timovima; zabeležiti datum i komentare u izveštaju.
- [ ] Sprovesti dogovorene korekcije i pripremiti konačnu verziju MVP-a.

## 5. Evaluacija i završna predaja

- [ ] Definisati merljive kriterijume uspeha za skeniranje, pretragu i preporuke.
- [ ] Testirati MVP sa potencijalnim korisnicima u dogovoru sa nastavnikom.
- [ ] Uneti datum, podatke o korisnicima i komentare u Izveštaj 5.
- [ ] Dopuniti svih pet delova izveštaja stvarnim odlukama, rezultatima i povratnim informacijama.
- [ ] Dopuniti prezentaciju arhitekturom, demonstracijom, rezultatima i naučenim lekcijama.
- [ ] Proveriti završni kriterijum: operativna MVP aplikacija, demonstrabilan PoC, kompletan izveštaj i kompletna prezentacija.

## Redosled posle MVP-a — D-040

1. CNN/TFLite zamena skenera (duboko učenje za barkodove) — pre izveštaja.
1a. Vektorska baza (završna faza NLP dela) i veći katalog u njoj — pre izveštaja (D-041). Na obnovljenom katalogu ponovo izračunati sve semantičke artefakte (embedding, TF-IDF, klasteri, PCA, parametri personalizacije/MMR-a, paket) i ponovo ručno pregledati nazive tema.
2. Novi izveštaj od nule (postojeći se odbacuje; korisnik daje uputstvo).
3. Posle izveštaja: temeljno testiranje iz ugla korisnika, priprema demonstracije, prezentacija, postavljanje na server, refit pipeline (Airflow ili sličan orkestrator) i ostale post-MVP stavke.

## Posle MVP-a — D-028

Arhitektura je opisana u `docs/POST_MVP_ARCHITECTURE.md`.

- [ ] PCA prikaz „ti naspram drugih korisnika (prijatelja)“ — zahteva naloge i društvene podatke (D-033).
- [ ] Praćenje drifta i ponovno fitovanje: kako katalog raste, meriti drift (npr. objašnjena varijansa novih proizvoda u postojećoj PCA bazi, udaljenost do centroida, pokrivenost TF-IDF rečnika) i po pragu ponovo fitovati PCA, klastere i TF-IDF, uz verzionisanje artefakata i notebook proveru.
- [ ] (Stretch) Konsolidator podataka: pozadinski proces koji izvorne zapise (API-ji, izvozi, scraper) spaja u jedinstveni „zlatni zapis“ po proizvodu (razrešavanje entiteta, GTIN aliasi, rešavanje konflikata po pouzdanosti i svežini izvora, poreklo po polju), sa eventualnom konzistentnošću; zahteva bazu podataka.
- [ ] (Stretch) AI web scraper u backend-u koji postepeno prikuplja podatke o proizvodima i obogaćuje katalog; zahteva poštovanje robots.txt/uslova korišćenja, licenci i ograničenja brzine, uz evidentirano poreklo podataka. Uz vektorsku bazu i pretragu ovo je napredni stretch cilj.
- [ ] Uvesti pravu bazu podataka sa vektorskom pretragom (PostgreSQL + pgvector ili Qdrant) iza interfejsa pretrage; uporediti sa in-memory osnovom.

## Završna faza pre izveštaja — D-033

- [ ] Postaviti backend na jeftin server posle MVP-a (npr. DigitalOcean/Hetzner, ~2–4 GB RAM), HTTPS, release build aplikacije sa produkcionim URL-om; razmotriti int8 kvantizaciju modela radi manje memorije (zahteva parity proveru).
- [ ] Dashboard lične analitike — premešten u S7d kao ekran „Analytics“ (D-039); proširenja na kraju MVP-a.
- [ ] Doraditi PCA prikaz „ti naspram tema“ (centroid korisnika među centroidima 60 tema); detalje prodiskutovati pre S7.

## Kandidat — 2D vizuelizacija (posle MVP-a, odluka korisnika)

- [ ] (Posle MVP-a) Notebook evaluacija: PCA, t-SNE i UMAP nad 60 centroida tema (smeštanje novih tačaka interpolacijom k najbližih tema) i UMAP `transform`. Metrike: trustworthiness/continuity, očuvanje k-NN, stabilnost između seed-ova i refit-ova (Procrustes), greška smeštanja novih tačaka i vreme izvršavanja.

## Obavezne dodatne MVP provere — D-025

- [ ] Implementirati PCA i dogovorenu vizuelnu analitiku; proveriti metod i performanse u notebook-u.
- [x] Dogovoriti i implementirati doteran UI; proveriti čitljivost, pristupačnost, sve ishode i upotrebljivost na telefonu. (T-011/S7c–S7e; ručni TalkBack prolaz ostaje za korisničko testiranje.)
- [ ] Za CNN/TFLite, embedding, pretragu, klasterizaciju, personalizaciju, PCA, MMR i svaku dodatnu AI/statističku komponentu pripremiti izvršiv notebook, stvarne metrike, grafikone/tabele i vezu sa izveštajem.
- [x] Proveriti ponovljivost eksperimenata i saglasnost notebook metoda sa aplikacionom implementacijom. (S8: notebook-ovi 00–03 ponovljeni; Java↔Python parity testovi.)
