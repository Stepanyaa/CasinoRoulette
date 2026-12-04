package ru.stepanyaa.casinoRoulette;

import org.bukkit.ChatColor;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.command.CommandSender;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.Writer;

import ru.stepanyaa.casinoRoulette.config.YamlMerge;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class ConfigManager {
    private final CasinoRoulette plugin;
    private File configFile;
    private FileConfiguration config;
    private File langFile;
    private FileConfiguration langConfig;

    private static final String CURRENT_CONFIG_VERSION = "1.4.0";
    private static final String CURRENT_LANG_VERSION = "1.4.0";
    private static final List<String> SUPPORTED_LANGUAGES = Arrays.asList(
            "en", "ru", "de", "fr", "tr", "pl", "pt_br", "es", "it", "uk");
    private final Map<String, FileConfiguration> playerLanguages = new ConcurrentHashMap<>();
    private static final String LANG_FOLDER = "lang";

    public ConfigManager(CasinoRoulette plugin) {
        this.plugin = plugin;
        setupConfig();
        setupLanguage();
    }

    public void setupConfig() {
        configFile = new File(plugin.getDataFolder(), "config.yml");
        if (!configFile.exists()) {
            plugin.saveDefaultConfig();
            plugin.getLogger().info("Created default config.yml");
        }
        config = YamlConfiguration.loadConfiguration(configFile);
        config = updateFileIfNeeded(config, configFile, "config.yml", "config-version", CURRENT_CONFIG_VERSION);
    }

    public void setupLanguage() {
        String configured = config.getString("lang", "en");
        String lang = normalizeLanguage(configured);
        lang = lang.equals("auto") ? "en" : supportedLanguage(lang);

        String fileName = "messages_" + lang + ".yml";
        File folder = new File(plugin.getDataFolder(), LANG_FOLDER);
        if (!folder.exists() && !folder.mkdirs()) {
            plugin.getLogger().warning("Could not create language directory: " + folder.getAbsolutePath());
        }
        langFile = new File(folder, fileName);
        String resourcePath = LANG_FOLDER + "/" + fileName;

        if (!langFile.exists()) {
            if (plugin.getResource(resourcePath) != null) {
                plugin.saveResource(resourcePath, false);
            } else {
                resourcePath = LANG_FOLDER + "/messages_en.yml";
                langFile = new File(folder, "messages_en.yml");
                if (!langFile.exists() && plugin.getResource(resourcePath) != null) {
                    plugin.saveResource(resourcePath, false);
                }
            }
            plugin.getLogger().info("Created localization file: lang/" + langFile.getName());
        }

        langConfig = loadLanguageFile(langFile, resourcePath);
        playerLanguages.clear();
        langConfig = updateFileIfNeeded(langConfig, langFile, resourcePath,
                "config-version", CURRENT_LANG_VERSION);
    }

    private FileConfiguration loadLanguageFile(File file, String resourcePath) {
        YamlConfiguration loaded = new YamlConfiguration();
        try {
            loaded.load(file);
            return loaded;
        } catch (Exception invalidYaml) {
            File backup = new File(file.getParentFile(), file.getName() + ".invalid.backup");
            try {
                java.nio.file.Files.copy(file.toPath(), backup.toPath(),
                        java.nio.file.StandardCopyOption.REPLACE_EXISTING);
            } catch (IOException backupFailure) {
                plugin.getLogger().warning("Could not back up invalid " + file.getName()
                        + ": " + backupFailure.getMessage());
            }

            try {
                plugin.saveResource(resourcePath, true);
                loaded = new YamlConfiguration();
                loaded.load(file);
                plugin.getLogger().warning("Replaced invalid localization file " + file.getName()
                        + " with the bundled default. Original file: " + backup.getName());
                return loaded;
            } catch (Exception reloadFailure) {
                plugin.getLogger().severe("Could not repair localization file " + file.getName()
                        + ": " + reloadFailure.getMessage());
                return new YamlConfiguration();
            }
        }
    }

    private static String normalizeLanguage(String language) {
        if (language == null || language.trim().isEmpty()) {
            return "en";
        }
        return language.trim().toLowerCase(Locale.ROOT).replace('-', '_');
    }

    private FileConfiguration updateFileIfNeeded(FileConfiguration target, File targetFile,
                                                 String resourcePath, String versionKey,
                                                 String currentVersion) {
        String fileVersion = target.getString(versionKey, "0");
        boolean versionChanged = !fileVersion.equals(currentVersion);

        try (InputStream resourceStream = plugin.getResource(resourcePath)) {
            if (resourceStream == null) {
                plugin.getLogger().warning("Resource not found: " + resourcePath);
                return target;
            }

            String defaults = readAll(resourceStream);
            String current;
            try (InputStream currentStream = new FileInputStream(targetFile)) {
                current = readAll(currentStream);
            }

            YamlMerge.Result merged = YamlMerge.merge(current, defaults);
            if (!merged.changed() && !versionChanged) {
                return target;
            }

            String text = merged.text();
            if (versionChanged) {

                text = withVersion(text, versionKey, currentVersion);
            }

            java.nio.file.Files.copy(targetFile.toPath(),
                    new File(targetFile.getParentFile(), targetFile.getName() + ".backup").toPath(),
                    java.nio.file.StandardCopyOption.REPLACE_EXISTING);

            try (Writer writer = new OutputStreamWriter(
                    new FileOutputStream(targetFile), StandardCharsets.UTF_8)) {
                writer.write(text);
            }

            plugin.getLogger().info("Updated " + targetFile.getName() + " from " + fileVersion
                    + " to " + currentVersion + ": " + merged.addedKeys().size()
                    + " new option(s) added, comments and existing values preserved.");

            return YamlConfiguration.loadConfiguration(targetFile);
        } catch (Exception e) {
            plugin.getLogger().warning("Failed to update " + targetFile.getName() + ": " + e.getMessage());
            return target;
        }
    }

    private static String readAll(InputStream in) throws IOException {
        java.io.ByteArrayOutputStream buffer = new java.io.ByteArrayOutputStream();
        byte[] chunk = new byte[4096];
        int read;
        while ((read = in.read(chunk)) != -1) {
            buffer.write(chunk, 0, read);
        }
        return new String(buffer.toByteArray(), StandardCharsets.UTF_8);
    }

    private static String withVersion(String text, String versionKey, String version) {
        String[] lines = text.split("\n", -1);
        for (int i = 0; i < lines.length; i++) {
            if (lines[i].startsWith(versionKey + ":")) {
                lines[i] = versionKey + ": " + version;
                return String.join("\n", lines);
            }
        }
        return text + (text.endsWith("\n") ? "" : "\n") + versionKey + ": " + version + "\n";
    }

    public void saveConfig() {
        try { config.save(configFile); } catch (IOException e) { e.printStackTrace(); }
    }

    public void reload() {
        setupConfig();
        setupLanguage();
        plugin.getLogger().info("Plugin and localization successfully reloaded.");
    }

    public FileConfiguration getConfig() { return config; }

    public String getMessage(String path, String def, Object... placeholders) {
        return colorMessage(langConfig.getString(path, def), placeholders);
    }

    public String getMessage(CommandSender sender, String path, String def, Object... placeholders) {
        if (sender instanceof Player) {
            return getMessage((Player) sender, path, def, placeholders);
        }
        return getMessage(path, def, placeholders);
    }

    public String getMessage(Player player, String path, String def, Object... placeholders) {
        String configured = normalizeLanguage(config.getString("lang", "auto"));
        String locale = configured.equals("auto") ? playerLocale(player) : supportedLanguage(configured);
        FileConfiguration selected = playerLanguages.get(locale);
        if (selected == null) {
            File candidate = new File(plugin.getDataFolder(), LANG_FOLDER + "/messages_" + locale + ".yml");
            if (candidate.isFile()) {
                selected = YamlConfiguration.loadConfiguration(candidate);
                playerLanguages.put(locale, selected);
            }
        }
        String message = selected == null ? null : selected.getString(path, null);
        if (message == null) {
            message = langConfig.getString(path, def);
        }
        return colorMessage(message, placeholders);
    }

    private static String supportedLanguage(String language) {
        if (language == null || language.trim().isEmpty()) {
            return "en";
        }
        String normalized = normalizeLanguage(language);
        if (normalized.startsWith("pt_br")) {
            return "pt_br";
        }
        String shortLanguage = normalized.length() >= 2 ? normalized.substring(0, 2) : "en";
        return SUPPORTED_LANGUAGES.contains(shortLanguage) ? shortLanguage : "en";
    }

    private static String playerLocale(Player player) {
        if (player == null) {
            return "en";
        }
        try {
            Object raw = player.getLocale();
            String locale = raw instanceof Locale
                    ? ((Locale) raw).toLanguageTag()
                    : String.valueOf(raw);
            locale = normalizeLanguage(locale);
            return supportedLanguage(locale);
        } catch (Throwable ignored) {
            return "en";
        }
    }

    private static String colorMessage(String message, Object... placeholders) {
        String result = message == null ? "" : message;
        for (int i = 0; i < placeholders.length; i += 2) {
            if (i + 1 < placeholders.length) {
                result = result.replace("%" + placeholders[i] + "%", String.valueOf(placeholders[i + 1]));
            }
        }
        return ChatColor.translateAlternateColorCodes('&', result);
    }

    public List<String> getMessageList(String path, List<String> def, Object... placeholders) {
        List<String> list = langConfig.getStringList(path);
        if (list == null || list.isEmpty()) list = def;
        List<String> result = new ArrayList<>();
        for (String s : list) {
            String line = s;
            for (int i = 0; i < placeholders.length; i += 2) if (i + 1 < placeholders.length) line = line.replace("%" + placeholders[i] + "%", String.valueOf(placeholders[i + 1]));
            result.add(ChatColor.translateAlternateColorCodes('&', line));
        }
        return result;
    }
}
