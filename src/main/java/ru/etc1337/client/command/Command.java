package ru.etc1337.client.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import lombok.Getter;
import lombok.Setter;
import net.minecraft.command.CommandSource;
import net.minecraft.text.Text;
import org.jetbrains.annotations.NotNull;
import ru.etc1337.api.interfaces.QuickImports;
import ru.etc1337.api.translation.Translations;
import ru.etc1337.api.util.game.ChatUtility;
import ru.etc1337.client.command.api.CommandInfo;

import java.util.List;

@Getter @Setter
public abstract class Command implements QuickImports {

    protected static final int SINGLE_SUCCESS = com.mojang.brigadier.Command.SINGLE_SUCCESS;

    private final String name, description;
    private final List<String> aliases;
    private final CommandInfo info;

    public Command() {
        this.info = this.getClass().getAnnotation(CommandInfo.class);
        this.name = info.name();
        this.description = "commands.%s.description".formatted(name.toLowerCase().replace(" ", "_"));
        this.aliases = List.of(info.aliases());
    }

    protected static <T> @NotNull RequiredArgumentBuilder<CommandSource, T> arg(final String name, final ArgumentType<T> type) {
        return RequiredArgumentBuilder.argument(name, type);
    }

    protected static @NotNull LiteralArgumentBuilder<CommandSource> literal(final String name) {
        return LiteralArgumentBuilder.literal(name);
    }

    public void registerTo(CommandDispatcher<CommandSource> dispatcher) {
        register(dispatcher, name);
        aliases.forEach(alias -> register(dispatcher, alias));
    }

    public void register(CommandDispatcher<CommandSource> dispatcher, String name) {
        LiteralArgumentBuilder<CommandSource> builder = LiteralArgumentBuilder.literal(name);
        build(builder);
        dispatcher.register(builder);
    }

    public String tr(String string) {
        return Translations.tr("commands.%s.%s".formatted(name.toLowerCase().replace(" ", "_"), string));
    }

    public void display(Text text) {
        if (mc.player == null) return;

        mc.player.sendMessage(text, false);
    }

    public abstract void build(LiteralArgumentBuilder<CommandSource> builder);
}