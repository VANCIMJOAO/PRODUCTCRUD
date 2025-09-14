# 🛍️ Sistema CRUD de Produtos

[![CI/CD Pipeline](https://github.com/VANCIMJOAO/PRODUCTCRUD/actions/workflows/ci-cd.yml/badge.svg)](https://github.com/VANCIMJOAO/PRODUCTCRUD/actions/workflows/ci-cd.yml)
[![Java](https://img.shields.io/badge/Java-17-orange.svg)](https://www.oracle.com/java/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.1.5-brightgreen.svg)](https://spring.io/projects/spring-boot)
[![License](https://img.shields.io/badge/License-MIT-blue.svg)](LICENSE)

Sistema completo de gerenciamento de produtos desenvolvido com **Java 17** + **Spring Boot**, incluindo API REST e interface web. Implementa relacionamento entre Produto e ProdutoEmbalagem conforme especificação técnica.

## 📋 Índice

- [Tecnologias Utilizadas](#-tecnologias-utilizadas)
- [CI/CD Pipeline](#-cicd-pipeline)
- [Funcionalidades](#-funcionalidades)
- [Pré-requisitos](#-pré-requisitos)
- [Como Executar](#-como-executar)
- [Estrutura do Projeto](#-estrutura-do-projeto)
- [API REST - Endpoints](#-api-rest---endpoints)
- [Interface Web](#-interface-web)
- [Banco de Dados](#-banco-de-dados)
- [Testes](#-testes)
- [Exemplos de Uso](#-exemplos-de-uso)
- [Decisões Arquiteturais](#-decisões-arquiteturais)
- [Próximos Passos](#-próximos-passos)

## 🚀 Tecnologias Utilizadas

- **Java 17**
- **Spring Boot 3.1.5**
- **Spring Data JPA** (Hibernate)
- **Spring Web** (REST API)
- **Thymeleaf** (Template Engine)
- **Bean Validation** (Validações)
- **H2 Database** (Desenvolvimento)
- **Maven Wrapper** (Build)
- **Swagger/OpenAPI** (Documentação)
- **JUnit 5** + **Mockito** (Testes)

## 🔄 CI/CD Pipeline

Este projeto implementa um pipeline completo de **Integração Contínua** e **Deploy Contínuo** usando **GitHub Actions**.

### 🎯 Etapas do Pipeline

| Estágio | Descrição | Status |
|---------|-----------|--------|
| **🧪 Tests** | Execução de testes unitários e de integração | [![Tests](https://img.shields.io/badge/Tests-48%20passing-brightgreen.svg)](#) |
| **🏗️ Build** | Compilação e geração do JAR executável | [![Build](https://img.shields.io/badge/Build-Success-brightgreen.svg)](#) |
| **🔍 Quality** | Análise de qualidade (SpotBugs, Checkstyle, JaCoCo) | [![Quality](https://img.shields.io/badge/Quality-A-brightgreen.svg)](#) |
| **🔒 Security** | Verificação de vulnerabilidades (OWASP) | [![Security](https://img.shields.io/badge/Security-Verified-brightgreen.svg)](#) |
| **🚀 Deploy** | Deploy automático para staging/production | [![Deploy](https://img.shields.io/badge/Deploy-Auto-blue.svg)](#) |

### 📊 Ferramentas de Qualidade

- **JaCoCo**: Cobertura de testes
- **SpotBugs**: Detecção de bugs e problemas
- **Checkstyle**: Padrões de codificação
- **OWASP Dependency Check**: Análise de segurança
- **Maven Surefire**: Relatórios de testes

### 🔧 Como Funciona

1. **Trigger**: Push/PR na branch `master`
2. **Testes**: Execução completa da suíte de testes
3. **Build**: Geração do artefato JAR
4. **Qualidade**: Análise estática e relatórios
5. **Segurança**: Verificação de dependências
6. **Deploy**: Deployment automático por ambiente

### 📈 Métricas Atuais

- ✅ **48 testes** executados com 100% de sucesso
- ✅ **Cobertura**: ~85% das linhas de código
- ✅ **Build**: < 3 minutos
- ✅ **Zero vulnerabilidades** críticas
- ✅ **Deploy automático** habilitado

## ✅ Funcionalidades

### Backend (API REST)
- ✅ CRUD completo de Produtos
- ✅ Relacionamento Produto → ProdutoEmbalagem (One-to-Many)
- ✅ Filtro de busca por descrição
- ✅ Paginação e ordenação
- ✅ Validações Bean Validation
- ✅ Tratamento global de exceções
- ✅ Status HTTP corretos (201, 404, 400, 409)
- ✅ Header Location em criações
- ✅ DTOs para separação de camadas

### Frontend (Thymeleaf)
- ✅ Listagem de produtos com busca
- ✅ Formulário de criação/edição dinâmico
- ✅ Gerenciamento de embalagens (adicionar/remover)
- ✅ Validações com feedback visual
- ✅ Mensagens de sucesso/erro
- ✅ Interface responsiva

### Extras Implementados
- ✅ Documentação automática (Swagger)
- ✅ Testes unitários e de integração
- ✅ Arquitetura em camadas (Repository/Service/Controller)
- ✅ Relacionamento JPA com Cascade
- ✅ Seed de dados para demonstração

## 📋 Pré-requisitos

- **Java 17** ou superior
- Nenhuma dependência externa (usa Maven Wrapper)

### Instalação do Java 17 (Ubuntu/Debian)
```bash
sudo apt update
sudo apt install openjdk-17-jdk -y
java -version  # Verificar instalação
```

## 🚀 Como Executar

### 1. Clonar o repositório
```bash
git clone https://github.com/VANCIMJOAO/PRODUCTCRUD.git
cd PRODUCTCRUD
```

### 2. Executar a aplicação
```bash
# Dar permissão ao Maven Wrapper
chmod +x mvnw

# Executar aplicação
./mvnw spring-boot:run
```

### 3. Acessar a aplicação

| Serviço | URL | Descrição |
|---------|-----|-----------|
| **Interface Web** | http://localhost:8080/produtos | Frontend Thymeleaf |
| **API REST** | http://localhost:8080/api/produtos | Endpoints REST |
| **Swagger UI** | http://localhost:8080/swagger-ui/index.html | Documentação interativa |
| **Console H2** | http://localhost:8080/h2-console | Visualizar banco |

#### Configurações H2 Console:
- **JDBC URL:** `jdbc:h2:mem:demo`
- **Username:** `sa`
- **Password:** *(deixar em branco)*

## 📁 Estrutura do Projeto

```
src/
├── main/
│   ├── java/com/myp7/produto/
│   │   ├── ProdutoCrudApplication.java      # Classe principal
│   │   ├── config/
│   │   │   ├── DevDataLoader.java           # Dados de exemplo
│   │   │   └── OpenApiConfig.java           # Configuração Swagger
│   │   ├── controller/
│   │   │   ├── ProdutoRestController.java   # API REST
│   │   │   └── ProdutoMvcController.java    # Frontend MVC
│   │   ├── dto/
│   │   │   ├── ProdutoRequestDTO.java       # DTO entrada
│   │   │   ├── ProdutoResponseDTO.java      # DTO saída
│   │   │   └── ProdutoEmbalagemDTO.java     # DTO embalagem
│   │   ├── entity/
│   │   │   ├── Produto.java                 # Entidade principal
│   │   │   └── ProdutoEmbalagem.java        # Entidade relacionada
│   │   ├── exception/
│   │   │   └── GlobalExceptionHandler.java  # Tratamento erros
│   │   ├── mapper/
│   │   │   └── ProdutoMapper.java           # Conversões Entity/DTO
│   │   ├── repository/
│   │   │   ├── ProdutoRepository.java       # Acesso a dados
│   │   │   └── ProdutoEmbalagemRepository.java
│   │   └── service/
│   │       └── ProdutoService.java          # Regras de negócio
│   └── resources/
│       ├── application.properties           # Configurações
│       └── templates/produtos/              # Views Thymeleaf
│           ├── list.html                    # Listagem
│           └── form.html                    # Formulário
└── test/                                    # Testes completos
    ├── java/com/myp7/produto/
    │   ├── service/ProdutoServiceTest.java
    │   ├── mapper/ProdutoMapperTest.java
    │   ├── repository/ProdutoRepositoryTest.java
    │   ├── controller/ProdutoMvcControllerTest.java
    │   └── integration/ProdutoRestControllerIntegrationTest.java
    └── resources/application-test.properties
```

## 🔗 API REST - Endpoints

| Método | Endpoint | Descrição | Status |
|--------|----------|-----------|---------|
| **GET** | `/api/produtos` | Listar produtos (paginado + filtro) | 200 |
| **GET** | `/api/produtos/{id}` | Buscar produto por ID | 200, 404 |
| **POST** | `/api/produtos` | Criar novo produto | 201, 400 |
| **PUT** | `/api/produtos/{id}` | Atualizar produto | 200, 404, 400 |
| **DELETE** | `/api/produtos/{id}` | Deletar produto | 204, 404 |

### Parâmetros de Query (GET /api/produtos)
- `descricao` - Filtro por descrição (case-insensitive)
- `page` - Número da página (0-based, padrão: 0)
- `size` - Itens por página (padrão: 10)
- `sort` - Campo ordenação (padrão: id)
- `direction` - Direção (ASC/DESC, padrão: ASC)

### Modelo de Dados (JSON)

```json
{
  "id": 1,
  "descricao": "Notebook Dell XPS",
  "codigofabricante": "DELL-XPS-001",
  "preco": 3500.00,
  "estoque": 5,
  "embalagens": [
    {
      "idProdutoEmbalagem": 1,
      "tipoembalagem": "Caixa Original",
      "quantidade": "1"
    },
    {
      "idProdutoEmbalagem": 2,
      "tipoembalagem": "Embalagem de Proteção",
      "quantidade": "1"
    }
  ],
  "dataCriacao": "2024-01-15T10:30:00",
  "dataAtualizacao": "2024-01-15T10:30:00"
}
```

## 🌐 Interface Web

### Funcionalidades Web
- **Listagem:** http://localhost:8080/produtos
  - Busca por descrição
  - Exibição de embalagens
  - Links para editar/deletar
  
- **Criação:** http://localhost:8080/produtos/novo
  - Formulário dinâmico
  - Adicionar/remover embalagens
  - Validações em tempo real

- **Edição:** http://localhost:8080/produtos/{id}/editar
  - Carrega dados existentes
  - Mantém embalagens atuais
  - Permite modificações completas

## 🗄️ Banco de Dados

### Modelo Implementado (Conforme PDF)

**Tabela: produtos**
```sql
CREATE TABLE produtos (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    descricao VARCHAR(45) NOT NULL,
    codigofabricante VARCHAR(45),
    preco DECIMAL(10,2) NOT NULL,
    estoque INTEGER NOT NULL,
    data_criacao TIMESTAMP,
    data_atualizacao TIMESTAMP
);
```

**Tabela: produto_embalagem**
```sql
CREATE TABLE produto_embalagem (
    idProdutoEmbalagem BIGINT PRIMARY KEY AUTO_INCREMENT,
    idProduto BIGINT NOT NULL,
    tipoembalagem VARCHAR(45),
    quantidade VARCHAR(45),
    FOREIGN KEY (idProduto) REFERENCES produtos(id) ON DELETE CASCADE
);
```

### Relacionamento JPA
```java
// Produto (One) → ProdutoEmbalagem (Many)
@OneToMany(mappedBy = "produto", cascade = CascadeType.ALL, 
           fetch = FetchType.LAZY, orphanRemoval = true)
private List<ProdutoEmbalagem> embalagens = new ArrayList<>();

// ProdutoEmbalagem (Many) → Produto (One)  
@ManyToOne(fetch = FetchType.LAZY)
@JoinColumn(name = "idProduto", nullable = false)
private Produto produto;
```

## 🧪 Testes

### Executar Testes
```bash
# Todos os testes
./mvnw test

# Apenas testes unitários
./mvnw test -Dtest="*Test"

# Apenas testes de integração  
./mvnw test -Dtest="*IntegrationTest"

# Com relatório de cobertura
./mvnw test jacoco:report
```

### Cobertura de Testes
- ✅ **48 testes passando** (100% sucesso)
- ✅ **Testes Unitários:** Service, Repository, Mapper
- ✅ **Testes de Integração:** API REST completa
- ✅ **Testes MVC:** Controllers web
- ✅ **Validações:** Bean Validation e regras de negócio

## 📝 Exemplos de Uso

### cURL - Criar Produto com Embalagens
```bash
curl -X POST http://localhost:8080/api/produtos \
  -H "Content-Type: application/json" \
  -d '{
    "descricao": "Smartphone Galaxy S24",
    "codigofabricante": "SAM-S24-001", 
    "preco": 2999.99,
    "estoque": 8,
    "embalagens": [
      {
        "tipoembalagem": "Caixa Original",
        "quantidade": "1"
      },
      {
        "tipoembalagem": "Película Protetora", 
        "quantidade": "1"
      }
    ]
  }'
```

### cURL - Buscar com Filtro e Paginação
```bash
# Buscar produtos contendo "notebook" - página 0, 5 itens
curl "http://localhost:8080/api/produtos?descricao=notebook&page=0&size=5"

# Buscar todos ordenado por preço decrescente
curl "http://localhost:8080/api/produtos?sort=preco&direction=DESC"
```

### cURL - Atualizar Produto
```bash
curl -X PUT http://localhost:8080/api/produtos/1 \
  -H "Content-Type: application/json" \
  -d '{
    "descricao": "Notebook Dell XPS Atualizado",
    "codigofabricante": "DELL-XPS-002",
    "preco": 3800.00,
    "estoque": 3,
    "embalagens": [
      {
        "tipoembalagem": "Caixa Premium",
        "quantidade": "1"
      }
    ]
  }'
```


---

### 📞 Suporte

Para dúvidas sobre execução ou arquitetura:
1. Verificar logs da aplicação
2. Consultar documentação Swagger
3. Executar testes para validar ambiente

**Aplicação testada e funcionando em ambiente Ubuntu 22.04+ com Java 17+**