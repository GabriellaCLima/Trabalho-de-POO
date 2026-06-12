package dao;

import model.Idosa;
import model.Vacina;
import util.DB;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class VacinaDAO {


    public void inserir(Vacina v) throws SQLException {
        String sql = "INSERT INTO vacina (idosa_id, identificacao, data_aplicacao) " +
                "VALUES (?, ?, ?)";

        try (Connection c = DB.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, v.getIdosa().getId());
            ps.setString(2, v.getIdentificacao());
            ps.setDate(3, Date.valueOf(v.getDataAplicacao()));

            ps.executeUpdate();

            // recupera o id gerado pelo banco
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    v.setId(keys.getInt(1));
                }
            }
        }
    }

    public void atualizar(Vacina v) throws SQLException {
        String sql = "UPDATE vacina SET " +
                "identificacao  = ?, " +
                "data_aplicacao = ? " +
                "WHERE id = ?";

        try (Connection c = DB.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setString(1, v.getIdentificacao());
            ps.setDate(2, Date.valueOf(v.getDataAplicacao()));
            ps.setInt(3, v.getId());

            ps.executeUpdate();
        }
    }


    public void deletar(int id) throws SQLException {
        String sql = "DELETE FROM vacina WHERE id = ?";

        try (Connection c = DB.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }


    public Vacina buscarPorId(int id) throws SQLException {
        String sql = "SELECT v.id, v.idosa_id, v.identificacao, v.data_aplicacao, " +
                "i.nome_completo, i.cpf, i.data_nascimento, " +
                "i.nome_mae, i.cartao_sus, i.data_entrada " +
                "FROM vacina v " +
                "JOIN idosa i ON i.id = v.idosa_id " +
                "WHERE v.id = ?";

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


    //  LISTAR POR IDOSA

    public List<Vacina> listarPorIdosa(int idosaId) throws SQLException {
        String sql = "SELECT v.id, v.idosa_id, v.identificacao, v.data_aplicacao, " +
                "i.nome_completo, i.cpf, i.data_nascimento, " +
                "i.nome_mae, i.cartao_sus, i.data_entrada " +
                "FROM vacina v " +
                "JOIN idosa i ON i.id = v.idosa_id " +
                "WHERE v.idosa_id = ? " +
                "ORDER BY v.data_aplicacao DESC";

        List<Vacina> out = new ArrayList<>();

        try (Connection c = DB.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setInt(1, idosaId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    out.add(mapear(rs));
                }
            }
        }
        return out;
    }
    //  LISTAR TODAS
    public List<Vacina> listarTodas() throws SQLException {
        String sql = "SELECT v.id, v.idosa_id, v.identificacao, v.data_aplicacao, " +
                "i.nome_completo, i.cpf, i.data_nascimento, " +
                "i.nome_mae, i.cartao_sus, i.data_entrada " +
                "FROM vacina v " +
                "JOIN idosa i ON i.id = v.idosa_id " +
                "ORDER BY i.nome_completo, v.data_aplicacao DESC";

        List<Vacina> out = new ArrayList<>();

        try (Connection c = DB.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                out.add(mapear(rs));
            }
        }
        return out;
    }

    //Retorna % de idosas que tomaram a vacina informada
    public double percentualVacinacao(String identificacaoVacina) throws SQLException {
        String sql =
                "SELECT " +
                        "  (COUNT(DISTINCT v.idosa_id) / " +
                        "   (SELECT COUNT(*) FROM idosa)) * 100 AS percentual " +
                        "FROM vacina v " +
                        "WHERE v.identificacao = ?";

        try (Connection c = DB.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setString(1, identificacaoVacina);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    double p = rs.getDouble("percentual");
                    return Double.isNaN(p) ? 0.0 : p;
                }
            }
        }
        return 0.0;
    }


    public List<String> listarIdentificacoesDistintas() throws SQLException {
        String sql = "SELECT DISTINCT identificacao FROM vacina ORDER BY identificacao";

        List<String> out = new ArrayList<>();

        try (Connection c = DB.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                out.add(rs.getString("identificacao"));
            }
        }
        return out;
    }


    private Vacina mapear(ResultSet rs) throws SQLException {

        //Idosa associada
        Idosa idosa = new Idosa();
        idosa.setId(rs.getInt("idosa_id"));
        idosa.setNomeCompleto(rs.getString("nome_completo"));
        idosa.setCpf(rs.getString("cpf"));
        idosa.setDataNascimento(rs.getDate("data_nascimento").toLocalDate());
        idosa.setNomeMae(rs.getString("nome_mae"));
        idosa.setCartaoSus(rs.getString("cartao_sus"));
        idosa.setDataEntrada(rs.getDate("data_entrada").toLocalDate());

        //Vacina
        Vacina v = new Vacina();
        v.setId(rs.getInt("id"));
        v.setIdosa(idosa);
        v.setIdentificacao(rs.getString("identificacao"));
        v.setDataAplicacao(rs.getDate("data_aplicacao").toLocalDate());

        return v;
    }
}