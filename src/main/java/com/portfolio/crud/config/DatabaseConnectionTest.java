package com.portfolio.crud.config;

import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.ResultSet;

import javax.sql.DataSource;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/**
 * Componente para testar e exibir informações sobre a conexão com o banco
 * Similar a verificar a conexão no Laravel com DB::connection()->getPdo()
 */
@Component
public class DatabaseConnectionTest {
    
    private static final Logger logger = LoggerFactory.getLogger(DatabaseConnectionTest.class);
    
    @Autowired
    private DataSource dataSource;
    
    @EventListener(ApplicationReadyEvent.class)
    public void testDatabaseConnection() {
        try (Connection connection = dataSource.getConnection()) {
            DatabaseMetaData metaData = connection.getMetaData();
            
            logger.info("🎉 ===== CONEXÃO COM BANCO ESTABELECIDA =====");
            logger.info("🗄️ Banco: {}", metaData.getDatabaseProductName());
            logger.info("📊 Versão: {}", metaData.getDatabaseProductVersion());
            logger.info("🔗 URL: {}", metaData.getURL());
            logger.info("👤 Usuário: {}", metaData.getUserName());
            logger.info("📡 Driver: {}", metaData.getDriverName());
            logger.info("⚡ Status: CONECTADO");
            
            // Listar tabelas existentes
            ResultSet tables = metaData.getTables(null, null, "%", new String[]{"TABLE"});
            logger.info("📋 Tabelas no banco:");
            while (tables.next()) {
                String tableName = tables.getString("TABLE_NAME");
                logger.info("   - {}", tableName);
            }
            logger.info("🎯 ===== TESTE DE CONEXÃO CONCLUÍDO =====");
            
        } catch (Exception e) {
            logger.error("❌ ERRO NA CONEXÃO COM O BANCO: {}", e.getMessage());
            logger.error("💡 Verificações necessárias:");
            logger.error("   1. PostgreSQL está rodando?");
            logger.error("   2. Banco 'java_crud_portfolio' existe?");
            logger.error("   3. Usuário 'postgres' tem permissão?");
            logger.error("   4. Senha está correta no application.properties?");
        }
    }
}