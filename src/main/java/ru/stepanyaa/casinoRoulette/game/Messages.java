package ru.stepanyaa.casinoRoulette.game;

import ru.stepanyaa.casinoRoulette.config.YamlDocument;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public final class Messages {

    private final Map<String, YamlDocument> languages = new ConcurrentHashMap<>();
    private volatile String defaultLang = "en";
    private volatile YamlDocument fallback = YamlDocument.empty();

    public Messages() {
    }

    public void setDefaultLang(String lang) {
        if (lang != null && !lang.isEmpty()) {
            this.defaultLang = lang.toLowerCase();
        }
    }

    public void put(String lang, YamlDocument doc) {
        if (lang != null && doc != null) {
            languages.put(lang.toLowerCase(), doc);
            if ("en".equalsIgnoreCase(lang) || fallback == null || fallback == YamlDocument.empty()) {
                fallback = doc;
            }
        }
    }

    public void update(YamlDocument reloaded) {
        if (reloaded != null) {
            languages.put(defaultLang, reloaded);
            if ("en".equals(defaultLang)) {
                fallback = reloaded;
            }
        }
    }

    private YamlDocument resolve(String locale) {
        if (locale != null) {
            String key = locale.trim().toLowerCase(java.util.Locale.ROOT).replace('-', '_');
            YamlDocument doc = languages.get(key);
            if (doc != null) {
                return doc;
            }
            if (key.length() > 2) {
                doc = languages.get(key.substring(0, 2));
                if (doc != null) {
                    return doc;
                }
            }
        }
        YamlDocument def = languages.get(defaultLang);
        return def != null ? def : fallback;
    }

    public String get(String path, String def, Object... placeholders) {
        return get((String) null, path, def, placeholders);
    }

    public String get(String locale, String path, String def, Object... placeholders) {
        YamlDocument lang = resolve(locale);
        String raw = lang.getString(path, null);
        if (raw == null && lang != fallback) {
            raw = fallback.getString(path, def);
        }
        if (raw == null) {
            raw = def;
        }
        return apply(raw, placeholders);
    }

    public List<String> getList(String path, List<String> def, Object... placeholders) {
        return getList((String) null, path, def, placeholders);
    }

    public List<String> getList(String locale, String path, List<String> def, Object... placeholders) {
        YamlDocument lang = resolve(locale);
        List<String> lines = lang.getStringList(path);
        if (lines.isEmpty() && lang != fallback) {
            lines = fallback.getStringList(path);
        }
        if (lines.isEmpty()) {
            lines = def == null ? new ArrayList<>() : new ArrayList<>(def);
        }
        List<String> result = new ArrayList<>(lines.size());
        for (String line : lines) {
            result.add(apply(line, placeholders));
        }
        return result;
    }

    public List<String> getList(String path, String... def) {
        return getList(path, Arrays.asList(def));
    }

    public String prefix() {
        return get("messages.prefix", "&7[&6Casino&7] ");
    }

    public String prefix(String locale) {
        return get(locale, "messages.prefix", "&7[&6Casino&7] ");
    }

    public String chat(String path, String def, Object... placeholders) {
        return prefix() + get(path, def, placeholders);
    }

    public String chat(String locale, String path, String def, Object... placeholders) {
        return prefix(locale) + get(locale, path, def, placeholders);
    }

    private static String apply(String template, Object... placeholders) {
        if (template == null) {
            return "";
        }
        String text = template;
        for (int i = 0; i + 1 < placeholders.length; i += 2) {
            text = text.replace("%" + placeholders[i] + "%", String.valueOf(placeholders[i + 1]));
        }
        return text;
    }
}
