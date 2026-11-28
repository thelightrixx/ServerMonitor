package de.lightrixx.servermonitor;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.nio.file.Files;
import java.nio.file.Path;
import static org.junit.jupiter.api.Assertions.*;

class MonitorKonfigurationTest {
    @Test
    void lehntDefekteDateienUndFalscheTypenAb(@TempDir Path directory) throws Exception {
        Path file = directory.resolve("config.yml");
        for (String text : new String[]{"display-mode: [", "update-interval-ticks: langsam", "update-interval-ticks: 1.5", "update-interval-ticks: 9223372036854775807", "display-mode: true"}) {
            Files.writeString(file, text);
            assertThrows(IllegalArgumentException.class, () -> MonitorKonfiguration.laden(file.toFile()), text);
            assertEquals(text, Files.readString(file));
        }
    }

    @Test
    void liestDenMitgeliefertenStandard(@TempDir Path directory) throws Exception {
        Path file = directory.resolve("config.yml");
        try (var resource = getClass().getResourceAsStream("/config.yml")) {
            assertNotNull(resource);
            Files.copy(resource, file);
        }
        var settings = MonitorKonfiguration.laden(file.toFile());
        assertEquals(10, settings.intervallTicks());
        assertEquals(MonitorEinstellungen.Anzeige.ACTIONBAR, settings.anzeige());
    }
}
