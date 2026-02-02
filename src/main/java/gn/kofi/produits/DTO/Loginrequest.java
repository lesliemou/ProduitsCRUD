package gn.kofi.produits.DTO;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO pour la requête de connexion (Login)
 * Ce DTO reçoit les données du frontend lors de la connexion
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Loginrequest {
    
    @NotBlank(message = "Le nom d'utilisateur est obligatoire")
    private String username;
    
    @NotBlank(message = "Le mot de passe est obligatoire")
    private String password;
}