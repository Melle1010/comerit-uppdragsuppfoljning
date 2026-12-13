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
import se.comerit.uppfoljning.berakning.Forbrukningsstatus;
import se.comerit.uppfoljning.berakning.IsoVecka;
import se.comerit.uppfoljning.faktura.Fakturaunderlag.KonsultRad;
import se.comerit.uppfoljning.faktura.Fakturaunderlag.KursUnderlag;
import se.comerit.uppfoljning.faktura.Fakturaunderlag.UppdragUnderlag;

/** Bygger fakturaunderlag ur registrerade timmar. Ren logik utan databas. */
public final class Fakturaunderlagsberakning {

    /** En registrerad tidrapport. */
    public record TimRad(long kursId, long konsultId, String konsultNamn, IsoVecka vecka, BigDecimal timmar) {
    }

    /** Kursens avtal och vilket uppdrag den hör till. */
    public record Kursavtal(
            long kursId,
            long uppdragId,
            String kund,
            String uppdragNamn,
            String kursNamn,
            BigDecimal avtaladeTimmar,
            BigDecimal timpris) {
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
     * @param manad  månaden som ska faktureras
     * @param timmar alla registrerade timmar (även andra månader, behövs för ramens status)
     * @param avtal  avtal per kurs-id
     */
    public static Fakturaunderlag berakna(YearMonth manad, List<TimRad> timmar, Map<Long, Kursavtal> avtal) {
        Map<Long, List<TimRad>> manadensTimmarPerKurs = timmar.stream()
                .filter(t -> t.vecka().faktureringsmanad().equals(manad))
                .collect(Collectors.groupingBy(TimRad::kursId, TreeMap::new, Collectors.toList()));

        Map<Long, List<KursUnderlag>> kurserPerUppdrag = new TreeMap<>();
        for (var entry : manadensTimmarPerKurs.entrySet()) {
            Kursavtal a = avtal.get(entry.getKey());
            if (a == null) {
                throw new IllegalStateException("Avtal saknas för kurs " + entry.getKey());
            }
            KursUnderlag kurs = kursUnderlag(a, entry.getValue(), forbrukatTillOchMed(manad, a.kursId(), timmar));
            kurserPerUppdrag.computeIfAbsent(a.uppdragId(), id -> new ArrayList<>()).add(kurs);
        }

        List<UppdragUnderlag> uppdrag = kurserPerUppdrag.entrySet().stream()
                .map(e -> uppdragUnderlag(avtal.get(e.getValue().get(0).kursId()), e.getValue()))
                .sorted(Comparator.comparing(UppdragUnderlag::kund).thenComparing(UppdragUnderlag::namn))
                .toList();

        return new Fakturaunderlag(
                manad,
                veckorIManad(manad),
                uppdrag,
                summa(uppdrag.stream().map(UppdragUnderlag::summaTimmar).toList()),
                summa(uppdrag.stream().map(UppdragUnderlag::summaBelopp).toList()));
    }

    private static UppdragUnderlag uppdragUnderlag(Kursavtal nagonKurs, List<KursUnderlag> kurser) {
        List<KursUnderlag> sorterade = kurser.stream().sorted(Comparator.comparing(KursUnderlag::namn)).toList();
        return new UppdragUnderlag(
                nagonKurs.uppdragId(),
                nagonKurs.kund(),
                nagonKurs.uppdragNamn(),
                sorterade,
                summa(sorterade.stream().map(KursUnderlag::summaTimmar).toList()),
                summa(sorterade.stream().map(KursUnderlag::summaBelopp).toList()),
                sorterade.stream().map(KursUnderlag::statusVidManadensSlut)
                        .reduce(Forbrukningsstatus.OK, Forbrukningsstatus::varsta));
    }

    private static KursUnderlag kursUnderlag(Kursavtal a, List<TimRad> rader, BigDecimal forbrukatTotalt) {
        Map<Long, List<TimRad>> perKonsult = rader.stream()
                .collect(Collectors.groupingBy(TimRad::konsultId, TreeMap::new, Collectors.toList()));

        List<KonsultRad> konsultRader = perKonsult.values().stream()
                .map(r -> {
                    BigDecimal t = summa(r.stream().map(TimRad::timmar).toList());
                    return new KonsultRad(r.get(0).konsultId(), r.get(0).konsultNamn(), t, belopp(t, a.timpris()));
                })
                .sorted(Comparator.comparing(KonsultRad::konsultNamn))
                .toList();

        return new KursUnderlag(
                a.kursId(), a.kursNamn(), a.timpris(), konsultRader,
                summa(konsultRader.stream().map(KonsultRad::timmar).toList()),
                summa(konsultRader.stream().map(KonsultRad::belopp).toList()),
                Forbrukningsberakning.status(a.avtaladeTimmar(), forbrukatTotalt));
    }

    private static BigDecimal forbrukatTillOchMed(YearMonth manad, long kursId, List<TimRad> timmar) {
        return summa(timmar.stream()
                .filter(t -> t.kursId() == kursId)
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
