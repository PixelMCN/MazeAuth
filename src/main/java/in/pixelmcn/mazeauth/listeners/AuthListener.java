package in.pixelmcn.mazeauth.listeners;

import in.pixelmcn.mazeauth.MazeAuth;
import in.pixelmcn.mazeauth.managers.AuthManager;
import io.papermc.paper.event.player.AsyncChatEvent;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.*;

public class AuthListener implements Listener {

    private final AuthManager authManager;
    private final MazeAuth plugin;

    public AuthListener(AuthManager authManager, MazeAuth plugin) {
        this.authManager = authManager;
        this.plugin = plugin;
    }

    @EventHandler
    public void onPreLogin(AsyncPlayerPreLoginEvent event) {
        authManager.loadPlayerData(event.getUniqueId());
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        authManager.restoreInventory(event.getPlayer());
        authManager.unloadPlayerData(event.getPlayer().getUniqueId());
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        authManager.hideInventory(event.getPlayer());

        // 1. Bedrock Check
        if (authManager.isBedrockPlayer(event.getPlayer().getUniqueId())) {
            authManager.login(event.getPlayer());
            event.getPlayer().sendMessage(plugin.getMessage("join.bedrock-auto-login"));
            return;
        }

        // 2. Session Check (IP Match)
        if (authManager.trySessionLogin(event.getPlayer())) {
            // If true, they are now logged in and messages/sound handled in Manager
            return;
        }

        // 3. Regular Flow
        String mode = plugin.getConfig().getString("display-mode", "TITLE").toUpperCase();
        if (mode.contains("CHAT") || mode.contains("BOTH")) {
            boolean isRegistered = authManager.isRegistered(event.getPlayer().getUniqueId());
            if (isRegistered) {
                event.getPlayer().sendMessage(plugin.getMessage("join.login-needed"));
            } else {
                event.getPlayer().sendMessage(plugin.getMessage("join.register-needed"));
            }
        }
    }

    // --- Security Blockers ---

    @EventHandler
    public void onMove(PlayerMoveEvent event) {
        if (!authManager.isLoggedIn(event.getPlayer().getUniqueId())) {
            if (event.getFrom().getX() != event.getTo().getX() ||
                    event.getFrom().getZ() != event.getTo().getZ()) {
                event.setCancelled(true);
            }
        }
    }

    @EventHandler
    public void onChat(AsyncChatEvent event) {
        if (!authManager.isLoggedIn(event.getPlayer().getUniqueId())) {
            event.setCancelled(true);
            event.getPlayer().sendMessage(plugin.getMessage("error.not-authenticated"));
        }
    }

    @EventHandler
    public void onInteract(PlayerInteractEvent event) {
        if (!authManager.isLoggedIn(event.getPlayer().getUniqueId())) event.setCancelled(true);
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (event.getWhoClicked() instanceof org.bukkit.entity.Player player) {
            if (!authManager.isLoggedIn(player.getUniqueId())) event.setCancelled(true);
        }
    }

    @EventHandler
    public void onDamage(EntityDamageEvent event) {
        if (event.getEntity() instanceof org.bukkit.entity.Player player) {
            if (!authManager.isLoggedIn(player.getUniqueId())) event.setCancelled(true);
        }
    }
}