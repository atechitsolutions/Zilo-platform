package in.bazaar.config;

import in.bazaar.domain.Category;
import in.bazaar.domain.Listing;
import in.bazaar.domain.User;
import in.bazaar.repo.CategoryRepository;
import in.bazaar.repo.ListingRepository;
import in.bazaar.repo.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.springframework.core.io.ClassPathResource;

/** Local-only sample inventory for exercising browse, search, details and seller flows. */
@Component
public class DemoDataSeeder implements ApplicationRunner {
    private final boolean enabled;
    private final UserRepository users;
    private final CategoryRepository categories;
    private final ListingRepository listings;
    private final PasswordEncoder passwords;

    public DemoDataSeeder(@Value("${app.demo-data.enabled:false}") boolean enabled,
                          UserRepository users, CategoryRepository categories,
                          ListingRepository listings, PasswordEncoder passwords) {
        this.enabled = enabled;
        this.users = users;
        this.categories = categories;
        this.listings = listings;
        this.passwords = passwords;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (!enabled) return;
        ensureCategory("Cars", "cars", "car");
        ensureCategory("Motorcycles & Scooters", "motorcycles", "bike");
        ensureCategory("Properties", "properties", "home");
        ensureCategory("Mobiles", "mobiles", "smartphone");
        ensureCategory("Electronics & Computers", "electronics", "monitor");
        ensureCategory("Furniture", "furniture", "sofa");
        ensureCategory("Home Appliances", "appliances", "washing-machine");
        ensureCategory("Fashion", "fashion", "shirt");
        ensureCategory("Pets & Pet Supplies", "pets", "paw");
        ensureCategory("Books, Sports & Hobbies", "books-sports", "book");
        ensureCategory("Jobs", "jobs", "briefcase");
        ensureCategory("Services", "services", "wrench");

        Set<String> existing = new HashSet<>();
        for (Listing listing : listings.findAll()) existing.add(listing.title + "|" + listing.city + "|" + listing.price);
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(
                new ClassPathResource("data/bazaar-listings.csv").getInputStream(), StandardCharsets.UTF_8))) {
            String headerLine = reader.readLine();
            if (headerLine == null) return;
            String[] headers = parseCsvLine(headerLine);
            String line;
            while ((line = reader.readLine()) != null) {
                String[] values = parseCsvLine(line);
                if (values.length < headers.length) continue;
                java.util.Map<String,String> row = new java.util.LinkedHashMap<>();
                for (int i = 0; i < headers.length; i++) row.put(headers[i].trim(), values[i].trim());
                String title = row.getOrDefault("title", "").trim();
                if (title.isEmpty()) continue;
                String sellerName = row.getOrDefault("sellerName", "Bazaar Seller").trim();
                User seller = seller(sellerName);
                Category category = categoryFor(row.getOrDefault("category", ""));
                Listing listing = new Listing();
                listing.title = title;
                listing.description = row.getOrDefault("description", "Inspect this listing and confirm details before purchase.");
                try { listing.price = new BigDecimal(row.getOrDefault("price", "1").replace(",", "")); } catch (Exception e) { listing.price = BigDecimal.ONE; }
                listing.city = row.getOrDefault("city", row.getOrDefault("area", "Ghaziabad"));
                String listingKey = row.getOrDefault("id", title) + "|" + title + "|" + listing.city + "|" + row.getOrDefault("price", "1").replace(",", "");
                if (existing.contains(listingKey)) continue;
                listing.state = row.getOrDefault("state", "");
                listing.conditionLabel = normalizeCondition(row.getOrDefault("condition", ""));
                listing.categoryId = category.id;
                listing.sellerId = seller.id;
                listing.status = "PUBLISHED";
                listing.negotiable = "true".equalsIgnoreCase(row.getOrDefault("negotiable", "false"));
                listing.featured = "true".equalsIgnoreCase(row.getOrDefault("featured", "false"));
                listing.listingType = row.getOrDefault("listingType", "SALE").isBlank() ? "SALE" : row.get("listingType");
                listing.views = parseLong(row.getOrDefault("views", "0"));
                listing.year = parseInteger(row.getOrDefault("year", ""));
                listing.kmDriven = parseInteger(row.getOrDefault("kmDriven", ""));
                listing.fuelType = row.getOrDefault("fuel", "").isBlank() ? null : row.get("fuel");
                listing.brand = row.getOrDefault("photoQuery", "").trim();
                listing.model = title;
                listing.imageUrl = photoUrl(title, row.getOrDefault("photoQuery", title), listing.id == null ? 0 : listing.id);
                try {
                    LocalDate date = LocalDate.parse(row.getOrDefault("postedDate", "2026-12-17"));
                    listing.createdAt = date.atStartOfDay(ZoneOffset.UTC).toInstant();
                } catch (Exception e) {
                    listing.createdAt = Instant.now();
                }
                listings.save(listing);
                existing.add(listingKey);
            }
        } catch (Exception ignored) {
        }
    }

    private User seller(String name) {
        String email = "seller." + name.toLowerCase().replaceAll("[^a-z0-9]", ".").replaceAll("\\.+", ".").replaceAll("^\\.|\\.$", "") + "@bazaar.local";
        return users.findByEmail(email).orElseGet(() -> {
            User u = new User(name, email, passwords.encode("SellerBazaar!2026"));
            u.emailVerified = true;
            return users.save(u);
        });
    }

    private Category categoryFor(String name) {
        String slug = name.toLowerCase().replace("&","").replaceAll("[^a-z0-9]+","-").replaceAll("^-|-$","");
        if (name.contains("Motorcycles")) slug = "motorcycles";
        if (name.contains("Mobiles")) slug = "mobiles";
        if (name.contains("Property")) slug = "properties";
        if (name.contains("Electronics")) slug = "electronics";
        if (name.contains("Furniture")) slug = "furniture";
        if (name.contains("Home Appliances")) slug = "appliances";
        if (name.contains("Fashion")) slug = "fashion";
        if (name.contains("Pets")) slug = "pets";
        if (name.contains("Books")) slug = "books-sports";
        final String finalSlug = slug;
        Category found = categories.findAll().stream().filter(c -> finalSlug.equals(c.slug)).findFirst().orElse(null);
        if (found != null) return found;
        return ensureCategory(name, slug, slug);
    }

    private String normalizeCondition(String condition) {
        if (condition == null || condition.isBlank()) return "Used";
        if ("Like New".equalsIgnoreCase(condition)) return "Used - Like new";
        if ("Good".equalsIgnoreCase(condition)) return "Used - Good";
        if ("Fair".equalsIgnoreCase(condition)) return "Used - Fair";
        if ("New".equalsIgnoreCase(condition)) return "New";
        return condition;
    }

    private Integer parseInteger(String value) {
        try { return Integer.valueOf(value.trim()); } catch (Exception e) { return null; }
    }
    private long parseLong(String value) {
        try { return Long.parseLong(value.trim()); } catch (Exception e) { return 0; }
    }
    private String photoUrl(String title, String query, long id) {
        String text = (title + " " + query).toLowerCase();
        String photo;
        if (text.contains("car") || text.contains("swift") || text.contains("honda city") || text.contains("innova") || text.contains("creta") || text.contains("nexon") || text.contains("kwid") || text.contains("xuv")) photo = "photo-1492144534655-ae79c964c9d7";
        else if (text.contains("bike") || text.contains("scooter") || text.contains("motor") || text.contains("activa") || text.contains("pulsar") || text.contains("apache") || text.contains("splendor") || text.contains("duke")) photo = "photo-1558981806-ec527fa84c39";
        else if (text.contains("iphone") || text.contains("samsung") || text.contains("phone") || text.contains("oneplus") || text.contains("pixel") || text.contains("vivo") || text.contains("redmi") || text.contains("realme") || text.contains("nothing")) photo = "photo-1511707171634-5f897ff02aa9";
        else if (text.contains("laptop") || text.contains("macbook") || text.contains("monitor") || text.contains("printer") || text.contains("camera") || text.contains("playstation") || text.contains("speaker") || text.contains("electronics")) photo = "photo-1498049794561-7780e7231661";
        else if (text.contains("furniture") || text.contains("bed") || text.contains("sofa") || text.contains("table") || text.contains("chair") || text.contains("almirah") || text.contains("wardrobe") || text.contains("bookshelf") || text.contains("recliner")) photo = "photo-1555041469-a586c61ea9bc";
        else if (text.contains("apartment") || text.contains("house") || text.contains("villa") || text.contains("flat") || text.contains("plot") || text.contains("office") || text.contains("property")) photo = "photo-1600585154340-be6161a56a0c";
        else if (text.contains("jacket") || text.contains("lehenga") || text.contains("sherwani") || text.contains("shoe") || text.contains("watch") || text.contains("bag") || text.contains("fashion")) photo = "photo-1483985988355-763728e1935b";
        else if (text.contains("pet") || text.contains("dog") || text.contains("cat") || text.contains("bird")) photo = "photo-1543466835-00a7907e9de1";
        else if (text.contains("book") || text.contains("bicycle") || text.contains("guitar") || text.contains("keyboard") || text.contains("fitness") || text.contains("cricket")) photo = "photo-1512820790803-83ca734da794";
        else if (text.contains("fridge") || text.contains("washing") || text.contains("air conditioner") || text.contains("microwave") || text.contains("cooler") || text.contains("geyser") || text.contains("cooktop") || text.contains("vacuum")) photo = "photo-1556911220-bff31c812dba";
        else photo = "photo-1523275335684-37898b6baf30";
        return "https://images.unsplash.com/" + photo + "?auto=format&fit=crop&w=1000&q=82";
    }
    private String[] parseCsvLine(String line) {
        List<String> values = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean quoted = false;
        for (int i = 0; i < line.length(); i++) {
            char ch = line.charAt(i);
            if (ch == '"') {
                if (quoted && i + 1 < line.length() && line.charAt(i + 1) == '"') {
                    current.append('"'); i++;
                } else {
                    quoted = !quoted;
                }
            } else if (ch == ',' && !quoted) {
                values.add(current.toString()); current.setLength(0);
            } else {
                current.append(ch);
            }
        }
        values.add(current.toString());
        return values.toArray(new String[0]);
    }

    private Category ensureCategory(String name, String slug, String icon) {
        return categories.findAll().stream().filter(c -> slug.equals(c.slug)).findFirst()
            .orElseGet(() -> categories.save(new Category(name, slug, icon)));
    }

    private void add(User seller, String slug, String title, String description, long price,
                     String city, String condition, boolean negotiable, String photoId) {
        Category category = ensureCategory(slug, slug, slug);
        Listing listing = new Listing();
        listing.title = title;
        listing.description = description;
        listing.price = BigDecimal.valueOf(price);
        listing.city = city;
        listing.state = "Uttar Pradesh";
        listing.conditionLabel = condition;
        listing.imageUrl = "https://images.unsplash.com/" + photoId + "?auto=format&fit=crop&w=1000&q=82";
        listing.categoryId = category.id;
        listing.sellerId = seller.id;
        listing.status = "PUBLISHED";
        listing.negotiable = negotiable;
        listing.featured = title.startsWith("2021 Maruti") || title.startsWith("Honda Activa");
        listings.save(listing);
    }
}
