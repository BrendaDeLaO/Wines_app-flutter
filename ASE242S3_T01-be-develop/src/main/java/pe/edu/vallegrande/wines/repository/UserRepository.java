package pe.edu.vallegrande.wines.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.vallegrande.wines.model.User;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Integer> {
    // Buscar por email (solo activos)
    Optional<User> findByEmailAndActiveTrue(String email);
    
    // Verificar si existe un email (solo activos)
    boolean existsByEmailAndActiveTrue(String email);
    
    // Buscar por ID (incluye inactivos)
    @Override
    Optional<User> findById(Integer id);
    
    // Listar solo activos
    List<User> findAllByActiveTrue();
    
    // Listar solo inactivos
    List<User> findAllByActiveFalse();
    
    // Eliminación lógica
    @Transactional
    @Modifying
    @Query("UPDATE User u SET u.active = false, u.deletedAt = CURRENT_TIMESTAMP WHERE u.id = :id")
    void deactivate(Integer id);
    
    // Restaurar
    @Transactional
    @Modifying
    @Query("UPDATE User u SET u.active = true, u.deletedAt = null WHERE u.id = :id")
    void activate(Integer id);
}