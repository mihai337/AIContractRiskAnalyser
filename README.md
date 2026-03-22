# AI Contract Risk Analyzer

Production-oriented Android (Jetpack Compose) scaffold for contract analysis with extensible domain and feature boundaries.

## Implemented Vertical Slice

- Firebase Auth integration seam (Google account sign-in)
- Upload a contract PDF from device storage
- Run baseline analysis pipeline:
  - clause detection
  - missing clause detection
  - custom rule checks
  - risk scoring
  - AI suggestion placeholders
- PDF text extraction via backend API (with local fallback)
- Persistent contracts/rules via backend API (with local cache fallback)
- View analyzed contracts list
- Open contract detail dashboard with risk score, detected/missing clauses, and suggestions
- Manage custom rules (enable/disable + keyword rule creation)

## Architecture

```
app/src/main/java/licenta/mihai/aicontractriskanalyser/
  core/        # app composition root (AppContainer)
  domain/      # models, repository contracts, services, use cases
  data/        # baseline + remote implementations (auth, API, repositories)
  feature/     # Compose screens + ViewModels by feature
    auth/
    navigation/
    upload/
    contracts/
    details/
    rules/
```

The app uses interface-based services (`PdfTextExtractor`, `ClauseDetector`, `RiskScorer`, `SuggestionGenerator`, `RuleEngine`) so implementations can be replaced by production providers without changing UI flow.

## Setup Notes

- Backend base URLs are flavor-driven (`dev`, `staging`, `prod`) and configured through `gradle.properties`:
  - `BACKEND_BASE_URL_DEV`
  - `BACKEND_BASE_URL_STAGING`
  - `BACKEND_BASE_URL_PROD`
- Endpoint/path contracts are documented in `docs/api-contracts.md`.
- To enable real Firebase authentication, configure Firebase app resources (e.g. `google-services.json` or manual `FirebaseOptions`) so `FirebaseApp` initializes.
- This project is configured to read a single file at `app/google-services.json`; flavors share the same Android applicationId and vary only backend environment configuration.
- Set `FIREBASE_WEB_CLIENT_ID` in `gradle.properties` to your OAuth 2.0 Web client ID from Firebase/Google Cloud console.

### Build flavors

- `devDebug` / `devRelease`: dev backend + HTTP logging enabled
- `stagingDebug` / `stagingRelease`: staging backend + HTTP logging enabled
- `prodDebug` / `prodRelease`: prod backend + HTTP logging disabled

### Auth + API reliability behavior

- Firebase ID token is attached by network interceptor.
- On `401`, client refreshes token once and retries automatically.
- API errors are mapped to structured exceptions (`BackendApiException`) and user-friendly messages in UI state.

## Placeholders to Replace / Adapt

- Backend endpoint paths and payload fields may be adapted to your backend implementation
- `AndroidPdfTextExtractor`: local fallback remains a placeholder for binary PDF data
- Baseline keyword-based NLP and deterministic scoring logic
- Local in-memory caches are still used as fallback and offline cache

## Quick Start

```bash
./gradlew :app:testDebugUnitTest
./gradlew :app:assembleDebug
```

Then open the project in Android Studio/JetBrains and run the `app` configuration on an emulator or device.

## Tests

- `app/src/test/java/licenta/mihai/aicontractriskanalyser/domain/ContractAnalysisPipelineTest.kt`
  - validates the baseline analysis pipeline produces missing clauses, rule alerts, and elevated score on risky text

