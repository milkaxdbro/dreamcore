
package ru.etc1337.mixins;

import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.brigadier.ParseResults;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.suggestion.Suggestions;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.ChatInputSuggestor;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.network.ClientCommandSource;
import net.minecraft.command.CommandSource;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.LocalCapture;
import ru.etc1337.Client;
import ru.etc1337.client.command.CommandManager;
import ru.etc1337.client.modules.impl.player.NoCommands;

import java.util.concurrent.CompletableFuture;

@Mixin(ChatInputSuggestor.class)
public abstract class ChatInputSuggestorMixin {

    @Shadow
    @Final
    MinecraftClient client;

    @Shadow
    @Nullable
    private ParseResults<CommandSource> parse;

    @Shadow
    @Final
    TextFieldWidget textField;

    @Shadow
    @Nullable
    private ChatInputSuggestor.SuggestionWindow window;

    @Shadow
    boolean completingSuggestions;

    @Shadow
    protected abstract void showCommandSuggestions();

    @Shadow
    @Nullable
    private CompletableFuture<Suggestions> pendingSuggestions;

    @Inject(method = "refresh", at = @At(value = "INVOKE", target = "Lcom/mojang/brigadier/StringReader;canRead()Z"), cancellable = true)
    public void refreshClientCommands(CallbackInfo ci, @Local StringReader stringReader) {
        if (client.player == null) return;
        if (Client.getInstance().getModuleManager().get(NoCommands.class).isEnabled()) return;

        if (stringReader.canRead(CommandManager.PREFIX.length()) && stringReader.getString().startsWith(CommandManager.PREFIX, stringReader.getCursor())) {
            stringReader.setCursor(stringReader.getCursor() + 1);


            if (parse == null) {
                parse = CommandManager.DISPATCHER.parse(stringReader, new ClientCommandSource(null, client));
            }
            if (textField.getCursor() >= 1 && (window == null || ! completingSuggestions)) {
                pendingSuggestions = CommandManager.DISPATCHER.getCompletionSuggestions(parse, textField.getCursor());
                pendingSuggestions.thenRun(() -> {
                    if (pendingSuggestions.isDone()) showCommandSuggestions();
                });
            }
            ci.cancel();
        }
    }
}