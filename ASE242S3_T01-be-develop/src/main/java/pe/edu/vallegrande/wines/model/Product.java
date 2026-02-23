package pe.edu.vallegrande.wines.model;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDate; // Prueva de cambio
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "product")
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "product_name", nullable = false)
    private String productName;

    @Column(name = "product_size", nullable = false)
    private Integer productSize;

    @Column(name = "price", nullable = false)
    private Double price;

    @Column(name = "product_category", nullable = false)
    private String productCategory;

    @Column(name = "product_description", nullable = false)
    private String productDescription;

    @Column(name = "awards")
    private String awards;

    @Column(name = "vintage_year", nullable = false)
    private Integer vintageYear;

    @Column(name = "register_date", nullable = false)
    private LocalDate registerDate;

    @Column(name = "stock", nullable = false)
    private Integer stock;

    @Column(name = "state", nullable = false)
    private Boolean state;

    @Column(name = "code", nullable = false, unique = true)
    private String code;

    @Column(name = "series")
    private String series;

    // Auditoría
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;

    @Column(name = "restored_at")
    private LocalDateTime restoredAt;
}