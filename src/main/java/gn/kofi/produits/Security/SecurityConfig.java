package gn.kofi.produits.Security;

import lombok.RequiredArgsConstructor;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Arrays;

/**
 * Configuration de la sécurité Spring Security
 * Cette classe définit :
 * - Les endpoints publics (accessibles sans authentification)
 * - Les endpoints protégés (nécessitent un token JWT)
 * - Les autorisations par rôle (USER, ADMIN)
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity  // Active les annotations @PreAuthorize
@RequiredArgsConstructor
public class SecurityConfig {
	
	@Autowired
	private JwtAuthenticationFilter jwtAuthFilter;
	@Autowired
    private  UserDetailsService userDetailsService;
    /**
     * Configuration principale de la sécurité
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                // Désactive CSRF (pas nécessaire avec JWT)
                .csrf(csrf -> csrf.disable())
                
                // Configure CORS (pour permettre les requêtes depuis React)
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                
                // Configure les autorisations
                .authorizeHttpRequests(auth -> auth
                        // Endpoints publics (pas besoin d'authentification)
                        .requestMatchers("/api/auth/**").permitAll()
                        
                        // Endpoints pour les produits (accessible par USER et ADMIN)
                        .requestMatchers("/api/products/**").hasAnyRole("USER", "ADMIN")
                        
                        // Endpoints pour les catégories (accessible par USER et ADMIN)
                        .requestMatchers("/api/categories/**").hasAnyRole("USER", "ADMIN")
                        
                        // Endpoints pour gérer les utilisateurs (seulement ADMIN)
                        .requestMatchers("/api/users/**").hasRole("ADMIN")
                        
                        // Toutes les autres requêtes nécessitent une authentification
                        .anyRequest().authenticated()
                )
                
                // Pas de session (stateless avec JWT)
                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                )
                
                // Ajoute le filtre JWT avant le filtre d'authentification standard
                .authenticationProvider(authenticationProvider())
                .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);
        
        return http.build();
    }
    
    /**
     * Configuration CORS pour permettre les requêtes depuis le frontend React
     */
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOrigins(Arrays.asList("http://localhost:3000", "http://localhost:5173"));
        configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        configuration.setAllowedHeaders(Arrays.asList("*"));
        configuration.setAllowCredentials(true);
        
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }
    
    /**
     * Bean pour encoder les mots de passe avec BCrypt
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
    
    /**
     * Provider d'authentification
     */
    @Bean
    public AuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider();
        authProvider.setUserDetailsService(userDetailsService);
        authProvider.setPasswordEncoder(passwordEncoder());
        return authProvider;
    }
    
    /**
     * Authentication Manager pour gérer l'authentification
     */
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }
}
