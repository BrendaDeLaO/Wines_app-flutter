package pe.edu.vallegrande.wines.model;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;

@Data
@Entity
@Table(name = "saleSummary")
public class SaleSummary {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "sale_id", nullable = false)
    private Integer saleId;

    @Column(name = "total_calculated_sale", nullable = false, precision = 10, scale = 2)
    private BigDecimal totalCalculatedSale;
}