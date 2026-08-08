package ru.etc1337.api.ui.clickgui.impl.settings;

import lombok.Getter;
import net.minecraft.client.gui.DrawContext;
import ru.etc1337.api.TempColor;
import ru.etc1337.api.interfaces.QuickImports;
import ru.etc1337.api.render.font.Fonts;
import ru.etc1337.api.render.rect.ShapeProperties;
import ru.etc1337.api.settings.Setting;
import ru.etc1337.api.settings.impl.SliderSetting;
import ru.etc1337.api.ui.clickgui.ModuleComponent;
import ru.etc1337.api.ui.clickgui.api.SettingComponent;

import java.awt.*;

@Getter
public class SliderSettingComponent extends SettingComponent {
    
    private SliderSetting sliderSetting;
    private boolean dragging;
    private float sliderWidth = 80;
    private float sliderHeight = 4;
    
    public SliderSettingComponent(Setting setting, ModuleComponent moduleComponent) {
        super(setting, moduleComponent);
    }
    
    @Override
    public void init() {
        this.sliderSetting = (SliderSetting) getSetting();
        this.width = 119.5f;
        this.height = 15;
        super.init();
    }
    
    @Override
    public void render(DrawContext context, float x, float y, int mouseX, int mouseY, float delta) {
        super.render(context, x, y, mouseX, mouseY, delta);
        

        float alpha = getClickGUI().getAlpha().getValue();
        this.height = 15;
        this.sliderHeight = 2.5f;

        sliderWidth = width - 10;
        float sliderX = x + 5;
        float sliderY = y + 8;
        float progress = (sliderSetting.getValue() - sliderSetting.getMin()) / (sliderSetting.getMax() - sliderSetting.getMin());
        float handleX = sliderX + progress * sliderWidth;
        

        Color sliderBg = TempColor.getModuleBackground().alpha(alpha).getColor();
        Color sliderActive = TempColor.getClientColor().alpha(alpha).getColor();
        
        blur.render(ShapeProperties.create(context.getMatrices(), sliderX, sliderY, sliderWidth, sliderHeight)
                .round(2)
                .color(sliderBg.getRGB())
                .build());
        

        blur.render(ShapeProperties.create(context.getMatrices(), sliderX, sliderY, progress * sliderWidth, sliderHeight)
                .round(2)
                .color(sliderActive.getRGB())
                .build());
        

        blur.render(ShapeProperties.create(context.getMatrices(), handleX - 2, sliderY - 1, 4.5f, 4.5f)
                .round(4.5f/2f)
                .softness(1)
                .thickness(1)
                .outlineColor(sliderActive.getRGB())
                .color(TempColor.getTextPrimary().alpha(alpha).getRGB())
                .build());
        

        String displayText = getTranslatedName();
        Fonts.DEFAULT.get(14).drawString(context.getMatrices(), displayText,
                x + 5, sliderY - 8,
                TempColor.getTextPrimary().alpha(alpha).getRGB());


        String displayText2 = String.format("%.1f", sliderSetting.getValue()).replace(',', '.');
        Fonts.DEFAULT.get(11).drawCenteredString(context.getMatrices(), displayText2,
                x + sliderWidth - 2.5f, sliderY - 5,
                TempColor.getTextPrimary().alpha(alpha).getRGB());
    }
    
    @Override
    public void mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) {

            float sliderX = x + 5;
            float sliderY = y + 8;
            

            if (mouseX >= sliderX && mouseX <= sliderX + sliderWidth && 
                mouseY >= sliderY && mouseY <= sliderY + sliderHeight) {
                dragging = true;
                updateValue(mouseX);
            }
        }
    }
    
    @Override
    public void mouseReleased(double mouseX, double mouseY, int button) {
        if (button == 0) {
            dragging = false;
        }
    }
    
    public void mouseDragged(double mouseX, double mouseY, int button) {
        if (dragging && button == 0) {
            updateValue(mouseX);
        }
    }
    
    public void updateValue(double mouseX) {
        if (dragging) {
            float sliderX = x + 5;
            float progress = (float) Math.max(0, Math.min(1, (mouseX - sliderX) / sliderWidth));
            float value = sliderSetting.getMin() + progress * (sliderSetting.getMax() - sliderSetting.getMin());
            

            float step = sliderSetting.getStep();
            if (step > 0) {
                value = Math.round(value / step) * step;
            }
            

            value = Math.max(sliderSetting.getMin(), Math.min(sliderSetting.getMax(), value));
            
            sliderSetting.setValue(value);
        }
    }
    
    private ru.etc1337.api.ui.clickgui.InterfaceScreen getClickGUI() {
        return (ru.etc1337.api.ui.clickgui.InterfaceScreen) mc.currentScreen;
    }
}

