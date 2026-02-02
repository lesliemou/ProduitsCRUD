   package gn.kofi.produits.DAO;

   import org.springframework.data.jpa.repository.JpaRepository;
   import org.springframework.stereotype.Repository;

import gn.kofi.produits.models.Product;

import java.util.List;

   /**
    * Repository pour l'entité Product
    */
   @Repository
   public interface ProductRepository extends JpaRepository<Product, Long> {
       
       /**
        * Trouve tous les produits d'une catégorie spécifique
        * Spring génère : SELECT * FROM products WHERE category_id = ?
        */
       List<Product> findByCategoryId(Long categoryId);
       
       /**
        * Trouve les produits dont le nom contient une certaine chaîne (recherche)
        * Spring génère : SELECT * FROM products WHERE name LIKE %?%
        */
       List<Product> findByNameContainingIgnoreCase(String name);
   }
