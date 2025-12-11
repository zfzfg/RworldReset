package de.zfzfg.resourceworldreset.manager;

import de.zfzfg.resourceworldreset.utils.ConfigManager;
import de.zfzfg.resourceworldreset.utils.MessageUtil;
import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.world.WorldLoadEvent;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitRunnable;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.atomic.AtomicBoolean;

public class ResetManager implements Listener {
    private final Plugin plugin;
    private final ConfigManager cfg;
    private long nextResetEpoch = -1L;
    private final List<Integer> scheduledTasks = new ArrayList<>();
    private final AtomicBoolean waitingForWorldLoad = new AtomicBoolean(false);
    private CompletableFuture<Boolean> worldLoadFuture;

    public ResetManager(Plugin plugin, ConfigManager cfg) {
        this.plugin = plugin;
        this.cfg = cfg;
        Bukkit.getPluginManager().registerEvents(this, plugin);
        long stored = cfg.getRuntimeNextReset();
        if (stored > System.currentTimeMillis()) nextResetEpoch = stored;
    }

    public void ensureSchedule() {
        if (nextResetEpoch <= System.currentTimeMillis()) scheduleFromNow();
        else scheduleWarnings();
    }

    public void scheduleFromNow() {
        nextResetEpoch = System.currentTimeMillis() + cfg.getIntervalSeconds() * 1000L;
        cfg.saveRuntimeNextReset(nextResetEpoch);
        scheduleWarnings();
        MessageUtil.broadcastPrefixed(cfg, "reset-scheduled", cfg.msg("reset-scheduled").replace("{time}", MessageUtil.formatDuration(Duration.between(Instant.now(), Instant.ofEpochMilli(nextResetEpoch)))));
    }

    private void scheduleWarnings() {
        cancelAll();
        long now = System.currentTimeMillis();
        for (Integer m : cfg.getWarningMinutes()) {
            long at = nextResetEpoch - m * 60_000L;
            long delayTicks = Math.max(1, (at - now) / 50);
            int id = Bukkit.getScheduler().runTaskLater(plugin, () -> warnMinutes(m), delayTicks).getTaskId();
            scheduledTasks.add(id);
        }
        long delayTicks = Math.max(1, (nextResetEpoch - now) / 50);
        int id = Bukkit.getScheduler().runTaskLater(plugin, this::performResetNow, delayTicks).getTaskId();
        scheduledTasks.add(id);
    }

    private void warnMinutes(int minutes) {
        for (Player p : Bukkit.getOnlinePlayers()) {
            MessageUtil.sendPrefixed(p, cfg, null, cfg.msg(minutes == 1 ? "warning-message-singular" : "warning-message").replace("{minutes}", String.valueOf(minutes)));
            MessageUtil.sendPrefixed(p, cfg, null, cfg.msg("warning-leave-world").replace("{world}", cfg.getWorldName()));
            MessageUtil.sendPrefixed(p, cfg, null, cfg.msg("warning-save-items"));
            if (minutes == 1) {
                MessageUtil.title(p, cfg, "title-reset-1min", "subtitle-reset-1min", cfg.getTitleOneMinuteDuration());
                if (cfg.isSoundsEnabled()) MessageUtil.playSound(p, cfg.getOneMinuteSoundName(), cfg.getOneMinuteSoundVolume(), cfg.getOneMinuteSoundPitch());
            } else {
                if (cfg.isTitlesEnabled()) p.sendTitle(MessageUtil.color(cfg.msg("title-reset-minutes").replace("{minutes}", String.valueOf(minutes))), MessageUtil.color(cfg.msg("subtitle-reset-minutes")), 10, cfg.getTitleWarningDuration(), 10);
                if (cfg.isSoundsEnabled()) MessageUtil.playSound(p, cfg.getWarningSoundName(), cfg.getWarningSoundVolume(), cfg.getWarningSoundPitch());
            }
        }
    }

    public void performResetNow() {
        MessageUtil.broadcastPrefixed(cfg, "world-reset-starting", null);
        teleportPlayersOut();
        if (cfg.isMultiverseEnabled()) resetWithMultiverse();
        else finishAfterCheck();
    }

    private void teleportPlayersOut() {
        World spawn = Bukkit.getWorld(cfg.getSpawnWorld());
        for (Player p : Bukkit.getOnlinePlayers()) {
            if (p.getWorld().getName().equalsIgnoreCase(cfg.getWorldName()) && spawn != null) {
                p.teleport(spawn.getSpawnLocation());
                MessageUtil.sendPrefixed(p, cfg, "player-teleported", null);
            }
        }
    }

    private void resetWithMultiverse() {
        int delay = cfg.getMultiverseCommandDelayTicks();
        Bukkit.getScheduler().runTask(plugin, () -> Bukkit.dispatchCommand(Bukkit.getConsoleSender(), "mv delete " + cfg.getWorldName()));
        Bukkit.getScheduler().runTaskLater(plugin, () -> Bukkit.dispatchCommand(Bukkit.getConsoleSender(), "mv confirm"), delay);
        Bukkit.getScheduler().runTaskLater(plugin, () -> Bukkit.dispatchCommand(Bukkit.getConsoleSender(), "mv create " + cfg.getWorldName() + " normal"), delay * 2L);
        waitForWorldLoadAndFinish(delay * 3L);
    }

    private void waitForWorldLoadAndFinish(long fallbackDelay) {
        waitingForWorldLoad.set(true);
        worldLoadFuture = new CompletableFuture<>();
        new BukkitRunnable() {
            int tries = 20;
            @Override public void run() {
                if (worldLoadFuture.isDone()) { cancel(); return; }
                World w = Bukkit.getWorld(cfg.getWorldName());
                if (w != null) { worldLoadFuture.complete(true); cancel(); }
                if (--tries <= 0) { worldLoadFuture.complete(false); cancel(); }
            }
        }.runTaskTimer(plugin, fallbackDelay, 40L);
        worldLoadFuture.whenComplete((ok, ex) -> finish(ok != null && ok));
    }

    @EventHandler
    public void onWorldLoad(WorldLoadEvent e) {
        if (!waitingForWorldLoad.get()) return;
        if (e.getWorld().getName().equalsIgnoreCase(cfg.getWorldName())) {
            waitingForWorldLoad.set(false);
            if (worldLoadFuture != null && !worldLoadFuture.isDone()) worldLoadFuture.complete(true);
        }
    }

    private void finishAfterCheck() {
        boolean ok = Bukkit.getWorld(cfg.getWorldName()) != null;
        finish(ok);
    }

    private void finish(boolean ok) {
        if (ok) {
            MessageUtil.broadcastPrefixed(cfg, "world-reset-complete", null);
            for (String cmd : cfg.getPostResetCommands()) {
                String r = cmd.replace("{world}", cfg.getWorldName());
                Bukkit.dispatchCommand(Bukkit.getConsoleSender(), r);
            }
            scheduleFromNow();
        }
    }

    public Duration timeUntilNextReset() {
        if (nextResetEpoch <= System.currentTimeMillis()) return Duration.ZERO;
        return Duration.ofMillis(nextResetEpoch - System.currentTimeMillis());
    }

    public long getNextResetEpoch() {
        return nextResetEpoch;
    }

    public void cancelAll() {
        for (Integer id : scheduledTasks) Bukkit.getScheduler().cancelTask(id);
        scheduledTasks.clear();
    }

    public void cancelSchedule() {
        cancelAll();
        nextResetEpoch = -1L;
        cfg.saveRuntimeNextReset(nextResetEpoch);
    }

    public void shutdown() {
        cancelAll();
    }
}