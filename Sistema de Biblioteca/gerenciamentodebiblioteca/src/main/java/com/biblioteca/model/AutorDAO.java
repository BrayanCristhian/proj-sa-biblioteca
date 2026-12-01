package com.biblioteca.model;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import com.biblioteca.util.ConnectionFactory;

/** Acesso ao banco para a tabela TB_SB_AUTOR (CRUD). */
public class AutorDAO {

    public void salvar(Autor autor) throws SQLException {
        String sql = "INSERT INTO TB_SB_AUTOR (nm_autor, ds_nacionalidade) VALUES (?, ?)";
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, autor.getNome());
            stmt.setString(2, autor.getNacionalidade());
            stmt.executeUpdate();
            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) autor.setIdAutor(rs.getInt(1));
            }
        }
    }

    public List<Autor> listarTodos() throws SQLException {
        List<Autor> lista = new ArrayList<>();
        String sql = "SELECT id_autor, nm_autor, ds_nacionalidade FROM TB_SB_AUTOR ORDER BY nm_autor";
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                lista.add(new Autor(rs.getInt("id_autor"), rs.getString("nm_autor"), rs.getString("ds_nacionalidade")));
            }
        }
        return lista;
    }

    public boolean atualizar(Autor autor) throws SQLException {
        String sql = "UPDATE TB_SB_AUTOR SET nm_autor = ?, ds_nacionalidade = ? WHERE id_autor = ?";
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, autor.getNome());
            stmt.setString(2, autor.getNacionalidade());
            stmt.setInt(3, autor.getIdAutor());
            return stmt.executeUpdate() > 0;
        }
    }

    public boolean excluir(int id) throws SQLException {
        String sql = "DELETE FROM TB_SB_AUTOR WHERE id_autor = ?";
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;
        }
    }
}
