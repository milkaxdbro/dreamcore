package ru.etc1337.client.modules.impl.visuals;

import lombok.Getter;
import ru.etc1337.api.settings.impl.SliderSetting;
import ru.etc1337.client.modules.Module;
import ru.etc1337.client.modules.api.ModuleCategory;
import ru.etc1337.client.modules.api.ModuleInfo;

@ModuleInfo(name = "Aspect Ratio", category = ModuleCategory.VISUALS)
public class AspectRatio extends Module {
    @Getter
    private final SliderSetting sliderSetting = new SliderSetting("aspectratio.value", this, 1.4F, 0.5F, 2, 0.01F);
}
