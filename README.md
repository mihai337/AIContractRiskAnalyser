# AI Contract Risk Analyzer

Production-oriented Android (Jetpack Compose) scaffold for contract analysis with extensible domain and feature boundaries.

## Implemented Vertical Slice

- Firebase Auth integration seam (email/password via `AuthViewModel`)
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

- Backend base URL is configured in `app/build.gradle.kts` as `BACKEND_BASE_URL`.
- Endpoint/path contracts are documented in `docs/api-contracts.md`.
- To enable real Firebase authentication, configure Firebase app resources (e.g. `google-services.json` or manual `FirebaseOptions`) so `FirebaseApp` initializes.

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

