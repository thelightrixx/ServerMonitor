package de.lightrixx.servermonitor;

import org.bukkit.configuration.file.YamlConfiguration;
import java.io.File;

final class MonitorKonfiguration {
    private MonitorKonfiguration() {}

    static MonitorEinstellungen laden(File file) {
        var yaml = new YamlConfiguration();
        try {
            yaml.load(file);
        } catch (Exception failure) {
            throw new IllegalArgumentException("config.yml konnte nicht gelesen werden.", failure);
        }
        if (yaml.contains("update-interval-ticks") && !yaml.isInt("update-interval-ticks") && !yaml.isLong("update-interval-ticks")) {
            throw new IllegalArgumentException("update-interval-ticks muss eine ganze Zahl sein.");
        }
        if (yaml.contains("display-mode") && !yaml.isString("display-mode")) {
            throw new IllegalArgumentException("display-mode muss actionbar, chat oder bossbar enthalten.");
        }
        long interval = yaml.getLong("update-interval-ticks", 10);
        if (interval < 1 || interval > 72000) {
            throw new IllegalArgumentException("update-interval-ticks muss zwischen 1 und 72000 liegen.");
        }
        return MonitorEinstellungen.lesen((int) interval, yaml.getString("display-mode", "actionbar"));
    }
}
