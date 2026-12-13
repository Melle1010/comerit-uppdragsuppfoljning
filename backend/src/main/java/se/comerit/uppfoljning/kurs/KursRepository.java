package se.comerit.uppfoljning.kurs;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import se.comerit.uppfoljning.berakning.Forbrukningsberakning;

@Repository
public class KursRepository {

    private static final String KURS_MED_FORBRUKNING = """
            SELECT k.id, k.uppdrag_id, k.namn, k.avtalade_timmar, k.timpris,
                   COALESCE(SUM(t.timmar), 0) AS forbrukade_timmar
            FROM kurs k
            LEFT JOIN tidrapport t ON t.kurs_id = k.id
            """;

    private final JdbcClient jdbc;

    public KursRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    public List<Kurs> alla() {
        return jdbc.sql(KURS_MED_FORBRUKNING + " GROUP BY k.id ORDER BY k.uppdrag_id, k.namn")
                .query((rs, rad) -> mappa(rs)).list();
    }

    public List<Kurs> forUppdrag(long uppdragId) {
        return jdbc.sql(KURS_MED_FORBRUKNING + " WHERE k.uppdrag_id = :id GROUP BY k.id ORDER BY k.namn")
                .param("id", uppdragId)
                .query((rs, rad) -> mappa(rs)).list();
    }

    public Optional<Kurs> hamta(long id) {
        return jdbc.sql(KURS_MED_FORBRUKNING + " WHERE k.id = :id GROUP BY k.id")
                .param("id", id)
                .query((rs, rad) -> mappa(rs)).optional();
    }

    public long skapa(long uppdragId, String namn, BigDecimal avtaladeTimmar, BigDecimal timpris) {
        return jdbc.sql("""
                        INSERT INTO kurs (uppdrag_id, namn, avtalade_timmar, timpris)
                        VALUES (:uppdragId, :namn, :avtaladeTimmar, :timpris)
                        RETURNING id""")
                .param("uppdragId", uppdragId)
                .param("namn", namn)
                .param("avtaladeTimmar", avtaladeTimmar)
                .param("timpris", timpris)
                .query(Long.class).single();
    }

    private static Kurs mappa(java.sql.ResultSet rs) throws java.sql.SQLException {
        BigDecimal timpris = rs.getBigDecimal("timpris");
        return new Kurs(
                rs.getLong("id"),
                rs.getLong("uppdrag_id"),
                rs.getString("namn"),
                timpris,
                Forbrukningsberakning.berakna(rs.getBigDecimal("avtalade_timmar"), rs.getBigDecimal("forbrukade_timmar"), timpris));
    }
}
