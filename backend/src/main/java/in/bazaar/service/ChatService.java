package in.bazaar.service;

import in.bazaar.domain.Conversation;
import in.bazaar.domain.ChatMessage;
import in.bazaar.domain.Listing;
import in.bazaar.domain.User;
import in.bazaar.repo.ConversationRepository;
import in.bazaar.repo.ChatMessageRepository;
import in.bazaar.repo.ListingRepository;
import in.bazaar.repo.UserRepository;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class ChatService {
    private final ConversationRepository conversationRepository;
    private final ChatMessageRepository messageRepository;
    private final ListingRepository listingRepository;
    private final UserRepository userRepository;
    private final SimpMessagingTemplate broker;

    public ChatService(ConversationRepository conversationRepository, ChatMessageRepository messageRepository,
                       ListingRepository listingRepository, UserRepository userRepository, SimpMessagingTemplate broker) {
        this.conversationRepository = conversationRepository;
        this.messageRepository = messageRepository;
        this.listingRepository = listingRepository;
        this.userRepository = userRepository;
        this.broker = broker;
    }

    public Conversation startConversation(Long listingId, String buyerEmail) {
        Listing listing = listingRepository.findById(listingId)
            .filter(l -> "PUBLISHED".equals(l.status))
            .orElseThrow(() -> new IllegalArgumentException("Listing unavailable"));
        User seller = userRepository.findById(listing.sellerId)
            .orElseThrow(() -> new IllegalArgumentException("Seller not found"));
        if (seller.email.equals(buyerEmail)) {
            throw new IllegalArgumentException("Seller cannot start conversation with self");
        }
        Optional<Conversation> existing = conversationRepository.findByListingIdAndBuyerEmail(listingId, buyerEmail);
        if (existing.isPresent()) return existing.get();
        Conversation c = new Conversation();
        c.listingId = listingId;
        c.buyerEmail = buyerEmail;
        c.sellerEmail = seller.email;
        return conversationRepository.save(c);
    }

    public List<Conversation> listConversations(String userEmail) {
        return conversationRepository.findByBuyerEmailOrSellerEmailOrderByLastMessageAtDesc(userEmail, userEmail);
    }

    public List<ChatMessage> getMessages(Long conversationId, String userEmail) {
        Conversation c = conversationRepository.findById(conversationId)
            .orElseThrow(() -> new IllegalArgumentException("Conversation not found"));
        if (!c.buyerEmail.equals(userEmail) && !c.sellerEmail.equals(userEmail)) {
            throw new IllegalArgumentException("Not a participant");
        }
        return messageRepository.findTop200ByConversationIdOrderBySentAtAsc(conversationId);
    }

    public ChatMessage sendMessage(Long conversationId, String senderEmail, String body) {
        Conversation c = conversationRepository.findById(conversationId)
            .orElseThrow(() -> new IllegalArgumentException("Conversation not found"));
        if (!c.buyerEmail.equals(senderEmail) && !c.sellerEmail.equals(senderEmail)) {
            throw new IllegalArgumentException("Not a participant");
        }
        ChatMessage m = new ChatMessage();
        m.conversationId = conversationId;
        m.senderEmail = senderEmail;
        m.body = body.trim();
        m.sentAt = Instant.now();
        m = messageRepository.save(m);
        c.lastMessageAt = Instant.now();
        conversationRepository.save(c);
        String target = c.buyerEmail.equals(senderEmail) ? c.sellerEmail : c.buyerEmail;
        broker.convertAndSendToUser(target, "/queue/conversations/" + conversationId, m);
        return m;
    }

    public void markRead(Long conversationId, String userEmail) {
        Conversation c = conversationRepository.findById(conversationId)
            .orElseThrow(() -> new IllegalArgumentException("Conversation not found"));
        if (!c.buyerEmail.equals(userEmail) && !c.sellerEmail.equals(userEmail)) {
            throw new IllegalArgumentException("Not a participant");
        }
        List<ChatMessage> rows = messageRepository.findTop200ByConversationIdOrderBySentAtAsc(conversationId);
        Instant now = Instant.now();
        for (ChatMessage m : rows) {
            if (!m.senderEmail.equals(userEmail) && m.readAt == null) {
                m.readAt = now;
            }
        }
        messageRepository.saveAll(rows);
    }
}