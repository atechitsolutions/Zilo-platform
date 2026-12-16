package in.bazaar.service;

import in.bazaar.domain.Notification;
import in.bazaar.repo.NotificationRepository;
import in.bazaar.repo.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.Instant;
import java.util.List;
import java.util.Map;

@Service
@Transactional
public class NotificationService {
    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;

    public NotificationService(NotificationRepository notificationRepository, UserRepository userRepository) {
        this.notificationRepository = notificationRepository;
        this.userRepository = userRepository;
    }

    public void createNotification(Long userId, String eventType, String title, String body, Map<String, Object> payload) {
        userRepository.findById(userId).orElseThrow(() -> new IllegalArgumentException("User not found"));
        Notification n = new Notification();
        n.setUserId(userId);
        n.setEventType(eventType);
        n.setTitle(title);
        n.setBody(body);
        n.setCreatedAt(Instant.now());
        notificationRepository.save(n);
    }

    public List<Notification> getNotifications(Long userId) {
        return notificationRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }

    public List<Notification> getUnreadNotifications(Long userId) {
        return notificationRepository.findByUserIdAndReadAtIsNullOrderByCreatedAtDesc(userId);
    }

    public long countUnread(Long userId) {
        return notificationRepository.countByUserIdAndReadAtIsNull(userId);
    }

    public void markRead(Long notificationId, Long userId) {
        List<Notification> notifications = notificationRepository.findByUserIdOrderByCreatedAtDesc(userId);
        for (Notification n : notifications) {
            if (n.getId().equals(notificationId)) {
                n.setReadAt(Instant.now());
                notificationRepository.save(n);
                return;
            }
        }
        throw new IllegalArgumentException("Notification not found");
    }

    public void markAllRead(Long userId) {
        List<Notification> notifications = notificationRepository.findByUserIdAndReadAtIsNullOrderByCreatedAtDesc(userId);
        Instant now = Instant.now();
        for (Notification n : notifications) {
            n.setReadAt(now);
        }
        notificationRepository.saveAll(notifications);
    }
}