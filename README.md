# BlackiiiiiRainSkipper

Paper/Folia-Plugin: Startet automatisch eine Umfrage X Sekunden nach Regenbeginn in konfigurierten Welten. Spieler stimmen per Klick auf grüne/rote X oder per Befehl ab, ob der Regen übersprungen werden soll. Wird die festgelegte Ja-Quote erreicht, wird das Wetter in der jeweiligen Welt auf klar gesetzt.

## Features
- Automatische Umfrage nach Regenbeginn (Standard 5s; konfigurierbar)
- Klickbare Chat-Buttons: grünes X = Ja, rotes X = Nein
- Alternativbefehle: `/brs yes`, `/brs no`
- Ein Vote pro Spieler und Regenphase
- Admin kann Umfrage manuell starten: `/brs startvote` (Permission `brs.startvote`)
- Reload der Config: `/brs reload` (Permission `brs.reload`)
- Ja-Schwelle als Prozentwert der aktuell in der Welt anwesenden Spieler (Standard 75%)
- Multi-World: Stimmen und Umfragen sind pro Welt isoliert (mehrere Zielwelten möglich)
- Mehrsprachig (DE/EN): Texte richten sich nach der Client-Sprache des Spielers
- Paper und Folia lauffähig (folia-safe Scheduling, `folia-supported: true`)

## Befehle
- `/brs startvote` – startet in der aktuellen Welt des Spielers eine Umfrage (benötigt `brs.startvote`)
- `/brs yes` – stimmt für „Ja“
- `/brs no` – stimmt für „Nein“
- `/brs reload` – lädt die Config neu (benötigt `brs.reload`)

## Permissions
- `brs.startvote` (default: OP) – erlaubt `/brs startvote`
- `brs.reload` (default: OP) – erlaubt `/brs reload`

## Konfiguration (config.yml)
Empfohlen (mehrere Welten):
```yml
# Zielwelten, in denen Regenüberspringen-Votes aktiv sind
# Alle hier gelisteten Welten sind aktiv
target-worlds:
  - world
  - world_nether

# Verzögerung, bis nach Regenbeginn die Umfrage startet (Sekunden)
vote-delay-seconds: 5

# Erforderlicher Ja-Prozentsatz bezogen auf alle aktuell in der Welt anwesenden Spieler
required-yes-percent: 75
```
Rückwärtskompatibel (genau eine Welt):
```yml
# Alternativer, alter Schlüssel – wird weiterhin beachtet
target-world: world
```
Beide Schlüssel können kombiniert werden; alle Einträge werden zusammen verwendet.

## Hinweise
- Die Umfrage zählt nur die in der jeweiligen Zielwelt anwesenden Spieler.
- Der Skip erfolgt sofort beim Erreichen der Ja-Schwelle (es wird direkt auf klar gesetzt).
- Spieler können nur einmal pro Regenphase abstimmen.
- Texte erscheinen automatisch auf Deutsch oder Englisch, abhängig von der Client-Locale.

## Build & Laufzeit
- Projekt nutzt Gradle und Paper API 1.21.
- Jar bauen und in `plugins/` legen; `config.yml` wird beim ersten Start erzeugt.
