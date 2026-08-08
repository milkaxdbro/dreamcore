package ru.etc1337.client.command.commands;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.command.CommandSource;
import net.minecraft.text.Text;
import ru.etc1337.client.command.Command;
import ru.etc1337.client.command.api.CommandInfo;

@CommandInfo(name = "Test", aliases = {"test"})
public class TestCommand extends Command {

    @Override
    public void build(LiteralArgumentBuilder<CommandSource> builder) {
        builder.executes(context -> {
            display(Text.of("Test!"));
            return SINGLE_SUCCESS;
        });
    }
}
