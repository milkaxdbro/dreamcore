package ru.etc1337.client.modules.api;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import ru.etc1337.api.ui.clickgui.api.MenuScreen;
import ru.etc1337.api.ui.clickgui.impl.module.ModuleScreen;

@Getter
@RequiredArgsConstructor
public enum ModuleCategory {
    COMBAT("Combat", "u", new ModuleScreen()),
    MOVEMENT("Movement", "q", new ModuleScreen()),
    PLAYER("Player", "e", new ModuleScreen()),
    VISUALS("Visuals", "r", new ModuleScreen()),

    ENVIRONMENT("Environment", "s", new ModuleScreen());

    final String displayName;
    final String icon;
    final MenuScreen screen;
}
