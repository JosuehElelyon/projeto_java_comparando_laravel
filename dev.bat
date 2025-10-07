@echo off
REM Script PowerShell para desenvolvimento com Docker no Windows
REM Similar aos comandos do Laravel Sail

setlocal EnableDelayedExpansion

echo 🐳 Java Spring Boot Docker Development Environment
echo ==============================================

if "%1"=="up" (
    echo 🚀 Subindo ambiente de desenvolvimento...
    docker-compose up -d
    echo ✅ Ambiente iniciado!
    echo 📱 Aplicação: http://localhost:8080
    echo 🗄️ PgAdmin: http://localhost:8081 ^(admin@portfolio.com / admin123^)
    echo 📊 Health Check: http://localhost:8080/actuator/health
    goto :eof
)

if "%1"=="down" (
    echo 🛑 Parando ambiente...
    docker-compose down
    echo ✅ Ambiente parado!
    goto :eof
)

if "%1"=="build" (
    echo 🔨 Construindo aplicação...
    docker-compose build --no-cache
    echo ✅ Build concluído!
    goto :eof
)

if "%1"=="logs" (
    echo 📋 Mostrando logs da aplicação...
    docker-compose logs -f app
    goto :eof
)

if "%1"=="shell" (
    echo 💻 Acessando shell do container da aplicação...
    docker-compose exec app /bin/sh
    goto :eof
)

if "%1"=="db" (
    echo 🗄️ Acessando PostgreSQL...
    docker-compose exec postgres psql -U postgres -d java_crud_portfolio
    goto :eof
)

if "%1"=="clean" (
    echo 🧹 Limpando containers e volumes...
    docker-compose down -v
    docker system prune -f
    echo ✅ Limpeza concluída!
    goto :eof
)

if "%1"=="restart" (
    echo 🔄 Reiniciando ambiente...
    docker-compose down
    docker-compose up -d
    echo ✅ Ambiente reiniciado!
    goto :eof
)

echo 📖 Comandos disponíveis:
echo   dev.bat up      - Subir ambiente
echo   dev.bat down    - Parar ambiente  
echo   dev.bat build   - Build da aplicação
echo   dev.bat logs    - Ver logs
echo   dev.bat shell   - Acessar shell do container
echo   dev.bat db      - Acessar PostgreSQL
echo   dev.bat clean   - Limpar containers
echo   dev.bat restart - Reiniciar ambiente