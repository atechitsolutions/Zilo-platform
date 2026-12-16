package in.bazaar.api;

import in.bazaar.domain.Notification;
import in.bazaar.repo.NotificationRepository;
import in.bazaar.repo.UserRepository;
import in.bazaar.service.NotificationService;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/api/v1/notifications")
public class NotificationController {
    private final NotificationService notificationService;
    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;

    public NotificationController(NotificationService notificationService, NotificationRepository notificationRepository,
                                  UserRepository userRepository) {
        this.notificationService = notificationService;
        this.notificationRepository = notificationRepository;
        this.userRepository = userRepository;
    }

    @GetMapping
    public List<Notification> list(@RequestHeader("Authorization") String auth) {
        String email = extractEmail(auth);
        Long userId = getUserId(email);
        return notificationService.getNotifications(userId);
    }

    @GetMapping("/unread")
    public List<Notification> unread(@RequestHeader("Authorization") String auth) {
        String email = extractEmail(auth);
        Long userId = getUserId(email);
        return notificationService.getUnreadNotifications(userId);
    }

    @GetMapping("/unread-count")
    public Map<String, Object> unreadCount(@RequestHeader("Authorization") String auth) {
        String email = extractEmail(auth);
        Long userId = getUserId(email);
        return Map.of("count", notificationService.countUnread(userId));
    }

    @PostMapping("/{id}/read")
    public Map<String, Object> markRead(@PathVariable Long id, @RequestHeader("Authorization") String auth) {
        String email = extractEmail(auth);
        Long userId = getUserId(email);
        notificationService.markRead(id, userId);
        return Map.of("read", true);
    }

    @PostMapping("/read-all")
    public Map<String, Object> markAllRead(@RequestHeader("Authorization") String auth) {
        String email = extractEmail(auth);
        Long userId = getUserId(email);
        notificationService.markAllRead(userId);
        return Map.of("readAll", true);
    }

    private String extractEmail(String auth) {
        if (auth == null || !auth.startsWith("Bearer ")) throw new IllegalArgumentException("Missing token");
        return auth.substring(7);
    }

    private Long getUserId(String email) {
        return userRepository.findByEmail(email)
            .map(u -> u.getId())
            .orElseThrow(() -> new IllegalArgumentException("User not found"));
    }
}