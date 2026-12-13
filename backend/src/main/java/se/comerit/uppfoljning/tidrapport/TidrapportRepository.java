package se.comerit.uppfoljning.tidrapport;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import se.comerit.uppfoljning.berakning.IsoVecka;
import se.comerit.uppfoljning.faktura.Fakturaunderlagsberakning.TimRad;

@Repository
public class TidrapportRepository {

    private final JdbcClient jdbc;

    public TidrapportRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    public List<Tidrapport> forUppdrag(long uppdragId) {
        return jdbc.sql("""
                        SELECT t.id, t.uppdrag_id, t.konsult_id, k.namn AS konsult_namn, t.ar, t.vecka, t.timmar
                        FROM tidrapport t JOIN konsult k ON k.id = t.konsult_id
                        WHERE t.uppdrag_id = :uppdragId
                        ORDER BY t.ar DESC, t.vecka DESC, k.namn""")
                .param("uppdragId", uppdragId)
                .query(Tidrapport.class).list();
    }

    /** Sparar timmar för konsult, uppdrag och vecka. Finns det redan en rad ersätts timmarna (antagande A2). */
    public long registrera(long uppdragId, long konsultId, IsoVecka vecka, BigDecimal timmar) {
        return jdbc.sql("""
                        INSERT INTO tidrapport (uppdrag_id, konsult_id, ar, vecka, timmar)
                        VALUES (:uppdragId, :konsultId, :ar, :vecka, :timmar)
                        ON CONFLICT (uppdrag_id, konsult_id, ar, vecka)
                        DO UPDATE SET timmar = EXCLUDED.timmar, registrerad = now()
                        RETURNING id""")
                .param("uppdragId", uppdragId)
                .param("konsultId", konsultId)
                .param("ar", vecka.ar())
                .param("vecka", vecka.vecka())
                .param("timmar", timmar)
                .query(Long.class).single();
    }

    public boolean taBort(long id) {
        return jdbc.sql("DELETE FROM tidrapport WHERE id = :id").param("id", id).update() > 0;
    }

    public List<TimRad> allaTimRader() {
        return jdbc.sql("""
                        SELECT t.uppdrag_id, t.konsult_id, k.namn, t.ar, t.vecka, t.timmar
                        FROM tidrapport t JOIN konsult k ON k.id = t.konsult_id""")
                .query((rs, rad) -> new TimRad(
                        rs.getLong("uppdrag_id"),
                        rs.getLong("konsult_id"),
                        rs.getString("namn"),
                        new IsoVecka(rs.getInt("ar"), rs.getInt("vecka")),
                        rs.getBigDecimal("timmar")))
                .list();
    }
}
