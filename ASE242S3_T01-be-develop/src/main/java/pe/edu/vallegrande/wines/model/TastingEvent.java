package pe.edu.vallegrande.wines.model;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

@Entity
@Table(name = "tasting_event")
@Data  // NUEVO: Lombok genera getters, setters, toString, equals, hashCode automáticamente
@NoArgsConstructor  // NUEVO: Constructor vacío para JPA
@AllArgsConstructor  // NUEVO: Constructor completo (opcional, para tests)
public class TastingEvent {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "event_name", nullable = false)
    private String eventName;

    @Column(name = "event_description", nullable = false)
    private String eventDescription;

    @Column(name = "event_date", nullable = false)
    private LocalDate eventDate;

    @Column(name = "max_capacity", nullable = false)
    private Integer maxCapacity;

    @Column(name = "price_per_person", nullable = false)
    private Double pricePerPerson;

    @Column(name = "state", nullable = false)
    private String state = "Activo";  // CAMBIO: Default explícito en campo (JPA lo usa)

    // Audits (ya tenías, pero confirmado para 4 campos CRUD)
    @CreationTimestamp
    @Column(name = "created_at", updatable = false, nullable = false)
    private LocalDateTime createdAt;  // Auto para Create

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;  // Auto para Update

    @Column(name = "deleted_at", nullable = true)  // CAMBIO: Nullable explícito
    private LocalDateTime deletedAt;  // Set para Delete lógico

    @Column(name = "restored_at", nullable = true)  // CAMBIO: Nullable explícito
    private LocalDateTime restoredAt;  // Set para Restore

    // Nota: Getters/setters eliminados manuales - Lombok los genera
}