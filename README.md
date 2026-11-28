# ServerMonitor v1.3.0

ServerMonitor zeigt dir Spielerzahl, TPS und belegten Java-Heap im Spiel. Du wählst zwischen Actionbar, Chat und Bossbar; jeder Spieler schaltet seine Anzeige selbst ein und aus.

## Einrichten

| Server | Java | JAR-Endung |
|---|---|---|
| Paper/Purpur 1.21.8 | 21 | `paper-1.21.jar` |
| Paper/Purpur 26.1 | 25 | `paper.jar` |

Lege genau eine JAR in `plugins/` und starte den Server. Weitere Plugins sind nicht nötig; Folia wird nicht unterstützt.

## Benutzen

<!-- COMMAND-QUICKSTART -->
Mit `/servermonitor` oder `/servermonitor help [Seite]` siehst du die für deine Rechte verfügbaren Befehle. Die Verwaltung folgt `/servermonitor version`, `reload`, `diagnostics` und `update`. Ein Aufruf ohne Unterbefehl zeigt die Hilfe.
<!-- /COMMAND-QUICKSTART -->

`/servermonitor toggle` schaltet deine Anzeige ein oder aus. Mit `/servermonitor bossbar`, `actionbar` oder `chat` wählst du den Modus. Modus und Ein/Aus bleiben in deinen Spielerdaten erhalten. Das Basisrecht ist `servermonitor.use`; OPs haben es standardmäßig.

`/servermonitor once` liefert eine Momentaufnahme, auch in der Konsole. `/servermonitor history` fasst den begrenzten Verlauf zusammen. Er enthält TPS über 1, 5 und 15 Minuten, mittlere Tickzeit, Java-Heap, Spielerzahl und Laufzeit. Der Heap ist kein Maß für den gesamten Speicherverbrauch des Prozesses.

In `config.yml` stellst du Abstand, Verlauf und Lastwarnungen ein; `messages.yml` enthält die Texte. Warnungen sind zunächst aus. `/servermonitor reload` übernimmt beide Dateien und `config/updates.yml` gemeinsam, `/servermonitor alerts on|off` ändert deinen persönlichen Warnempfang. Der Verlauf liegt im Arbeitsspeicher und beginnt nach einem Neustart neu.

## Betrieb und Updates

<!-- COMMAND-MIGRATION -->
/servermonitor ohne Argumente zeigt die Hilfe. Die Anzeige mit /servermonitor toggle, on oder off schalten. Persönliche Modi und Ein/Aus bleiben gespeichert. Die Quellverzeichnisse entsprechen nun auch unter Linux dem Java-Paketnamen.
<!-- /COMMAND-MIGRATION -->

`/servermonitor update check` prüft auf eine neue stabile Version; `status` zeigt den Stand. Mit `/servermonitor update apply confirm` wird die geprüfte JAR für den nächsten normalen Serverstart in Papers Update-Ordner gelegt. Die laufende JAR und die installierte Plattformvariante bleiben erhalten. Nötiges Recht: `servermonitor.update` (Standard: OP).

Automatische Prüfungen und Update-Texte stehen in `config/updates.yml`. `/servermonitor reload` prüft diese Datei gemeinsam mit der übrigen Konfiguration. Der [Updateablauf im Handbuch](docs/index.html#/betrieb/plugin-updates) beschreibt Prüfung, Ordner und Fehlerfälle.

<!-- SHARED:readme-update-note -->
Lies vor einem Update den [Changelog](docs/index.html#/changelog). [Speicherung und Sicherungen](docs/index.html#/speicher) nennt die zusammengehörigen Daten; [Betrieb und Updates](docs/index.html#/betrieb) beschreibt Vorbereitung, Neustart und Wiederherstellung.
<!-- /SHARED:readme-update-note -->

## Nachlesen

Das [Online-Handbuch](https://thelightrixx.github.io/ServerMonitor/) enthält dieselben Inhalte wie die lokale Datei.

<!-- SHARED:readme-help -->
Die lokale Datei [docs/index.html](docs/index.html) enthält Inhalte, Suche, Schriften und Beispiele. Sie funktioniert offline und lässt sich über den Browser drucken. Downloads und externe Referenzen brauchen eine Internetverbindung.

Direkt zu [Installation](docs/index.html#/installation), [Schnellstart](docs/index.html#/schnellstart), [Befehlen](docs/index.html#/befehle), [Berechtigungen](docs/index.html#/rechte), [Konfiguration](docs/index.html#/config-uebersicht), [Fehlerbehebung](docs/index.html#/fehlerbehebung) und [Entwicklung](docs/index.html#/projektstandard).
<!-- /SHARED:readme-help -->

## Download und eigener Build

Im [Release v1.3.0](https://github.com/thelightrixx/ServerMonitor/releases/tag/v1.3.0) findest du die JARs und `SHA256SUMS.txt`. Prüfe den Hash der gewählten Datei vor der Installation.

<!-- SHARED:readme-build -->
Zum Bauen brauchst du JDK 25 oder neuer und Python ab 3.10. Unter Windows führt `build_all_jars.bat nobump ci` alle Prüfungen aus und stellt die Ergebnisse in `dist/` bereit. Maven wird gefunden oder als Version 3.9.11 heruntergeladen. Die [Entwicklungsanleitung](docs/index.html#/projektstandard) beschreibt auch den Build unter Linux und macOS. Ein Build erhöht keine Versionsnummer.
<!-- /SHARED:readme-build -->

## Lizenz

Plugin und Quellcode: [MIT](LICENSE). Die Lizenzhinweise der Handbuchschriften liegen unter [docs/licenses/](docs/licenses/). Die vollständigen Texte sind im [Handbuch](docs/index.html#/lizenz) auch offline enthalten.
