package ru.etc1337.api.ui.clickgui;

import lombok.Getter;
import lombok.Setter;
import net.minecraft.client.gui.DrawContext;
import org.joml.Vector4f;
import ru.etc1337.api.TempColor;
import ru.etc1337.api.interfaces.QuickImports;
import ru.etc1337.api.render.font.Fonts;
import ru.etc1337.api.render.rect.ShapeProperties;
import ru.etc1337.api.animation.Animation;
import ru.etc1337.api.animation.Easing;
import ru.etc1337.api.settings.Setting;
import ru.etc1337.api.settings.impl.*;
import ru.etc1337.api.ui.clickgui.api.SettingComponent;
import ru.etc1337.api.ui.clickgui.impl.settings.*;
import ru.etc1337.api.util.color.FixColor;
import ru.etc1337.client.modules.Module;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;

@Getter @Setter
public class ModuleComponent implements QuickImports {
    
    private final Module module;
    
    private float x, y, width, height;
    private boolean hovered = false;
    private boolean binding = false;

    private final List<SettingComponent> settings = new ArrayList<>();
    

    private final Animation toggleAnimation = new Animation(Easing.EASE_IN_OUT_QUINT, 750);
    private final Animation hoverAnimation = new Animation(Easing.EASE_IN_OUT_SINE, 350);
    
    public ModuleComponent(Module module) {
        this.module = module;
        

        for (Setting setting : module.getSettings()) {
            if (setting instanceof BooleanSetting) {
                settings.add(new BooleanSettingComponent(setting, this));
            } else if (setting instanceof SliderSetting) {
                settings.add(new SliderSettingComponent(setting, this));
            } else if (setting instanceof ModeSetting) {
                settings.add(new ModeSettingComponent(setting, this));
            } else if (setting instanceof MultiModeSetting) {
                settings.add(new MultiModeSettingComponent(setting, this));
            }


            else if (setting instanceof BindSetting) {
                settings.add(new BindSettingComponent(setting, this));
            }  else if (setting instanceof StringSetting) {
                settings.add(new StringSettingComponent(setting, this));
            }
        }
    }
    
    public void init() {
        this.width = 119.5f;
        this.height = 20;
        

        for (SettingComponent component : settings) {
            component.init();
        }
    }
    
    public void render(DrawContext context, float x, float y, int mouseX, int mouseY, float delta) {
        this.x = x;
        this.y = y;
        
        hovered = mouseX >= x && mouseX <= x + width && mouseY >= y && mouseY <= y + height;
        
        toggleAnimation.run(module.isEnabled() ? 1 : 0);


        float alpha = getClickGUI().getAlpha().getValue();
        
        Color color = module.isEnabled() ? 
            TempColor.getClientColor().alpha(alpha * 0.28f).getColor() :
            TempColor.getModuleBorder().alpha(alpha).getColor();
        Color color2 = TempColor.getModuleBackground().alpha( alpha).getColor();

        boolean settingsEmpty = settings.isEmpty();
        Vector4f round = settingsEmpty ? new Vector4f(8) : new Vector4f(8, 0,8,0);
  /*      blur.render(ShapeProperties.create(context.getMatrices(), x, y, width, height)
                .round(round)
                .color(color2.getRGB())
                .build());*/

        float offset = 2.5f;
        float settingsY = y + offset + height + 5; 
        float settingsHeight = 0;


        if (!settings.isEmpty()) {
            settingsHeight += 5; 
            for (SettingComponent setting : settings) {
                if (setting.getSetting().getHideCondition() != null &&
                        !setting.getSetting().getHideCondition().get()) {
                    continue; 
                }
                settingsHeight += setting.getHeight() + 3; 
            }
        }
        blur.render(ShapeProperties.create(context.getMatrices(), x - 1, y - 1, width + 2, height + settingsHeight + 2)
                .round(8)
                .softness(1.5f)
                .thickness(2.5f)
                .outlineColor(color.getRGB())
                .color(color2.getRGB())
                .build());
        
        String displayName = module.getName();
        Fonts.DEFAULT.get(14).drawString(context.getMatrices(), displayName, x + 5, y + 5 + 10 / 2f - 1.5f,
                TempColor.getTextPrimary().alpha(alpha).getRGB());


        String key = getKeyName(module.getKey());


        float keyWidth = Math.max(16, Fonts.DEFAULT.get(12).getStringWidth(key) + 6);
        float keyX = x + width - keyWidth - 4;
        float keyY = y + 5;


        Color textColor = TempColor.getKeyText().alpha(alpha).getColor();


        blur.render(ShapeProperties.create(context.getMatrices(), keyX, keyY, keyWidth, 10)
                .round(2)
                .softness(1.5f)
                .thickness(2.5f)
                .outlineColor(TempColor.getKeyBorder().alpha(alpha).getRGB())
                .color(TempColor.getKeyBackground().alpha(alpha).getRGB())
                .build());


        Fonts.DEFAULT.get(12).drawCenteredString(context.getMatrices(), key,
                keyX + keyWidth / 2f, keyY + 10 / 2f - 1,
                textColor.getRGB());



        if (!settings.isEmpty()) {
            Vector4f round2 = new Vector4f(0, 8,0,8);
            if (settingsHeight > 0) {

                float blurY = y + height + offset;
                blur.render(ShapeProperties.create(context.getMatrices(), x, blurY - 3, width, settingsHeight + 1)
                        .round(round2)
                        .color(FixColor.BLACK.alpha( 0.35f * alpha).getRGB())
                        .build());
            }
            

            float currentSettingsY = settingsY;
            for (SettingComponent setting : settings) {
                if (setting.getSetting().getHideCondition() != null && 
                    !setting.getSetting().getHideCondition().get()) {
                    continue; 
                }

                setting.render(context, x, currentSettingsY, mouseX, mouseY, delta);
                currentSettingsY += setting.getHeight() + 3; 
            }
        }

    }

    public void mouseClicked(double mouseX, double mouseY, int button) {
        if (hovered) {
            switch (button) {
                case 0 -> { 
                    module.toggle();
                }
                case 1 -> { 

                }
                case 2 -> { 
                    binding = true;
                }
            }
        }
        

        if (!settings.isEmpty()) {
            for (SettingComponent setting : settings) {
                if (setting.getSetting().getHideCondition() != null &&
                    !setting.getSetting().getHideCondition().get()) {
                    continue;
                }

                setting.mouseClicked(mouseX, mouseY, button);
            }
        }
    }

    public void keyPressed(int keyCode, int scanCode, int modifiers) {
        if (binding) {
            if (keyCode == 256 || keyCode == 261) { 
                module.setKey(-1);
            } else {
                module.setKey(keyCode);
            }
            binding = false;
        }
    }

    public void mouseReleased(double mouseX, double mouseY, int button) {

        if (!settings.isEmpty()) {
            for (SettingComponent setting : settings) {
                if (setting.getSetting().getHideCondition() != null && 
                    !setting.getSetting().getHideCondition().get()) {
                    continue;
                }
                setting.mouseReleased(mouseX, mouseY, button);
            }
        }
    }

    public void charTyped(char codePoint, int modifiers) {

        if (!settings.isEmpty()) {
            for (SettingComponent setting : settings) {
                if (setting.getSetting().getHideCondition() != null && 
                    !setting.getSetting().getHideCondition().get()) {
                    continue;
                }
                setting.charTyped(codePoint, modifiers);
            }
        }
    }
    
    public void mouseDragged(double mouseX, double mouseY, int button) {

        if (!settings.isEmpty()) {
            for (SettingComponent setting : settings) {
                if (setting.getSetting().getHideCondition() != null && 
                    !setting.getSetting().getHideCondition().get()) {
                    continue;
                }
                if (setting instanceof ru.etc1337.api.ui.clickgui.impl.settings.SliderSettingComponent) {
                    ((ru.etc1337.api.ui.clickgui.impl.settings.SliderSettingComponent) setting).mouseDragged(mouseX, mouseY, button);
                }
            }
        }
    }
    
    public boolean isBinding() {
        return binding;
    }
    
    public float getTotalHeight() {
        float totalHeight = height;
        if (!settings.isEmpty()) {
            totalHeight += 5; 
            for (SettingComponent setting : settings) {
                if (setting.getSetting().getHideCondition() != null && 
                    !setting.getSetting().getHideCondition().get()) {
                    continue;
                }
                totalHeight += setting.getHeight() + 3; 
            }
        }
        return totalHeight;
    }
    
    private ru.etc1337.api.ui.clickgui.InterfaceScreen getClickGUI() {
        return (ru.etc1337.api.ui.clickgui.InterfaceScreen) mc.currentScreen;
    }


    private String getKeyName(int keyCode) {
        if (keyCode == -1) return "NONE";


        switch (keyCode) {
            case 32: return "SPACE";
            case 257: return "ENTER";
            case 258: return "TAB";
            case 259: return "BACKSPACE";
            case 260: return "INSERT";
            case 261: return "DELETE";
            case 262: return "RIGHT";
            case 263: return "LEFT";
            case 264: return "DOWN";
            case 265: return "UP";
            case 266: return "PAGE_UP";
            case 267: return "PAGE_DOWN";
            case 268: return "HOME";
            case 269: return "END";
            case 280: return "CAPS_LOCK";
            case 281: return "SCROLL_LOCK";
            case 282: return "NUM_LOCK";
            case 283: return "PRINT_SCREEN";
            case 284: return "PAUSE";
            case 290: return "F1";
            case 291: return "F2";
            case 292: return "F3";
            case 293: return "F4";
            case 294: return "F5";
            case 295: return "F6";
            case 296: return "F7";
            case 297: return "F8";
            case 298: return "F9";
            case 299: return "F10";
            case 300: return "F11";
            case 301: return "F12";
            case 340: return "LEFT_SHIFT";
            case 341: return "LEFT_CONTROL";
            case 342: return "LEFT_ALT";
            case 343: return "LEFT_SUPER";
            case 344: return "RIGHT_SHIFT";
            case 345: return "RIGHT_CONTROL";
            case 346: return "RIGHT_ALT";
            case 347: return "RIGHT_SUPER";
            case 348: return "MENU";
            default: {
                if (keyCode >= 65 && keyCode <= 90) {
                    return String.valueOf((char) keyCode);
                } else if (keyCode >= 48 && keyCode <= 57) {
                    return String.valueOf((char) keyCode);
                } else {
                    return "KEY_" + keyCode;
                }
            }
        }
    }
}
