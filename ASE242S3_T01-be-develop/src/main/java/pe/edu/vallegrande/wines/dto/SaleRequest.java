package pe.edu.vallegrande.wines.dto;

import lombok.Data;
import java.math.BigDecimal;
import java.util.List;

@Data
public class SaleRequest {
    private Integer customerId;
    private String deliveryType;
    private String paymentMethod;
    private List<SaleDetailRequest> details;

    @Data
    public static class SaleDetailRequest {
        private Integer productId;
        private Integer quantity;
        private BigDecimal priceSale;
    }
}