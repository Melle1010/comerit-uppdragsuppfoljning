package se.comerit.uppfoljning.berakning;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.temporal.IsoFields;

/** En vecka enligt ISO 8601, t.ex. 2026 v. 49. */
public record IsoVecka(int ar, int vecka) implements Comparable<IsoVecka> {

    public IsoVecka {
        if (ar < 2000 || ar > 2100) {
            throw new IllegalArgumentException("Orimligt år: " + ar);
        }
        long antalVeckor = IsoFields.WEEK_OF_WEEK_BASED_YEAR.rangeRefinedBy(LocalDate.of(ar, 6, 1)).getMaximum();
        if (vecka < 1 || vecka > antalVeckor) {
            throw new IllegalArgumentException("År " + ar + " har vecka 1 till " + antalVeckor + ", inte " + vecka);
        }
    }

    public static IsoVecka av(LocalDate datum) {
        return new IsoVecka(datum.get(IsoFields.WEEK_BASED_YEAR), datum.get(IsoFields.WEEK_OF_WEEK_BASED_YEAR));
    }

    public LocalDate dag(DayOfWeek veckodag) {
        // 4 januari ligger alltid i ISO-vecka 1.
        return LocalDate.of(ar, 1, 4)
                .with(IsoFields.WEEK_OF_WEEK_BASED_YEAR, vecka)
                .with(veckodag);
    }

    /**
     * Månaden som veckans timmar faktureras i: den månad där veckans torsdag ligger
     * (antagande A5 i docs/antaganden.md). Varje vecka hamnar i exakt en månad.
     */
    public YearMonth faktureringsmanad() {
        return YearMonth.from(dag(DayOfWeek.THURSDAY));
    }

    @Override
    public int compareTo(IsoVecka annan) {
        return ar != annan.ar ? Integer.compare(ar, annan.ar) : Integer.compare(vecka, annan.vecka);
    }

    @Override
    public String toString() {
        return ar + " v." + vecka;
    }
}
