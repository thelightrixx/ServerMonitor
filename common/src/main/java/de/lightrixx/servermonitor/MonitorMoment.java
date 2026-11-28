package de.lightrixx.servermonitor;

import java.util.Locale;
import java.util.Map;

public record MonitorMoment(long zeit, int spieler, double tps, double tps5, double tps15,
        double mspt, long heapMiB, long heapMaxMiB, long laufzeitSekunden) {
    public MonitorMoment {
        if (zeit < 0 || spieler < 0 || heapMiB < 0 || heapMaxMiB < 0 || laufzeitSekunden < 0
                || !Double.isFinite(tps) || !Double.isFinite(tps5) || !Double.isFinite(tps15)
                || !Double.isFinite(mspt) || tps < 0 || tps5 < 0 || tps15 < 0 || mspt < 0) {
            throw new IllegalArgumentException("Ungültiger Messwert.");
        }
        tps = Math.min(20, tps); tps5 = Math.min(20, tps5); tps15 = Math.min(20, tps15);
    }

    public double heapProzent() { return heapMaxMiB == 0 ? 0 : Math.min(100, heapMiB * 100.0 / heapMaxMiB); }
    public float fortschritt() { return (float) (tps / 20); }
    public Map<String, String> platzhalter() {
        return Map.of("spieler", Integer.toString(spieler), "tps", zahl(tps), "tps5", zahl(tps5), "tps15", zahl(tps15),
                "mspt", zahl(mspt), "heap", Long.toString(heapMiB), "heap-max", Long.toString(heapMaxMiB),
                "heap-prozent", zahl(heapProzent()), "laufzeit", dauer(laufzeitSekunden));
    }
    private static String zahl(double value) { return String.format(Locale.ROOT, "%.2f", value); }
    private static String dauer(long seconds) {
        return (seconds / 86400 > 0 ? seconds / 86400 + "d " : "") + String.format(Locale.ROOT, "%02d:%02d:%02d", seconds / 3600 % 24, seconds / 60 % 60, seconds % 60);
    }
}
