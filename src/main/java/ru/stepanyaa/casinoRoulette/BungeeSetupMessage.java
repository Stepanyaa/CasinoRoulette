package ru.stepanyaa.casinoRoulette;

import net.md_5.bungee.api.chat.BaseComponent;
import net.md_5.bungee.api.chat.ClickEvent;
import net.md_5.bungee.api.chat.ComponentBuilder;
import net.md_5.bungee.api.chat.HoverEvent;
import net.md_5.bungee.api.chat.TextComponent;
import org.bukkit.entity.Player;

public class BungeeSetupMessage {

    public static boolean isAvailable() {
        try {
            Class.forName("net.md_5.bungee.api.chat.BaseComponent");
            return true;
        } catch (ClassNotFoundException e) {
            return false;
        }
    }

    public static void sendSetupMessage(CasinoRoulette plugin, Player p) {
        try {
            sendRichSetupMessage(plugin, p);
        } catch (Exception e) {
            plugin.getLogger().warning("Failed to send clickable setup message, falling back to text: " + e.getMessage());
            sendSimpleSetupMessage(plugin, p);
        }
    }

    private static void sendRichSetupMessage(CasinoRoulette plugin, Player p) {
        ConfigManager cm = plugin.getConfigManager();
        p.sendMessage(cm.getMessage(p, "messages.setup.separator", "&6============================================="));
        p.sendMessage(cm.getMessage(p, "messages.setup.wizard_title", "&e[ CasinoRoulette Setup ]"));
        p.sendMessage(cm.getMessage(p, "messages.setup.wizard_subtitle", "&fLet's configure the plugin!"));
        p.sendMessage("");
        p.sendMessage(cm.getMessage(p, "messages.setup.step_economy",
                "&bChoose the server currency system:"));
        p.sendMessage(cm.getMessage(p, "messages.setup.lang_auto_info",
                "&7Language is selected automatically from the player's client."));
        p.sendMessage("");
        sendEconomyStep(plugin, p);
        p.sendMessage(cm.getMessage(p, "messages.setup.separator", "&6============================================="));
    }

    private static void sendSimpleSetupMessage(CasinoRoulette plugin, Player p) {
        ConfigManager cm = plugin.getConfigManager();
        p.sendMessage(cm.getMessage(p, "messages.setup.separator", "&6============================================="));
        p.sendMessage(cm.getMessage(p, "messages.setup.wizard_title", "&e[ CasinoRoulette Setup ]"));
        p.sendMessage(cm.getMessage(p, "messages.setup.wizard_subtitle", "&fLet's configure the plugin!"));
        p.sendMessage("");
        p.sendMessage(cm.getMessage(p, "messages.setup.step_economy",
                "&bChoose the server currency system:"));
        p.sendMessage(cm.getMessage(p, "messages.setup.lang_auto_info",
                "&7Language is selected automatically from the player's client."));
        p.sendMessage("");
        sendEconomyStep(plugin, p);
        p.sendMessage(cm.getMessage(p, "messages.setup.separator", "&6============================================="));
    }

    private static void sendEconomyStep(CasinoRoulette plugin, Player p) {
        ConfigManager cm = plugin.getConfigManager();

        boolean ecoReady = plugin.setupEconomy();
        boolean pointsReady = plugin.isPlayerPointsAvailable();

        ComponentBuilder builder = new ComponentBuilder("   ");

        BaseComponent[] vault = TextComponent.fromLegacyText(cm.getMessage(p,
                ecoReady ? "messages.setup.eco_vault" : "messages.setup.eco_vault_disabled",
                ecoReady ? "&a&l[ Vault Economy ]" : "&7&l[ Vault Economy ]"));
        for (BaseComponent c : vault) {
            c.setClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/casino setup eco vault"));
            c.setHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT,
                    TextComponent.fromLegacyText(cm.getMessage(p, "messages.setup.click", "&7Click"))));
        }

        BaseComponent[] points = TextComponent.fromLegacyText(cm.getMessage(p,
                pointsReady ? "messages.setup.eco_playerpoints" : "messages.setup.eco_playerpoints_disabled",
                pointsReady ? "&a&l[ PlayerPoints ]" : "&7&l[ PlayerPoints ]"));
        for (BaseComponent c : points) {
            c.setClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/casino setup eco playerpoints"));
            c.setHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT,
                    TextComponent.fromLegacyText(cm.getMessage(p, "messages.setup.click", "&7Click"))));
        }

        BaseComponent[] item = TextComponent.fromLegacyText(
                cm.getMessage(p, "messages.setup.eco_item", "&6&l[ Item Resource ]"));
        for (BaseComponent c : item) {
            c.setClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/casino setup eco item"));
            c.setHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT,
                    TextComponent.fromLegacyText(cm.getMessage(p, "messages.setup.click", "&7Click"))));
        }

        BaseComponent[] internal = TextComponent.fromLegacyText(
                cm.getMessage(p, "messages.setup.eco_internal", "&d&l[ Internal Economy ]"));
        for (BaseComponent c : internal) {
            c.setClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/casino setup eco internal"));
            c.setHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT,
                    TextComponent.fromLegacyText(cm.getMessage(p, "messages.setup.click", "&7Click"))));
        }

        BaseComponent[] auto = TextComponent.fromLegacyText(
                cm.getMessage(p, "messages.setup.eco_auto", "&b&l[ AUTO ]"));
        for (BaseComponent c : auto) {
            c.setClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/casino setup eco auto"));
            c.setHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT,
                    TextComponent.fromLegacyText(cm.getMessage(p, "messages.setup.click", "&7Click"))));
        }

        builder.append(vault)
                .append(new TextComponent("  "))
                .append(points)
                .append(new TextComponent("  "))
                .append(item)
                .append(new TextComponent("  "))
                .append(internal)
                .append(new TextComponent("  "))
                .append(auto);
        p.spigot().sendMessage(builder.create());
    }
}
