package dao;

import model.EventoSentinela;
import model.EventoSentinelaTipo;
import model.Idosa;
import util.DB;

import java.sql.*;
import java.time.LocalDate;

public class EventoSentinelaDAO {

    public void inserir(EventoSentinela ev) throws SQLException {
        String sql = "INSERT INTO evento_sentinela (idosa_id, tipo, data_evento) VALUES (?, ?, ?)";
        try (Connection c = DB.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setInt(1, ev.getIdosa().getId());
            ps.setString(2, ev.getTipo().name()); // salva enum pelo name()
            ps.setDate(3, Date.valueOf(ev.getDataEvento()));
            ps.executeUpdate();
        }
    }

    /**
     * Percentual geral (B): % de idosas com >= 1 incidente no período.
     */
    public double percentualIdosasComIncidenteGeral(LocalDate inicio, LocalDate fim) throws SQLException {
        String sql =
                "SELECT " +
                        "  (COUNT(DISTINCT CASE WHEN e.id IS NOT NULL THEN e.idosa_id END) / " +
                        "   (SELECT COUNT(*) FROM idosa)) * 100 AS percentual " +
                        "FROM idosa i " +
                        "LEFT JOIN evento_sentinela e " +
                        "  ON e.idosa_id = i.id " +
                        " AND e.data_evento BETWEEN ? AND ?";

        try (Connection c = DB.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setDate(1, Date.valueOf(inicio));
            ps.setDate(2, Date.valueOf(fim));

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    double p = rs.getDouble("percentual");
                    if (Double.isNaN(p)) return 0.0;
                    return p;
                }
            }
        }
        return 0.0;
    }
}