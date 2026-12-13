package se.comerit.uppfoljning.uppdrag;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import se.comerit.uppfoljning.api.HittadesInteException;
import se.comerit.uppfoljning.tidrapport.Tidrapport;
import se.comerit.uppfoljning.tidrapport.TidrapportRepository;

@RestController
@RequestMapping("/api/uppdrag")
public class UppdragController {

    public record NyttUppdrag(
            @NotBlank @Size(max = 200) String kund,
            @NotBlank @Size(max = 200) String namn,
            @NotNull LocalDate startdatum,
            @NotNull LocalDate slutdatum,
            @NotNull @DecimalMin(value = "0", inclusive = false) BigDecimal avtaladeTimmar,
            @NotNull @DecimalMin("0") BigDecimal timpris) {
    }

    public record UppdragDetalj(Uppdrag uppdrag, List<Tidrapport> tidrapporter) {
    }

    private final UppdragRepository uppdrag;
    private final TidrapportRepository tidrapporter;

    public UppdragController(UppdragRepository uppdrag, TidrapportRepository tidrapporter) {
        this.uppdrag = uppdrag;
        this.tidrapporter = tidrapporter;
    }

    @GetMapping
    public List<Uppdrag> lista() {
        return uppdrag.lista();
    }

    @GetMapping("/{id}")
    public UppdragDetalj hamta(@PathVariable long id) {
        Uppdrag u = uppdrag.hamta(id).orElseThrow(() -> new HittadesInteException("Uppdrag " + id + " finns inte"));
        return new UppdragDetalj(u, tidrapporter.forUppdrag(id));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Uppdrag skapa(@Valid @RequestBody NyttUppdrag nytt) {
        if (nytt.slutdatum().isBefore(nytt.startdatum())) {
            throw new IllegalArgumentException("Slutdatum kan inte vara före startdatum");
        }
        long id = uppdrag.skapa(nytt);
        return uppdrag.hamta(id).orElseThrow();
    }
}
