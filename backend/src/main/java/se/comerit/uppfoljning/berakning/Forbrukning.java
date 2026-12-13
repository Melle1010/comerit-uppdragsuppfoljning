package se.comerit.uppfoljning.berakning;

import java.math.BigDecimal;

/**
 * Förbrukat mot avtalat för en ram.
 *
 * @param avtaladeTimmar   ramens timmar
 * @param forbrukadeTimmar registrerade timmar
 * @param kvarTimmar       avtalade minus förbrukade, negativt om ramen är överskriden
 * @param avtalatBelopp    ramen i kronor
 * @param forbrukatBelopp  förbrukade timmar i kronor
 * @param procent          förbrukad andel i procent med en decimal, null om ramen är 0 timmar
 * @param status           se {@link Forbrukningsstatus}
 */
public record Forbrukning(
        BigDecimal avtaladeTimmar,
        BigDecimal forbrukadeTimmar,
        BigDecimal kvarTimmar,
        BigDecimal avtalatBelopp,
        BigDecimal forbrukatBelopp,
        BigDecimal procent,
        Forbrukningsstatus status) {
}
