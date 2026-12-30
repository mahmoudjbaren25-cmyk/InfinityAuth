package com.infinityside.auth.commands;

import com.infinityside.auth.InfinityAuth;
import com.infinityside.auth.logging.DiscordWebhookLogger;
import com.infinityside.auth.security.PasswordManager;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class RegisterCommand implements CommandExecutor {
    private final InfinityAuth plugin;

    public RegisterCommand(InfinityAuth plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player p)) return true;
        if (plugin.getAuthManager().isAuthenticated(p.getUniqueId())) {
            p.sendMessage(color(plugin.getConfig().getString("messages.already-logged-in")));
            return true;
        }
        if (plugin.getDatabaseManager().isRegistered(p.getUniqueId())) {
            p.sendMessage(color(plugin.getConfig().getString("messages.already-registered")));
            return true;
        }
        if (args.length < 2) {
            p.sendMessage("§cالاستخدام: /register <كلمة المرور> <تأكيد كلمة المرور>");
            return true;
        }
        if (!args[0].equals(args[1])) {
            p.sendMessage(color(plugin.getConfig().getString("messages.password-mismatch")));
            return true;
        }

        String hash = PasswordManager.hashPassword(args[0]);
        String ip = p.getAddress() != null ? p.getAddress().getAddress().getHostAddress() : "unknown";
        plugin.getDatabaseManager().registerAccount(p.getUniqueId(), p.getName(), hash, ip);
        plugin.getAuthManager().setAuthenticated(p, true);
        p.sendMessage(color(plugin.getConfig().getString("messages.registered")));

        if (plugin.getConfig().getBoolean("discord.log-register")) {
            DiscordWebhookLogger.sendLog(
                plugin.getConfig().getString("discord.webhook-url"),
                "إنشاء حساب جديد",
                "اللاعب: **" + p.getName() + "**",
                0x3498DB
            );
        }
        return true;
    }

    private String color(String s) {
        return ChatColor.translateAlternateColorCodes('&', s == null ? "" : s);
    }
}
