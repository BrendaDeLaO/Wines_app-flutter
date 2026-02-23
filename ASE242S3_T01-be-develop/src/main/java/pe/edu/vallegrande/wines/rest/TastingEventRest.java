package pe.edu.vallegrande.wines.rest;

import io.swagger.v3.oas.annotations.Operation;  // Solo este para Swagger docs
import pe.edu.vallegrande.wines.model.CompleteTastingEventRequest;
import pe.edu.vallegrande.wines.model.TastingEvent;
import pe.edu.vallegrande.wines.model.Location;
import pe.edu.vallegrande.wines.service.TastingEventService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/tastingevents")
@CrossOrigin(origins = "*")
public class TastingEventRest {

    private final TastingEventService tastingEventService;

    public TastingEventRest(TastingEventService tastingEventService) {
        this.tastingEventService = tastingEventService;
    }

    @GetMapping
    @Operation(summary = "Obtener todos los eventos (incluye inactivos)")
    public List<TastingEvent> getAllTastingEvents() {
        return tastingEventService.findAll();  // Muestra todos
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener evento por ID")
    public ResponseEntity<TastingEvent> getTastingEventById(@PathVariable Integer id) {
        Optional<TastingEvent> eventOpt = tastingEventService.findById(id);
        return eventOpt.map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping
    @Operation(summary = "Crear nuevo evento")
    public TastingEvent createTastingEvent(@RequestBody TastingEvent tastingEvent) {
        return tastingEventService.save(tastingEvent);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar evento (sin cambiar estado)")
    public ResponseEntity<TastingEvent> updateTastingEvent(@PathVariable Integer id, @RequestBody TastingEvent tastingEvent) {
        return tastingEventService.findById(id)
                .map(existingEvent -> {
                    tastingEvent.setId(id);
                    tastingEvent.setState(existingEvent.getState());  // Preserva estado
                    return ResponseEntity.ok(tastingEventService.save(tastingEvent));
                })
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PatchMapping("/{id}/deactivate")
    @Operation(summary = "Desactivar evento")
    public ResponseEntity<TastingEvent> deactivateTastingEvent(@PathVariable Integer id) {
        try {
            TastingEvent deactivated = tastingEventService.deactivateEvent(id);
            return ResponseEntity.ok(deactivated);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @PatchMapping("/{id}/activate")
    @Operation(summary = "Restaurar evento")
    public ResponseEntity<TastingEvent> activateTastingEvent(@PathVariable Integer id) {
        try {
            TastingEvent activated = tastingEventService.activateEvent(id);
            return ResponseEntity.ok(activated);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/state/{state}")
    @Operation(summary = "Eventos por estado")
    public List<TastingEvent> getTastingEventsByState(@PathVariable String state) {
        return tastingEventService.findByState(state);
    }

    @PostMapping("/complete")
    @Operation(summary = "Crear evento completo")
    public ResponseEntity<TastingEvent> createCompleteTastingEvent(@RequestBody CompleteTastingEventRequest request) {
        try {
            TastingEvent event = request.getEvent();
            Location location = new Location();
            CompleteTastingEventRequest.LocationRequest locReq = request.getLocation();
            location.setAddress(locReq.getAddress());
            location.setUbigeo(locReq.getUbigeo());
            location.setLatitude(locReq.getLatitude());
            location.setLongitude(locReq.getLongitude());
            location.setAdditionalDetails(locReq.getAdditionalDetails());
            location.setStatus(true);

            TastingEvent savedEvent = tastingEventService.createCompleteEvent(event, location);
            System.out.println("Transaccional éxito: Event ID = " + savedEvent.getId());
            return ResponseEntity.ok(savedEvent);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping("/search/name/{name}")
    @Operation(summary = "Buscar por nombre")
    public List<TastingEvent> searchEventsByName(@PathVariable String name) {
        return tastingEventService.searchByName(name);
    }

    @GetMapping("/search/date")
    @Operation(summary = "Buscar por rango fechas")
    public List<TastingEvent> searchEventsByDateRange(
            @RequestParam LocalDate startDate,
            @RequestParam LocalDate endDate) {
        return tastingEventService.searchByDateRange(startDate, endDate);
    }

    @GetMapping("/search/price")
    @Operation(summary = "Buscar por rango precios")
    public List<TastingEvent> searchEventsByPriceRange(
            @RequestParam Double minPrice,
            @RequestParam Double maxPrice) {
        return tastingEventService.searchByPriceRange(minPrice, maxPrice);
    }

    // NUEVO: Combinado nombre + estado
    @GetMapping("/search/name-state/{name}")
    @Operation(summary = "Buscar por nombre y estado")
    public List<TastingEvent> searchByNameAndState(@PathVariable String name, @RequestParam String state) {
        return tastingEventService.searchByNameAndState(name, state);
    }

    // NUEVO: Avanzada múltiple
    @GetMapping("/search/advanced")
    @Operation(summary = "Búsqueda avanzada múltiple")
    public List<TastingEvent> searchAdvanced(
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate,
            @RequestParam(required = false) Double minPrice,
            @RequestParam(required = false) Double maxPrice,
            @RequestParam(required = false) Integer minCapacity,
            @RequestParam(required = false) Integer maxCapacity
    ) {
        return tastingEventService.searchAdvanced(startDate, endDate, minPrice, maxPrice, minCapacity, maxCapacity);
    }

    // NUEVO: Por capacidad
    @GetMapping("/search/capacity")
    @Operation(summary = "Buscar por rango capacidad")
    public List<TastingEvent> searchByCapacityRange(
            @RequestParam Integer minCapacity,
            @RequestParam Integer maxCapacity
    ) {
        return tastingEventService.searchByCapacityRange(minCapacity, maxCapacity);
    }
}