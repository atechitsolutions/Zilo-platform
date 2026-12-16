# Bazaar delivery status — unified 45-workflow development release

## Implemented in this archive
- Responsive React/Vite marketplace shell with listing browse/detail/create, registration/login, account, favourites, message inbox and a 20-module workspace.
- Java Spring Boot baseline with JWT authentication, BCrypt password hashing, categories, listing CRUD/status actions, favourites, offers, reports and basic moderation.
- Persistent buyer/seller conversations, membership-protected message history, read receipts, STOMP user destination delivery and JWT validation on STOMP CONNECT.
- 20 distinct workflow modules with dedicated frontend forms, server-side required-field validation, persisted MySQL records, owner scoping, optional participant email access and allow-listed status transitions.
- Admin-only queue listing and admin-only review/resolve operations for the restricted workflow types.
- Razorpay server-side order creation, payment signature verification, webhook signature validation and payment-order state protection. Provider credentials and end-to-end account setup are still required.
- Python FastAPI adapters for listing assistance, asking-price estimates from supplied comparables, explainable fraud signals, grounded shopping assistance and speech transcription.
- Additive MySQL extension DDL, Docker Compose, environment examples, API and module delivery documentation.

## Original 20 workflow modules (included in the unified 45-module release)
Saved searches; price alerts; reviews; verification requests; business accounts; business employees; rental bookings; exchange requests; video inspections; promotion orders; subscriptions; contact events; support tickets; comparison lists; notification devices; notification preferences; moderation appeals; listing media; inspection notes; seller leads.

See `20-MODULE-DELIVERY.md` for required payloads, state transitions, API routes and exact integration boundaries.

## Not represented as complete
A workflow record is not the same as the external or transactional system it may eventually trigger. This release does not claim complete Google Maps/Places geospatial search; Cloudinary/S3 signed uploads, malware scanning or transcoding; OTP delivery/full KYC; image embeddings/vector search; voice intent-to-search; scheduled price-alert matching and delivery workers; verified-transaction review eligibility; full business employee permission enforcement/inventory imports; rental overlap locks, deposits or refunds; exchange inspection/settlement; WebRTC signalling/TURN; push/email/SMS delivery workers; promotion payment-to-placement activation/refunds/invoices; full subscription billing; complete finance/admin analytics; SSR/prerender SEO; distributed rate limiting, queue processing, audit retention, CI/CD, backups, observability or penetration testing.

External services require valid provider credentials and account configuration. No secrets are included. Aadhaar/KYC must use an authorised provider and legal review. Razorpay production activation requires a configured account/webhook and reconciliation tests.

## Verification performed in this environment
- 20-module registry consistency script: passed (backend registry, validation map and frontend forms match).
- Python AI service syntax check: passed.
- Docker Compose YAML parse: passed.
- Frontend dependency installation: timed out; TypeScript/Vite production build not verified. The global TypeScript check cannot resolve React/Axios packages because dependencies are not installed.
- Maven is unavailable; Java/Spring compilation and JUnit tests not verified.
- Docker is unavailable; multi-container startup and browser E2E tests not verified.

## Release decision
This is a 20-workflow development release, **not a production-certified commercial marketplace**. Do not deploy commercially until the integration boundaries above are implemented and the full backend/frontend/E2E/security test suites pass.


## 16 December 2026 — Additional 25 workflow modules

Added modules 21–45 to the authenticated React workspace and Java workflow registry. Each has a dedicated form schema, required-field validation, durable `module_records` persistence, owner/participant visibility and shared state actions. Sensitive CMS, banner, category schema, audit, fraud, moderation, invoice, promotion catalogue, campaign, email-template and SEO configuration records are administrator-gated. Numeric validation covers positive monetary values, inventory quantity, promotion click/impression consistency and listing quality scores.

Static consistency verification: `python scripts/verify-45-workflows.py` checks 45 matching Java and frontend module keys and a form schema for each. This check is not a substitute for Java compilation, TypeScript production build, API integration tests or provider end-to-end tests. See `docs/25-MODULE-DELIVERY.md` for the full added module list and explicit boundaries.
