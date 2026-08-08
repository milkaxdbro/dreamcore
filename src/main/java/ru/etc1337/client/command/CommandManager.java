package ru.etc1337.client.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import lombok.Getter;
import lombok.NonNull;
import meteordevelopment.orbit.EventHandler;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientCommandSource;
import net.minecraft.command.CommandSource;
import ru.etc1337.Client;
import ru.etc1337.api.events.impl.game.EventMessage;
import ru.etc1337.api.translation.Translations;
import ru.etc1337.api.util.game.ChatUtility;
import ru.etc1337.client.command.commands.*;
import ru.etc1337.client.modules.Module;
import ru.etc1337.client.modules.impl.player.NoCommands;

import java.util.ArrayList;
import java.util.List;

@Getter
public class CommandManager {

    public static final CommandDispatcher<CommandSource> DISPATCHER = new CommandDispatcher<>();
    public static final String PREFIX = ".";

    private final List<Command> commands = new ArrayList<>();

    public CommandManager() {
        Client.getInstance().getBus().subscribe(this);
    }

    public CommandManager init() {
        register(
                new TestCommand(),
                new HelpCommand(),
                new LanguageCommand()
        );
        return this;
    }

    private void register(@NonNull Command... commands) {
        for (Command command : commands) {
            command.registerTo(DISPATCHER);
            Client.getInstance().getBus().subscribe(command);
            this.commands.add(command);
        }
    }

    public <T extends Command> T get(String name) {
        // noinspection unchecked
        return (T) commands.stream()
                .filter(command -> command.getName().equalsIgnoreCase(name))
                .findFirst()
                .orElse(null);

    }

    public <T extends Command> T get(Class<T> clazz) {
        // noinspection unchecked
        return (T) commands.stream()
                .filter(command -> command.getClass().equals(clazz))
                .findFirst()
                .orElse(null);
    }

    @EventHandler
    public void onMessage(EventMessage event) {
        if (Client.getInstance().getModuleManager().get(NoCommands.class).isEnabled()) return;
        String message = event.getMessage();
        if (message.startsWith(CommandManager.PREFIX)) {
            try {
                CommandManager.DISPATCHER.execute(message.substring(CommandManager.PREFIX.length()), new ClientCommandSource(null, MinecraftClient.getInstance()));
            } catch (CommandSyntaxException e) {
                ChatUtility.send(Translations.tr("commands.global.error"));
            }

            event.setCancelled(true);
        }
    }
}