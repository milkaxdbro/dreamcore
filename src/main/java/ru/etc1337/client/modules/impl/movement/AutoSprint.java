package ru.etc1337.client.modules.impl.movement;

import lombok.Getter;
import lombok.Setter;
import org.lwjgl.glfw.GLFW;
import ru.etc1337.api.settings.impl.SliderSetting;
import ru.etc1337.client.modules.Module;
import ru.etc1337.client.modules.api.ModuleCategory;
import ru.etc1337.client.modules.api.ModuleInfo;

@Setter @Getter
@ModuleInfo(name = "Auto Sprint", category = ModuleCategory.MOVEMENT)
public class AutoSprint extends Module {
    private boolean canSprint = true;
    private boolean auraStop = true;
}
