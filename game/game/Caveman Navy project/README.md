# Caveman Navy

Een mix van Age of War en Raft Wars, gemaakt met Java + SaxionGameApp (LibGDX).

## Starten in IntelliJ
1. Open deze map in IntelliJ (File > Open > kies de map met `build.gradle`).
2. Wacht tot Gradle klaar is met laden (balkje rechtsonder).
3. Open `src/main/java/nl/saxion/game/Main.java` en klik op het groene ▶-pijltje naast `main`.
   Of: Gradle-paneel rechts > Tasks > application > `run`.

## Besturing
| Toets / knop | Actie |
|---|---|
| 1, 2, 3 | Troep spawnen (goedkoop, afstand, sterk) |
| 4 | Turret kopen voor je base |
| 5 | Special ability van je tijdperk |
| 6 | Evolueren naar het volgende tijdperk (als je genoeg XP hebt) |
| ESC | Terug naar het menu |

Je kunt ook gewoon op de knoppen onderin klikken.

## Hoe zit de code in elkaar? (`src/main/java/nl/saxion/game/cavemannavy`)
| Bestand | Wat doet het? |
|---|---|
| `Main.java` (één map hoger) | Start het spel en voegt de schermen toe |
| `MainMenuScreen.java` | Startscherm |
| `GameScreen.java` | Het spel zelf: input → update → tekenen |
| `Era.java` | **Alle tijdperken met hun troepen, turrets en abilities.** Hier pas je de getallen aan (balans). |
| `UnitType.java` / `Unit.java` | Blauwdruk van een troep / een troep op het veld |
| `TurretType.java` / `Turret.java` | Blauwdruk van een turret / een turret op de base |
| `Team.java` | Eén kant (speler of computer): base-hp, goud, xp, tijdperk, troepen |
| `EnemyAI.java` | De computer-tegenstander |
| `Projectile.java` | Stenen, speren, kogels die naar een doel vliegen |
| `AbilityShot.java` | Projectielen van de special ability (vallen uit de lucht) |
| `FloatingText.java` | Zwevende tekstjes zoals "+20" |
| `Drawing.java` | Tekent alles met simpele vormen |
| `Colors.java` | Alle kleuren (dezelfde als in het logo) |

## Must-haves uit het plan van aanpak
- [x] Troepen en turrets spawnen (met geld)
- [x] Geld en xp door troepen te doden (op basis van hoe sterk de troep is)
- [x] Turrets schieten op de voorste vijand
- [x] Troepen vechten (melee en afstand)
- [x] Special ability per tijdperk (Overvol Vlotje, Thors Hamer, Grote Kanon, Torpedosalvo, Orbitale Laser)
- [x] Evolueren bij genoeg xp
- [x] Achtergrond verandert per tijdperk
- [x] Nieuwe troepen en turrets per tijdperk
- [x] Base heeft hp en krijgt damage
- [x] Win/lose-melding
- [~] Muziek per tijdperk: de code staat klaar. Zet zelf muziekbestanden neer als
  `src/main/resources/audio/era0.mp3`, `era1.mp3`, `era2.mp3`, `era3.mp3`. Zonder bestand blijft het stil.

## Volgende stappen (ideeën)
- **Plaatjes in plaats van vormen:** zet een `.png` in `src/main/resources/textures/`, laad hem in `show()` met
  `GameApp.addTexture("holbewoner", "textures/holbewoner.png")` en teken hem in `Drawing.drawUnit` met
  `GameApp.drawTextureCentered(...)`.
- **Geluidseffecten:** `GameApp.addSound(...)` en `GameApp.playSound(...)` bij een aanval of kill.
- **Balans:** speel veel en pas de getallen aan in `Era.java`.
