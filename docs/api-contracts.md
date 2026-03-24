# Backend API Contracts (Client-Driven Spec)

This document mirrors the Android client contracts currently implemented under `app/src/main/java/licenta/mihai/aicontractriskanalyser/data/remote/*`.

## Base URL and Version

- Base URL: `BuildConfig.BACKEND_BASE_URL`
- API version prefix: `/v1`
- Full endpoint root: `<BACKEND_BASE_URL>/v1`

## Authentication

- Header required for protected endpoints:
  - `Authorization: Bearer <firebase_id_token>`
- Token lifecycle in client:
  - token attached by interceptor (`FirebaseAuthTokenInterceptor`)
  - on `401`, client refreshes token once and retries automatically

## Content Type

- Request body: `application/json`
- Response body: `application/json`

## Common Types

### Enums

`ClauseType`

```text
CONFIDENTIALITY
TERMINATION
LIABILITY
PAYMENT
DATA_PROTECTION
FORCE_MAJEURE
GOVERNING_LAW
INTELLECTUAL_PROPERTY
DISPUTE_RESOLUTION
OTHER
```

`RiskLevel`

```text
LOW
MEDIUM
HIGH
CRITICAL
```

`AnalysisStatus`

```text
PENDING
ANALYZED
FAILED
```

### Shared Object Schemas

```ts
type ExtractTextRequestDto = {
  fileName: string;
  mimeType: string; // usually "application/pdf"
  base64Content: string; // raw PDF bytes encoded base64 (no data URI prefix)
};

type ExtractTextResponseDto = {
  text: string;
  extractionEngine: string; // e.g. "pdf-text", "ocr", "ocr+pdftext"
  containsScannedPages: boolean;
};

type UploadContractRequestDto = {
  fileName: string;
  sourceUri: string;
  mimeType: string; // usually "application/pdf"
  base64Content: string;
};

type AnalyzeContractRequestDto = {
  selectedRuleIds: string[];
};

type ClauseAnalysisDto = {
  id: string;
  type: ClauseType;
  title: string;
  snippet: string;
  confidence: number; // 0..1
  riskLevel: RiskLevel;
};

type MissingClauseDto = {
  type: ClauseType;
  reason: string;
  severity: RiskLevel;
};

type AiSuggestionDto = {
  id: string;
  title: string;
  description: string;
  priority: RiskLevel;
};

type RuleAlertDto = {
  ruleId: string;
  title: string;
  description: string;
  severity: RiskLevel;
};

type RiskScoreDto = {
  overallScore: number; // integer 0..100
  riskLevel: RiskLevel;
  rationale: string[];
};

type ContractAnalysisDto = {
  detectedClauses: ClauseAnalysisDto[];
  missingClauses: MissingClauseDto[];
  riskScore: RiskScoreDto;
  aiSuggestions: AiSuggestionDto[];
  ruleAlerts: RuleAlertDto[];
  generatedAtEpochSeconds: number;
};

type ContractRecordDto = {
  id: string;
  fileName: string;
  sourceUri: string;
  uploadedAtEpochSeconds: number;
  status: AnalysisStatus;
  analysis?: ContractAnalysisDto | null;
};

type CustomRuleDto = {
  id: string;
  name: string;
  description: string;
  requiredClause?: ClauseType | null;
  keyword?: string | null;
  severity: RiskLevel;
  enabled: boolean;
};
```

## Endpoints

### 1) Contracts

#### `POST /v1/contracts/upload`

- Request: `UploadContractRequestDto`
- Response: `ContractRecordDto` with status expected as `PENDING`

Backend responsibilities during upload:

- store contract artifact/document reference
- prepare contract metadata record
- defer AI analysis until explicit analyze action

#### `GET /v1/contracts`

- Response: `ContractRecordDto[]`

#### `GET /v1/contracts/{contractId}`

- Path param: `contractId: string`
- Response: `ContractRecordDto`

#### `POST /v1/contracts/{contractId}/analyze`

- Path param: `contractId: string`
- Request body: `AnalyzeContractRequestDto`
- Response body: `ContractRecordDto` with status expected as `ANALYZED` or `FAILED`

Backend responsibilities during analyze:

- perform PDF extraction (text + OCR when needed)
- apply selected custom rules
- run all AI-related processing (clause detection/classification, risk scoring, missing clauses, suggestions)
- return full `analysis` payload in `ContractRecordDto`

### 2) Rules

#### `GET /v1/rules`

- Response: `CustomRuleDto[]`

#### `POST /v1/rules/{ruleId}`

- Path param: `ruleId: string`
- Request body: `CustomRuleDto`
- Response body: optional (`204` or `{ "ok": true }`)

#### `POST /v1/rules/{ruleId}/enabled`

- Path param: `ruleId: string`
- Request body:

```json
{
  "enabled": true
}
```

- Response body: optional (`204` or `{ "ok": true }`)

## Standard Error Envelope

Client expects backend errors to ideally return:

```ts
type BackendError = {
  code?: string; // machine-readable, e.g. "VALIDATION_ERROR"
  message?: string; // user-safe or operator-safe description
};
```

Recommended mapping:

- `400/422` -> validation
- `401/403` -> unauthorized/forbidden
- `429` -> rate-limited
- `5xx` -> server errors

## Notes For Backend Team

- `uploadedAtEpochSeconds` and `generatedAtEpochSeconds` are Unix epoch seconds in UTC.
- Enum values should be sent exactly as uppercase names shown above.
- Unknown enum values in responses are tolerated by client with safe defaults, but exact values are preferred.

