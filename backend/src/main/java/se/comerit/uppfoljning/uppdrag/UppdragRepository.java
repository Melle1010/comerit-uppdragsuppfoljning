package se.comerit.uppfoljning.uppdrag;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import se.comerit.uppfoljning.berakning.Forbrukningsberakning;
import se.comerit.uppfoljning.kurs.Kurs;
import se.comerit.uppfoljning.kurs.KursRepository;

@Repository
public class UppdragRepository {

    private record Rad(long id, String kund, String namn, LocalDate startdatum, LocalDate slutdatum) {
    }

    private final JdbcClient jdbc;
    private final KursRepository kurser;

    public UppdragRepository(JdbcClient jdbc, KursRepository kurser) {
        this.jdbc = jdbc;
        this.kurser = kurser;
    }

    public List<Uppdrag> lista() {
        Map<Long, List<Kurs>> kurserPerUppdrag = kurser.alla().stream()
                .collect(Collectors.groupingBy(Kurs::uppdragId));
        return jdbc.sql("SELECT id, kund, namn, startdatum, slutdatum FROM uppdrag ORDER BY kund, namn")
                .query(Rad.class).stream()
                .map(r -> bygg(r, kurserPerUppdrag.getOrDefault(r.id(), List.of())))
                .toList();
    }

    public Optional<Uppdrag> hamta(long id) {
        return jdbc.sql("SELECT id, kund, namn, startdatum, slutdatum FROM uppdrag WHERE id = :id")
                .param("id", id)
                .query(Rad.class).optional()
                .map(r -> bygg(r, kurser.forUppdrag(id)));
    }

    public boolean finns(long id) {
        return jdbc.sql("SELECT EXISTS (SELECT 1 FROM uppdrag WHERE id = :id)").param("id", id)
                .query(Boolean.class).single();
    }

    public long skapa(UppdragController.NyttUppdrag nytt) {
        return jdbc.sql("""
                        INSERT INTO uppdrag (kund, namn, startdatum, slutdatum)
                        VALUES (:kund, :namn, :startdatum, :slutdatum)
                        RETURNING id""")
                .param("kund", nytt.kund().strip())
                .param("namn", nytt.namn().strip())
                .param("startdatum", nytt.startdatum())
                .param("slutdatum", nytt.slutdatum())
                .query(Long.class).single();
    }

    private static Uppdrag bygg(Rad r, List<Kurs> kurser) {
        return new Uppdrag(r.id(), r.kund(), r.namn(), r.startdatum(), r.slutdatum(),
                Forbrukningsberakning.summera(kurser.stream().map(Kurs::forbrukning).toList()),
                kurser);
    }
}
