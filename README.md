# ServerMonitor v1.3.1

Kleines Experiment für **Paper/Purpur 26.1 mit Java 25**. Folia wird nicht unterstützt; neue Builds für 1.21 sind nicht vorgesehen. Frühere Releases bleiben verfügbar.

Spielerzahl, TPS und Java-Heap als Actionbar, Chatnachricht oder Bossbar.

`/servermonitor toggle` schaltet die Anzeige, `bossbar`, `actionbar` oder `chat` wählen den Modus. `once` zeigt eine Momentaufnahme, `history` den begrenzten Verlauf und `alerts on|off` schaltet persönliche Lastwarnungen. Das Basisrecht ist `servermonitor.use` (Standard: OP).

Einstellungen stehen in `config.yml`, Texte in `messages.yml`. Modus und Ein/Aus bleiben gespeichert; der Verlauf beginnt nach einem Neustart neu. Heap-Werte beschreiben den Java-Heap, nicht den gesamten Prozessspeicher.

## Installation und Befehle

Die JAR aus den [GitHub-Releases](https://github.com/thelightrixx/ServerMonitor/releases/latest) in `plugins/` legen und den Server starten. Je Plugin nur eine JAR installieren. Bestehende Konfigurationen und Daten weiterverwenden.

`/servermonitor help` zeigt die erlaubten Befehle, `version` die installierte Version, `reload` lädt Einstellungen und Texte und `diagnostics` hilft bei der Fehlersuche. Verwaltungsrechte: `servermonitor.reload`, `servermonitor.diagnostics` und `servermonitor.update` (Standard: OP).

## Updates und Build

`/servermonitor update check` prüft stabile GitHub-Releases, `update status` zeigt den Stand. `update apply confirm` lädt die geprüfte JAR in Papers Update-Ordner; übernommen wird sie beim nächsten normalen Serverstart. `config/updates.yml` steuert automatische Prüfungen und Texte. Die SHA-256-Prüfsummen bleiben Teil jedes Releases.

Mit JDK 25 oder neuer `build_all_jars.bat` starten. Maven wird gefunden oder bei Bedarf geprüft heruntergeladen; Python ist nicht erforderlich. Der Build führt alle Tests aus und legt JAR und `SHA256SUMS.txt` in `dist/` ab. `build_all_jars.bat nobump ci` bleibt gültig. Unter Linux/macOS: `mvn clean verify` (JAR in `target/`). Builds ändern keine Versionsnummer.

GitHub baut und testet Änderungen automatisch. Ein Tag im Format `vMajor.Minor.Patch`, passend zu `pom.xml`, veröffentlicht die JAR mit Prüfsumme. Die Projekte haben keine gemeinsame Quellcode-Vorlage.

Lizenz: [MIT](LICENSE).
