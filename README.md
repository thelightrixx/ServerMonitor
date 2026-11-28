# ServerMonitor v1.1.1

ServerMonitor zeigt dir Spielerzahl, TPS und belegten Java-Heap im Spiel. Du wählst zwischen Actionbar, Chat und Bossbar; jeder Spieler schaltet seine Anzeige selbst ein und aus.

## Einrichten

| Server | Java | JAR-Endung |
|---|---|---|
| Paper/Purpur 1.21.8 | 21 | `paper-1.21.jar` |
| Paper/Purpur 26.1 | 25 | `paper.jar` |

Lege genau eine JAR in `plugins/` und starte den Server. Weitere Plugins sind nicht nötig; Folia wird nicht unterstützt.

## Benutzen

`/servermonitor` startet die Anzeige. Derselbe Befehl beendet sie wieder. Dafür brauchst du `servermonitor.use`; OPs haben das Recht standardmäßig.

In `plugins/ServerMonitor/config.yml` wählst du den Modus und den Abstand der Ausgaben. Die Vorgabe ist eine Actionbar alle zehn Ticks. Für den Chat empfiehlt sich ein größerer Abstand. Konfigurationsänderungen werden beim Neustart geladen.

Die TPS sind Papers Mittelwert über eine Minute. Der Heap-Wert zeigt Java-Objekte in MiB, nicht den gesamten Speicherverbrauch des Prozesses. Es wird keine Messhistorie gespeichert.

## Nachlesen

Das [Handbuch](https://thelightrixx.github.io/ServerMonitor/) erklärt [Einstellungen](docs/index.html#/config-uebersicht), [Messwerte](docs/index.html#/funktionsweise) und [Fehlerbehebung](docs/index.html#/fehlerbehebung). Du kannst `docs/index.html` auch offline öffnen.

## Download und eigener Build

Im [Release v1.1.1](https://github.com/thelightrixx/ServerMonitor/releases/tag/v1.1.1) findest du die JARs und `SHA256SUMS.txt`. Prüfe den Hash der gewählten Datei vor der Installation.

Zum Bauen brauchst du JDK 25 oder neuer und Python ab 3.10. Unter Windows führt `build_all_jars.bat nobump ci` alle Prüfungen aus und stellt die Ergebnisse in `dist/` bereit. Maven wird gefunden oder als Version 3.9.11 heruntergeladen. Die [Entwicklungsanleitung](docs/index.html#/projektstandard) beschreibt auch den Build unter Linux und macOS. Ein Build erhöht keine Versionsnummer.

## Lizenz

Plugin und Quellcode: [MIT](LICENSE). Die Lizenzhinweise der Handbuchschriften liegen unter [docs/licenses/](docs/licenses/).
