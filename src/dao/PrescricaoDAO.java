package dao;

import model.Idosa;
import model.Prescricao;
import util.DB;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class PrescricaoDAO {
    
    public void inserir(Prescricao p) throws SQLException {
        String sql = "INSERT INTO prescricao " +
                "(idosa_id, medicamento, dosagem, frequencia, " +
                " data_inicio, data_fim) " +
                "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection c = DB.getConnection();
             PreparedStatement ps = c.prepareStatement(sql,
                     Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, p.getIdosa().getId());
            ps.setString(2, p.getMedicamento());
            ps.setString(3, p.getDosagem());
            ps.setString(4, p.getFrequencia());
            ps.setDate(5, Date.valueOf(p.getDataInicio()));

            // data_fim pode ser null (uso contínuo)
            if (p.getDataFim() != null) {
                ps.setDate(6, Date.valueOf(p.getDataFim()));
            } else {
                ps.setNull(6, Types.DATE);
            }

            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    p.setId(keys.getInt(1));
                }
            }
        }
    }


    public void atualizar(Prescricao p) throws SQLException {
        String sql = "UPDATE prescricao SET " +
                "medicamento = ?, " +
                "dosagem     = ?, " +
                "frequencia  = ?, " +
                "data_inicio = ?, " +
                "data_fim    = ? " +
                "WHERE id = ?";

        try (Connection c = DB.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setString(1, p.getMedicamento());
            ps.setString(2, p.getDosagem());
            ps.setString(3, p.getFrequencia());
            ps.setDate(4, Date.valueOf(p.getDataInicio()));

            if (p.getDataFim() != null) {
                ps.setDate(5, Date.valueOf(p.getDataFim()));
            } else {
                ps.setNull(5, Types.DATE);
            }

            ps.setInt(6, p.getId());

            ps.executeUpdate();
        }
    }


    public void deletar(int id) throws SQLException {
        String sql = "DELETE FROM prescricao WHERE id = ?";

        try (Connection c = DB.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }


    public Prescricao buscarPorId(int id) throws SQLException {
        String sql = buildSelectBase() + " WHERE p.id = ?";

        try (Connection c = DB.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapear(rs);
            }
        }
        return null;
    }

    //  LISTAR POR IDOSA — todas as prescrições

    public List<Prescricao> listarPorIdosa(int idosaId) throws SQLException {
        String sql = buildSelectBase() +
                " WHERE p.idosa_id = ? " +
                " ORDER BY p.data_inicio DESC";

        List<Prescricao> out = new ArrayList<>();

        try (Connection c = DB.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setInt(1, idosaId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) out.add(mapear(rs));
            }
        }
        return out;
    }


    public List<Prescricao> listarAtivasHoje(int idosaId) throws SQLException {
        String sql = buildSelectBase() +
                " WHERE p.idosa_id = ? " +
                "   AND p.data_inicio <= CURDATE() " +
                "   AND (p.data_fim IS NULL OR p.data_fim >= CURDATE()) " +
                " ORDER BY p.medicamento";

        List<Prescricao> out = new ArrayList<>();

        try (Connection c = DB.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setInt(1, idosaId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) out.add(mapear(rs));
            }
        }
        return out;
    }


    //  LISTAR POR PERÍODO

    public List<Prescricao> listarPorPeriodo(int idosaId,
                                             LocalDate inicio,
                                             LocalDate fim) throws SQLException {
        String sql = buildSelectBase() +
                " WHERE p.idosa_id = ? " +
                "   AND p.data_inicio BETWEEN ? AND ? " +
                " ORDER BY p.data_inicio DESC";

        List<Prescricao> out = new ArrayList<>();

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


    public List<Prescricao> listarTodas() throws SQLException {
        String sql = buildSelectBase() +
                " ORDER BY i.nome_completo, p.data_inicio DESC";

        List<Prescricao> out = new ArrayList<>();

        try (Connection c = DB.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) out.add(mapear(rs));
        }
        return out;
    }


    private String buildSelectBase() {
        return "SELECT " +
                "  p.id, p.medicamento, p.dosagem, p.frequencia, " +
                "  p.data_inicio, p.data_fim, " +
                "  i.id AS idosa_id, i.nome_completo, i.cpf, " +
                "  i.data_nascimento, i.nome_mae, i.cartao_sus, i.data_entrada " +
                "FROM prescricao p " +
                "JOIN idosa i ON i.id = p.idosa_id";
    }


    private Prescricao mapear(ResultSet rs) throws SQLException {

        // dosa
        Idosa idosa = new Idosa();
        idosa.setId(rs.getInt("idosa_id"));
        idosa.setNomeCompleto(rs.getString("nome_completo"));
        idosa.setCpf(rs.getString("cpf"));
        idosa.setDataNascimento(rs.getDate("data_nascimento").toLocalDate());
        idosa.setNomeMae(rs.getString("nome_mae"));
        idosa.setCartaoSus(rs.getString("cartao_sus"));
        idosa.setDataEntrada(rs.getDate("data_entrada").toLocalDate());

        // Prescricao
        Prescricao p = new Prescricao();
        p.setId(rs.getInt("id"));
        p.setIdosa(idosa);
        p.setMedicamento(rs.getString("medicamento"));
        p.setDosagem(rs.getString("dosagem"));
        p.setFrequencia(rs.getString("frequencia"));
        p.setDataInicio(rs.getDate("data_inicio").toLocalDate());


        Date dataFim = rs.getDate("data_fim");
        p.setDataFim(dataFim != null ? dataFim.toLocalDate() : null);

        return p;
    }
}