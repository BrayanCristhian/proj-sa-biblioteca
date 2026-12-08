package com.biblioteca.controller;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

import com.biblioteca.model.Emprestimo;
import com.biblioteca.model.EmprestimoDAO;
import com.biblioteca.model.Leitor;
import com.biblioteca.model.LeitorDAO;
import com.biblioteca.model.Livro;
import com.biblioteca.model.LivroDAO;
import com.biblioteca.util.RegraNegocioException;
import com.biblioteca.util.Validador;

/** Fluxo dos casos de uso UC03 (Realizar Empréstimo) e UC04 (Registrar Devolução). */
public class EmprestimoController {
    /** RN04 / RF04: prazo padrão de devolução. */
    public static final int PRAZO_DIAS = 14;

    private final EmprestimoDAO dao = new EmprestimoDAO();
    private final LeitorDAO leitorDAO = new LeitorDAO();
    private final LivroDAO livroDAO = new LivroDAO();

    /** Dados mostrados ao bibliotecário para confirmar o empréstimo. */
    public record Previa(Leitor leitor, Livro livro, LocalDate dataPrevista) {}

    /**
     * Passos 1 a 4 do UC03: localiza leitor e livro, valida RN05 e RN01 e calcula
     * a data prevista (RN04). Nada é gravado até o bibliotecário confirmar.
     */
    public Previa preparar(String codigoLeitor, String isbn) throws SQLException, RegraNegocioException {
        int idLeitor;
        try {
            idLeitor = Integer.parseInt(codigoLeitor.trim());
        } catch (NumberFormatException e) {
            throw new RegraNegocioException("Informe o código do leitor (número).");
        }
        String isbnNorm = Validador.normalizarIsbn(isbn);
        if (isbnNorm.isEmpty()) throw new RegraNegocioException("Informe o ISBN do livro.");

        Leitor leitor = leitorDAO.buscarPorId(idLeitor);
        if (leitor == null) throw new RegraNegocioException("Leitor não cadastrado.");
        Livro livro = livroDAO.buscarPorIsbn(isbnNorm);
        if (livro == null) throw new RegraNegocioException("Nenhum livro encontrado com este ISBN.");

        if (dao.leitorJaPossuiLivro(idLeitor, livro.getIdLivro())) {
            throw new RegraNegocioException("Este leitor já está com um exemplar deste livro (RN05).");
        }
        if (livro.getExemplaresDisponiveis() <= 0) {
            throw new RegraNegocioException("Não há exemplares disponíveis deste livro (RN01).");
        }
        return new Previa(leitor, livro, LocalDate.now().plusDays(PRAZO_DIAS));
    }

    /** Passo 5 do UC03: grava o empréstimo e baixa 1 exemplar (revalida tudo na transação). */
    public void confirmar(Previa previa) throws SQLException, RegraNegocioException {
        Emprestimo e = new Emprestimo();
        e.setIdLeitor(previa.leitor().getIdLeitor());
        e.setIdLivro(previa.livro().getIdLivro());
        e.setDtEmprestimo(LocalDate.now());
        e.setDtPrevisaoDevolucao(previa.dataPrevista());
        dao.realizar(e);
    }

    public List<Emprestimo> listar(boolean apenasEmAberto) throws SQLException {
        return dao.listar(apenasEmAberto);
    }

    /** UC04: registra a devolução e devolve 1 exemplar ao acervo (RN02). */
    public void devolver(int idEmprestimo) throws SQLException, RegraNegocioException {
        dao.devolver(idEmprestimo, LocalDate.now());
    }
}
