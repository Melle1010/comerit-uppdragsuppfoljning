package se.comerit.uppfoljning.uppdrag;

import java.math.BigDecimal;
import java.time.LocalDate;

import se.comerit.uppfoljning.berakning.Forbrukning;

/** Ett uppdrag med avtalad ram och hur mycket som är förbrukat. */
public record Uppdrag(
        long id,
        String kund,
        String namn,
        LocalDate startdatum,
        LocalDate slutdatum,
        BigDecimal timpris,
        Forbrukning forbrukning) {
}
