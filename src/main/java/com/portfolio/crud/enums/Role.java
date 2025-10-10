package com.portfolio.crud.enums;

/**
 * 🔐 ENUM DE PERFIS (ROLES)
 * 
 * Similar ao Laravel Spatie Permission ou Sanctum Roles
 * 
 * 📚 COMPARAÇÃO COM LARAVEL:
 * 
 * ════════════════════════════════════════════════════════════════
 * LARAVEL (com Spatie Permission):
 * ════════════════════════════════════════════════════════════════
 * // Criar roles
 * Role::create(['name' => 'admin']);
 * Role::create(['name' => 'gestor']);
 * Role::create(['name' => 'funcionario']);
 * 
 * // Atribuir role ao usuário
 * $user->assignRole('admin');
 * 
 * // Verificar role
 * if ($user->hasRole('admin')) {
 *     // Usuário é admin
 * }
 * 
 * // Verificar permissão
 * if ($user->can('delete-product')) {
 *     // Usuário pode deletar produto
 * }
 * ════════════════════════════════════════════════════════════════
 * 
 * ════════════════════════════════════════════════════════════════
 * SPRING BOOT (Este arquivo):
 * ════════════════════════════════════════════════════════════════
 * // Enum define os roles
 * public enum Role {
 *     ADMIN, GESTOR, FUNCIONARIO
 * }
 * 
 * // Atribuir role ao usuário
 * user.setRole(Role.ADMIN);
 * 
 * // Verificar role
 * if (user.getRole() == Role.ADMIN) {
 *     // Usuário é admin
 * }
 * 
 * // Verificar permissão (via @PreAuthorize)
 * @PreAuthorize("hasRole('ADMIN') or hasRole('GESTOR')")
 * public void deleteProduct() { }
 * ════════════════════════════════════════════════════════════════
 * 
 * 🎯 PERFIS E PERMISSÕES DO SISTEMA:
 * 
 * ┌─────────────────────────────────────────────────────────────┐
 * │ 👑 ADMIN (Administrador)                                     │
 * ├─────────────────────────────────────────────────────────────┤
 * │ ✅ Ver produtos                                              │
 * │ ✅ Cadastrar produtos                                        │
 * │ ✅ Editar produtos                                           │
 * │ ✅ Deletar produtos                                          │
 * │ ✅ Gerenciar usuários (ver, criar, editar, deletar)         │
 * │ ✅ Atribuir roles a usuários                                 │
 * │ ✅ Acesso total ao sistema                                   │
 * └─────────────────────────────────────────────────────────────┘
 * 
 * ┌─────────────────────────────────────────────────────────────┐
 * │ 👔 GESTOR (Gerente)                                          │
 * ├─────────────────────────────────────────────────────────────┤
 * │ ✅ Ver produtos                                              │
 * │ ✅ Cadastrar produtos                                        │
 * │ ✅ Editar produtos                                           │
 * │ ✅ Deletar produtos                                          │
 * │ ❌ Gerenciar usuários                                        │
 * │ ❌ Atribuir roles                                            │
 * └─────────────────────────────────────────────────────────────┘
 * 
 * ┌─────────────────────────────────────────────────────────────┐
 * │ 👤 FUNCIONARIO (Funcionário)                                 │
 * ├─────────────────────────────────────────────────────────────┤
 * │ ✅ Ver produtos                                              │
 * │ ✅ Cadastrar produtos                                        │
 * │ ✅ Editar produtos                                           │
 * │ ❌ Deletar produtos                                          │
 * │ ❌ Gerenciar usuários                                        │
 * │ ❌ Atribuir roles                                            │
 * └─────────────────────────────────────────────────────────────┘
 * 
 * 📊 TABELA DE PERMISSÕES:
 * 
 * ┌────────────────────┬───────┬─────────┬─────────────┐
 * │ AÇÃO               │ ADMIN │ GESTOR  │ FUNCIONARIO │
 * ├────────────────────┼───────┼─────────┼─────────────┤
 * │ Ver Produtos       │   ✅  │   ✅    │     ✅      │
 * │ Criar Produtos     │   ✅  │   ✅    │     ✅      │
 * │ Editar Produtos    │   ✅  │   ✅    │     ✅      │
 * │ Deletar Produtos   │   ✅  │   ✅    │     ❌      │
 * │ Ver Usuários       │   ✅  │   ❌    │     ❌      │
 * │ Criar Usuários     │   ✅  │   ❌    │     ❌      │
 * │ Editar Usuários    │   ✅  │   ❌    │     ❌      │
 * │ Deletar Usuários   │   ✅  │   ❌    │     ❌      │
 * │ Atribuir Roles     │   ✅  │   ❌    │     ❌      │
 * └────────────────────┴───────┴─────────┴─────────────┘
 */
public enum Role {
    
    /**
     * 👑 ADMIN - Administrador do Sistema
     * 
     * Tem acesso TOTAL a todas as funcionalidades:
     * - Produtos: CRUD completo
     * - Usuários: CRUD completo
     * - Roles: Pode atribuir/remover roles de usuários
     * 
     * 💡 Equivalente Laravel:
     * $user->assignRole('admin');
     * $user->hasRole('admin');
     */
    ADMIN("Administrador", "Acesso total ao sistema"),
    
    /**
     * 👔 GESTOR - Gerente
     * 
     * Tem acesso a:
     * - Produtos: CRUD completo (incluindo DELETE)
     * - Usuários: Apenas visualizar (sem CRUD)
     * 
     * 💡 Equivalente Laravel:
     * $user->assignRole('gestor');
     * $user->hasRole('gestor');
     */
    GESTOR("Gestor", "Gerencia produtos e pode deletar"),
    
    /**
     * 👤 FUNCIONARIO - Funcionário
     * 
     * Tem acesso a:
     * - Produtos: Criar, Editar e Visualizar (SEM DELETE)
     * - Usuários: Nenhum acesso
     * 
     * 💡 Equivalente Laravel:
     * $user->assignRole('funcionario');
     * $user->hasRole('funcionario');
     */
    FUNCIONARIO("Funcionário", "Cadastra e edita produtos");
    
    // ═══════════════════════════════════════════════════════════════
    // ATRIBUTOS DO ENUM
    // ═══════════════════════════════════════════════════════════════
    
    private final String displayName;  // Nome para exibir na tela
    private final String description;  // Descrição do perfil
    
    // ═══════════════════════════════════════════════════════════════
    // CONSTRUTOR
    // ═══════════════════════════════════════════════════════════════
    
    Role(String displayName, String description) {
        this.displayName = displayName;
        this.description = description;
    }
    
    // ═══════════════════════════════════════════════════════════════
    // GETTERS
    // ═══════════════════════════════════════════════════════════════
    
    public String getDisplayName() {
        return displayName;
    }
    
    public String getDescription() {
        return description;
    }
    
    // ═══════════════════════════════════════════════════════════════
    // MÉTODOS DE VERIFICAÇÃO DE PERMISSÃO
    // ═══════════════════════════════════════════════════════════════
    
    /**
     * 🗑️ Verifica se este role pode DELETAR produtos
     * 
     * Regra:
     * - ADMIN: ✅ Pode deletar
     * - GESTOR: ✅ Pode deletar
     * - FUNCIONARIO: ❌ NÃO pode deletar
     * 
     * @return true se pode deletar
     */
    public boolean canDeleteProducts() {
        return this == ADMIN || this == GESTOR;
    }
    
    /**
     * 👥 Verifica se este role pode GERENCIAR usuários
     * 
     * Regra:
     * - ADMIN: ✅ Pode gerenciar
     * - GESTOR: ❌ NÃO pode gerenciar
     * - FUNCIONARIO: ❌ NÃO pode gerenciar
     * 
     * @return true se pode gerenciar usuários
     */
    public boolean canManageUsers() {
        return this == ADMIN;
    }
    
    /**
     * 🔐 Verifica se este role pode ATRIBUIR roles a outros usuários
     * 
     * Regra:
     * - ADMIN: ✅ Pode atribuir roles
     * - GESTOR: ❌ NÃO pode atribuir roles
     * - FUNCIONARIO: ❌ NÃO pode atribuir roles
     * 
     * @return true se pode atribuir roles
     */
    public boolean canAssignRoles() {
        return this == ADMIN;
    }
    
    /**
     * 📝 Verifica se este role pode EDITAR produtos
     * 
     * Regra:
     * - ADMIN: ✅ Pode editar
     * - GESTOR: ✅ Pode editar
     * - FUNCIONARIO: ✅ Pode editar
     * 
     * @return true se pode editar
     */
    public boolean canEditProducts() {
        return true; // Todos os perfis podem editar
    }
    
    /**
     * ➕ Verifica se este role pode CRIAR produtos
     * 
     * Regra:
     * - ADMIN: ✅ Pode criar
     * - GESTOR: ✅ Pode criar
     * - FUNCIONARIO: ✅ Pode criar
     * 
     * @return true se pode criar
     */
    public boolean canCreateProducts() {
        return true; // Todos os perfis podem criar
    }
    
    /**
     * 👁️ Verifica se este role pode VER produtos
     * 
     * Regra:
     * - ADMIN: ✅ Pode ver
     * - GESTOR: ✅ Pode ver
     * - FUNCIONARIO: ✅ Pode ver
     * 
     * @return true se pode ver
     */
    public boolean canViewProducts() {
        return true; // Todos os perfis podem ver
    }
    
    // ═══════════════════════════════════════════════════════════════
    // MÉTODO PARA SPRING SECURITY
    // ═══════════════════════════════════════════════════════════════
    
    /**
     * 🔐 Retorna o nome do role no formato esperado pelo Spring Security
     * 
     * Spring Security espera roles no formato "ROLE_NOME"
     * 
     * Exemplo:
     * - Role.ADMIN.getAuthority() -> "ROLE_ADMIN"
     * - Role.GESTOR.getAuthority() -> "ROLE_GESTOR"
     * 
     * 💡 Equivalente Laravel:
     * return "role:admin";
     * 
     * @return String no formato "ROLE_NOME"
     */
    public String getAuthority() {
        return "ROLE_" + this.name();
    }
    
    // ═══════════════════════════════════════════════════════════════
    // MÉTODO toString CUSTOMIZADO
    // ═══════════════════════════════════════════════════════════════
    
    @Override
    public String toString() {
        return displayName + " (" + name() + ")";
    }
}
