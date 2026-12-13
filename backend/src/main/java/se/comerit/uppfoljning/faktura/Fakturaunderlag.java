package se.comerit.uppfoljning.faktura;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.List;

import se.comerit.uppfoljning.berakning.Forbrukningsstatus;
import se.comerit.uppfoljning.berakning.IsoVecka;

/** Fakturaunderlag för en månad: summa per uppdrag och per kurs, med timmar per konsult. */
public record Fakturaunderlag(
        YearMonth manad,
        List<IsoVecka> veckor,
        List<UppdragUnderlag> uppdrag,
        BigDecimal totalTimmar,
        BigDecimal totalBelopp) {

    /** @param statusVidManadensSlut den allvarligaste statusen bland uppdragets fakturerade kurser */
    public record UppdragUnderlag(
            long uppdragId,
            String kund,
            String namn,
            List<KursUnderlag> kurser,
            BigDecimal summaTimmar,
            BigDecimal summaBelopp,
            Forbrukningsstatus statusVidManadensSlut) {
    }

    /** @param statusVidManadensSlut kursens ram räknat på alla timmar till och med månadens slut */
    public record KursUnderlag(
            long kursId,
            String namn,
            BigDecimal timpris,
            List<KonsultRad> rader,
            BigDecimal summaTimmar,
            BigDecimal summaBelopp,
            Forbrukningsstatus statusVidManadensSlut) {
    }

    public record KonsultRad(long konsultId, String konsultNamn, BigDecimal timmar, BigDecimal belopp) {
    }
}
