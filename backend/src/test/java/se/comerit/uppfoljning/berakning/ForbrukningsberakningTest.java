package se.comerit.uppfoljning.berakning;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class ForbrukningsberakningTest {

    private static BigDecimal bd(String s) {
        return new BigDecimal(s);
    }

    @ParameterizedTest(name = "{1} av {0} timmar ger {2}")
    @CsvSource({
            "100, 0,      OK",
            "100, 79.99,  OK",
            "100, 80,     VARNING",
            "100, 99.99,  VARNING",
            "100, 100,    FORBRUKAD",
            "100, 100.01, OVERSKRIDEN",
            "100, 250,    OVERSKRIDEN",
            "7.5, 6,      VARNING",
            "7.5, 5.99,   OK",
    })
    void statusEfterAndelForbrukat(String avtalade, String forbrukade, Forbrukningsstatus forvantad) {
        assertThat(Forbrukningsberakning.status(bd(avtalade), bd(forbrukade))).isEqualTo(forvantad);
    }

    @Test
    @DisplayName("Status räknas på exakta värden: 99,96 % avrundas till 100,0 % men är fortfarande VARNING")
    void statusPaExaktaVarden() {
        Forbrukning f = Forbrukningsberakning.berakna(bd("2500"), bd("2499"), bd("1000"));
        assertThat(f.procent()).isEqualByComparingTo("100.0");
        assertThat(f.status()).isEqualTo(Forbrukningsstatus.VARNING);
    }

    @Test
    void raknarTimmarOchKronor() {
        Forbrukning f = Forbrukningsberakning.berakna(bd("160"), bd("135"), bd("1100"));

        assertThat(f.avtaladeTimmar()).isEqualByComparingTo("160");
        assertThat(f.forbrukadeTimmar()).isEqualByComparingTo("135");
        assertThat(f.kvarTimmar()).isEqualByComparingTo("25");
        assertThat(f.avtalatBelopp()).isEqualByComparingTo("176000");
        assertThat(f.forbrukatBelopp()).isEqualByComparingTo("148500");
        assertThat(f.procent()).isEqualByComparingTo("84.4");
        assertThat(f.status()).isEqualTo(Forbrukningsstatus.VARNING);
    }

    @Test
    void kvarBlirNegativtNarRamenArOverskriden() {
        Forbrukning f = Forbrukningsberakning.berakna(bd("80"), bd("104"), bd("900"));

        assertThat(f.kvarTimmar()).isEqualByComparingTo("-24");
        assertThat(f.procent()).isEqualByComparingTo("130.0");
        assertThat(f.status()).isEqualTo(Forbrukningsstatus.OVERSKRIDEN);
    }

    @Test
    void halvaTimmarOchOrenaTimprisAvrundasTillOren() {
        Forbrukning f = Forbrukningsberakning.berakna(bd("10"), bd("2.5"), bd("333.33"));
        assertThat(f.forbrukatBelopp()).isEqualByComparingTo("833.33");
        assertThat(f.procent()).isEqualByComparingTo("25.0");
    }

    @Test
    void ramUtanTimmarUtanForbrukningArOk() {
        Forbrukning f = Forbrukningsberakning.berakna(BigDecimal.ZERO, BigDecimal.ZERO, bd("1000"));
        assertThat(f.status()).isEqualTo(Forbrukningsstatus.OK);
        assertThat(f.procent()).isEqualByComparingTo("0");
    }

    @Test
    void ramUtanTimmarMenMedForbrukningArOverskriden() {
        Forbrukning f = Forbrukningsberakning.berakna(BigDecimal.ZERO, bd("3"), bd("1000"));
        assertThat(f.status()).isEqualTo(Forbrukningsstatus.OVERSKRIDEN);
        assertThat(f.procent()).isNull();
    }

    @Test
    void negativaVardenAvvisas() {
        assertThatThrownBy(() -> Forbrukningsberakning.berakna(bd("10"), bd("-1"), bd("1000")))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> Forbrukningsberakning.berakna(bd("-10"), bd("1"), bd("1000")))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> Forbrukningsberakning.berakna(bd("10"), bd("1"), bd("-1")))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void varstaStatusVinner() {
        assertThat(Forbrukningsstatus.OK.varsta(Forbrukningsstatus.VARNING)).isEqualTo(Forbrukningsstatus.VARNING);
        assertThat(Forbrukningsstatus.OVERSKRIDEN.varsta(Forbrukningsstatus.OK)).isEqualTo(Forbrukningsstatus.OVERSKRIDEN);
    }
}
