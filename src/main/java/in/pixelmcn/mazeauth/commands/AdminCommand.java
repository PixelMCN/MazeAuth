package in.pixelmcn.mazeauth.commands;

import in.pixelmcn.mazeauth.MazeAuth;
import in.pixelmcn.mazeauth.managers.AuthManager;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class AdminCommand implements CommandExecutor, TabCompleter {

    private final MazeAuth plugin;
    private final AuthManager authManager;

    public AdminCommand(MazeAuth plugin, AuthManager authManager) {
        this.plugin = plugin;
        this.authManager = authManager;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (!sender.hasPermission("mazeauth.admin")) {
            sender.sendMessage(plugin.getMessage("error.no-permission"));
            return true;
        }

        if (args.length == 0 || args[0].equalsIgnoreCase("help")) {
            // Keep help hardcoded or move to a large list in config.
            // For simplicity, keeping structure but you can config this too.
            sender.sendMessage(Component.text("--- MazeAuth Admin Help ---"));
            return true;
        }

        String sub = args[0].toLowerCase();

        switch (sub) {
            case "reload":
                plugin.reloadConfig();
                sender.sendMessage(plugin.getMessage("success.config-reloaded"));
                break;

            case "lastlogin":
                if (args.length < 2) {
                    sender.sendMessage(plugin.getMessage("usage.admin-lastlogin"));
                    return true;
                }
                long last = authManager.getLastLogin(args[1]);
                if (last == 0) {
                    sender.sendMessage(plugin.getMessage("error.never-logged-in"));
                } else {
                    sender.sendMessage(plugin.getMessage("success.admin-last-login")
                            .replaceText(b -> b.matchLiteral("<player>").replacement(args[1]))
                            .replaceText(b -> b.matchLiteral("<date>").replacement(new Date(last).toString())));
                }
                break;

            case "unregister":
                if (args.length < 2) {
                    sender.sendMessage(plugin.getMessage("usage.admin-unregister"));
                    return true;
                }
                authManager.adminUnregister(args[1]);
                sender.sendMessage(plugin.getMessage("success.admin-unregistered", "player", args[1]));
                break;

            case "cp":
            case "changepassword":
                if (args.length < 3) {
                    sender.sendMessage(plugin.getMessage("usage.admin-cp"));
                    return true;
                }
                authManager.adminChangePassword(args[1], args[2]);
                sender.sendMessage(plugin.getMessage("success.admin-pw-changed", "player", args[1]));
                break;

            case "register":
                if (args.length < 3) {
                    sender.sendMessage(plugin.getMessage("usage.admin-register"));
                    return true;
                }
                authManager.adminRegister(args[1], args[2]);
                sender.sendMessage(plugin.getMessage("success.admin-registered", "player", args[1]));
                break;

            default:
                sender.sendMessage(plugin.getMessage("error.not-player")); // Reusing Generic Error
                break;
        }
        return true;
    }

    @Override
    public @Nullable List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        List<String> completions = new ArrayList<>();
        if (args.length == 1) {
            completions.add("reload");
            completions.add("lastlogin");
            completions.add("unregister");
            completions.add("changepassword");
            completions.add("register");
        } else if (args.length == 2) {
            for (Player p : Bukkit.getOnlinePlayers()) completions.add(p.getName());
        }
        return completions;
    }
}