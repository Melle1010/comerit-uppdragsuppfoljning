package se.comerit.uppfoljning.faktura;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;

import se.comerit.uppfoljning.berakning.Forbrukningsstatus;
import se.comerit.uppfoljning.berakning.IsoVecka;
import se.comerit.uppfoljning.faktura.Fakturaunderlagsberakning.TimRad;
import se.comerit.uppfoljning.faktura.Fakturaunderlagsberakning.Kursavtal;

class FakturaunderlagsberakningTest {

    private static final YearMonth NOVEMBER = YearMonth.of(2026, 11);

    // Kurs 1 och 3 hör till uppdrag 10 hos Skola A, kurs 2 till uppdrag 20 hos Skola B.
    private static final Map<Long, Kursavtal> AVTAL = Map.of(
            1L, new Kursavtal(1, 10, "Skola A", "Uppdrag A", "Kurs A1", new BigDecimal("100"), new BigDecimal("1000")),
            2L, new Kursavtal(2, 20, "Skola B", "Uppdrag B", "Kurs B1", new BigDecimal("20"), new BigDecimal("800")),
            3L, new Kursavtal(3, 10, "Skola A", "Uppdrag A", "Kurs A2", new BigDecimal("10"), new BigDecimal("1200")));

    private static TimRad rad(long kurs, long konsult, int vecka, String timmar) {
        return new TimRad(kurs, konsult, "Konsult " + konsult, new IsoVecka(2026, vecka), new BigDecimal(timmar));
    }

    @Test
    void veckornaINovember2026() {
        // Torsdagar i november 2026: 5, 12, 19, 26
        assertThat(Fakturaunderlagsberakning.veckorIManad(NOVEMBER))
                .extracting(IsoVecka::vecka)
                .containsExactly(45, 46, 47, 48);
    }

    @Test
    void varjeVeckaHamnarIExaktEnManad() {
        List<IsoVecka> allaVeckor = new ArrayList<>();
        for (int m = 1; m <= 12; m++) {
            allaVeckor.addAll(Fakturaunderlagsberakning.veckorIManad(YearMonth.of(2026, m)));
        }
        // 2026 har 53 ISO-veckor. Ingen saknas och ingen förekommer två gånger.
        assertThat(allaVeckor).hasSize(53).doesNotHaveDuplicates();
        assertThat(allaVeckor).extracting(IsoVecka::vecka).containsExactlyElementsOf(
                java.util.stream.IntStream.rangeClosed(1, 53).boxed().toList());
    }

    @Test
    void summerarPerKonsultOchUppdrag() {
        List<TimRad> timmar = List.of(
                rad(1, 1, 45, "8"),
                rad(1, 1, 46, "8"),
                rad(1, 2, 46, "2.5"),
                rad(2, 2, 47, "4"));

        Fakturaunderlag f = Fakturaunderlagsberakning.berakna(NOVEMBER, timmar, AVTAL);

        assertThat(f.uppdrag()).hasSize(2);
        var a = f.uppdrag().get(0).kurser().get(0);
        assertThat(a.kursId()).isEqualTo(1);
        assertThat(a.rader()).extracting(Fakturaunderlag.KonsultRad::timmar)
                .usingElementComparator(BigDecimal::compareTo)
                .containsExactly(new BigDecimal("16"), new BigDecimal("2.5"));
        assertThat(a.summaTimmar()).isEqualByComparingTo("18.5");
        assertThat(a.summaBelopp()).isEqualByComparingTo("18500");

        var b = f.uppdrag().get(1);
        assertThat(b.uppdragId()).isEqualTo(20);
        assertThat(b.summaBelopp()).isEqualByComparingTo("3200");

        assertThat(f.totalTimmar()).isEqualByComparingTo("22.5");
        assertThat(f.totalBelopp()).isEqualByComparingTo("21700");
    }

    @Test
    void veckaOverManadsskifteFakturerasDarTorsdagenLigger() {
        // v.44 (26 okt - 1 nov) hör till oktober, v.49 (30 nov - 6 dec) hör till december.
        List<TimRad> timmar = List.of(rad(1, 1, 44, "5"), rad(1, 1, 45, "7"), rad(1, 1, 49, "9"));

        Fakturaunderlag f = Fakturaunderlagsberakning.berakna(NOVEMBER, timmar, AVTAL);

        assertThat(f.totalTimmar()).isEqualByComparingTo("7");
    }

    @Test
    void manadUtanTimmarGerTomtUnderlag() {
        Fakturaunderlag f = Fakturaunderlagsberakning.berakna(YearMonth.of(2026, 7), List.of(rad(1, 1, 45, "8")), AVTAL);
        assertThat(f.uppdrag()).isEmpty();
        assertThat(f.totalBelopp()).isEqualByComparingTo("0");
    }

    @Test
    void statusRaknasPaTimmarTillOchMedManaden() {
        // Kurs 2 har 20 h ram. 12 h i oktober + 6 h i november = 18 h (90 %) vid novembers slut.
        // 10 h i december ska inte påverka novembers status.
        List<TimRad> timmar = List.of(rad(2, 1, 42, "12"), rad(2, 1, 46, "6"), rad(2, 1, 50, "10"));

        var nov = Fakturaunderlagsberakning.berakna(NOVEMBER, timmar, AVTAL).uppdrag().get(0).kurser().get(0);
        var dec = Fakturaunderlagsberakning.berakna(YearMonth.of(2026, 12), timmar, AVTAL).uppdrag().get(0).kurser().get(0);

        assertThat(nov.statusVidManadensSlut()).isEqualTo(Forbrukningsstatus.VARNING);
        assertThat(dec.statusVidManadensSlut()).isEqualTo(Forbrukningsstatus.OVERSKRIDEN);
    }

    @Test
    void summaPerKursOchPerUppdrag() {
        // Kravändringen 7 dec: underlaget ska visa summa per uppdrag och per kurs.
        // Konsult 1 jobbar på två kurser i samma uppdrag samma vecka.
        List<TimRad> timmar = List.of(
                rad(1, 1, 46, "6"),
                rad(3, 1, 46, "2"),
                rad(3, 2, 47, "3"));

        Fakturaunderlag f = Fakturaunderlagsberakning.berakna(NOVEMBER, timmar, AVTAL);

        assertThat(f.uppdrag()).hasSize(1);
        var uppdrag = f.uppdrag().get(0);
        assertThat(uppdrag.uppdragId()).isEqualTo(10);
        assertThat(uppdrag.kurser()).extracting(Fakturaunderlag.KursUnderlag::namn).containsExactly("Kurs A1", "Kurs A2");

        var a1 = uppdrag.kurser().get(0);
        var a2 = uppdrag.kurser().get(1);
        assertThat(a1.summaTimmar()).isEqualByComparingTo("6");
        assertThat(a1.summaBelopp()).isEqualByComparingTo("6000");
        // Kurs A2 har eget timpris: 5 h × 1 200 kr
        assertThat(a2.summaTimmar()).isEqualByComparingTo("5");
        assertThat(a2.summaBelopp()).isEqualByComparingTo("6000");

        assertThat(uppdrag.summaTimmar()).isEqualByComparingTo("11");
        assertThat(uppdrag.summaBelopp()).isEqualByComparingTo("12000");
        assertThat(f.totalBelopp()).isEqualByComparingTo(uppdrag.summaBelopp());
    }

    @Test
    void uppdragetsStatusArDenSamstaBlandKurserna() {
        // Kurs A1: 6 av 100 h (OK). Kurs A2: 11 av 10 h (överskriden).
        List<TimRad> timmar = List.of(rad(1, 1, 46, "6"), rad(3, 1, 46, "11"));

        var uppdrag = Fakturaunderlagsberakning.berakna(NOVEMBER, timmar, AVTAL).uppdrag().get(0);

        assertThat(uppdrag.kurser().get(0).statusVidManadensSlut()).isEqualTo(Forbrukningsstatus.OK);
        assertThat(uppdrag.kurser().get(1).statusVidManadensSlut()).isEqualTo(Forbrukningsstatus.OVERSKRIDEN);
        assertThat(uppdrag.statusVidManadensSlut()).isEqualTo(Forbrukningsstatus.OVERSKRIDEN);
    }

    @Test
    void timmarOverRamenFaktureras() {
        // Antagande A6: alla timmar tas med, ramen begränsar inte underlaget.
        List<TimRad> timmar = List.of(rad(2, 1, 46, "30"));
        var b = Fakturaunderlagsberakning.berakna(NOVEMBER, timmar, AVTAL).uppdrag().get(0).kurser().get(0);
        assertThat(b.summaTimmar()).isEqualByComparingTo("30");
        assertThat(b.statusVidManadensSlut()).isEqualTo(Forbrukningsstatus.OVERSKRIDEN);
    }
}
