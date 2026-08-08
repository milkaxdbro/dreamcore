package ru.etc1337.client.modules.impl.visuals;

import meteordevelopment.orbit.EventHandler;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.option.Perspective;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import org.joml.Vector4d;
import ru.etc1337.api.TempColor;
import ru.etc1337.api.events.impl.game.EventFog;
import ru.etc1337.api.events.impl.game.EventUpdate;
import ru.etc1337.api.events.impl.render.EventRender2D;
import ru.etc1337.api.render.font.FontRenderer;
import ru.etc1337.api.render.font.Fonts;
import ru.etc1337.api.render.rect.ShapeProperties;
import ru.etc1337.api.settings.impl.MultiModeSetting;
import ru.etc1337.api.settings.impl.SliderSetting;
import ru.etc1337.api.util.render.ProjectionUtility;
import ru.etc1337.client.modules.Module;
import ru.etc1337.client.modules.api.ModuleCategory;
import ru.etc1337.client.modules.api.ModuleInfo;

import java.util.ArrayList;
import java.util.List;

@ModuleInfo(name = "World Visuals", category = ModuleCategory.VISUALS)
public class WorldVisuals extends Module {
    public final MultiModeSetting modes = new MultiModeSetting("worldvisuals.modes", this, "worldvisuals.modes.brightness",
            "worldvisuals.modes.time", "worldvisuals.modes.fog");

    public final SliderSetting bright = new SliderSetting("worldvisuals.modes.brightness",
            this,100.0F, 1, 100.0F,1).setVisible(() -> modes.get(0).isEnabled());
    public final SliderSetting time = new SliderSetting("worldvisuals.modes.time",
            this,12000, 0, 24000,1).setVisible(() -> modes.get(1).isEnabled());
    public final SliderSetting fogDst = new SliderSetting("worldvisuals.modes.fog",
            this, 128,3,256,1).setVisible(() -> modes.get(2).isEnabled());

    @EventHandler
    public void onFog(EventFog e) {
        if (modes.get(2).isEnabled()) {
            e.setDistance(fogDst.getValue());
            e.setColor(TempColor.getClientColor().getRGB());
            e.setCancelled(true);
        }
    }
}
