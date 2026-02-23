package pe.edu.vallegrande.wines.model;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "[user]")
public class User {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    
    @Column(name = "full_name", nullable = false, length = 100)
    private String fullName;
    
    @Column(unique = true, nullable = false, length = 120)
    private String email;
    
    @Column(nullable = false, length = 255)
    private String password;
    
    @Column(length = 50)
    private String role = "user";
    
    @Column(name = "created_at", updatable = false, columnDefinition = "DATETIME2 DEFAULT CURRENT_TIMESTAMP")
    private LocalDateTime createdAt = LocalDateTime.now();
    
    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;
    
    @Column(name = "is_active", columnDefinition = "BIT DEFAULT 1")
    private Boolean active = true;

    // Método para eliminar lógicamente
    public void deactivate() {
        this.active = false;
        this.deletedAt = LocalDateTime.now();
    }

    // Método para restaurar
    public void activate() {
        this.active = true;
        this.deletedAt = null;
    }
}
