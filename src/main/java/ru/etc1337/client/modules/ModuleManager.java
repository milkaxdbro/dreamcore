package ru.etc1337.client.modules;

import lombok.Getter;
import lombok.NonNull;
import ru.etc1337.client.modules.impl.combat.Aura;
import ru.etc1337.client.modules.impl.environment.*;
import ru.etc1337.client.modules.impl.movement.*;
import ru.etc1337.client.modules.impl.player.*;
import ru.etc1337.client.modules.impl.visuals.*;
import java.util.*;

@Getter
public class ModuleManager {

    private List<Module> modules = new ArrayList<>();

    private final Map<Class<? extends Module>, Module> moduleByClass = new HashMap<>();
    private final Map<String, Module> moduleByName = new HashMap<>();

    public ModuleManager init() {
        registerModules(
                // Combat
                new Aura(),

                // Movement
                new AutoSprint(), new NoWeb(),

                // Player
                new AutoRespawn(), new NoDelay(), new DeathCoords(), new SRPSpoofer(), new NoInteract(), new NoCommands(),

                // Visuals
                new AspectRatio(), new Highlight(), new EntityESP(), new WorldVisuals(),

                // Environment
                new ClickUI(), new Interface()
        );
        return this;
    }

    public void registerModules(@NonNull Module... modules) {
        this.modules.addAll(Arrays.asList(modules));
        for (Module module : modules) {
            moduleByClass.put(module.getClass(), module);
            moduleByName.put(module.getName().toLowerCase(), module);
        }

        this.modules = Collections.unmodifiableList(this.modules);
    }

    @SuppressWarnings("unchecked")
    public <T extends Module> T get(@NonNull final Class<T> clazz) {
        Objects.requireNonNull(clazz, "Module class cannot be null");
        return (T) moduleByClass.get(clazz);
    }

    @SuppressWarnings("unchecked")
    public <T extends Module> T get(@NonNull final String name) {
        Objects.requireNonNull(name, "Module name cannot be null");
        return (T) moduleByName.get(name.toLowerCase());
    }
}
