package de.lightrixx.servermonitor;

import net.kyori.adventure.bossbar.BossBar;
import net.kyori.adventure.text.Component;
import org.bukkit.NamespacedKey;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitTask;

import java.lang.management.ManagementFactory;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

public final class ServerMonitorPlugin extends JavaPlugin implements Listener {
    private de.lightrixx.servermonitor.update.PluginUpdater updater;
    private final Map<UUID, MonitorEinstellungen.Anzeige> anzeigen = new HashMap<>();
    private final Map<UUID, BossBar> bars = new HashMap<>();
    private NamespacedKey modeKey;
    private NamespacedKey alertKey;
    private NamespacedKey enabledKey;
    private MonitorOptionen settings;
    private MonitorVerlauf verlauf;
    private MonitorAlarm alarm = new MonitorAlarm();
    private BukkitTask task;
    private boolean messFehler;

    @Override public void onEnable() {
        for (String zeile : de.lightrixx.servermonitor.util.StartBanner.zeilen(getPluginMeta().getVersion(), getServer().getName())) {
            getSLF4JLogger().info(zeile);
        }
        modeKey = new NamespacedKey(this, "display_mode");
        alertKey = new NamespacedKey(this, "alerts");
        enabledKey = new NamespacedKey(this, "display_enabled");
        saveDefaultConfig();
        try { settings = MonitorOptionen.laden(this); }
        catch (IllegalArgumentException failure) {
            getSLF4JLogger().error("ServerMonitor konnte seine Einstellungen nicht laden.", failure);
            getServer().getPluginManager().disablePlugin(this); return;
        }
        verlauf = new MonitorVerlauf(settings.verlaufGroesse());
        var command = getCommand("servermonitor");
        if (command == null) throw new IllegalStateException("Befehl /servermonitor fehlt.");
        command.setExecutor(this);
        command.setTabCompleter((sender, cmd, alias, args) -> vorschlaege(sender, args));
        updater = de.lightrixx.servermonitor.update.PluginUpdater.starten(this, getFile().toPath(), "servermonitor", "servermonitor.update");
        de.lightrixx.servermonitor.command.FamilienBefehle.registrieren(this, this::senden);
        getServer().getPluginManager().registerEvents(this, this);
        starten();
        getSLF4JLogger().info("ServerMonitor {} aktiviert.", getPluginMeta().getVersion());
    }

    private void starten() {
        if (task != null) task.cancel();
        task = getServer().getScheduler().runTaskTimer(this, this::tick, 1, settings.anzeige().intervallTicks());
    }

    private MonitorMoment messen() {
        var heap = ManagementFactory.getMemoryMXBean().getHeapMemoryUsage();
        double[] tps = getServer().getTPS();
        if (tps == null || tps.length < 3) throw new IllegalStateException("Die Server-API liefert keine vollständigen TPS-Messwerte.");
        return new MonitorMoment(System.currentTimeMillis(), getServer().getOnlinePlayers().size(),
                Math.max(0, tps[0]), Math.max(0, tps[1]), Math.max(0, tps[2]),
                Math.max(0, getServer().getAverageTickTime()), heap.getUsed() / 1048576,
                Math.max(0, heap.getMax()) / 1048576, ManagementFactory.getRuntimeMXBean().getUptime() / 1000);
    }

    private void senden(CommandSender sender, String key, Map<String, String> values) { sender.sendMessage(settings.text(key, values, true)); }
    private void senden(CommandSender sender, String key) { senden(sender, key, Map.of()); }
    private void syntax(CommandSender sender, String syntax) { senden(sender, "syntax", Map.of("befehl", syntax)); }

    @Override public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        String action = args.length == 0 ? "toggle" : args[0].toLowerCase(Locale.ROOT);
        if (!List.of("help", "version", "reload", "diagnostics").contains(action) && !sender.hasPermission("servermonitor.use")) { senden(sender, "no-permission"); return true; }
        if (args.length > (action.equals("alerts") ? 2 : 1)) { senden(sender, "help"); return true; }
        switch (action) {
            case "help" -> senden(sender, "help");
            case "once" -> {
                try { senden(sender, "snapshot", messen().platzhalter()); }
                catch (RuntimeException failure) { getSLF4JLogger().warn("Momentaufnahme nicht verfügbar.", failure); senden(sender, "measurement-unavailable"); }
            }
            case "history" -> senden(sender, "history", verlauf.zusammenfassung());
            case "version" -> senden(sender, "version", Map.of("version", getPluginMeta().getVersion(), "paper", getServer().getMinecraftVersion(), "java", Integer.toString(Runtime.version().feature())));
            case "diagnostics" -> {
                if (!sender.hasPermission("servermonitor.diagnostics")) { senden(sender, "no-permission"); break; }
                senden(sender, "diagnostics", Map.of("anzeigen", Integer.toString(anzeigen.size()), "bossbars", Integer.toString(bars.size()),
                        "messpunkte", Integer.toString(verlauf.snapshot().size()), "ticks", Integer.toString(settings.anzeige().intervallTicks()), "warnungen", Boolean.toString(settings.warnungen())));
            }
            case "reload" -> {
                if (!sender.hasPermission("servermonitor.reload")) { senden(sender, "no-permission"); break; }
                try {
                    var nextUpdates = updater == null ? null : updater.vorbereiten();
                    var neu = MonitorOptionen.laden(this);
                    var neuerVerlauf = new MonitorVerlauf(neu.verlaufGroesse());
                    verlauf.snapshot().forEach(neuerVerlauf::add);
                    settings = neu; verlauf = neuerVerlauf; alarm = new MonitorAlarm();
                    if (nextUpdates != null) updater.uebernehmen(nextUpdates);
                    starten();
                    senden(sender, "reloaded");
                } catch (IllegalArgumentException failure) {
                    getSLF4JLogger().warn("ServerMonitor-Reload abgebrochen. Die bisherigen Werte bleiben aktiv.", failure);
                    senden(sender, "reload-failed");
                }
            }
            case "alerts" -> {
                if (!(sender instanceof Player player)) { senden(sender, "player-only"); break; }
                if (!player.hasPermission("servermonitor.alerts")) { senden(sender, "no-permission"); break; }
                if (args.length != 2 || !List.of("on", "off").contains(args[1].toLowerCase(Locale.ROOT))) { syntax(sender, "/servermonitor alerts on|off"); break; }
                boolean on = args[1].equalsIgnoreCase("on");
                player.getPersistentDataContainer().set(alertKey, PersistentDataType.BYTE, (byte) (on ? 1 : 0));
                senden(sender, on ? "alerts-enabled" : "alerts-disabled");
            }
            case "toggle", "on", "off", "actionbar", "chat", "bossbar" -> {
                if (!(sender instanceof Player player)) { senden(sender, "player-only"); break; }
                if (action.equals("off") || (action.equals("toggle") && anzeigen.containsKey(player.getUniqueId()))) {
                    player.getPersistentDataContainer().set(enabledKey, PersistentDataType.BYTE, (byte) 0);
                    stop(player); senden(player, "disabled"); break;
                }
                var mode = gespeicherterModus(player);
                if (!action.equals("on") && !action.equals("toggle")) {
                    mode = MonitorEinstellungen.Anzeige.valueOf(action.toUpperCase(Locale.ROOT));
                    player.getPersistentDataContainer().set(modeKey, PersistentDataType.STRING, mode.name());
                    senden(player, "mode", Map.of("modus", action));
                }
                stop(player);
                player.getPersistentDataContainer().set(enabledKey, PersistentDataType.BYTE, (byte) 1);
                anzeigen.put(player.getUniqueId(), mode);
                senden(player, "enabled", Map.of("modus", mode.name().toLowerCase(Locale.ROOT)));
                try { anzeigen(player, mode, messen()); }
                catch (RuntimeException failure) { getSLF4JLogger().warn("Erste Servermessung noch nicht verfügbar.", failure); senden(player, "measurement-unavailable"); }
            }
            default -> senden(sender, "help");
        }
        return true;
    }

    private MonitorEinstellungen.Anzeige gespeicherterModus(Player player) {
        String value = player.getPersistentDataContainer().get(modeKey, PersistentDataType.STRING);
        if (value != null) try { return MonitorEinstellungen.Anzeige.valueOf(value); }
        catch (IllegalArgumentException failure) { getSLF4JLogger().debug("Ungültiger gespeicherter Anzeigemodus für {}: {}", player.getUniqueId(), value); }
        return settings.anzeige().anzeige();
    }

    private void tick() {
        try { abtasten(); messFehler = false; }
        catch (RuntimeException failure) {
            if (!messFehler) getSLF4JLogger().warn("Servermessung vorübergehend nicht verfügbar; der nächste Messpunkt wird erneut versucht.", failure);
            messFehler = true;
        }
    }
    private void abtasten() {
        MonitorMoment moment = messen();
        verlauf.add(moment);
        for (var entry : Map.copyOf(anzeigen).entrySet()) {
            Player player = getServer().getPlayer(entry.getKey());
            if (player == null) { anzeigen.remove(entry.getKey()); bars.remove(entry.getKey()); continue; }
            if (!player.isOnline() || !player.hasPermission("servermonitor.use")) stop(player);
            else anzeigen(player, entry.getValue(), moment);
        }
        if (!settings.warnungen()) return;
        var gruende = new java.util.ArrayList<String>();
        if (moment.tps() < settings.tpsGrenze()) gruende.add("TPS");
        if (moment.mspt() > settings.msptGrenze()) gruende.add("MSPT");
        if (moment.heapProzent() > settings.heapGrenze()) gruende.add("Heap");
        var event = alarm.pruefen(System.nanoTime() / 1_000_000, !gruende.isEmpty(), settings.warnDauer() * 1000L, settings.warnAbstand() * 1000L);
        if (event == MonitorAlarm.Ereignis.KEINES || (event == MonitorAlarm.Ereignis.ERHOLT && !settings.erholung())) return;
        var values = new HashMap<>(moment.platzhalter()); values.put("ursache", String.join(", ", gruende));
        String key = event == MonitorAlarm.Ereignis.WARNUNG ? "warning" : "recovered";
        if (event == MonitorAlarm.Ereignis.WARNUNG) getSLF4JLogger().warn("Serverlast: {}. TPS {}, MSPT {}, Heap {} %.", String.join(", ", gruende), moment.tps(), moment.mspt(), moment.heapProzent());
        else getSLF4JLogger().info("Die gemeldete Serverlast liegt wieder innerhalb der Grenzwerte.");
        for (Player player : getServer().getOnlinePlayers()) {
            Byte enabled = player.getPersistentDataContainer().get(alertKey, PersistentDataType.BYTE);
            if (player.hasPermission("servermonitor.alerts") && (enabled == null || enabled == 1)) senden(player, key, values);
        }
    }

    private void anzeigen(Player player, MonitorEinstellungen.Anzeige mode, MonitorMoment value) {
        Component message = settings.text("display", value.platzhalter(), false);
        switch (mode) {
            case ACTIONBAR -> player.sendActionBar(message);
            case CHAT -> player.sendMessage(message);
            case BOSSBAR -> {
                var color = value.tps() >= 18 ? BossBar.Color.GREEN : value.tps() >= 15 ? BossBar.Color.YELLOW : BossBar.Color.RED;
                BossBar bar = bars.computeIfAbsent(player.getUniqueId(), id -> {
                    BossBar created = BossBar.bossBar(message, value.fortschritt(), color, BossBar.Overlay.PROGRESS);
                    player.showBossBar(created); return created;
                });
                bar.name(message).progress(value.fortschritt()).color(color);
            }
        }
    }

    private void stop(Player player) {
        var vorher = anzeigen.remove(player.getUniqueId());
        BossBar bar = bars.remove(player.getUniqueId());
        if (bar != null) player.hideBossBar(bar);
        if (vorher == MonitorEinstellungen.Anzeige.ACTIONBAR) player.sendActionBar(Component.empty());
    }

    private List<String> vorschlaege(CommandSender sender, String[] args) {
        if (!sender.hasPermission("servermonitor.use")) return List.of();
        var options = new java.util.ArrayList<String>();
        if (args.length == 1) {
            options.addAll(List.of("on", "off", "actionbar", "chat", "bossbar", "once", "history", "version", "help"));
            for (String name : List.of("reload", "diagnostics", "alerts")) if (sender.hasPermission("servermonitor." + name)) options.add(name);
        } else if (args.length == 2 && args[0].equalsIgnoreCase("alerts") && sender.hasPermission("servermonitor.alerts")) options.addAll(List.of("on", "off"));
        String prefix = args.length == 0 ? "" : args[args.length - 1].toLowerCase(Locale.ROOT);
        return options.stream().filter(s -> s.startsWith(prefix)).toList();
    }

    @EventHandler public void onJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        Byte enabled = player.getPersistentDataContainer().get(enabledKey, PersistentDataType.BYTE);
        if ((enabled == null ? settings.beimBeitritt() : enabled == 1) && player.hasPermission("servermonitor.use")) anzeigen.put(player.getUniqueId(), gespeicherterModus(player));
    }
    @EventHandler public void onQuit(PlayerQuitEvent event) { stop(event.getPlayer()); }
    @Override public void onDisable() {
        if (updater != null) updater.beenden();
        if (task != null) task.cancel();
        for (Player player : getServer().getOnlinePlayers()) stop(player);
        anzeigen.clear(); bars.clear();
    }
}
