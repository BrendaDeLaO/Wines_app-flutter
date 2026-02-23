package pe.edu.vallegrande.wines.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class SaleDetailResponse {
    private Integer id;
    private Integer productId;
    private String productCode;
    private Integer quantity;
    private BigDecimal priceSale;
    private Integer saleId;
}
