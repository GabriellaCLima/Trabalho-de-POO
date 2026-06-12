package dao;

import model.Idosa;
import model.Prontuario;
import util.DB;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ProntuarioDAO {
    public void inserir(Prontuario p) throws SQLException {
        String sql = "INSERT INTO prontuario (idosa_id, historico_internacoes) " +
                "VALUES (?, ?)";

        try (Connection c = DB.getConnection();
             PreparedStatement ps = c.prepareStatement(sql,
                     Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, p.getIdosa().getId());

            if (p.getHistoricoInternacoes() != null
                    && !p.getHistoricoInternacoes().isBlank()) {
                ps.setString(2, p.getHistoricoInternacoes());
            } else {
                ps.setNull(2, Types.VARCHAR);
            }

            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    p.setId(keys.getInt(1));
                }
            }
        }
    }

    //  ATUALIZAR — atualiza apenas o histórico de internações

    public void atualizar(Prontuario p) throws SQLException {
        String sql = "UPDATE prontuario SET " +
                "historico_internacoes = ? " +
                "WHERE id = ?";

        try (Connection c = DB.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            if (p.getHistoricoInternacoes() != null
                    && !p.getHistoricoInternacoes().isBlank()) {
                ps.setString(1, p.getHistoricoInternacoes());
            } else {
                ps.setNull(1, Types.VARCHAR);
            }

            ps.setInt(2, p.getId());
            ps.executeUpdate();
        }
    }


    public void deletar(int id) throws SQLException {
        String sql = "DELETE FROM prontuario WHERE id = ?";

        try (Connection c = DB.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    //  BUSCAR POR IDOSA — retorna prontuário base

    public Prontuario buscarPorIdosa(int idosaId) throws SQLException {
        String sql = "SELECT pr.id, pr.historico_internacoes, " +
                "i.id AS idosa_id, i.nome_completo, i.cpf, " +
                "i.data_nascimento, i.nome_mae, i.cartao_sus, i.data_entrada " +
                "FROM prontuario pr " +
                "JOIN idosa i ON i.id = pr.idosa_id " +
                "WHERE pr.idosa_id = ?";

        try (Connection c = DB.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setInt(1, idosaId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapear(rs);
            }
        }
        return null;
    }

    // BUSCAR COMPLETO — prontuário + todas as listas associadas

    public Prontuario buscarCompleto(int idosaId) throws SQLException {

        Prontuario prontuario = buscarPorIdosa(idosaId);

        // se não existir prontuário, cria automaticamente
        if (prontuario == null) {
            Idosa idosa = new IdosaDAO().buscarPorId(idosaId);
            if (idosa == null) return null;

            prontuario = new Prontuario();
            prontuario.setIdosa(idosa);
            inserir(prontuario);
        }

        // carrega todas as listas associadas
        prontuario.setConsultas(
                new ConsultaDAO().listarPorIdosa(idosaId)
        );
        prontuario.setPrescricoes(
                new PrescricaoDAO().listarPorIdosa(idosaId)
        );
        prontuario.setExames(
                new ExameDAO().listarPorIdosa(idosaId)
        );
        prontuario.setVacinas(
                new VacinaDAO().listarPorIdosa(idosaId)
        );

        return prontuario;
    }

    // retorna prontuários base (sem listas)

    public List<Prontuario> listarTodos() throws SQLException {
        String sql = "SELECT pr.id, pr.historico_internacoes, " +
                "i.id AS idosa_id, i.nome_completo, i.cpf, " +
                "i.data_nascimento, i.nome_mae, i.cartao_sus, i.data_entrada " +
                "FROM prontuario pr " +
                "JOIN idosa i ON i.id = pr.idosa_id " +
                "ORDER BY i.nome_completo";

        List<Prontuario> out = new ArrayList<>();

        try (Connection c = DB.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) out.add(mapear(rs));
        }
        return out;
    }


    private Prontuario mapear(ResultSet rs) throws SQLException {

        // monta Idosa
        Idosa idosa = new Idosa();
        idosa.setId(rs.getInt("idosa_id"));
        idosa.setNomeCompleto(rs.getString("nome_completo"));
        idosa.setCpf(rs.getString("cpf"));
        idosa.setDataNascimento(rs.getDate("data_nascimento").toLocalDate());
        idosa.setNomeMae(rs.getString("nome_mae"));
        idosa.setCartaoSus(rs.getString("cartao_sus"));
        idosa.setDataEntrada(rs.getDate("data_entrada").toLocalDate());

        // monta Prontuario
        Prontuario p = new Prontuario();
        p.setId(rs.getInt("id"));
        p.setIdosa(idosa);
        p.setHistoricoInternacoes(rs.getString("historico_internacoes"));

        return p;
    }
}