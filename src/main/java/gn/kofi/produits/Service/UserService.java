package gn.kofi.produits.Service;

import lombok.RequiredArgsConstructor;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import gn.kofi.produits.DAO.UserRepository;
import gn.kofi.produits.DTO.Userdto;
import gn.kofi.produits.models.User;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Service pour gérer les utilisateurs (CRUD)
 * Utilisé par l'admin pour gérer les utilisateurs
 */
@Service
@RequiredArgsConstructor
public class UserService {
    
	@Autowired
    private UserRepository userRepository;
    
    /**
     * Récupère tous les utilisateurs
     * Convertit les entités User en UserDTO (sans password)
     */
    public List<Userdto> getAllUsers() {
        return userRepository.findAll()
                .stream()
                .map(this::convertToDTO)  // Convertit chaque User en UserDTO
                .collect(Collectors.toList());
    }
    
    /**
     * Récupère un utilisateur par son ID
     */
    public Userdto getUserById(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé avec l'ID : " + id));
        return convertToDTO(user);
    }
    
    /**
     * Supprime un utilisateur par son ID
     */
    public void deleteUser(Long id) {
        if (!userRepository.existsById(id)) {
            throw new RuntimeException("Utilisateur non trouvé avec l'ID : " + id);
        }
        userRepository.deleteById(id);
    }
    /**
     * Active un utilisateur
     */
    public Userdto enableUser(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé avec l'ID : " + id));
        user.setEnabled(true);
        User updatedUser = userRepository.save(user);
        return convertToDTO(updatedUser);
    }
    
    /**
     * Désactive un utilisateur
     */
    public Userdto disableUser(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé avec l'ID : " + id));
        user.setEnabled(false);
        User updatedUser = userRepository.save(user);
        return convertToDTO(updatedUser);
    }
    /**
     * Convertit une entité User en UserDTO (sans le mot de passe)
     * IMPORTANT : On ne renvoie JAMAIS le password au frontend
     */
    private Userdto convertToDTO(User user) {
        return new Userdto(
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.getRole(),
                user.getEnabled()
        );
    }
}