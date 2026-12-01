# Sistema de Biblioteca

Aplicativo Java Desktop (Swing) com banco MySQL, para a Situação de Aprendizagem
"Sistema de Biblioteca" (Técnico em Desenvolvimento de Sistemas – UC Programação de Aplicativos).

Reaproveita a arquitetura do projeto *Sistema de Gerenciamento de Estoque*:
Maven + MySQL Connector/J, padrão MVC com DAO e script SQL com nomenclatura `TB_SB_*`.
A interface de console foi substituída por telas Swing.

## Requisitos
- JDK 21 ou superior (testado na compilação com JDK 21; funciona também no JDK 25 do projeto original)
- Apache Maven
- MySQL 8 (ou 5.7+) em execução

## Como executar
1. Rode o script `cria_projeto_biblioteca.sql` no MySQL (cria o banco `DB_BIBLIOTECA` com dados de exemplo).
2. Ajuste usuário/senha em `gerenciamentodebiblioteca/src/main/resources/db.properties`
   (ou use as variáveis de ambiente `DB_URL`, `DB_USER`, `DB_PASS`).
3. Dentro de `gerenciamentodebiblioteca`:

```shell
mvn compile exec:java          # executa direto
mvn clean package              # gera target/biblioteca.jar
java -jar target/biblioteca.jar
```

## Telas
| Aba | O que faz |
|---|---|
| Acervo | Consulta por título ou autor (busca parcial com `LIKE`) e CRUD de livros |
| Autores | CRUD de autores |
| Leitores | CRUD de leitores (valida CPF e e-mail) |
| Empréstimos | Realiza empréstimo (código do leitor + ISBN) e lista o histórico |
| Devoluções | Lista os empréstimos em aberto e registra a devolução |

Empréstimos em atraso aparecem em **vermelho** (RNF02).

## Onde cada regra está implementada
| Regra | Onde |
|---|---|
| RN01 / RF01 – só empresta se houver exemplar | `EmprestimoController.preparar` e `EmprestimoDAO.realizar` (revalida na transação) |
| RN02 / RF02 – -1 no empréstimo, +1 na devolução | `EmprestimoDAO.realizar` / `devolver` (transação) |
| RN03 / RF03 – ISBN único | `LivroController` + `UNIQUE` no banco |
| RN04 / RF04 – prazo de 14 dias | `EmprestimoController.PRAZO_DIAS` |
| RN05 / RF05 – sem dois empréstimos abertos do mesmo livro | `EmprestimoDAO.realizar` + `UNIQUE` (`UN_EMPRESTIMO_ABERTO`) |
| RNF01 – busca parcial | `LivroDAO.buscar` |
| RNF02 – atraso em vermelho | `AtrasoRenderer` |

## Estrutura
```
cria_projeto_biblioteca.sql
gerenciamentodebiblioteca/
  pom.xml
  src/main/resources/db.properties
  src/main/java/com/biblioteca/
    Main.java
    model/        Autor, Livro, Leitor, Emprestimo + DAOs
    controller/   regras de negócio e validações
    view/         telas Swing
    util/         ConnectionFactory, Validador, RegraNegocioException
```
