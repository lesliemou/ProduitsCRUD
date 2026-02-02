package gn.kofi.produits.models;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import io.micrometer.common.lang.Nullable;

import java.util.Collection;
import java.util.List;

@Entity
@Table(name = "users")
@Data  // Lombok : génère automatiquement getters, setters, toString, equals, hashCode
@NoArgsConstructor  // Lombok : génère un constructeur sans arguments
@AllArgsConstructor
public class User implements UserDetails{
	
	
	 @Id
	    @GeneratedValue(strategy = GenerationType.IDENTITY)
	    private Long id;
	    
	    @Column(nullable = false, unique = true)
	    private String username;
	    
	    @Column(nullable = false, unique = true)
	    private String email;
	    
	    @Column(nullable = false)
	    private String password;
	    
	    @Enumerated(EnumType.STRING)  // Stocke le rôle comme texte dans la BD
	    @Column(nullable = false)
	    private Role role;
	    
	    @Column(nullable = false)
	    private Boolean enabled = true;  // Par défaut : activé
	    

	@Override
	public Collection<? extends GrantedAuthority> getAuthorities() {
		return List.of(new SimpleGrantedAuthority("ROLE_" + role.name()));
	}

	 @Override
	    public String getPassword() {
	        return password;
	    }

	    @Override
	    public String getUsername() {
	        return username;
	    }
	
	 @Override
	    public boolean isAccountNonExpired() {
	        return true;  // Le compte n'expire jamais
	    }
	    
	    @Override
	    public boolean isAccountNonLocked() {
	        return true;  // Le compte n'est jamais verrouillé
	    }
	    
	    @Override
	    public boolean isCredentialsNonExpired() {
	        return true;  // Les identifiants n'expirent jamais
	    }
	    
	    @Override
	    public boolean isEnabled() {
	        return true;  // Le compte est toujours activé
	    }

}
