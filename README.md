# Biblioteca Belo Horizonte

Projeto inicial com Java 17, Spring Boot, Maven, Thymeleaf e MySQL.

## Requisitos
- JDK 17 ou superior
- Maven 3.9+
- MySQL 8+

## Configuração
1. Abra o projeto no VS Code.
2. Inicie o MySQL.
3. Abra `src/main/resources/application.properties`.
4. Altere `spring.datasource.username` e `spring.datasource.password` para os dados do seu MySQL.
5. No terminal, dentro da pasta do projeto, execute:

```bash
mvn spring-boot:run
```

6. Acesse `http://localhost:8080`.

O banco `biblioteca_bh` é criado automaticamente pelo parâmetro `createDatabaseIfNotExist=true`. As tabelas são criadas pelo JPA. Alguns livros de exemplo são inseridos automaticamente na primeira execução.

## Funcionalidades incluídas
- Cadastro de usuário com senha criptografada (BCrypt).
- Login e encerramento de sessão.
- Catálogo de livros com pesquisa por título, autor ou tema.
- Exibição de disponibilidade.
- Reserva de livros.
- Página de reservas do usuário.

## Observações
Este é um ponto de partida acadêmico. Antes de publicar na internet, implemente controles adicionais de segurança, validação, recuperação de senha, expiração de reservas e autorização mais robusta. A aparência incluída é uma base visual provisória; deve ser ajustada aos detalhes finais do protótipo Figma.
