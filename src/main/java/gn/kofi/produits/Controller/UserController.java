package gn.kofi.produits.Controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import gn.kofi.produits.DTO.Userdto;
import gn.kofi.produits.Service.UserService;

import java.util.List;

/**
 * Controller pour gérer les utilisateurs
 * Accessible uniquement par les ADMIN
 */
@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:5173"})
public class UserController {
    
    private final UserService userService;
    
    /**
     * Récupère tous les utilisateurs
     * GET /api/users
     * 
     * Nécessite : Token JWT avec rôle ADMIN
     * Response : Liste de UserDTO (sans passwords)
     */
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")  // Seulement les ADMIN
    public ResponseEntity<List<Userdto>> getAllUsers() {
        return ResponseEntity.ok(userService.getAllUsers());
    }
    
    /**
     * Récupère un utilisateur par son ID
     * GET /api/users/{id}
     * 
     * Nécessite : Token JWT avec rôle ADMIN
     */
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> getUserById(@PathVariable Long id) {
        try {
            Userdto user = userService.getUserById(id);
            return ResponseEntity.ok(user);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
    
    /**
     * Supprime un utilisateur
     * DELETE /api/users/{id}
     * 
     * Nécessite : Token JWT avec rôle ADMIN
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> deleteUser(@PathVariable Long id) {
        try {
            userService.deleteUser(id);
            return ResponseEntity.ok("Utilisateur supprimé avec succès");
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
    
    /**
     * Active un utilisateur
     * PUT /api/users/{id}/enable
     * 
     * Nécessite : Token JWT avec rôle ADMIN
     */
    @PutMapping("/{id}/enable")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> enableUser(@PathVariable Long id) {
        try {
            Userdto user = userService.enableUser(id);
            return ResponseEntity.ok(user);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
    
    /**
     * Désactive un utilisateur
     * PUT /api/users/{id}/disable
     * 
     * Nécessite : Token JWT avec rôle ADMIN
     */
    @PutMapping("/{id}/disable")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> disableUser(@PathVariable Long id) {
        try {
            Userdto user = userService.disableUser(id);
            return ResponseEntity.ok(user);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
    
}
