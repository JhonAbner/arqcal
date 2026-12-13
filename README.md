# ArqCalc

Sistema web para gestão de projetos arquitetônicos e cálculo de índices urbanísticos (**Taxa de Ocupação — TO**, **Taxa de Permeabilidade — TP** e **Coeficiente de Aproveitamento — CA**), desenvolvido com **Java 21**, **Spring Boot 4.1.3**, **MySQL** e interface **SPA** (`HTML`, `CSS` e `JavaScript`).

---

## Sumário

1. [Visão Geral e Funcionalidades](#visão-geral-e-funcionalidades)
2. [Arquitetura e Conceitos de POO](#arquitetura-e-conceitos-de-poo)
3. [Tecnologias Utilizadas](#tecnologias-utilizadas)
4. [Estrutura de Pastas](#estrutura-de-pastas)
5. [Como Rodar o Projeto](#como-rodar-o-projeto)
6. [Principais Endpoints da API](#principais-endpoints-da-api)
7. [Boas Práticas e Solução de Problemas Comuns](#boas-práticas-e-solução-de-problemas-comuns)
8. [Apresentação e Entrega Acadêmica](#apresentação-e-entrega-acadêmica)

---

## Visão Geral e Funcionalidades

O **ArqCalc** permite estruturar informações urbanísticas e construtivas de um projeto arquitetônico e calcular automaticamente os principais indicadores usados em análise de viabilidade e parâmetros urbanísticos:

- **Projetos:** criação, listagem, filtragem por nome ou cliente, seleção de projeto e exclusão.
- **Terreno:** cadastro, atualização e remoção de largura, comprimento, área total e área permeável, com suporte na interface a valores decimais digitados com vírgula ou ponto.
- **Edificações:** cadastro e remoção de edificações/blocos contendo nome, área de projeção e quantidade de pavimentos (`quantidadePavimentos`).
- **Pavimentos:** cadastro e remoção de pavimentos vinculados a uma edificação, contendo nome e área construída.
- **Cálculo de Índices Urbanísticos:** consolidação de áreas e cálculo de **TO**, **TP** e **CA** por meio da camada de serviço (`CalculoUrbanisticoService`).

---

## Arquitetura e Conceitos de POO

O backend segue uma arquitetura em camadas com separação de responsabilidades e aplicação de princípios de Programação Orientada a Objetos:

- **Classes e Objetos:** as entidades do domínio (`Projeto`, `Terreno`, `Edificacao`, `Pavimento`) e os objetos de transferência (`DTOs` de requisição e resposta) representam os conceitos do problema e são instanciados, manipulados e persistidos via JPA/Hibernate.
- **Encapsulamento:** atributos privados nas classes de domínio e `DTOs`, validações declarativas com Bean Validation (`@Valid`, `@NotBlank`, `@NotNull`, `@Min`, `@DecimalMin`) e regras de cálculo/persistência concentradas nos serviços.
- **Abstração e Polimorfismo:** controllers REST delegam regras de negócio para serviços; repositórios estendem abstrações do Spring Data JPA; respostas HTTP e exceções seguem contratos consistentes.

---

## Tecnologias Utilizadas

- **Linguagem e Runtime:** Java 21
- **Framework Backend:** Spring Boot 4.1.3 (Spring Web, Spring Data JPA, Bean Validation)
- **Build Tool:** Maven (com Maven Wrapper: `./mvnw` e `.\mvnw.cmd`)
- **Banco de Dados:** MySQL (gerenciado via XAMPP)
- **Frontend:** SPA em HTML5, CSS3 e JavaScript puro (`fetch` API)

---

## Estrutura de Pastas

A estrutura abaixo representa a organização padrão do projeto Maven/Spring Boot:

```text
arqcalc/
├── .mvn/
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/
│   │   │       └── arqcalc/
│   │   │           └── arqcalc/
│   │   │               ├── ArqcalcApplication.java
│   │   │               ├── controller/          # Endpoints REST (@RestController)
│   │   │               ├── service/             # Regras de negócio e CalculoUrbanisticoService
│   │   │               ├── repository/          # Interfaces JpaRepository
│   │   │               ├── model/ (ou entity/)  # Projeto, Terreno, Edificacao, Pavimento
│   │   │               ├── dto/                 # Request e Response DTOs
│   │   │               └── exception/           # Tratamento de erros e validações
│   │   └── resources/
│   │       ├── static/
│   │       │   ├── index.html                 # Estrutura da interface SPA
│   │       │   ├── style.css                  # Estilos da aplicação
│   │       │   └── app.js                   # Lógica de consumo da API e renderização
│   │       └── application.properties           # Configurações do banco e servidor
│   └── test/
│       └── java/
│           └── com/
│               └── arqcalc/
│                   └── arqcalc/
│                       └── ArqcalcApplicationTests.java
├── pom.xml
├── mvnw
├── mvnw.cmd
└── README.md
```

---

## Como Rodar o Projeto

### Pré-requisitos
- **JDK 21** instalado e configurado no `PATH`.
- **MySQL** (ex.: **XAMPP** com o módulo MySQL iniciado).
- **Maven** opcional (o projeto já inclui o Maven Wrapper `mvnw` / `mvnw.cmd`).

### Passo 1: Iniciar o MySQL e configurar o banco de dados
1. Abra o painel do **XAMPP** e inicie o serviço **MySQL**.
2. Abra o arquivo `src/main/resources/application.properties` e confira:
   - A URL JDBC e o nome do banco de dados (ex.: `jdbc:mysql://localhost:3306/arqcalc_db`).
   - O usuário e a senha do MySQL.
3. Caso o banco ainda não exista, crie-o no MySQL (via phpMyAdmin ou cliente SQL):
   ```sql
   CREATE DATABASE IF NOT EXISTS arqcalc_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
   ```

### Passo 2: Rodar o backend (Spring Boot)
Abra um terminal na pasta raiz do projeto e execute:

- **Windows (CMD / PowerShell):**
  ```powershell
  .\mvnw.cmd spring-boot:run
  ```
- **Linux / macOS:**
  ```bash
  ./mvnw spring-boot:run
  ```

Aguarde até o console exibir que a aplicação inicializou na porta `8080`.

### Passo 3: Acessar a aplicação no navegador
Abra o navegador e acesse diretamente a URL servida pelo Spring Boot:

```text
http://localhost:8080
```

> **Importante:** Não abra o `index.html` diretamente pelo caminho de arquivo (`file://`) nem pela porta do Apache do XAMPP (`http://localhost/.../static/`), pois as requisições `/api/...` devem ir para o servidor Spring Boot em `http://localhost:8080`.

---

## Principais Endpoints da API

- `GET /api/projetos` — Lista projetos (suporta filtro opcional `?busca=...`).
- `POST /api/projetos` — Cria um novo projeto.
- `GET /api/projetos/{id}` — Busca detalhes de um projeto.
- `DELETE /api/projetos/{id}` — Remove um projeto.
- `GET /api/projetos/{id}/terreno` — Consulta o terreno do projeto.
- `POST /api/projetos/{id}/terreno` — Cria ou atualiza o terreno do projeto.
- `DELETE /api/projetos/{id}/terreno` — Remove o terreno do projeto.
- `GET /api/projetos/{id}/edificacoes` — Lista as edificações do projeto.
- `POST /api/projetos/{id}/edificacoes` — Adiciona uma edificação ao projeto (`nome`, `areaProjecao`, `quantidadePavimentos`).
- `DELETE /api/edificacoes/{id}` — Remove uma edificação.
- `GET /api/edificacoes/{id}/pavimentos` — Lista os pavimentos de uma edificação.
- `POST /api/edificacoes/{id}/pavimentos` — Adiciona um pavimento (`nome`, `areaConstruida`).
- `DELETE /api/pavimentos/{id}` — Remove um pavimento.
- `GET /api/projetos/{id}/calculos` — Retorna os índices urbanísticos calculados (`TO`, `TP`, `CA` e áreas consolidadas).

---

## Boas Práticas e Solução de Problemas Comuns

- **Erro 404 ao carregar `/api/projetos`:** confira se o Spring Boot está rodando em `http://localhost:8080` e se você não está acessando a página pelo servidor Apache do XAMPP.
- **Erro 400 (Bad Request) em cadastros:** verifique se todos os campos obrigatórios foram preenchidos conforme os DTOs (`nome`, `areaProjecao` e `quantidadePavimentos` em edificações; `nome` e `areaConstruida` em pavimentos).
- **Erro de conexão com o banco:** confirme se o **MySQL** está ativo no XAMPP e se usuário, senha e nome do banco batem com o `application.properties`.

---

## Apresentação e Entrega Acadêmica

Para a entrega do trabalho de Programação Orientada a Objetos:
- **Vídeo de apresentação:** até 10 minutos, contemplando **aspectos técnicos de POO** e **demonstração prática do sistema**, hospedado no YouTube ou nuvem com link acessível.
- **Repositório Git:** código-fonte organizado com este `README.md`, enviado junto com o link do vídeo pelo **Google Classroom** dentro do prazo estabelecido.