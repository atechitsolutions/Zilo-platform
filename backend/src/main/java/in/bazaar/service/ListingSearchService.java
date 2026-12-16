package in.bazaar.service;

import in.bazaar.domain.Listing;
import in.bazaar.repo.ListingRepository;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;

@Service
public class ListingSearchService {
    private final ListingRepository listingRepository;

    public ListingSearchService(ListingRepository listingRepository) {
        this.listingRepository = listingRepository;
    }

    public List<Listing> search(String q, String city, Long categoryId,
                                BigDecimal minPrice, BigDecimal maxPrice,
                                String condition, String sort, int page, int size) {
        if (page < 0 || size < 1 || size > 100) throw new IllegalArgumentException("Invalid pagination");
        List<Listing> results = listingRepository.searchListings(q, city, categoryId, minPrice, maxPrice);
        if (condition != null && !condition.isBlank()) {
            results.removeIf(l -> !condition.equalsIgnoreCase(l.getConditionLabel()));
        }
        Comparator<Listing> c;
        switch (sort) {
            case "price_asc" -> c = Comparator.comparing(Listing::getPrice);
            case "price_desc" -> c = Comparator.comparing(Listing::getPrice).reversed();
            case "oldest" -> c = Comparator.comparing(Listing::getCreatedAt);
            case "most_viewed" -> c = Comparator.comparingLong((Listing l) -> l.views).reversed();
            default -> c = Comparator.comparing(Listing::getCreatedAt).reversed();
        }
        results.sort(c);
        int from = page * size, to = Math.min(from + size, results.size());
        return from >= results.size() ? List.of() : results.subList(from, to);
    }
}