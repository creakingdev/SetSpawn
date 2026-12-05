package io.github.creakingdev.setspawn;

import org.bukkit.Location;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Optional;

/**
 * Keeps the spawn point in memory and persists it to {@code spawn.yml}.
 */
final class SpawnStore {

    private static final String ROOT = "spawn";

    private final Path file;
    private final Logger logger;
    private volatile @Nullable Spawn spawn;

    SpawnStore(Path file, Logger logger) {
        this.file = file;
        this.logger = logger;
    }

    Optional<Location> location() {
        return Optional.ofNullable(spawn).flatMap(Spawn::toLocation);
    }

    void set(Location location) {
        Spawn spawn = Spawn.of(location);
        this.spawn = spawn;

        YamlConfiguration yaml = new YamlConfiguration();
        ConfigurationSection section = yaml.createSection(ROOT);
        section.set("world", spawn.world());
        section.set("x", spawn.x());
        section.set("y", spawn.y());
        section.set("z", spawn.z());
        section.set("yaw", spawn.yaw());
        section.set("pitch", spawn.pitch());

        try {
            yaml.save(file.toFile());
        } catch (IOException exception) {
            logger.error("Could not save {}", file, exception);
        }
    }

    void load() {
        ConfigurationSection section = YamlConfiguration.loadConfiguration(file.toFile())
                .getConfigurationSection(ROOT);
        spawn = section == null ? null : read(section);
    }

    private static @Nullable Spawn read(ConfigurationSection section) {
        String world = section.getString("world");
        if (world == null) {
            return null;
        }
        return new Spawn(world,
                section.getDouble("x"), section.getDouble("y"), section.getDouble("z"),
                (float) section.getDouble("yaw"), (float) section.getDouble("pitch"));
    }
}
