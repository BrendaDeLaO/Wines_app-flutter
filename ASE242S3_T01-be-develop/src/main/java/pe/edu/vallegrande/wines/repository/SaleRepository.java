package pe.edu.vallegrande.wines.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pe.edu.vallegrande.wines.model.Sale;

@Repository
public interface SaleRepository extends JpaRepository<Sale, Integer> { }