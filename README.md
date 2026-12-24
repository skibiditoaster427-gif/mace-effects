# Mace Effects (Fabric, Minecraft 1.21.11)

Taste **M** oeffnet das Menue. Die Effekte sind rein optisch und aendern den Schaden nicht.

## Bauen (ohne Installation, ueber GitHub)
1. Neues Repository auf github.com anlegen.
2. Den Inhalt dieses Ordners hochladen, inklusive `.github` (versteckter Ordner).
3. Reiter **Actions** > **build** abwarten, unten **mace-effects** herunterladen.

## Bauen (lokal)
JDK 21 und Gradle 9.2.1 installieren, dann im Ordner: `gradle build`
Die Datei liegt danach in `build/libs/` (die ohne `-sources`).

## Installieren
1. Fabric Loader fuer 1.21.11 installieren.
2. Fabric API (1.21.11) und die gebaute .jar in den Ordner `mods` legen.

Im Multiplayer muss die Mod auch auf dem Server installiert sein.
