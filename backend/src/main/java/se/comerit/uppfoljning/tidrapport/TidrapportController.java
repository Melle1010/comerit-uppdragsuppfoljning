package se.comerit.uppfoljning.tidrapport;

import java.math.BigDecimal;

import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import se.comerit.uppfoljning.api.HittadesInteException;
import se.comerit.uppfoljning.berakning.IsoVecka;

@RestController
@RequestMapping("/api/tidrapporter")
public class TidrapportController {

    public record RegistreraTimmar(
            @NotNull Long uppdragId,
            @NotNull Long konsultId,
            @NotNull Integer ar,
            @NotNull Integer vecka,
            @NotNull @DecimalMin(value = "0", inclusive = false) @DecimalMax("168") BigDecimal timmar) {
    }

    public record Registrerad(long id) {
    }

    private final TidrapportRepository tidrapporter;
    private final JdbcClient jdbc;

    public TidrapportController(TidrapportRepository tidrapporter, JdbcClient jdbc) {
        this.tidrapporter = tidrapporter;
        this.jdbc = jdbc;
    }

    @PostMapping
    public Registrerad registrera(@Valid @RequestBody RegistreraTimmar r) {
        IsoVecka vecka = new IsoVecka(r.ar(), r.vecka());
        kravFinns("uppdrag", r.uppdragId());
        kravFinns("konsult", r.konsultId());
        return new Registrerad(tidrapporter.registrera(r.uppdragId(), r.konsultId(), vecka, r.timmar()));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void taBort(@PathVariable long id) {
        if (!tidrapporter.taBort(id)) {
            throw new HittadesInteException("Tidrapport " + id + " finns inte");
        }
    }

    private void kravFinns(String tabell, long id) {
        // Tabellnamnet kommer från koden, aldrig från användaren.
        boolean finns = jdbc.sql("SELECT EXISTS (SELECT 1 FROM " + tabell + " WHERE id = :id)")
                .param("id", id).query(Boolean.class).single();
        if (!finns) {
            throw new HittadesInteException(tabell.substring(0, 1).toUpperCase() + tabell.substring(1) + " " + id + " finns inte");
        }
    }
}
