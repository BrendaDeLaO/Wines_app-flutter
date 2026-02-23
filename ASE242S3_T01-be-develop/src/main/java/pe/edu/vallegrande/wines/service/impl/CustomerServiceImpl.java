package pe.edu.vallegrande.wines.service.impl;

import org.springframework.stereotype.Service;
import pe.edu.vallegrande.wines.model.Customer;
import pe.edu.vallegrande.wines.repository.CustomerRepository;
import pe.edu.vallegrande.wines.service.CustomerService;

import java.util.List;
import java.util.Optional;

@Service
public class CustomerServiceImpl implements CustomerService {

    private final CustomerRepository customerRepository;

    public CustomerServiceImpl(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    @Override
    public List<Customer> getAll() {
        return customerRepository.findAll();
    }

    @Override
    public Optional<Customer> getById(Integer id) {
        return customerRepository.findById(id);
    }
    
    // Nuevo: Búsqueda por estado
    @Override
    public List<Customer> getByState(String state) {
        return customerRepository.findByState(state);
    }
    
    // Nuevo: Búsqueda por ID y estado
    @Override
    public Optional<Customer> getByIdAndState(Integer id, String state) {
        return customerRepository.findByIdAndState(id, state);
    }

    @Override
    public Customer save(Customer customer) {
        return customerRepository.save(customer);
    }

    // Nuevo: Eliminación lógica
    @Override
    public void deleteLogical(Integer id) {
        Optional<Customer> customer = customerRepository.findById(id);
        if (customer.isPresent()) {
            Customer c = customer.get();
            c.setState("Inactivo"); // O el estado que uses para eliminado
            customerRepository.save(c);
        }
    }

    // Nuevo: Restauración lógica
    @Override
    public void restoreLogical(Integer id) {
        Optional<Customer> customer = customerRepository.findById(id);
        if (customer.isPresent()) {
            Customer c = customer.get();
            c.setState("Activo"); // O el estado que uses para restaurado
            customerRepository.save(c);
        }
    }
}