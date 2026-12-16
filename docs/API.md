# API quick reference

Base: `/api/v1`

- `POST /auth/register`, `POST /auth/login`
- `GET /categories`
- `GET /listings?q=&city=&categoryId=`, `GET /listings/{id}`
- `POST /listings`, `PUT /listings/{id}`, `POST /listings/{id}/pause`, `POST /listings/{id}/sold`, `GET /me/listings`
- `POST /favorites/{listingId}`, `DELETE /favorites/{listingId}`, `GET /favorites`
- `POST /offers`, `GET /offers`, `POST /offers/{id}/counter`, `/accept`, `/reject`
- `POST /reports`
- Admin: `GET /admin/dashboard`, `GET /admin/listings/pending`, `POST /admin/listings/{id}/approve`, `/reject`
- AI adapter: `POST http://localhost:8000/v1/listing-assist`

Swagger UI is available at `/swagger-ui.html`.

## Expanded workflow APIs (JWT required)

The module registry provides durable, owner-scoped workflow records for these modules:
`saved-searches`, `price-alerts`, `chat-messages`, `reviews`, `verification-requests`,
`business-accounts`, `business-employees`, `rental-bookings`, `exchange-requests`,
`video-inspections`, `promotion-orders`, `subscriptions`, `contact-events`, `support-tickets`,
`comparison-lists`, `notification-devices`, `notification-preferences`, `moderation-appeals`,
`listing-media`, `inspection-notes`, `cms-content`, `search-events`, `seller-leads`.

- `GET /api/v1/modules/{module}` — list current user's records.
- `POST /api/v1/modules/{module}` — create `{ "payload": { ... } }`.
- `GET /api/v1/modules/{module}/{id}` — retrieve owned record.
- `PUT /api/v1/modules/{module}/{id}` — update editable record.
- `POST /api/v1/modules/{module}/{id}/actions/{action}` — allow-listed state transition (`accept`, `reject`, `cancel`, `complete`, `confirm`, `start`, `pause`, `resume`, `resolve`, `review`, `counter`, `mark-read`).
- `GET /api/v1/modules/{module}?all=true` — administrator-only queue.

These generic workflows persist user-owned JSON records and state transitions. They are not substitutes for specialised provider workflows, domain-specific validation, or the full acceptance criteria in the module register.

## Persistent chat
- `POST /api/v1/conversations` with `{ "listingId": 123 }` starts or retrieves a buyer/seller conversation.
- `GET /api/v1/conversations` lists conversations for the signed-in user.
- `GET /api/v1/conversations/{id}/messages` returns conversation history (membership enforced).
- `POST /api/v1/conversations/{id}/messages` with `{ "body": "..." }` persists and sends a message.
- `POST /api/v1/conversations/{id}/read` marks incoming messages read.
- STOMP endpoint `/ws`; authenticated clients must send `Authorization: Bearer <JWT>` in the STOMP CONNECT headers and subscribe to `/user/queue/conversations/{id}`. The REST endpoints enforce membership; do not expose public conversation topics.

## Razorpay
- `POST /api/v1/payments/create-order` with `{ "amountPaise": 19900, "receipt": "optional-reference" }` creates a real Razorpay order when server credentials are configured.
- `POST /api/v1/payments/verify` validates the HMAC signature and order ownership.
- `POST /api/v1/payments/webhook` validates `X-Razorpay-Signature` against the raw request body.

Razorpay endpoints return a configuration error when credentials are absent. Use test credentials and configure the webhook URL before testing; never trust client-only checkout success.


## Additional endpoints
- `GET /api/v1/compare?ids=1,2` — retrieve 2–4 currently published listing records for comparison.
- `POST /api/v1/ai/listing-description` — authenticated proxy to configured AI listing assistant.
- `POST /api/v1/ai/price-estimate` — authenticated proxy; requires at least three real comparable asking prices in request data.
- `POST /api/v1/ai/fraud-analysis` — authenticated explainable risk assessment; review signals are not automatic proof.
- `POST /api/v1/ai/shopping-assistant` — authenticated, grounded assistant; Java caller must supply live listing records.
