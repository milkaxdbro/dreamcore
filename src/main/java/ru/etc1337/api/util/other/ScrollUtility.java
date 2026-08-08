package ru.etc1337.api.util.other;

import lombok.Getter;
import lombok.Setter;
import net.minecraft.util.math.MathHelper;
import ru.etc1337.api.interfaces.QuickImports;
import ru.etc1337.api.ui.clickgui.InterfaceScreen;

@Getter @Setter
public class ScrollUtility implements QuickImports {
    private float target;
    private float scroll;
    private float max;

    public void handle() {
        InterfaceScreen screen = (InterfaceScreen) mc.currentScreen;
        if (screen == null) return;

        float wheel = screen.dWheel * 6;

        scroll += wheel;
        scroll = MathHelper.clamp(scroll, max, 0);
        
        screen.dWheel = 0;
    }
}
