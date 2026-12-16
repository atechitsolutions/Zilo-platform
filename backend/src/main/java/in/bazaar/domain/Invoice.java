package in.bazaar.domain;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "invoices", uniqueConstraints = {
    @UniqueConstraint(name = "uq_invoice_number", columnNames = "invoiceNumber")
})
public class Invoice {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @Column(nullable = false, name = "payment_id")
    public Long paymentId;

    @Column(nullable = false, length = 80, unique = true)
    public String invoiceNumber;

    @Column(length = 1000, name = "document_url")
    public String documentUrl;

    @Column(name = "issued_at")
    public Instant issuedAt = Instant.now();

    public Invoice() {}
}