package pe.edu.vallegrande.wines.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pe.edu.vallegrande.wines.model.SaleSummary;

import java.util.Optional;

@Repository
public interface SaleSummaryRepository extends JpaRepository<SaleSummary, Integer> {
    Optional<SaleSummary> findBySaleId(Integer saleId);
}