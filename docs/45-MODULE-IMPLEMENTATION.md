# Bazaar 45-module delivery register

This register maps the supplied marketplace specification into 45 independently testable product modules. It is deliberately evidence-based: a module is not marked complete merely because a screen, table name, route example, or integration placeholder exists.

Status meanings:
- **Implemented baseline** — functional code exists in this archive for the described core flow; still requires local integration tests before production.
- **Partial** — some persistence/UI/contracts exist, but acceptance criteria are incomplete.
- **Provider-gated** — a real external provider is required and the adapter must be configured; credentials are never bundled.
- **Not implemented** — design/schema notes only or no complete end-to-end flow yet.

| # | Module | Current evidence/status | Remaining acceptance work |
|---:|---|---|---|
| 01 | Public marketplace website | Partial | SEO-rendered public pages, CMS content, help/safety/contact flows |
| 02 | Authentication and account | Implemented baseline | Email/phone verification, refresh rotation, recovery and security tests |
| 03 | Buyer account dashboard | Partial | Full account settings, sessions, devices, saved activity |
| 04 | Seller dashboard | Partial | Real lead funnel, analytics, inventory and promotions |
| 05 | Admin dashboard | Partial | Complete admin RBAC, audit explorer, finance and configuration screens |
| 06 | Premium design system | Partial | Accessibility audit, visual regression and all-screen polish |
| 07 | Mobile-first responsive UI | Partial | Test 320–414px and tablet/desktop across all routes |
| 08 | Homepage discovery | Partial | All sections fed by ranked live backend queries |
| 09 | Keyword and category search | Implemented baseline | Pagination, typo tolerance, relevance ranking and search tests |
| 10 | Advanced filters and sorting | Partial | Price, radius, condition, brand, seller, date and all sort modes |
| 11 | Natural-language search | Not implemented | Intent extraction, editable filters, Java search integration |
| 12 | Maps and location engine | Provider-gated | Places/geocoding, permission flow, geospatial queries, privacy fuzzing |
| 13 | Listing lifecycle | Implemented baseline | Drafts, media, full history, expiry, publish rules and concurrency tests |
| 14 | Dynamic category attributes | Partial | Admin CRUD, schema validation and category-specific filters |
| 15 | AI listing generator | Provider-gated | AI adapter implemented; connect Java auth/rate limits and seller workflow |
| 16 | AI price estimation | Provider-gated | Adapter implemented; Java comparable retrieval and model validation |
| 17 | AI visual search | Not implemented | Embeddings, vector index, image pipeline and relevance evaluation |
| 18 | AI voice search | Provider-gated | Transcription adapter implemented; intent parsing and search handoff |
| 19 | AI shopping assistant | Provider-gated | Adapter implemented; Java live-listing retrieval and grounded citation UI |
| 20 | Fraud detection | Partial | Rule endpoint implemented; event pipeline, evidence persistence, cases and appeals |
| 21 | Seller verification | Not implemented | Provider-backed OTP/email/KYC and consent/retention controls |
| 22 | Seller trust and reputation | Partial | Verified transaction reviews, anti-abuse and public trust metrics |
| 23 | Real-time chat | Partial — persistent REST messages, membership checks, read receipts and STOMP user delivery added | Attachments, typing/presence, client STOMP reconnect and abuse tooling |
| 24 | Offers and negotiation | Implemented baseline | Expiry, complete offer history, counterparty transitions and notifications |
| 25 | Product comparison | Partial — owner-scoped comparison-list records added | Listing compare retrieval, 2–4 item validation and comparison UI | 2–4 listing compare API/UI and missing-value handling |
| 26 | Watchlist and price alerts | Partial — saved-search and price-alert workflow records added | Event matching scheduler, deduplication and delivery worker | Saved-search persistence, event matching, dedupe and delivery worker |
| 27 | Video and 360 media | Not implemented | Secure uploads, transcode, thumbnails, playback and sequence viewer |
| 28 | Live video inspection | Partial — inspection scheduling workflow records added | WebRTC signalling, TURN, consent enforcement and abuse controls | WebRTC signalling, TURN, consent, scheduling and abuse controls |
| 29 | Call and WhatsApp contact | Not implemented | Privacy controls, consent and click-event tracking |
| 30 | Product exchange | Partial — exchange request workflow records added | Offered listing validation, inspection and completion workflow | Exchange offers, counteroffers, inspection and completion workflow |
| 31 | Rental marketplace | Partial — rental booking workflow records and additive availability/dispute tables added | Transactional overlap locking, deposits, cancellation and disputes | Availability locking, booking, deposits, cancellations and disputes |
| 32 | Nearby map marketplace | Provider-gated | Map/list synchronization and approximate public coordinates |
| 33 | Notification engine | Partial — notification preference/device records and outbox schema added | Delivery workers, provider integrations, retries and preferences enforcement | Durable inbox, preferences, push/email/SMS workers and retries |
| 34 | Seller analytics | Partial | Event ingestion, deduplication, aggregation and reporting UI |
| 35 | Promotions and monetisation | Partial — Razorpay order creation, HMAC verification and webhook signature validation added | Package catalogue, activation/refunds/invoices and full reconciliation | Razorpay orders, signature verification, idempotent webhooks and activation |
| 36 | Business seller accounts | Partial — business account/team workflow records and inventory schema added | Team permission enforcement, bulk import, GST invoice workflow | Teams, permissions, bulk import, inventory and GST invoice workflow |
| 37 | Admin moderation and fraud operations | Partial | Case queues, evidence, assignment, decisions, appeals and audit trail |
| 38 | Role-based access control | Partial | Full permission matrix enforced on every sensitive endpoint |
| 39 | Relational database and migrations | Partial | Flyway migration chain, constraints, indexes and migration tests |
| 40 | Versioned REST API and docs | Partial | Complete endpoint coverage, request/response schemas and contract tests |
| 41 | Security and privacy | Partial | Threat model, rate limits, refresh rotation, file scanning and penetration tests |
| 42 | Performance and scalability | Not implemented | Redis cache policy, background queues, OpenSearch and load tests |
| 43 | SEO and public indexing | Not implemented | SSR/prerender, sitemap, canonical URLs and structured data |
| 44 | Automated testing and QA | Partial | Unit/integration/E2E coverage for every acceptance journey |
| 45 | Deployment, observability and operations | Partial | CI/CD, secrets manager, backups, metrics, tracing, alerts and restore drill |

## Current executable capabilities

The Java service currently provides the baseline authentication, category/listing browse and CRUD, favorites, offers/counteroffers, reports and admin listing moderation described in `README.md`. The AI service now has configurable OpenAI-compatible adapters for listing copy assistance, price estimates from supplied comparables, rule-based fraud signals, grounded shopping assistance using supplied listing records, and audio transcription. These AI endpoints are not yet wired end-to-end through authenticated Java API routes.

## Release gate

Do not describe this archive as a completed production marketplace. The backend could not be compiled here because Maven is not installed; Docker is also unavailable; npm dependency installation timed out. Before deployment, run the commands in `scripts/verify-local.sh`, add integration/E2E coverage for the remaining modules, configure provider credentials, and complete a security/privacy review.


## Expanded implementation note (15 December 2026)
The codebase now includes `ModuleWorkflowController` for durable, owner-scoped workflow records across 23 domains, `ChatController` for persistent member-only conversations, authenticated STOMP CONNECT, and `RazorpayController` for provider order creation and HMAC validation. See `DELIVERY-STATUS.md` and `API.md` for exact route contracts and known gaps. Generic workflow records are not equivalent to the full specialised module acceptance criteria.
