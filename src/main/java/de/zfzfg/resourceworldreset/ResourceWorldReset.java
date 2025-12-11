package de.zfzfg.resourceworldreset;

import de.zfzfg.resourceworldreset.commands.NextResetCommand;
import de.zfzfg.resourceworldreset.commands.RWorldResetCommand;
import de.zfzfg.resourceworldreset.listeners.WorldChangeListener;
import de.zfzfg.resourceworldreset.manager.ResetManager;
import de.zfzfg.resourceworldreset.utils.ConfigManager;
import org.bukkit.plugin.java.JavaPlugin;

public class ResourceWorldReset extends JavaPlugin {
    private ConfigManager configManager;
    private ResetManager resetManager;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        this.configManager = new ConfigManager(this);
        this.resetManager = new ResetManager(this, configManager);
        getServer().getPluginManager().registerEvents(new WorldChangeListener(this, resetManager, configManager), this);
        if (getCommand("rworldreset") != null) {
            getCommand("rworldreset").setExecutor(new RWorldResetCommand(this, resetManager, configManager));
            getCommand("rworldreset").setTabCompleter(new de.zfzfg.resourceworldreset.commands.RWorldResetTabCompleter());
        }
        if (getCommand("nextreset") != null) {
            getCommand("nextreset").setExecutor(new NextResetCommand(resetManager, configManager));
            getCommand("nextreset").setTabCompleter(new de.zfzfg.resourceworldreset.commands.NextResetTabCompleter());
        }
        if (configManager.isAutoScheduleOnStart()) resetManager.ensureSchedule();
    }

    @Override
    public void onDisable() {
        if (resetManager != null) resetManager.shutdown();
    }

    public ConfigManager getConfigManager() {
        return configManager;
    }

    public ResetManager getResetManager() {
        return resetManager;
    }
}