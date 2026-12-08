SISTEMA DE BIBLIOTECA - VERSAO TERMINAL

Como iniciar no VS Code:
1. Abra a pasta gerenciamentodebiblioteca (a pasta onde fica o pom.xml).
2. Abra Terminal > Novo Terminal.
3. Execute: mvn compile exec:java

Ou, no Windows, execute o arquivo executar.bat.

O programa agora apresenta menus de texto no terminal. A interface Swing foi
substituida no ponto de entrada Main.java. As classes de telas antigas continuam
no projeto, mas não são chamadas pela versão de terminal.

Requisitos:
- JDK compatível com o projeto (Java 17 ou superior recomendado).
- Maven instalado e disponível no PATH.
- MySQL ligado e banco criado pelo script cria_projeto_biblioteca.sql.
- Configuração de conexão em db.properties conforme instruções do projeto.
