package in.bazaar.service;

import in.bazaar.domain.Listing;
import in.bazaar.domain.Offer;
import in.bazaar.domain.OfferHistory;
import in.bazaar.domain.User;
import in.bazaar.repo.ListingRepository;
import in.bazaar.repo.OfferRepository;
import in.bazaar.repo.OfferHistoryRepository;
import in.bazaar.repo.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

@Service
@Transactional
public class OfferService {
    private final OfferRepository offerRepository;
    private final OfferHistoryRepository historyRepository;
    private final ListingRepository listingRepository;
    private final UserRepository userRepository;

    public OfferService(OfferRepository offerRepository, OfferHistoryRepository historyRepository,
                        ListingRepository listingRepository, UserRepository userRepository) {
        this.offerRepository = offerRepository;
        this.historyRepository = historyRepository;
        this.listingRepository = listingRepository;
        this.userRepository = userRepository;
    }

    public Offer createOffer(Long listingId, BigDecimal amount, Long buyerId) {
        Listing listing = listingRepository.findById(listingId)
            .orElseThrow(() -> new IllegalArgumentException("Listing not found"));
        if (!"PUBLISHED".equals(listing.getStatus())) {
            throw new IllegalArgumentException("Listing unavailable");
        }
        User buyer = userRepository.findById(buyerId)
            .orElseThrow(() -> new IllegalArgumentException("Buyer not found"));
        if (buyerId.equals(listing.getSellerId())) {
            throw new IllegalArgumentException("Cannot offer on your own listing");
        }
        Offer o = new Offer();
        o.setListingId(listingId);
        o.setBuyerId(buyerId);
        o.setSellerId(listing.getSellerId());
        o.setAmount(amount);
        o.setStatus("PENDING");
        o.setCreatedAt(Instant.now());
        Offer saved = offerRepository.save(o);
        addHistory(saved.getId(), buyerId, "OFFER_CREATED", amount, null);
        return saved;
    }

    public Offer counterOffer(Long offerId, BigDecimal counterAmount, Long sellerId) {
        Offer o = offerRepository.findById(offerId).orElseThrow(() -> new IllegalArgumentException("Offer not found"));
        if (!sellerId.equals(o.getSellerId()) || !"PENDING".equals(o.getStatus()) && !"COUNTERED".equals(o.getStatus())) {
            throw new IllegalArgumentException("Offer cannot be countered");
        }
        o.setCounterAmount(counterAmount);
        o.setStatus("COUNTERED");
        o.setUpdatedAt(Instant.now());
        offerRepository.save(o);
        addHistory(o.getId(), sellerId, "COUNTER_OFFER", counterAmount, null);
        return o;
    }

    public Offer acceptOffer(Long offerId, Long userId) {
        Offer o = offerRepository.findById(offerId).orElseThrow(() -> new IllegalArgumentException("Offer not found"));
        if (!userId.equals(o.getSellerId()) && !userId.equals(o.getBuyerId())) {
            throw new IllegalArgumentException("Not a participant");
        }
        if (!List.of("PENDING", "COUNTERED").contains(o.getStatus())) {
            throw new IllegalArgumentException("Offer is no longer active");
        }
        o.setStatus("ACCEPTED");
        o.setUpdatedAt(Instant.now());
        offerRepository.save(o);
        addHistory(o.getId(), userId, "OFFER_ACCEPTED", o.getCounterAmount() != null ? o.getCounterAmount() : o.getAmount(), null);
        return o;
    }

    public Offer rejectOffer(Long offerId, Long sellerId) {
        Offer o = offerRepository.findById(offerId).orElseThrow(() -> new IllegalArgumentException("Offer not found"));
        if (!sellerId.equals(o.getSellerId())) {
            throw new IllegalArgumentException("Only seller can reject");
        }
        o.setStatus("REJECTED");
        o.setUpdatedAt(Instant.now());
        offerRepository.save(o);
        addHistory(o.getId(), sellerId, "OFFER_REJECTED", null, null);
        return o;
    }

    public List<Offer> getMyOffers(Long userId) {
        return offerRepository.findByBuyerIdOrSellerIdOrderByCreatedAtDesc(userId, userId);
    }

    private void addHistory(Long offerId, Long actorId, String action, BigDecimal amount, String note) {
        OfferHistory h = new OfferHistory();
        h.offerId = offerId;
        h.actorUserId = actorId;
        h.action = action;
        h.amount = amount;
        h.note = note;
        h.createdAt = Instant.now();
        historyRepository.save(h);
    }
}