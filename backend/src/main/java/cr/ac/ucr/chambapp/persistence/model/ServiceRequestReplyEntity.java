package cr.ac.ucr.chambapp.persistence.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "service_request_replies")
public class ServiceRequestReplyEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "request_id", nullable = false, updatable = false)
    private ServiceRequestEntity request;

    @Column(name = "provider_id", nullable = false, updatable = false)
    private UUID providerId;

    @Column(name = "proposed_fee", nullable = false, updatable = false)
    private BigDecimal proposedFee;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ReplyStatus status;

    @Column(name = "created_at", nullable = false, updatable = false)
    private OffsetDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private OffsetDateTime updatedAt;

    protected ServiceRequestReplyEntity() {
    }

    public ServiceRequestReplyEntity(ServiceRequestEntity request, UUID providerId, BigDecimal proposedFee) {
        this.request = request;
        this.providerId = providerId;
        this.proposedFee = proposedFee;
        this.status = ReplyStatus.PENDING;
    }

    @PrePersist
    void onCreate() {
        OffsetDateTime now = OffsetDateTime.now();
        createdAt = now;
        updatedAt = now;
    }

    @PreUpdate
    void onUpdate() {
        updatedAt = OffsetDateTime.now();
    }

    public void accept() {
        status = ReplyStatus.ACCEPTED;
    }

    public void discard() {
        status = ReplyStatus.DISCARDED;
    }

    public boolean isPending() {
        return status == ReplyStatus.PENDING;
    }

    public UUID getId() {
        return id;
    }

    public ServiceRequestEntity getRequest() {
        return request;
    }

    public UUID getProviderId() {
        return providerId;
    }

    public BigDecimal getProposedFee() {
        return proposedFee;
    }

    public ReplyStatus getStatus() {
        return status;
    }

    public OffsetDateTime getCreatedAt() {
        return createdAt;
    }
}
