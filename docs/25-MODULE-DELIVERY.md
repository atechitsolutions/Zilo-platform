# Bazaar — Additional 25 Marketplace Workflow Modules (Modules 21–45)

This increment adds 25 additional authenticated workflow modules to the existing 20-module workspace. Each module has a dedicated frontend form and record list. The Java API validates required fields and selected numeric constraints, persists records in MySQL `module_records`, enforces owner/participant access, and restricts sensitive operational configuration/investigation records to administrator roles.

## Added modules

| # | Module key | Purpose | Required payload |
|---:|---|---|---|
| 21 | `cms-pages` | Help, safety and policy page content | `slug`, `title`, `body` |
| 22 | `homepage-banners` | Homepage campaign banner metadata | `title`, `imageUrl`, `targetUrl` |
| 23 | `category-attributes` | Dynamic category field definitions | `categoryId`, `attributeName`, `fieldType` |
| 24 | `listing-history-records` | Auditable listing event notes | `listingId`, `eventType`, `description` |
| 25 | `bulk-listing-imports` | Track seller CSV/XLSX import jobs | `fileName`, `storageUrl`, `format` |
| 26 | `inventory-adjustments` | Business SKU stock adjustments | `businessId`, `sku`, `quantity` |
| 27 | `team-invitations` | Business staff invitation records | `businessId`, `email`, `role` |
| 28 | `admin-audit-notes` | Operational audit annotations | `subjectType`, `subjectId`, `note` |
| 29 | `fraud-cases` | Fraud investigation case intake | `subjectType`, `subjectId`, `riskLevel`, `reason` |
| 30 | `moderation-cases` | Content/account moderation cases | `targetType`, `targetId`, `reason` |
| 31 | `refund-requests` | Refund review request | `paymentReference`, `amount`, `reason` |
| 32 | `invoices` | Invoice record registration | `invoiceNumber`, `customerName`, `amount` |
| 33 | `promotion-packages` | Promotion product catalogue metadata | `code`, `name`, `price`, `durationDays` |
| 34 | `promotion-performance` | Promotion impressions and clicks | `promotionOrderId`, `impressions`, `clicks` |
| 35 | `search-analytics` | Search demand record | `query`, `resultCount` |
| 36 | `seller-analytics-reports` | Date-bounded report request | `periodStart`, `periodEnd`, `reportType` |
| 37 | `notification-campaigns` | Campaign draft/schedule metadata | `campaignName`, `channel`, `message` |
| 38 | `email-templates` | Transactional email template metadata | `templateCode`, `subject`, `body` |
| 39 | `seo-pages` | Route metadata for SEO management | `path`, `metaTitle`, `metaDescription` |
| 40 | `saved-locations` | User's frequently used places | `label`, `city` |
| 41 | `map-listing-reports` | Listing coordinate record | `listingId`, `latitude`, `longitude` |
| 42 | `visual-search-jobs` | Visual search request tracking | `imageUrl`, `statusRequested` |
| 43 | `ai-assistant-feedback` | Rating and feedback on assistant output | `conversationId`, `rating`, `feedback` |
| 44 | `blocked-users` | User communication block record | `blockedEmail`, `reason` |
| 45 | `listing-quality-reviews` | Listing content quality review | `listingId`, `qualityScore`, `notes` |

## API and lifecycle

All modules use the common authenticated API:

- `GET /api/v1/modules/{module}` — list the current user's records.
- `POST /api/v1/modules/{module}` — create a validated record.
- `GET /api/v1/modules/{module}/{id}` — read as owner, participant or admin.
- `PUT /api/v1/modules/{module}/{id}` — owner edits while the record is editable.
- `POST /api/v1/modules/{module}/{id}/actions/{action}` — apply an allow-listed state transition.
- `GET /api/v1/modules/{module}?all=true` — administrator-only listing.

Shared transitions are `accept`, `reject`, `cancel`, `complete`, `confirm`, `start`, `pause`, `resume`, `resolve`, `review`, `counter`, and `mark-read`, subject to state and role checks. Admin-managed CMS, banner, category schema, audit, fraud, moderation, invoice, promotion catalogue, campaign, email-template and SEO records require an administrator to create or edit them. Numeric checks reject non-positive monetary values, invalid inventory quantities, clicks greater than impressions, and quality scores outside 1–5.

## Scope and integration boundaries

These are persistent workflow records and management forms, not substitutes for specialised production subsystems. For example, a bulk import record does not parse and validate a spreadsheet; a promotion package record does not charge a buyer or activate placement; a refund request does not issue a refund; a campaign record does not deliver push/SMS/email; a visual-search job record does not compute embeddings; and a saved location record does not invoke Google Places. Those integrations remain provider/service work and are explicitly tracked in `docs/45-MODULE-IMPLEMENTATION.md` and `docs/DELIVERY-STATUS.md`.
