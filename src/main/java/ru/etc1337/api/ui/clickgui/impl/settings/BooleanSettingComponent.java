package ru.etc1337.api.ui.clickgui.impl.settings;

import lombok.Getter;
import net.minecraft.client.gui.DrawContext;
import ru.etc1337.api.TempColor;
import ru.etc1337.api.interfaces.QuickImports;
import ru.etc1337.api.render.font.Fonts;
import ru.etc1337.api.render.rect.ShapeProperties;
import ru.etc1337.api.settings.Setting;
import ru.etc1337.api.settings.impl.BooleanSetting;
import ru.etc1337.api.ui.clickgui.ModuleComponent;
import ru.etc1337.api.ui.clickgui.api.SettingComponent;
import ru.etc1337.api.util.color.FixColor;

import java.awt.*;

@Getter
public class BooleanSettingComponent extends SettingComponent {
    
    private BooleanSetting booleanSetting;
    private boolean hoveringToggle;
    
    public BooleanSettingComponent(Setting setting, ModuleComponent moduleComponent) {
        super(setting, moduleComponent);
    }
    
    @Override
    public void init() {
        this.booleanSetting = (BooleanSetting) getSetting();
        this.width = 119.5f;
        this.height = 10;
        super.init();
    }
    
    @Override
    public void render(DrawContext context, float x, float y, int mouseX, int mouseY, float delta) {
        super.render(context, x, y, mouseX, mouseY, delta);


        float toggleX = x + 5;
        float toggleY = y - 3;
        float toggleWidth = 18/2f;
        float toggleHeight = 18/2f;
        
        hoveringToggle = mouseX >= toggleX && mouseX <= toggleX + toggleWidth && 
                        mouseY >= toggleY && mouseY <= toggleY + toggleHeight;
        

        float alpha = getClickGUI().getAlpha().getValue();
        

        Color toggleBg = booleanSetting.isEnabled() ? TempColor.getClientColor().alpha( alpha) : TempColor.getModuleBackground().alpha(alpha);
        Color toggleActive = booleanSetting.isEnabled() ? TempColor.getClientColor().alpha(alpha) : TempColor.getKeyBorder().alpha(alpha);

        blur.render(ShapeProperties.create(context.getMatrices(), x + 5, y - 3, 18/2f, 18/2f)
                .round(2)
                .thickness(2.5f)
                .outlineColor(toggleActive.getRGB())
                .color(toggleBg.getRGB())
                .build());

        String icon = booleanSetting.isEnabled() ? "9" : "0";
        float iconX = x + 5 + (18/2f) / 2f - Fonts.ICONS.get(8).getStringWidth(icon) / 2f;
        float iconY = y + 1.5f + (18/2f) / 2f - Fonts.ICONS.get(8).getStringHeight(icon) / 2f;
        Fonts.ICONS.get(8).drawString(context.getMatrices(), icon,
                iconX, iconY,
                booleanSetting.isEnabled() ? FixColor.BLACK.alpha(alpha).getRGB() : TempColor.getTextPrimary().alpha(alpha).getRGB());


        Fonts.DEFAULT.get(14).drawString(context.getMatrices(), getTranslatedName(),
                x + 18/2f+5+3, y,
                TempColor.getTextPrimary().alpha(alpha).getRGB());
    }
    
    @Override
    public void mouseClicked(double mouseX, double mouseY, int button) {

        float toggleX = x + 5;
        float toggleY = y - 3;
        float toggleWidth = 18/2f;
        float toggleHeight = 18/2f;
        
        boolean clickedOnToggle = mouseX >= toggleX && mouseX <= toggleX + toggleWidth && 
                                 mouseY >= toggleY && mouseY <= toggleY + toggleHeight;
        
        if (clickedOnToggle && button == 0) {
            booleanSetting.setEnabled(!booleanSetting.isEnabled());
        }
    }
    
    private ru.etc1337.api.ui.clickgui.InterfaceScreen getClickGUI() {
        return (ru.etc1337.api.ui.clickgui.InterfaceScreen) mc.currentScreen;
    }
}

