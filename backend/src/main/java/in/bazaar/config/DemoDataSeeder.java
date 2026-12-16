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
        User seller = users.findByEmail("demo@bazaar.local").orElseGet(() -> {
            User user = new User("Bazaar Demo Seller", "demo@bazaar.local", passwords.encode("DemoBazaar!2026"));
            user.emailVerified = true;
            return users.save(user);
        });
        ensureCategory("Cars", "cars", "car");
        ensureCategory("Mobiles", "mobiles", "smartphone");
        ensureCategory("Properties", "properties", "home");
        ensureCategory("Electronics", "electronics", "monitor");
        ensureCategory("Furniture", "furniture", "sofa");
        ensureCategory("Bikes", "bikes", "bike");
        if (!listings.findBySellerIdOrderByCreatedAtDesc(seller.id).isEmpty()) return;

        add(seller, "cars", "2021 Maruti Suzuki Swift VXi", "Second owner, regularly serviced, clean interior. Test drive welcome.", 575000, "Ghaziabad", "Used - Good", true, "photo-1492144534655-ae79c964c9d7");
        add(seller, "mobiles", "iPhone 13, 128 GB", "Unlocked device in good condition with cable and original box. Battery health 88%.", 28900, "Noida", "Used - Good", false, "photo-1511707171634-5f897ff02aa9");
        add(seller, "properties", "2 BHK apartment near Vaishali Metro", "Bright 2 BHK apartment with parking, lift and balcony. Available for rent.", 18500, "Ghaziabad", "Ready to move", false, "photo-1600585154340-be6161a56a0c");
        add(seller, "electronics", "Sony 43 inch 4K Android TV", "Fully working 4K television. Includes remote and wall mount bracket.", 22500, "Delhi", "Used - Like new", false, "photo-1593359677879-a4bb92f829d1");
        add(seller, "furniture", "Solid wood study desk", "Compact teak-finish desk with two drawers. Pickup from Indirapuram.", 4200, "Ghaziabad", "Used - Good", true, "photo-1518455026322-eef1ff7de9d7");
        add(seller, "bikes", "Honda Activa 6G, 2022", "Single owner, insurance valid, recently serviced. Papers available.", 68500, "Noida", "Used - Good", true, "photo-1558981806-ec527fa84c39");
        add(seller, "mobiles", "Samsung Galaxy S22, 256 GB", "Screen is clean, all features work. Includes protective case.", 24900, "Delhi", "Used - Like new", false, "photo-1598327105666-5b89351aff97");
        add(seller, "cars", "Hyundai i20 Sportz, 2019", "Well maintained petrol hatchback with service records and new tyres.", 565000, "Ghaziabad", "Used - Good", true, "photo-1503376780353-7e6692767b70");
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
