package gn.kofi.produits.Service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import gn.kofi.produits.DAO.CategoryRepository;
import gn.kofi.produits.DAO.ProductRepository;
import gn.kofi.produits.models.Category;
import gn.kofi.produits.models.Product;

import java.util.List;

/**
 * Service pour gérer les produits (CRUD)
 */
@Service
@RequiredArgsConstructor
public class ProductService {
    
    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    
    /**
     * Récupère tous les produits
     */
    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }
    
    /**
     * Récupère un produit par son ID
     */
    public Product getProductById(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Produit non trouvé avec l'ID : " + id));
    }
    
    /**
     * Récupère tous les produits d'une catégorie spécifique
     */
    public List<Product> getProductsByCategory(Long categoryId) {
        // Vérifier que la catégorie existe
        if (!categoryRepository.existsById(categoryId)) {
            throw new RuntimeException("Catégorie non trouvée avec l'ID : " + categoryId);
        }
        return productRepository.findByCategoryId(categoryId);
    }
    
    /**
     * Recherche des produits par nom (recherche partielle)
     */
    public List<Product> searchProducts(String name) {
        return productRepository.findByNameContainingIgnoreCase(name);
    }
    
    /**
     * Crée un nouveau produit
     */
    public Product createProduct(Product product) {
        // Vérifier que la catégorie existe
        if (product.getCategory() == null || product.getCategory().getId() == null) {
            throw new RuntimeException("La catégorie est obligatoire");
        }
        
        Category category = categoryRepository.findById(product.getCategory().getId())
                .orElseThrow(() -> new RuntimeException("Catégorie non trouvée"));
        
        product.setCategory(category);
        return productRepository.save(product);
    }
    
    /**
     * Met à jour un produit existant
     */
    public Product updateProduct(Long id, Product productDetails) {
        // Vérifier que le produit existe
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Produit non trouvé avec l'ID : " + id));
        
        // Mettre à jour les champs
        product.setName(productDetails.getName());
        product.setDescription(productDetails.getDescription());
        product.setPrice(productDetails.getPrice());
        product.setQuantity(productDetails.getQuantity());
        
        // Mettre à jour la catégorie si fournie
        if (productDetails.getCategory() != null && productDetails.getCategory().getId() != null) {
            Category category = categoryRepository.findById(productDetails.getCategory().getId())
                    .orElseThrow(() -> new RuntimeException("Catégorie non trouvée"));
            product.setCategory(category);
        }
        
        return productRepository.save(product);
    }
    
    /**
     * Supprime un produit
     */
    public void deleteProduct(Long id) {
        if (!productRepository.existsById(id)) {
            throw new RuntimeException("Produit non trouvé avec l'ID : " + id);
        }
        productRepository.deleteById(id);
    }
}

