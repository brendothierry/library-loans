# Sistema de Gestão de Empréstimos de Livros (Library Loans)

### Desafio Técnico — Sistema de Gestão de Livros na Biblioteca

Este projeto implementa um sistema para controle de empréstimos de livros em uma biblioteca, com **processamento assíncrono via Kafka**, **cache com Redis**, **armazenamento em MySQL** e **APIs RESTful** desenvolvidas em **Spring Boot 3 + Java 21**.

---

## Tecnologias Utilizadas

| Tecnologia | Finalidade |
|-------------|-------------|
| **Java 21** | Linguagem principal |
| **Spring Boot 3** | Framework principal (Web, Data JPA, Kafka, Redis) |
| **MySQL 8** | Banco de dados relacional |
| **Redis 7** | Cache de status e empréstimos |
| **Apache Kafka 7.5.0 (Confluent)** | Mensageria assíncrona |
| **Docker Compose** | Orquestração dos serviços |
| **Flyway** | Versionamento e migração do banco de dados |
| **Lombok / Jackson** | Simplificação de código e serialização JSON |

---
# Funcionalidades
## 1- Cadastro de livros

O sistema carrega 100 livros a partir de um arquivo books.json localizado em src/main/resources.

Cada livro tem id, title e status (AVAILABLE ou RETIRED).

## 
POST /loans publica um lote de até 100 empréstimos no tópico loan-requests.

O consumer Kafka valida as regras de negócio e:

Registra empréstimos válidos no MySQL;

Publica resultados no tópico loan-results;

Publica erros no tópico loan-errors.

## 3- Cache (Redis)

Armazena o status dos livros (AVAILABLE / RETIRED);

## 4- APIs REST
Endpoint	Método	Descrição
/loans	POST	Envia lote de empréstimos para Kafka
/books	GET	Retorna todos os livros
/books/{id}	GET	Retorna um livro pelo ID
/books/{id}/loans	GET	Retorna todos os empréstimos de um livro
/loans/{id}	GET	Retorna detalhes de um empréstimo

## 5- Estrutura do Projeto
src/
├── main/java/com/libraryloans
│    ├── config/        → Configurações (Kafka, Redis, Flyway)
│    ├── controller/    → Endpoints REST
│    ├── domain/        → Enum e classes auxiliares
│    ├── dto/           → Objetos de requisição e resposta (LoanRequest, LoanResult)
│    ├── entity/        → Entidades JPA (Book, Loan)
│    ├── repository/    → Interfaces JPA
│    ├── service/       → Lógica de negócio e cache
│    ├── messaging/     → Producer e Consumer Kafka
│    └── LibraryLoansApplication.java
└── main/resources
├── application.yml
├── db/migration/
└── books.json

### Autor:
Desenvolvido por: Brendo Thierry do Nascimento Tavares
Cargo: Desenvolvedor Java Sr.