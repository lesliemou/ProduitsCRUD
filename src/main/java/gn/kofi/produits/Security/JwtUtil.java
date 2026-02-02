package gn.kofi.produits.Security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import java.security.Key;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

/**
 * Classe utilitaire pour gérer les tokens JWT
 * Permet de :
 * - Générer un token
 * - Valider un token
 * - Extraire des informations du token (username, date expiration, etc.)
 */
@Component
public class JwtUtil {
    
    // Récupère la clé secrète depuis application.properties
    @Value("${jwt.secret}")
    private String secret;
    
    // Récupère la durée de validité depuis application.properties
    @Value("${jwt.expiration}")
    private Long expiration;
    
    /**
     * Génère un token JWT pour un utilisateur
     * @param userDetails Les informations de l'utilisateur
     * @return Le token JWT généré
     */
    public String generateToken(UserDetails userDetails) {
        Map<String, Object> claims = new HashMap<>();
        // On peut ajouter des infos supplémentaires dans le token
        claims.put("role", userDetails.getAuthorities().iterator().next().getAuthority());
        
        return createToken(claims, userDetails.getUsername());
    }
    
    /**
     * Crée le token JWT avec les claims et le username
     */
    private String createToken(Map<String, Object> claims, String subject) {
        return Jwts.builder()
                .setClaims(claims)                              // Ajoute les données (role, etc.)
                .setSubject(subject)                            // Ajoute le username
                .setIssuedAt(new Date(System.currentTimeMillis()))  // Date de création
                .setExpiration(new Date(System.currentTimeMillis() + expiration))  // Date d'expiration
                .signWith(getSignKey(), SignatureAlgorithm.HS256)  // Signe avec la clé secrète
                .compact();
    }
    
    /**
     * Récupère la clé de signature depuis le secret
     */
    private Key getSignKey() {
        byte[] keyBytes = Decoders.BASE64.decode(secret);
        return Keys.hmacShaKeyFor(keyBytes);
    }
    
    /**
     * Extrait le username du token
     */
    public String extractUsername(String token) {
        return extractClaim(token, Claims::getSubject);
    }
    
    /**
     * Extrait la date d'expiration du token
     */
    public Date extractExpiration(String token) {
        return extractClaim(token, Claims::getExpiration);
    }
    
    /**
     * Extrait une information spécifique du token
     */
    public <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
        final Claims claims = extractAllClaims(token);
        return claimsResolver.apply(claims);
    }
    
    /**
     * Extrait toutes les informations du token
     */
    private Claims extractAllClaims(String token) {
        return Jwts.parser()
                .setSigningKey(getSignKey())
                .build()
                .parseClaimsJws(token)
                .getBody();
    }
    
    /**
     * Vérifie si le token est expiré
     */
    private Boolean isTokenExpired(String token) {
        return extractExpiration(token).before(new Date());
    }
    
    /**
     * Valide le token
     * Vérifie que le username correspond et que le token n'est pas expiré
     */
    public Boolean validateToken(String token, UserDetails userDetails) {
        final String username = extractUsername(token);
        return (username.equals(userDetails.getUsername()) && !isTokenExpired(token));
    }
}
