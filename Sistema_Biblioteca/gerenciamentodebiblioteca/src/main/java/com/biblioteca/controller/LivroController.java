package com.biblioteca.controller;

import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.time.Year;
import java.util.List;

import com.biblioteca.model.EmprestimoDAO;
import com.biblioteca.model.Livro;
import com.biblioteca.model.LivroDAO;
import com.biblioteca.util.RegraNegocioException;
import com.biblioteca.util.Validador;

/** Regras e validações de Livro / acervo (UC01). */
public class LivroController {
    private final LivroDAO dao = new LivroDAO();
    private final EmprestimoDAO emprestimoDAO = new EmprestimoDAO();

    private Livro validar(Integer id, Integer idAutor, String titulo, String isbn, int ano, int exemplares)
            throws SQLException, RegraNegocioException {
        if (idAutor == null) throw new RegraNegocioException("Selecione o autor (cadastre-o antes, se necessário).");
        if (titulo == null || titulo.isBlank()) throw new RegraNegocioException("Informe o título.");
        if (titulo.trim().length() > 150) throw new RegraNegocioException("Título: máximo de 150 caracteres.");
        String isbnNorm = Validador.normalizarIsbn(isbn);
        if (!Validador.isbnValido(isbnNorm)) {
            throw new RegraNegocioException("ISBN inválido: use 13 dígitos (ou ISBN-10), com ou sem hífens.");
        }
        if (ano < 1000 || ano > Year.now().getValue()) {
            throw new RegraNegocioException("Ano de publicação inválido.");
        }
        if (exemplares < 0) throw new RegraNegocioException("A quantidade de exemplares não pode ser negativa.");
        // RN03 / RF03: ISBN único
        if (dao.existeIsbn(isbnNorm, id)) {
            throw new RegraNegocioException("Já existe um livro cadastrado com este ISBN (RN03).");
        }
        return new Livro(id, idAutor, null, titulo.trim(), isbnNorm, ano, exemplares);
    }

    public void cadastrar(Integer idAutor, String titulo, String isbn, int ano, int exemplares)
            throws SQLException, RegraNegocioException {
        try {
            dao.salvar(validar(null, idAutor, titulo, isbn, ano, exemplares));
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new RegraNegocioException("Já existe um livro cadastrado com este ISBN (RN03).");
        }
    }

    public List<Livro> listar() throws SQLException {
        return dao.listarTodos();
    }

    /** Consulta por título ou autor, correspondência parcial (RNF01). */
    public List<Livro> consultar(String termo) throws SQLException {
        return dao.buscar(termo);
    }

    public Livro buscarPorIsbn(String isbn) throws SQLException {
        return dao.buscarPorIsbn(Validador.normalizarIsbn(isbn));
    }

    public void atualizar(int id, Integer idAutor, String titulo, String isbn, int ano, int exemplares)
            throws SQLException, RegraNegocioException {
        try {
            if (!dao.atualizar(validar(id, idAutor, titulo, isbn, ano, exemplares))) {
                throw new RegraNegocioException("Livro não encontrado.");
            }
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new RegraNegocioException("Já existe um livro cadastrado com este ISBN (RN03).");
        }
    }

    public void excluir(int id) throws SQLException, RegraNegocioException {
        if (emprestimoDAO.existeParaLivro(id)) {
            throw new RegraNegocioException("Não é possível excluir: o livro possui empréstimos registrados.");
        }
        if (!dao.excluir(id)) throw new RegraNegocioException("Livro não encontrado.");
    }
}
