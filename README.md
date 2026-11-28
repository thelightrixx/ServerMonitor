# ServerMonitor v1.2.1

ServerMonitor zeigt dir Spielerzahl, TPS und belegten Java-Heap im Spiel. Du wählst zwischen Actionbar, Chat und Bossbar; jeder Spieler schaltet seine Anzeige selbst ein und aus.

## Einrichten

| Server | Java | JAR-Endung |
|---|---|---|
| Paper/Purpur 1.21.8 | 21 | `paper-1.21.jar` |
| Paper/Purpur 26.1 | 25 | `paper.jar` |

Lege genau eine JAR in `plugins/` und starte den Server. Weitere Plugins sind nicht nötig; Folia wird nicht unterstützt.

## Benutzen

`/servermonitor` schaltet deine Anzeige ein oder aus. Mit `/servermonitor bossbar`, `actionbar` oder `chat` wählst du den Modus. Modus und Ein/Aus bleiben in deinen Spielerdaten erhalten. Das Basisrecht ist `servermonitor.use`; OPs haben es standardmäßig.

`/servermonitor once` liefert eine Momentaufnahme, auch in der Konsole. `/servermonitor history` fasst den begrenzten Verlauf zusammen. Er enthält TPS über 1, 5 und 15 Minuten, mittlere Tickzeit, Java-Heap, Spielerzahl und Laufzeit. Der Heap ist kein Maß für den gesamten Speicherverbrauch des Prozesses.

In `config.yml` stellst du Abstand, Verlauf und Lastwarnungen ein; `messages.yml` enthält die Texte. Warnungen sind zunächst aus. `/servermonitor reload` übernimmt beide Dateien gemeinsam, `/servermonitor alerts on|off` ändert deinen persönlichen Warnempfang. Der Verlauf liegt im Arbeitsspeicher und beginnt nach einem Neustart neu.

## Updates

`/servermonitor update check` prüft auf eine neue stabile Version; `status` zeigt den Stand. Mit `/servermonitor update apply confirm` wird die geprüfte JAR für den nächsten normalen Serverstart in Papers Update-Ordner gelegt. Die laufende JAR und die installierte Plattformvariante bleiben erhalten. Nötiges Recht: `servermonitor.update` (Standard: OP).

Automatische Prüfungen und Update-Texte stehen in `config/updates.yml`. Diese Datei separat mit `/servermonitor update reload` neu laden. Der [Updateablauf im Handbuch](docs/index.html#/betrieb/plugin-updates) beschreibt Prüfung, Ordner und Fehlerfälle.

Beim Start erscheint ein petrolfarbenes Banner mit Pluginversion und Plattform.

## Nachlesen

Das [Handbuch](https://thelightrixx.github.io/ServerMonitor/) erklärt [Einstellungen](docs/index.html#/config-uebersicht), [Messwerte](docs/index.html#/funktionsweise) und [Fehlerbehebung](docs/index.html#/fehlerbehebung). Du kannst `docs/index.html` auch offline öffnen.

## Download und eigener Build

Im [Release v1.2.1](https://github.com/thelightrixx/ServerMonitor/releases/tag/v1.2.1) findest du die JARs und `SHA256SUMS.txt`. Prüfe den Hash der gewählten Datei vor der Installation.

Zum Bauen brauchst du JDK 25 oder neuer und Python ab 3.10. Unter Windows führt `build_all_jars.bat nobump ci` alle Prüfungen aus und stellt die Ergebnisse in `dist/` bereit. Maven wird gefunden oder als Version 3.9.11 heruntergeladen. Die [Entwicklungsanleitung](docs/index.html#/projektstandard) beschreibt auch den Build unter Linux und macOS. Ein Build erhöht keine Versionsnummer.

## Lizenz

Plugin und Quellcode: [MIT](LICENSE). Die Lizenzhinweise der Handbuchschriften liegen unter [docs/licenses/](docs/licenses/).
