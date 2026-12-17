# Utfall jämfört med planeringen

Planen finns orörd i [planering.md](planering.md). Det här dokumentet jämför den med vad som hände.

## Viktigt om tiden

Koden skrevs med AI-assistans (Claude) den 13 december. Estimatet i planeringen gällde arbete
utan AI. Tiden nedan är därför inte jämförbar timme för timme. Det som går att jämföra är
**omfattningen**: hur mycket av koden kravändringen rörde (se nästa avsnitt).

| # | Uppgift | Estimat (h) | AI-tid (min) |
|---|---|---|---|
| 1 | Repo, planering, projektstruktur | 1 | 10 |
| 2–4 | Backend v1 med beräkning, fakturaunderlag och tester | 7 | 10 |
| 5–6 | Frontend v1 och docker compose | 5,5 | 10 |
| 7 | Dokumentation | 1,5 | 10 |
| | **Version 1** | **15** | |
| 8–12 | Kravändringen: kurser, migrering, test, API, frontend, dokumentation | 8,5 | 15 |
| | **Totalt** | **23,5** | |

### Min egen tid loggades inte

Jag förde ingen löpande tidslogg över min egen tid (granskning av koden, test i webbläsaren,
skriftlig redogörelse och demo). Därför redovisas den inte här, i stället för att uppskattas i
efterhand.

Det är en brist i uppföljningen. Med en logg från start hade jag kunnat jämföra estimatet med
verklig tid per uppgift och se var estimatet slog fel. Nästa gång skulle jag föra en enkel logg
per arbetspass (datum, uppgift, tid) från första dagen, särskilt när AI gör att tiden fördelas
annorlunda än i estimatet: mindre tid på att skriva kod, mer på att granska och förstå den.

## Vad kravändringen kostade i kod

Jämförelse mellan version 1 (commit `de5c539`) och kravändringen (commit `e6938e0`):

| | Version 1 | Kravändringen |
|---|---|---|
| Filer | 54 nya | 27 ändrade eller nya |
| Rader | ca 2 500 nya (inkl. konfiguration) | 904 tillagda, 180 borttagna |

Kravändringen rörde alla fyra flödena, eftersom ramen flyttade från uppdrag till kurs:

- **Datamodell:** ny tabell `kurs`, migrering V3 som flyttar timmar och kontrollerar summor.
- **Beräkning:** ny funktion som summerar kurser till uppdrag (`Forbrukningsberakning.summera`).
  Själva regeln för förbrukat mot avtalat behövde **inte** ändras.
- **Fakturaunderlag:** en nivå till (uppdrag → kurs → konsult).
- **API och frontend:** registrering mot kurs i stället för uppdrag, nytt formulär för kurser.
- **Tester:** nytt migreringstest, nya tester för summering per kurs och uppdrag.

## Vad gjorde ändringen lätt eller svår

Lätt:

- Beräkningen av förbrukat mot avtalat låg i en egen klass utan databas
  (`Forbrukningsberakning`). Den kunde återanvändas per kurs utan ändring, och testerna för
  den behövde inte röras.
- Fakturamånad per vecka låg i `IsoVecka` och påverkades inte alls.
- Flyway gjorde det naturligt att uttrycka ändringen som en ny migrering i stället för att skriva om schemat.

Svårt:

- Ramen låg på `uppdrag` i både databas, API-svar och frontend-typer. Den fick flyttas på alla ställen.
- Att bevisa att inga timmar försvann krävde ett test som kör den gamla och den nya modellen mot
  en riktig Postgres (Testcontainers).

## Om jag vetat från början

Med kurser från start hade migreringen (uppgift 8–9) inte behövts, och API och frontend hade
byggts en gång. Grov uppskattning: totalt cirka 18 timmar i stället för 23,5, alltså att
ändringen i efterhand kostade ungefär 5–6 timmar extra jämfört med att bygga rätt från början.

## Avvikelser från planen

- Tidsplanen hölls före schemat: både version 1 och kravändringen blev klara 13 december.
- Planerad dokumentation (README, datamodell, kända brister) blev klar samma dag.
- Ingenting i den prioriterade kravlistan valdes bort.
