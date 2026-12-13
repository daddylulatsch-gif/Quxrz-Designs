# QuartzGator für Minecraft 26.2

## Bauen
1. JDK 25 installieren (z. B. Adoptium Temurin 25).
2. Ordner entpacken, Terminal darin öffnen.
3. Windows: `gradlew.bat build` / Mac, Linux: `./gradlew build`
4. Die Mod liegt danach in `build/libs/quartzgator-0.2.0.jar`.
5. In den `mods`-Ordner legen, zusammen mit Fabric Loader und Fabric API für 26.2.

## Bedienung
- Rechte Umschalttaste: Menü
- K (im Inventar, Maus auf Slot): Slot sperren/entsperren
- Tasten lassen sich in den Steuerungs-Optionen ändern.

## Schild und Skys
- Menü, Tab Schild/Sky: PNG auf das Fenster ziehen. Dateiname mit "sky..." wird Himmel, sonst Schildbild.
- Schild: "Schild bauen", dann das Pack "QuartzGator-Schild" aktivieren.
- Skys: Panoramabild (2:1), wird auf 128x64 Felder verkleinert. Nur in der Oberwelt.

## Ohne Java auf dem PC bauen
Ordnerinhalt in ein GitHub-Repository laden. Unter "Actions" liegt danach die fertige .jar.

## Stand
Noch nicht kompiliert und nicht im Spiel getestet.
Bei Fehlern bitte die Ausgabe von `gradlew build` bzw. `logs/latest.log` schicken.
Im Kreativ-Inventar kann die Slot-Sperre lückenhaft sein.
