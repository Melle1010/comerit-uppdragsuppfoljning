package se.comerit.uppfoljning.kurs;

import java.math.BigDecimal;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import se.comerit.uppfoljning.api.HittadesInteException;
import se.comerit.uppfoljning.uppdrag.UppdragRepository;

@RestController
public class KursController {

    public record NyKurs(
            @NotBlank @Size(max = 200) String namn,
            @NotNull @DecimalMin(value = "0", inclusive = false) BigDecimal avtaladeTimmar,
            @NotNull @DecimalMin("0") BigDecimal timpris) {
    }

    private final KursRepository kurser;
    private final UppdragRepository uppdrag;

    public KursController(KursRepository kurser, UppdragRepository uppdrag) {
        this.kurser = kurser;
        this.uppdrag = uppdrag;
    }

    @PostMapping("/api/uppdrag/{uppdragId}/kurser")
    @ResponseStatus(HttpStatus.CREATED)
    public Kurs skapa(@PathVariable long uppdragId, @Valid @RequestBody NyKurs ny) {
        if (!uppdrag.finns(uppdragId)) {
            throw new HittadesInteException("Uppdrag " + uppdragId + " finns inte");
        }
        long id = kurser.skapa(uppdragId, ny.namn().strip(), ny.avtaladeTimmar(), ny.timpris());
        return kurser.hamta(id).orElseThrow();
    }
}
