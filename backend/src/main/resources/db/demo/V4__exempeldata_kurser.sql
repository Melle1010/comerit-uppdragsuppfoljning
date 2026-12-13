-- Exempeldata efter kravändringen: ett uppdrag med flera kurser,
-- och en konsult som arbetar på två kurser samma vecka.

INSERT INTO uppdrag (id, kund, namn, startdatum, slutdatum) VALUES
    (4, 'Norrbacka gymnasium', 'IT-spåret, ht 2026', '2026-09-14', '2027-01-22');
SELECT setval('uppdrag_id_seq', 4);

INSERT INTO kurs (uppdrag_id, namn, avtalade_timmar, timpris) VALUES
    (4, 'Webbserverprogrammering 1', 60, 1000),
    (4, 'Databaser', 40, 1000),
    (4, 'Nätverksteknik', 30, 1050);

-- Anna: Webbserverprogrammering 3 h och Databaser 3 h varje vecka v.38-49
INSERT INTO tidrapport (kurs_id, konsult_id, ar, vecka, timmar)
SELECT k.id, 1, 2026, v, 3
FROM kurs k, generate_series(38, 49) AS v
WHERE k.uppdrag_id = 4 AND k.namn IN ('Webbserverprogrammering 1', 'Databaser');

-- Sara: Nätverksteknik 2 h/vecka v.40-49
INSERT INTO tidrapport (kurs_id, konsult_id, ar, vecka, timmar)
SELECT k.id, 3, 2026, v, 2
FROM kurs k, generate_series(40, 49) AS v
WHERE k.uppdrag_id = 4 AND k.namn = 'Nätverksteknik';
