package de.lightrixx.servermonitor;

import java.util.Locale;

/** Messwertformatierung ohne Zugriff auf einen laufenden Server. */
public record MonitorWerte(int spieler, double tps, long heapMiB) {
    public MonitorWerte {
        if (spieler < 0 || !Double.isFinite(tps) || tps < 0 || heapMiB < 0) {
            throw new IllegalArgumentException("Ungültige Monitor-Messwerte.");
        }
        tps = Math.min(20, tps);
    }

    public String text() {
        return String.format(Locale.ROOT, "Spieler: %d | TPS: %.2f | RAM: %d MiB", spieler, tps, heapMiB);
    }

    public float fortschritt() {
        return (float) (tps / 20.0);
    }
}
