package ru.etc1337.client.modules.impl.environment;

import lombok.Getter;
import lombok.Setter;
import org.lwjgl.glfw.GLFW;
import ru.etc1337.api.ui.clickgui.InterfaceScreen;
import ru.etc1337.client.modules.Module;
import ru.etc1337.client.modules.api.ModuleCategory;
import ru.etc1337.client.modules.api.ModuleInfo;
import ru.etc1337.client.modules.impl.environment.interfaces.WatermarkUI;
import ru.etc1337.client.modules.impl.environment.interfaces.api.UIElement;

import java.awt.*;
import java.util.ArrayList;

@Setter @Getter
@ModuleInfo(name = "Click UI", category = ModuleCategory.ENVIRONMENT, key = GLFW.GLFW_KEY_RIGHT_SHIFT)
public class ClickUI extends Module {



    @Override
    public void onEnable() {
        mc.setScreen(new InterfaceScreen());
        super.onEnable();
    }
}
