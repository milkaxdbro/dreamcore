package ru.etc1337.client.modules.impl.environment;

import lombok.Getter;
import lombok.Setter;
import meteordevelopment.orbit.EventHandler;
import org.lwjgl.glfw.GLFW;
import ru.etc1337.api.events.impl.render.EventRender2D;
import ru.etc1337.api.render.font.Fonts;
import ru.etc1337.api.render.rect.ShapeProperties;
import ru.etc1337.api.ui.clickgui.InterfaceScreen;
import ru.etc1337.client.modules.Module;
import ru.etc1337.client.modules.api.ModuleCategory;
import ru.etc1337.client.modules.api.ModuleInfo;
import ru.etc1337.client.modules.impl.environment.interfaces.WatermarkUI;

import java.awt.*;

@Setter @Getter
@ModuleInfo(name = "Interface", category = ModuleCategory.ENVIRONMENT)
public class Interface extends Module {
    WatermarkUI watermarkUI = new WatermarkUI();

    @EventHandler
    public void onRender2D(EventRender2D eventRender2D) {
        watermarkUI.render(eventRender2D);
    }
}
