# ASAP

**Automatska Semantička Analiza Proizvoda** je mobilna AI aplikacija: korisnik skenira barkod proizvoda, dobija podatke o proizvodu i personalizovane, raznovrsne preporuke sličnih proizvoda.

AI MVP je završen i proveren na telefonu (`docs/MVP_VERIFICATION.md`):
- **Android** (Java/XML, Material 3): skeniranje, proizvod sa slikom, preporuke, analitika i istorija.
- **Backend** (Spring Boot, `/api/v2`): katalog od 10.000 proizvoda; hibridna semantička pretraga (e5-small + char TF-IDF); k-means teme; personalizacija na osnovu istorije; MMR diversifikacija; PCA mapa tema; živo razrešavanje preko Open Food Facts i UPCitemdb.
- **ML** (`ml/`, `notebooks/`): ponovljivi notebook-ovi 00–03 za svaku AI/statističku komponentu.

Pregled stanja je u [`docs/SNAPSHOT_2026-11-29.md`](docs/SNAPSHOT_2026-11-29.md), plan rada u [`TODO.md`](TODO.md), a operativna dokumentacija počinje u [`docs/README.md`](docs/README.md). Pravila za agente su u [`AGENTS.md`](AGENTS.md).

## Pokretanje

```sh
# Backend sa AI paketom (paket se generiše prema docs/WORKFLOW.md)
cd backend && ./mvnw verify
java -jar target/asap-backend-0.0.1-SNAPSHOT.jar --asap.bundle.dir=../data/processed/bundle

# Android
cd android
ANDROID_HOME=/home/mih/Android/Sdk ./gradlew testDebugUnitTest lintDebug assembleDebug
adb install -r app/build/outputs/apk/debug/app-debug.apk
adb reverse tcp:8080 tcp:8080
```

Detalji su u [`docs/WORKFLOW.md`](docs/WORKFLOW.md).

## Izveštaj i prezentacija

Novi srpski izveštaj i prezentacija pišu se na kraju projekta (D-040). Raniji nacrt je arhiviran ([`docs/ARCHIVE.md`](docs/ARCHIVE.md)); ELFak Beamer tema ostaje u `presentation/theme/`.
