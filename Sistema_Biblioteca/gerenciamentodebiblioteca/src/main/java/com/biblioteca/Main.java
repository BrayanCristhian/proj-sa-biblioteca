package com.biblioteca;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Scanner;

import com.biblioteca.controller.AutorController;
import com.biblioteca.controller.EmprestimoController;
import com.biblioteca.controller.LeitorController;
import com.biblioteca.controller.LivroController;
import com.biblioteca.model.Autor;
import com.biblioteca.model.Emprestimo;
import com.biblioteca.model.Leitor;
import com.biblioteca.model.Livro;
import com.biblioteca.util.ConnectionFactory;
import com.biblioteca.util.RegraNegocioException;

/** Aplicação de terminal do Sistema de Biblioteca. */
public class Main {
    private static final Scanner sc = new Scanner(System.in);
    private static final LivroController livros = new LivroController();
    private static final AutorController autores = new AutorController();
    private static final LeitorController leitores = new LeitorController();
    private static final EmprestimoController emprestimos = new EmprestimoController();

    public static void main(String[] args) {
        System.out.println("========================================");
        System.out.println("       SISTEMA DE BIBLIOTECA");
        System.out.println("========================================");
        try (Connection ignored = ConnectionFactory.getConnection()) {
            menu();
        } catch (Exception e) {
            System.out.println("\nNão foi possível conectar ao banco de dados.");
            System.out.println("Confira se o MySQL está ligado, se o script cria_projeto_biblioteca.sql foi executado");
            System.out.println("e se as configurações de usuário e senha estão corretas em db.properties.");
            System.out.println("Detalhe: " + e.getMessage());
        }
        sc.close();
    }

    private static void menu() {
        boolean executando = true;
        while (executando) {
            System.out.println("\n--------------- MENU ----------------");
            System.out.println("1 - Consultar acervo");
            System.out.println("2 - Cadastrar livro");
            System.out.println("3 - Cadastrar autor");
            System.out.println("4 - Cadastrar leitor");
            System.out.println("5 - Registrar empréstimo");
            System.out.println("6 - Registrar devolução");
            System.out.println("7 - Listar empréstimos em aberto");
            System.out.println("0 - Sair");
            System.out.println("-------------------------------------");
            int opcao = lerInt("Escolha uma opção: ");

            try {
                switch (opcao) {
                    case 1 -> consultarAcervo();
                    case 2 -> cadastrarLivro();
                    case 3 -> cadastrarAutor();
                    case 4 -> cadastrarLeitor();
                    case 5 -> registrarEmprestimo();
                    case 6 -> registrarDevolucao();
                    case 7 -> listarEmprestimos();
                    case 0 -> {
                        executando = false;
                        System.out.println("Sistema encerrado. Até mais!");
                    }
                    default -> System.out.println("Opção inválida. Tente novamente.");
                }
            } catch (SQLException | RegraNegocioException e) {
                System.out.println("\nNão foi possível concluir a operação: " + e.getMessage());
            } catch (Exception e) {
                System.out.println("\nOcorreu um erro: " + e.getMessage());
            }
        }
    }

    private static void consultarAcervo() throws SQLException {
        // A consulta exibe todo o acervo e informa claramente a disponibilidade.
        List<Livro> lista = livros.listar();
        if (lista.isEmpty()) {
            System.out.println("\\nNenhum livro cadastrado no acervo.");
            return;
        }

        System.out.println("\\nACERVO COMPLETO");
        System.out.printf("%-6s | %-30s | %-24s | %-15s | %-5s | %-11s | %s%n",
                "Código", "Título", "Autor", "ISBN", "Ano", "Exemplares", "Situação");
        System.out.println("------------------------------------------------------------------------------------------------------------------");
        for (Livro l : lista) {
            int quantidade = l.getExemplaresDisponiveis();
            String situacao = quantidade > 0 ? "DISPONÍVEL" : "INDISPONÍVEL";
            System.out.printf("%-6s | %-30s | %-24s | %-15s | %-5s | %-11d | %s%n",
                    l.getIdLivro(), limitar(l.getTitulo(), 30), limitar(l.getNomeAutor(), 24),
                    l.getIsbn(), l.getAnoPublicacao(), quantidade, situacao);
        }
        System.out.println("\\nLegenda: DISPONÍVEL = possui exemplares para empréstimo; INDISPONÍVEL = nenhum exemplar disponível.");
    }

    private static void cadastrarLivro() throws SQLException, RegraNegocioException {
        List<Autor> lista = autores.listar();
        if (lista.isEmpty()) {
            System.out.println("Cadastre um autor antes de cadastrar um livro.");
            return;
        }
        System.out.println("\nAUTORES CADASTRADOS");
        for (Autor a : lista) System.out.printf("%d - %s (%s)%n", a.getIdAutor(), a.getNome(), a.getNacionalidade());
        int idAutor = lerInt("Código do autor: ");
        String titulo = lerTexto("Título: ");
        String isbn = lerTexto("ISBN: ");
        int ano = lerInt("Ano de publicação: ");
        int qtd = lerInt("Quantidade de exemplares: ");
        livros.cadastrar(idAutor, titulo, isbn, ano, qtd);
        System.out.println("Livro cadastrado com sucesso!");
    }

    private static void cadastrarAutor() throws SQLException, RegraNegocioException {
        String nome = lerTexto("Nome do autor: ");
        String nacionalidade = lerTexto("Nacionalidade: ");
        autores.cadastrar(nome, nacionalidade);
        System.out.println("Autor cadastrado com sucesso!");
    }

    private static void cadastrarLeitor() throws SQLException, RegraNegocioException {
        String nome = lerTexto("Nome do leitor: ");
        String cpf = lerTexto("CPF: ");
        String email = lerTexto("E-mail: ");
        leitores.cadastrar(nome, cpf, email);
        System.out.println("Leitor cadastrado com sucesso!");
    }

    private static void registrarEmprestimo() throws SQLException, RegraNegocioException {
        System.out.println("\nLEITORES CADASTRADOS");
        List<Leitor> lista = leitores.listar();
        if (lista.isEmpty()) {
            System.out.println("Nenhum leitor cadastrado.");
            return;
        }
        for (Leitor l : lista) System.out.printf("Código %d - %s | CPF %s%n", l.getIdLeitor(), l.getNome(), l.getCpfFormatado());
        String idLeitor = lerTexto("Código do leitor: ");
        String isbn = lerTexto("ISBN do livro: ");
        EmprestimoController.Previa previa = emprestimos.preparar(idLeitor, isbn);
        System.out.println("\nConfirme o empréstimo:");
        System.out.println("Leitor: " + previa.leitor().getNome());
        System.out.println("Livro: " + previa.livro().getTitulo());
        System.out.println("Devolver até: " + previa.dataPrevista());
        String confirma = lerTexto("Confirmar? (S/N): ");
        if (confirma.equalsIgnoreCase("S")) {
            emprestimos.confirmar(previa);
            System.out.println("Empréstimo registrado com sucesso!");
        } else {
            System.out.println("Empréstimo cancelado.");
        }
    }

    private static void registrarDevolucao() throws SQLException, RegraNegocioException {
        List<Emprestimo> lista = emprestimos.listar(true);
        if (lista.isEmpty()) {
            System.out.println("Não há empréstimos em aberto.");
            return;
        }
        imprimirEmprestimos(lista);
        int id = lerInt("Código do empréstimo para devolver: ");
        emprestimos.devolver(id);
        System.out.println("Devolução registrada com sucesso!");
    }

    private static void listarEmprestimos() throws SQLException {
        List<Emprestimo> lista = emprestimos.listar(true);
        if (lista.isEmpty()) {
            System.out.println("Não há empréstimos em aberto.");
            return;
        }
        imprimirEmprestimos(lista);
    }

    private static void imprimirEmprestimos(List<Emprestimo> lista) {
        System.out.println("\nEMPRÉSTIMOS EM ABERTO");
        System.out.printf("%-6s | %-26s | %-25s | %-12s | %-12s%n", "Código", "Livro", "Leitor", "Empréstimo", "Devolver até");
        System.out.println("---------------------------------------------------------------------------------------");
        for (Emprestimo e : lista) {
            System.out.printf("%-6s | %-26s | %-25s | %-12s | %-12s%s%n",
                    e.getIdEmprestimo(), limitar(e.getTituloLivro(), 26), limitar(e.getNomeLeitor(), 25),
                    e.getDtEmprestimo(), e.getDtPrevisaoDevolucao(), e.isAtrasado() ? " (ATRASADO)" : "");
        }
    }

    private static String lerTexto(String mensagem) {
        System.out.print(mensagem);
        return sc.nextLine().trim();
    }

    private static int lerInt(String mensagem) {
        while (true) {
            System.out.print(mensagem);
            String valor = sc.nextLine().trim();
            try {
                return Integer.parseInt(valor);
            } catch (NumberFormatException e) {
                System.out.println("Digite um número válido.");
            }
        }
    }

    private static String limitar(String texto, int tamanho) {
        if (texto == null) return "";
        return texto.length() <= tamanho ? texto : texto.substring(0, tamanho - 3) + "...";
    }
}
