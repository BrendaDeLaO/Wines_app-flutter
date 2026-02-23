package pe.edu.vallegrande.wines.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pe.edu.vallegrande.wines.model.Product;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProductRepository extends JpaRepository<Product, Integer> {
    
    // Tipo de parámetro cambiado de String a Boolean
    List<Product> findByState(Boolean state);
    
    // Tipo de parámetro cambiado de String a Boolean
    Optional<Product> findByIdAndState(Integer id, Boolean state);

    // ➜ Nuevo: buscar por código
    Optional<Product> findByCode(String code);
    
    // Buscar por nombre (ignorando mayúsculas/minúsculas)
    List<Product> findByProductNameContainingIgnoreCase(String productName);
    
    // Buscar por categoría
    List<Product> findByProductCategoryContainingIgnoreCase(String productCategory);
    
    // Buscar por nombre o categoría
    List<Product> findByProductNameContainingIgnoreCaseOrProductCategoryContainingIgnoreCase(String productName, String productCategory);

    Optional<Product> findTopByCodeStartingWithOrderByCodeDesc(String prefix);
}