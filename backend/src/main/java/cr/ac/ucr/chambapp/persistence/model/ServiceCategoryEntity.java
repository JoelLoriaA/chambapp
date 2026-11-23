package cr.ac.ucr.chambapp.persistence.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Table(name = "service_categories")
public class ServiceCategoryEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, unique = true)
    private String name;

    @Column(name = "min_fee", nullable = false)
    private BigDecimal minFee;

    @Column(name = "max_fee", nullable = false)
    private BigDecimal maxFee;

    @Column(name = "commission_percentage", nullable = false)
    private BigDecimal commissionPercentage;

    @Column(nullable = false)
    private boolean active;

    protected ServiceCategoryEntity() {
    }

    public ServiceCategoryEntity(String name, BigDecimal minFee, BigDecimal maxFee, BigDecimal commissionPercentage) {
        this.name = name;
        this.minFee = minFee;
        this.maxFee = maxFee;
        this.commissionPercentage = commissionPercentage;
        this.active = true;
    }

    public void deactivate() {
        active = false;
    }

    public UUID getId() {
        return id;
    }

    public String getName() {
        return name;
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

    public boolean isActive() {
        return active;
    }
}
