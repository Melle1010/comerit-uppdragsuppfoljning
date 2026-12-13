package se.comerit.uppfoljning.kurs;

import java.math.BigDecimal;

import se.comerit.uppfoljning.berakning.Forbrukning;

/** En kurs inom ett uppdrag, med egen avtalad ram. */
public record Kurs(long id, long uppdragId, String namn, BigDecimal timpris, Forbrukning forbrukning) {
}
