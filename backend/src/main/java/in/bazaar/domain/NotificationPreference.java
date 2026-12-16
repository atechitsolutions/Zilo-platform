package in.bazaar.domain;

import jakarta.persistence.*;

@Entity
@Table(name = "notification_preferences")
public class NotificationPreference {
    @Id
    @Column(name = "user_id")
    public Long userId;

    @Column(nullable = false)
    public boolean inApp = true;

    @Column(nullable = false)
    public boolean email = true;

    @Column(nullable = false)
    public boolean sms = false;

    @Column(nullable = false)
    public boolean push = true;

    @Column(name = "preferences_json", columnDefinition = "JSON")
    public String preferencesJson;

    public NotificationPreference() {}
}