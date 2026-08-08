package ru.etc1337;

import lombok.Getter;
import meteordevelopment.orbit.EventBus;
import meteordevelopment.orbit.EventHandler;
import meteordevelopment.orbit.IEventBus;
import net.fabricmc.api.ModInitializer;
import ru.etc1337.api.events.impl.input.EventInput;
import ru.etc1337.api.interfaces.QuickImports;
import ru.etc1337.api.logger.GameLogger;
import ru.etc1337.api.translation.TranslationManager;
import ru.etc1337.api.util.render.RenderListener;
import ru.etc1337.client.command.CommandManager;
import ru.etc1337.client.modules.ModuleManager;
import ru.etc1337.client.modules.impl.combat.aura.rotation.api.AuraHelper;

import java.lang.invoke.MethodHandles;

@Getter
public class Client implements ModInitializer, QuickImports {
    public static final String client = "dreamcore";

    @Getter
    public static Client instance;

    public final IEventBus bus = new EventBus();
    public ModuleManager moduleManager;
    public CommandManager commandManager;

    @Override
    public void onInitialize() {
        instance = this;

        TranslationManager.getInstance().setLanguage("ru");

        bus.registerLambdaFactory(Client.class.getPackage().getName(), (lookupInMethod, klass) -> (MethodHandles.Lookup) lookupInMethod.invoke(null, klass, MethodHandles.lookup()));
        bus.subscribe(instance);

        moduleManager = new ModuleManager().init();
        commandManager = new CommandManager().init();

        bus.subscribe(new RenderListener());
        bus.subscribe(new AuraHelper());
        bus.subscribe(new GameLogger());
    }

    @EventHandler
    public void onInput(EventInput eventInput) {
        getModuleManager().getModules().forEach(module -> {
            if (eventInput.isPressed(module.getKey())) module.toggle();
        });
        
/*        if (eventInput.isPressed(GLFW.GLFW_KEY_O) ) {
            String currentLang = Translations.getCurrentLanguage();
            if (currentLang.equals("en")) {
                Translations.setLanguage("ru");
            } else {
                Translations.setLanguage("en");
            }
        }*/
    }
}
