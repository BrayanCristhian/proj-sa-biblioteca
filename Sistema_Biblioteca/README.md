# Sistema de Biblioteca — versão terminal

Projeto Java com Maven e MySQL. A interface é executada no terminal (não usa telas Swing).

## Requisitos
- JDK 21 ou superior
- Apache Maven
- MySQL em execução

## Preparar o banco
1. Execute `cria_projeto_biblioteca.sql` no MySQL.
2. Configure `gerenciamentodebiblioteca/src/main/resources/db.properties` com URL, usuário e senha do seu MySQL.
   Também são aceitas as variáveis de ambiente `DB_URL`, `DB_USER` e `DB_PASS`.

## Executar pelo terminal
Abra o terminal na pasta `gerenciamentodebiblioteca` (a mesma pasta do `pom.xml`) e execute:

```bash
mvn compile exec:java
```

No Windows, também pode executar `executar.bat` com dois cliques.

## Gerar um JAR executável
```bash
mvn clean package
java -jar target/biblioteca.jar
```

A pasta `target` será criada automaticamente pelo Maven após a compilação/empacotamento; não precisa estar no projeto antes de executar.

## Organização
- `src/main/java`: código-fonte (Main, controllers, models/DAOs e utilitários).
- `src/main/resources/db.properties`: configuração de conexão.
- `pom.xml`: dependências e configuração Maven.
- `cria_projeto_biblioteca.sql`: criação do banco e dados de exemplo.
