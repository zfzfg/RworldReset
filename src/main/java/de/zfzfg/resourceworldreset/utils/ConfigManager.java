package de.zfzfg.resourceworldreset.utils;

import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.plugin.Plugin;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ConfigManager {
    private final Plugin plugin;

    public ConfigManager(Plugin plugin) {
        this.plugin = plugin;
    }

    public FileConfiguration cfg() {
        return plugin.getConfig();
    }

    public void saveRuntimeNextReset(long epochMillis) {
        cfg().set("runtime.next-reset-epoch", epochMillis);
        plugin.saveConfig();
    }

    public long getRuntimeNextReset() {
        return cfg().getLong("runtime.next-reset-epoch", -1L);
    }

    public String getWorldName() {
        return cfg().getString("world.name", "rworld");
    }

    public String getSpawnWorld() {
        return cfg().getString("world.spawn-world", "world");
    }

    public boolean isWarnOnJoin() {
        return cfg().getBoolean("world.warn-on-join", true);
    }

    public int getWarnOnJoinThresholdMinutes() {
        return cfg().getInt("world.warn-on-join-threshold", 10);
    }

    public int getIntervalSeconds() {
        return cfg().getInt("reset.interval-seconds", 604800);
    }

    public boolean isAutoScheduleOnStart() {
        return cfg().getBoolean("reset.auto-schedule-on-start", true);
    }

    public List<Integer> getWarningMinutes() {
        List<Integer> d = new ArrayList<>();
        for (Object o : cfg().getList("reset.warnings", Collections.emptyList())) {
            if (o instanceof Number) d.add(((Number) o).intValue());
        }
        d.sort(Integer::compareTo);
        return d;
    }

    public List<String> getPostResetCommands() {
        List<String> cmds = new ArrayList<>();
        for (Object o : cfg().getList("reset.post-reset-commands", Collections.emptyList())) {
            if (o != null) cmds.add(String.valueOf(o));
        }
        return cmds;
    }

    public boolean isMultiverseEnabled() {
        return cfg().getBoolean("multiverse.enabled", true);
    }

    public int getMultiverseCommandDelayTicks() {
        return cfg().getInt("multiverse.command-delay", 120);
    }

    public String getPrefix() {
        return cfg().getString("messages.prefix", "");
    }

    public String msg(String key) {
        String base = cfg().getString("messages." + key, "");
        return base == null ? "" : base;
    }

    public boolean isSoundsEnabled() {
        return cfg().getBoolean("sounds.enabled", true);
    }

    public String getOneMinuteSoundName() {
        return cfg().getString("sounds.one-minute-warning.sound", "BLOCK_NOTE_BLOCK_PLING");
    }

    public float getOneMinuteSoundVolume() {
        return (float) cfg().getDouble("sounds.one-minute-warning.volume", 1.0);
    }

    public float getOneMinuteSoundPitch() {
        return (float) cfg().getDouble("sounds.one-minute-warning.pitch", 0.5);
    }

    public String getWarningSoundName() {
        return cfg().getString("sounds.warning.sound", "BLOCK_NOTE_BLOCK_HAT");
    }

    public float getWarningSoundVolume() {
        return (float) cfg().getDouble("sounds.warning.volume", 0.8);
    }

    public float getWarningSoundPitch() {
        return (float) cfg().getDouble("sounds.warning.pitch", 1.0);
    }

    public boolean isTitlesEnabled() {
        return cfg().getBoolean("titles.enabled", true);
    }

    public int getTitleOneMinuteDuration() {
        return cfg().getInt("titles.one-minute-duration", 100);
    }

    public int getTitleWarningDuration() {
        return cfg().getInt("titles.warning-duration", 60);
    }

    public boolean isDebug() {
        return cfg().getBoolean("debug", false);
    }
}