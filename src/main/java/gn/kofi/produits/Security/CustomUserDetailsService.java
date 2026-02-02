package gn.kofi.produits.Security;

import lombok.RequiredArgsConstructor;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import gn.kofi.produits.DAO.UserRepository;

/**
 * Service personnalisé pour charger les utilisateurs
 * Utilisé par Spring Security pour récupérer un utilisateur depuis la BD
 */
@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {
    
	
    private final UserRepository userRepository;
    
    /**
     * Charge un utilisateur par son username
     * Cette méthode est appelée automatiquement par Spring Security
     * lors de l'authentification ou de la validation du token
     */
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException(
                        "Utilisateur non trouvé avec le username : " + username
                ));
    }
}

