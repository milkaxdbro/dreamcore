package ru.etc1337.api.ui.clickgui.impl.settings;

import lombok.Getter;
import net.minecraft.client.gui.DrawContext;
import org.lwjgl.glfw.GLFW;
import ru.etc1337.api.TempColor;
import ru.etc1337.api.render.font.Fonts;
import ru.etc1337.api.render.rect.ShapeProperties;
import ru.etc1337.api.settings.Setting;
import ru.etc1337.api.settings.impl.BindSetting;
import ru.etc1337.api.ui.clickgui.ModuleComponent;
import ru.etc1337.api.ui.clickgui.api.SettingComponent;
import ru.etc1337.api.util.other.KeyUtility;

import java.awt.*;

@Getter
public class BindSettingComponent extends SettingComponent {

    private BindSetting bindSetting;
    private boolean binding;

    public BindSettingComponent(Setting setting, ModuleComponent moduleComponent) {
        super(setting, moduleComponent);
    }

    @Override
    public void init() {
        this.bindSetting = (BindSetting) getSetting();
        this.width = 119.5f;
        this.height = 10;
        super.init();
    }

    @Override
    public void render(DrawContext context, float x, float y, int mouseX, int mouseY, float delta) {
        super.render(context, x, y, mouseX, mouseY, delta);


        float alpha = getClickGUI().getAlpha().getValue();
        

        String keyName = KeyUtility.getKeyboardKey(this.getBindSetting().getKey());
        

        float keyTextWidth = Fonts.DEFAULT.get(12).getStringWidth(keyName);
        float bindButtonWidth = keyTextWidth + 8;
        float bindButtonHeight = 16;
        

        float bindButtonX = x + width - bindButtonWidth - 5;
        float bindButtonY = y - 3;
        

        Color bindBg = binding ? TempColor.getClientColor().alpha(alpha) : TempColor.getModuleBackground().alpha(alpha);
        Color bindBorder = binding ? TempColor.getClientColor().alpha(alpha) : TempColor.getKeyBorder().alpha(alpha);
        
        blur.render(ShapeProperties.create(context.getMatrices(), bindButtonX, bindButtonY, bindButtonWidth, bindButtonHeight)
                .round(2)
                .thickness(1)
                .outlineColor(bindBorder.getRGB())
                .color(bindBg.getRGB())
                .build());
        

        Fonts.DEFAULT.get(12).drawCenteredString(context.getMatrices(), keyName,
                bindButtonX + bindButtonWidth / 2f, bindButtonY + 4,
                binding ? TempColor.getTextPrimary().alpha(alpha).getRGB() : TempColor.getTextSecondary().alpha(alpha).getRGB());
        

        Fonts.DEFAULT.get(14).drawString(context.getMatrices(), getTranslatedName(),
                x + 5, y,
                TempColor.getTextPrimary().alpha(alpha).getRGB());
    }

    @Override
    public void mouseClicked(double mouseX, double mouseY, int button) {

        String keyName = KeyUtility.getKeyboardKey(this.getBindSetting().getKey());
        float keyTextWidth = Fonts.DEFAULT.get(12).getStringWidth(keyName);
        float bindButtonWidth = keyTextWidth + 8;
        float bindButtonHeight = 16;
        float bindButtonX = x + width - bindButtonWidth - 5;
        float bindButtonY = y - 3;
        
        boolean clickedOnBind = mouseX >= bindButtonX && mouseX <= bindButtonX + bindButtonWidth && 
                               mouseY >= bindButtonY && mouseY <= bindButtonY + bindButtonHeight;
        
        if (clickedOnBind && button == 0) {
            binding = true;
        }
        
        if (binding && button != 0) {
            bindSetting.setKey(button);
            binding = false;
        }
    }

    @Override
    public void keyPressed(int keyCode, int scanCode, int modifiers) {
        if (binding) {
            if (keyCode == GLFW.GLFW_KEY_ESCAPE || keyCode == GLFW.GLFW_KEY_DELETE) {

                bindSetting.setKey(0);
            } else {

                bindSetting.setKey(keyCode);
            }
            binding = false;
        }
    }
    
    private ru.etc1337.api.ui.clickgui.InterfaceScreen getClickGUI() {
        return (ru.etc1337.api.ui.clickgui.InterfaceScreen) mc.currentScreen;
    }
}
