package dao;

import model.Idosa;
import util.DB;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class IdosaDAO {

    public List<Idosa> listarTodas() throws SQLException {
        String sql = "SELECT id, nome_completo, cpf, data_nascimento, nome_mae, cartao_sus, data_entrada FROM idosa ORDER BY nome_completo";
        List<Idosa> out = new ArrayList<>();

        try (Connection c = DB.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Idosa i = new Idosa();
                i.setId(rs.getInt("id"));
                i.setNomeCompleto(rs.getString("nome_completo"));
                i.setCpf(rs.getString("cpf"));
                i.setDataNascimento(rs.getDate("data_nascimento").toLocalDate());
                i.setNomeMae(rs.getString("nome_mae"));
                i.setCartaoSus(rs.getString("cartao_sus"));
                i.setDataEntrada(rs.getDate("data_entrada").toLocalDate());
                out.add(i);
            }
        }
        return out;
    }
}