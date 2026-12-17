# Bazaar Requirement Status

Status meanings:
- **Working**: verified through the browser and/or authenticated API plus persisted data.
- **Partly working**: a usable flow exists, but acceptance requirements or integrations remain incomplete.
- **Missing**: not verified as operational or requires external credentials/provider setup.

## Priority workflows

| Feature | Status | Evidence |
|---|---|---|
| Login | Working | Demo account login reached `/account`, account identity loaded, and `/me/listings` returned seller listings. |
| Selling | Working | Authenticated API created listing ID 9 with `PENDING_REVIEW`; `/me/listings` returned the seller's list. Sell form now validates token/category/price and normalizes optional image URLs. |
| Listings on homepage | Working | Browser displayed live cards; API returned 8 listings; cards navigated to product detail routes. |
| Search | Working | Browser search for `iPhone` navigated to `/?q=iPhone` and showed the iPhone listing. |
| Search recommendation | Working | Spring recommendations are based on live viewed/saved/search activity plus popular and recent listings; new visitors receive live public listings. |
| Product page | Working | Browser loaded listing 2 with title, description, price, location, seller, view count, chat, save, share and offer controls. |
| Chat | Working | Fresh buyer created a conversation, sent a message, and the API returned the persisted message. |
| Offers | Working | Fresh buyer created an offer with `PENDING` status for listing 2. |
| Admin | Partly working | Admin routes enforce JWT/RBAC and listing moderation queues exist, but no admin account or complete admin UI/operation suite was verified. |
| Payments | Missing | Razorpay adapter exists, but no provider credentials were configured and authenticated payment requests returned an internal provider-unavailable state. |
| AI | Missing | FastAPI and Java proxy exist, but no provider key/service credentials were configured and authenticated AI requests did not produce a real result. |

## Core public and account features

| Feature | Status |
|---|---|
| Homepage and category discovery | Working |
| Category pages | Working |
| Listing detail | Working |
| Keyword/category/city search | Partly working |
| Advanced filters and sorting | Partly working |
| Seller profiles | Partly working |
| Registration | Working |
| Login/logout | Working |
| Forgot password/reset | Partly working |
| Account/dashboard | Working |
| My listings | Working |
| Listing edit/pause/sold | Partly working |
| Favourites | Working |
| Saved searches | Partly working |
| Notifications | Partly working |
| Buyer/seller messages | Working |
| Offers/counteroffers | Partly working |
| Transaction history | Missing |
| Profile settings | Partly working |
| Verification centre | Missing |
| Security settings | Missing |
| Help/safety/about/contact/privacy/terms pages | Working |

## Seller features

| Feature | Status |
|---|---|
| Seller dashboard | Partly working |
| Listing management | Working |
| Lead management | Partly working |
| Listing analytics | Partly working |
| Promotion management | Missing |
| Business account | Partly working |
| Subscription management | Missing |
| Seller communication | Working |

## Admin features

| Feature | Status |
|---|---|
| Admin dashboard | Partly working |
| User management | Partly working |
| Listing approval/rejection | Partly working |
| Category management | Missing |
| Moderation | Partly working |
| Fraud operations | Missing |
| Payments | Missing |
| Promotions | Missing |
| Reports | Partly working |
| Verification | Missing |
| Analytics | Missing |
| CMS | Partly working |
| System configuration | Missing |

## Provider and infrastructure features

| Feature | Status |
|---|---|
| Spring Boot REST API | Working |
| MySQL-backed configuration | Partly working |
| Local H2 runtime profile | Working |
| Flyway migrations | Missing |
| Redis | Missing |
| WebSocket/STOMP infrastructure | Partly working |
| SMTP email | Missing |
| SMS OTP | Missing |
| Firebase push | Missing |
| Cloudinary/S3 uploads | Missing |
| Google Maps/Places/geocoding | Missing |
| Razorpay | Missing |
| OpenSearch | Missing |
| Docker Compose | Not verified from this environment |
| AI listing assistance | Missing |
| AI price estimation | Missing |
| AI fraud scoring | Missing |
| AI visual search | Missing |
| Voice search | Missing |
| AI shopping assistant | Missing |
| Mobile responsive CSS | Working |
| Automated test suite | Partly working |

## 45 workflow modules

All 45 workflow keys exist in both Java and React. These are workflow records, not evidence of external provider execution.

| Modules | Status |
|---|---|
| 01 Public marketplace website | Working |
| 02 Authentication/account | Working |
| 03 Buyer account dashboard | Partly working |
| 04 Seller dashboard | Partly working |
| 05 Admin dashboard | Partly working |
| 06 Premium design system | Working |
| 07 Mobile-first responsive UI | Working |
| 08 Homepage discovery | Working |
| 09 Keyword/category search | Working |
| 10 Advanced filters/sorting | Partly working |
| 11 Natural-language search | Missing |
| 12 Maps/location engine | Missing |
| 13 Listing lifecycle | Working |
| 14 Dynamic category attributes | Partly working |
| 15 AI listing generator | Missing |
| 16 AI price estimation | Missing |
| 17 AI visual search | Missing |
| 18 AI voice search | Missing |
| 19 AI shopping assistant | Missing |
| 20 Fraud detection | Partly working |
| 21 Seller verification | Missing |
| 22 Trust/reputation | Partly working |
| 23 Real-time chat | Working |
| 24 Offers/negotiation | Working |
| 25 Product comparison | Partly working |
| 26 Watchlist/price alerts | Partly working |
| 27 Video/360 media | Missing |
| 28 Live video inspection | Partly working |
| 29 Call/WhatsApp contact | Missing |
| 30 Product exchange | Partly working |
| 31 Rental marketplace | Partly working |
| 32 Nearby map marketplace | Missing |
| 33 Notification engine | Partly working |
| 34 Seller analytics | Partly working |
| 35 Promotions/monetisation | Missing |
| 36 Business seller accounts | Partly working |
| 37 Admin moderation/fraud | Partly working |
| 38 RBAC | Partly working |
| 39 Relational database/migrations | Partly working |
| 40 REST API/docs | Working |
| 41 Security/privacy | Partly working |
| 42 Performance/scalability | Missing |
| 43 SEO/public indexing | Missing |
| 44 Testing/QA | Partly working |
| 45 Deployment/operations | Missing |

## Validation performed

- Frontend production build passed.
- Spring Boot backend test passed.
- Local backend health endpoint returned `UP`.
- Login, seller listing creation, homepage listings, iPhone search, product detail, buyer chat, and buyer offers were exercised against the running API.
- 45 Java/React workflow keys were counted as 45 each.

## Search and recommendation validation

| Feature | Status | Evidence |
|---|---|---|
| Keyword/title/description/category/city search | Working | Spring `/api/v1/search` searches live `PUBLISHED` listings and category names. |
| Natural query parsing | Working | Query parsing extracted price limits, city, and brand from rules such as `iPhone under 30000 near Ghaziabad`. |
| Typo tolerance | Working | A misspelled `iphne` query returned phone listings through a small Levenshtein match. |
| Search suggestions | Working | `/api/v1/search/suggestions` returned real listing/category title suggestions. |
| Recent searches | Working | Authenticated search history is persisted through `search_history`. |
| Trending searches | Working | `/api/v1/search/trending` is derived from persisted real search history. |
| Combined filters | Working | Category, city, price, condition, and sort parameters are applied in the Spring search API and kept in the React URL. |
| Empty results | Working | Unknown queries return `total: 0`, nearby-city suggestions, and an empty-state UI. |
| Featured/fresh/trending/near-you recommendations | Working | `/api/v1/recommendations/home` returned real live listing sections from MySQL/H2 data. |
| Similar listings | Working | `/api/v1/recommendations/similar/{id}` returns same-category/near-price/nearby listings. |
| 200-listing inventory | Working | The attached CSV seed loaded 200 `PUBLISHED` rows. API pagination fetched all 200; all 200 have Unsplash image URLs. |

## Still not done

- Real MySQL installation credentials and persistent Docker database startup are external environment blockers.
- Distance filtering needs coordinates and a geospatial distance calculation provider.
- Subcategory CRUD and category-specific filter metadata need complete admin configuration.
- Verified seller means email/phone or approved business status; no identity/KYC provider is connected.
- Full-text MySQL `MATCH()` indexing can be added when running against a reviewed Flyway migration and MySQL, while local H2 uses the portable Java search fallback.
