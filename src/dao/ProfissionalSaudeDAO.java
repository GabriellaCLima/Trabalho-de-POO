package dao;

import model.ProfissionalSaude;
import util.DB;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ProfissionalSaudeDAO {
    public void inserir(ProfissionalSaude p) throws SQLException {
        String sql = "INSERT INTO profissional_saude " +
                "(nome, especialidade, registro) " +
                "VALUES (?, ?, ?)";

        try (Connection c = DB.getConnection();
             PreparedStatement ps = c.prepareStatement(sql,
                     Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, p.getNome());
            ps.setString(2, p.getEspecialidade());
            ps.setString(3, p.getRegistro());

            ps.executeUpdate();

            // recupera o id gerado pelo banco
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    p.setId(keys.getInt(1));
                }
            }
        }
    }

    public void atualizar(ProfissionalSaude p) throws SQLException {
        String sql = "UPDATE profissional_saude SET " +
                "nome          = ?, " +
                "especialidade = ?, " +
                "registro      = ? " +
                "WHERE id = ?";

        try (Connection c = DB.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setString(1, p.getNome());
            ps.setString(2, p.getEspecialidade());
            ps.setString(3, p.getRegistro());
            ps.setInt(4, p.getId());

            ps.executeUpdate();
        }
    }


    public void deletar(int id) throws SQLException {
        String sql = "DELETE FROM profissional_saude WHERE id = ?";

        try (Connection c = DB.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    public ProfissionalSaude buscarPorId(int id) throws SQLException {
        String sql = "SELECT id, nome, especialidade, registro " +
                "FROM profissional_saude WHERE id = ?";

        try (Connection c = DB.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapear(rs);
                }
            }
        }
        return null;
    }


    public List<ProfissionalSaude> listarTodos() throws SQLException {
        String sql = "SELECT id, nome, especialidade, registro " +
                "FROM profissional_saude " +
                "ORDER BY nome";

        List<ProfissionalSaude> out = new ArrayList<>();

        try (Connection c = DB.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                out.add(mapear(rs));
            }
        }
        return out;
    }


    public List<ProfissionalSaude> buscarPorNome(String nome) throws SQLException {
        String sql = "SELECT id, nome, especialidade, registro " +
                "FROM profissional_saude " +
                "WHERE nome LIKE ? " +
                "ORDER BY nome";

        List<ProfissionalSaude> out = new ArrayList<>();

        try (Connection c = DB.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setString(1, "%" + nome + "%");

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    out.add(mapear(rs));
                }
            }
        }
        return out;
    }

    private ProfissionalSaude mapear(ResultSet rs) throws SQLException {
        ProfissionalSaude p = new ProfissionalSaude();
        p.setId(rs.getInt("id"));
        p.setNome(rs.getString("nome"));
        p.setEspecialidade(rs.getString("especialidade"));
        p.setRegistro(rs.getString("registro"));
        return p;
    }
}