package com.biblioteca.model;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import com.biblioteca.util.ConnectionFactory;

/** Acesso ao banco para a tabela TB_SB_LIVRO (CRUD + consulta de acervo). */
public class LivroDAO {

    private static final String SELECT_BASE =
        "SELECT l.id_livro, l.id_autor, a.nm_autor, l.nm_titulo, l.nr_isbn, "
        + "l.nr_ano_publicacao, l.qt_exemplares_disponiveis "
        + "FROM TB_SB_LIVRO l JOIN TB_SB_AUTOR a ON a.id_autor = l.id_autor ";

    private Livro mapear(ResultSet rs) throws SQLException {
        return new Livro(rs.getInt("id_livro"), rs.getInt("id_autor"), rs.getString("nm_autor"),
                         rs.getString("nm_titulo"), rs.getString("nr_isbn"),
                         rs.getInt("nr_ano_publicacao"), rs.getInt("qt_exemplares_disponiveis"));
    }

    public void salvar(Livro livro) throws SQLException {
        String sql = "INSERT INTO TB_SB_LIVRO (id_autor, nm_titulo, nr_isbn, nr_ano_publicacao, "
                   + "qt_exemplares_disponiveis) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setInt(1, livro.getIdAutor());
            stmt.setString(2, livro.getTitulo());
            stmt.setString(3, livro.getIsbn());
            stmt.setInt(4, livro.getAnoPublicacao());
            stmt.setInt(5, livro.getExemplaresDisponiveis());
            stmt.executeUpdate();
            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) livro.setIdLivro(rs.getInt(1));
            }
        }
    }

    public List<Livro> listarTodos() throws SQLException {
        return buscar(null);
    }

    /**
     * Consulta de acervo por título OU nome do autor, com correspondência
     * parcial (LIKE) - RNF01. Termo vazio/nulo lista tudo.
     */
    public List<Livro> buscar(String termo) throws SQLException {
        List<Livro> lista = new ArrayList<>();
        boolean filtrar = termo != null && !termo.isBlank();
        String sql = SELECT_BASE + (filtrar ? "WHERE l.nm_titulo LIKE ? OR a.nm_autor LIKE ? " : "")
                   + "ORDER BY l.nm_titulo";
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            if (filtrar) {
                String like = "%" + termo.trim() + "%";
                stmt.setString(1, like);
                stmt.setString(2, like);
            }
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) lista.add(mapear(rs));
            }
        }
        return lista;
    }

    public Livro buscarPorIsbn(String isbn) throws SQLException {
        String sql = SELECT_BASE + "WHERE l.nr_isbn = ?";
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, isbn);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) return mapear(rs);
            }
        }
        return null;
    }

    /** RN03: verifica se já existe outro livro com o mesmo ISBN. */
    public boolean existeIsbn(String isbn, Integer ignorarId) throws SQLException {
        String sql = "SELECT 1 FROM TB_SB_LIVRO WHERE nr_isbn = ? AND id_livro <> ?";
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, isbn);
            stmt.setInt(2, ignorarId == null ? 0 : ignorarId);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next();
            }
        }
    }

    public boolean atualizar(Livro livro) throws SQLException {
        String sql = "UPDATE TB_SB_LIVRO SET id_autor = ?, nm_titulo = ?, nr_isbn = ?, "
                   + "nr_ano_publicacao = ?, qt_exemplares_disponiveis = ? WHERE id_livro = ?";
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, livro.getIdAutor());
            stmt.setString(2, livro.getTitulo());
            stmt.setString(3, livro.getIsbn());
            stmt.setInt(4, livro.getAnoPublicacao());
            stmt.setInt(5, livro.getExemplaresDisponiveis());
            stmt.setInt(6, livro.getIdLivro());
            return stmt.executeUpdate() > 0;
        }
    }

    public boolean excluir(int id) throws SQLException {
        String sql = "DELETE FROM TB_SB_LIVRO WHERE id_livro = ?";
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;
        }
    }
}
