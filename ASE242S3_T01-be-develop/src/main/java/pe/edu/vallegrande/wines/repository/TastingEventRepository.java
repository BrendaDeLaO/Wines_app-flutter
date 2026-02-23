package pe.edu.vallegrande.wines.repository;

import pe.edu.vallegrande.wines.model.TastingEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface TastingEventRepository extends JpaRepository<TastingEvent, Integer> {

    @Query("SELECT t FROM TastingEvent t WHERE t.state = ?1 AND (t.deletedAt IS NULL OR t.state = 'Inactivo')")  // CAMBIO: Incluye inactivos
    List<TastingEvent> findByState(String state);

    @Query("SELECT t FROM TastingEvent t WHERE t.state = 'Activo' AND t.deletedAt IS NULL")
    List<TastingEvent> findAllActive();

    @Modifying
    @Transactional
    @Query("UPDATE TastingEvent t SET t.state = 'Inactivo', t.deletedAt = CURRENT_TIMESTAMP WHERE t.id = ?1 AND t.state = 'Activo' AND t.deletedAt IS NULL")
    int deactivate(Integer id);

    @Modifying
    @Transactional
    @Query("UPDATE TastingEvent t SET t.state = 'Activo', t.deletedAt = NULL, t.restoredAt = CURRENT_TIMESTAMP WHERE t.id = ?1 AND t.state = 'Inactivo'")
    int activate(Integer id);

    @Modifying
    @Transactional
    @Query("UPDATE TastingEvent t SET t.state = 'Inactivo', t.deletedAt = CURRENT_TIMESTAMP WHERE t.id = ?1")
    void logicalDelete(Integer id);

    @Modifying
    @Transactional
    @Query("UPDATE TastingEvent t SET t.state = 'Activo', t.deletedAt = NULL, t.restoredAt = CURRENT_TIMESTAMP WHERE t.id = ?1")
    void restore(Integer id);

    @Query("SELECT t FROM TastingEvent t WHERE t.id = ?1 AND t.deletedAt IS NULL")
    Optional<TastingEvent> findActiveById(Integer id);

    @Query("SELECT t FROM TastingEvent t WHERE t.id = ?1")
    Optional<TastingEvent> findByEventId(Integer id);

    @Query("SELECT t FROM TastingEvent t WHERE LOWER(t.eventName) LIKE LOWER(CONCAT('%', :name, '%')) AND (t.deletedAt IS NULL OR t.state = 'Inactivo')")  // CAMBIO: Incluye inactivos, case-insensitive
    List<TastingEvent> findByNameContaining(@Param("name") String name);

    @Query("SELECT t FROM TastingEvent t WHERE t.eventDate BETWEEN :startDate AND :endDate AND (t.deletedAt IS NULL OR t.state = 'Inactivo')")  // CAMBIO: Incluye inactivos
    List<TastingEvent> findByDateRange(@Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);

    @Query("SELECT t FROM TastingEvent t WHERE t.pricePerPerson BETWEEN :minPrice AND :maxPrice AND (t.deletedAt IS NULL OR t.state = 'Inactivo')")
    List<TastingEvent> findByPriceRange(@Param("minPrice") Double minPrice, @Param("maxPrice") Double maxPrice);

    // NUEVO: Nombre + estado
    @Query("SELECT t FROM TastingEvent t WHERE LOWER(t.eventName) LIKE LOWER(CONCAT('%', :name, '%')) AND t.state = :state AND (t.deletedAt IS NULL OR :state = 'Inactivo')")
    List<TastingEvent> findByNameAndStateContaining(@Param("name") String name, @Param("state") String state);

    // NUEVO: Capacidad
    @Query("SELECT t FROM TastingEvent t WHERE t.maxCapacity BETWEEN :min AND :max AND (t.deletedAt IS NULL OR t.state = 'Inactivo')")
    List<TastingEvent> findByCapacityRange(@Param("min") Integer minCapacity, @Param("max") Integer maxCapacity);
}