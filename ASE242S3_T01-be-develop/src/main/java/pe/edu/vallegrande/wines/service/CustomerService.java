package pe.edu.vallegrande.wines.service;

import pe.edu.vallegrande.wines.model.Customer;

import java.util.List;
import java.util.Optional;

public interface CustomerService {

    List<Customer> getAll();

    Optional<Customer> getById(Integer id);
    
    // Nuevo: Listar por estado
    List<Customer> getByState(String state);
    
    // Nuevo: Listar por ID y estado
    Optional<Customer> getByIdAndState(Integer id, String state);

    Customer save(Customer customer);

    // Eliminación lógica (PATCH)
    void deleteLogical(Integer id);
    
    // Restauración lógica (PATCH)
    void restoreLogical(Integer id);
}