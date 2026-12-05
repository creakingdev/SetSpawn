package io.github.creakingdev.setspawn;

import java.util.Locale;

/**
 * Every configurable message, keyed by its path under {@code messages} in {@code config.yml}.
 */
enum Message {
    SPAWN_SET,
    TELEPORTED,
    TELEPORTED_OTHER,
    NO_SPAWN,
    PLAYERS_ONLY,
    RELOADED;

    String path() {
        return "messages." + name().toLowerCase(Locale.ROOT).replace('_', '-');
    }
}
