package com.biblioteca.controller;

import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.List;

import com.biblioteca.model.EmprestimoDAO;
import com.biblioteca.model.Leitor;
import com.biblioteca.model.LeitorDAO;
import com.biblioteca.util.RegraNegocioException;
import com.biblioteca.util.Validador;

/** Regras e validações de Leitor (UC02). */
public class LeitorController {
    private final LeitorDAO dao = new LeitorDAO();
    private final EmprestimoDAO emprestimoDAO = new EmprestimoDAO();

    private Leitor validar(Integer id, String nome, String cpf, String email) throws SQLException, RegraNegocioException {
        if (nome == null || nome.isBlank()) throw new RegraNegocioException("Informe o nome do leitor.");
        if (nome.trim().length() > 80) throw new RegraNegocioException("Nome: máximo de 80 caracteres.");
        if (!Validador.cpfValido(cpf)) throw new RegraNegocioException("CPF inválido.");
        if (!Validador.emailValido(email == null ? null : email.trim())) throw new RegraNegocioException("E-mail inválido.");
        String cpfLimpo = Validador.somenteDigitos(cpf);
        if (dao.existeCpf(cpfLimpo, id)) throw new RegraNegocioException("Já existe um leitor com este CPF.");
        return new Leitor(id, nome.trim(), cpfLimpo, email.trim());
    }

    public void cadastrar(String nome, String cpf, String email) throws SQLException, RegraNegocioException {
        try {
            dao.salvar(validar(null, nome, cpf, email));
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new RegraNegocioException("CPF ou e-mail já cadastrado para outro leitor.");
        }
    }

    public List<Leitor> listar() throws SQLException {
        return dao.listarTodos();
    }

    public Leitor buscarPorId(int id) throws SQLException {
        return dao.buscarPorId(id);
    }

    public void atualizar(int id, String nome, String cpf, String email) throws SQLException, RegraNegocioException {
        try {
            if (!dao.atualizar(validar(id, nome, cpf, email))) throw new RegraNegocioException("Leitor não encontrado.");
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new RegraNegocioException("CPF ou e-mail já cadastrado para outro leitor.");
        }
    }

    public void excluir(int id) throws SQLException, RegraNegocioException {
        if (emprestimoDAO.existeParaLeitor(id)) {
            throw new RegraNegocioException("Não é possível excluir: o leitor possui empréstimos registrados.");
        }
        if (!dao.excluir(id)) throw new RegraNegocioException("Leitor não encontrado.");
    }
}
