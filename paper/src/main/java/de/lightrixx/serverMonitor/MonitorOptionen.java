package de.lightrixx.servermonitor;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

record MonitorOptionen(MonitorEinstellungen anzeige, boolean beimBeitritt, int verlaufGroesse,
        boolean warnungen, double tpsGrenze, double msptGrenze, double heapGrenze,
        int warnDauer, int warnAbstand, boolean erholung, Map<String, String> texte) {
    static MonitorOptionen laden(JavaPlugin plugin) {
        var settings = MonitorKonfiguration.laden(new File(plugin.getDataFolder(), "config.yml"));
        try {
            var yaml = lesen(new File(plugin.getDataFolder(), "config.yml"));
            if (yaml.getKeys(false).isEmpty()) throw new IllegalArgumentException("config.yml ist leer.");
            var standard = new YamlConfiguration();
            try (var input = plugin.getResource("config.yml")) {
                if (input == null) throw new IllegalArgumentException("config.yml-Vorlage fehlt.");
                standard.load(new InputStreamReader(input, StandardCharsets.UTF_8));
            }
            for (String key : standard.getKeys(true)) if (standard.isConfigurationSection(key) && yaml.contains(key) && !yaml.isConfigurationSection(key)) {
                throw new IllegalArgumentException("Abschnitt erwartet: " + key);
            }
            yaml.setDefaults(standard);
            var messages = new YamlConfiguration();
            try (var input = plugin.getResource("messages.yml")) {
                if (input == null) throw new IllegalArgumentException("Nachrichtenvorlage fehlt.");
                messages.load(new InputStreamReader(input, StandardCharsets.UTF_8));
            }
            var textFile = new File(plugin.getDataFolder(), "messages.yml");
            if (!textFile.exists()) plugin.saveResource("messages.yml", false);
            var own = lesen(textFile);
            if (own.getKeys(false).isEmpty()) throw new IllegalArgumentException("messages.yml ist leer.");
            var texts = new HashMap<String, String>();
            for (String key : messages.getKeys(false)) {
                Object raw = own.contains(key) ? own.get(key) : messages.get(key);
                if (!(raw instanceof String value) || (!key.equals("prefix") && value.isBlank())) throw new IllegalArgumentException("Text erwartet: " + key);
                texts.put(key, value);
            }
            return new MonitorOptionen(settings, bool(yaml, "show-on-join"), integer(yaml, "history-samples", 1, 3600),
                    bool(yaml, "alerts.enabled"), number(yaml, "alerts.tps-below", 0, 20), number(yaml, "alerts.mspt-above", 0, 60000),
                    number(yaml, "alerts.heap-percent-above", 1, 100), integer(yaml, "alerts.minimum-seconds", 0, 3600),
                    integer(yaml, "alerts.cooldown-seconds", 1, 86400), bool(yaml, "alerts.recovery-message"), Map.copyOf(texts));
        } catch (Exception failure) {
            throw new IllegalArgumentException("ServerMonitor-Konfiguration konnte nicht geladen werden: " + failure.getMessage(), failure);
        }
    }

    private static YamlConfiguration lesen(File file) throws Exception {
        if (java.nio.file.Files.size(file.toPath()) > 1024 * 1024) throw new IllegalArgumentException(file.getName() + " ist größer als 1 MiB.");
        String content = java.nio.file.Files.readString(file.toPath(), StandardCharsets.UTF_8);
        var options = new org.yaml.snakeyaml.LoaderOptions(); options.setAllowDuplicateKeys(false); options.setCodePointLimit(1024 * 1024);
        new org.yaml.snakeyaml.Yaml(new org.yaml.snakeyaml.constructor.SafeConstructor(options)).load(content);
        var yaml = new YamlConfiguration(); yaml.loadFromString(content);
        if (yaml.getKeys(false).isEmpty()) throw new IllegalArgumentException(file.getName() + " ist leer.");
        return yaml;
    }

    Component text(String key, Map<String, String> values, boolean prefix) {
        return MiniMessage.miniMessage().deserialize((prefix ? texte.get("prefix") : "") + texte.getOrDefault(key, key),
                values.entrySet().stream().map(e -> Placeholder.unparsed(e.getKey(), e.getValue())).toArray(TagResolver[]::new));
    }
    private static boolean bool(YamlConfiguration yaml, String key) {
        if (!(yaml.get(key) instanceof Boolean value)) throw new IllegalArgumentException("true/false erwartet: " + key);
        return value;
    }
    private static int integer(YamlConfiguration yaml, String key, int min, int max) {
        if (!(yaml.get(key) instanceof Integer value) || value < min || value > max) throw new IllegalArgumentException("Zahl außerhalb des Bereichs: " + key);
        return value;
    }
    private static double number(YamlConfiguration yaml, String key, double min, double max) {
        if (!(yaml.get(key) instanceof Number value) || !Double.isFinite(value.doubleValue()) || value.doubleValue() < min || value.doubleValue() > max) throw new IllegalArgumentException("Ungültiger Grenzwert: " + key);
        return value.doubleValue();
    }
}
