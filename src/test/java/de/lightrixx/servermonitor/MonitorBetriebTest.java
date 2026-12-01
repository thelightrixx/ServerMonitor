package de.lightrixx.servermonitor;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class MonitorBetriebTest {
    private MonitorMoment moment(long time, double tps, double mspt, long heap) {
        return new MonitorMoment(time, 2, tps, 20, 19.5, mspt, heap, 1000, 86400);
    }

    @Test void formatiertMesswerteUndBegrenztDieBossbar() {
        var moment = moment(1000, 24, 12.5, 1200);
        assertEquals(1, moment.fortschritt());
        assertEquals(100, moment.heapProzent());
        assertEquals("20.00", moment.platzhalter().get("tps"));
        assertEquals("1d 00:00:00", moment.platzhalter().get("laufzeit"));
        assertEquals(0, new MonitorMoment(0, 0, 0, 0, 0, 0, 10, 0, 0).heapProzent());
    }

    @Test void derVerlaufBleibtBegrenztUndSeineAusgabeUnveraenderlich() {
        var verlauf = new MonitorVerlauf(2);
        verlauf.add(moment(1000, 10, 100, 200));
        var snapshot = verlauf.snapshot();
        verlauf.add(moment(2000, 18, 30, 300));
        verlauf.add(moment(3000, 20, 10, 400));
        assertEquals(1, snapshot.size());
        assertEquals(2, verlauf.snapshot().size());
        assertEquals("18.00", verlauf.zusammenfassung().get("tps-min"));
        assertEquals("20.00", verlauf.zusammenfassung().get("mspt-mittel"));
        assertEquals("400", verlauf.zusammenfassung().get("heap-max"));
        assertEquals("1", verlauf.zusammenfassung().get("zeitraum"));
        assertThrows(UnsupportedOperationException.class, () -> snapshot.clear());
    }

    @Test void kurzeAusschlaegeLoesenKeineWarnungAus() {
        var alarm = new MonitorAlarm();
        assertEquals(MonitorAlarm.Ereignis.KEINES, alarm.pruefen(0, true, 10000, 60000));
        assertEquals(MonitorAlarm.Ereignis.KEINES, alarm.pruefen(9000, true, 10000, 60000));
        assertEquals(MonitorAlarm.Ereignis.KEINES, alarm.pruefen(9500, false, 10000, 60000));
        assertEquals(MonitorAlarm.Ereignis.KEINES, alarm.pruefen(10000, true, 10000, 60000));
        assertEquals(MonitorAlarm.Ereignis.WARNUNG, alarm.pruefen(20000, true, 10000, 60000));
    }

    @Test void warntMitAbstandUndMeldetErholungNurEinmal() {
        var alarm = new MonitorAlarm();
        assertEquals(MonitorAlarm.Ereignis.WARNUNG, alarm.pruefen(0, true, 0, 60000));
        assertEquals(MonitorAlarm.Ereignis.KEINES, alarm.pruefen(10000, true, 0, 60000));
        assertEquals(MonitorAlarm.Ereignis.WARNUNG, alarm.pruefen(60000, true, 0, 60000));
        assertEquals(MonitorAlarm.Ereignis.ERHOLT, alarm.pruefen(70000, false, 0, 60000));
        assertEquals(MonitorAlarm.Ereignis.KEINES, alarm.pruefen(80000, false, 0, 60000));
    }
}
