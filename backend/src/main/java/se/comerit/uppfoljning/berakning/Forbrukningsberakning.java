package se.comerit.uppfoljning.berakning;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

/**
 * Räknar förbrukat mot avtalat. Ren logik utan databas, så att den går att testa direkt.
 */
public final class Forbrukningsberakning {

    /** Andel av ramen där varningen slår till (antagande A3 i docs/antaganden.md). */
    public static final BigDecimal VARNINGSGRANS = new BigDecimal("0.80");

    private static final BigDecimal HUNDRA = new BigDecimal("100");

    private Forbrukningsberakning() {
    }

    /**
     * @param avtaladeTimmar   ramens timmar, får inte vara negativt
     * @param forbrukadeTimmar registrerade timmar, får inte vara negativt
     * @param timpris          avtalat timpris i kronor, får inte vara negativt
     */
    public static Forbrukning berakna(BigDecimal avtaladeTimmar, BigDecimal forbrukadeTimmar, BigDecimal timpris) {
        kravIckeNegativ(avtaladeTimmar, "avtaladeTimmar");
        kravIckeNegativ(forbrukadeTimmar, "forbrukadeTimmar");
        kravIckeNegativ(timpris, "timpris");

        return new Forbrukning(
                avtaladeTimmar,
                forbrukadeTimmar,
                avtaladeTimmar.subtract(forbrukadeTimmar),
                kronor(avtaladeTimmar.multiply(timpris)),
                kronor(forbrukadeTimmar.multiply(timpris)),
                procent(avtaladeTimmar, forbrukadeTimmar),
                status(avtaladeTimmar, forbrukadeTimmar));
    }

    /**
     * Summerar kursernas förbrukning till ett uppdrag. Timmar och belopp summeras. Statusen är den
     * allvarligaste bland kurserna, så att en överskriden kurs inte döljs av att andra kurser har
     * timmar kvar (antagande A10 i docs/antaganden.md). Ett uppdrag utan kurser har status OK.
     */
    public static Forbrukning summera(List<Forbrukning> kurser) {
        BigDecimal avtalade = summa(kurser.stream().map(Forbrukning::avtaladeTimmar).toList());
        BigDecimal forbrukade = summa(kurser.stream().map(Forbrukning::forbrukadeTimmar).toList());
        Forbrukningsstatus status = kurser.stream()
                .map(Forbrukning::status)
                .reduce(Forbrukningsstatus.OK, Forbrukningsstatus::varsta);
        return new Forbrukning(
                avtalade,
                forbrukade,
                avtalade.subtract(forbrukade),
                summa(kurser.stream().map(Forbrukning::avtalatBelopp).toList()).setScale(2, RoundingMode.HALF_UP),
                summa(kurser.stream().map(Forbrukning::forbrukatBelopp).toList()).setScale(2, RoundingMode.HALF_UP),
                procent(avtalade, forbrukade),
                status);
    }

    /**
     * Status räknas på exakta värden, inte på avrundad procent, så att t.ex. 99,96 % blir VARNING och inte FORBRUKAD.
     */
    public static Forbrukningsstatus status(BigDecimal avtaladeTimmar, BigDecimal forbrukadeTimmar) {
        kravIckeNegativ(avtaladeTimmar, "avtaladeTimmar");
        kravIckeNegativ(forbrukadeTimmar, "forbrukadeTimmar");

        int motRam = forbrukadeTimmar.compareTo(avtaladeTimmar);
        if (motRam > 0) {
            return Forbrukningsstatus.OVERSKRIDEN;
        }
        if (motRam == 0) {
            // En ram på 0 timmar utan timmar är inte förbrukad, det finns bara inget att följa upp.
            return avtaladeTimmar.signum() == 0 ? Forbrukningsstatus.OK : Forbrukningsstatus.FORBRUKAD;
        }
        BigDecimal varningVid = avtaladeTimmar.multiply(VARNINGSGRANS);
        return forbrukadeTimmar.compareTo(varningVid) >= 0 ? Forbrukningsstatus.VARNING : Forbrukningsstatus.OK;
    }

    private static BigDecimal procent(BigDecimal avtalade, BigDecimal forbrukade) {
        if (avtalade.signum() == 0) {
            return forbrukade.signum() == 0 ? BigDecimal.ZERO.setScale(1) : null;
        }
        return forbrukade.multiply(HUNDRA).divide(avtalade, 1, RoundingMode.HALF_UP);
    }

    private static BigDecimal kronor(BigDecimal belopp) {
        return belopp.setScale(2, RoundingMode.HALF_UP);
    }

    private static BigDecimal summa(List<BigDecimal> tal) {
        return tal.stream().reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private static void kravIckeNegativ(BigDecimal varde, String namn) {
        if (varde == null) {
            throw new IllegalArgumentException(namn + " saknas");
        }
        if (varde.signum() < 0) {
            throw new IllegalArgumentException(namn + " får inte vara negativt: " + varde);
        }
    }
}
