package se.comerit.uppfoljning;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;

/** Hela kedjan API → databas med exempeldatan. */
@SpringBootTest(properties = "spring.flyway.locations=classpath:db/migration,classpath:db/demo")
@AutoConfigureMockMvc
@Import(PostgresTestcontainer.class)
@DirtiesContext
class ApiIntegrationTest {

    @Autowired
    MockMvc mvc;

    @Test
    void uppdragVisarRamOchStatus() throws Exception {
        mvc.perform(get("/api/uppdrag"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(3)))
                // Sorterat på kund: Björkdalen, Ekhamn, Sjövik
                .andExpect(jsonPath("$[0].forbrukning.status").value("OK"))
                .andExpect(jsonPath("$[1].forbrukning.status").value("OVERSKRIDEN"))
                .andExpect(jsonPath("$[2].forbrukning.status").value("VARNING"))
                .andExpect(jsonPath("$[2].forbrukning.avtalatBelopp").value(176000.0));
    }

    @Test
    void registreringErsatterSammaVecka() throws Exception {
        String body = """
                {"uppdragId": 1, "konsultId": 3, "ar": 2026, "vecka": 51, "timmar": %s}""";
        mvc.perform(post("/api/tidrapporter").contentType(MediaType.APPLICATION_JSON).content(body.formatted("5")))
                .andExpect(status().isOk());
        mvc.perform(post("/api/tidrapporter").contentType(MediaType.APPLICATION_JSON).content(body.formatted("3")))
                .andExpect(status().isOk());

        mvc.perform(get("/api/uppdrag/1"))
                .andExpect(jsonPath("$.tidrapporter[?(@.konsultId == 3 && @.vecka == 51)]", hasSize(1)))
                .andExpect(jsonPath("$.tidrapporter[?(@.konsultId == 3 && @.vecka == 51)].timmar").value(3.0));
    }

    @Test
    void ogiltigVeckaGer400() throws Exception {
        mvc.perform(post("/api/tidrapporter").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"uppdragId": 1, "konsultId": 1, "ar": 2027, "vecka": 53, "timmar": 4}"""))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.meddelande").exists());
    }

    @Test
    void fakturaunderlagForNovember() throws Exception {
        mvc.perform(get("/api/fakturaunderlag").param("manad", "2026-11"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.manad").value("2026-11"))
                .andExpect(jsonPath("$.veckor", hasSize(4)))
                .andExpect(jsonPath("$.uppdrag", hasSize(3)));
    }
}
