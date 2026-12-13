package se.comerit.uppfoljning.faktura;

import java.time.YearMonth;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import se.comerit.uppfoljning.faktura.Fakturaunderlagsberakning.Uppdragsavtal;
import se.comerit.uppfoljning.tidrapport.TidrapportRepository;

@RestController
@RequestMapping("/api/fakturaunderlag")
public class FakturaunderlagController {

    private final TidrapportRepository tidrapporter;
    private final JdbcClient jdbc;

    public FakturaunderlagController(TidrapportRepository tidrapporter, JdbcClient jdbc) {
        this.tidrapporter = tidrapporter;
        this.jdbc = jdbc;
    }

    /** @param manad t.ex. 2026-11 */
    @GetMapping
    public Fakturaunderlag hamta(@RequestParam YearMonth manad) {
        Map<Long, Uppdragsavtal> avtal = jdbc.sql("SELECT id AS uppdrag_id, kund, namn, avtalade_timmar, timpris FROM uppdrag")
                .query(Uppdragsavtal.class).stream()
                .collect(Collectors.toMap(Uppdragsavtal::uppdragId, Function.identity()));
        return Fakturaunderlagsberakning.berakna(manad, tidrapporter.allaTimRader(), avtal);
    }
}
