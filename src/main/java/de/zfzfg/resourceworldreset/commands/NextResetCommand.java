package de.zfzfg.resourceworldreset.commands;

import de.zfzfg.resourceworldreset.manager.ResetManager;
import de.zfzfg.resourceworldreset.utils.ConfigManager;
import de.zfzfg.resourceworldreset.utils.MessageUtil;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;

public class NextResetCommand implements CommandExecutor {
    private final ResetManager resetManager;
    private final ConfigManager cfg;

    public NextResetCommand(ResetManager resetManager, ConfigManager cfg) {
        this.resetManager = resetManager;
        this.cfg = cfg;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission("rworld.info")) return true;
        String t = MessageUtil.formatDuration(resetManager.timeUntilNextReset());
        MessageUtil.sendPrefixed(sender, cfg, null, cfg.msg("next-reset-in").replace("{time}", t));
        return true;
    }
}