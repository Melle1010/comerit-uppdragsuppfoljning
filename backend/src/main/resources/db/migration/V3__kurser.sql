-- Kravändring 7 dec: timmar redovisas per kurs, inte per uppdrag.
-- Ett uppdrag har flera kurser med var sin avtalad ram. En tidrapport hör till en kurs.
--
-- Befintliga timmar saknar uppgift om kurs. Varje befintligt uppdrag får därför en kurs
-- med uppdragets namn och hela den gamla ramen, och uppdragets timmar flyttas dit.
-- Kontrollen längre ned avbryter migreringen (och rullar tillbaka allt) om antalet rader
-- eller summan av timmar per uppdrag skiljer sig före och efter.

CREATE TABLE kurs (
    id              BIGSERIAL PRIMARY KEY,
    uppdrag_id      BIGINT        NOT NULL REFERENCES uppdrag (id),
    namn            VARCHAR(200)  NOT NULL,
    avtalade_timmar NUMERIC(10,2) NOT NULL CHECK (avtalade_timmar > 0),
    timpris         NUMERIC(10,2) NOT NULL CHECK (timpris >= 0),
    UNIQUE (uppdrag_id, namn)
);

CREATE TEMP TABLE fore_migrering ON COMMIT DROP AS
SELECT uppdrag_id, count(*) AS antal, sum(timmar) AS timmar
FROM tidrapport
GROUP BY uppdrag_id;

INSERT INTO kurs (uppdrag_id, namn, avtalade_timmar, timpris)
SELECT id, namn, avtalade_timmar, timpris
FROM uppdrag
ORDER BY id;

ALTER TABLE tidrapport ADD COLUMN kurs_id BIGINT REFERENCES kurs (id);

UPDATE tidrapport t
SET kurs_id = k.id
FROM kurs k
WHERE k.uppdrag_id = t.uppdrag_id;

ALTER TABLE tidrapport ALTER COLUMN kurs_id SET NOT NULL;

DO $$
DECLARE
    avvikelser INT;
BEGIN
    SELECT count(*) INTO avvikelser
    FROM fore_migrering f
    FULL JOIN (
        SELECT k.uppdrag_id, count(*) AS antal, sum(t.timmar) AS timmar
        FROM tidrapport t
        JOIN kurs k ON k.id = t.kurs_id
        GROUP BY k.uppdrag_id
    ) e ON e.uppdrag_id = f.uppdrag_id
    WHERE f.antal IS DISTINCT FROM e.antal
       OR f.timmar IS DISTINCT FROM e.timmar;

    IF avvikelser > 0 THEN
        RAISE EXCEPTION 'Migreringen av timmar till kurser stämmer inte för % uppdrag. Inget har ändrats.', avvikelser;
    END IF;
END $$;

ALTER TABLE tidrapport DROP CONSTRAINT tidrapport_uppdrag_id_konsult_id_ar_vecka_key;
ALTER TABLE tidrapport DROP COLUMN uppdrag_id;
-- En rad per konsult, kurs och vecka. En konsult kan ha flera kurser samma vecka.
ALTER TABLE tidrapport ADD CONSTRAINT tidrapport_kurs_konsult_vecka_key UNIQUE (kurs_id, konsult_id, ar, vecka);
CREATE INDEX kurs_uppdrag_idx ON kurs (uppdrag_id);

-- Ramen ligger nu på kurserna.
ALTER TABLE uppdrag DROP COLUMN avtalade_timmar;
ALTER TABLE uppdrag DROP COLUMN timpris;
