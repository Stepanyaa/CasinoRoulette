package ru.stepanyaa.casinoRoulette.game;

import ru.stepanyaa.casinoRoulette.events.CasinoEvents;
import ru.stepanyaa.casinoRoulette.platform.CasinoInventory;
import ru.stepanyaa.casinoRoulette.platform.CasinoPlayer;

import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;

public final class DiceGame {

    public static final String GUI_ID = "casino:dice";

    private static final int SIZE = 27;
    private static final int HELP_SLOT = 4;
    private static final int BET_SLOT = 10;
    private static final int MODE_SLOT = 12;
    private static final int TARGET_SLOT = 14;
    private static final int ROLL_SLOT = 16;
    private static final int RESULT_SLOT = 18;
    private static final int BALANCE_SLOT = 22;
    private static final int BACK_SLOT = 26;

    private final GameContext ctx;
    private final Random random = new Random();
    private final Map<UUID, Integer> bets = new ConcurrentHashMap<>();
    private final Map<UUID, Integer> targets = new ConcurrentHashMap<>();
    private final Map<UUID, String> modes = new ConcurrentHashMap<>();
    private final Map<UUID, String> results = new ConcurrentHashMap<>();
    private final Map<UUID, CasinoInventory> screens = new ConcurrentHashMap<>();

    private Consumer<CasinoPlayer> mainMenu = player -> { };

    public DiceGame(GameContext ctx) {
        this.ctx = ctx;
    }

    public void onBack(Consumer<CasinoPlayer> mainMenu) {
        if (mainMenu != null) {
            this.mainMenu = mainMenu;
        }
    }

    public void open(CasinoPlayer player) {
        UUID uuid = player.uuid();
        CasinoInventory screen = ctx.inventory(GUI_ID,
                ctx.msg(player, "gui.titles.dice", "Dice"), SIZE);
        screens.put(uuid, screen);
        bets.putIfAbsent(uuid, ctx.minBet());
        targets.putIfAbsent(uuid, 50);
        modes.putIfAbsent(uuid, "OVER");
        render(uuid);
        player.openInventory(screen);
        ctx.playMenu(player);
    }

    public void handleClick(CasinoEvents.InventoryClick event) {
        if (!GUI_ID.equals(event.guiId()) || !event.isTopInventory()) {
            return;
        }

        CasinoPlayer player = event.player();
        UUID uuid = player.uuid();
        int slot = event.slot();

        if (slot == BACK_SLOT) {
            player.closeInventory();
            mainMenu.accept(player);
            return;
        }

        if (slot == HELP_SLOT) {
            ctx.playClick(player);
            return;
        }

        if (slot == BET_SLOT) {
            int step = ctx.minBet() >= 1000 ? 1000 : 10;
            int amount = bets.getOrDefault(uuid, ctx.minBet());
            amount += event.clickType().isLeft() ? step : event.clickType().isRight() ? -step : 0;
            bets.put(uuid, Math.max(ctx.minBet(), Math.min(ctx.maxBet(), amount)));
            ctx.playClick(player);
            render(uuid);
            return;
        }

        if (slot == MODE_SLOT) {
            String mode = modes.getOrDefault(uuid, "OVER");
            String nextMode = "OVER".equals(mode) ? "UNDER" : "EXACT".equals(mode) ? "OVER" : "EXACT";
            modes.put(uuid, nextMode);
            int target = targets.getOrDefault(uuid, 50);
            targets.put(uuid, clampTarget(nextMode, target));
            ctx.playClick(player);
            render(uuid);
            return;
        }

        if (slot == TARGET_SLOT) {
            int target = targets.getOrDefault(uuid, 50);
            int step = event.clickType().isShift() ? 10 : 1;
            target += event.clickType().isLeft() ? step : event.clickType().isRight() ? -step : 0;
            targets.put(uuid, clampTarget(modes.getOrDefault(uuid, "OVER"), target));
            ctx.playClick(player);
            render(uuid);
            return;
        }

        if (slot == ROLL_SLOT) {
            roll(player);
        }
    }

    private void roll(CasinoPlayer player) {
        UUID uuid = player.uuid();
        int bet = bets.getOrDefault(uuid, ctx.minBet());
        if (!ctx.chips().take(uuid, bet)) {
            ctx.tell(player, "messages.insufficient_funds", "&cInsufficient chips.");
            ctx.playLose(player);
            return;
        }

        int target = targets.getOrDefault(uuid, 50);
        String mode = modes.getOrDefault(uuid, "OVER");
        int result = random.nextInt(100) + 1;
        boolean won;
        double probability;

        if ("UNDER".equals(mode)) {
            won = result < target;
            probability = (target - 1) / 100.0D;
        } else if ("EXACT".equals(mode)) {
            won = result == target;
            probability = 0.01D;
        } else {
            won = result > target;
            probability = (100 - target) / 100.0D;
        }

        int payout = 0;
        if (won && probability > 0.0D) {
            double rtp = Math.max(0.50D, Math.min(1.0D,
                    ctx.config().getDouble("dice.return-to-player", 0.97D)));
            double multiplier = rtp / probability;
            payout = (int) Math.min(Integer.MAX_VALUE, Math.floor(bet * multiplier));
            ctx.chips().add(uuid, payout);
            ctx.stats().logGameResult(uuid, bet, payout, true);
            ctx.tell(player, "messages.dice.win", "&aYou rolled %result%! Payout: %payout% (x%multiplier%).",
                    "result", result, "payout", ctx.formatNumber(payout),
                    "multiplier", String.format(Locale.ROOT, "%.2f", multiplier));
            ctx.playWin(player);
        } else {
            ctx.stats().logGameResult(uuid, bet, 0, false);
            ctx.tell(player, "messages.dice.loss", "&cYou rolled %result%. Your prediction was incorrect.",
                    "result", result);
            ctx.playLose(player);
        }

        results.put(uuid, ctx.msg("gui.dice.last_result", "&eLast roll: &f%result% &7- %status%",
                "result", result, "status", won ? ctx.msg("gui.dice.win", "&aWIN") : ctx.msg("gui.dice.loss", "&cLOSS")));
        render(uuid);
    }

    private void render(UUID uuid) {
        CasinoInventory screen = screens.get(uuid);
        if (screen == null) {
            return;
        }

        String mode = modes.getOrDefault(uuid, "OVER");
        int target = targets.getOrDefault(uuid, 50);
        screen.setItem(HELP_SLOT, ctx.item("BOOK",
                ctx.msg("gui.dice.help_name", "&e&lHow to play Dice"),
                ctx.msgList("gui.dice.help_lore", java.util.Arrays.asList(
                        "&7Roll a number from 1 to 100.",
                        "&7Choose mode: OVER / UNDER / EXACT",
                        "&7and set the target number.",
                        "&7Higher risk = higher payout.",
                        "&7Example: OVER 50 wins on 51-100."))));

        screen.setItem(BET_SLOT, ctx.item("GOLD_INGOT",
                ctx.msg("common.bet_size", "&6Bet: %amount%", "amount",
                        ctx.formatNumber(bets.getOrDefault(uuid, ctx.minBet()))),
                ctx.msg("gui.dice.bet_lore", "&7Left click + | Right click -")));
        screen.setItem(MODE_SLOT, ctx.item("COMPARATOR",
                ctx.msg("gui.dice.mode", "&eMode: %mode%", "mode", modeName(mode)),
                ctx.msg("gui.dice.mode_lore", "&7Click to switch: OVER → UNDER → EXACT")));
        screen.setItem(TARGET_SLOT, ctx.item("TARGET",
                ctx.msg("gui.dice.target", "&eTarget: %target%", "target", target),
                ctx.msg("gui.dice.target_lore", "&7Left + | Right - | Shift = ±10")));
        screen.setItem(ROLL_SLOT, ctx.item("REDSTONE", ctx.msg("gui.dice.roll", "&a&lROLL DICE"),
                ctx.msg("gui.dice.roll_lore", "&7Roll from 1 to 100")));
        screen.setItem(RESULT_SLOT, ctx.item("PAPER",
                results.getOrDefault(uuid, ctx.msg("gui.dice.no_result", "&7No rolls yet"))));
        screen.setItem(BALANCE_SLOT, ctx.item("GOLD_NUGGET",
                ctx.msg("gui.dice.balance", "&6Chips: %amount%", "amount",
                        ctx.formatNumber(ctx.chips().chips(uuid)))));
        screen.setItem(BACK_SLOT, ctx.item("ARROW", ctx.msg("common.back", "&cBack")));
        screen.refresh();
    }

    private int clampTarget(String mode, int target) {
        if ("OVER".equals(mode)) {
            return Math.max(1, Math.min(99, target));
        }
        if ("UNDER".equals(mode)) {
            return Math.max(2, Math.min(100, target));
        }
        return Math.max(1, Math.min(100, target));
    }

    private String modeName(String mode) {
        return ctx.msg("gui.dice.modes." + mode.toLowerCase(Locale.ROOT),
                "OVER".equals(mode) ? "Over" : "UNDER".equals(mode) ? "Under" : "Exact");
    }

    public void handleClose(CasinoEvents.InventoryClose event) {
        if (GUI_ID.equals(event.guiId())) {
            screens.remove(event.player().uuid());
        }
    }

    public void forget(UUID uuid) {
        screens.remove(uuid);
        bets.remove(uuid);
        targets.remove(uuid);
        modes.remove(uuid);
        results.remove(uuid);
    }
}
