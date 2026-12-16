package in.bazaar.domain;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "cms_pages", uniqueConstraints = {
    @UniqueConstraint(name = "uq_cms_slug", columnNames = "slug")
})
public class CmsPage {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @Column(nullable = false, length = 160, unique = true)
    public String slug;

    @Column(nullable = false, length = 200)
    public String title;

    @Column(columnDefinition = "MEDIUMTEXT")
    public String body;

    @Column(nullable = false, length = 20)
    public String status = "DRAFT";

    @Column(length = 200, name = "seo_title")
    public String seoTitle;

    @Column(length = 320, name = "seo_description")
    public String seoDescription;

    @Column(name = "updated_at")
    public Instant updatedAt = Instant.now();

    public CmsPage() {}
}