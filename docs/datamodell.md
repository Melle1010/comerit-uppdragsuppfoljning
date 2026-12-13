# Datamodell

Databasen är Postgres. Schemat skapas och ändras bara med Flyway-migreringar i
[`backend/src/main/resources/db/migration`](../backend/src/main/resources/db/migration).

## Nuvarande modell (efter kravändringen 7 dec)

```mermaid
erDiagram
    UPPDRAG ||--o{ KURS : "har"
    KURS ||--o{ TIDRAPPORT : "har"
    KONSULT ||--o{ TIDRAPPORT : "rapporterar"

    UPPDRAG {
        bigint id PK
        varchar kund "skolan"
        varchar namn
        date startdatum
        date slutdatum
    }
    KURS {
        bigint id PK
        bigint uppdrag_id FK
        varchar namn "unik inom uppdraget"
        numeric avtalade_timmar "> 0"
        numeric timpris "kr exkl. moms"
    }
    KONSULT {
        bigint id PK
        varchar namn "unik"
    }
    TIDRAPPORT {
        bigint id PK
        bigint kurs_id FK
        bigint konsult_id FK
        int ar "ISO-år"
        int vecka "ISO-vecka 1-53"
        numeric timmar "> 0 och <= 168"
        timestamptz registrerad
    }
```

| Tabell | Beskrivning | Viktiga regler |
|---|---|---|
| `uppdrag` | Ett sålt uppdrag till en skola. | Slutdatum får inte vara före startdatum. |
| `kurs` | En kurs inom ett uppdrag med egen avtalad ram. | Ram i kronor = `avtalade_timmar × timpris`. Kursnamnet är unikt inom uppdraget. |
| `konsult` | En underkonsult som utför arbetet. | Namnet är unikt. |
| `tidrapport` | Nedlagda timmar för en konsult på en kurs under en vecka. | Unik på `(kurs_id, konsult_id, ar, vecka)`. Ny registrering för samma kombination ersätter timmarna. En konsult kan ha flera kurser samma vecka. |

### Det som räknas fram, inte lagras

Förbrukning och fakturaunderlag lagras inte, de räknas fram vid varje anrop. Då kan de aldrig
bli osynkade med tidrapporterna.

| Värde | Hur |
|---|---|
| Förbrukat för en kurs | Summan av kursens tidrapporter. |
| Status för en kurs | `OK` under 80 %, `VARNING` från 80 %, `FORBRUKAD` vid exakt 100 %, `OVERSKRIDEN` över 100 %. Se `Forbrukningsberakning`. |
| Uppdragets ram och förbrukning | Summan av kursernas timmar och belopp. |
| Uppdragets status | Den allvarligaste statusen bland kurserna (antagande A10). |
| Faktureringsmånad för en vecka | Månaden där veckans torsdag ligger (antagande A5). Se `IsoVecka`. |

## Ursprunglig modell (version 1, före 7 dec)

Commit `de5c539`. Ramen låg direkt på uppdraget och tidrapporterna pekade på uppdraget.

```mermaid
erDiagram
    UPPDRAG ||--o{ TIDRAPPORT : "har"
    KONSULT ||--o{ TIDRAPPORT : "rapporterar"
    UPPDRAG {
        bigint id PK
        varchar kund
        varchar namn
        date startdatum
        date slutdatum
        numeric avtalade_timmar
        numeric timpris
    }
    TIDRAPPORT {
        bigint id PK
        bigint uppdrag_id FK
        bigint konsult_id FK
        int ar
        int vecka
        numeric timmar
    }
```

## Migreringen mellan modellerna (V3)

[`V3__kurser.sql`](../backend/src/main/resources/db/migration/V3__kurser.sql) gör följande i en transaktion:

1. Skapar tabellen `kurs`.
2. Sparar antal tidrapporter och summa timmar per uppdrag i en temporär tabell.
3. Skapar en kurs per befintligt uppdrag, med uppdragets namn, ram och timpris (antagande A11).
4. Kopplar varje tidrapport till kursen för sitt uppdrag.
5. Jämför antal och summa per uppdrag med steg 2. Skiljer något avbryts migreringen och allt rullas tillbaka.
6. Tar bort `tidrapport.uppdrag_id` och flyttar ramen från `uppdrag` till `kurs`.

`KursmigreringTest` kör migreringen mot en riktig Postgres och jämför varje tidrapport före och
efter: samma id, konsult, vecka, timmar och samma uppdrag (via kursen).
