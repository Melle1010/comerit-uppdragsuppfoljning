package se.comerit.uppfoljning.tidrapport;

import java.math.BigDecimal;

public record Tidrapport(long id, long uppdragId, long konsultId, String konsultNamn, int ar, int vecka, BigDecimal timmar) {
}
