# Nebezpečné látky a značky (Android, Kotlin + Jetpack Compose)

Offline aplikace: databáze bezpečnostních značek a vyhledávání látek podle UN čísla a Kemlerova kódu.

## Jak sestavit
1. Otevřete složku v Android Studiu (aktuální stabilní verze, JDK 17+). Studio samo stáhne Gradle, Android SDK 35 a závislosti.
2. Pokud Studio nabídne upgrade AGP/Kotlin/Compose verzí, můžete potvrdit.
3. `Build > Build APK(s)` nebo `./gradlew assembleDebug` (wrapper si Studio vytvoří).
4. APK: `app/build/outputs/apk/debug/app-debug.apk`. minSdk = 35 (Android 15).

## Struktura
- `data/` – Room entity, DAO, databáze, repozitář; `data/seed/` – přibalená data (značky, látky)
- `domain/Kemler.kt` – dekódování Kemlerova kódu a tříd ADR podle pevných pravidel ADR
- `ui/viewmodel/` – MVVM; `ui/screens/` – obrazovky; `ui/components/SignIcon.kt` – vektorové vykreslení značek
- `ui/AppRoot.kt` – Navigation Compose + spodní lišta se dvěma záložkami

## STAV A OMEZENÍ (čtěte před použitím)
- **Projekt nebyl přeložen ani spuštěn.** Prostředí, ve kterém vznikl, nemělo Android SDK ani přístup k Maven/Google repozitářům. Při prvním buildu mohou vyskočit drobné překladové chyby nebo je třeba upravit verze závislostí. **APK proto není součástí.**
- **Data látek (`SubstanceSeed.kt`) nejsou ověřena** proti ADR/ECHA/SDS v době tvorby. Jde o ~60 běžných látek; každý záznam (UN, Kemler, třída, značky) je nutné před reálným použitím ověřit proti aktuálnímu ADR. Databáze není úplná.
- **Hašení:** aplikace žádné hasicí prostředky nevymýšlí. U všech látek je údaj záměrně prázdný a UI to říká. Jediné, co se odvozuje, je pravidlo „X = nebezpečná reakce s vodou“ z Kemlerova kódu. Sloupec `extinguishing` se doplní teprve z ověřeného bezpečnostního listu.
- **Grafika značek** je schematická (kreslená v Compose). Barvy a tvary odpovídají předpisům, detaily symbolů (lebka, postava, ryba/strom, výbuch, žíravina) jsou zjednodušené. Pro finální vydání nahraďte oficiálními SVG z UNECE.
- Oranžová tabule ve značkách je ilustrační příklad (33 / 1203).
- Hotové: spodní navigace (2 záložky), vyhledávání/filtrování značek, detail značky, vyhledávání UN + Kemler (chyby, nejednoznačnost, vymazání, číselná klávesnice), offline Room databáze, světlý/tmavý režim.
