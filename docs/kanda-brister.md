# Kända brister

Sorterat efter hur mycket de påverkar kunden. Det mesta är medvetna bortval för att hålla
leveransen inom de fyra flödena.

## Säkerhet

1. **Ingen inloggning eller behörighet.** Alla som når adressen kan läsa och ändra allt, även
   fakturaunderlag. Måste lösas före driftsättning, t.ex. med inloggning via bolagets
   Microsoft- eller Google-konto.
2. **Lösenord i klartext i `docker-compose.yml`** och databasens port 5432 är öppen mot värddatorn.
   Bra för utveckling, inte för drift. Lösenord ska komma från hemligheter och porten stängas.
3. **Ingen ändringslogg.** Det syns inte vem som registrerade eller ändrade timmar. För
   fakturering är spårbarhet viktigt.
4. Ingen HTTPS. Förutsätter en proxy med certifikat framför i drift.

## Funktion

5. **Uppdrag, kurser och konsulter kan bara skapas**, inte ändras eller tas bort. Ett felskrivet
   timpris måste rättas direkt i databasen.
6. **Migrerade kurser heter som uppdraget.** Timmar från före kravändringen saknar uppgift om kurs.
   Hade ett gammalt uppdrag egentligen flera kurser måste timmarna fördelas för hand. Det finns
   ingen data att göra det automatiskt (antagande A11).
7. **Ingen kontroll att veckan ligger inom uppdragets period.** Timmar kan registreras på en
   vecka efter att uppdraget slutat.
8. **Veckor över ett månadsskifte faktureras helt i torsdagens månad** (antagande A5). Kräver
   skolan exakt fördelning per dag behöver timmarna registreras per dag.
9. **Timmar över ramen tas med i fakturaunderlaget** och markeras, men spärras inte (antagande A4 och A6).
10. Varningsgränsen 80 % är fast i koden (`Forbrukningsberakning.VARNINGSGRANS`), inte en inställning.
11. Fakturaunderlaget kan inte exporteras till PDF eller ekonomisystem. Det går att skriva ut från webbläsaren.
12. Ingen prognos ("med nuvarande takt tar ramen slut vecka 3"). Hade varit nästa steg för att
    varna ännu tidigare.

## Teknik

13. **Frontend saknar automatiska tester.** Den har testats för hand. Logiken som räknar ligger i
    backend och är testad där.
14. `docker compose build` kör inte testerna, eftersom integrationstesterna själva behöver Docker.
    Kör `mvn test` i `backend/` separat.
15. Fakturaunderlaget läser alla tidrapporter och räknar i Java. Det räcker gott för ett bolag med
    några tusen rader per år, men skulle behöva filtreras i databasen vid större volymer.
16. Exempeldata ligger som Flyway-migreringar i `db/demo` och slås på i `docker-compose.yml`. I drift
    ska `db/demo` tas bort ur `SPRING_FLYWAY_LOCATIONS` innan databasen skapas första gången.
17. "Ta bort" på en tidrapport frågar inte om bekräftelse.
18. Aktuell vecka i formuläret räknas i webbläsarens tidszon.
