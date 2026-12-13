package se.comerit.uppfoljning.faktura;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.DayOfWeek;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

import se.comerit.uppfoljning.berakning.Forbrukningsberakning;
import se.comerit.uppfoljning.berakning.IsoVecka;

/** Bygger fakturaunderlag ur registrerade timmar. Ren logik utan databas. */
public final class Fakturaunderlagsberakning {

    /** En registrerad tidrapport. */
    public record TimRad(long uppdragId, long konsultId, String konsultNamn, IsoVecka vecka, BigDecimal timmar) {
    }

    /** Uppdragets avtal. */
    public record Uppdragsavtal(long uppdragId, String kund, String namn, BigDecimal avtaladeTimmar, BigDecimal timpris) {
    }

    private Fakturaunderlagsberakning() {
    }

    /** Veckorna vars timmar faktureras i månaden, dvs. veckorna vars torsdag ligger i månaden. */
    public static List<IsoVecka> veckorIManad(YearMonth manad) {
        List<IsoVecka> veckor = new ArrayList<>();
        for (var dag = manad.atDay(1); !dag.isAfter(manad.atEndOfMonth()); dag = dag.plusDays(1)) {
            if (dag.getDayOfWeek() == DayOfWeek.THURSDAY) {
                veckor.add(IsoVecka.av(dag));
            }
        }
        return veckor;
    }

    /**
     * @param manad    månaden som ska faktureras
     * @param timmar   alla registrerade timmar (även andra månader, behövs för ramens status)
     * @param avtal    avtal per uppdrags-id
     */
    public static Fakturaunderlag berakna(YearMonth manad, List<TimRad> timmar, Map<Long, Uppdragsavtal> avtal) {
        Map<Long, List<TimRad>> manadensTimmar = timmar.stream()
                .filter(t -> t.vecka().faktureringsmanad().equals(manad))
                .collect(Collectors.groupingBy(TimRad::uppdragId, TreeMap::new, Collectors.toList()));

        List<Fakturaunderlag.UppdragUnderlag> uppdrag = new ArrayList<>();
        for (var entry : manadensTimmar.entrySet()) {
            Uppdragsavtal a = avtal.get(entry.getKey());
            if (a == null) {
                throw new IllegalStateException("Avtal saknas för uppdrag " + entry.getKey());
            }
            uppdrag.add(uppdragUnderlag(a, entry.getValue(), forbrukatTillOchMed(manad, a.uppdragId(), timmar)));
        }
        uppdrag.sort(Comparator.comparing(Fakturaunderlag.UppdragUnderlag::kund)
                .thenComparing(Fakturaunderlag.UppdragUnderlag::namn));

        return new Fakturaunderlag(
                manad,
                veckorIManad(manad),
                uppdrag,
                summa(uppdrag.stream().map(Fakturaunderlag.UppdragUnderlag::summaTimmar).toList()),
                summa(uppdrag.stream().map(Fakturaunderlag.UppdragUnderlag::summaBelopp).toList()));
    }

    private static Fakturaunderlag.UppdragUnderlag uppdragUnderlag(Uppdragsavtal a, List<TimRad> rader, BigDecimal forbrukatTotalt) {
        Map<Long, List<TimRad>> perKonsult = rader.stream()
                .collect(Collectors.groupingBy(TimRad::konsultId, TreeMap::new, Collectors.toList()));

        List<Fakturaunderlag.KonsultRad> konsultRader = perKonsult.values().stream()
                .map(r -> {
                    BigDecimal t = summa(r.stream().map(TimRad::timmar).toList());
                    return new Fakturaunderlag.KonsultRad(r.get(0).konsultId(), r.get(0).konsultNamn(), t, belopp(t, a.timpris()));
                })
                .sorted(Comparator.comparing(Fakturaunderlag.KonsultRad::konsultNamn))
                .toList();

        BigDecimal summaTimmar = summa(konsultRader.stream().map(Fakturaunderlag.KonsultRad::timmar).toList());
        return new Fakturaunderlag.UppdragUnderlag(
                a.uppdragId(), a.kund(), a.namn(), a.timpris(), konsultRader,
                summaTimmar,
                summa(konsultRader.stream().map(Fakturaunderlag.KonsultRad::belopp).toList()),
                Forbrukningsberakning.status(a.avtaladeTimmar(), forbrukatTotalt));
    }

    private static BigDecimal forbrukatTillOchMed(YearMonth manad, long uppdragId, List<TimRad> timmar) {
        return summa(timmar.stream()
                .filter(t -> t.uppdragId() == uppdragId)
                .filter(t -> !t.vecka().faktureringsmanad().isAfter(manad))
                .map(TimRad::timmar)
                .toList());
    }

    static BigDecimal belopp(BigDecimal timmar, BigDecimal timpris) {
        return timmar.multiply(timpris).setScale(2, RoundingMode.HALF_UP);
    }

    private static BigDecimal summa(List<BigDecimal> tal) {
        return tal.stream().reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
