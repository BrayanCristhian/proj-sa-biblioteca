package com.biblioteca.model;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import com.biblioteca.util.ConnectionFactory;
import com.biblioteca.util.RegraNegocioException;

/**
 * Acesso ao banco para TB_SB_EMPRESTIMO.
 * Empréstimo e devolução alteram duas tabelas (empréstimo + estoque do livro),
 * por isso rodam dentro de uma TRANSAÇÃO: ou grava tudo, ou nada.
 */
public class EmprestimoDAO {

    private static final String SELECT_BASE =
        "SELECT e.id_emprestimo, e.id_livro, e.id_leitor, l.nm_titulo, lt.nm_leitor, "
        + "e.dt_emprestimo, e.dt_previsao_devolucao, e.dt_devolucao, e.fl_devolvido "
        + "FROM TB_SB_EMPRESTIMO e "
        + "JOIN TB_SB_LIVRO l ON l.id_livro = e.id_livro "
        + "JOIN TB_SB_LEITOR lt ON lt.id_leitor = e.id_leitor ";

    private Emprestimo mapear(ResultSet rs) throws SQLException {
        Emprestimo e = new Emprestimo();
        e.setIdEmprestimo(rs.getInt("id_emprestimo"));
        e.setIdLivro(rs.getInt("id_livro"));
        e.setIdLeitor(rs.getInt("id_leitor"));
        e.setTituloLivro(rs.getString("nm_titulo"));
        e.setNomeLeitor(rs.getString("nm_leitor"));
        e.setDtEmprestimo(rs.getObject("dt_emprestimo", LocalDate.class));
        e.setDtPrevisaoDevolucao(rs.getObject("dt_previsao_devolucao", LocalDate.class));
        e.setDtDevolucao(rs.getObject("dt_devolucao", LocalDate.class));
        e.setDevolvido(rs.getBoolean("fl_devolvido"));
        return e;
    }

    public List<Emprestimo> listar(boolean apenasEmAberto) throws SQLException {
        List<Emprestimo> lista = new ArrayList<>();
        String sql = SELECT_BASE + (apenasEmAberto ? "WHERE e.fl_devolvido = FALSE " : "")
                   + "ORDER BY e.fl_devolvido, e.dt_previsao_devolucao, e.id_emprestimo";
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) lista.add(mapear(rs));
        }
        return lista;
    }

    /** RN05: o leitor já tem este livro emprestado e ainda não devolveu? */
    public boolean leitorJaPossuiLivro(int idLeitor, int idLivro) throws SQLException {
        String sql = "SELECT 1 FROM TB_SB_EMPRESTIMO WHERE id_leitor = ? AND id_livro = ? AND fl_devolvido = FALSE";
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, idLeitor);
            stmt.setInt(2, idLivro);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next();
            }
        }
    }

    /** Há empréstimos (abertos ou históricos) para este livro? Usado ao excluir. */
    public boolean existeParaLivro(int idLivro) throws SQLException {
        return existe("SELECT 1 FROM TB_SB_EMPRESTIMO WHERE id_livro = ?", idLivro);
    }

    public boolean existeParaLeitor(int idLeitor) throws SQLException {
        return existe("SELECT 1 FROM TB_SB_EMPRESTIMO WHERE id_leitor = ?", idLeitor);
    }

    private boolean existe(String sql, int id) throws SQLException {
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next();
            }
        }
    }

    /**
     * Realiza o empréstimo (UC03) em uma transação:
     * RN01 (há exemplar?), RN05 (leitor já tem o livro?), grava o empréstimo e
     * RN02 (diminui 1 exemplar). O SELECT ... FOR UPDATE trava a linha do livro
     * para dois balcões não emprestarem o último exemplar ao mesmo tempo.
     */
    public void realizar(Emprestimo emp) throws SQLException, RegraNegocioException {
        try (Connection conn = ConnectionFactory.getConnection()) {
            conn.setAutoCommit(false);
            try {
                int disponiveis;
                try (PreparedStatement st = conn.prepareStatement(
                        "SELECT qt_exemplares_disponiveis FROM TB_SB_LIVRO WHERE id_livro = ? FOR UPDATE")) {
                    st.setInt(1, emp.getIdLivro());
                    try (ResultSet rs = st.executeQuery()) {
                        if (!rs.next()) throw new RegraNegocioException("Livro não encontrado.");
                        disponiveis = rs.getInt(1);
                    }
                }
                if (disponiveis <= 0) {
                    throw new RegraNegocioException("Não há exemplares disponíveis deste livro (RN01).");
                }

                try (PreparedStatement st = conn.prepareStatement(
                        "SELECT 1 FROM TB_SB_EMPRESTIMO WHERE id_leitor = ? AND id_livro = ? AND fl_devolvido = FALSE")) {
                    st.setInt(1, emp.getIdLeitor());
                    st.setInt(2, emp.getIdLivro());
                    try (ResultSet rs = st.executeQuery()) {
                        if (rs.next()) {
                            throw new RegraNegocioException(
                                "Este leitor já está com um exemplar deste livro e ainda não devolveu (RN05).");
                        }
                    }
                }

                try (PreparedStatement st = conn.prepareStatement(
                        "INSERT INTO TB_SB_EMPRESTIMO (id_livro, id_leitor, dt_emprestimo, dt_previsao_devolucao) "
                        + "VALUES (?, ?, ?, ?)", Statement.RETURN_GENERATED_KEYS)) {
                    st.setInt(1, emp.getIdLivro());
                    st.setInt(2, emp.getIdLeitor());
                    st.setObject(3, emp.getDtEmprestimo());
                    st.setObject(4, emp.getDtPrevisaoDevolucao());
                    st.executeUpdate();
                    try (ResultSet rs = st.getGeneratedKeys()) {
                        if (rs.next()) emp.setIdEmprestimo(rs.getInt(1));
                    }
                }

                try (PreparedStatement st = conn.prepareStatement(
                        "UPDATE TB_SB_LIVRO SET qt_exemplares_disponiveis = qt_exemplares_disponiveis - 1 "
                        + "WHERE id_livro = ?")) {
                    st.setInt(1, emp.getIdLivro());
                    st.executeUpdate();
                }
                conn.commit();
            } catch (SQLException | RegraNegocioException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    /**
     * Registra a devolução (UC04) em uma transação: marca o empréstimo como
     * devolvido e devolve 1 exemplar ao acervo (RN02).
     */
    public void devolver(int idEmprestimo, LocalDate dataDevolucao) throws SQLException, RegraNegocioException {
        try (Connection conn = ConnectionFactory.getConnection()) {
            conn.setAutoCommit(false);
            try {
                int idLivro;
                try (PreparedStatement st = conn.prepareStatement(
                        "SELECT id_livro, fl_devolvido FROM TB_SB_EMPRESTIMO WHERE id_emprestimo = ? FOR UPDATE")) {
                    st.setInt(1, idEmprestimo);
                    try (ResultSet rs = st.executeQuery()) {
                        if (!rs.next()) throw new RegraNegocioException("Empréstimo não encontrado.");
                        if (rs.getBoolean("fl_devolvido")) {
                            throw new RegraNegocioException("Este empréstimo já foi devolvido.");
                        }
                        idLivro = rs.getInt("id_livro");
                    }
                }

                try (PreparedStatement st = conn.prepareStatement(
                        "UPDATE TB_SB_EMPRESTIMO SET fl_devolvido = TRUE, dt_devolucao = ? WHERE id_emprestimo = ?")) {
                    st.setObject(1, dataDevolucao);
                    st.setInt(2, idEmprestimo);
                    st.executeUpdate();
                }
                try (PreparedStatement st = conn.prepareStatement(
                        "UPDATE TB_SB_LIVRO SET qt_exemplares_disponiveis = qt_exemplares_disponiveis + 1 "
                        + "WHERE id_livro = ?")) {
                    st.setInt(1, idLivro);
                    st.executeUpdate();
                }
                conn.commit();
            } catch (SQLException | RegraNegocioException e) {
                conn.rollback();
                throw e;
            }
        }
    }
}
