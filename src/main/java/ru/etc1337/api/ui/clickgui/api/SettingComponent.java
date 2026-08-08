package ru.etc1337.api.ui.clickgui.api;

import lombok.Getter;
import lombok.Setter;
import net.minecraft.client.gui.DrawContext;
import ru.etc1337.api.interfaces.QuickImports;
import ru.etc1337.api.settings.Setting;
import ru.etc1337.api.animation.Animation;
import ru.etc1337.api.animation.Easing;
import ru.etc1337.api.ui.clickgui.ModuleComponent;
import ru.etc1337.api.translation.Translations;

@Getter @Setter
public abstract class SettingComponent implements QuickImports {
    
    protected float x, y, width, height = 20;
    protected boolean hoveringClickableArea;
    protected Setting setting;
    protected final ModuleComponent moduleComponent;
    
    public SettingComponent(Setting setting, ModuleComponent moduleComponent) {
        this.setting = setting;
        this.moduleComponent = moduleComponent;
    }
    
    public void init() {

    }
    
    public void render(DrawContext context, float x, float y, int mouseX, int mouseY, float delta) {
        this.x = x;
        this.y = y;
    }
    
    public void mouseClicked(double mouseX, double mouseY, int button) {

    }
    
    public void mouseReleased(double mouseX, double mouseY, int button) {

    }
    
    public void keyPressed(int keyCode, int scanCode, int modifiers) {

    }
    
    public void charTyped(char codePoint, int modifiers) {

    }
    
    public boolean isHovered(int mouseX, int mouseY) {
        return mouseX >= x && mouseX <= x + width && mouseY >= y && mouseY <= y + height;
    }
    
    /**
     * Получает переведенное название настройки
     * Если перевод не найден, возвращает оригинальное название
     */
    protected String getTranslatedName() {
        String originalName = setting.getName();
        return Translations.tr(originalName);
    }
}

