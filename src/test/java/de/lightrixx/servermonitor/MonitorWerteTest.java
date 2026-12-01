package de.lightrixx.servermonitor;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MonitorWerteTest {
    @Test
    void begrenztBossbarUndZeigtTatsaechlicheMesswerte() {
        var werte = new MonitorWerte(7, 24.5, 1024);
        assertEquals(1.0f, werte.fortschritt());
        assertEquals("Spieler: 7 | TPS: 20.00 | RAM: 1024 MiB", werte.text());
        assertEquals(0.5f, new MonitorWerte(0, 10, 0).fortschritt());
    }

    @Test
    void weistUngueltigeEinstellungenUndMesswerteAb() {
        assertThrows(IllegalArgumentException.class, () -> new MonitorWerte(0, Double.NaN, 0));
        assertThrows(IllegalArgumentException.class, () -> MonitorEinstellungen.lesen(0, "actionbar"));
        assertThrows(IllegalArgumentException.class, () -> MonitorEinstellungen.lesen(10, "unknown"));
        assertEquals(MonitorEinstellungen.Anzeige.ACTIONBAR, MonitorEinstellungen.lesen(10, "ActionBar").anzeige());
    }
}
