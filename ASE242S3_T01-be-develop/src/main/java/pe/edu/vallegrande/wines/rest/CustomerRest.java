package pe.edu.vallegrande.wines.rest;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pe.edu.vallegrande.wines.model.Customer;
import pe.edu.vallegrande.wines.service.CustomerService;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/customers")
public class CustomerRest {

    private final CustomerService customerService;

    public CustomerRest(CustomerService customerService) {
        this.customerService = customerService;
    }

    // LISTAR TODOS (GET)
    @GetMapping
    public List<Customer> getAllCustomers() {
        return customerService.getAll();
    }

    // LISTAR POR ID (GET)
    @GetMapping("/{id}")
    public ResponseEntity<Customer> getCustomerById(@PathVariable Integer id) {
        Optional<Customer> customer = customerService.getById(id);
        return customer.map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    // LISTAR POR ESTADO (GET)
    @GetMapping("/state/{state}")
    public List<Customer> getCustomersByState(@PathVariable String state) {
        return customerService.getByState(state);
    }
    
    // CREAR (POST)
    @PostMapping
    public Customer createCustomer(@RequestBody Customer customer) {
        // Al crear un cliente, su estado será "Activo" por defecto
        customer.setState("Activo");
        return customerService.save(customer);
    }

    // EDITAR (PUT)
    @PutMapping("/{id}")
    public ResponseEntity<Customer> updateCustomer(@PathVariable Integer id, @RequestBody Customer customerDetails) {
        Optional<Customer> optionalCustomer = customerService.getById(id);
        if (optionalCustomer.isPresent()) {
            Customer existingCustomer = optionalCustomer.get();
            existingCustomer.setName(customerDetails.getName());
            existingCustomer.setLastName(customerDetails.getLastName());
            existingCustomer.setEmail(customerDetails.getEmail());
            existingCustomer.setPhone(customerDetails.getPhone());
            existingCustomer.setAddress(customerDetails.getAddress());
            // No se modifica el estado en una actualización normal
            return ResponseEntity.ok(customerService.save(existingCustomer));
        } else {
            return ResponseEntity.notFound().build();
        }
    }
    
    // ELIMINACIÓN LÓGICA (PATCH)
    @PatchMapping("/delete/{id}")
    public ResponseEntity<Void> deleteLogicalCustomer(@PathVariable Integer id) {
        customerService.deleteLogical(id);
        return ResponseEntity.noContent().build();
    }

    // RESTAURACIÓN LÓGICA (PATCH)
    @PatchMapping("/restore/{id}")
    public ResponseEntity<Void> restoreLogicalCustomer(@PathVariable Integer id) {
        customerService.restoreLogical(id);
        return ResponseEntity.noContent().build();
    }
}