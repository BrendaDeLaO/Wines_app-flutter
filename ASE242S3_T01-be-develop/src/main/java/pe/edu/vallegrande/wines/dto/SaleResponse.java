package pe.edu.vallegrande.wines.dto;

import lombok.Data;
import pe.edu.vallegrande.wines.model.Sale;
import pe.edu.vallegrande.wines.model.SaleSummary;

import java.util.List;

@Data
public class SaleResponse {
    private Sale sale;
    private List<SaleDetailResponse> details;
    private SaleSummary summary;
}