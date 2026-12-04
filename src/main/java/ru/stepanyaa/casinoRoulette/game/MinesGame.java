package ru.stepanyaa.casinoRoulette.game;

import ru.stepanyaa.casinoRoulette.events.CasinoEvents;
import ru.stepanyaa.casinoRoulette.platform.CasinoInventory;
import ru.stepanyaa.casinoRoulette.platform.CasinoItem;
import ru.stepanyaa.casinoRoulette.platform.CasinoPlayer;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;

public final class MinesGame {

    public static final String GUI_ID = "casino:mines";

    private static final int SIZE = 54;
    private static final int[] GRID_SLOTS = {
            10, 11, 12, 13, 14,
            19, 20, 21, 22, 23,
            28, 29, 30, 31, 32,
            37, 38, 39, 40, 41,
            46, 47, 48, 49, 50
    };
    private static final int HELP_SLOT = 0;
    private static final int STATUS_SLOT = 4;
    private static final int MINES_SLOT = 2;
    private static final int BET_SLOT = 6;
    private static final int START_SLOT = 8;
    private static final int BACK_SLOT = 45;
    private static final int BALANCE_SLOT = 51;
    private static final int CASHOUT_SLOT = 52;

    private final GameContext ctx;
    private final Random random = new Random();
    private final Map<UUID, Integer> bets = new ConcurrentHashMap<>();
    private final Map<UUID, Integer> mineCounts = new ConcurrentHashMap<>();
    private final Map<UUID, Round> rounds = new ConcurrentHashMap<>();
    private final Map<UUID, CasinoInventory> screens = new ConcurrentHashMap<>();

    private Consumer<CasinoPlayer> mainMenu = player -> { };

    public MinesGame(GameContext ctx) {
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
                ctx.msg(player, "gui.titles.mines", "Mines"), SIZE);
        screens.put(uuid, screen);
        bets.putIfAbsent(uuid, ctx.minBet());
        mineCounts.putIfAbsent(uuid, Math.max(1, Math.min(24,
                ctx.config().getInt("mines.default-mines", 3))));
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

        Round round = rounds.get(uuid);
        boolean active = round != null && !round.finished;

        if (slot == MINES_SLOT) {
            if (active) {
                return;
            }
            int count = mineCounts.getOrDefault(uuid, 3);
            if (event.clickType().isLeft()) {
                count += 1;
            } else if (event.clickType().isRight()) {
                count -= 1;
            }
            mineCounts.put(uuid, Math.max(1, Math.min(24, count)));
            ctx.playClick(player);
            render(uuid);
            return;
        }

        if (slot == BET_SLOT) {
            if (active) {
                return;
            }
            int step = ctx.minBet() >= 1000 ? 1000 : 10;
            if (event.clickType().isShift()) {
                step *= 10;
            }
            int amount = bets.getOrDefault(uuid, ctx.minBet());
            if (event.clickType().isLeft()) {
                amount += step;
            } else if (event.clickType().isRight()) {
                amount -= step;
            }
            bets.put(uuid, Math.max(ctx.minBet(), Math.min(ctx.maxBet(), amount)));
            ctx.playClick(player);
            render(uuid);
            return;
        }

        if (slot == START_SLOT) {
            startRound(player);
            return;
        }

        if (slot == CASHOUT_SLOT) {
            cashOut(player);
            return;
        }

        int cell = indexOf(slot);
        if (cell >= 0) {
            reveal(player, cell);
        }
    }

    private synchronized void startRound(CasinoPlayer player) {
        UUID uuid = player.uuid();
        Round existing = rounds.get(uuid);
        if (existing != null && !existing.finished) {
            return;
        }

        int bet = bets.getOrDefault(uuid, ctx.minBet());
        if (!ctx.chips().take(uuid, bet)) {
            ctx.tell(player, "messages.insufficient_funds", "&cInsufficient chips.");
            ctx.playLose(player);
            return;
        }

        int mineCount = Math.max(1, Math.min(24, mineCounts.getOrDefault(uuid, 3)));
        List<Integer> positions = new ArrayList<>();
        for (int i = 0; i < GRID_SLOTS.length; i++) {
            positions.add(i);
        }
        Collections.shuffle(positions, random);
        Set<Integer> mines = new HashSet<>(positions.subList(0, mineCount));
        rounds.put(uuid, new Round(bet, mineCount, mines));
        ctx.tell(player, "messages.mines.started", "&aMines round started. Reveal safe tiles and cash out when ready.",
                "bet", ctx.formatNumber(bet));
        ctx.playClick(player);
        render(uuid);
    }

    private synchronized void reveal(CasinoPlayer player, int cell) {
        UUID uuid = player.uuid();
        Round round = rounds.get(uuid);
        if (round == null || round.finished || round.opened.contains(cell)) {
            return;
        }

        round.opened.add(cell);
        if (round.mines.contains(cell)) {
            round.finished = true;
            ctx.stats().logGameResult(uuid, round.bet, 0, false);
            ctx.tell(player, "messages.mines.hit", "&cYou found a mine. The round is over.");
            ctx.playLose(player);
            render(uuid);
            return;
        }

        ctx.playClick(player);
        int safeTiles = round.opened.size();
        double multiplier = multiplier(round.mineCount, safeTiles);
        int payout = payout(round.bet, multiplier);
        ctx.tell(player, "messages.mines.safe", "&aSafe tile! Cash out: %payout% (x%multiplier%).",
                "payout", ctx.formatNumber(payout), "multiplier", String.format(java.util.Locale.ROOT, "%.2f", multiplier));
        ctx.playSpin(player, 1.2f);
        if (round.opened.size() >= GRID_SLOTS.length - round.mineCount) {
            finishWin(player, round, payout, multiplier);
            return;
        }
        render(uuid);
    }

    private synchronized void cashOut(CasinoPlayer player) {
        UUID uuid = player.uuid();
        Round round = rounds.get(uuid);
        if (round == null || round.finished || round.opened.isEmpty()) {
            return;
        }
        double multiplier = multiplier(round.mineCount, round.opened.size());
        finishWin(player, round, payout(round.bet, multiplier), multiplier);
    }

    private synchronized void finishWin(CasinoPlayer player, Round round, int payout, double multiplier) {
        UUID uuid = player.uuid();
        if (round.finished) {
            return;
        }
        round.finished = true;
        ctx.chips().add(uuid, payout);
        ctx.stats().logGameResult(uuid, round.bet, payout, true);
        ctx.tell(player, "messages.mines.cashed_out", "&6Cashed out %payout% at x%multiplier%!",
                "payout", ctx.formatNumber(payout), "multiplier", String.format(java.util.Locale.ROOT, "%.2f", multiplier));
        ctx.playWin(player);
        render(uuid);
    }

    private double multiplier(int mineCount, int safeTiles) {
        double probability = 1.0D;
        for (int i = 0; i < safeTiles; i++) {
            probability *= (25.0D - mineCount - i) / (25.0D - i);
        }
        if (probability <= 0.0D) {
            return 0.0D;
        }
        double rtp = Math.max(0.50D, Math.min(1.0D,
                ctx.config().getDouble("mines.return-to-player", 0.97D)));
        return rtp / probability;
    }

    private int payout(int bet, double multiplier) {
        return (int) Math.min(Integer.MAX_VALUE, Math.floor(bet * multiplier));
    }

    private void render(UUID uuid) {
        CasinoInventory screen = screens.get(uuid);
        if (screen == null) {
            return;
        }

        Round round = rounds.get(uuid);
        boolean active = round != null && !round.finished;
        screen.setItem(HELP_SLOT, ctx.item("BOOK",
                ctx.msg("gui.mines.help_name", "&e&lHow to play"),
                ctx.msgList("gui.mines.help_lore", java.util.Arrays.asList(
                        "&71. Set number of mines (LMB/RMB)",
                        "&7  and your bet (LMB/RMB, Shift = x10)",
                        "&72. Press START to place the bet",
                        "&73. Click tiles to reveal them",
                        "&74. Avoid mines — cash out anytime",
                        "&7   for the current multiplier"))));

        screen.setItem(STATUS_SLOT, ctx.item(active ? "NETHER_STAR" : "BOOK",
                active
                        ? ctx.msg("gui.mines.active", "&6Mines round in progress")
                        : ctx.msg("gui.mines.title", "&6&lMINES"),
                active
                        ? ctx.msg("gui.mines.progress", "&7Safe tiles: %opened%", "opened", round.opened.size())
                        : ctx.msg("gui.mines.instructions", "&7Set bet & mines, then START")));

        int minesVal = active ? round.mineCount : mineCounts.getOrDefault(uuid, 3);
        screen.setItem(MINES_SLOT, ctx.item("TNT",
                ctx.msg("gui.mines.mine_count", "&eMines: %count%", "count", minesVal),
                ctx.msgList("gui.mines.mine_lore", java.util.Arrays.asList(
                        "&7Left click: +1 mine",
                        "&7Right click: -1 mine",
                        "&7More mines = higher multiplier"))));

        screen.setItem(BET_SLOT, ctx.item("GOLD_INGOT",
                ctx.msg("common.bet_size", "&6Bet: %amount%",
                        "amount", ctx.formatNumber(bets.getOrDefault(uuid, ctx.minBet()))),
                ctx.msgList("common.bet_lore_shift", java.util.Arrays.asList(
                        "&7Left/Right click: +/- step",
                        "&7Shift: x10 step"))));

        screen.setItem(START_SLOT, ctx.item(active ? "GRAY_DYE" : "LIME_DYE",
                active ? ctx.msg("gui.mines.started", "&7Round started")
                        : ctx.msg("gui.mines.start", "&a&lSTART ROUND"),
                active ? ctx.msg("gui.mines.start_disabled", "&7Finish the current round first")
                        : ctx.msg("gui.mines.start_lore", "&7Click to place your bet")));

        for (int i = 0; i < GRID_SLOTS.length; i++) {
            CasinoItem tile;
            if (round == null || !round.opened.contains(i)) {
                tile = ctx.item("LIGHT_GRAY_STAINED_GLASS_PANE", "&f?");
            } else if (round.mines.contains(i)) {
                tile = ctx.item("TNT", ctx.msg("gui.mines.mine_revealed", "&cMine"));
            } else {
                tile = ctx.item("EMERALD", ctx.msg("gui.mines.safe_revealed", "&aSafe"));
            }
            if (round != null && round.finished && round.mines.contains(i)) {
                tile = ctx.item("TNT", ctx.msg("gui.mines.mine_revealed", "&cMine"));
            }
            screen.setItem(GRID_SLOTS[i], tile);
        }

        screen.setItem(BACK_SLOT, ctx.item("ARROW", ctx.msg("common.back", "&cBack")));
        screen.setItem(BALANCE_SLOT, ctx.item("GOLD_NUGGET",
                ctx.msg("gui.mines.balance", "&6Chips: %amount%", "amount",
                        ctx.formatNumber(ctx.chips().chips(uuid)))));
        if (active && !round.opened.isEmpty()) {
            double multiplier = multiplier(round.mineCount, round.opened.size());
            screen.setItem(CASHOUT_SLOT, ctx.item("EMERALD_BLOCK",
                    ctx.msg("gui.mines.cashout", "&a&lCASH OUT"),
                    ctx.msg("gui.mines.cashout_lore", "&7Payout: %payout% (x%multiplier%)",
                            "payout", ctx.formatNumber(payout(round.bet, multiplier)),
                            "multiplier", String.format(java.util.Locale.ROOT, "%.2f", multiplier))));
        } else {
            screen.setItem(CASHOUT_SLOT, ctx.item("BARRIER",
                    round != null && round.finished
                            ? ctx.msg("gui.mines.round_over", "&cRound over")
                            : ctx.msg("gui.mines.cashout_unavailable", "&7Reveal a safe tile first")));
        }
        screen.refresh();
    }

    private int indexOf(int slot) {
        for (int i = 0; i < GRID_SLOTS.length; i++) {
            if (GRID_SLOTS[i] == slot) {
                return i;
            }
        }
        return -1;
    }

    public void handleClose(CasinoEvents.InventoryClose event) {
        if (GUI_ID.equals(event.guiId())) {
            screens.remove(event.player().uuid());
        }
    }

    public synchronized void shutdown() {
        for (Map.Entry<UUID, Round> entry : rounds.entrySet()) {
            Round round = entry.getValue();
            if (!round.finished) {
                ctx.chips().add(entry.getKey(), round.bet);
            }
        }
        rounds.clear();
        screens.clear();
        bets.clear();
        mineCounts.clear();
    }

    public synchronized void forget(UUID uuid) {
        Round round = rounds.remove(uuid);
        if (round != null && !round.finished) {
            if (round.opened.isEmpty()) {
                ctx.chips().add(uuid, round.bet);
                ctx.logger().info("Refunded an unused Mines bet after player disconnect: " + uuid);
            } else {
                double multiplier = multiplier(round.mineCount, round.opened.size());
                int payout = payout(round.bet, multiplier);
                ctx.chips().add(uuid, payout);
                ctx.stats().logGameResult(uuid, round.bet, payout, true);
                ctx.logger().info("Automatically cashed out an unfinished Mines round after player disconnect: "
                        + uuid + " (" + payout + " chips, x"
                        + String.format(java.util.Locale.ROOT, "%.2f", multiplier) + ").");
            }
        }
        screens.remove(uuid);
        bets.remove(uuid);
        mineCounts.remove(uuid);
    }

    private static final class Round {
        private final int bet;
        private final int mineCount;
        private final Set<Integer> mines;
        private final Set<Integer> opened = new HashSet<>();
        private boolean finished;

        private Round(int bet, int mineCount, Set<Integer> mines) {
            this.bet = bet;
            this.mineCount = mineCount;
            this.mines = mines;
        }
    }
}
