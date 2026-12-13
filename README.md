# Comerit uppdragsuppföljning

Ett internt verktyg för Comerit AB som visar hur mycket av varje sålt uppdrag som är förbrukat,
**medan uppdraget pågår**. Bolaget har två gånger upptäckt att man köpt in fler timmar än man sålt
först när fakturan kom. Verktyget varnar innan ramen tar slut.

Leveransen omfattar exakt de fyra flöden kunden bad om:

1. **Se varje uppdrag** med avtalad ram i timmar och kronor, uppdelat per kurs.
2. **Registrera timmar** per konsult, kurs och vecka.
3. **Se förbrukat mot avtalat** med varning vid 80 % och tydlig markering när ramen är slut eller överskriden.
4. **Ta fram fakturaunderlag** för en vald månad, med summa per uppdrag och per kurs.

## Kom igång

Kräver Docker (Docker Desktop eller motsvarande).

```bash
git clone https://github.com/Melle1010/comerit-uppdragsuppfoljning.git
cd comerit-uppdragsuppfoljning
docker compose up
```

Första gången tar bygget några minuter. Öppna sedan **http://localhost:3000**.

| Tjänst | Adress |
|---|---|
| Webbgränssnitt | http://localhost:3000 |
| Backend (API) | http://localhost:8080/api/uppdrag |
| Postgres | localhost:5432, databas/användare/lösenord `comerit` |

Databasen fylls med påhittad exempeldata: fyra uppdrag, sex kurser och fyra konsulter, där
en kurs är överskriden och två har passerat varningsgränsen. Börja om från tom databas med
`docker compose down -v`.

## Så används det

- **Uppdrag:** listan visar varje uppdrag med dess kurser, ram, vad som är kvar och en stapel för
  förbrukat mot avtalat. Strecket i stapeln är varningsgränsen på 80 %. Klicka på ett uppdrag för
  att se kurser och registrerade timmar, eller lägga till en kurs.
- **Registrera timmar:** välj kurs, konsult, vecka och antal timmar. Registrerar du samma
  konsult, kurs och vecka igen ersätts timmarna, så ett fel rättas genom att skriva rätt värde.
- **Fakturaunderlag:** välj månad. Underlaget visar timmar och belopp per konsult, summa per kurs,
  summa per uppdrag och total.

## Tester

Logiken som räknar förbrukat mot avtalat och fakturaunderlaget är skild från databasen och testad
med enhetstester. Integrationstester kör API och migreringar mot en riktig Postgres i Docker.

```bash
cd backend
mvn test        # kräver Java 21 och att Docker körs
```

| Testklass | Vad den testar |
|---|---|
| `ForbrukningsberakningTest` | Status vid gränserna (79,99 %, 80 %, 100 %, 100,01 %), timmar och kronor, summering av kurser till uppdrag, att en överskriden kurs inte döljs. |
| `IsoVeckaTest` | Vilken månad en vecka faktureras i, även över månads- och årsskiften och vecka 53. |
| `FakturaunderlagsberakningTest` | Summa per konsult, kurs och uppdrag, att varje vecka hamnar i exakt en månad, status vid månadens slut. |
| `KursmigreringTest` | Att migreringen till kurser varken tappar eller dubblerar timmar, rad för rad. |
| `ApiIntegrationTest` | Hela kedjan från HTTP till databas. |

## Teknik och struktur

Java 21 och Spring Boot 4 i backend, React 19 med TypeScript och Vite i frontend, Postgres 17
som databas. Schemat hanteras med Flyway.

```
backend/
  src/main/java/se/comerit/uppfoljning/
    berakning/   Förbrukat mot avtalat och ISO-veckor. Ren logik, inga beroenden.
    faktura/     Fakturaunderlag (beräkning + API)
    uppdrag/ kurs/ konsult/ tidrapport/   API och databasåtkomst per begrepp
  src/main/resources/db/
    migration/   Schemat (V1 grundschema, V3 kurser)
    demo/        Exempeldata (V2, V4), bara i docker compose
frontend/        React-gränssnittet, serveras av nginx som också skickar /api till backend
docs/            Planering, antaganden, datamodell, kända brister, utfall
```

### API

| Metod | Sökväg | Beskrivning |
|---|---|---|
| GET | `/api/uppdrag` | Alla uppdrag med kurser och förbrukning |
| GET | `/api/uppdrag/{id}` | Ett uppdrag med tidrapporter |
| POST | `/api/uppdrag` | Skapa uppdrag |
| POST | `/api/uppdrag/{id}/kurser` | Lägg till kurs med ram och timpris |
| GET, POST | `/api/konsulter` | Lista och skapa konsulter |
| POST | `/api/tidrapporter` | Registrera timmar (ersätter samma konsult, kurs och vecka) |
| DELETE | `/api/tidrapporter/{id}` | Ta bort en tidrapport |
| GET | `/api/fakturaunderlag?manad=2026-11` | Fakturaunderlag för en månad |

## Dokumentation

- [Planering och estimat](docs/planering.md), den ursprungliga planen, orörd
- [Antaganden](docs/antaganden.md) med motivering, och vilka som inte höll efter 7 december
- [Datamodell](docs/datamodell.md) före och efter kravändringen
- [Kända brister](docs/kanda-brister.md)
- [Utfall](docs/utfall.md) jämfört med planen

## Kravändringen 7 december

Timmar ska redovisas per kurs i stället för per uppdrag. Ändringen syns i git-historiken:

| Commit | Innehåll |
|---|---|
| `2360420` | Planering, estimat och antaganden innan bygget |
| `de5c539` | Version 1 klar: timmar per uppdrag |
| `e6938e0` | Kravändringen: kurser, migrering av befintliga timmar, fakturaunderlag per kurs |

Jämför före och efter med `git diff de5c539 e6938e0`.
