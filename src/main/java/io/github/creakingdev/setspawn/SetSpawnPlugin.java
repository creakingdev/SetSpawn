package io.github.creakingdev.setspawn;

import io.papermc.paper.plugin.lifecycle.event.types.LifecycleEvents;
import org.bukkit.plugin.java.JavaPlugin;

public final class SetSpawnPlugin extends JavaPlugin {

    private SpawnStore store;
    private volatile Settings settings;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        store = new SpawnStore(getDataPath().resolve("spawn.yml"), getSLF4JLogger());
        reload();

        getServer().getPluginManager().registerEvents(new SpawnListener(this), this);

        SpawnCommands commands = new SpawnCommands(this);
        getLifecycleManager().registerEventHandler(LifecycleEvents.COMMANDS,
                event -> commands.register(event.registrar()));
    }

    void reload() {
        reloadConfig();
        settings = Settings.load(getConfig(), getSLF4JLogger());
        store.load();
    }

    Settings settings() {
        return settings;
    }

    SpawnStore store() {
        return store;
    }
}
