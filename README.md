# ArqCalc

Sistema web para gestão de projetos arquitetônicos e cálculo de índices urbanísticos (**Taxa de Ocupação — TO**, **Taxa de Permeabilidade — TP** e **Coeficiente de Aproveitamento — CA**), desenvolvido com **Java 21**, **Spring Boot**, **MySQL** e interface **SPA** (`HTML`, `CSS` e `JavaScript`).

## Funcionalidades

- **Gestão de Projetos:** criação, listagem, filtragem por nome ou cliente, consulta detalhada e exclusão.
- **Gestão de Terreno:** cadastro, atualização e remoção de largura, comprimento, área total e área permeável, com suporte a separador decimal por vírgula ou ponto na interface.
- **Gestão de Edificações e Pavimentos:** cadastro e exclusão de edificações (nome/bloco, área de projeção e quantidade de pavimentos) e de pavimentos (nome e área construída).
- **Cálculo de Índices Urbanísticos:** consolidação das áreas do projeto e cálculo automático de **TO**, **TP** e **CA**.

## Arquitetura e Programação Orientada a Objetos (POO)

O projeto é organizado em camadas para separar responsabilidades e aplicar conceitos fundamentais de POO:

- **Classes e Objetos:** as entidades do domínio (`Projeto`, `Terreno`, `Edificacao`, `Pavimento`) e os objetos de transferência de dados (`DTOs`) modelam os conceitos do sistema e são manipulados como objetos em memória e persistidos no banco relacional.
- **Encapsulamento:** atributos privados nas classes de domínio e `DTOs`, acesso controlado, validação de entradas (`@Valid` / Bean Validation) e regras de negócio concentradas na camada de serviço (`CalculoUrbanisticoService` e demais serviços).
- **Abstração e Polimorfismo:** uso de camadas bem definidas (`Controller`, `Service`, `Repository`), abstrações do Spring Data JPA e tratamento estruturado de requisições e respostas HTTP.

## Tecnologias Utilizadas

- **Backend:** Java 21, Spring Boot, Spring Web, Spring Data JPA, Bean Validation, Maven
- **Banco de Dados:** MySQL (via XAMPP)
- **Frontend:** HTML5, CSS3 e JavaScript (SPA consumindo a API REST via `fetch`)

## Como Executar o Projeto

### 1. Configurar e iniciar o banco de dados (MySQL / XAMPP)
1. Abra o **XAMPP** e inicie o serviço **MySQL**.
2. Verifique as credenciais e o nome do banco em `src/main/resources/application.properties` e crie o banco de dados no MySQL caso ainda não exista.

### 2. Executar a aplicação
No terminal, dentro da pasta raiz do projeto:

- **Windows (PowerShell / CMD):**
  ```powershell
  .\mvnw.cmd spring-boot:run