-- Exempeldata för demo. Laddas bara när db/demo finns i SPRING_FLYWAY_LOCATIONS.
-- Påhittade skolor och personer.

INSERT INTO konsult (id, namn) VALUES
    (1, 'Anna Berg'),
    (2, 'Erik Lund'),
    (3, 'Sara Holm'),
    (4, 'Jonas Ek');
SELECT setval('konsult_id_seq', 4);

INSERT INTO uppdrag (id, kund, namn, startdatum, slutdatum, avtalade_timmar, timpris) VALUES
    -- Går bra: cirka 60 % förbrukat.
    (1, 'Björkdalens gymnasium', 'Programmering 1, ht 2026', '2026-09-01', '2027-01-15', 240, 950),
    -- Varning: över 80 % förbrukat.
    (2, 'Sjöviks yrkeshögskola', 'Webbutveckling, ht 2026', '2026-09-01', '2026-12-18', 160, 1100),
    -- Överskridet: mer timmar än sålt.
    (3, 'Ekhamns folkhögskola', 'Digital kompetens', '2026-10-05', '2026-12-18', 80, 900);
SELECT setval('uppdrag_id_seq', 3);

-- Uppdrag 1: Anna 8 h/vecka v.36-50, Erik 2 h/vecka v.40-50 = 120 + 22 = 142 h
INSERT INTO tidrapport (uppdrag_id, konsult_id, ar, vecka, timmar)
SELECT 1, 1, 2026, v, 8 FROM generate_series(36, 50) AS v;
INSERT INTO tidrapport (uppdrag_id, konsult_id, ar, vecka, timmar)
SELECT 1, 2, 2026, v, 2 FROM generate_series(40, 50) AS v;

-- Uppdrag 2: Sara 9 h/vecka v.36-50 = 135 h (84 %)
INSERT INTO tidrapport (uppdrag_id, konsult_id, ar, vecka, timmar)
SELECT 2, 3, 2026, v, 9 FROM generate_series(36, 50) AS v;

-- Uppdrag 3: Jonas 8 h/vecka v.41-50 och Erik 4 h/vecka v.45-50 = 80 + 24 = 104 h (130 %)
INSERT INTO tidrapport (uppdrag_id, konsult_id, ar, vecka, timmar)
SELECT 3, 4, 2026, v, 8 FROM generate_series(41, 50) AS v;
INSERT INTO tidrapport (uppdrag_id, konsult_id, ar, vecka, timmar)
SELECT 3, 2, 2026, v, 4 FROM generate_series(45, 50) AS v;
