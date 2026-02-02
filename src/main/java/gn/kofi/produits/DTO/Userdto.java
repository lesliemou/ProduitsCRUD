package gn.kofi.produits.DTO;


import gn.kofi.produits.models.Role;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO pour afficher les informations d'un utilisateur
 * Utilisé par l'admin pour lister/afficher les utilisateurs
 * Ne contient PAS le mot de passe
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Userdto {
    
    private Long id;
    
    private String username;
    
    private String email;
    
    private Role role;
    
    private Boolean enabled;
    
    // Pas de mot de passe ici non plus !
}
