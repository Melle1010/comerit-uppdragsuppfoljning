package se.comerit.uppfoljning.uppdrag;

import java.math.BigDecimal;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import se.comerit.uppfoljning.berakning.Forbrukningsberakning;

@Repository
public class UppdragRepository {

    private static final String UPPDRAG_MED_FORBRUKNING = """
            SELECT u.id, u.kund, u.namn, u.startdatum, u.slutdatum, u.avtalade_timmar, u.timpris,
                   COALESCE(SUM(t.timmar), 0) AS forbrukade_timmar
            FROM uppdrag u
            LEFT JOIN tidrapport t ON t.uppdrag_id = u.id
            """;

    private final JdbcClient jdbc;

    public UppdragRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    public List<Uppdrag> lista() {
        return jdbc.sql(UPPDRAG_MED_FORBRUKNING + " GROUP BY u.id ORDER BY u.kund, u.namn")
                .query(UppdragRepository::mappa).list();
    }

    public Optional<Uppdrag> hamta(long id) {
        return jdbc.sql(UPPDRAG_MED_FORBRUKNING + " WHERE u.id = :id GROUP BY u.id")
                .param("id", id)
                .query(UppdragRepository::mappa).optional();
    }

    public long skapa(UppdragController.NyttUppdrag nytt) {
        return jdbc.sql("""
                        INSERT INTO uppdrag (kund, namn, startdatum, slutdatum, avtalade_timmar, timpris)
                        VALUES (:kund, :namn, :startdatum, :slutdatum, :avtaladeTimmar, :timpris)
                        RETURNING id""")
                .param("kund", nytt.kund().strip())
                .param("namn", nytt.namn().strip())
                .param("startdatum", nytt.startdatum())
                .param("slutdatum", nytt.slutdatum())
                .param("avtaladeTimmar", nytt.avtaladeTimmar())
                .param("timpris", nytt.timpris())
                .query(Long.class).single();
    }

    private static Uppdrag mappa(ResultSet rs, int rad) throws SQLException {
        BigDecimal timpris = rs.getBigDecimal("timpris");
        return new Uppdrag(
                rs.getLong("id"),
                rs.getString("kund"),
                rs.getString("namn"),
                rs.getObject("startdatum", java.time.LocalDate.class),
                rs.getObject("slutdatum", java.time.LocalDate.class),
                timpris,
                Forbrukningsberakning.berakna(rs.getBigDecimal("avtalade_timmar"), rs.getBigDecimal("forbrukade_timmar"), timpris));
    }
}
