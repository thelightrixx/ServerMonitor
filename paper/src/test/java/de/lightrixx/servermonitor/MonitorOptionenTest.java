package de.lightrixx.servermonitor;

import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.plugin.java.JavaPlugin;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class MonitorOptionenTest {
    @TempDir Path directory;
    private JavaPlugin plugin;
    @BeforeEach void setup() throws Exception {
        plugin = mock(JavaPlugin.class);
        when(plugin.getDataFolder()).thenReturn(directory.toFile());
        for (String file : new String[]{"config.yml", "messages.yml"}) {
            when(plugin.getResource(file)).thenAnswer(call -> getClass().getResourceAsStream('/' + file));
            try (var input = getClass().getResourceAsStream('/' + file)) { assertNotNull(input); Files.copy(input, directory.resolve(file)); }
        }
    }

    @Test void behaeltAlteKonfigurationenUndEigeneNachrichten() throws Exception {
        String config = "update-interval-ticks: 20\ndisplay-mode: bossbar\n";
        Files.writeString(directory.resolve("config.yml"), config);
        Files.writeString(directory.resolve("messages.yml"), "prefix: ''\ndisplay: '<red><spieler>'\n");
        var settings = MonitorOptionen.laden(plugin);
        assertEquals(20, settings.anzeige().intervallTicks());
        assertFalse(settings.warnungen());
        assertEquals(120, settings.verlaufGroesse());
        assertEquals("<click:run_command:'/op x'>", PlainTextComponentSerializer.plainText().serialize(settings.text("display", Map.of("spieler", "<click:run_command:'/op x'>"), false)));
        assertEquals(config, Files.readString(directory.resolve("config.yml")));
    }

    @Test void prueftAlleErweitertenEinstellungenVorUebernahme() throws Exception {
        for (String config : new String[]{"alerts: true", "history-samples: 0", "history-samples: 3601", "alerts:\n  tps-below: .NaN", "alerts:\n  cooldown-seconds: 0", "show-on-join: 'true'", ""}) {
            Files.writeString(directory.resolve("config.yml"), config);
            assertThrows(IllegalArgumentException.class, () -> MonitorOptionen.laden(plugin), config);
            assertEquals(config, Files.readString(directory.resolve("config.yml")));
        }
    }
}
