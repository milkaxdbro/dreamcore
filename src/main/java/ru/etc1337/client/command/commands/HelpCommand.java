package ru.etc1337.client.command.commands;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.command.CommandSource;
import net.minecraft.text.MutableText;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import ru.etc1337.Client;
import ru.etc1337.api.translation.Translations;
import ru.etc1337.api.util.game.ChatUtility;
import ru.etc1337.client.command.Command;
import ru.etc1337.client.command.api.CommandInfo;

import java.awt.*;
import java.util.List;


@CommandInfo(name = "Help", aliases = {"help", "commands", "helpme"})
public class HelpCommand extends Command {

    @Override
    public void build(LiteralArgumentBuilder<CommandSource> builder) {
        builder.executes(context -> {
        if (mc.player != null) {
            ChatUtility.send(tr("available_list"));
        }

            for (Command command : Client.getInstance().getCommandManager().getCommands()) {
                displayCommandInfo(command.getName(), Translations.tr(command.getDescription()), command.getAliases());
            }

            return SINGLE_SUCCESS;
        });
    }

    private void displayCommandInfo(String name, String description, List<String> aliases) {
        if (mc.player == null) return;

        Style nameStyle = Style.EMPTY.withColor(Color.WHITE.getRGB());
        Style descriptionStyle = Style.EMPTY.withColor(Color.GRAY.getRGB());
        // Style aliasesStyle = Style.EMPTY.withColor(Color.DARK_GRAY.getRGB());

        MutableText nameText = Text.literal(name).setStyle(nameStyle);
        MutableText descriptionText = Text.literal(" - " + description).setStyle(descriptionStyle);
      //  MutableText aliasesText = Text.literal(" (" + String.join(", ", aliases) + ")").setStyle(aliasesStyle);

        MutableText fullText = nameText.append(descriptionText); //.append(aliasesText);

        display(fullText);
    }
}
