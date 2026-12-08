package com.biblioteca.model;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import com.biblioteca.util.ConnectionFactory;

/** Acesso ao banco para a tabela TB_SB_LEITOR (CRUD). */
public class LeitorDAO {

    private Leitor mapear(ResultSet rs) throws SQLException {
        return new Leitor(rs.getInt("id_leitor"), rs.getString("nm_leitor"),
                          rs.getString("nr_cpf"), rs.getString("ds_email"));
    }

    public void salvar(Leitor leitor) throws SQLException {
        String sql = "INSERT INTO TB_SB_LEITOR (nm_leitor, nr_cpf, ds_email) VALUES (?, ?, ?)";
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, leitor.getNome());
            stmt.setString(2, leitor.getCpf());
            stmt.setString(3, leitor.getEmail());
            stmt.executeUpdate();
            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) leitor.setIdLeitor(rs.getInt(1));
            }
        }
    }

    public List<Leitor> listarTodos() throws SQLException {
        List<Leitor> lista = new ArrayList<>();
        String sql = "SELECT id_leitor, nm_leitor, nr_cpf, ds_email FROM TB_SB_LEITOR ORDER BY nm_leitor";
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) lista.add(mapear(rs));
        }
        return lista;
    }

    public Leitor buscarPorId(int id) throws SQLException {
        String sql = "SELECT id_leitor, nm_leitor, nr_cpf, ds_email FROM TB_SB_LEITOR WHERE id_leitor = ?";
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) return mapear(rs);
            }
        }
        return null;
    }

    public boolean existeCpf(String cpf, Integer ignorarId) throws SQLException {
        String sql = "SELECT 1 FROM TB_SB_LEITOR WHERE nr_cpf = ? AND id_leitor <> ?";
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, cpf);
            stmt.setInt(2, ignorarId == null ? 0 : ignorarId);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next();
            }
        }
    }

    public boolean atualizar(Leitor leitor) throws SQLException {
        String sql = "UPDATE TB_SB_LEITOR SET nm_leitor = ?, nr_cpf = ?, ds_email = ? WHERE id_leitor = ?";
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, leitor.getNome());
            stmt.setString(2, leitor.getCpf());
            stmt.setString(3, leitor.getEmail());
            stmt.setInt(4, leitor.getIdLeitor());
            return stmt.executeUpdate() > 0;
        }
    }

    public boolean excluir(int id) throws SQLException {
        String sql = "DELETE FROM TB_SB_LEITOR WHERE id_leitor = ?";
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;
        }
    }
}
