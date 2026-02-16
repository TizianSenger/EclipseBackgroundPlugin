# MikuBackground - Eclipse Plugin

Ein Eclipse-Plugin, das es ermöglicht, ein Hintergrundbild im Editor anzuzeigen.

## Features

- **Hintergrundbild im Editor**: Setze ein beliebiges Bild als Hintergrund (nur im Code-Editor-Bereich)
- **Unterstützte Formate**: PNG, JPG, JPEG, GIF
- **Transparenz-Kontrolle**: Dimme den Hintergrund von 0-100%
- **Verschiedene Skalierungsmodi**: 
  - **Fit (Einpassen)**: Bild wird skaliert, um in den Editor zu passen (behält Seitenverhältnis)
  - **Fill (Ausfüllen)**: Bild füllt den gesamten Editor aus (behält Seitenverhältnis, kann croppen)
  - **Stretch (Strecken)**: Bild wird gestreckt, um den Editor auszufüllen
  - **Center (Zentrieren)**: Bild wird zentriert ohne Skalierung
  - **Tile (Kacheln)**: Bild wird gekachelt
- **Toggle-Button**: Ein/Aus-Schalter in der Toolbar (neben Run/Debug)
- **Einfache Konfiguration**: Über Eclipse Preferences
- **Performance-optimiert**: Nur im Editor-Bereich, kein Lag beim Scrollen

## Installation

### Als Entwickler (Eclipse PDE)

1. Öffne Eclipse mit Plugin Development Environment (PDE)
2. Importiere dieses Projekt: `File > Import > Existing Projects into Workspace`
3. Wähle den `eclipsePlugin` Ordner
4. Rechtsklick auf das Projekt > `Run As > Eclipse Application`
5. Eine neue Eclipse-Instanz startet mit dem Plugin

### Als Plugin Export

1. Rechtsklick auf das Projekt > `Export > Plug-in Development > Deployable plug-ins and fragments`
2. Wähle das Zielverzeichnis
3. Kopiere die generierte JAR-Datei in den `plugins` Ordner deiner Eclipse-Installation
4. Starte Eclipse neu

## Verwendung

### Toggle-Button in der Toolbar

Ein Button erscheint in der Haupttoolbar (neben Run/Debug-Buttons). Klicke darauf, um das Hintergrundbild schnell ein- oder auszuschalten.

**Hinweis**: Für ein besseres Aussehen kannst du ein 16x16 PNG-Icon als `icons/miku.png` hinzufügen.

### Einstellungen

1. Öffne Eclipse Preferences: `Window > Preferences`
2. Navigiere zu `MikuBackground`
3. Aktiviere "Hintergrundbild aktivieren"
4. Wähle ein Bild (PNG, JPG, GIF) mit dem "Bildpfad" Button
5. Wähle einen Skalierungsmodus:
   - **Einpassen (Fit)**: Standard, passt das Bild an ohne zu verzerren
   - **Ausfüllen (Fill)**: Fül
- **Skalierungsmodus**: Wie das Bild im Editor angezeigt wird
  - Fit: Passt das Bild an (Standard)
  - Fill: Füllt den Editor aus
  - Stretch: Streckt das Bild
  - Center: Zentriert das Bild
  - Tile: Kachelt das Bildlt den Editor komplett, kann Ränder abschneiden
   - **Strecken (Stretch)**: Streckt das Bild auf volle Größe
   - **Zentrieren (Center)**: Zeigt das Bild in Originalgröße zentriert
   - **Kacheln (Tile)**: Wiederholt das Bild wie Kacheln
6. Stelle die Transparenz ein (0 = unsichtbar, 100 = voll sichtbar)
7. Klicke `Apply and Close`

## Einstellungen

- **Hintergrundbild aktivieren**: Schaltet das Plugin ein/aus
- **Bildpfad**: Pfad zu deinem Hintergrundbild
- **Transparenz (0-100)**: Kontrolliert die Sichtbarkeit des Hintergrunds
  - 0 = komplett transparent (unsichtbar)
  - 50 = halbtransparent (Standard)
  - 100 = vollständig sichtbar

## Technische Details

- **Minimum Eclipse Version**: Eclipse 4.x
- **Java Version**: Java 8 oder höher
- **Dependencies**: 
  - org.eclipse.ui
  - org.eclipse.core.runtime
  - org.eclipse.swt

## Lizenz

Frei verwendbar für persönliche und kommerzielle Zwecke.
