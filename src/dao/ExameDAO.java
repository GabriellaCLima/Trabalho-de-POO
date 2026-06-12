package dao;

import model.Exame;
import model.Idosa;
import util.DB;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ExameDAO {

    public void inserir(Exame e) throws SQLException {
        String sql = "INSERT INTO exame " +
                "(idosa_id, descricao, data_solicitacao, " +
                " data_resultado, resultado) " +
                "VALUES (?, ?, ?, ?, ?)";

        try (Connection c = DB.getConnection();
             PreparedStatement ps = c.prepareStatement(sql,
                     Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, e.getIdosa().getId());
            ps.setString(2, e.getDescricao());
            ps.setDate(3, Date.valueOf(e.getDataSolicitacao()));

            // data_resultado e resultado podem ser null
            if (e.getDataResultado() != null) {
                ps.setDate(4, Date.valueOf(e.getDataResultado()));
            } else {
                ps.setNull(4, Types.DATE);
            }

            if (e.getResultado() != null && !e.getResultado().isBlank()) {
                ps.setString(5, e.getResultado());
            } else {
                ps.setNull(5, Types.VARCHAR);
            }

            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    e.setId(keys.getInt(1));
                }
            }
        }
    }


    public void atualizar(Exame e) throws SQLException {
        String sql = "UPDATE exame SET " +
                "descricao        = ?, " +
                "data_solicitacao = ?, " +
                "data_resultado   = ?, " +
                "resultado        = ? " +
                "WHERE id = ?";

        try (Connection c = DB.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setString(1, e.getDescricao());
            ps.setDate(2, Date.valueOf(e.getDataSolicitacao()));

            if (e.getDataResultado() != null) {
                ps.setDate(3, Date.valueOf(e.getDataResultado()));
            } else {
                ps.setNull(3, Types.DATE);
            }

            if (e.getResultado() != null && !e.getResultado().isBlank()) {
                ps.setString(4, e.getResultado());
            } else {
                ps.setNull(4, Types.VARCHAR);
            }

            ps.setInt(5, e.getId());

            ps.executeUpdate();
        }
    }


    public void vincularResultado(int exameId, LocalDate dataResultado, String resultado) throws SQLException {
        String sql = "UPDATE exame SET " +
                "data_resultado = ?, " +
                "resultado      = ? " +
                "WHERE id = ?";

        try (Connection c = DB.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setDate(1, Date.valueOf(dataResultado));
            ps.setString(2, resultado);
            ps.setInt(3, exameId);

            ps.executeUpdate();
        }
    }

    public void deletar(int id) throws SQLException {
        String sql = "DELETE FROM exame WHERE id = ?";

        try (Connection c = DB.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    public Exame buscarPorId(int id) throws SQLException {
        String sql = buildSelectBase() + " WHERE e.id = ?";

        try (Connection c = DB.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapear(rs);
            }
        }
        return null;
    }

    //  LISTAR POR IDOSA — todos os exames

    public List<Exame> listarPorIdosa(int idosaId) throws SQLException {
        String sql = buildSelectBase() +
                " WHERE e.idosa_id = ? " +
                " ORDER BY e.data_solicitacao DESC";

        List<Exame> out = new ArrayList<>();

        try (Connection c = DB.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setInt(1, idosaId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) out.add(mapear(rs));
            }
        }
        return out;
    }


    public List<Exame> listarPendentes(int idosaId) throws SQLException {
        String sql = buildSelectBase() +
                " WHERE e.idosa_id = ? " +
                "   AND e.data_resultado IS NULL " +
                " ORDER BY e.data_solicitacao DESC";

        List<Exame> out = new ArrayList<>();

        try (Connection c = DB.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setInt(1, idosaId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) out.add(mapear(rs));
            }
        }
        return out;
    }


    public List<Exame> listarPorPeriodo(int idosaId,
                                        LocalDate inicio,
                                        LocalDate fim) throws SQLException {
        String sql = buildSelectBase() +
                " WHERE e.idosa_id = ? " +
                "   AND e.data_solicitacao BETWEEN ? AND ? " +
                " ORDER BY e.data_solicitacao DESC";

        List<Exame> out = new ArrayList<>();

        try (Connection c = DB.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setInt(1, idosaId);
            ps.setDate(2, Date.valueOf(inicio));
            ps.setDate(3, Date.valueOf(fim));

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) out.add(mapear(rs));
            }
        }
        return out;
    }


    public List<Exame> listarTodos() throws SQLException {
        String sql = buildSelectBase() +
                " ORDER BY i.nome_completo, e.data_solicitacao DESC";

        List<Exame> out = new ArrayList<>();

        try (Connection c = DB.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) out.add(mapear(rs));
        }
        return out;
    }

    private String buildSelectBase() {
        return "SELECT " +
                "  e.id, e.descricao, e.data_solicitacao, " +
                "  e.data_resultado, e.resultado, " +
                "  i.id AS idosa_id, i.nome_completo, i.cpf, " +
                "  i.data_nascimento, i.nome_mae, i.cartao_sus, i.data_entrada " +
                "FROM exame e " +
                "JOIN idosa i ON i.id = e.idosa_id";
    }

    private Exame mapear(ResultSet rs) throws SQLException {

        // Idosa
        Idosa idosa = new Idosa();
        idosa.setId(rs.getInt("idosa_id"));
        idosa.setNomeCompleto(rs.getString("nome_completo"));
        idosa.setCpf(rs.getString("cpf"));
        idosa.setDataNascimento(rs.getDate("data_nascimento").toLocalDate());
        idosa.setNomeMae(rs.getString("nome_mae"));
        idosa.setCartaoSus(rs.getString("cartao_sus"));
        idosa.setDataEntrada(rs.getDate("data_entrada").toLocalDate());

        // Exame
        Exame e = new Exame();
        e.setId(rs.getInt("id"));
        e.setIdosa(idosa);
        e.setDescricao(rs.getString("descricao"));
        e.setDataSolicitacao(rs.getDate("data_solicitacao").toLocalDate());

        // data_resultado e resultado
        Date dataResultado = rs.getDate("data_resultado");
        e.setDataResultado(dataResultado != null ? dataResultado.toLocalDate() : null);
        e.setResultado(rs.getString("resultado"));

        return e;
    }
}