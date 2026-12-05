package io.github.creakingdev.setspawn;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.tree.LiteralCommandNode;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.command.brigadier.Commands;
import io.papermc.paper.command.brigadier.argument.ArgumentTypes;
import io.papermc.paper.command.brigadier.argument.resolvers.selector.PlayerSelectorArgumentResolver;
import net.kyori.adventure.sound.Sound;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.Location;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerTeleportEvent.TeleportCause;

import java.util.Optional;
import java.util.function.Predicate;

/**
 * Registers {@code /spawn} and {@code /setspawn}.
 */
final class SpawnCommands {

    private static final String PERMISSION_SPAWN = "setspawn.spawn";
    private static final String PERMISSION_SPAWN_OTHERS = "setspawn.spawn.others";
    private static final String PERMISSION_ADMIN = "setspawn.admin";

    private final SetSpawnPlugin plugin;

    SpawnCommands(SetSpawnPlugin plugin) {
        this.plugin = plugin;
    }

    void register(Commands commands) {
        commands.register(spawnCommand(), "Teleport to spawn.");
        commands.register(setSpawnCommand(), "Set the spawn to your location.");
    }

    private LiteralCommandNode<CommandSourceStack> spawnCommand() {
        return Commands.literal("spawn")
                .requires(permission(PERMISSION_SPAWN))
                .executes(this::spawnSelf)
                .then(Commands.argument("player", ArgumentTypes.player())
                        .requires(permission(PERMISSION_SPAWN_OTHERS))
                        .executes(this::spawnOther))
                .build();
    }

    private LiteralCommandNode<CommandSourceStack> setSpawnCommand() {
        return Commands.literal("setspawn")
                .requires(Commands.restricted(permission(PERMISSION_ADMIN)))
                .executes(this::setSpawn)
                .then(Commands.literal("reload")
                        .executes(this::reload))
                .build();
    }

    private int spawnSelf(CommandContext<CommandSourceStack> context) {
        CommandSourceStack source = context.getSource();
        if (!(source.getExecutor() instanceof Player player)) {
            messages().send(source.getSender(), Message.PLAYERS_ONLY);
            return 0;
        }
        return teleportToSpawn(player, source.getSender());
    }

    private int spawnOther(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        Player target = context.getArgument("player", PlayerSelectorArgumentResolver.class)
                .resolve(context.getSource())
                .getFirst();
        return teleportToSpawn(target, context.getSource().getSender());
    }

    private int setSpawn(CommandContext<CommandSourceStack> context) {
        CommandSourceStack source = context.getSource();
        if (!(source.getExecutor() instanceof Player player)) {
            messages().send(source.getSender(), Message.PLAYERS_ONLY);
            return 0;
        }

        Location location = player.getLocation();
        plugin.store().set(location);
        messages().send(source.getSender(), Message.SPAWN_SET,
                Placeholder.unparsed("world", location.getWorld().getName()),
                Placeholder.unparsed("x", Integer.toString(location.getBlockX())),
                Placeholder.unparsed("y", Integer.toString(location.getBlockY())),
                Placeholder.unparsed("z", Integer.toString(location.getBlockZ())));
        return Command.SINGLE_SUCCESS;
    }

    private int reload(CommandContext<CommandSourceStack> context) {
        plugin.reload();
        messages().send(context.getSource().getSender(), Message.RELOADED);
        return Command.SINGLE_SUCCESS;
    }

    private int teleportToSpawn(Player player, CommandSender sender) {
        Optional<Location> spawn = plugin.store().location();
        if (spawn.isEmpty()) {
            messages().send(sender, Message.NO_SPAWN);
            return 0;
        }

        Settings settings = plugin.settings();
        player.teleportAsync(spawn.get(), TeleportCause.COMMAND).thenAccept(teleported -> {
            if (!teleported) {
                return;
            }
            settings.messages().send(player, Message.TELEPORTED);
            if (!sender.equals(player)) {
                settings.messages().send(sender, Message.TELEPORTED_OTHER,
                        Placeholder.unparsed("player", player.getName()));
            }
            Sound sound = settings.teleportSound();
            if (sound != null) {
                player.playSound(sound);
            }
        });
        return Command.SINGLE_SUCCESS;
    }

    private Messages messages() {
        return plugin.settings().messages();
    }

    private static Predicate<CommandSourceStack> permission(String permission) {
        return source -> source.getSender().hasPermission(permission);
    }
}
