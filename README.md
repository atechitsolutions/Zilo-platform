# Bazaar — Full-stack classified marketplace engineering release

Bazaar is an original OLX-inspired marketplace codebase using React + TypeScript, Java 21 / Spring Boot, MySQL 8, and a Python FastAPI AI adapter. It includes a responsive marketplace UI, authenticated REST APIs, persistent chat, Razorpay server integration, and a set of owner-scoped workflow modules.

## Start locally

1. Install Docker Desktop with Docker Compose.
2. Copy `.env.example` to `.env`.
3. Set `JWT_SECRET` to a unique random value of at least 32 bytes. Keep all provider secrets private.
4. Run `docker compose up --build` from the project root.
5. Open `http://localhost:5173`.
6. API base: `http://localhost:8080/api/v1`; Swagger UI: `http://localhost:8080/swagger-ui/index.html`; AI health: `http://localhost:8000/health`.

### Local sample inventory

The local backend inserts eight clearly fictional marketplace listings once, into the real MySQL database, for browsing and manual flow checks. The cards use illustrative stock photos. Sign in as `demo@bazaar.local` with password `DemoBazaar!2026` to try seller actions. These are sample records, not real seller advertisements. Set `DEMO_DATA_ENABLED=false` in `.env` before starting if you do not want them. Disable demo data for any shared or production deployment. The seeder does not overwrite listings or recreate the inventory after it has been removed.

The MySQL container runs `database/init.sql` and the additive workflow DDL in `database/marketplace-extensions.sql` on first initialisation. Existing persistent volumes are not reinitialised automatically. Hibernate `ddl-auto=update` is retained for local development; replace it with reviewed Flyway migrations and `validate` before production.

## Core implemented paths

- Registration/login with BCrypt and signed JWT.
- Public listing browse, keyword/category/city search, basic price/condition filters, sort and pagination.
- Listing create/update/pause/sold, seller view, categories, favourites, offers/counteroffers, reports and baseline admin moderation.
- Persistent buyer/seller conversations, membership-protected message history, read receipts and STOMP user destination delivery. STOMP CONNECT requires a JWT.
- Owner-scoped persistent workflow records for saved searches, price alerts, verification requests, business accounts/team, rental bookings, exchange requests, video inspections, promotions, subscriptions, contacts, support, comparisons, notification preferences/devices, appeals, media, CMS drafts, search events and seller leads.
- Razorpay server-side order creation, payment signature verification and webhook signature validation. Configure test credentials and webhook endpoint to activate it.
- Authenticated Java-to-FastAPI proxy for listing assistance, price estimates, fraud assessment and grounded shopping assistance.
- Python AI service: provider-backed listing copy, asking-price estimate from supplied comparables, explainable rule-based risk signals, grounded assistant and speech transcription.
- Docker Compose for MySQL, Redis, Spring Boot API, React frontend and AI service.

## Important workflow API

`GET/POST /api/v1/modules/{module}` stores and lists owner-scoped workflow records. Supported module names are documented in `docs/API.md`. `POST /api/v1/modules/{module}/{id}/actions/{action}` enforces allow-listed status transitions. These generic records provide persistent workflow foundations; they do not replace the specialised business logic and user journeys described in the 45-module acceptance specification.

## Provider configuration

- Razorpay: `RAZORPAY_KEY_ID`, `RAZORPAY_KEY_SECRET`, `RAZORPAY_WEBHOOK_SECRET`.
- AI: `AI_PROVIDER_API_KEY`, `AI_BASE_URL`, `AI_MODEL`.
- Maps, media storage, SMTP, SMS/OTP and Firebase: provider setup values in `.env.example`.
- Aadhaar/KYC must only be integrated through an authorised compliant provider. No Aadhaar credentials or sensitive identifiers should be stored by this application.
- Video calls require WebRTC signalling and TURN infrastructure; no call recording is implemented.

## Build and verification

- Frontend: `cd frontend && npm install && npm run build && npm test`.
- Backend: `cd backend && mvn test`.
- AI: `python -m py_compile ai-service/app.py`.
- Full stack: `docker compose up --build` and run browser/API end-to-end journeys.

Python syntax/smoke checks and YAML parsing passed in the packaging environment. npm dependency installation timed out, Maven and Docker were unavailable, so the React production build, Java compilation, container startup and full E2E suite could not be verified here. See `docs/DELIVERY-STATUS.md` for a precise gap list.

## Production warning

This is an expanded development release, **not a fully completed or production-certified 45-module commercial platform**. The remaining work includes provider-backed media uploads and processing, full Google Maps/geospatial search, OTP/KYC, vector-based visual search, voice intent-to-search, durable notification delivery workers, transactional rental availability/deposits, WebRTC/TURN, verified-transaction review protections, complete promotion activation/refunds/invoices, full RBAC and admin finance operations, SSR SEO, distributed rate limits/queues, observability, backups, penetration testing and complete acceptance/E2E tests. Do not deploy commercially until these are implemented and verified.

## Original 20 workflow modules (included in the 45-module delivery)

The workspace now presents 20 distinct workflow forms with module-specific required fields and API-side validation: saved searches, price alerts, reviews, verification requests, business accounts, business employees, rental bookings, exchange requests, video inspections, promotion orders, subscriptions, contact events, support tickets, comparison lists, notification devices, notification preferences, moderation appeals, listing media, inspection notes and seller leads. See `docs/20-MODULE-DELIVERY.md` for payload contracts, status transitions and explicit provider boundaries.

These 20 workflows are implemented as validated persistent records and owner/participant-scoped state machines. They are not all equivalent to full external-service transactions; the delivery document identifies the remaining integration boundaries instead of claiming those services are live.


## 45 workflow modules

The authenticated workspace now exposes 45 persistent workflow modules (20 original workflows plus 25 added in `docs/25-MODULE-DELIVERY.md`). Run `python scripts/verify-45-workflows.py` to check that the Java module registry, React workspace cards, and module form schemas stay in sync. All workflow records use the authenticated `/api/v1/modules/{module}` API and the MySQL `module_records` table. This is a workflow-management layer; provider-backed execution (payments/refunds, email/SMS/push delivery, KYC, maps, media processing, WebRTC, visual embeddings and spreadsheet parsing) must not be considered active unless configured and separately tested.
