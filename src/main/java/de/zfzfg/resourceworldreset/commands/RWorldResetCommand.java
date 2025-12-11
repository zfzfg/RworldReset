package de.zfzfg.resourceworldreset.commands;

import de.zfzfg.resourceworldreset.manager.ResetManager;
import de.zfzfg.resourceworldreset.utils.ConfigManager;
import de.zfzfg.resourceworldreset.utils.MessageUtil;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;

import java.time.Duration;
import java.time.Instant;

public class RWorldResetCommand implements CommandExecutor {
    private final ResetManager resetManager;
    private final ConfigManager cfg;

    public RWorldResetCommand(org.bukkit.plugin.Plugin plugin, ResetManager resetManager, ConfigManager cfg) {
        this.resetManager = resetManager;
        this.cfg = cfg;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission("rworld.admin")) return true;
        if (args.length == 0) {
            MessageUtil.sendPrefixed(sender, cfg, null, "Usage: /" + label + " [now|schedule|cancel|info]");
            return true;
        }
        String sub = args[0].toLowerCase();
        switch (sub) {
            case "now":
                MessageUtil.sendPrefixed(sender, cfg, "manual-reset-started", null);
                resetManager.cancelSchedule();
                resetManager.performResetNow();
                return true;
            case "schedule":
                resetManager.scheduleFromNow();
                return true;
            case "cancel":
                resetManager.cancelSchedule();
                MessageUtil.sendPrefixed(sender, cfg, "reset-cancelled", null);
                return true;
            case "info":
                Duration d = resetManager.timeUntilNextReset();
                String t = MessageUtil.formatDuration(d);
                MessageUtil.sendPrefixed(sender, cfg, null, cfg.msg("next-reset-in").replace("{time}", t));
                return true;
            default:
                MessageUtil.sendPrefixed(sender, cfg, null, "Usage: /" + label + " [now|schedule|cancel|info]");
                return true;
        }
    }
}