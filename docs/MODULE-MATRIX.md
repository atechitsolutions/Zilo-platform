# Module coverage and honest readiness

| Domain | Current package | Readiness |
|---|---|---|
| Authentication / roles | Spring Security, BCrypt, JWT, role checks | Implemented baseline |
| Categories | Seeded categories and category browse | Implemented baseline; admin CRUD extension required |
| Listings | Create, edit, search, detail, pause, sold, review states | Implemented baseline |
| Favourites | Add/remove/list | Implemented baseline |
| Offers | Create, counter, accept, reject | Implemented baseline; full negotiation audit trail needed |
| Reports / moderation | Report creation, pending queue, approve/reject | Implemented baseline |
| Buyer/seller UI | Responsive React routes and forms | Implemented baseline |
| Admin dashboard | Counts and moderation endpoints | Implemented baseline |
| Seller analytics | View counter and listing count primitives | Partial; event analytics pipeline required |
| Chat / presence | STOMP endpoint | Infrastructure scaffold; persistence, membership checks and UI remain to be completed |
| Payments / promotions | Environment placeholders | Not activated; Razorpay keys/webhook verification required |
| AI listing / pricing / fraud / visual search | FastAPI boundary | Provider adapter required; safely returns 503 until configured |
| Maps / geocoding | UI location default only | Requires Google credentials and geospatial query implementation |
| Media upload | URL field only | Requires Cloudinary/S3 upload service and signed upload flow |
| OTP / KYC | Provider config boundary documented | Requires authorised provider and compliance review |
| Push / email / SMS | Deployment integration points | Requires Firebase/SMTP/SMS credentials and workers |
| Rental / exchange / video inspection / WebRTC / 360 | Architecture requirements documented | Not implemented in this baseline |
| PWA / SEO prerender / OpenSearch | Extension points documented | Not implemented |

This matrix is intentionally explicit so the delivery does not misrepresent provider-dependent or unfinished modules as operational.
