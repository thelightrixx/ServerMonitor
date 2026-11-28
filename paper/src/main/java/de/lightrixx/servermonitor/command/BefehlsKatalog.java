package de.lightrixx.servermonitor.command;

import java.util.List;

/** Aus scripts/project.json erzeugt; mit sync-standard.py aktualisieren. */
public final class BefehlsKatalog {
    private BefehlsKatalog() { }
    public static final String WURZEL = "servermonitor";
    public static final List<FamilienBefehle.Eintrag> EINTRAEGE = List.of(
            new FamilienBefehle.Eintrag("help", "help [Seite]", List.of("servermonitor.help"), List.of(), false, 0, 1, List.of("help"), List.of("hilfe")),
            new FamilienBefehle.Eintrag("version", "version", List.of("servermonitor.version"), List.of(), false, 0, 0, List.of("version"), List.of()),
            new FamilienBefehle.Eintrag("toggle", "toggle", List.of("servermonitor.use"), List.of(), true, 0, 0, List.of("toggle"), List.of()),
            new FamilienBefehle.Eintrag("on", "on", List.of("servermonitor.use"), List.of(), true, 0, 0, List.of("on"), List.of()),
            new FamilienBefehle.Eintrag("off", "off", List.of("servermonitor.use"), List.of(), true, 0, 0, List.of("off"), List.of()),
            new FamilienBefehle.Eintrag("actionbar", "actionbar", List.of("servermonitor.use"), List.of(), true, 0, 0, List.of("actionbar"), List.of()),
            new FamilienBefehle.Eintrag("chat", "chat", List.of("servermonitor.use"), List.of(), true, 0, 0, List.of("chat"), List.of()),
            new FamilienBefehle.Eintrag("bossbar", "bossbar", List.of("servermonitor.use"), List.of(), true, 0, 0, List.of("bossbar"), List.of()),
            new FamilienBefehle.Eintrag("once", "once", List.of("servermonitor.use"), List.of(), false, 0, 0, List.of("once"), List.of()),
            new FamilienBefehle.Eintrag("history", "history", List.of("servermonitor.use"), List.of(), false, 0, 0, List.of("history"), List.of()),
            new FamilienBefehle.Eintrag("alerts", "alerts <on|off>", List.of("servermonitor.use", "servermonitor.alerts"), List.of(), true, 1, 1, List.of("alerts"), List.of()),
            new FamilienBefehle.Eintrag("reload", "reload", List.of("servermonitor.reload"), List.of(), false, 0, 0, List.of("reload"), List.of()),
            new FamilienBefehle.Eintrag("diagnostics", "diagnostics", List.of("servermonitor.diagnostics"), List.of(), false, 0, 0, List.of("diagnostics"), List.of()),
            new FamilienBefehle.Eintrag("update", "update [status|check|apply confirm]", List.of("servermonitor.update"), List.of(), false, 0, 2, List.of("update"), List.of()));
}
