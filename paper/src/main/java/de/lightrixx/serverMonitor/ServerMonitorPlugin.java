package de.lightrixx.servermonitor;

import net.kyori.adventure.bossbar.BossBar;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitTask;

import java.lang.management.ManagementFactory;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public final class ServerMonitorPlugin extends JavaPlugin implements Listener {
    private final Map<UUID, BukkitTask> tasks = new HashMap<>();
    private final Map<UUID, BossBar> bars = new HashMap<>();
    private MonitorEinstellungen settings;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        try {
            settings = MonitorEinstellungen.lesen(getConfig().getInt("update-interval-ticks", 10),
                    getConfig().getString("display-mode", "actionbar"));
        } catch (IllegalArgumentException error) {
            getSLF4JLogger().error("Ungültige ServerMonitor-Konfiguration.", error);
            getServer().getPluginManager().disablePlugin(this);
            return;
        }
        var command = getCommand("servermonitor");
        if (command == null) {
            getSLF4JLogger().error("Befehl /servermonitor fehlt in plugin.yml.");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }
        command.setExecutor(this);
        command.setTabCompleter((sender, cmd, alias, args) -> List.of());
        getServer().getPluginManager().registerEvents(this, this);
        getSLF4JLogger().info("ServerMonitor {} aktiviert.", getPluginMeta().getVersion());
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage(Component.text("Dieser Befehl ist nur für Spieler.", NamedTextColor.RED));
            return true;
        }
        if (!player.hasPermission("servermonitor.use")) {
            player.sendMessage(Component.text("Du hast keine Berechtigung.", NamedTextColor.RED));
            return true;
        }
        if (args.length != 0) {
            return false;
        }
        if (tasks.containsKey(player.getUniqueId())) {
            stop(player);
            player.sendMessage(Component.text("Server-Monitor deaktiviert.", NamedTextColor.GRAY));
        } else {
            tasks.put(player.getUniqueId(), getServer().getScheduler().runTaskTimer(this,
                    () -> update(player), 1L, settings.intervallTicks()));
            player.sendMessage(Component.text("Server-Monitor aktiviert. Erneut /servermonitor zum Beenden.", NamedTextColor.GREEN));
        }
        return true;
    }

    private void update(Player player) {
        if (!player.isOnline() || !player.hasPermission("servermonitor.use")) {
            stop(player);
            return;
        }
        var heap = ManagementFactory.getMemoryMXBean().getHeapMemoryUsage();
        // Spawnintervalle sind keine TPS. Paper stellt den echten Ein-Minuten-Mittelwert bereit.
        var values = new MonitorWerte(getServer().getOnlinePlayers().size(), getServer().getTPS()[0],
                heap.getUsed() / (1024 * 1024));
        var color = values.tps() >= 18 ? NamedTextColor.GREEN : values.tps() >= 15 ? NamedTextColor.YELLOW : NamedTextColor.RED;
        Component message = Component.text(values.text(), color);
        switch (settings.anzeige()) {
            case ACTIONBAR -> player.sendActionBar(message);
            case CHAT -> player.sendMessage(message);
            case BOSSBAR -> {
                BossBar bar = bars.computeIfAbsent(player.getUniqueId(), uuid -> {
                    BossBar created = BossBar.bossBar(message, values.fortschritt(), BossBar.Color.GREEN, BossBar.Overlay.PROGRESS);
                    player.showBossBar(created);
                    return created;
                });
                bar.name(message).progress(values.fortschritt())
                        .color(values.tps() >= 18 ? BossBar.Color.GREEN : values.tps() >= 15 ? BossBar.Color.YELLOW : BossBar.Color.RED);
            }
        }
    }

    private void stop(Player player) {
        BukkitTask task = tasks.remove(player.getUniqueId());
        if (task != null) {
            task.cancel();
        }
        BossBar bar = bars.remove(player.getUniqueId());
        if (bar != null) {
            player.hideBossBar(bar);
        }
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        stop(event.getPlayer());
    }

    @Override
    public void onDisable() {
        for (Player player : getServer().getOnlinePlayers()) {
            stop(player);
        }
        tasks.values().forEach(BukkitTask::cancel);
        tasks.clear();
        bars.clear();
    }
}
