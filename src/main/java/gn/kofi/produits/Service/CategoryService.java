package gn.kofi.produits.Service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import gn.kofi.produits.DAO.CategoryRepository;
import gn.kofi.produits.models.Category;

import java.util.List;

/**
 * Service pour gérer les catégories (CRUD)
 */
@Service
@RequiredArgsConstructor
public class CategoryService {
    
    private final CategoryRepository categoryRepository;
    
    /**
     * Récupère toutes les catégories
     */
    public List<Category> getAllCategories() {
        return categoryRepository.findAll();
    }
    
    /**
     * Récupère une catégorie par son ID
     */
    public Category getCategoryById(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Catégorie non trouvée avec l'ID : " + id));
    }
    
    /**
     * Crée une nouvelle catégorie
     */
    public Category createCategory(Category category) {
        // Vérifier si le nom existe déjà
        if (categoryRepository.existsByName(category.getName())) {
            throw new RuntimeException("Une catégorie avec ce nom existe déjà");
        }
        return categoryRepository.save(category);
    }
    
    /**
     * Met à jour une catégorie existante
     */
    public Category updateCategory(Long id, Category categoryDetails) {
        // Vérifier que la catégorie existe
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Catégorie non trouvée avec l'ID : " + id));
        
        // Vérifier si le nouveau nom existe déjà (sauf si c'est le même)
        if (!category.getName().equals(categoryDetails.getName()) 
                && categoryRepository.existsByName(categoryDetails.getName())) {
            throw new RuntimeException("Une catégorie avec ce nom existe déjà");
        }
        
        // Mettre à jour les champs
        category.setName(categoryDetails.getName());
        category.setDescription(categoryDetails.getDescription());
        
        return categoryRepository.save(category);
    }
    
    /**
     * Supprime une catégorie
     * ATTENTION : Avec cascade = CascadeType.ALL, supprimer une catégorie
     * supprimera aussi tous ses produits !
     */
    public void deleteCategory(Long id) {
        if (!categoryRepository.existsById(id)) {
            throw new RuntimeException("Catégorie non trouvée avec l'ID : " + id);
        }
        categoryRepository.deleteById(id);
    }
}
