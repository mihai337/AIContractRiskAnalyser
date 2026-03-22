# AI Contract Risk Analyzer

Production-oriented Android (Jetpack Compose) scaffold for contract analysis with extensible domain and feature boundaries.

## Implemented Vertical Slice

- Upload a contract PDF from device storage
- Run baseline analysis pipeline:
  - clause detection
  - missing clause detection
  - custom rule checks
  - risk scoring
  - AI suggestion placeholders
- Persist analysis in in-memory repositories (replaceable with Room/backend)
- View analyzed contracts list
- Open contract detail dashboard with risk score, detected/missing clauses, and suggestions
- Manage custom rules (enable/disable + keyword rule creation)

## Architecture

```
app/src/main/java/licenta/mihai/aicontractriskanalyser/
  core/        # app composition root (AppContainer)
  domain/      # models, repository contracts, services, use cases
  data/        # baseline implementations (detectors, scorers, repositories)
  feature/     # Compose screens + ViewModels by feature
    navigation/
    upload/
    contracts/
    details/
    rules/
```

The app uses interface-based services (`PdfTextExtractor`, `ClauseDetector`, `RiskScorer`, `SuggestionGenerator`, `RuleEngine`) so implementations can be replaced by production providers without changing UI flow.

## Placeholders to Replace for Production

- `AndroidPdfTextExtractor`: currently uses fallback text extraction placeholder for binary PDF data
- Baseline keyword-based NLP and deterministic scoring logic
- In-memory repositories (`InMemoryContractRepository`, `InMemoryRuleRepository`) instead of Room/API-backed persistence

## Quick Start

```bash
./gradlew :app:testDebugUnitTest
./gradlew :app:assembleDebug
```

Then open the project in Android Studio/JetBrains and run the `app` configuration on an emulator or device.

## Tests

- `app/src/test/java/licenta/mihai/aicontractriskanalyser/domain/ContractAnalysisPipelineTest.kt`
  - validates the baseline analysis pipeline produces missing clauses, rule alerts, and elevated score on risky text

