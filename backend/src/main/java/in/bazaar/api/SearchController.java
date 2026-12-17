package in.bazaar.api;

import in.bazaar.domain.*;
import in.bazaar.repo.*;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1")
public class SearchController {
    private final ListingRepository listings;
    private final CategoryRepository categories;
    private final SubcategoryRepository subcategories;
    private final SearchHistoryRepository searchHistory;
    private final ListingViewRepository views;
    private final FavoriteRepository favorites;
    private final UserRepository users;
    private final BusinessAccountRepository businesses;

    public SearchController(ListingRepository listings, CategoryRepository categories, SubcategoryRepository subcategories,
                            SearchHistoryRepository searchHistory, ListingViewRepository views, FavoriteRepository favorites,
                            UserRepository users, BusinessAccountRepository businesses) {
        this.listings = listings;
        this.categories = categories;
        this.subcategories = subcategories;
        this.searchHistory = searchHistory;
        this.views = views;
        this.favorites = favorites;
        this.users = users;
        this.businesses = businesses;
    }

    @GetMapping("/search")
    public Map<String, Object> search(
            @RequestParam(required=false) String q,
            @RequestParam(required=false) String city,
            @RequestParam(required=false) Long categoryId,
            @RequestParam(required=false) Long subcategoryId,
            @RequestParam(required=false) BigDecimal minPrice,
            @RequestParam(required=false) BigDecimal maxPrice,
            @RequestParam(required=false) String condition,
            @RequestParam(required=false) String brand,
            @RequestParam(required=false) String model,
            @RequestParam(required=false) Integer year,
            @RequestParam(required=false) String fuel,
            @RequestParam(required=false) Integer maxKm,
            @RequestParam(required=false) Integer ram,
            @RequestParam(required=false) Integer storage,
            @RequestParam(required=false) Integer bhk,
            @RequestParam(required=false) Double minArea,
            @RequestParam(required=false) Double maxArea,
            @RequestParam(required=false) Integer days,
            @RequestParam(required=false) String sellerType,
            @RequestParam(required=false) Boolean verified,
            @RequestParam(defaultValue="relevance") String sort,
            @RequestParam(defaultValue="0") int page,
            @RequestParam(defaultValue="24") int size,
            Authentication auth) {
        if (page < 0 || size < 1 || size > 100) throw new IllegalArgumentException("Invalid pagination");
        ParsedQuery parsed = parseQuery(q);
        String query = parsed.text;
        if (city == null && parsed.city != null) city = parsed.city;
        if (minPrice == null) minPrice = parsed.minPrice;
        if (maxPrice == null) maxPrice = parsed.maxPrice;
        if (brand == null && parsed.brand != null) brand = parsed.brand;

        String qText = normalize(query);
        final String finalCity = city;
        final Long finalCategoryId = categoryId;
        final Long finalSubcategoryId = subcategoryId;
        final BigDecimal finalMinPrice = minPrice;
        final BigDecimal finalMaxPrice = maxPrice;
        final String finalCondition = condition;
        final String finalBrand = brand;
        final String finalModel = model;
        final Integer finalYear = year;
        final String finalFuel = fuel;
        final Integer finalMaxKm = maxKm;
        final Integer finalRam = ram;
        final Integer finalStorage = storage;
        final Integer finalBhk = bhk;
        final Double finalMinArea = minArea;
        final Double finalMaxArea = maxArea;
        final Integer finalDays = days;
        final String finalSellerType = sellerType;
        final Boolean finalVerified = verified;
        List<Listing> published = listings.findByStatusOrderByCreatedAtDesc("PUBLISHED").stream()
                .filter(l -> l.expiresAt == null || l.expiresAt.isAfter(Instant.now()))
                .collect(Collectors.toCollection(ArrayList::new));

        List<Listing> filtered = published.stream().filter(l ->
                (qText == null || matchesListing(l, qText)) &&
                (finalCity == null || cityMatches(l.city, finalCity)) &&
                (finalCategoryId == null || Objects.equals(l.categoryId, finalCategoryId)) &&
                (finalSubcategoryId == null || Objects.equals(l.subcategoryId, finalSubcategoryId)) &&
                (finalMinPrice == null || l.price.compareTo(finalMinPrice) >= 0) &&
                (finalMaxPrice == null || l.price.compareTo(finalMaxPrice) <= 0) &&
                (finalCondition == null || finalCondition.equalsIgnoreCase(l.conditionLabel)) &&
                (finalBrand == null || contains(l.brand, finalBrand) || contains(l.title, finalBrand) || contains(l.model, finalBrand)) &&
                (finalModel == null || contains(l.model, finalModel) || contains(l.title, finalModel)) &&
                (finalYear == null || Objects.equals(l.year, finalYear)) &&
                (finalFuel == null || finalFuel.equalsIgnoreCase(l.fuelType)) &&
                (finalMaxKm == null || l.kmDriven != null && l.kmDriven <= finalMaxKm) &&
                (finalRam == null || l.ramGb != null && l.ramGb >= finalRam) &&
                (finalStorage == null || l.storageGb != null && l.storageGb >= finalStorage) &&
                (finalBhk == null || Objects.equals(l.bhk, finalBhk)) &&
                (finalMinArea == null || l.areaSqFt != null && l.areaSqFt >= finalMinArea) &&
                (finalMaxArea == null || l.areaSqFt != null && l.areaSqFt <= finalMaxArea) &&
                (finalDays == null || l.createdAt.isAfter(Instant.now().minus(finalDays, ChronoUnit.DAYS))) &&
                (finalSellerType == null || sellerMatches(l.sellerId, finalSellerType)) &&
                (finalVerified == null || finalVerified == isVerifiedSeller(l.sellerId))
        ).collect(Collectors.toCollection(ArrayList::new));

        Comparator<Listing> comparator;
        switch(sort) {
            case "price_asc" -> comparator = Comparator.comparing(l -> l.price);
            case "price_desc" -> comparator = Comparator.comparing((Listing l) -> l.price).reversed();
            case "oldest" -> comparator = Comparator.comparing(l -> l.createdAt);
            case "nearest" -> comparator = Comparator.comparing((Listing l) -> finalCity == null ? 0 : l.city.equalsIgnoreCase(finalCity) ? 0 : 1).thenComparing(l -> l.createdAt).reversed();
            case "views" -> comparator = Comparator.comparingLong((Listing l) -> l.views).reversed();
            default -> comparator = (a, b) -> Integer.compare(relevance(b, qText), relevance(a, qText));
        }
        filtered.sort(comparator.thenComparing(l -> l.createdAt, Comparator.reverseOrder()));
        int total = filtered.size();
        int from = Math.min(page * size, total);
        int to = Math.min(from + size, total);
        List<Listing> result = filtered.subList(from, to);

        recordSearch(auth, query == null ? "" : query, city, minPrice, maxPrice, total);
        Map<String,Object> response = new LinkedHashMap<>();
        response.put("items", result);
        response.put("total", total);
        response.put("page", page);
        response.put("size", size);
        response.put("parsed", parsed);
        response.put("suggestions", nearbySuggestions(city, result.size()));
        return response;
    }

    @GetMapping("/search/suggestions")
    public List<Map<String,Object>> suggestions(@RequestParam String q) {
        String needle = normalize(q);
        if (needle == null || needle.length() < 2) return List.of();
        Set<String> values = new LinkedHashSet<>();
        for (Listing l : listings.findByStatusOrderByCreatedAtDesc("PUBLISHED")) {
            addSuggestion(values, l.title, needle);
            addSuggestion(values, l.brand, needle);
            addSuggestion(values, l.model, needle);
            addSuggestion(values, l.city, needle);
        }
        for (Category c : categories.findByActiveTrue()) addSuggestion(values, c.name, needle);
        return values.stream().limit(8).map(v -> Map.<String,Object>of("label", v, "value", v)).toList();
    }

    @GetMapping("/search/recent")
    public List<Map<String,Object>> recent(Authentication auth) {
        if (auth == null) return List.of();
        Long userId = users.findByEmail(auth.getName()).map(u -> u.id).orElse(null);
        if (userId == null) return List.of();
        return searchHistory.findByUserIdOrderByCreatedAtDesc(userId).stream()
                .filter(h -> h.queryText != null && !h.queryText.isBlank())
                .limit(8).map(h -> Map.<String,Object>of("query",h.queryText,"count",h.resultCount)).toList();
    }

    @GetMapping("/search/trending")
    public List<Map<String,Object>> trending() {
        Map<String,Long> counts = new LinkedHashMap<>();
        for (SearchHistory h : searchHistory.findTop200ByOrderByCreatedAtDesc()) {
            if (h.queryText != null && !h.queryText.isBlank()) counts.merge(h.queryText.trim(), 1L, Long::sum);
        }
        return counts.entrySet().stream().sorted(Map.Entry.<String,Long>comparingByValue().reversed())
                .limit(8).map(e -> Map.<String,Object>of("query",e.getKey(),"count",e.getValue())).toList();
    }

    @GetMapping("/search/parse")
    public ParsedQuery parse(@RequestParam String q) { return parseQuery(q); }

    @GetMapping("/recommendations/home")
    public Map<String,Object> home(Authentication auth) {
        List<Listing> published = listings.findByStatusOrderByCreatedAtDesc("PUBLISHED").stream()
                .filter(l -> l.expiresAt == null || l.expiresAt.isAfter(Instant.now())).toList();
        Map<String,Object> response = new LinkedHashMap<>();
        response.put("featured", published.stream().filter(l -> l.featured).limit(12).toList());
        response.put("fresh", published.stream().limit(24).toList());
        response.put("nearYou", published.stream().limit(12).toList());
        response.put("trending", published.stream().sorted(Comparator.comparingLong((Listing l) -> l.views).reversed()).limit(12).toList());
        response.put("recommended", recommended(auth, published));
        response.put("popularCities", popularCities(published));
        response.put("trustedSellers", trustedSellers(published));
        return response;
    }

    @GetMapping("/recommendations/similar/{id}")
    public List<Listing> similar(@PathVariable Long id) {
        Listing base = listings.findByIdAndStatus(id, "PUBLISHED").orElse(null);
        if (base == null) return List.of();
        BigDecimal low = base.price.multiply(BigDecimal.valueOf(0.7));
        BigDecimal high = base.price.multiply(BigDecimal.valueOf(1.3));
        return listings.findByStatusOrderByCreatedAtDesc("PUBLISHED").stream()
                .filter(l -> !l.id.equals(base.id) && (l.expiresAt == null || l.expiresAt.isAfter(Instant.now())))
                .filter(l -> Objects.equals(l.categoryId, base.categoryId) || l.city.equalsIgnoreCase(base.city))
                .filter(l -> l.price.compareTo(low) >= 0 && l.price.compareTo(high) <= 0)
                .sorted(Comparator.comparing((Listing l) -> !l.city.equalsIgnoreCase(base.city)).thenComparing(l -> l.createdAt).reversed())
                .limit(8).toList();
    }

    private List<Listing> recommended(Authentication auth, List<Listing> published) {
        if (auth == null) return published.stream().limit(12).toList();
        Long userId = users.findByEmail(auth.getName()).map(u -> u.id).orElse(null);
        if (userId == null) return published.stream().limit(12).toList();
        Set<Long> categoryIds = new LinkedHashSet<>();
        Set<String> cities = new LinkedHashSet<>();
        for (Favorite f : favorites.findByUserId(userId)) listings.findById(f.listingId).ifPresent(l -> { if(l.categoryId != null) categoryIds.add(l.categoryId); cities.add(l.city); });
        for (ListingView v : views.findAll().stream().filter(v -> Objects.equals(v.viewerUserId,userId)).limit(50).toList()) listings.findById(v.listingId).ifPresent(l -> { if(l.categoryId != null) categoryIds.add(l.categoryId); cities.add(l.city); });
        for (SearchHistory h : searchHistory.findByUserIdOrderByCreatedAtDesc(userId).stream().limit(20).toList()) {
            for (Listing l : published) if (matchesListing(l, normalize(h.queryText))) { if(l.categoryId != null) categoryIds.add(l.categoryId); cities.add(l.city); }
        }
        if (categoryIds.isEmpty() && cities.isEmpty()) return published.stream().limit(12).toList();
        return published.stream().sorted(Comparator.comparingInt((Listing l) ->
                (l.categoryId != null && categoryIds.contains(l.categoryId) ? -4 : 0) +
                (l.city != null && cities.contains(l.city) ? -3 : 0)).thenComparing(l -> l.createdAt).reversed())
                .limit(12).toList();
    }

    private List<Map<String,Object>> popularCities(List<Listing> published) {
        Map<String,Long> counts = published.stream().filter(l -> l.city != null).collect(Collectors.groupingBy(l -> l.city.trim(), Collectors.counting()));
        return counts.entrySet().stream().sorted(Map.Entry.<String,Long>comparingByValue().reversed()).limit(10)
                .map(e -> Map.<String,Object>of("city",e.getKey(),"count",e.getValue())).toList();
    }

    private List<Map<String,Object>> trustedSellers(List<Listing> published) {
        Map<Long,List<Listing>> grouped = published.stream().filter(l -> l.sellerId != null).collect(Collectors.groupingBy(l -> l.sellerId));
        List<Map<String,Object>> sellers = new ArrayList<>();
        for (var entry : grouped.entrySet()) {
            BusinessAccount business = businesses.findByOwnerUserId(entry.getKey());
            if (business == null || !"VERIFIED".equalsIgnoreCase(business.verificationStatus)) continue;
            User u = users.findById(entry.getKey()).orElse(null);
            if (u == null) continue;
            sellers.add(Map.of("id",u.id,"name",business.displayName != null ? business.displayName : business.legalName,"listingCount",entry.getValue().size()));
        }
        return sellers.stream().limit(8).toList();
    }

    private boolean matchesListing(Listing l, String q) {
        if (q == null) return true;
        String haystack = normalize(String.join(" ", List.of(safe(l.title),safe(l.description),safe(l.brand),safe(l.model),safe(l.city),
                categoryName(l.categoryId), subcategoryName(l.subcategoryId))));
        String[] words = q.split("\\s+");
        for (String word : words) {
            if (!haystack.contains(word) && !fuzzyContains(haystack, word)) return false;
        }
        return true;
    }
    private int relevance(Listing l, String q) {
        if (q == null) return 0;
        int score = 0;
        String title = normalize(l.title);
        if (title != null && title.contains(q)) score += 10;
        if (l.brand != null && normalize(l.brand).contains(q)) score += 6;
        if (l.model != null && normalize(l.model).contains(q)) score += 6;
        if (l.city != null && normalize(l.city).contains(q)) score += 3;
        return score;
    }
    private boolean fuzzyContains(String haystack, String word) {
        if (word.length() < 4) return false;
        for (String part : haystack.split("\\s+")) if (levenshtein(part, word) <= 1) return true;
        return false;
    }
    private int levenshtein(String a, String b) {
        int[][] d = new int[a.length()+1][b.length()+1];
        for(int i=0;i<=a.length();i++) d[i][0]=i;
        for(int j=0;j<=b.length();j++) d[0][j]=j;
        for(int i=1;i<=a.length();i++) for(int j=1;j<=b.length();j++)
            d[i][j]=Math.min(Math.min(d[i-1][j]+1,d[i][j-1]+1),d[i-1][j-1]+(a.charAt(i-1)==b.charAt(j-1)?0:1));
        return d[a.length()][b.length()];
    }
    private void recordSearch(Authentication auth, String query, String city, BigDecimal min, BigDecimal max, int count) {
        if (query.isBlank()) return;
        SearchHistory h = new SearchHistory();
        if(auth != null) h.userId = users.findByEmail(auth.getName()).map(u -> u.id).orElse(null);
        h.queryText = query.trim();
        h.resultCount = count;
        h.filtersJson = "{\"city\":\"" + safe(city).replace("\"","") + "\",\"minPrice\":\"" + safe(min) + "\",\"maxPrice\":\"" + safe(max) + "\"}";
        searchHistory.save(h);
    }
    private void addSuggestion(Set<String> values, String value, String needle) {
        if(value == null) return;
        String n = normalize(value);
        if(n != null && (n.startsWith(needle) || n.contains(needle) || fuzzyContains(n, needle))) values.add(value.trim());
    }
    private List<String> nearbySuggestions(String city, int resultCount) {
        if(resultCount > 0 || city == null) return List.of();
        Map<String,List<String>> nearby = Map.of(
            "Ghaziabad",List.of("Delhi","Noida","Indirapuram"),
            "Noida",List.of("Ghaziabad","Delhi","Greater Noida"),
            "Delhi",List.of("Gurugram","Noida","Ghaziabad"));
        return nearby.getOrDefault(city,List.of("Delhi","Noida","Ghaziabad"));
    }
    private boolean sellerMatches(Long sellerId, String sellerType) {
        if(sellerId == null) return false;
        boolean business = businesses.existsByOwnerUserId(sellerId);
        return "business".equalsIgnoreCase(sellerType) ? business : !"business".equalsIgnoreCase(sellerType);
    }
    private boolean isVerifiedSeller(Long sellerId) {
        if(sellerId == null) return false;
        BusinessAccount b = businesses.findByOwnerUserId(sellerId);
        if(b != null && "VERIFIED".equalsIgnoreCase(b.verificationStatus)) return true;
        return users.findById(sellerId).map(u -> u.emailVerified || u.phoneVerified).orElse(false);
    }
    private String categoryName(Long id) { if(id==null)return ""; return categories.findById(id).map(c->c.name).orElse(""); }
    private String subcategoryName(Long id) { if(id==null)return ""; return subcategories.findById(id).map(s->s.name).orElse(""); }
    private boolean contains(String value,String needle){return needle==null||value!=null&&normalize(value).contains(normalize(needle));}
    private boolean cityMatches(String listingCity, String requestedCity) {
        if(listingCity == null || requestedCity == null) return listingCity == null && requestedCity == null;
        String a = listingCity.toLowerCase(Locale.ROOT);
        String b = requestedCity.toLowerCase(Locale.ROOT);
        if(a.contains(b) || b.contains(a)) return true;
        if(b.equals("ghaziabad")) return a.contains("noida") || a.contains("delhi") || a.contains("indirapuram");
        if(b.equals("noida")) return a.contains("ghaziabad") || a.contains("delhi") || a.contains("greater noida");
        if(b.equals("delhi")) return a.contains("gurugram") || a.contains("noida") || a.contains("ghaziabad");
        return false;
    }
    private String normalize(String value){if(value==null||value.isBlank())return null;return value.toLowerCase(Locale.ROOT).trim().replaceAll("[^a-z0-9 ]"," ").replaceAll("\\s+"," "); }
    private String safe(Object value){return value==null?"":String.valueOf(value);}
    public record ParsedQuery(String text,String city,BigDecimal minPrice,BigDecimal maxPrice,String brand) {}
    private ParsedQuery parseQuery(String q) {
        if(q==null) return new ParsedQuery(null,null,null,null,null);
        String text=q.replaceAll("\\s+"," ").trim();
        String lower=text.toLowerCase(Locale.ROOT);
        String city=null;
        for(String c:List.of("Ghaziabad","Noida","Delhi","Mumbai","Bengaluru","Hyderabad","Pune","Jaipur","Lucknow","Kolkata","Gurugram","Indirapuram","Greater Noida")) if(lower.contains(c.toLowerCase(Locale.ROOT))) city=c;
        BigDecimal max=null,min=null;
        Matcher under=Pattern.compile("(?:under|below|less than|upto|up to)\\s*(?:rs\\.?|₹)?\\s*([0-9][0-9,]*)",Pattern.CASE_INSENSITIVE).matcher(lower);
        if(under.find()) max=new BigDecimal(under.group(1).replace(",",""));
        Matcher range=Pattern.compile("(?:between)\\s*(?:rs\\.?|₹)?\\s*([0-9][0-9,]*)\\s*(?:and|to)\\s*(?:rs\\.?|₹)?\\s*([0-9][0-9,]*)",Pattern.CASE_INSENSITIVE).matcher(lower);
        if(range.find()){min=new BigDecimal(range.group(1).replace(",",""));max=new BigDecimal(range.group(2).replace(",",""));}
        String brand=null;
        for(String b:List.of("iPhone","Samsung","Maruti","Honda","Hyundai","Sony","Apple")) if(lower.contains(b.toLowerCase(Locale.ROOT))) brand=b;
        String clean=text.replaceAll("(?i)\\b(under|below|less than|upto|up to|near|around|between|and|to)\\b"," ").replaceAll("(₹|rs\\.?)[ ]?[0-9][0-9,]*"," ").replaceAll("[0-9][0-9,]*"," ");
        if(city!=null)clean=clean.replaceAll("(?i)"+Pattern.quote(city)," ");
        clean=clean.replaceAll("\\s+"," ").trim();
        if(clean.isBlank()) clean=q;
        return new ParsedQuery(clean,city,min,max,brand);
    }
}
