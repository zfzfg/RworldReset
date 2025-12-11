package de.zfzfg.resourceworldreset.commands;

import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class RWorldResetTabCompleter implements TabCompleter {
    private static final List<String> SUBS = Arrays.asList("now", "schedule", "cancel", "info");

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (!sender.hasPermission("rworld.admin")) return new ArrayList<>();
        if (args.length == 1) {
            String p = args[0].toLowerCase();
            List<String> out = new ArrayList<>();
            for (String s : SUBS) if (s.startsWith(p)) out.add(s);
            return out;
        }
        return new ArrayList<>();
    }
}