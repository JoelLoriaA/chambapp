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
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;

import java.time.OffsetDateTime;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@Entity
@Table(name = "provider_profiles")
public class ProviderProfileEntity {

    private static final int IDENTIFICATION_LENGTH = 9;
    private static final int IBAN_LENGTH = 22;
    private static final int STATUS_LENGTH = 30;
    private static final int REJECTION_REASON_LENGTH = 500;
    private static final int BANK_ACCOUNT_VISIBLE_DIGITS = 4;
    private static final int IDENTIFICATION_FIRST_DIGITS = 1;
    private static final int IDENTIFICATION_SECOND_DIGITS = 4;
    private static final int IDENTIFICATION_THIRD_DIGITS = 4;


    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "account_id", nullable = false, updatable = false)
    private UUID accountId;

    @Column(name = "identification_number", nullable = false, updatable = false, length = IDENTIFICATION_LENGTH)
    private String identificationNumber;

    @Column(name = "bank_account_iban", nullable = false, length = IBAN_LENGTH)
    private String bankAccountIban;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = STATUS_LENGTH)
    private ProviderProfileStatus status;

    @Column(name = "rejection_reason", length = REJECTION_REASON_LENGTH)
    private String rejectionReason;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(name = "provider_categories",
            joinColumns = @JoinColumn(name = "profile_id"),
            inverseJoinColumns = @JoinColumn(name = "category_id"))
    private Set<ServiceCategoryEntity> categories = new HashSet<>();

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(name = "provider_coverage_cantons",
            joinColumns = @JoinColumn(name = "profile_id"),
            inverseJoinColumns = @JoinColumn(name = "canton_id"))
    private Set<CantonEntity> coverageCantons = new HashSet<>();

    @Column(name = "created_at", nullable = false, updatable = false)
    private OffsetDateTime createdAt;

        @Column(name = "updated_at", nullable = false)
    private OffsetDateTime updatedAt;

    @Column(name = "decided_at")
    private OffsetDateTime decidedAt;

    @Column(name = "decided_by")
    private UUID decidedBy;

    protected ProviderProfileEntity() {
    }

    public ProviderProfileEntity(UUID accountId, String identificationNumber, String bankAccountIban,
                                 Set<ServiceCategoryEntity> categories, Set<CantonEntity> coverageCantons) {
        this.accountId = accountId;
        this.identificationNumber = identificationNumber;
        this.bankAccountIban = bankAccountIban;
        this.categories = new HashSet<>(categories);
        this.coverageCantons = new HashSet<>(coverageCantons);
        this.status = ProviderProfileStatus.PENDING_VERIFICATION;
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

        public String bankAccountLast4() {
        return bankAccountIban.substring(bankAccountIban.length() - BANK_ACCOUNT_VISIBLE_DIGITS);
    }

    public boolean isPendingVerification() {
        return status == ProviderProfileStatus.PENDING_VERIFICATION;
    }

    public void approve(UUID administratorId) {
        status = ProviderProfileStatus.ACTIVE;
        rejectionReason = null;
        registerDecision(administratorId);
    }

    public void reject(String reason, UUID administratorId) {
        status = ProviderProfileStatus.REJECTED;
        rejectionReason = reason;
        registerDecision(administratorId);
    }

    private void registerDecision(UUID administratorId) {
        decidedAt = OffsetDateTime.now();
        decidedBy = administratorId;
    }

    public String formattedIdentificationNumber() {
        return identificationNumber.substring(0, IDENTIFICATION_FIRST_DIGITS) + "-"
                + identificationNumber.substring(IDENTIFICATION_FIRST_DIGITS,
                        IDENTIFICATION_FIRST_DIGITS + IDENTIFICATION_SECOND_DIGITS) + "-"
                + identificationNumber.substring(IDENTIFICATION_FIRST_DIGITS + IDENTIFICATION_SECOND_DIGITS,
                        IDENTIFICATION_FIRST_DIGITS + IDENTIFICATION_SECOND_DIGITS
                                + IDENTIFICATION_THIRD_DIGITS);
    }



    public UUID getId() {
        return id;
    }

    public UUID getAccountId() {
        return accountId;
    }

    public String getIdentificationNumber() {
        return identificationNumber;
    }

    public String getBankAccountIban() {
        return bankAccountIban;
    }

    public ProviderProfileStatus getStatus() {
        return status;
    }

    public String getRejectionReason() {
        return rejectionReason;
    }

    public Set<ServiceCategoryEntity> getCategories() {
        return categories;
    }

    public Set<CantonEntity> getCoverageCantons() {
        return coverageCantons;
    }

    public OffsetDateTime getCreatedAt() {
        return createdAt;
    }

        public OffsetDateTime getUpdatedAt() {
        return updatedAt;
    }

    public OffsetDateTime getDecidedAt() {
        return decidedAt;
    }

    public UUID getDecidedBy() {
        return decidedBy;
    }
}
