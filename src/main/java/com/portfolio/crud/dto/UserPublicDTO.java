package com.portfolio.crud.dto;

/**
 * 📦 DTO - Data Transfer Object para Usuário Público
 * 
 * 🎯 OBJETIVO: Controlar EXATAMENTE quais dados são expostos na API
 * 
 * ════════════════════════════════════════════════════════════════
 * 🔴 PROBLEMA SEM DTO:
 * ════════════════════════════════════════════════════════════════
 * {
 *   "id": 1,
 *   "name": "João Silva",
 *   "email": "joao@example.com",
 *   "password": "$2a$10$xyz...",        // ⚠️ SENHA EXPOSTA!
 *   "resetToken": "abc123",             // ⚠️ TOKEN EXPOSTO!
 *   "resetTokenExpiry": "2024-10-10",   // ⚠️ DATA EXPOSTA!
 *   "role": "ADMIN"                     // ⚠️ PRIVILÉGIOS EXPOSTOS!
 * }
 * ════════════════════════════════════════════════════════════════
 * 
 * ════════════════════════════════════════════════════════════════
 * ✅ SOLUÇÃO COM DTO:
 * ════════════════════════════════════════════════════════════════
 * {
 *   "id": 1,
 *   "name": "João Silva",
 *   "email": "joao@example.com"
 * }
 * ════════════════════════════════════════════════════════════════
 * 
 * 💡 COMPARAÇÃO COM LARAVEL:
 * 
 * ════════════════════════════════════════════════════════════════
 * LARAVEL (UserResource.php):
 * ════════════════════════════════════════════════════════════════
 * class UserResource extends JsonResource {
 *     public function toArray($request) {
 *         return [
 *             'id' => $this->id,
 *             'name' => $this->name,
 *             'email' => $this->email,
 *         ];
 *     }
 * }
 * ════════════════════════════════════════════════════════════════
 * 
 * ════════════════════════════════════════════════════════════════
 * SPRING BOOT (UserPublicDTO.java - Este arquivo):
 * ════════════════════════════════════════════════════════════════
 * public record UserPublicDTO(
 *     Long id,
 *     String name,
 *     String email
 * ) {}
 * ════════════════════════════════════════════════════════════════
 * 
 * 🔑 RECORD vs CLASS:
 * 
 * Record (Java 14+):
 * - Imutável (não pode mudar depois de criado)
 * - Gera automaticamente: constructor, getters, toString, equals, hashCode
 * - Código mais limpo e conciso
 * - Perfeito para DTOs
 * 
 * Equivalente tradicional (class):
 * public class UserPublicDTO {
 *     private Long id;
 *     private String name;
 *     private String email;
 *     
 *     // constructor...
 *     // getters...
 *     // setters...
 *     // toString...
 *     // equals...
 *     // hashCode...
 * }
 */
public record UserPublicDTO(
    Long id,
    String name,
    String email
) {
    /**
     * 📚 COMO USAR:
     * 
     * // Criar DTO a partir de User
     * User user = userRepository.findById(1L).get();
     * UserPublicDTO dto = new UserPublicDTO(
     *     user.getId(),
     *     user.getName(),
     *     user.getEmail()
     * );
     * 
     * // Acessar dados
     * System.out.println(dto.name());    // "João Silva"
     * System.out.println(dto.email());   // "joao@example.com"
     */
}
