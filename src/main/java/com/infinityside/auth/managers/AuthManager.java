package com.infinityside.auth.managers;

import com.infinityside.auth.InfinityAuth;
import com.infinityside.auth.database.DatabaseManager;
import org.bukkit.entity.Player;

import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class AuthManager {
    private final InfinityAuth plugin;
    private final DatabaseManager db;
    private final Set<UUID> authenticated = ConcurrentHashMap.newKeySet();
    private final Map<UUID, Integer> failedAttempts = new ConcurrentHashMap<>();
    private final Map<UUID, Long> lockouts = new ConcurrentHashMap<>();

    public AuthManager(InfinityAuth plugin, DatabaseManager db) {
        this.plugin = plugin;
        this.db = db;
    }

    public boolean isAuthenticated(UUID uuid) {
        return authenticated.contains(uuid);
    }

    public void setAuthenticated(Player player, boolean status) {
        if (status) {
            authenticated.add(player.getUniqueId());
            failedAttempts.remove(player.getUniqueId());
            sendClientSignal(player, "UNLOCK");
        } else {
            authenticated.remove(player.getUniqueId());
            sendClientSignal(player, db.isRegistered(player.getUniqueId()) ? "LOCK_LOGIN" : "LOCK_REGISTER");
        }
    }

    public void removePlayer(UUID uuid) {
        authenticated.remove(uuid);
    }

    public boolean isLockedOut(UUID uuid) {
        Long until = lockouts.get(uuid);
        if (until == null) return false;
        if (System.currentTimeMillis() > until) {
            lockouts.remove(uuid);
            failedAttempts.remove(uuid);
            return false;
        }
        return true;
    }

    public int recordFailedAttempt(UUID uuid) {
        int max = plugin.getConfig().getInt("settings.max-login-attempts", 5);
        int current = failedAttempts.getOrDefault(uuid, 0) + 1;
        failedAttempts.put(uuid, current);
        if (current >= max) {
            long lockoutMs = plugin.getConfig().getInt("settings.lockout-minutes", 10) * 60_000L;
            lockouts.put(uuid, System.currentTimeMillis() + lockoutMs);
        }
        return Math.max(0, max - current);
    }

    public void sendClientSignal(Player player, String signal) {
        player.sendPluginMessage(plugin, "infinityside:auth", signal.getBytes(StandardCharsets.UTF_8));
    }
}
