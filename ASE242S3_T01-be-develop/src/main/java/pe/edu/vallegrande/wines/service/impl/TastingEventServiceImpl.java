package pe.edu.vallegrande.wines.service.impl;

import pe.edu.vallegrande.wines.model.TastingEvent;
import pe.edu.vallegrande.wines.model.Location;
import pe.edu.vallegrande.wines.repository.TastingEventRepository;
import pe.edu.vallegrande.wines.repository.LocationRepository;
import pe.edu.vallegrande.wines.service.TastingEventService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class TastingEventServiceImpl implements TastingEventService {

    @Autowired
    private TastingEventRepository tastingEventRepository;

    @Autowired
    private LocationRepository locationRepository;

    @Override
    public List<TastingEvent> findAll() {
        return tastingEventRepository.findAll();
    }

    @Override
    public List<TastingEvent> findAllActive() {
        return tastingEventRepository.findAllActive();
    }

    @Override
    public List<TastingEvent> findByState(String state) {
        return tastingEventRepository.findByState(state);
    }

    @Override
    public Optional<TastingEvent> findById(Integer id) {
        return tastingEventRepository.findById(id);
    }

    @Override
    public TastingEvent save(TastingEvent tastingEvent) {
        if (tastingEvent.getState() == null) {
            tastingEvent.setState("Activo");  // CAMBIO: Default siempre
        }
        return tastingEventRepository.save(tastingEvent);
    }

    @Override
    @Transactional
    public TastingEvent deactivateEvent(Integer id) {
        Optional<TastingEvent> optionalEvent = findById(id);
        if (optionalEvent.isPresent()) {
            TastingEvent event = optionalEvent.get();
            if ("Activo".equals(event.getState())) {
                event.setState("Inactivo");
                event.setDeletedAt(LocalDateTime.now());
                return tastingEventRepository.save(event);
            }
        }
        throw new RuntimeException("Evento no encontrado o ya inactivo");
    }

    @Override
    @Transactional
    public TastingEvent activateEvent(Integer id) {
        Optional<TastingEvent> optionalEvent = findById(id);
        if (optionalEvent.isPresent()) {
            TastingEvent event = optionalEvent.get();
            if ("Inactivo".equals(event.getState())) {
                event.setState("Activo");
                event.setRestoredAt(LocalDateTime.now());
                event.setDeletedAt(null);
                return tastingEventRepository.save(event);
            }
        }
        throw new RuntimeException("Evento no encontrado o ya activo");
    }

    @Override
    public void deleteLogical(Integer id) {
        deactivateEvent(id);
    }

    @Override
    public void restoreLogical(Integer id) {
        activateEvent(id);
    }

    @Override
    @Transactional
    public TastingEvent createCompleteEvent(TastingEvent event, Location location) {
        TastingEvent savedEvent = save(event);
        location.setTastingEvent(savedEvent);
        locationRepository.save(location);
        return savedEvent;
    }

    @Override
    public List<TastingEvent> searchByName(String name) {
        if (name == null || name.trim().isEmpty()) {
            return findAll();  // CAMBIO: Todos para búsqueda vacía
        }
        return tastingEventRepository.findByNameContaining(name.trim());
    }

    @Override
    public List<TastingEvent> searchByDateRange(LocalDate startDate, LocalDate endDate) {
        if (startDate == null || endDate == null) {
            return findAll();
        }
        return tastingEventRepository.findByDateRange(startDate, endDate);
    }

    @Override
    public List<TastingEvent> searchByPriceRange(Double minPrice, Double maxPrice) {
        if (minPrice == null || maxPrice == null) {
            return findAll();
        }
        return tastingEventRepository.findByPriceRange(minPrice, maxPrice);
    }

    // NUEVO: Combinado nombre + estado
    @Override
    public List<TastingEvent> searchByNameAndState(String name, String state) {
        if (name == null || name.trim().isEmpty()) return findByState(state);
        return tastingEventRepository.findByNameAndStateContaining(name.trim(), state);
    }

    // NUEVO: Avanzada (filtro en memoria por simplicidad)
    @Override
    public List<TastingEvent> searchAdvanced(String startDateStr, String endDateStr, Double minPrice, Double maxPrice, Integer minCapacity, Integer maxCapacity) {
        List<TastingEvent> results = findAll();  // Base: todos
        LocalDate startDate = startDateStr != null ? LocalDate.parse(startDateStr) : null;
        LocalDate endDate = endDateStr != null ? LocalDate.parse(endDateStr) : null;
        if (startDate != null && endDate != null) {
            results = results.stream().filter(e -> !e.getEventDate().isBefore(startDate) && !e.getEventDate().isAfter(endDate)).collect(Collectors.toList());
        }
        if (minPrice != null && maxPrice != null) {
            results = results.stream().filter(e -> e.getPricePerPerson() >= minPrice && e.getPricePerPerson() <= maxPrice).collect(Collectors.toList());
        }
        if (minCapacity != null && maxCapacity != null) {
            results = results.stream().filter(e -> e.getMaxCapacity() >= minCapacity && e.getMaxCapacity() <= maxCapacity).collect(Collectors.toList());
        }
        return results;
    }

    // NUEVO: Por capacidad
    @Override
    public List<TastingEvent> searchByCapacityRange(Integer minCapacity, Integer maxCapacity) {
        if (minCapacity == null || maxCapacity == null) return findAll();
        return tastingEventRepository.findByCapacityRange(minCapacity, maxCapacity);
    }
}