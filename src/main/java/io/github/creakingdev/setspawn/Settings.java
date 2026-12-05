package io.github.creakingdev.setspawn;

import net.kyori.adventure.key.InvalidKeyException;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.sound.Sound;
import org.bukkit.configuration.ConfigurationSection;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;

/**
 * An immutable snapshot of {@code config.yml}.
 */
record Settings(
        boolean teleportOnFirstJoin,
        boolean teleportOnEveryJoin,
        boolean teleportOnRespawn,
        @Nullable Sound teleportSound,
        Messages messages
) {

    static Settings load(ConfigurationSection config, Logger logger) {
        return new Settings(
                config.getBoolean("teleport.first-join"),
                config.getBoolean("teleport.every-join"),
                config.getBoolean("teleport.respawn"),
                parseSound(config.getString("teleport.sound", ""), logger),
                Messages.load(config));
    }

    private static @Nullable Sound parseSound(String key, Logger logger) {
        if (key.isBlank()) {
            return null;
        }
        try {
            return Sound.sound(Key.key(key), Sound.Source.MASTER, 1f, 1f);
        } catch (InvalidKeyException exception) {
            logger.warn("Ignoring invalid teleport sound '{}' in config.yml", key);
            return null;
        }
    }
}
