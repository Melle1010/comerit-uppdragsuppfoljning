-- Version 1: timmar registreras per uppdrag (caset som det beskrevs 30 nov).

CREATE TABLE konsult (
    id   BIGSERIAL PRIMARY KEY,
    namn VARCHAR(200) NOT NULL UNIQUE
);

CREATE TABLE uppdrag (
    id              BIGSERIAL PRIMARY KEY,
    kund            VARCHAR(200)  NOT NULL,
    namn            VARCHAR(200)  NOT NULL,
    startdatum      DATE          NOT NULL,
    slutdatum       DATE          NOT NULL,
    avtalade_timmar NUMERIC(10,2) NOT NULL CHECK (avtalade_timmar > 0),
    timpris         NUMERIC(10,2) NOT NULL CHECK (timpris >= 0),
    CHECK (slutdatum >= startdatum)
);

CREATE TABLE tidrapport (
    id          BIGSERIAL PRIMARY KEY,
    uppdrag_id  BIGINT       NOT NULL REFERENCES uppdrag (id),
    konsult_id  BIGINT       NOT NULL REFERENCES konsult (id),
    ar          INT          NOT NULL,
    vecka       INT          NOT NULL CHECK (vecka BETWEEN 1 AND 53),
    timmar      NUMERIC(6,2) NOT NULL CHECK (timmar > 0 AND timmar <= 168),
    registrerad TIMESTAMPTZ  NOT NULL DEFAULT now(),
    -- En rad per konsult, uppdrag och vecka (antagande A2).
    UNIQUE (uppdrag_id, konsult_id, ar, vecka)
);

CREATE INDEX tidrapport_konsult_idx ON tidrapport (konsult_id);
