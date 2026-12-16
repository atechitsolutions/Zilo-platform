package in.bazaar.api;

import in.bazaar.domain.Listing;
import in.bazaar.domain.User;
import in.bazaar.domain.MarketplaceReport;
import in.bazaar.repo.ListingRepository;
import in.bazaar.repo.UserRepository;
import in.bazaar.repo.ReportRepository;
import in.bazaar.security.JwtService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/api/v1/admin")
public class AdminController {
    private final ListingRepository listings;
    private final UserRepository users;
    private final ReportRepository reports;
    private final JwtService jwt;

    public AdminController(ListingRepository listings, UserRepository users, ReportRepository reports, JwtService jwt) {
        this.listings = listings; this.users = users; this.reports = reports; this.jwt = jwt;
    }

    @GetMapping("/dashboard")
    @PreAuthorize("hasAnyRole('ADMIN','SUPER_ADMIN','MODERATOR')")
    public Map<String, Object> dashboard(@RequestHeader("Authorization") String auth) {
        requireAdmin(auth);
        return Map.of("totalUsers", users.count(), "totalListings", listings.count(),
            "publishedListings", listings.countByStatus("PUBLISHED"),
            "pendingListings", listings.countByStatus("PENDING_REVIEW"),
            "openReports", reports.countByStatus("OPEN"));
    }

    @GetMapping("/users")
    @PreAuthorize("hasAnyRole('ADMIN','SUPER_ADMIN','MODERATOR','CUSTOMER_SUPPORT')")
    public List<Map<String, Object>> listUsers(@RequestHeader("Authorization") String auth) {
        requireAdmin(auth);
        List<Map<String, Object>> result = new ArrayList<>();
        for (User u : users.findAll()) {
            result.add(Map.of("id", u.id, "name", u.name, "email", u.email,
                "role", u.role, "enabled", u.enabled));
        }
        return result;
    }

    @PostMapping("/users/{id}/suspend")
    @PreAuthorize("hasAnyRole('ADMIN','SUPER_ADMIN')")
    public Map<String, Object> suspend(@PathVariable Long id, @RequestHeader("Authorization") String auth) {
        requireAdmin(auth);
        User u = users.findById(id).orElseThrow(() -> new IllegalArgumentException("Not found"));
        u.enabled = false; users.save(u);
        return Map.of("suspended", true);
    }

    @PostMapping("/users/{id}/restore")
    @PreAuthorize("hasAnyRole('ADMIN','SUPER_ADMIN')")
    public Map<String, Object> restore(@PathVariable Long id, @RequestHeader("Authorization") String auth) {
        requireAdmin(auth);
        User u = users.findById(id).orElseThrow(() -> new IllegalArgumentException("Not found"));
        u.enabled = true; users.save(u);
        return Map.of("restored", true);
    }

    @GetMapping("/listings/pending")
    @PreAuthorize("hasAnyRole('ADMIN','SUPER_ADMIN','MODERATOR')")
    public List<Listing> pending(@RequestHeader("Authorization") String auth) {
        requireAdmin(auth);
        return listings.findByStatusOrderByCreatedAtDesc("PENDING_REVIEW");
    }

    @PostMapping("/listings/{id}/approve")
    @PreAuthorize("hasAnyRole('ADMIN','SUPER_ADMIN','MODERATOR')")
    public Listing approve(@PathVariable Long id, @RequestHeader("Authorization") String auth) {
        requireAdmin(auth);
        Listing l = listings.findById(id).orElseThrow(() -> new IllegalArgumentException("Not found"));
        l.status = "PUBLISHED"; return listings.save(l);
    }

    @PostMapping("/listings/{id}/reject")
    @PreAuthorize("hasAnyRole('ADMIN','SUPER_ADMIN','MODERATOR')")
    public Listing reject(@PathVariable Long id, @RequestHeader("Authorization") String auth) {
        requireAdmin(auth);
        Listing l = listings.findById(id).orElseThrow(() -> new IllegalArgumentException("Not found"));
        l.status = "REJECTED"; return listings.save(l);
    }

    @GetMapping("/reports")
    @PreAuthorize("hasAnyRole('ADMIN','SUPER_ADMIN','MODERATOR')")
    public List<MarketplaceReport> reports(@RequestHeader("Authorization") String auth) {
        requireAdmin(auth);
        return reports.findAll();
    }

    private void requireAdmin(String auth) {
        if (auth == null || !auth.startsWith("Bearer ")) throw new IllegalArgumentException("Missing token");
        String token = auth.substring(7);
        var claims = jwt.parse(token);
        String role = claims.get("role", String.class);
        if (!Set.of("ADMIN", "SUPER_ADMIN", "MODERATOR", "FRAUD_ANALYST", "FINANCE_ADMIN",
            "CUSTOMER_SUPPORT", "CATEGORY_MANAGER", "MARKETING_MANAGER").contains(role)) {
            throw new IllegalArgumentException("Admin access required");
        }
    }
}