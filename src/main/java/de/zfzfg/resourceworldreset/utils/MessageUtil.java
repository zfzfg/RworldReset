package de.zfzfg.resourceworldreset.utils;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Sound;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.time.Duration;

public class MessageUtil {
    public static String color(String s) {
        return ChatColor.translateAlternateColorCodes('&', s == null ? "" : s);
    }

    public static void sendPrefixed(CommandSender to, ConfigManager cfg, String key, String replaced) {
        String msg = cfg.getPrefix() + (replaced == null ? cfg.msg(key) : replaced);
        to.sendMessage(color(msg));
    }

    public static void broadcastPrefixed(ConfigManager cfg, String key, String replaced) {
        String msg = cfg.getPrefix() + (replaced == null ? cfg.msg(key) : replaced);
        Bukkit.broadcastMessage(color(msg));
    }

    public static void title(Player p, ConfigManager cfg, String titleKey, String subtitleKey, int duration) {
        if (!cfg.isTitlesEnabled()) return;
        String t = color(cfg.msg(titleKey));
        String st = color(cfg.msg(subtitleKey));
        p.sendTitle(t, st, 10, duration, 10);
    }

    public static void playSound(Player p, String name, float vol, float pitch) {
        try {
            Sound s = Sound.valueOf(name);
            p.playSound(p.getLocation(), s, vol, pitch);
        } catch (IllegalArgumentException ignored) {}
    }

    public static String formatDuration(Duration d) {
        long seconds = d.getSeconds();
        long days = seconds / 86400;
        seconds %= 86400;
        long hours = seconds / 3600;
        seconds %= 3600;
        long minutes = seconds / 60;
        seconds %= 60;
        StringBuilder sb = new StringBuilder();
        if (days > 0) sb.append(days).append("d ");
        if (hours > 0 || days > 0) sb.append(hours).append("h ");
        if (minutes > 0 || hours > 0 || days > 0) sb.append(minutes).append("m ");
        sb.append(seconds).append("s");
        return sb.toString().trim();
    }
}