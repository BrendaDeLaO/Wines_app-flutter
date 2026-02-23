package pe.edu.vallegrande.wines.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pe.edu.vallegrande.wines.model.Customer;

import java.util.List;
import java.util.Optional;

@Repository
public interface CustomerRepository extends JpaRepository<Customer, Integer> {
    
    // Método para buscar por estado
    List<Customer> findByState(String state);

    // Método para buscar por ID y estado
    Optional<Customer> findByIdAndState(Integer id, String state);
}