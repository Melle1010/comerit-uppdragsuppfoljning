package se.comerit.uppfoljning.faktura;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.List;

import se.comerit.uppfoljning.berakning.Forbrukningsstatus;
import se.comerit.uppfoljning.berakning.IsoVecka;

/** Fakturaunderlag för en månad, grupperat per uppdrag och konsult. */
public record Fakturaunderlag(
        YearMonth manad,
        List<IsoVecka> veckor,
        List<UppdragUnderlag> uppdrag,
        BigDecimal totalTimmar,
        BigDecimal totalBelopp) {

    public record UppdragUnderlag(
            long uppdragId,
            String kund,
            String namn,
            BigDecimal timpris,
            List<KonsultRad> rader,
            BigDecimal summaTimmar,
            BigDecimal summaBelopp,
            /** Ramens status räknat på alla timmar till och med månadens slut. */
            Forbrukningsstatus statusVidManadensSlut) {
    }

    public record KonsultRad(long konsultId, String konsultNamn, BigDecimal timmar, BigDecimal belopp) {
    }
}
