package com.infinityside.auth.commands;

import com.infinityside.auth.InfinityAuth;
import com.infinityside.auth.logging.DiscordWebhookLogger;
import com.infinityside.auth.security.PasswordManager;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class LoginCommand implements CommandExecutor {
    private final InfinityAuth plugin;

    public LoginCommand(InfinityAuth plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player p)) return true;
        if (plugin.getAuthManager().isAuthenticated(p.getUniqueId())) {
            p.sendMessage(color(plugin.getConfig().getString("messages.already-logged-in")));
            return true;
        }
        if (plugin.getAuthManager().isLockedOut(p.getUniqueId())) {
            p.sendMessage(color(plugin.getConfig().getString("messages.locked-out")));
            return true;
        }
        if (!plugin.getDatabaseManager().isRegistered(p.getUniqueId())) {
            p.sendMessage(color(plugin.getConfig().getString("messages.not-registered")));
            return true;
        }
        if (args.length < 1) {
            p.sendMessage("§cالاستخدام: /login <كلمة المرور>");
            return true;
        }

        String hash = plugin.getDatabaseManager().getPasswordHash(p.getUniqueId());
        if (hash != null && PasswordManager.verifyPassword(hash, args[0])) {
            String ip = p.getAddress() != null ? p.getAddress().getAddress().getHostAddress() : "unknown";
            plugin.getDatabaseManager().updateLastLogin(p.getUniqueId(), ip);
            plugin.getAuthManager().setAuthenticated(p, true);
            p.sendMessage(color(plugin.getConfig().getString("messages.welcome")));

            if (plugin.getConfig().getBoolean("discord.log-login-success")) {
                DiscordWebhookLogger.sendLog(
                    plugin.getConfig().getString("discord.webhook-url"),
                    "تسجيل دخول ناجح",
                    "اللاعب: **" + p.getName() + "**",
                    0x2ECC71
                );
            }
        } else {
            int left = plugin.getAuthManager().recordFailedAttempt(p.getUniqueId());
            String msg = plugin.getConfig().getString("messages.wrong-password", "&cكلمة مرور خاطئة!")
                .replace("{left}", String.valueOf(left));
            p.sendMessage(color(msg));

            if (plugin.getConfig().getBoolean("discord.log-login-fail")) {
                DiscordWebhookLogger.sendLog(
                    plugin.getConfig().getString("discord.webhook-url"),
                    "محاولة دخول فاشلة",
                    "اللاعب: **" + p.getName() + "** | المحاولات المتبقية: " + left,
                    0xE74C3C
                );
            }
        }
        return true;
    }

    private String color(String s) {
        return ChatColor.translateAlternateColorCodes('&', s == null ? "" : s);
    }
}
