package gn.kofi.produits.DAO;


import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import gn.kofi.produits.models.Category;

import java.util.Optional;

/**
 * Repository pour l'entité Category
 */
@Repository
public interface CategoryRepository extends JpaRepository<Category, Long> {
    
    /**
     * Trouve une catégorie par son nom
     * Spring génère : SELECT * FROM categories WHERE name = ?
     */
    Optional<Category> findByName(String name);
    
    /**
     * Vérifie si une catégorie existe avec ce nom
     * Utile pour éviter les doublons
     */
    boolean existsByName(String name);
}

