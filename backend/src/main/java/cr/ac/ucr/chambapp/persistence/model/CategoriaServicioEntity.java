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
@Table(name = "categoria_servicio")
public class CategoriaServicioEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, unique = true)
    private String nombre;

    @Column(name = "tarifa_minima", nullable = false)
    private BigDecimal tarifaMinima;

    @Column(name = "tarifa_maxima", nullable = false)
    private BigDecimal tarifaMaxima;

    @Column(name = "porcentaje_comision", nullable = false)
    private BigDecimal porcentajeComision;

    @Column(nullable = false)
    private boolean activa;

    protected CategoriaServicioEntity() {
    }

    public CategoriaServicioEntity(String nombre, BigDecimal tarifaMinima, BigDecimal tarifaMaxima,
                                   BigDecimal porcentajeComision) {
        this.nombre = nombre;
        this.tarifaMinima = tarifaMinima;
        this.tarifaMaxima = tarifaMaxima;
        this.porcentajeComision = porcentajeComision;
        this.activa = true;
    }

    public UUID getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public BigDecimal getTarifaMinima() {
        return tarifaMinima;
    }

    public BigDecimal getTarifaMaxima() {
        return tarifaMaxima;
    }

    public BigDecimal getPorcentajeComision() {
        return porcentajeComision;
    }

    public boolean isActiva() {
        return activa;
    }
}
