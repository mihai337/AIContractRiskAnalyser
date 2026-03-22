# Backend API Contracts (Draft)

These are the endpoint contracts currently wired in the Android client. They are intentionally clean placeholders so you can adapt paths/payloads later.

Base URL comes from `BuildConfig.BACKEND_BASE_URL` and version prefix `/v1`.

## Auth

- All endpoints expect Firebase ID token in header:
  - `Authorization: Bearer <firebase_id_token>`

## PDF Text Extraction

- `POST /v1/contracts/extract-text`
- Request:

```json
{
  "fileName": "contract.pdf",
  "mimeType": "application/pdf",
  "base64Content": "...base64-pdf..."
}
```

- Response:

```json
{
  "text": "full contract text",
  "extractionEngine": "ocr+pdftext",
  "containsScannedPages": true
}
```

Server behavior should support:
- literal PDF text extraction
- OCR fallback for scanned pages/photos embedded in PDF

## Contract Persistence

- `GET /v1/contracts` -> list contracts
- `GET /v1/contracts/{contractId}` -> contract detail
- `POST /v1/contracts/{contractId}` -> upsert contract + analysis

Contract payload follows `ContractRecordDto` shape used in client.

## Rule Persistence

- `GET /v1/rules` -> list custom rules
- `POST /v1/rules/{ruleId}` -> upsert rule
- `POST /v1/rules/{ruleId}/enabled` -> update enabled state

Enabled toggle body:

```json
{
  "enabled": true
}
```

