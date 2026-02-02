package gn.kofi.produits.DAO;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import gn.kofi.produits.models.User;

import java.util.Optional;

/**
 * Repository pour l'entité User
 * JpaRepository fournit automatiquement les méthodes CRUD de base :
 * - save(user) : créer ou modifier
 * - findById(id) : trouver par ID
 * - findAll() : trouver tous
 * - deleteById(id) : supprimer par ID
 * - count() : compter
 * etc.
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    
    /**
     * Trouve un utilisateur par son nom d'utilisateur
     * Spring génère automatiquement la requête SQL :
     * SELECT * FROM users WHERE username = ?
     */
    Optional<User> findByUsername(String username);
    
    /**
     * Vérifie si un utilisateur existe avec ce nom d'utilisateur
     * Spring génère : SELECT COUNT(*) > 0 FROM users WHERE username = ?
     */
    boolean existsByUsername(String username);
    
    /**
     * Vérifie si un utilisateur existe avec cet email
     * Spring génère : SELECT COUNT(*) > 0 FROM users WHERE email = ?
     */
    boolean existsByEmail(String email);
}