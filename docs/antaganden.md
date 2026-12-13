# Antaganden

Comerit svarar inte på frågor under perioden. Allt nedan är egna antaganden, med motivering.
Antaganden som ändras senare stryks inte, de markeras med vad som hände.

## Antaganden vid start (13 dec, före kursmodellen)

| # | Antagande | Motivering |
|---|---|---|
| A1 | ~~Ett uppdrag har en avtalad ram i timmar och ett avtalat timpris.~~ **Höll inte, se A12.** Ramen i kronor är timmar × timpris. | Caset säger att uppdrag säljs "på avtalade timmar". Ett timpris är det enklaste sättet att få fram både timmar och kronor. |
| A2 | Timmar registreras som en summa per konsult, ~~uppdrag~~ **kurs** och ISO-vecka. En ny registrering för samma kombination ersätter den gamla. | Caset säger "per konsult och vecka". Att ersätta i stället för att lägga till gör att en felregistrering rättas genom att skriva rätt värde. |
| A3 | Varning visas när 80 % av ramen är förbrukad. Vid 100 % är ramen förbrukad och över 100 % är den överskriden. | "Varning innan ramen tar slut" kräver en tröskel. 80 % ger tid att agera på ett uppdrag som pågår några månader. Tröskeln är en konstant och lätt att ändra. |
| A4 | Det går att registrera timmar även när ramen är slut. Systemet varnar men stoppar inte. | Timmarna är redan arbetade. Att stoppa registreringen skulle dölja problemet i stället för att visa det, vilket är just det kunden vill undvika. |
| A5 | En vecka räknas till den månad där veckans torsdag ligger. | Timmar finns bara per vecka, inte per dag. Torsdagsregeln är samma som ISO 8601 använder för veckonummer, och den gör att varje vecka hamnar i exakt en månad. Inga timmar faktureras två gånger eller tappas. |
| A6 | Fakturaunderlaget tar med alla registrerade timmar för månaden till avtalat timpris, även timmar över ramen. Uppdrag över ramen markeras. | Om timmar över ramen ska faktureras är ett affärsbeslut. Underlaget ska visa verkligheten och låta Comerit besluta. |
| A7 | Ingen inloggning. | Kunden har inte bett om det, och det är ett internt verktyg. Står som känd brist. |
| A8 | Inköpspris per konsult (per timme eller vecka) byggs inte. | De fyra flödena gäller sålda timmar och fakturering till skolan. Att följa förbrukade timmar mot sålda löser problemet att man köper mer än man sålt. |
| A9 | Belopp anges i SEK exklusive moms. | Fakturaunderlag till skolor brukar anges exklusive moms. Momsen läggs på i ekonomisystemet. |

## Antaganden efter kravändringen 7 dec

| # | Antagande | Motivering |
|---|---|---|
| A10 | Uppdragets status är den allvarligaste bland kurserna, inte statusen för summan. | En kurs kan vara överskriden medan uppdraget totalt har gott om timmar kvar. Det är just den situationen kunden vill upptäcka. |
| A11 | Vid migreringen får varje befintligt uppdrag en kurs med uppdragets namn och hela den gamla ramen. | Gamla timmar saknar uppgift om kurs. Att gissa fördelning skulle kunna flytta timmar fel. En kurs per uppdrag gör att inga timmar försvinner eller dubbleras, och totalerna blir exakt desamma som före. |
| A12 | Ramen och timpriset ligger på kursen, inte på uppdraget. Uppdragets ram är summan av kurserna. | Kravändringen säger att varje kurs har egen avtalad ram. Olika kurser kan ha olika pris. |
| A13 | Uppdragets status i fakturaunderlaget räknas på de kurser som har timmar i månaden. | Underlaget gäller det som faktureras. Hela uppdragets status syns i uppdragslistan. |

## Antaganden som inte höll

- **A1** byggde på att avtalet gäller uppdraget som helhet. Efter 7 dec gäller ramen per kurs.
  Det krävde ny tabell, migrering av data och ändringar i alla fyra flöden.
- **A2** gällde uppdrag. Nu kurs. Själva regeln (en rad per vecka som ersätts) höll.
