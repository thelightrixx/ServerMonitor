package de.lightrixx.servermonitor;

import java.util.ArrayDeque;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** Ein begrenzter Verlauf im Arbeitsspeicher; es entstehen keine Messdateien. */
public final class MonitorVerlauf {
    private final int limit;
    private final ArrayDeque<MonitorMoment> werte = new ArrayDeque<>();
    public MonitorVerlauf(int limit) {
        if (limit < 1 || limit > 3600) throw new IllegalArgumentException("1–3600 Messpunkte erwartet.");
        this.limit = limit;
    }
    public void add(MonitorMoment wert) { if (werte.size() == limit) werte.removeFirst(); werte.addLast(wert); }
    public List<MonitorMoment> snapshot() { return List.copyOf(werte); }
    public Map<String, String> zusammenfassung() {
        return Map.of("messpunkte", Integer.toString(werte.size()),
                "tps-min", String.format(Locale.ROOT, "%.2f", werte.stream().mapToDouble(MonitorMoment::tps).min().orElse(0)),
                "mspt-mittel", String.format(Locale.ROOT, "%.2f", werte.stream().mapToDouble(MonitorMoment::mspt).average().orElse(0)),
                "heap-max", Long.toString(werte.stream().mapToLong(MonitorMoment::heapMiB).max().orElse(0)),
                "zeitraum", Long.toString(werte.size() < 2 ? 0 : Math.max(0, (werte.getLast().zeit() - werte.getFirst().zeit()) / 1000)));
    }
}
