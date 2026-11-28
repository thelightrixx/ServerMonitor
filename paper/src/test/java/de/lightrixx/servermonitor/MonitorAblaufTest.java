package de.lightrixx.servermonitor;

import org.bukkit.NamespacedKey;
import org.bukkit.Server;
import org.bukkit.command.Command;
import org.bukkit.entity.Player;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.scheduler.BukkitScheduler;
import org.bukkit.scheduler.BukkitTask;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.slf4j.LoggerFactory;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class MonitorAblaufTest {
    private ServerMonitorPlugin plugin;
    private Player player;
    private BukkitScheduler scheduler;
    private final Map<NamespacedKey, Object> values = new HashMap<>();
    private final NamespacedKey modeKey = new NamespacedKey("servermonitor", "display_mode");

    @BeforeEach void setup() throws Exception {
        plugin = mock(ServerMonitorPlugin.class, CALLS_REAL_METHODS);
        var server = mock(Server.class);
        doReturn(server).when(plugin).getServer();
        doReturn(LoggerFactory.getLogger(MonitorAblaufTest.class)).when(plugin).getSLF4JLogger();
        scheduler = mock(BukkitScheduler.class);
        when(server.getScheduler()).thenReturn(scheduler);
        when(scheduler.runTaskTimer(eq(plugin), any(Runnable.class), anyLong(), anyLong())).thenReturn(mock(BukkitTask.class));
        when(server.getTPS()).thenReturn(new double[]{20, 20, 20});
        when(server.getAverageTickTime()).thenReturn(10d);
        player = mock(Player.class);
        when(player.getUniqueId()).thenReturn(UUID.randomUUID());
        when(player.hasPermission("servermonitor.use")).thenReturn(true);
        doReturn(List.of(player)).when(server).getOnlinePlayers();
        var data = mock(PersistentDataContainer.class);
        when(player.getPersistentDataContainer()).thenReturn(data);
        when(data.get(any(), any())).thenAnswer(call -> values.get(call.getArgument(0)));
        doAnswer(call -> { values.put(call.getArgument(0), call.getArgument(2)); return null; }).when(data).set(any(), any(), any());
        field("modeKey", modeKey);
        field("alertKey", new NamespacedKey("servermonitor", "alerts"));
        field("enabledKey", new NamespacedKey("servermonitor", "display_enabled"));
        field("anzeigen", new HashMap<>()); field("bars", new HashMap<>());
        field("verlauf", new MonitorVerlauf(10)); field("alarm", new MonitorAlarm());
        field("settings", new MonitorOptionen(MonitorEinstellungen.lesen(10, "actionbar"), false, 10, false,
                17.5, 50, 90, 10, 60, true, Map.of("prefix", "", "display", "TPS <tps>", "enabled", "An", "disabled", "Aus", "mode", "<modus>", "no-permission", "Fehlendes Recht")));
    }

    private void field(String name, Object value) throws Exception {
        var field = ServerMonitorPlugin.class.getDeclaredField(name); field.setAccessible(true); field.set(plugin, value);
    }
    private void command(String... args) { plugin.onCommand(player, mock(Command.class), "servermonitor", args); }
    private void starten() throws Exception {
        var method = ServerMonitorPlugin.class.getDeclaredMethod("starten"); method.setAccessible(true); method.invoke(plugin);
    }

    @Test void wiederholtesEinschaltenErzeugtKeineWeiterenMessauftraege() throws Exception {
        starten();
        command("on"); command("on"); command("chat"); command("off");
        verify(scheduler, times(1)).runTaskTimer(eq(plugin), any(Runnable.class), anyLong(), anyLong());
        assertEquals("CHAT", values.get(modeKey));
    }

    @Test void moduswechselUndAusschaltenEntfernenDieBossbar() {
        command("bossbar");
        verify(player).showBossBar(any());
        command("chat");
        verify(player).hideBossBar(any());
        assertEquals("CHAT", values.get(modeKey));
    }

    @Test void fehlendesNutzungsrechtAendertKeineVoreinstellung() {
        when(player.hasPermission("servermonitor.use")).thenReturn(false);
        command("bossbar");
        assertFalse(values.containsKey(modeKey));
        verify(player, never()).showBossBar(any());
    }

    @Test void persoenlichesEinAusBleibtBeimErneutenBeitrittErhalten() {
        var quit = mock(org.bukkit.event.player.PlayerQuitEvent.class); when(quit.getPlayer()).thenReturn(player);
        var join = mock(org.bukkit.event.player.PlayerJoinEvent.class); when(join.getPlayer()).thenReturn(player);
        command("on"); plugin.onQuit(quit);
        plugin.onJoin(join);
        command();
        assertEquals((byte) 0, values.get(new NamespacedKey("servermonitor", "display_enabled")));
        plugin.onJoin(join);
        command();
        assertEquals((byte) 1, values.get(new NamespacedKey("servermonitor", "display_enabled")));
    }

    @Test void ungueltigeMessungErzeugtKeinenVerlaufUndDieNaechsteMessungFunktioniert() throws Exception {
        var tick = ServerMonitorPlugin.class.getDeclaredMethod("tick"); tick.setAccessible(true);
        var historyField = ServerMonitorPlugin.class.getDeclaredField("verlauf"); historyField.setAccessible(true);
        var history = (MonitorVerlauf) historyField.get(plugin);
        when(plugin.getServer().getTPS()).thenReturn(new double[]{Double.NaN, 20, 20});
        tick.invoke(plugin); assertTrue(history.snapshot().isEmpty());
        when(plugin.getServer().getTPS()).thenReturn(new double[]{20, 20, 20});
        tick.invoke(plugin); assertEquals(1, history.snapshot().size());
    }
}
