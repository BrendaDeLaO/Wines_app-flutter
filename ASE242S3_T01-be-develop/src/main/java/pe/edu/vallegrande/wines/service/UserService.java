package pe.edu.vallegrande.wines.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import pe.edu.vallegrande.wines.model.User;
import pe.edu.vallegrande.wines.repository.UserRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    // Obtener todos los usuarios activos
    public List<User> findAllActive() {
        return userRepository.findAllByActiveTrue();
    }
    
    // Obtener todos los usuarios inactivos
    public List<User> findAllInactive() {
        return userRepository.findAllByActiveFalse();
    }

    // Buscar por ID (incluye inactivos)
    public Optional<User> findById(Integer id) {
        return userRepository.findById(id);
    }
    
    // Buscar por ID solo activos
    public Optional<User> findActiveById(Integer id) {
        return userRepository.findById(id)
                .filter(User::getActive);
    }

    // Guardar nuevo usuario
    public User create(User user) {
        if (userRepository.existsByEmailAndActiveTrue(user.getEmail())) {
            throw new RuntimeException("El correo electrónico ya está en uso");
        }
        user.setActive(true);
        user.setCreatedAt(LocalDateTime.now());
        return userRepository.save(user);
    }

    // Actualizar usuario existente
    public User update(User user) {
        return userRepository.findById(user.getId())
                .map(existingUser -> {
                    // Verificar si el email ya está en uso por otro usuario activo
                    if (!existingUser.getEmail().equals(user.getEmail()) && 
                        userRepository.existsByEmailAndActiveTrue(user.getEmail())) {
                        throw new RuntimeException("El correo electrónico ya está en uso");
                    }
                    
                    // Actualizar solo los campos permitidos
                    existingUser.setEmail(user.getEmail());
                    existingUser.setPassword(user.getPassword());
                    existingUser.setRole(user.getRole());
                    
                    return userRepository.save(existingUser);
                })
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
    }

    // Eliminación lógica
    public void delete(Integer id) {
        userRepository.deactivate(id);
    }
    
    // Restaurar usuario
    public void restore(Integer id) {
        userRepository.activate(id);
    }
    
    // Eliminación física (solo para administradores)
    public void deletePermanently(Integer id) {
        userRepository.deleteById(id);
    }

    // Verificar si un email existe (solo activos)
    public boolean existsByEmail(String email) {
        return userRepository.existsByEmailAndActiveTrue(email);
    }

    // Buscar por email (solo activos)
    public Optional<User> findByEmail(String email) {
        return userRepository.findByEmailAndActiveTrue(email);
    }
}