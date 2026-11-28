package de.lightrixx.servermonitor;

import java.util.Locale;

public record MonitorEinstellungen(int intervallTicks, Anzeige anzeige) {
    public enum Anzeige { ACTIONBAR, CHAT, BOSSBAR }

    public MonitorEinstellungen {
        if (intervallTicks < 1 || intervallTicks > 72000 || anzeige == null) {
            throw new IllegalArgumentException("Intervall: 1 bis 72000 Ticks; Anzeige: actionbar, chat oder bossbar.");
        }
    }

    public static MonitorEinstellungen lesen(int intervallTicks, String modus) {
        if (modus == null) {
            throw new IllegalArgumentException("display-mode fehlt.");
        }
        return new MonitorEinstellungen(intervallTicks, Anzeige.valueOf(modus.strip().toUpperCase(Locale.ROOT)));
    }
}
