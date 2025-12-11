package de.zfzfg.resourceworldreset.listeners;

import de.zfzfg.resourceworldreset.manager.ResetManager;
import de.zfzfg.resourceworldreset.utils.ConfigManager;
import de.zfzfg.resourceworldreset.utils.MessageUtil;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerChangedWorldEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.entity.Player;

import java.time.Duration;

public class WorldChangeListener implements Listener {
    private final ResetManager resetManager;
    private final ConfigManager cfg;

    public WorldChangeListener(org.bukkit.plugin.Plugin plugin, ResetManager resetManager, ConfigManager cfg) {
        this.resetManager = resetManager;
        this.cfg = cfg;
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent e) {
        if (!cfg.isWarnOnJoin()) return;
        warnIfThreshold(e.getPlayer());
    }

    @EventHandler
    public void onWorldChange(PlayerChangedWorldEvent e) {
        if (!cfg.isWarnOnJoin()) return;
        warnIfThreshold(e.getPlayer());
    }

    private void warnIfThreshold(Player p) {
        if (!p.getWorld().getName().equalsIgnoreCase(cfg.getWorldName())) return;
        Duration d = resetManager.timeUntilNextReset();
        long minutes = d.toMinutes();
        if (minutes <= cfg.getWarnOnJoinThresholdMinutes()) {
            String msg = cfg.msg("join-warning").replace("{time}", MessageUtil.formatDuration(d));
            MessageUtil.sendPrefixed(p, cfg, null, msg);
        }
    }
}