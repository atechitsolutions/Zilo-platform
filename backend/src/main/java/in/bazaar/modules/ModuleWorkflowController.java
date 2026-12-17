package in.bazaar.modules;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import in.bazaar.domain.ModuleRecord;
import in.bazaar.repo.ModuleRecordRepository;
import in.bazaar.repo.UserRepository;
import in.bazaar.domain.User;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.time.Instant;
import java.util.*;

/**
 * Durable workflow storage for marketplace domains whose provider or richer UI is optional.
 * This is intentionally a typed module registry, not a claim that external services are configured.
 * Ownership is enforced server-side and state changes are allow-listed per workflow.
 */
@RestController
@RequestMapping("/api/v1/modules")
public class ModuleWorkflowController {
 private static final Set<String> MODULES=Set.of(
  "saved-searches","price-alerts","reviews","verification-requests",
  "business-accounts","business-employees","rental-bookings","exchange-requests",
  "video-inspections","promotion-orders","subscriptions","contact-events","support-tickets",
  "comparison-lists","notification-devices","notification-preferences","moderation-appeals",
  "listing-media","inspection-notes","seller-leads",
  "cms-pages","homepage-banners","category-attributes","listing-history-records","bulk-listing-imports",
  "inventory-adjustments","team-invitations","admin-audit-notes","fraud-cases","moderation-cases",
  "refund-requests","invoices","promotion-packages","promotion-performance","search-analytics",
  "seller-analytics-reports","notification-campaigns","email-templates","seo-pages","saved-locations",
  "map-listing-reports","visual-search-jobs","ai-assistant-feedback","blocked-users","listing-quality-reviews"
 );
 private static final Set<String> ADMIN_MANAGED=Set.of("cms-pages","homepage-banners","category-attributes","admin-audit-notes","fraud-cases","moderation-cases","invoices","promotion-packages","notification-campaigns","email-templates","seo-pages");
 private static final Set<String> ADMIN_ROLES=Set.of("ADMIN","SUPER_ADMIN","MODERATOR","FRAUD_ANALYST","FINANCE_ADMIN","CUSTOMER_SUPPORT","CATEGORY_MANAGER","MARKETING_MANAGER");
 private final ModuleRecordRepository records; private final UserRepository users; private final ObjectMapper mapper;
 public ModuleWorkflowController(ModuleRecordRepository records,UserRepository users,ObjectMapper mapper){this.records=records;this.users=users;this.mapper=mapper;}
 public record CreateRecord(@NotNull Map<String,Object> payload){}
 public record ActionRequest(String note, Map<String,Object> data){}

 @GetMapping("/{module}")
 public List<Map<String,Object>> list(@PathVariable String module, Authentication auth, @RequestParam(defaultValue="false") boolean all){
  checkModule(module); boolean admin=admin(auth);
  if(all&&!admin) throw new ResponseStatusException(HttpStatus.FORBIDDEN,"Administrator permission required");
  List<ModuleRecord> rows=records.findTop200ByModuleNameOrderByCreatedAtDesc(module);
  if(!all) rows=rows.stream().filter(r->r.ownerEmail.equalsIgnoreCase(auth.getName())||participants(r).contains(auth.getName().toLowerCase(Locale.ROOT))).toList();
  return rows.stream().map(this::view).toList();
 }
 @PostMapping("/{module}")
 @ResponseStatus(HttpStatus.CREATED)
 public Map<String,Object> create(@PathVariable String module,@Valid @RequestBody CreateRecord request,Authentication auth){
  checkModule(module); if(ADMIN_MANAGED.contains(module)&&!admin(auth)) throw new ResponseStatusException(HttpStatus.FORBIDDEN,"Administrator permission required"); validatePayload(module, request.payload());
  ModuleRecord row=new ModuleRecord(); row.moduleName=module; row.ownerEmail=auth.getName(); row.status=initialStatus(module);
  row.payloadJson=encode(request.payload()); row=records.save(row); return view(row);
 }
 @GetMapping("/{module}/{id}")
 public Map<String,Object> get(@PathVariable String module,@PathVariable Long id,Authentication auth){return view(ownedOrAdmin(module,id,auth));}
 @PutMapping("/{module}/{id}")
 public Map<String,Object> update(@PathVariable String module,@PathVariable Long id,@RequestBody CreateRecord request,Authentication auth){
  ModuleRecord row=ownedOrAdmin(module,id,auth); if(ADMIN_MANAGED.contains(module)&&!admin(auth)) throw new ResponseStatusException(HttpStatus.FORBIDDEN,"Administrator permission required"); if(!row.ownerEmail.equals(auth.getName())) throw new ResponseStatusException(HttpStatus.FORBIDDEN);
  if(!Set.of("OPEN","DRAFT","REQUESTED","PENDING").contains(row.status)) throw new ResponseStatusException(HttpStatus.CONFLICT,"This workflow record can no longer be edited");
  validatePayload(module, request.payload()); row.payloadJson=encode(request.payload()); row.updatedAt=Instant.now(); return view(records.save(row));
 }
 @PostMapping("/{module}/{id}/actions/{action}")
 public Map<String,Object> action(@PathVariable String module,@PathVariable Long id,@PathVariable String action,@RequestBody(required=false) ActionRequest request,Authentication auth){
  ModuleRecord row=ownedOrAdmin(module,id,auth); boolean isOwner=row.ownerEmail.equals(auth.getName()); boolean isAdmin=admin(auth);
  boolean participant=participants(row).contains(auth.getName().toLowerCase(Locale.ROOT));
  if(!isOwner&&!participant&&!isAdmin) throw new ResponseStatusException(HttpStatus.FORBIDDEN);
  if(!isOwner&&!isAdmin&&!Set.of("accept","reject","counter","confirm","complete","start").contains(action))
   throw new ResponseStatusException(HttpStatus.FORBIDDEN,"Only the record owner or an administrator can perform this action");
  String next=transition(module,row.status,action,isAdmin);
  if(request!=null&&request.data()!=null){Map<String,Object> payload=decode(row.payloadJson);payload.putAll(request.data());row.payloadJson=encode(payload);}
  row.status=next;row.updatedAt=Instant.now();return view(records.save(row));
 }
 @DeleteMapping("/{module}/{id}")
 @ResponseStatus(HttpStatus.NO_CONTENT)
 public void delete(@PathVariable String module,@PathVariable Long id,Authentication auth){
  ModuleRecord row=ownedOrAdmin(module,id,auth);
  if(!row.ownerEmail.equals(auth.getName())) {
   throw new ResponseStatusException(HttpStatus.FORBIDDEN,"Only the record owner can delete this record");
  }
  if(!Set.of("OPEN","DRAFT","REQUESTED","PENDING","ACTIVE").contains(row.status)) {
   throw new ResponseStatusException(HttpStatus.CONFLICT,"Finalized workflow records cannot be deleted");
  }
  records.delete(row);
 }
 private ModuleRecord ownedOrAdmin(String module,Long id,Authentication auth){checkModule(module);ModuleRecord row=records.findByIdAndModuleName(id,module).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND));if(!row.ownerEmail.equals(auth.getName())&&!participants(row).contains(auth.getName().toLowerCase(Locale.ROOT))&&!admin(auth))throw new ResponseStatusException(HttpStatus.FORBIDDEN);return row;}
 private Set<String> participants(ModuleRecord row){Object value=decode(row.payloadJson).get("participantEmails");if(!(value instanceof List<?> list))return Set.of();Set<String> emails=new HashSet<>();for(Object item:list)if(item!=null)emails.add(item.toString().toLowerCase(Locale.ROOT));return emails;}
 private void checkModule(String m){if(!MODULES.contains(m))throw new ResponseStatusException(HttpStatus.NOT_FOUND,"Unknown module");}
 private boolean admin(Authentication a){return users.findByEmail(a.getName()).map(u->ADMIN_ROLES.contains(u.role)).orElse(false);}
 private void validatePayload(String module, Map<String,Object> p){
  if(p==null||p.isEmpty())throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"payload must not be empty");
  if(p.size()>80)throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Too many payload fields");
  Map<String,List<String>> required=Map.ofEntries(
   Map.entry("saved-searches",List.of("query")), Map.entry("price-alerts",List.of("listingId","targetPrice")),
   Map.entry("reviews",List.of("sellerId","rating","review")), Map.entry("verification-requests",List.of("verificationType")),
   Map.entry("business-accounts",List.of("businessName","businessType")), Map.entry("business-employees",List.of("businessId","email","role")),
   Map.entry("rental-bookings",List.of("listingId","startsAt","endsAt")), Map.entry("exchange-requests",List.of("listingId","offeredTitle")),
   Map.entry("video-inspections",List.of("listingId","startsAt")), Map.entry("promotion-orders",List.of("listingId","packageCode")),
   Map.entry("subscriptions",List.of("planCode")), Map.entry("contact-events",List.of("listingId","contactType")),
   Map.entry("support-tickets",List.of("subject","description")), Map.entry("comparison-lists",List.of("listingIds")),
   Map.entry("notification-devices",List.of("token","platform")), Map.entry("notification-preferences",List.of("channels")),
   Map.entry("moderation-appeals",List.of("listingId","reason")), Map.entry("listing-media",List.of("listingId","mediaUrl","mediaType")),
   Map.entry("inspection-notes",List.of("listingId","notes")), Map.entry("seller-leads",List.of("listingId","leadType")),
   Map.entry("cms-pages",List.of("slug","title","body")), Map.entry("homepage-banners",List.of("title","imageUrl","targetUrl")),
   Map.entry("category-attributes",List.of("categoryId","attributeName","fieldType")), Map.entry("listing-history-records",List.of("listingId","eventType","description")),
   Map.entry("bulk-listing-imports",List.of("fileName","storageUrl","format")), Map.entry("inventory-adjustments",List.of("businessId","sku","quantity")),
   Map.entry("team-invitations",List.of("businessId","email","role")), Map.entry("admin-audit-notes",List.of("subjectType","subjectId","note")),
   Map.entry("fraud-cases",List.of("subjectType","subjectId","riskLevel","reason")), Map.entry("moderation-cases",List.of("targetType","targetId","reason")),
   Map.entry("refund-requests",List.of("paymentReference","amount","reason")), Map.entry("invoices",List.of("invoiceNumber","customerName","amount")),
   Map.entry("promotion-packages",List.of("code","name","price","durationDays")), Map.entry("promotion-performance",List.of("promotionOrderId","impressions","clicks")),
   Map.entry("search-analytics",List.of("query","resultCount")), Map.entry("seller-analytics-reports",List.of("periodStart","periodEnd","reportType")),
   Map.entry("notification-campaigns",List.of("campaignName","channel","message")), Map.entry("email-templates",List.of("templateCode","subject","body")),
   Map.entry("seo-pages",List.of("path","metaTitle","metaDescription")), Map.entry("saved-locations",List.of("label","city")),
   Map.entry("map-listing-reports",List.of("listingId","latitude","longitude")), Map.entry("visual-search-jobs",List.of("imageUrl","statusRequested")),
   Map.entry("ai-assistant-feedback",List.of("conversationId","rating","feedback")), Map.entry("blocked-users",List.of("blockedEmail","reason")), Map.entry("listing-quality-reviews",List.of("listingId","qualityScore","notes"))
  );
  for(String field:required.getOrDefault(module,List.of())) if(!p.containsKey(field)||p.get(field)==null||p.get(field).toString().isBlank())
   throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Missing required field: "+field);
  if(module.equals("reviews")){Object rating=p.get("rating");try{int n=Integer.parseInt(rating.toString());if(n<1||n>5)throw new Exception();}catch(Exception e){throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"rating must be an integer from 1 to 5");}}
  if(module.equals("price-alerts")){try{if(new java.math.BigDecimal(p.get("targetPrice").toString()).signum()<=0)throw new Exception();}catch(Exception e){throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"targetPrice must be greater than zero");}}
  if(module.equals("comparison-lists")&&!(p.get("listingIds") instanceof List<?> ids && ids.size()>=2 && ids.size()<=4))
   throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"listingIds must contain between 2 and 4 listing IDs");
  if(module.equals("refund-requests")||module.equals("invoices")||module.equals("promotion-packages")){
   String key=module.equals("refund-requests")||module.equals("invoices")?"amount":"price";
   try{if(new java.math.BigDecimal(p.get(key).toString()).signum()<=0)throw new Exception();}catch(Exception e){throw new ResponseStatusException(HttpStatus.BAD_REQUEST,key+" must be greater than zero");}
  }
  if(module.equals("listing-quality-reviews")){try{int score=Integer.parseInt(p.get("qualityScore").toString());if(score<1||score>5)throw new Exception();}catch(Exception e){throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"qualityScore must be from 1 to 5");}}
  if(module.equals("inventory-adjustments")){try{if(Integer.parseInt(p.get("quantity").toString())<0)throw new Exception();}catch(Exception e){throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"quantity must be zero or greater");}}
  if(module.equals("promotion-performance")){try{long impressions=Long.parseLong(p.get("impressions").toString()),clicks=Long.parseLong(p.get("clicks").toString());if(impressions<0||clicks<0||clicks>impressions)throw new Exception();}catch(Exception e){throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"metrics must be non-negative and clicks cannot exceed impressions");}}
  if(module.equals("notification-preferences")&&!(p.get("channels") instanceof Map<?,?>))
   throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"channels must be an object of notification preferences");
 }
 private String encode(Object o){try{return mapper.writeValueAsString(o);}catch(JsonProcessingException e){throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Invalid JSON payload");}}
 @SuppressWarnings("unchecked") private Map<String,Object> decode(String s){try{return mapper.readValue(s,Map.class);}catch(Exception e){return new LinkedHashMap<>();}}
 private Map<String,Object> view(ModuleRecord r){Map<String,Object> m=new LinkedHashMap<>();m.put("id",r.id);m.put("module",r.moduleName);m.put("status",r.status);m.put("payload",decode(r.payloadJson));m.put("createdAt",r.createdAt);m.put("updatedAt",r.updatedAt);return m;}
 private String initialStatus(String module){return switch(module){case "saved-searches","price-alerts","notification-preferences","comparison-lists","notification-devices","saved-locations","blocked-users","search-analytics","promotion-performance"->"ACTIVE";case "verification-requests","business-accounts","business-employees","rental-bookings","exchange-requests","video-inspections","promotion-orders","subscriptions","support-tickets","moderation-appeals","reviews"->"PENDING";default->"OPEN";};}
 private String transition(String module,String current,String action,boolean admin){
  Map<String,Set<String>> allowed=new HashMap<>();
  allowed.put("accept",Set.of("PENDING","REQUESTED","COUNTERED")); allowed.put("reject",Set.of("PENDING","REQUESTED","OPEN","COUNTERED"));
  allowed.put("cancel",Set.of("PENDING","REQUESTED","OPEN","ACTIVE")); allowed.put("complete",Set.of("ACCEPTED","CONFIRMED","IN_PROGRESS"));
  allowed.put("confirm",Set.of("PENDING","REQUESTED","ACCEPTED")); allowed.put("start",Set.of("CONFIRMED","ACCEPTED"));
  allowed.put("pause",Set.of("ACTIVE")); allowed.put("resume",Set.of("PAUSED")); allowed.put("resolve",Set.of("OPEN","PENDING","IN_REVIEW"));
  allowed.put("review",Set.of("PENDING","OPEN")); allowed.put("counter",Set.of("PENDING","COUNTERED")); allowed.put("mark-read",Set.of("OPEN","ACTIVE"));
  if(!allowed.containsKey(action)||!allowed.get(action).contains(current))throw new ResponseStatusException(HttpStatus.CONFLICT,"Action is not valid for current status");
  if(Set.of("resolve","review").contains(action)&&!admin)throw new ResponseStatusException(HttpStatus.FORBIDDEN,"Moderator permission required");
  if(Set.of("reviews","verification-requests","business-accounts","business-employees","promotion-orders","subscriptions","moderation-appeals","listing-media","inspection-notes","seller-leads","cms-pages","homepage-banners","category-attributes","bulk-listing-imports","team-invitations","fraud-cases","moderation-cases","refund-requests","invoices","promotion-packages","notification-campaigns","email-templates","seo-pages","visual-search-jobs").contains(module)&&Set.of("accept","reject","confirm").contains(action)&&!admin)
   throw new ResponseStatusException(HttpStatus.FORBIDDEN,"Administrator approval required for this workflow");
  return switch(action){case "accept"->"ACCEPTED";case "reject"->"REJECTED";case "cancel"->"CANCELLED";case "complete"->"COMPLETED";case "confirm"->"CONFIRMED";case "start"->"IN_PROGRESS";case "pause"->"PAUSED";case "resume"->"ACTIVE";case "resolve"->"RESOLVED";case "review"->"IN_REVIEW";case "counter"->"COUNTERED";case "mark-read"->"READ";default->throw new ResponseStatusException(HttpStatus.BAD_REQUEST);};
 }
}
