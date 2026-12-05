package io.github.creakingdev.setspawn;

import org.bukkit.Bukkit;
import org.bukkit.Location;

import java.util.Optional;

/**
 * A spawn point, kept by world name so it still resolves when its world loads after the plugin.
 */
record Spawn(String world, double x, double y, double z, float yaw, float pitch) {

    static Spawn of(Location location) {
        return new Spawn(location.getWorld().getName(),
                location.getX(), location.getY(), location.getZ(),
                location.getYaw(), location.getPitch());
    }

    Optional<Location> toLocation() {
        return Optional.ofNullable(Bukkit.getWorld(world))
                .map(loaded -> new Location(loaded, x, y, z, yaw, pitch));
    }
}
