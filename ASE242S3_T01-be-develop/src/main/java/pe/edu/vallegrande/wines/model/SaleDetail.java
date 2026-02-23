package pe.edu.vallegrande.wines.model;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;

@Data
@Entity
@Table(name = "saleDetail")
public class SaleDetail {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "product_id", nullable = false)
    private Integer productId;

    @Column(name = "sale_id", nullable = false)
    private Integer saleId;

    @Column(name = "price_sale", nullable = false, precision = 10, scale = 2)
    private BigDecimal priceSale;

    @Column(name = "quantity", nullable = false)
    private Integer quantity;
}