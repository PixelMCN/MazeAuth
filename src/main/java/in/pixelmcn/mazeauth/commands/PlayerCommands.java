package in.pixelmcn.mazeauth.commands;

import in.pixelmcn.mazeauth.MazeAuth;
import in.pixelmcn.mazeauth.managers.AuthManager;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

public class PlayerCommands implements CommandExecutor {

    private final MazeAuth plugin;
    private final AuthManager authManager;

    public PlayerCommands(MazeAuth plugin, AuthManager authManager) {
        this.plugin = plugin;
        this.authManager = authManager;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage(plugin.getMessage("error.not-player"));
            return true;
        }

        if (command.getName().equalsIgnoreCase("register")) {
            if (authManager.isRegistered(player.getUniqueId())) {
                player.sendMessage(plugin.getMessage("error.already-registered"));
                return true;
            }
            if (args.length != 2) {
                player.sendMessage(plugin.getMessage("usage.register"));
                return true;
            }
            if (!args[0].equals(args[1])) {
                player.sendMessage(plugin.getMessage("error.password-mismatch"));
                return true;
            }
            authManager.register(player, args[0]);
            plugin.getLogger().info(player.getName() + " registered.");
            return true;
        }

        if (command.getName().equalsIgnoreCase("login")) {
            if (authManager.isLoggedIn(player.getUniqueId())) {
                player.sendMessage(plugin.getMessage("error.already-logged-in"));
                return true;
            }
            if (!authManager.isRegistered(player.getUniqueId())) {
                player.sendMessage(plugin.getMessage("error.not-registered"));
                return true;
            }
            if (args.length != 1) {
                player.sendMessage(plugin.getMessage("usage.login"));
                return true;
            }

            if (authManager.login(player, args[0])) {
                player.sendMessage(plugin.getMessage("success.login"));
                plugin.getLogger().info(player.getName() + " logged in.");
            } else {
                player.sendMessage(plugin.getMessage("error.incorrect-password"));
            }
            return true;
        }

        if (command.getName().equalsIgnoreCase("logout")) {
            if (!authManager.isLoggedIn(player.getUniqueId())) {
                player.sendMessage(plugin.getMessage("error.not-authenticated"));
                return true;
            }
            authManager.logout(player);
            player.sendMessage(plugin.getMessage("success.logout"));
            plugin.getLogger().info(player.getName() + " logged out.");
            return true;
        }

        if (command.getName().equalsIgnoreCase("changepassword")) {
            if (!authManager.isLoggedIn(player.getUniqueId())) {
                player.sendMessage(plugin.getMessage("error.not-authenticated"));
                return true;
            }
            if (args.length != 2) {
                player.sendMessage(plugin.getMessage("usage.changepassword"));
                return true;
            }
            if (authManager.login(player, args[0])) {
                authManager.changePassword(player, args[1]);
                plugin.getLogger().info(player.getName() + " changed password.");
            } else {
                player.sendMessage(plugin.getMessage("error.incorrect-password"));
            }
            return true;
        }

        if (command.getName().equalsIgnoreCase("unregister")) {
            if (!authManager.isRegistered(player.getUniqueId())) {
                player.sendMessage(plugin.getMessage("error.not-registered"));
                return true;
            }
            if (!authManager.isLoggedIn(player.getUniqueId())) {
                player.sendMessage(plugin.getMessage("error.not-authenticated"));
                return true;
            }
            if (args.length != 1) {
                player.sendMessage(plugin.getMessage("usage.unregister"));
                return true;
            }

            if (authManager.login(player, args[0])) {
                authManager.unregister(player);
                plugin.getLogger().info(player.getName() + " unregistered.");
            } else {
                player.sendMessage(plugin.getMessage("error.incorrect-password"));
            }
            return true;
        }
        return true;
    }
}