# Working workflow

## Mandatory AI/statistical evidence — D-025

Before accepting an AI/statistical component, require executed notebook evidence under [NOTEBOOK_VALIDATION.md](NOTEBOOK_VALIDATION.md), including reproducibility and report-linked tables/plots. Runtime tests and phone checks remain separate. Use [CURRENT_REQUIREMENTS.md](CURRENT_REQUIREMENTS.md) instead of historical exclusions. No notebook runs exist yet.

## Session loop

1. **Orient:** read the files listed in `AGENTS.md` and inspect the working tree.
2. **Select:** identify the first pending task in `TODO.md`, unless the user explicitly chooses another task.
3. **Plan:** divide the task into reasonable subtasks; define deliverables, acceptance evidence, verification, affected documentation, dependencies, and exclusions in `docs/PLANS.md`.
4. **Review:** iterate on the plan with the user. Do not implement anything while the plan is merely proposed.
5. **Approve:** record explicit task-plan approval. Obtain separate explicit approval for the first subtask before executing it.
6. **Execute one subtask:** keep changes within the approved scope.
7. **Verify and synchronize:** perform the subtask's checks and update every affected documentation surface as part of that same atomic subtask.
8. **Stop:** report evidence and wait for explicit approval before starting the next subtask.
9. **Close:** after the final subtask, ask the user to accept the task before considering any subsequent TODO item.

## Approval-state vocabulary

- **Proposed:** open for discussion; no implementation is authorized.
- **Plan approved:** the task decomposition is accepted, but subtasks still require individual execution approval.
- **Subtask approved:** exactly the named subtask may be executed.
- **Awaiting acceptance:** implementation and verification are complete; user confirmation is required before progressing.
- **Accepted:** the user accepted the subtask or task result.

Do not infer approval from silence, general encouragement, or approval of a different task/subtask.

## No-documentation-lag invariant

- No implementation subtask is complete while its documentation is stale.
- Documentation synchronization happens per subtask, not only at task closure.
- Each plan must list affected documentation before implementation is approved.
- If work is interrupted between implementation and documentation, the next action is reconciliation; new implementation remains blocked.
- Use repository evidence to correct stale claims immediately. Never preserve a known inaccuracy merely because it was previously documented.

## Definition of done

A task may be checked off only when:

- the requested artifact or behavior exists in the repository;
- relevant verification passes;
- every affected documentation surface exactly reflects what was built, including limitations and unimplemented behavior;
- new architectural or technology decisions are recorded;
- the next session can understand remaining work without relying on chat history.

## LaTeX builds

The earlier report and presentation sources are archived (`ARCHIVE.md`); new ones are written at the end (D-040). Build them with two `pdflatex` (report) or `lualatex` (Beamer, theme in `presentation/theme/`) passes into the ignored `build/` directory:

The report is one document (T-014):

```sh
cd report
M=mihajlo-madic-2119-is-izvestaj-asap
pdflatex $M.tex && bibtex $M && pdflatex $M.tex && pdflatex $M.tex
```

References live in `report/literatura.bib` (BibTeX, `unsrt` style: numbered by first citation). Texmaker: Options → Configure Texmaker → Quick Build → "PdfLaTeX + Bib(la)tex + PdfLaTeX (x2) + View Pdf".

Beamer presentation:

```sh
mkdir -p build
lualatex -interaction=nonstopmode -halt-on-error -output-directory=build <source>.tex   # run twice
```

## Android workstation

The verified user-scoped installation uses:

- Android Studio: `/home/mih/.local/opt/android-studio`
- Android SDK: `/home/mih/Android/Sdk`
- command symlinks: `/home/mih/.local/bin`

No global Android environment variable is required. Use the explicit SDK root for reproducible package queries, and disable Android CLI metrics in scripted checks:

```sh
java -version
javac -version
studio --version
android --no-metrics --version
android --no-metrics --sdk=/home/mih/Android/Sdk sdk list
adb version
```

`sdkmanager` remains available for compatibility but reports itself deprecated; prefer the `android sdk` commands. Do not install standalone Gradle globally: the Android project uses its committed Gradle Wrapper.

### Physical Android runtime

The verified runtime is a Samsung SM-A566B physical device running Android 16/API 36. On first connection, unlock the phone, enable Developer options and USB debugging, select File transfer / Android Auto rather than USB tethering, and accept the host RSA prompt. Verify the connection and required MVP capabilities without persisting the device serial number:

```sh
adb devices -l
adb get-state
adb shell getprop ro.build.version.release
adb shell getprop ro.build.version.sdk
adb shell getprop ro.product.model
adb shell pm path com.google.android.gms
adb shell dumpsys package com.google.android.gms | rg -m 1 'versionName='
adb shell pm list features | rg 'camera|autofocus|flash'
```

The verified device has enabled Google Play services and declares rear/front camera, autofocus, and flash features, making it a suitable target for the implemented Google Code Scanner experiment. ADB visibility verifies deployment readiness and declared hardware capabilities; actual scanning behavior remains unverified until separately approved T-005/S3. No emulator/AVD is currently configured.

### Accepted PoC build baseline

The Android project uses this exact baseline (September research archived, `ARCHIVE.md`): AGP 9.3.2, Gradle Wrapper 9.5.0, Gradle on OpenJDK 21, Java source/target 17, `compileSdk 36`, `targetSdk 36`, `minSdk 23`, and Build Tools 36.0.0. Configure only `google()` and `mavenCentral()` repositories and never use dynamic dependency versions.

Required production coordinates are Code Scanner 16.1.0, AppCompat 1.8.0, ConstraintLayout 2.2.2, Retrofit/converter-moshi 3.0.0, and OkHttp 5.3.2; Moshi resolves to 1.15.2. The tests use JUnit 4.13.2, AndroidX JUnit 1.3.0, and Espresso 3.7.0. Material Components 1.14.0 was added in T-011/S7 (D-038); CameraX arrives with the CNN scanner.

Platform 36, Build Tools 36.0.0, the Gradle Wrapper, all accepted UI/test dependencies, and Google Code Scanner 16.1.0 are installed or resolved.

### Android shell build

Run the repository-contained wrapper from the Android project directory. `ANDROID_HOME` is scoped to the command because no global Android environment variable is required:

```sh
cd android
ANDROID_HOME=/home/mih/Android/Sdk ./gradlew clean testDebugUnitTest lintDebug assembleDebug --warning-mode all
```

On-device UI tests (11 Espresso tests, fake backend, D-044). The phone must be connected and port 8080 free on it:

```sh
adb reverse --remove tcp:8080   # if set: the real backend must not take the port
ANDROID_HOME=/home/mih/Android/Sdk ./gradlew connectedDebugAndroidTest
# report: app/build/reports/androidTests/connected/debug/index.html
```

Without `android.injected.androidTest.leaveApksInstalledAfterRun=true` in `gradle.properties` (checkouts before S3), Gradle uninstalls the app after the run and its history is lost.

The debug APK is generated at `android/app/build/outputs/apk/debug/app-debug.apk`; all generated build output and machine-local configuration are ignored. The committed Gradle distribution checksum is `553c78f50dafcd54d65b9a444649057857469edf836431389695608536d6b746`, and the wrapper JAR checksum is `497c8c2a7e5031f6aa847f88104aa80a93532ec32ee17bdb8d1d2f67a194a9c7`.

Through S4.4, a clean build confirms 32 passing unit tests, zero lint findings, debug assembly, and successful release-manifest processing. APK inspection confirms application ID `rs.ac.ni.elfak.asap`, min SDK 23, target SDK 36, `barcode_ui` module metadata, and no application camera permission. The source manifest explicitly declares normal `INTERNET` access for the API client; the scanner dependency also contributes network-state permission.

### Debug phone-to-host transport

The S4.2 source routes supported successful scans through the API client. S4.4 physically validated this development path:

```sh
adb reverse tcp:8080 tcp:8080
adb reverse --list
```

The debug build uses `http://127.0.0.1:8080/`, which refers to device loopback and is forwarded to the PC by ADB. Only `src/debug/AndroidManifest.xml` permits cleartext; the release manifest explicitly denies it and uses `https://example.invalid/` until a real HTTPS deployment decision is approved. Do not use the placeholder as a deployable endpoint.

For S4.4, the verified phone scanned the canonical fixture and displayed the known product, two ranked deterministic results, and the exact non-AI label. Additional controlled scans physically confirmed unknown/`NOT_APPLICABLE`, known/`EMPTY`, and known/recommendation-`UNAVAILABLE` states; stopping the backend confirmed the backend-unavailable message and clearing of prior outcome content. UI hierarchy inspection supplied objective evidence for every state. The backend was stopped gracefully and `adb reverse --remove tcp:8080` was run afterward. Temporary phone/UI and barcode-display validation artifacts were removed, the APK intentionally remains installed, and no device identifier is retained.

### Scanner PoC installation and launch

T-005/S3 was approved and began on 2026-09-05. With the authorized phone connected and unlocked, the reproducible installation and launch commands are:

```sh
adb install -r android/app/build/outputs/apk/debug/app-debug.apk
adb shell am force-stop rs.ac.ni.elfak.asap
adb shell monkey -p rs.ac.ni.elfak.asap -c android.intent.category.LAUNCHER 1
adb shell pidof rs.ac.ni.elfak.asap
```

The streamed debug installation succeeded and the launcher activity became the top resumed activity on the verified Samsung device. The user confirmed two successful real-product scans, correct decoded-value display, and the intended cancellation status after closing the scanner. This proves the scanner module was usable, although the run does not reveal whether it was newly downloaded or already present. Module/download and general failure handlers are locally tested; physical failure injection was not attempted because it would require altering an otherwise valid device environment. No barcode values or device identifier are retained in project documentation.

## Backend build and local run

Baseline: OpenJDK 21, Spring Boot 4.1.1 (`spring-boot-starter-webmvc`, `-validation`), Maven 3.9.16 via Maven Wrapper 3.3.3, ONNX Runtime 1.30.0 (CPU) and DJL tokenizers (D-035); versions live in `backend/pom.xml`.

The backend owns a checksum-pinned Maven Wrapper, so no global Maven installation is required:

```sh
cd backend
./mvnw verify   # bundle parity tests run when ../data/processed/bundle/CURRENT exists (else skipped);
                # override the location with -Dasap.bundle.root=/path/to/bundle
java -jar target/asap-backend-0.0.1-SNAPSHOT.jar
```

`verify` runs 11 barcode-rule tests and 12 API tests against an embedded HTTP server. To smoke-test the primary deterministic fixture after starting the JAR:

```sh
curl --fail-with-body \
  -H 'Content-Type: application/json' \
  --data '{"barcode":{"value":"2000000000015","format":"EAN_13"}}' \
  http://127.0.0.1:8080/api/v1/scan-queries
```

The expected response is a `KNOWN` fixture product and two `RESULTS` items with `mode: DETERMINISTIC_FIXTURE` and `placeholder: true`. This is integration scaffolding, not an AI recommendation. The canonical editable data remains `docs/fixtures/i1-products.json`; Maven packages that file directly.

## ML workspace (T-011)

Python 3.13 with packages pinned in `ml/requirements.txt`, installed in a git-ignored `.venv`:

```sh
python3 -m venv .venv && .venv/bin/pip install -r ml/requirements.txt --extra-index-url https://download.pytorch.org/whl/cpu
# Raw exports (git-ignored): download the four CSVs named in data/catalog_manifest.json into data/raw/,
# then record checksums and one "<file> <UTC time>" line per export (D-050):
(cd data/raw && sha256sum *.gz > sha256.txt && for f in *.gz; do echo "$f $(date -u +%FT%TZ)"; done > download_utc.txt)
.venv/bin/python -m ml.asap_ml.images             # -> data/processed/images.json (front-image URLs)
.venv/bin/python -m ml.asap_ml.catalog            # -> data/processed/catalog.jsonl + manifest
.venv/bin/python ml/build_nb00.py                 # regenerate notebook source
.venv/bin/jupyter nbconvert --to notebook --execute --inplace notebooks/00_source_probes.ipynb
.venv/bin/python ml/build_nb01.py                 # downloads pinned e5-small/MiniLM revisions (~0.5 GB each)
.venv/bin/jupyter nbconvert --to notebook --execute --inplace --ExecutePreprocessor.timeout=3600 \
  notebooks/01_data_embeddings_retrieval.ipynb    # ~10 min CPU at 10k, ~35 min at 40k; writes data/processed/{embeddings_e5-small.npy,models/e5-small/}
```

Notebook 04 (text search, ~1 min; needs notebook 01's embeddings and ONNX model):

```sh
.venv/bin/python ml/build_nb04.py
.venv/bin/jupyter nbconvert --to notebook --execute --inplace notebooks/04_text_search.ipynb
```

Notebook 05 (explanations, ~2 min; writes the fixture `ExplanationParityTest` reads):

```sh
.venv/bin/python ml/build_nb05.py
.venv/bin/jupyter nbconvert --to notebook --execute --inplace notebooks/05_explanations.ipynb
```

Notebook 06 (like/dislike, ~1 min):

```sh
.venv/bin/python ml/build_nb06.py
.venv/bin/jupyter nbconvert --to notebook --execute --inplace notebooks/06_feedback.ipynb
```

Runtime bundle for the backend (after notebooks 01–04 have run):

```sh
.venv/bin/python ml/export_bundle.py   # -> data/processed/bundle/<version>/ + CURRENT
.venv/bin/python ml/verify_bundle.py   # independent checks; exit code 0 = all pass
```

Vector database (pgvector in Docker, D-051; after every new bundle):

```sh
docker compose up -d vectordb                      # 127.0.0.1:5433, volume "vectordb"
.venv/bin/python ml/load_pgvector.py               # loads CURRENT bundle's vectors + HNSW index, tags the version
.venv/bin/python ml/build_nb07.py
.venv/bin/jupyter nbconvert --to notebook --execute --inplace notebooks/07_vector_database.ipynb
# Backend through the database (default asap.vector.store=memory = exact in-memory reference):
java -jar target/asap-backend-0.0.1-SNAPSHOT.jar --asap.bundle.dir=../data/processed/bundle --asap.vector.store=pgvector
```

The backend refuses to start with `pgvector` if the database holds another bundle version. `PgVectorIndexTest` runs only when the container is reachable.

Barcode reader, notebook 09. It needs BarBeR from https://ditto.ing.unimore.it/barber/ (an account is required; CC BY-NC-SA 4.0): unzip the dataset to `data/raw/barber/` and the models to `models/barber/`. Both stay out of git. The system library `libzbar0` must be installed. The run takes ≈ 40 min on 8 cores (one thread per worker; records are cached in `data/processed/barcode_eval/` and the run resumes):

```sh
.venv/bin/python ml/build_nb09.py
OMP_NUM_THREADS=1 .venv/bin/jupyter nbconvert --to notebook --execute --inplace --ExecutePreprocessor.timeout=7200 \
  notebooks/09_cnn_scanner.ipynb
```

Android CNN reader assets (T-015, D-054): `android/app/src/main/assets/zharkov480.onnx` is BarBeR's `zharkov_480_1.pt` exported by the snippet in `docs/PLANS.md` (T-015/C2); the localizer fixture is regenerated with `.venv/bin/python ml/export_cnn_fixture.py`. Phone measurement build without the Google fallback: `./gradlew installDebug -Pasap.cnnOnly=true`; reads are logged as `adb logcat | grep ASAP_CNN` (`source=CNN|GCS|MLKIT`, `timeToValueMs`). Reference reader for the comparison: the "ASAP CNN | ML Kit (reference)" selector at the bottom of the scanner screen (remembered between scans; `-Pasap.reader=mlkit` only sets its default) reads the same frames with Google's bundled ML Kit, logged `source=MLKIT` and `reader=MLKIT|CNN` on every switch; the confirmation window and timer restart on a switch, so a value is never mixed between readers. On-device UI tests need `adb reverse --remove tcp:8080` first, because the forwarding holds port 8080 that the tests' mock server binds.

Provider probes (`ml/probes/run_probes.py`) make live calls. Rerun them only with explicit approval.

## Documentation synchronization guide

| Change | Also update |
| --- | --- |
| Task completed or scope discovered | `TODO.md` |
| Task/subtask planned, approved, completed, or accepted | `docs/PLANS.md` |
| Capability or project phase changed | `docs/PROJECT_STATUS.md` |
| Technology, architecture, API, model, or process chosen | `docs/DECISIONS.md` |
| Architecture or data flow changed | `docs/ARCHITECTURE.md`, PlantUML source, report, presentation |
| User feedback or evaluation performed | report sections 4–5, presentation, project status |
| Any meaningful session ends | `docs/SESSION_HANDOFF.md` |
