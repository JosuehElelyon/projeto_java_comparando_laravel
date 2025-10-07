package com.portfolio.crud.repository;

import com.portfolio.crud.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

/**
 * Repository para User - Similar ao Eloquent do Laravel
 * 
 * Comparação Laravel vs Spring Boot:
 * 
 * Laravel: User::where('email', $email)->first()
 * Spring Boot: userRepository.findByEmail(email)
 * 
 * Laravel: User::find($id)
 * Spring Boot: userRepository.findById(id)
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    
    // Equivalente ao: User::where('email', $email)->first()
    Optional<User> findByEmail(String email);
    
    // Equivalente ao: User::where('email', $email)->exists()
    boolean existsByEmail(String email);
    
    // Equivalente ao: User::where('role', $role)->get()
    java.util.List<User> findByRole(User.Role role);
}