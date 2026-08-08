package ru.etc1337.api.ui.clickgui.impl.settings;

import lombok.Getter;
import net.minecraft.client.gui.DrawContext;
import ru.etc1337.api.TempColor;
import ru.etc1337.api.interfaces.QuickImports;
import ru.etc1337.api.render.font.Fonts;
import ru.etc1337.api.render.rect.ShapeProperties;
import ru.etc1337.api.settings.Setting;
import ru.etc1337.api.settings.impl.BooleanSetting;
import ru.etc1337.api.settings.impl.MultiModeSetting;
import ru.etc1337.api.ui.clickgui.ModuleComponent;
import ru.etc1337.api.ui.clickgui.api.SettingComponent;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;

@Getter
public class MultiModeSettingComponent extends SettingComponent {
    
    private MultiModeSetting multiModeSetting;
    private final List<SubComponent> subComponents = new ArrayList<>();
    private float rightMargin = 5;
    private float notExpandedHeight = 15;
    
    public MultiModeSettingComponent(Setting setting, ModuleComponent moduleComponent) {
        super(setting, moduleComponent);
    }
    
    @Override
    public void init() {
        this.width = 119.5f;


        subComponents.clear();
        

        if (!(getSetting() instanceof MultiModeSetting)) {
            throw new IllegalArgumentException("MultiModeSettingComponent only supports MultiModeSetting, got: " + getSetting().getClass().getSimpleName());
        }
        
        this.multiModeSetting = (MultiModeSetting) getSetting();
        List<BooleanSetting> boolSettings = multiModeSetting.getBoolSettings();
        
        for (BooleanSetting setting : boolSettings) {
            SubComponent component = new SubComponent(setting, this);
            subComponents.add(component);
            component.init();
        }
        

        float offsetX = 0;
        float offsetY = 0;
        float maxWidth = 110;
        float gap = 3;
        
        for (SubComponent component : subComponents) {
            if (offsetX + component.getWidth() > maxWidth) {
                offsetX = 0;
                offsetY += component.getHeight() + gap;
            }
            offsetX += component.getWidth() + gap;
        }
        

        if (!subComponents.isEmpty()) {
            offsetY += 9; 
        }
        
        this.height = notExpandedHeight + offsetY - 3; 
        
        super.init();
    }
    
    @Override
    public void render(DrawContext context, float x, float y, int mouseX, int mouseY, float delta) {
        float alpha = getClickGUI().getAlpha().getValue();


        float offsetX = 0;
        float offsetY = 0;
        float maxWidth = 110; 
        float gap = 3;
        float startY = y + notExpandedHeight - 8; 

        Fonts.DEFAULT.get(14).drawString(context.getMatrices(), getTranslatedName(),
                x + 5, startY - 8,
                TempColor.getTextPrimary().alpha(alpha).getRGB());
        for (SubComponent component : subComponents) {

            if (offsetX + component.getWidth() > maxWidth) {
                offsetX = 0; 
                offsetY += component.getHeight() + gap; 
            }
            
            component.render(context, x + 5 + offsetX, startY + offsetY, mouseX, mouseY, delta);
            offsetX += component.getWidth() + gap; 
        }
        

        this.height = notExpandedHeight + offsetY + 5; 

        super.render(context, x, y, mouseX, mouseY, delta);
    }
    
    @Override
    public void mouseClicked(double mouseX, double mouseY, int button) {

        for (SubComponent component : subComponents) {
            component.mouseClicked(mouseX, mouseY, button);
        }
    }
    
    private ru.etc1337.api.ui.clickgui.InterfaceScreen getClickGUI() {
        return (ru.etc1337.api.ui.clickgui.InterfaceScreen) mc.currentScreen;
    }
}
