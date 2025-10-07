package com.portfolio.crud.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.portfolio.crud.model.User;
import com.portfolio.crud.repository.UserRepository;

/**
 * Service do User - Similar aos Services do Laravel + UserDetailsService
 * 
 * Esta classe implementa UserDetailsService que é necessária para o Spring Security
 * É equivalente ao processo de autenticação do Laravel Auth
 */
@Service
public class UserService implements UserDetailsService {
    
    @Autowired
    private UserRepository userRepository;
    
    /**
     * Método obrigatório do UserDetailsService
     * Equivale ao processo interno do Auth::attempt() do Laravel
     */
    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        System.out.println("🔍 UserService.loadUserByUsername() chamado para: " + email);
        
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> {
                    System.out.println("❌ Usuário não encontrado: " + email);
                    return new UsernameNotFoundException("Usuário não encontrado: " + email);
                });
        
        System.out.println("✅ Usuário encontrado: " + user.getEmail() + " - Role: " + user.getRole());
        return user;
    }
    
    /**
     * Buscar usuário por email
     * Equivale ao User::where('email', $email)->first() do Laravel
     */
    public User findByEmail(String email) {
        return userRepository.findByEmail(email).orElse(null);
    }
    
    /**
     * Verificar se email existe
     * Equivale ao User::where('email', $email)->exists() do Laravel
     */
    public boolean existsByEmail(String email) {
        return userRepository.existsByEmail(email);
    }
    
    /**
     * Salvar usuário
     * Equivale ao $user->save() do Laravel
     */
    public User save(User user) {
        return userRepository.save(user);
    }
}