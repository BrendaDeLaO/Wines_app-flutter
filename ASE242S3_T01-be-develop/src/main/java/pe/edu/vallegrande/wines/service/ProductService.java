package pe.edu.vallegrande.wines.service;

import pe.edu.vallegrande.wines.model.Product;

import java.util.List;
import java.util.Optional;

public interface ProductService {

    List<Product> getAll();

    Optional<Product> getById(Integer id);

    List<Product> getByState(Boolean state);

    Optional<Product> getByIdAndState(Integer id, Boolean state);

    Product save(Product product);

    Product deleteLogical(Integer id);

    Product restoreLogical(Integer id);

    // Métodos de búsqueda
    List<Product> searchByName(String productName);
    List<Product> searchByCategory(String productCategory);
    List<Product> searchByNameOrCategory(String productName, String productCategory);
}