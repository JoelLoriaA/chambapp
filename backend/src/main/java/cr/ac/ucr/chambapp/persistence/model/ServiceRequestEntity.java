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
@Table(name = "service_requests")
public class ServiceRequestEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "request_number", nullable = false, unique = true)
    private String requestNumber;

    @Column(name = "client_id", nullable = false, updatable = false)
    private UUID clientId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "category_id", nullable = false)
    private ServiceCategoryEntity category;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "canton_id", nullable = false)
    private CantonEntity canton;

    @Column(name = "address_detail", nullable = false)
    private String addressDetail;

    @Column(nullable = false)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(name = "payment_method", nullable = false)
    private PaymentMethod paymentMethod;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private RequestStatus status;

    @Column(name = "min_fee", nullable = false)
    private BigDecimal minFee;

    @Column(name = "max_fee", nullable = false)
    private BigDecimal maxFee;

    @Column(name = "commission_percentage", nullable = false)
    private BigDecimal commissionPercentage;

    @Column(name = "created_at", nullable = false, updatable = false)
    private OffsetDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private OffsetDateTime updatedAt;

    protected ServiceRequestEntity() {
    }

    public ServiceRequestEntity(String requestNumber, UUID clientId, ServiceCategoryEntity category,
                                CantonEntity canton, String addressDetail, String description) {
        this.requestNumber = requestNumber;
        this.clientId = clientId;
        this.category = category;
        this.canton = canton;
        this.addressDetail = addressDetail;
        this.description = description;
        this.paymentMethod = PaymentMethod.CASH;
        this.status = RequestStatus.PENDING;
        this.minFee = category.getMinFee();
        this.maxFee = category.getMaxFee();
        this.commissionPercentage = category.getCommissionPercentage();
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

    public void cancel() {
        status = RequestStatus.CANCELLED;
    }

    public void hire() {
        status = RequestStatus.HIRED;
    }

    public boolean isPending() {
        return status == RequestStatus.PENDING;
    }

    public boolean isHired() {
        return status == RequestStatus.HIRED;
    }

    public boolean isOwnedBy(UUID candidateClientId) {
        return clientId.equals(candidateClientId);
    }

    public UUID getId() {
        return id;
    }

    public String getRequestNumber() {
        return requestNumber;
    }

    public UUID getClientId() {
        return clientId;
    }

    public ServiceCategoryEntity getCategory() {
        return category;
    }

    public CantonEntity getCanton() {
        return canton;
    }

    public String getAddressDetail() {
        return addressDetail;
    }

    public String getDescription() {
        return description;
    }

    public PaymentMethod getPaymentMethod() {
        return paymentMethod;
    }

    public RequestStatus getStatus() {
        return status;
    }

    public BigDecimal getMinFee() {
        return minFee;
    }

    public BigDecimal getMaxFee() {
        return maxFee;
    }

    public BigDecimal getCommissionPercentage() {
        return commissionPercentage;
    }

    public OffsetDateTime getCreatedAt() {
        return createdAt;
    }
}
