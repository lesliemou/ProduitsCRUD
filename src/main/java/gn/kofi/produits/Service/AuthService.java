package gn.kofi.produits.Service;

import lombok.RequiredArgsConstructor;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import gn.kofi.produits.DAO.UserRepository;
import gn.kofi.produits.DTO.Authresponse;
import gn.kofi.produits.DTO.Loginrequest;
import gn.kofi.produits.DTO.RegisterRequest;
import gn.kofi.produits.Security.JwtUtil;
import gn.kofi.produits.models.User;

/**
 * Service pour gérer l'authentification (inscription et connexion)
 */
@Service
@RequiredArgsConstructor
public class AuthService {
    
	@Autowired
    private UserRepository userRepository;
	
    private final PasswordEncoder passwordEncoder;
	
    private final JwtUtil jwtUtil;
	
    private final  AuthenticationManager authenticationManager;
   
    /**
     * Inscription d'un nouvel utilisateur
     * 
     * @param request Les données d'inscription (username, email, password, role)
     * @return La réponse avec le token JWT et les infos de l'utilisateur
     * @throws RuntimeException Si le username ou l'email existe déjà
     */
    public Authresponse register(RegisterRequest request) {
        // 1. Vérifier si le username existe déjà
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new RuntimeException("Le nom d'utilisateur existe déjà");
        }
        
        // 2. Vérifier si l'email existe déjà
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("L'email existe déjà");
        }
        
        // 3. Créer le nouvel utilisateur
        User user = new User();
        user.setUsername(request.getUsername());
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));  // Hash le mot de passe !
        user.setRole(request.getRole());
        user.setEnabled(true);
        // 4. Sauvegarder l'utilisateur dans la BD
        User savedUser = userRepository.save(user);
        
        // 5. Générer le token JWT
        String token = jwtUtil.generateToken(savedUser);
        
        // 6. Créer et retourner la réponse (SANS le mot de passe)
        return new Authresponse(
                token,
                savedUser.getId(),
                savedUser.getUsername(),
                savedUser.getEmail(),
                savedUser.getRole()
        );
    }
    
    /**
     * Connexion d'un utilisateur existant
     * 
     * @param request Les données de connexion (username, password)
     * @return La réponse avec le token JWT et les infos de l'utilisateur
     * @throws RuntimeException Si les identifiants sont incorrects
     */
    public Authresponse login(Loginrequest request) {
        // 1. Authentifier l'utilisateur (vérifie username + password)
        // Si les identifiants sont incorrects, Spring Security lance une exception
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getUsername(),
                        request.getPassword()
                )
        );
        
        // 2. Si on arrive ici, c'est que l'authentification a réussi
        // Récupérer l'utilisateur depuis la BD
        User user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));
        
        // 3. Générer le token JWT
        String token = jwtUtil.generateToken(user);
        
        // 4. Créer et retourner la réponse (SANS le mot de passe)
        return new Authresponse(
                token,
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.getRole()
        );
    }
}

