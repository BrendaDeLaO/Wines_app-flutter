package pe.edu.vallegrande.wines.service;

import pe.edu.vallegrande.wines.dto.SaleRequest;
import pe.edu.vallegrande.wines.dto.SaleResponse;
import java.util.List;

public interface SaleService {
    SaleResponse createSale(SaleRequest request);
    List<SaleResponse> getAllSales();
}