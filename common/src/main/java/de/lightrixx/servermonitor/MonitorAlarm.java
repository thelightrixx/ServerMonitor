package de.lightrixx.servermonitor;

public final class MonitorAlarm {
    public enum Ereignis { KEINES, WARNUNG, ERHOLT }
    private Long auffaelligSeit;
    private Long letzteWarnung;
    private boolean gemeldet;

    public Ereignis pruefen(long jetztMillis, boolean auffaellig, long mindestMillis, long abstandMillis) {
        if (mindestMillis < 0 || abstandMillis < 0) throw new IllegalArgumentException("Zeiten dürfen nicht negativ sein.");
        if (!auffaellig) {
            auffaelligSeit = null;
            boolean vorher = gemeldet; gemeldet = false; letzteWarnung = null;
            return vorher ? Ereignis.ERHOLT : Ereignis.KEINES;
        }
        if (auffaelligSeit == null || jetztMillis < auffaelligSeit) auffaelligSeit = jetztMillis;
        if (jetztMillis - auffaelligSeit < mindestMillis) return Ereignis.KEINES;
        if (letzteWarnung == null || jetztMillis < letzteWarnung || jetztMillis - letzteWarnung >= abstandMillis) {
            letzteWarnung = jetztMillis; gemeldet = true; return Ereignis.WARNUNG;
        }
        return Ereignis.KEINES;
    }
}
