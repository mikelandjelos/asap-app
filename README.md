# ASAP — Automatska Semantička Analiza Proizvoda

Kupac u prodavnici često drži proizvod o kojem ne zna dovoljno: deklaracija je na stranom jeziku, a slični proizvodi
drugih brendova nisu na vidiku. Postojeće aplikacije za skeniranje uglavnom ocenjuju sastav, a aplikacije trgovinskih
lanaca vezane su za jednu prodavnicu i nalog. **ASAP** je Android aplikacija koja posle skeniranja barkoda (ili
upisa cifara ili naziva) prikazuje podatke o proizvodu i deset raznovrsnih sličnih proizvoda, a posle tri pregledana
proizvoda i lične preporuke sa kratkim objašnjenjem.

Proizvodi su predstavljeni po značenju: hibridna sličnost kombinuje višejezične semantičke vektore
(*multilingual-e5-small*, ONNX u Java backend-u) i karakterski TF-IDF. Katalog od 40.000 proizvoda izabran je iz
otvorenih izvoza Open Food, Beauty, Pet Food i Products Facts; proizvodi van kataloga razrešavaju se uživo (Open Food
Facts, UPCitemdb). Sferični k-means deli katalog u 150 kategorija, PCA ih prikazuje na mapi „you vs themes“,
personalizacija koristi profil sa više interesovanja sa vremenskim opadanjem i ocenama 👍/👎, a MMR obezbeđuje
raznovrsnost. pgvector (HNSW) je prva faza pretrage, uz egzaktno preračunavanje kandidata. Istorija ostaje na
telefonu; server ne čuva ništa o korisniku.

Svaki parametar bira se u ponovljivim Jupyter notebook-ovima (00–07) po pravilu zapisanom pre pokretanja, a Java
implementacija proverava se prema Python referenci. Hibridna pretraga je bolja od oba pojedinačna metoda
(nDCG@10 0,328 prema 0,318 i 0,302, 95 % CI razlike > 0), personalizacija i ocene daju mali ali statistički značajan
dobitak, MMR gubi 1,7 % relevantnosti uz veću raznovrsnost, objašnjenja su verna rangiranju, a backend odgovara za
p95 24 ms. CNN čitač barkoda na telefonu je planiran; do tada se koristi Google Code Scanner.

## Struktura

| Deo | Sadržaj |
|---|---|
| `android/` | aplikacija (Java/XML, Material 3) |
| `backend/` | Spring Boot servis, `/api/v2` |
| `ml/`, `notebooks/` | offline *pipeline*: katalog, vektori, kategorije, evaluacija, izvoz paketa |
| `report/` | izveštaj (LaTeX, srpski) |
| `docs/` | stanje, odluke, arhitektura, uputstva; počinje od [`docs/README.md`](docs/README.md) |

Rad se vodi u [`TODO.md`](TODO.md); pravila za agente su u [`AGENTS.md`](AGENTS.md).

## Pokretanje

```sh
docker compose up -d vectordb                       # opciono: pgvector
cd backend && ./mvnw verify
java -jar target/asap-backend-0.0.1-SNAPSHOT.jar --asap.bundle.dir=../data/processed/bundle  # [--asap.vector.store=pgvector]
cd ../android && ANDROID_HOME=/home/mih/Android/Sdk ./gradlew installDebug && adb reverse tcp:8080 tcp:8080
```

AI paket, vektorska baza i testovi: [`docs/WORKFLOW.md`](docs/WORKFLOW.md).
