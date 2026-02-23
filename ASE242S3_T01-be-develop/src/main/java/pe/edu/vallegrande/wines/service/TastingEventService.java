package pe.edu.vallegrande.wines.service;

import pe.edu.vallegrande.wines.model.TastingEvent;
import pe.edu.vallegrande.wines.model.Location;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface TastingEventService {
    List<TastingEvent> findAll();
    List<TastingEvent> findAllActive();
    List<TastingEvent> findByState(String state);
    Optional<TastingEvent> findById(Integer id);
    TastingEvent save(TastingEvent tastingEvent);
    
    TastingEvent deactivateEvent(Integer id);
    TastingEvent activateEvent(Integer id);
    
    void deleteLogical(Integer id);
    void restoreLogical(Integer id);
    TastingEvent createCompleteEvent(TastingEvent event, Location location);
    
    // Búsquedas
    List<TastingEvent> searchByName(String name);
    List<TastingEvent> searchByDateRange(LocalDate startDate, LocalDate endDate);
    List<TastingEvent> searchByPriceRange(Double minPrice, Double maxPrice);
    
    // NUEVO: Para frontend
    List<TastingEvent> searchByNameAndState(String name, String state);
    List<TastingEvent> searchAdvanced(String startDate, String endDate, Double minPrice, Double maxPrice, Integer minCapacity, Integer maxCapacity);
    List<TastingEvent> searchByCapacityRange(Integer minCapacity, Integer maxCapacity);
}