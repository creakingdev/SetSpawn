package io.github.creakingdev.setspawn;

import net.kyori.adventure.audience.Audience;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.bukkit.configuration.ConfigurationSection;

import java.util.EnumMap;
import java.util.Map;

/**
 * Renders the configured MiniMessage templates.
 */
final class Messages {

    private static final MiniMessage MINI_MESSAGE = MiniMessage.miniMessage();

    private final TagResolver prefix;
    private final Map<Message, String> templates;

    private Messages(TagResolver prefix, Map<Message, String> templates) {
        this.prefix = prefix;
        this.templates = templates;
    }

    static Messages load(ConfigurationSection config) {
        TagResolver prefix = Placeholder.component("prefix",
                MINI_MESSAGE.deserialize(config.getString("messages.prefix", "")));

        Map<Message, String> templates = new EnumMap<>(Message.class);
        for (Message message : Message.values()) {
            templates.put(message, config.getString(message.path(), ""));
        }
        return new Messages(prefix, templates);
    }

    void send(Audience audience, Message message, TagResolver... placeholders) {
        String template = templates.get(message);
        if (template.isEmpty()) {
            return;
        }
        TagResolver resolver = TagResolver.builder()
                .resolver(prefix)
                .resolvers(placeholders)
                .build();
        audience.sendMessage(MINI_MESSAGE.deserialize(template, resolver));
    }
}
