#!/bin/bash
# Script para facilitar o desenvolvimento com Docker
# Similar aos comandos do Laravel Sail

# Cores para output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

echo -e "${BLUE}🐳 Java Spring Boot Docker Development Environment${NC}"
echo -e "${BLUE}==============================================${NC}"

case "$1" in
    "up")
        echo -e "${GREEN}🚀 Subindo ambiente de desenvolvimento...${NC}"
        docker-compose up -d
        echo -e "${GREEN}✅ Ambiente iniciado!${NC}"
        echo -e "${YELLOW}📱 Aplicação: http://localhost:8080${NC}"
        echo -e "${YELLOW}🗄️ PgAdmin: http://localhost:8081${NC}"
        echo -e "${YELLOW}📊 Health Check: http://localhost:8080/actuator/health${NC}"
        ;;
    "down")
        echo -e "${YELLOW}🛑 Parando ambiente...${NC}"
        docker-compose down
        echo -e "${GREEN}✅ Ambiente parado!${NC}"
        ;;
    "build")
        echo -e "${BLUE}🔨 Construindo aplicação...${NC}"
        docker-compose build --no-cache
        echo -e "${GREEN}✅ Build concluído!${NC}"
        ;;
    "logs")
        echo -e "${BLUE}📋 Mostrando logs da aplicação...${NC}"
        docker-compose logs -f app
        ;;
    "shell")
        echo -e "${BLUE}💻 Acessando shell do container da aplicação...${NC}"
        docker-compose exec app /bin/sh
        ;;
    "db")
        echo -e "${BLUE}🗄️ Acessando PostgreSQL...${NC}"
        docker-compose exec postgres psql -U postgres -d java_crud_portfolio
        ;;
    "clean")
        echo -e "${YELLOW}🧹 Limpando containers e volumes...${NC}"
        docker-compose down -v
        docker system prune -f
        echo -e "${GREEN}✅ Limpeza concluída!${NC}"
        ;;
    "restart")
        echo -e "${YELLOW}🔄 Reiniciando ambiente...${NC}"
        docker-compose down
        docker-compose up -d
        echo -e "${GREEN}✅ Ambiente reiniciado!${NC}"
        ;;
    *)
        echo -e "${YELLOW}📖 Comandos disponíveis:${NC}"
        echo -e "  ${GREEN}./dev.sh up${NC}      - Subir ambiente"
        echo -e "  ${GREEN}./dev.sh down${NC}    - Parar ambiente"
        echo -e "  ${GREEN}./dev.sh build${NC}   - Build da aplicação"
        echo -e "  ${GREEN}./dev.sh logs${NC}    - Ver logs"
        echo -e "  ${GREEN}./dev.sh shell${NC}   - Acessar shell do container"
        echo -e "  ${GREEN}./dev.sh db${NC}      - Acessar PostgreSQL"
        echo -e "  ${GREEN}./dev.sh clean${NC}   - Limpar containers"
        echo -e "  ${GREEN}./dev.sh restart${NC} - Reiniciar ambiente"
        ;;
esac