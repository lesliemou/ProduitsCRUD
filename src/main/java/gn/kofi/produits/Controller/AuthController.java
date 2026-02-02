package gn.kofi.produits.Controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import gn.kofi.produits.DTO.Authresponse;
import gn.kofi.produits.DTO.Loginrequest;
import gn.kofi.produits.DTO.RegisterRequest;
import gn.kofi.produits.Service.AuthService;

/**
 * Controller pour l'authentification
 * Endpoints publics (pas besoin de token JWT)
 */
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:5173"})
public class AuthController {
    
    private final AuthService authService;
    
    /**
     * Endpoint d'inscription
     * POST /api/auth/register
     * 
     * Body (JSON) :
     * {
     *   "username": "jean",
     *   "email": "jean@mail.com",
     *   "password": "password123",
     *   "role": "USER"
     * }
     * 
     * Response : AuthResponse avec le token JWT
     */
    @PostMapping("/register")
    public ResponseEntity<?> register(@Valid @RequestBody RegisterRequest request) {
        try {
            Authresponse response = authService.register(request);
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
    
    /**
     * Endpoint de connexion
     * POST /api/auth/login
     * 
     * Body (JSON) :
     * {
     *   "username": "jean",
     *   "password": "password123"
     * }
     * 
     * Response : AuthResponse avec le token JWT
     */
    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody Loginrequest request) {
        try {
            Authresponse response = authService.login(request);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body("Identifiants incorrects");
        }
    }
}