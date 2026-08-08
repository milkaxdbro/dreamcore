package ru.etc1337.api.ui.clickgui.impl.settings;

import lombok.Getter;
import net.minecraft.client.gui.DrawContext;
import ru.etc1337.api.TempColor;
import ru.etc1337.api.interfaces.QuickImports;
import ru.etc1337.api.render.font.Fonts;
import ru.etc1337.api.render.rect.ShapeProperties;
import ru.etc1337.api.ui.clickgui.api.CustomElement;

import java.awt.*;

@Getter
public class ModeComponent extends CustomElement {

    private final String mode;
    private final ModeSettingComponent parent;

    public ModeComponent(String mode, ModeSettingComponent parent) {
        this.mode = mode;
        this.parent = parent;
    }

    @Override
    public void init() {

        String translatedMode = parent.getModeSetting().getTranslatedMode(mode);
        this.width = Fonts.DEFAULT.get(12).getStringWidth(translatedMode) + 8; 
        this.height = 9; 
        super.init();
    }

    public void render(DrawContext context, float x, float y, int mouseX, int mouseY, float delta) {
        this.x = x;
        this.y = y;


        float alpha = getClickGUI().getAlpha().getValue();
        

        boolean hovering = mouseX >= x && mouseX <= x + width && 
                          mouseY >= y && mouseY <= y + height;
        

        boolean isCurrentMode = mode.equals(parent.getModeSetting().getCurrentMode());
        

        Color bgColor;
        Color textColor = TempColor.getTextPrimary().alpha(alpha);
        if (isCurrentMode) {
            bgColor = TempColor.getClientColor().alpha(alpha);
        } else {
            bgColor = TempColor.getGuiBackground().alpha(alpha * 0.8f);
        }
        
        blur.render(ShapeProperties.create(context.getMatrices(), x, y, width, height)
                .round(2)
                .color(bgColor.getRGB())
                .build());
        

        String translatedMode = parent.getModeSetting().getTranslatedMode(mode);
        Fonts.DEFAULT.get(12).drawCenteredString(context.getMatrices(), translatedMode,
                x + width / 2f, y + 3.5f,
                textColor.getRGB());
    }

    @Override
    public void mouseClicked(double mouseX, double mouseY, int button) {
        boolean hovering = mouseX >= x && mouseX <= x + width && 
                          mouseY >= y && mouseY <= y + height;
        
        if (hovering && button == 0) {
            parent.getModeSetting().setCurrentMode(mode);
        }
    }
    
    private ru.etc1337.api.ui.clickgui.InterfaceScreen getClickGUI() {
        return (ru.etc1337.api.ui.clickgui.InterfaceScreen) mc.currentScreen;
    }
}
