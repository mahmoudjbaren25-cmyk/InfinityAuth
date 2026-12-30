package com.infinityside.auth;

import com.infinityside.auth.commands.LoginCommand;
import com.infinityside.auth.commands.RegisterCommand;
import com.infinityside.auth.database.DatabaseManager;
import com.infinityside.auth.listeners.AuthProtectionListener;
import com.infinityside.auth.managers.AuthManager;
import org.bukkit.plugin.java.JavaPlugin;

public class InfinityAuth extends JavaPlugin {
    private DatabaseManager databaseManager;
    private AuthManager authManager;

    @Override
    public void onEnable() {
        saveDefaultConfig();

        this.databaseManager = new DatabaseManager(this);
        this.databaseManager.initialize();

        this.authManager = new AuthManager(this, databaseManager);

        getServer().getPluginManager().registerEvents(new AuthProtectionListener(this), this);

        getCommand("login").setExecutor(new LoginCommand(this));
        getCommand("register").setExecutor(new RegisterCommand(this));

        getServer().getMessenger().registerOutgoingPluginChannel(this, "infinityside:auth");

        getLogger().info("INFINITY SIDE Auth System has been enabled!");
    }

    @Override
    public void onDisable() {
        if (databaseManager != null) {
            databaseManager.close();
        }
        getLogger().info("INFINITY SIDE Auth System has been disabled.");
    }

    public DatabaseManager getDatabaseManager() {
        return databaseManager;
    }

    public AuthManager getAuthManager() {
        return authManager;
    }
}
