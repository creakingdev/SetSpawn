package io.github.creakingdev.setspawn;

import io.papermc.paper.event.player.AsyncPlayerSpawnLocationEvent;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerRespawnEvent;

final class SpawnListener implements Listener {

    private final SetSpawnPlugin plugin;

    SpawnListener(SetSpawnPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onJoin(AsyncPlayerSpawnLocationEvent event) {
        Settings settings = plugin.settings();
        boolean sendToSpawn = settings.teleportOnEveryJoin()
                || (settings.teleportOnFirstJoin() && event.isNewPlayer());

        if (sendToSpawn) {
            plugin.store().location().ifPresent(event::setSpawnLocation);
        }
    }

    @EventHandler
    public void onRespawn(PlayerRespawnEvent event) {
        boolean hasPersonalSpawn = event.isBedSpawn() || event.isAnchorSpawn();

        if (plugin.settings().teleportOnRespawn() && !hasPersonalSpawn) {
            plugin.store().location().ifPresent(event::setRespawnLocation);
        }
    }
}
