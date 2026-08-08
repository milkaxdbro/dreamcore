package ru.etc1337.client.command.commands;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import net.minecraft.command.CommandSource;
import net.minecraft.text.Text;
import ru.etc1337.api.translation.TranslationManager;
import ru.etc1337.api.translation.Translations;
import ru.etc1337.api.util.game.ChatUtility;
import ru.etc1337.client.command.Command;
import ru.etc1337.client.command.api.CommandInfo;

import java.util.List;

@CommandInfo(name = "Language", aliases = {"lang", "language"})
public class LanguageCommand extends Command {

    @Override
    public void build(LiteralArgumentBuilder<CommandSource> builder) {
        builder.then(RequiredArgumentBuilder.<CommandSource, String>argument("language", StringArgumentType.word())
                .suggests((context, suggestionsBuilder) -> {
                    List<String> availableLangs = TranslationManager.getInstance().getAvailableLanguages();
                    for (String lang : availableLangs) {
                        if (lang.toLowerCase().startsWith(suggestionsBuilder.getRemaining().toLowerCase())) {
                            suggestionsBuilder.suggest(lang);
                        }
                    }
                    return suggestionsBuilder.buildFuture();
                })
                .executes(context -> {
                    String language = StringArgumentType.getString(context, "language");
                    List<String> availableLangs = TranslationManager.getInstance().getAvailableLanguages();

                    if (availableLangs.contains(language)) {
                        ChatUtility.send(tr("set").formatted(language));
                        TranslationManager.getInstance().setLanguage(language);
                    } else {
                        ChatUtility.send(tr("error_not_found").formatted(language));
                        ChatUtility.send(tr("available_list").formatted(String.join(", ", availableLangs)));
                    }

                    return SINGLE_SUCCESS;
                })
        );
    }
}
