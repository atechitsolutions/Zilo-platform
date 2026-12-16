package in.bazaar.service;

import in.bazaar.domain.Listing;
import in.bazaar.domain.ListingImage;
import in.bazaar.domain.ListingLocation;
import in.bazaar.repo.ListingRepository;
import in.bazaar.repo.ListingImageRepository;
import in.bazaar.repo.ListingLocationRepository;
import in.bazaar.repo.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.Instant;
import java.util.List;

@Service
@Transactional
public class ListingCrudService {
    private final ListingRepository listingRepository;
    private final ListingImageRepository imageRepository;
    private final ListingLocationRepository locationRepository;
    private final UserRepository userRepository;

    public ListingCrudService(ListingRepository listingRepository, ListingImageRepository imageRepository,
                              ListingLocationRepository locationRepository, UserRepository userRepository) {
        this.listingRepository = listingRepository;
        this.imageRepository = imageRepository;
        this.locationRepository = locationRepository;
        this.userRepository = userRepository;
    }

    public Listing createListing(Listing listing, Long sellerId) {
        if (!userRepository.existsById(sellerId)) throw new IllegalArgumentException("Seller not found");
        listing.sellerId = sellerId;
        listing.status = "PENDING_REVIEW";
        listing.views = 0;
        listing.favoriteCount = 0;
        listing.createdAt = Instant.now();
        listing.updatedAt = Instant.now();
        Listing saved = listingRepository.save(listing);
        if (listing.images != null) {
            for (ListingImage img : listing.images) {
                img.listingId = saved.id;
                imageRepository.save(img);
            }
        }
        if (listing.location != null) {
            listing.location.listingId = saved.id;
            locationRepository.save(listing.location);
        }
        return saved;
    }

    public Listing updateListing(Long id, Listing listing, Long sellerId) {
        Listing existing = owned(id, sellerId);
        existing.title = listing.title;
        existing.description = listing.description;
        existing.price = listing.price;
        existing.city = listing.city;
        existing.state = listing.state;
        existing.conditionLabel = listing.conditionLabel;
        existing.negotiable = listing.negotiable;
        existing.categoryId = listing.categoryId;
        existing.subcategoryId = listing.subcategoryId;
        existing.listingType = listing.listingType;
        existing.updatedAt = Instant.now();
        return listingRepository.save(existing);
    }

    public void deleteListing(Long id, Long sellerId) {
        Listing listing = owned(id, sellerId);
        imageRepository.deleteByListingId(id);
        locationRepository.deleteById(id);
        listingRepository.delete(listing);
    }

    public Listing publishListing(Long id, Long sellerId) {
        Listing listing = owned(id, sellerId);
        listing.status = "PUBLISHED";
        listing.updatedAt = Instant.now();
        return listingRepository.save(listing);
    }

    public Listing pauseListing(Long id, Long sellerId) {
        Listing listing = owned(id, sellerId);
        listing.status = "PAUSED";
        listing.updatedAt = Instant.now();
        return listingRepository.save(listing);
    }

    public Listing markSold(Long id, Long sellerId) {
        Listing listing = owned(id, sellerId);
        listing.status = "SOLD";
        listing.updatedAt = Instant.now();
        return listingRepository.save(listing);
    }

    public Listing getListing(Long id) {
        Listing listing = listingRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Listing not found"));
        if (!"PUBLISHED".equals(listing.status)) {
            throw new IllegalArgumentException("Listing not available");
        }
        listing.views = listing.views + 1;
        listing = listingRepository.save(listing);
        listing.images = imageRepository.findByListingIdOrderBySortOrderAsc(id);
        listing.location = locationRepository.findById(id).orElse(null);
        return listing;
    }

    public List<Listing> getMyListings(Long sellerId) {
        List<Listing> listings = listingRepository.findBySellerIdOrderByCreatedAtDesc(sellerId);
        for (Listing l : listings) {
            l.images = imageRepository.findByListingIdOrderBySortOrderAsc(l.id);
        }
        return listings;
    }

    public List<Listing> getPendingListings() {
        return listingRepository.findByStatusOrderByCreatedAtDesc("PENDING_REVIEW");
    }

    public Listing approveListing(Long id) {
        Listing l = listingRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Not found"));
        l.status = "PUBLISHED";
        l.updatedAt = Instant.now();
        return listingRepository.save(l);
    }

    public Listing rejectListing(Long id) {
        Listing l = listingRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Not found"));
        l.status = "REJECTED";
        l.updatedAt = Instant.now();
        return listingRepository.save(l);
    }

    private Listing owned(Long id, Long sellerId) {
        Listing l = listingRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Listing not found"));
        if (!l.sellerId.equals(sellerId)) throw new IllegalArgumentException("Not your listing");
        return l;
    }
}