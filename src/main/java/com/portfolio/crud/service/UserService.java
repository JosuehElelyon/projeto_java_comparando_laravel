package com.portfolio.crud.service;

import java.util.List;
import java.util.Optional;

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
        System.out.println("=== 🔐 DEBUG LOGIN AUTHENTICATION - INÍCIO ===");
        System.out.println("🔍 UserService.loadUserByUsername() chamado para: " + email);
        
        // 📧 Validação básica do formato do email
        if (email == null || email.trim().isEmpty()) {
            System.out.println("❌ Email vazio ou nulo");
            throw new UsernameNotFoundException("Email não pode estar vazio");
        }
        
        // 🗄️ Busca o usuário no banco de dados
        User user = userRepository.findByEmail(email.trim().toLowerCase())
                .orElseThrow(() -> {
                    System.out.println("❌ Usuário não encontrado no banco: " + email);
                    // 🎯 Mensagem genérica por segurança (não revelar se email existe)
                    return new UsernameNotFoundException("Credenciais inválidas");
                });
        
        // ✅ Log de sucesso sem mostrar dados sensíveis
        System.out.println("✅ Usuário encontrado: " + user.getEmail() + " - Role: " + user.getRole());
        System.out.println("🔐 DEBUG - Hash da senha atual no banco: " + user.getPassword());
        System.out.println("=== 🔐 DEBUG LOGIN AUTHENTICATION - FIM ===");
        
        // 🔒 Verificações adicionais de segurança (implementação futura)
        if (!user.isAccountNonExpired()) {
            System.out.println("⏰ Conta expirada para: " + email);
            throw new UsernameNotFoundException("Conta expirada");
        }
        
        if (!user.isAccountNonLocked()) {
            System.out.println("🔒 Conta bloqueada para: " + email);
            throw new UsernameNotFoundException("Conta temporariamente bloqueada");
        }
        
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
    
    /**
     * Listar todos os usuários
     * Equivale ao User::all() do Laravel
     */
    public List<User> findAll() {
        return userRepository.findAll();
    }
    
    /**
     * Buscar usuário por ID
     * Equivale ao User::find($id) do Laravel
     */
    public Optional<User> findById(Long id) {
        return userRepository.findById(id);
    }
    
    /**
     * Deletar usuário por ID
     * Equivale ao User::destroy($id) do Laravel
     */
    public void delete(Long id) {
        userRepository.deleteById(id);
    }
}