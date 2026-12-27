# SGB – Sistema de Gerenciamento de Biblioteca (web)

Projeto Integrador – Desenvolvimento de Software.

Aplicação web para controlar o acervo de livros, o cadastro de usuários e os empréstimos e devoluções de uma biblioteca.
Back-end em **Spring Boot (API REST) com JPA e MySQL**; front-end em **HTML, CSS e JavaScript**, servido pelo próprio Spring.

## Tecnologias
- Java 17 ou superior
- Spring Boot 4.2 (Spring Web MVC, Spring Data JPA, Validation)
- MySQL 8
- JUnit 5 e Mockito
- Maven (NetBeans)

## Como executar
1. Crie o banco e o usuário no MySQL:
   ```sql
   CREATE DATABASE sgb CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
   CREATE USER 'sgb'@'localhost' IDENTIFIED BY 'sgb123';
   GRANT ALL PRIVILEGES ON sgb.* TO 'sgb'@'localhost';
   ```
   (Credenciais de desenvolvimento local, configuradas em `src/main/resources/application.properties`.)
2. Abra o projeto no NetBeans e execute (**Run**), ou use `mvnw spring-boot:run`.
3. Acesse `http://localhost:8080`. As tabelas são criadas automaticamente pelo Hibernate.
4. Na página inicial, use **Carregar dados de exemplo** para testar.

## Regras de negócio
| Código | Regra |
|---|---|
| RN01 | Prazo de devolução de 7 dias |
| RN02 | Máximo de 3 empréstimos ativos por usuário |
| RN03 | Não é possível emprestar livro sem exemplares disponíveis |
| RN04 | Multa de R$ 1,00 por dia de atraso |
| RN05 | CPF e ISBN não podem se repetir |

## API REST
| Método | Endereço | Função |
|---|---|---|
| GET | `/api/livros?busca=` | Buscar e listar livros |
| POST | `/api/livros` | Cadastrar livro |
| GET | `/api/usuarios?busca=` | Buscar e listar usuários |
| POST | `/api/usuarios` | Cadastrar usuário |
| GET | `/api/emprestimos?situacao=ativos\|atraso&referencia=aaaa-mm-dd` | Listar empréstimos |
| POST | `/api/emprestimos` | Registrar empréstimo |
| POST | `/api/emprestimos/{id}/devolucao` | Registrar devolução (calcula a multa) |
| GET | `/api/resumo` | Totais do painel |
| POST | `/api/demo/exemplo` | Carregar dados de exemplo |
| DELETE | `/api/demo` | Apagar todos os dados |

Erros de regra de negócio retornam HTTP 422 com `{ "mensagem": "...", "campo": "..." }`; erros de validação retornam HTTP 400.

## Estrutura
```
src/main/java/sgb/
  modelo/       entidades JPA (Livro, Usuario, Emprestimo)
  repositorio/  interfaces Spring Data JPA
  regras/       regras de negócio (RegraEmprestimo e implementações, CalculadoraMulta)
  servico/      casos de uso
  controller/   API REST
  dto/          objetos de entrada e saída da API
  excecao/      exceções e tratamento de erros
  util/         validação de CPF e ISBN
  config/       relógio injetável (facilita os testes)
src/main/resources/static/   páginas HTML, CSS e JavaScript
src/test/java/sgb/           testes unitários
```

## Testes
`mvn test` (ou **Test** no NetBeans): 30 testes, entre unitários (modelo, regras, validação de CPF e ISBN), de serviço (com Mockito) e o carregamento do contexto Spring com o banco.

## Projetos relacionados
- Camada de regras de negócio em Java (etapas anteriores): https://github.com/diogenesphilipe220-ui/sgb-negocio
