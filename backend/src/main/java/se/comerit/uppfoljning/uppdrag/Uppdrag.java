package se.comerit.uppfoljning.uppdrag;

import java.time.LocalDate;
import java.util.List;

import se.comerit.uppfoljning.berakning.Forbrukning;
import se.comerit.uppfoljning.kurs.Kurs;

/**
 * Ett uppdrag med dess kurser. Uppdragets ram och förbrukning är summan av kursernas,
 * och statusen är den allvarligaste bland kurserna.
 */
public record Uppdrag(
        long id,
        String kund,
        String namn,
        LocalDate startdatum,
        LocalDate slutdatum,
        Forbrukning forbrukning,
        List<Kurs> kurser) {
}
