package gn.kofi.produits.DTO;

import gn.kofi.produits.models.Role;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO pour la réponse d'authentification
 * Ce DTO est renvoyé au frontend après une connexion ou inscription réussie
 * Il contient le token JWT et les informations de l'utilisateur (SANS le mot de passe)
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Authresponse {
    
    private String token;  // Le token JWT pour les prochaines requêtes
    
    private Long id;
    
    private String username;
    
    private String email;
    
    private Role role;
    
    // ⚠️ IMPORTANT : Pas de champ password ici !
    // On ne renvoie JAMAIS le mot de passe (même hashé) au frontend
}