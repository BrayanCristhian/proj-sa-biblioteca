package com.biblioteca.controller;

import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.List;

import com.biblioteca.model.Autor;
import com.biblioteca.model.AutorDAO;
import com.biblioteca.util.RegraNegocioException;

/** Regras e validações de Autor. */
public class AutorController {
    private final AutorDAO dao = new AutorDAO();

    private void validar(String nome, String nacionalidade) throws RegraNegocioException {
        if (nome == null || nome.isBlank()) throw new RegraNegocioException("Informe o nome do autor.");
        if (nacionalidade == null || nacionalidade.isBlank()) throw new RegraNegocioException("Informe a nacionalidade.");
        if (nome.trim().length() > 80) throw new RegraNegocioException("Nome do autor: máximo de 80 caracteres.");
        if (nacionalidade.trim().length() > 40) throw new RegraNegocioException("Nacionalidade: máximo de 40 caracteres.");
    }

    public void cadastrar(String nome, String nacionalidade) throws SQLException, RegraNegocioException {
        validar(nome, nacionalidade);
        dao.salvar(new Autor(nome.trim(), nacionalidade.trim()));
    }

    public List<Autor> listar() throws SQLException {
        return dao.listarTodos();
    }

    public void atualizar(int id, String nome, String nacionalidade) throws SQLException, RegraNegocioException {
        validar(nome, nacionalidade);
        if (!dao.atualizar(new Autor(id, nome.trim(), nacionalidade.trim()))) {
            throw new RegraNegocioException("Autor não encontrado.");
        }
    }

    public void excluir(int id) throws SQLException, RegraNegocioException {
        try {
            if (!dao.excluir(id)) throw new RegraNegocioException("Autor não encontrado.");
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new RegraNegocioException("Não é possível excluir: o autor possui livros cadastrados.");
        }
    }
}
