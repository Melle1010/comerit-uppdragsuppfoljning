package se.comerit.uppfoljning;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.util.List;

import javax.sql.DataSource;

import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

/**
 * Kravändringen 7 dec: befintliga timmar ska flyttas till rätt kurs utan att försvinna eller dubbleras.
 * Testet kör migreringarna fram till version 2 (gamla modellen med exempeldata), lägger till fler
 * timmar, kör V3 och jämför rad för rad.
 */
@Testcontainers
class KursmigreringTest {

    @Container
    static final PostgreSQLContainer POSTGRES = new PostgreSQLContainer("postgres:17-alpine");

    /** En tidrapport i en form som går att jämföra före och efter migreringen. */
    record Rad(long tidrapportId, long uppdragId, long konsultId, int ar, int vecka, BigDecimal timmar) {
    }

    private DataSource dataSource;
    private JdbcClient jdbc;

    @BeforeEach
    void tomDatabas() {
        dataSource = new DriverManagerDataSource(POSTGRES.getJdbcUrl(), POSTGRES.getUsername(), POSTGRES.getPassword());
        jdbc = JdbcClient.create(dataSource);
        jdbc.sql("DROP SCHEMA public CASCADE; CREATE SCHEMA public").update();
    }

    private void migreraTill(String version) {
        Flyway.configure()
                .dataSource(dataSource)
                .locations("classpath:db/migration", "classpath:db/demo")
                .target(version)
                .load()
                .migrate();
    }

    @Test
    void ingaTimmarForsvinnerEllerDubbleras() {
        migreraTill("2");
        // Fler fall än exempeldatan: halvtimmar, vecka 53 och ett uppdrag helt utan timmar.
        jdbc.sql("""
                INSERT INTO uppdrag (id, kund, namn, startdatum, slutdatum, avtalade_timmar, timpris)
                VALUES (10, 'Testskolan', 'Uppdrag med halvtimmar', '2026-01-01', '2026-12-31', 50, 875.50),
                       (11, 'Testskolan', 'Uppdrag utan timmar', '2026-01-01', '2026-12-31', 20, 1000)""").update();
        jdbc.sql("""
                INSERT INTO tidrapport (uppdrag_id, konsult_id, ar, vecka, timmar)
                VALUES (10, 1, 2026, 52, 7.5), (10, 2, 2026, 52, 0.25), (10, 1, 2026, 53, 3.75)""").update();

        List<Rad> fore = jdbc.sql("SELECT id AS tidrapport_id, uppdrag_id, konsult_id, ar, vecka, timmar FROM tidrapport ORDER BY id")
                .query(Rad.class).list();
        BigDecimal summaFore = summa(fore);

        migreraTill("3");

        List<Rad> efter = jdbc.sql("""
                        SELECT t.id AS tidrapport_id, k.uppdrag_id, t.konsult_id, t.ar, t.vecka, t.timmar
                        FROM tidrapport t JOIN kurs k ON k.id = t.kurs_id
                        ORDER BY t.id""")
                .query(Rad.class).list();

        assertThat(fore).hasSize(60);
        // Samma rader med samma värden, och varje rad ligger under samma uppdrag som förut.
        assertThat(efter).containsExactlyElementsOf(fore);
        assertThat(summa(efter)).isEqualByComparingTo(summaFore);
    }

    @Test
    void varjeUppdragFarEnKursMedHelaDenGamlaRamen() {
        migreraTill("2");
        record Ram(long uppdragId, String namn, BigDecimal avtaladeTimmar, BigDecimal timpris) {
        }
        List<Ram> uppdragFore = jdbc.sql("SELECT id AS uppdrag_id, namn, avtalade_timmar, timpris FROM uppdrag ORDER BY id")
                .query(Ram.class).list();

        migreraTill("3");

        List<Ram> kurser = jdbc.sql("SELECT uppdrag_id, namn, avtalade_timmar, timpris FROM kurs ORDER BY uppdrag_id")
                .query(Ram.class).list();
        assertThat(kurser).containsExactlyElementsOf(uppdragFore);
    }

    @Test
    void enKonsultKanHaFleraKurserSammaVecka() {
        migreraTill("3");
        jdbc.sql("INSERT INTO kurs (uppdrag_id, namn, avtalade_timmar, timpris) VALUES (1, 'Extra kurs', 10, 950)").update();
        long extraKurs = jdbc.sql("SELECT id FROM kurs WHERE namn = 'Extra kurs'").query(Long.class).single();
        long forstaKurs = jdbc.sql("SELECT id FROM kurs WHERE uppdrag_id = 1 AND namn <> 'Extra kurs'").query(Long.class).single();

        // Anna har redan timmar på första kursen vecka 50 enligt exempeldatan.
        jdbc.sql("INSERT INTO tidrapport (kurs_id, konsult_id, ar, vecka, timmar) VALUES (:kurs, 1, 2026, 50, 2)")
                .param("kurs", extraKurs).update();

        int annaVecka50 = jdbc.sql("""
                        SELECT count(*) FROM tidrapport
                        WHERE konsult_id = 1 AND ar = 2026 AND vecka = 50 AND kurs_id IN (:a, :b)""")
                .param("a", forstaKurs).param("b", extraKurs)
                .query(Integer.class).single();
        assertThat(annaVecka50).isEqualTo(2);
    }

    @Test
    void helaKedjanMedExempeldataGarIgenom() {
        migreraTill("latest");
        int kurser = jdbc.sql("SELECT count(*) FROM kurs").query(Integer.class).single();
        assertThat(kurser).isEqualTo(6);
    }

    private static BigDecimal summa(List<Rad> rader) {
        return rader.stream().map(Rad::timmar).reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
