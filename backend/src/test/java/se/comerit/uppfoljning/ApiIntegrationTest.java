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
import org.springframework.transaction.annotation.Transactional;

import com.jayway.jsonpath.JsonPath;

/** Hela kedjan API → databas med exempeldatan. Varje test rullas tillbaka efteråt. */
@SpringBootTest(properties = "spring.flyway.locations=classpath:db/migration,classpath:db/demo")
@AutoConfigureMockMvc
@Import(PostgresTestcontainer.class)
@DirtiesContext
@Transactional
class ApiIntegrationTest {

    @Autowired
    MockMvc mvc;

    @Test
    void uppdragVisarRamOchStatus() throws Exception {
        mvc.perform(get("/api/uppdrag"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(4)))
                // Sorterat på kund: Björkdalen, Ekhamn, Norrbacka, Sjövik
                .andExpect(jsonPath("$[0].forbrukning.status").value("OK"))
                .andExpect(jsonPath("$[1].forbrukning.status").value("OVERSKRIDEN"))
                // Norrbacka: kursen Databaser är över 80 %, de andra kurserna är OK
                .andExpect(jsonPath("$[2].kurser", hasSize(3)))
                .andExpect(jsonPath("$[2].forbrukning.status").value("VARNING"))
                .andExpect(jsonPath("$[2].forbrukning.avtaladeTimmar").value(130.0))
                .andExpect(jsonPath("$[3].forbrukning.avtalatBelopp").value(176000.0));
    }

    @Test
    void registreringErsatterSammaVecka() throws Exception {
        // Kurs 1 skapades av migreringen för uppdrag 1.
        String body = """
                {"kursId": 1, "konsultId": 3, "ar": 2026, "vecka": 51, "timmar": %s}""";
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
                                {"kursId": 1, "konsultId": 1, "ar": 2027, "vecka": 53, "timmar": 4}"""))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.meddelande").exists());
    }

    @Test
    void fakturaunderlagForNovember() throws Exception {
        mvc.perform(get("/api/fakturaunderlag").param("manad", "2026-11"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.manad").value("2026-11"))
                .andExpect(jsonPath("$.veckor", hasSize(4)))
                .andExpect(jsonPath("$.uppdrag", hasSize(4)))
                // Norrbacka har tre kurser med timmar i november
                .andExpect(jsonPath("$.uppdrag[2].kurser", hasSize(3)))
                .andExpect(jsonPath("$.uppdrag[2].summaTimmar").value(32.0));
    }

    @Test
    void nyKursOchTimmarPaTvaKurserSammaVecka() throws Exception {
        String uppdrag = mvc.perform(post("/api/uppdrag").contentType(MediaType.APPLICATION_JSON).content("""
                        {"kund": "Testskolan", "namn": "Nytt uppdrag", "startdatum": "2027-01-11", "slutdatum": "2027-06-11"}"""))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.kurser", hasSize(0)))
                .andExpect(jsonPath("$.forbrukning.status").value("OK"))
                .andReturn().getResponse().getContentAsString();
        int uppdragId = JsonPath.read(uppdrag, "$.id");

        int[] kursIds = new int[2];
        String[] kursnamn = {"Kurs X", "Kurs Y"};
        for (int i = 0; i < 2; i++) {
            String kurs = mvc.perform(post("/api/uppdrag/" + uppdragId + "/kurser").contentType(MediaType.APPLICATION_JSON)
                            .content("""
                                    {"namn": "%s", "avtaladeTimmar": 10, "timpris": 1000}""".formatted(kursnamn[i])))
                    .andExpect(status().isCreated())
                    .andReturn().getResponse().getContentAsString();
            kursIds[i] = JsonPath.read(kurs, "$.id");
        }
        for (int kursId : kursIds) {
            mvc.perform(post("/api/tidrapporter").contentType(MediaType.APPLICATION_JSON).content("""
                            {"kursId": %d, "konsultId": 2, "ar": 2027, "vecka": 3, "timmar": 9}""".formatted(kursId)))
                    .andExpect(status().isOk());
        }

        mvc.perform(get("/api/uppdrag/" + uppdragId))
                .andExpect(jsonPath("$.tidrapporter", hasSize(2)))
                .andExpect(jsonPath("$.uppdrag.forbrukning.forbrukadeTimmar").value(18.0))
                .andExpect(jsonPath("$.uppdrag.kurser[0].forbrukning.status").value("VARNING"));
    }

    @Test
    void kursPaUppdragSomInteFinnsGer404() throws Exception {
        mvc.perform(post("/api/uppdrag/999/kurser").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"namn": "X", "avtaladeTimmar": 10, "timpris": 1000}"""))
                .andExpect(status().isNotFound());
    }
}
