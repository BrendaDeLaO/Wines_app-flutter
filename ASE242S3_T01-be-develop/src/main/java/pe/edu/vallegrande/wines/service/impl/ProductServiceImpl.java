package pe.edu.vallegrande.wines.service.impl;

import org.springframework.stereotype.Service;
import pe.edu.vallegrande.wines.model.Product;
import pe.edu.vallegrande.wines.repository.ProductRepository;
import pe.edu.vallegrande.wines.service.ProductService;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;

    public ProductServiceImpl(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @Override
    public List<Product> getAll() {
        return productRepository.findAll();
    }

    @Override
    public Optional<Product> getById(Integer id) {
        return productRepository.findById(id);
    }

    @Override
    public List<Product> getByState(Boolean state) {
        return productRepository.findByState(state);
    }

    @Override
    public Optional<Product> getByIdAndState(Integer id, Boolean state) {
        return productRepository.findByIdAndState(id, state);
    }

    @Override
    public Product save(Product product) {
        if (product.getId() == null) { // Nuevo
            product.setCreatedAt(LocalDateTime.now());
            product.setState(true);
        } else { // Actualización
            product.setUpdatedAt(LocalDateTime.now());
        }
        return productRepository.save(product);
    }

    @Override
    public Product deleteLogical(Integer id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Producto no encontrado"));
        product.setState(false);
        product.setDeletedAt(LocalDateTime.now());
        return productRepository.save(product);
    }

    @Override
    public Product restoreLogical(Integer id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Producto no encontrado"));
        product.setState(true);
        product.setRestoredAt(LocalDateTime.now());
        return productRepository.save(product);
    }

    @Override
    public List<Product> searchByName(String productName) {
        return productRepository.findByProductNameContainingIgnoreCase(productName);
    }

    @Override
    public List<Product> searchByCategory(String productCategory) {
        return productRepository.findByProductCategoryContainingIgnoreCase(productCategory);
    }

    @Override
    public List<Product> searchByNameOrCategory(String productName, String productCategory) {
        if (productName != null && productCategory != null) {
            return productRepository.findByProductNameContainingIgnoreCaseOrProductCategoryContainingIgnoreCase(productName, productCategory);
        } else if (productName != null) {
            return searchByName(productName);
        } else if (productCategory != null) {
            return searchByCategory(productCategory);
        }
        return getAll();
    }
}