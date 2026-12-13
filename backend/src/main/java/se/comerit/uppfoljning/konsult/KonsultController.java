package se.comerit.uppfoljning.konsult;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@RestController
@RequestMapping("/api/konsulter")
public class KonsultController {

    public record NyKonsult(@NotBlank @Size(max = 200) String namn) {
    }

    private final JdbcClient jdbc;

    public KonsultController(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    @GetMapping
    public List<Konsult> lista() {
        return jdbc.sql("SELECT id, namn FROM konsult ORDER BY namn").query(Konsult.class).list();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Konsult skapa(@Valid @RequestBody NyKonsult ny) {
        String namn = ny.namn().strip();
        long id = jdbc.sql("INSERT INTO konsult (namn) VALUES (:namn) RETURNING id")
                .param("namn", namn)
                .query(Long.class).single();
        return new Konsult(id, namn);
    }
}
