# Bazaar — 20 Marketplace Workflow Modules

This release exposes 20 owner-scoped workflow modules under `/api/v1/modules/{module}`. The UI contains a module-specific form for each workflow; Java validates required fields and value constraints before persistence in MySQL `module_records`. All records are scoped to the authenticated account. A record can optionally include `participantEmails` (an array of email addresses) so invited counterparties can view it and perform participant actions. Admin review actions are checked against the account role on the server.

## Delivered modules

| # | Module | Required payload | Main lifecycle |
|---:|---|---|---|
| 1 | `saved-searches` | `query` | ACTIVE → CANCELLED |
| 2 | `price-alerts` | `listingId`, `targetPrice` (> 0) | ACTIVE → PAUSED / CANCELLED |
| 3 | `reviews` | `sellerId`, `rating` (1–5), `review` | PENDING → IN_REVIEW → RESOLVED / REJECTED |
| 4 | `verification-requests` | `verificationType` | PENDING → IN_REVIEW → ACCEPTED / REJECTED |
| 5 | `business-accounts` | `businessName`, `businessType` | PENDING → ACCEPTED / REJECTED |
| 6 | `business-employees` | `businessId`, `email`, `role` | PENDING → ACCEPTED / REJECTED |
| 7 | `rental-bookings` | `listingId`, `startsAt`, `endsAt` | PENDING → CONFIRMED → IN_PROGRESS → COMPLETED |
| 8 | `exchange-requests` | `listingId`, `offeredTitle` | PENDING → COUNTERED / ACCEPTED / REJECTED |
| 9 | `video-inspections` | `listingId`, `startsAt` | PENDING → CONFIRMED → IN_PROGRESS → COMPLETED |
| 10 | `promotion-orders` | `listingId`, `packageCode` | PENDING → ACCEPTED / REJECTED |
| 11 | `subscriptions` | `planCode` | PENDING → ACCEPTED / REJECTED / CANCELLED |
| 12 | `contact-events` | `listingId`, `contactType` | OPEN → READ / CANCELLED |
| 13 | `support-tickets` | `subject`, `description` | OPEN → IN_REVIEW → RESOLVED |
| 14 | `comparison-lists` | `listingIds` (2–4 IDs) | ACTIVE → CANCELLED |
| 15 | `notification-devices` | `token`, `platform` | ACTIVE → PAUSED / CANCELLED |
| 16 | `notification-preferences` | `channels` object | ACTIVE → PAUSED |
| 17 | `moderation-appeals` | `listingId`, `reason` | PENDING → IN_REVIEW → RESOLVED / REJECTED |
| 18 | `listing-media` | `listingId`, `mediaUrl`, `mediaType` | OPEN → IN_REVIEW / REJECTED |
| 19 | `inspection-notes` | `listingId`, `notes` | OPEN → IN_REVIEW / RESOLVED |
| 20 | `seller-leads` | `listingId`, `leadType` | OPEN → READ / COMPLETED |

## API contract

- `GET /api/v1/modules/{module}` — list the current user's records.
- `POST /api/v1/modules/{module}` — create a validated record.
- `GET /api/v1/modules/{module}/{id}` — read a record as owner, participant or admin.
- `PUT /api/v1/modules/{module}/{id}` — owner edits a record while it is in an editable state.
- `POST /api/v1/modules/{module}/{id}/actions/{action}` — apply an allow-listed state transition.
- `GET /api/v1/modules/{module}?all=true` — admin-only moderation/operations listing.

The shared transition actions are `accept`, `reject`, `cancel`, `complete`, `confirm`, `start`, `pause`, `resume`, `resolve`, `review`, `counter`, and `mark-read`, subject to current-state and role checks. A transition not valid for the current state returns HTTP 409. Non-owner participant actions are limited to accept/reject/counter/confirm/complete/start. Approval/rejection of sensitive verification, business, promotion, subscription, review, appeal and moderation workflows is admin-only.

## Scope and integration boundaries

These are persistent, validated workflow modules, not a claim that every external provider action is completed. A business record does not itself verify a company; a promotion request does not charge or activate a paid placement; a subscription request does not create a billing contract; a push token record does not deliver a push notification; a video-inspection booking does not establish WebRTC media transport; and a verification request does not perform KYC. Those operations require the provider integrations and domain-specific transaction logic documented in `PROVIDER-SETUP.md` and `DELIVERY-STATUS.md`.

Rental overlap prevention and escrow/deposit handling, review eligibility against verified transactions, invitation email delivery, media upload signing/processing, and notification worker delivery are not represented as complete by these workflow records.
