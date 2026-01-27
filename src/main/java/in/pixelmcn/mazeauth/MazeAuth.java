package in.pixelmcn.mazeauth;

import in.pixelmcn.mazeauth.commands.AdminCommand;
import in.pixelmcn.mazeauth.commands.PlayerCommands;
import in.pixelmcn.mazeauth.listeners.AuthListener;
import in.pixelmcn.mazeauth.managers.AuthManager;
import in.pixelmcn.mazeauth.utils.ConsoleFilter;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.title.Title;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.core.Logger;
import org.bstats.bukkit.Metrics;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.time.Duration;

public final class MazeAuth extends JavaPlugin {

    private AuthManager authManager;
    private final MiniMessage mm = MiniMessage.miniMessage();
    private static final int CONFIG_VERSION = 1;
    private static final int BSTATS_ID = 28635;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        checkConfigVersion();

        new Metrics(this, BSTATS_ID);
        setupConsoleFilter();

        this.authManager = new AuthManager(this);

        PlayerCommands playerCmds = new PlayerCommands(this, authManager);
        getCommand("register").setExecutor(playerCmds);
        getCommand("login").setExecutor(playerCmds);
        getCommand("logout").setExecutor(playerCmds);
        getCommand("changepassword").setExecutor(playerCmds);
        getCommand("unregister").setExecutor(playerCmds);

        AdminCommand adminCmd = new AdminCommand(this, authManager);
        getCommand("mazeauth").setExecutor(adminCmd);
        getCommand("mazeauth").setTabCompleter(adminCmd);

        getServer().getPluginManager().registerEvents(new AuthListener(authManager, this), this);

        startAuthTask();
        getLogger().info("MazeAuth has been enabled!");
    }

    private void setupConsoleFilter() {
        ((Logger) LogManager.getRootLogger()).addFilter(new ConsoleFilter());
    }

    private void checkConfigVersion() {
        if (getConfig().getInt("config-version") != CONFIG_VERSION) {
            getLogger().warning("Config outdated! Backup and delete config.yml.");
        }
    }

    // --- Message Helper ---
    public Component getMessage(String key) {
        String msg = getConfig().getString("messages." + key);
        if (msg == null) return Component.text("Missing config: messages." + key);
        return mm.deserialize(msg);
    }

    // --- Message Helper with Placeholders ---
    public Component getMessage(String key, String placeholder, String value) {
        String msg = getConfig().getString("messages." + key);
        if (msg == null) return Component.text("Missing config: messages." + key);
        return mm.deserialize(msg, Placeholder.parsed(placeholder, value));
    }

    private void startAuthTask() {
        Bukkit.getScheduler().runTaskTimer(this, () -> {
            String mode = getConfig().getString("display-mode", "TITLE").toUpperCase();
            if (mode.equals("CHAT")) return;

            for (Player player : Bukkit.getOnlinePlayers()) {
                if (authManager.isLoggedIn(player.getUniqueId())) continue;

                boolean isRegistered = authManager.isRegistered(player.getUniqueId());
                Component mainMsg;
                Component subMsg;

                if (isRegistered) {
                    mainMsg = getMessage("title.login-header");
                    subMsg = getMessage("title.login-footer");
                } else {
                    mainMsg = getMessage("title.register-header");
                    subMsg = getMessage("title.register-footer");
                }

                if (mode.contains("TITLE") || mode.contains("BOTH")) {
                    Title.Times times = Title.Times.times(Duration.ZERO, Duration.ofSeconds(2), Duration.ofSeconds(1));
                    player.showTitle(Title.title(mainMsg, subMsg, times));
                }

                if (mode.contains("ACTIONBAR")) {
                    player.sendActionBar(subMsg);
                }
            }
        }, 20L, 20L);
    }

    @Override
    public void onDisable() {
        if (authManager != null) authManager.close();
    }

    public AuthManager getAuthManager() { return authManager; }
}