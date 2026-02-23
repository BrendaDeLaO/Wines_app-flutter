package pe.edu.vallegrande.wines.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.vallegrande.wines.dto.SaleRequest;
import pe.edu.vallegrande.wines.dto.SaleResponse;
import pe.edu.vallegrande.wines.model.Sale;
import pe.edu.vallegrande.wines.model.SaleDetail;
import pe.edu.vallegrande.wines.model.SaleSummary;
import pe.edu.vallegrande.wines.model.Product;
import pe.edu.vallegrande.wines.repository.SaleRepository;
import pe.edu.vallegrande.wines.repository.SaleDetailRepository;
import pe.edu.vallegrande.wines.repository.SaleSummaryRepository;
import pe.edu.vallegrande.wines.repository.ProductRepository;
import pe.edu.vallegrande.wines.dto.SaleDetailResponse;

import java.math.BigDecimal;
import java.sql.Date;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SaleServiceImpl implements pe.edu.vallegrande.wines.service.SaleService {

    private final SaleRepository saleRepository;
    private final SaleDetailRepository saleDetailRepository;
    private final SaleSummaryRepository saleSummaryRepository;
    private final ProductRepository productRepository;

    @Override
    @Transactional
    public SaleResponse createSale(SaleRequest request) {
        // 1. Cabecera
        Sale sale = new Sale();
        sale.setCustomerId(request.getCustomerId());
        sale.setSaleDate(Date.valueOf(LocalDate.now()));
        sale.setDeliveryType(request.getDeliveryType());
        sale.setPaymentMethod(request.getPaymentMethod());
        Sale savedSale = saleRepository.save(sale);

        // 2. Líneas
        List<SaleDetail> detailList = new ArrayList<>();
        BigDecimal total = BigDecimal.ZERO;
        for (SaleRequest.SaleDetailRequest d : request.getDetails()) {
            SaleDetail detail = new SaleDetail();
            detail.setSaleId(savedSale.getId());
            detail.setProductId(d.getProductId());
            detail.setQuantity(d.getQuantity());
            detail.setPriceSale(d.getPriceSale());
            detailList.add(saleDetailRepository.save(detail));
            total = total.add(d.getPriceSale().multiply(BigDecimal.valueOf(d.getQuantity())));
        }

        // 3. Resumen
        SaleSummary summary = new SaleSummary();
        summary.setSaleId(savedSale.getId());
        summary.setTotalCalculatedSale(total);
        SaleSummary savedSummary = saleSummaryRepository.save(summary);

        // 4. Respuesta
        SaleResponse response = new SaleResponse();
        response.setSale(savedSale);
        
        // Convertir a DTO con el código del producto
        List<SaleDetailResponse> detailResponses = detailList.stream().map(detail -> {
            SaleDetailResponse detailResponse = new SaleDetailResponse();
            detailResponse.setId(detail.getId());
            detailResponse.setProductId(detail.getProductId());
            detailResponse.setQuantity(detail.getQuantity());
            detailResponse.setPriceSale(detail.getPriceSale());
            detailResponse.setSaleId(detail.getSaleId());
            
            // Obtener el código del producto
            String productCode = productRepository.findById(detail.getProductId())
                .map(Product::getCode)
                .orElse("N/A");
            detailResponse.setProductCode(productCode);
            
            return detailResponse;
        }).collect(Collectors.toList());
        
        response.setDetails(detailResponses);
        response.setSummary(savedSummary);
        return response;
    }

    @Override
    public List<SaleResponse> getAllSales() {
        List<Sale> sales = saleRepository.findAll();
        return sales.stream().map(sale -> {
            SaleResponse response = new SaleResponse();
            response.setSale(sale);
            
            // Obtener los detalles de la venta
            List<SaleDetail> details = saleDetailRepository.findBySaleId(sale.getId());
            
            // Convertir a DTO con el código del producto
            List<SaleDetailResponse> detailResponses = details.stream().map(detail -> {
                SaleDetailResponse detailResponse = new SaleDetailResponse();
                detailResponse.setId(detail.getId());
                detailResponse.setProductId(detail.getProductId());
                detailResponse.setQuantity(detail.getQuantity());
                detailResponse.setPriceSale(detail.getPriceSale());
                detailResponse.setSaleId(detail.getSaleId());
                
                // Obtener el código del producto
                String productCode = productRepository.findById(detail.getProductId())
                    .map(Product::getCode)
                    .orElse("N/A");
                detailResponse.setProductCode(productCode);
                
                return detailResponse;
            }).collect(Collectors.toList());
            
            response.setDetails(detailResponses);
            
            // Obtener el resumen de la venta
            SaleSummary summary = saleSummaryRepository.findBySaleId(sale.getId())
                .orElse(new SaleSummary());
            response.setSummary(summary);
            
            return response;
        }).collect(Collectors.toList());
    }
}