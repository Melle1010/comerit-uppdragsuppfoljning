package se.comerit.uppfoljning.berakning;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.YearMonth;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class IsoVeckaTest {

    @ParameterizedTest(name = "{0} v.{1} faktureras i {2}")
    @CsvSource({
            // Helt inne i november
            "2026, 46, 2026-11",
            // Mån 30 nov - sön 6 dec 2026: torsdagen är 3 dec
            "2026, 49, 2026-12",
            // Mån 26 okt - sön 1 nov 2026: torsdagen är 29 okt
            "2026, 44, 2026-10",
            // Mån 28 dec 2026 - sön 3 jan 2027: torsdagen är 31 dec
            "2026, 53, 2026-12",
            // Mån 29 dec 2025 - sön 4 jan 2026 är vecka 1 2026, men torsdagen är 1 jan 2026
            "2026, 1, 2026-01",
            // Mån 31 dec 2029 - sön 6 jan 2030 är vecka 1 2030, torsdagen är 3 jan 2030
            "2030, 1, 2030-01",
    })
    void veckaFaktureras(int ar, int vecka, String manad) {
        assertThat(new IsoVecka(ar, vecka).faktureringsmanad()).isEqualTo(YearMonth.parse(manad));
    }

    @Test
    void mandagOchTorsdag() {
        IsoVecka v49 = new IsoVecka(2026, 49);
        assertThat(v49.dag(DayOfWeek.MONDAY)).isEqualTo(LocalDate.of(2026, 11, 30));
        assertThat(v49.dag(DayOfWeek.THURSDAY)).isEqualTo(LocalDate.of(2026, 12, 3));
    }

    @Test
    void veckaFranDatumMedArsskifte() {
        // 1 januari 2027 är en fredag och hör till vecka 53 år 2026.
        assertThat(IsoVecka.av(LocalDate.of(2027, 1, 1))).isEqualTo(new IsoVecka(2026, 53));
    }

    @Test
    void ogiltigaVeckorAvvisas() {
        // 2027 har bara 52 veckor.
        assertThatThrownBy(() -> new IsoVecka(2027, 53)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new IsoVecka(2026, 0)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new IsoVecka(1999, 10)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void vecka53FinnsAr2026() {
        assertThat(new IsoVecka(2026, 53).dag(DayOfWeek.MONDAY)).isEqualTo(LocalDate.of(2026, 12, 28));
    }
}
