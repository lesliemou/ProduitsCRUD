package gn.kofi.produits.Security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * Filtre JWT qui intercepte TOUTES les requêtes HTTP
 * Son rôle :
 * 1. Récupérer le token JWT dans le header "Authorization"
 * 2. Valider le token
 * 3. Authentifier l'utilisateur si le token est valide
 */
@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {
    
	
    private final JwtUtil jwtUtil;
	
    private final  UserDetailsService userDetailsService;
    
    /**
     * Cette méthode s'exécute pour CHAQUE requête HTTP
     */
    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {
        
        // 1. Récupérer le header "Authorization"
        final String authHeader = request.getHeader("Authorization");
        final String jwt;
        final String username;
        
        // 2. Vérifier si le header existe et commence par "Bearer "
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            // Pas de token → on laisse passer (Spring Security bloquera si nécessaire)
            filterChain.doFilter(request, response);
            return;
        }
        
        // 3. Extraire le token (enlever "Bearer " du début)
        jwt = authHeader.substring(7);
        
        // 4. Extraire le username du token
        username = jwtUtil.extractUsername(jwt);
        
        // 5. Si on a un username et que l'utilisateur n'est pas déjà authentifié
        if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {
            
            // 6. Charger les détails de l'utilisateur depuis la BD
            UserDetails userDetails = this.userDetailsService.loadUserByUsername(username);
            
            // 7. Valider le token
            if (jwtUtil.validateToken(jwt, userDetails)) {
                
                // 8. Créer un objet d'authentification
                UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
                        userDetails,
                        null,
                        userDetails.getAuthorities()  // Les rôles (ROLE_USER, ROLE_ADMIN)
                );
                
                authToken.setDetails(
                        new WebAuthenticationDetailsSource().buildDetails(request)
                );
                
                // 9. Mettre l'utilisateur authentifié dans le contexte de sécurité
                SecurityContextHolder.getContext().setAuthentication(authToken);
            }
        }
        
        // 10. Continuer la chaîne de filtres
        filterChain.doFilter(request, response);
    }
}
