# Planering och estimering (ursprunglig)

> Det här dokumentet är den ursprungliga planen. Det skrivs inte om i efterhand.
> Utfallet jämförs i [utfall.md](utfall.md).

Skriven: söndag 13 december 2026. Deadline: torsdag 17 december 23.59.

Planen skrevs när både caset (30 nov) och kravändringen (7 dec) var publicerade.
För att ändå kunna mäta vad ändringen kostar estimeras och byggs arbetet i två steg:

1. **Version 1** bygger caset som det beskrevs från början: timmar registreras per uppdrag.
2. **Kravändringen** byggs ovanpå version 1, som om den kom efteråt: kurser införs och
   befintliga timmar migreras med en databasmigrering.

Så blir det möjligt att peka på exakt vilka commits och filer ändringen rörde.

## Prioriterad kravlista

| Prio | Krav | Källa | Kommentar |
|---|---|---|---|
| 1 | Registrera timmar per konsult och vecka | Flöde 2 | Utan data finns inget att följa upp |
| 1 | Förbrukat mot avtalat med varning innan ramen tar slut | Flöde 3 | Kärnan i kundens problem |
| 1 | Automatiska tester på förbrukat mot avtalat | Leveranskrav | |
| 1 | `git clone` + `docker compose up` räcker | Leveranskrav | |
| 2 | Se uppdrag med ram i timmar och kronor | Flöde 1 | Enkelt när datamodellen finns |
| 2 | Fakturaunderlag för vald månad | Flöde 4 | Kräver regel för veckor över månadsskifte |
| 2 | Timmar per kurs, migrering av befintliga timmar | Ändring 7 dec | Får inte tappa eller dubblera timmar |
| 2 | Fakturaunderlag per uppdrag och per kurs | Ändring 7 dec | |
| 3 | README, datamodell, kända brister | Leveranskrav | Skrivs löpande |
| 3 | Enkla formulär för att lägga upp uppdrag, kurser och konsulter | Underförstått | Behövs för att kunna använda flöde 1–2 |

### Medvetet bortvalt

- Inloggning och behörigheter. Kunden har inte bett om det och ett internt verktyg för ett litet bolag kan klara sig utan i första versionen. Står som känd brist.
- Inköpspris och marginal per konsult. De fyra flödena gäller den sålda ramen och fakturering till skolan.
- Avtal som dokument (Word-filer). Bara siffrorna i avtalet behövs för uppföljningen.
- Export till ekonomisystem, e-postaviseringar, redigeringshistorik.

## Estimat

| # | Uppgift | Estimat (h) |
|---|---|---|
| 1 | Repo, planering, projektstruktur | 1 |
| 2 | Backend v1: datamodell, migrering, API för uppdrag, konsulter, tidrapporter | 3 |
| 3 | Beräkning förbrukat mot avtalat + tester | 2 |
| 4 | Fakturaunderlag per månad + tester | 2 |
| 5 | Frontend v1: uppdragslista, registrering, förbrukning, fakturaunderlag | 4 |
| 6 | Docker compose (Postgres, backend, frontend) | 1,5 |
| 7 | Dokumentation: README, datamodell, antaganden, kända brister | 1,5 |
| | **Summa version 1** | **15** |
| 8 | Kravändring: kurser i datamodell och migrering av timmar | 2 |
| 9 | Kravändring: test som bevisar att inga timmar försvinner eller dubbleras | 1,5 |
| 10 | Kravändring: API, beräkning och fakturaunderlag per kurs | 2 |
| 11 | Kravändring: frontend per kurs | 2 |
| 12 | Kravändring: uppdatera dokumentation | 1 |
| | **Summa kravändring** | **8,5** |
| | **Totalt** | **23,5** |

## Tidsplan

| Dag | Mål |
|---|---|
| Sön 13 dec | Planering, version 1 av backend och frontend, docker compose |
| Mån 14 dec | Kravändringen: kurser, migrering, tester |
| Tis 15 dec | Dokumentation, kända brister, städning |
| Ons 16 dec | Skriftlig redogörelse och demo-manus |
| Tor 17 dec | Spela in demo, lämna in. Buffert |

## Risker vid start

| Risk | Sannolikhet | Konsekvens | Åtgärd |
|---|---|---|---|
| Migreringen tappar eller dubblerar timmar | Medel | Hög, fel faktura | Kontroll i migreringen som avbryter vid avvikelse, plus automatiskt test |
| Veckor som spänner över två månader ger fel fakturaunderlag | Hög | Medel | Tydlig regel (ISO-torsdag), testad och dokumenterad |
| `docker compose up` fungerar inte på annan dator | Medel | Hög, leveranskrav | Bygga allt i containrar, inga lokala beroenden |
| Tiden räcker inte | Medel | Medel | Kärnflödena först, dokumentation löpande |

## Antaganden vid start

Se [antaganden.md](antaganden.md). Antagandena skrivs ned där med motivering och markeras om de ändras.
