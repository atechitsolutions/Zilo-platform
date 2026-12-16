# Provider setup

## AI service

The FastAPI service uses an OpenAI-compatible API surface. Set `AI_PROVIDER_API_KEY`, `AI_BASE_URL`, and `AI_MODEL` in the environment of the `ai-service` container. Audio transcription uses `AI_TRANSCRIPTION_MODEL`. The provider must support Chat Completions JSON mode for structured endpoints and an `/audio/transcriptions` endpoint for voice transcription. Endpoints fail closed with HTTP 503 when credentials are missing. Do not expose these variables to Vite/browser builds.

Implemented AI endpoints:
- `GET /health`
- `POST /v1/listing-assist`
- `POST /v1/price-estimate` (requires at least three supplied comparable asking prices)
- `POST /v1/fraud-assess` (transparent rule signals; not proof and never an automatic permanent ban)
- `POST /v1/shopping-assistant` (only reasons over listing records supplied by the Java backend)
- `POST /v1/voice/transcription` (audio upload capped at 15 MB; user confirmation required)

## Payments, identity, maps, storage and messaging

Razorpay, Cloudinary/S3, Google Maps/Places, Firebase, SMTP, SMS/OTP and authorised KYC providers are not activated by the AI adapter and must not be treated as operational until their server-side integrations, webhook validation, provider credentials, compliance reviews and end-to-end tests are completed. No real secrets are included in this repository.
