package ru.etc1337.api.ui.clickgui;

import lombok.Getter;
import lombok.Setter;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import ru.etc1337.Client;
import ru.etc1337.api.TempColor;
import ru.etc1337.api.interfaces.QuickImports;
import ru.etc1337.api.render.rect.ShapeProperties;
import ru.etc1337.api.animation.Animation;
import ru.etc1337.api.animation.Easing;
import ru.etc1337.api.ui.clickgui.api.MenuScreen;
import ru.etc1337.api.ui.clickgui.impl.sidebar.Sidebar;
import ru.etc1337.client.modules.Module;
import ru.etc1337.client.modules.api.ModuleCategory;
import ru.etc1337.client.modules.impl.environment.ClickUI;

import java.awt.*;
import java.text.Collator;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentLinkedQueue;

@Getter @Setter
public class InterfaceScreen extends Screen implements QuickImports {
    
    public int dWheel;
    
    private float x, y, width, height, cornerRadius;
    
    private ClickUI clickGUIModule;
    
    private Animation alpha;
    
    private Sidebar sidebar;

    private ConcurrentLinkedQueue<ModuleComponent> moduleList = new ConcurrentLinkedQueue<>();
    
    private boolean closing;
    
    private MenuScreen currentScreen = ModuleCategory.COMBAT.getScreen();
    private MenuScreen lastScreen = currentScreen;

    public float round = 12;

    public InterfaceScreen() {
        super(Text.of("ClickScreen"));
    }
    
    @Override
    protected void init() {
        this.clickGUIModule = Client.getInstance().getModuleManager().get(ClickUI.class);
        
        rebuildModules();
        this.cornerRadius = 12;
        
        this.width = 380;
        this.height = 237.5f;
        
        this.x = (window.getScaledWidth() - width) / 2f;
        this.y = (window.getScaledHeight() - height) / 2f;
        
        this.alpha = new Animation(Easing.LINEAR, 150); 
        this.alpha.setValue(0); 
        
        this.sidebar = new Sidebar();
        this.sidebar.init();
        this.currentScreen.init();
        
        closing = false;
        
        this.alpha.run(1);
        
        float gap = 10;
        float windowWidth = 125;
        float windowHeight = 155;
        float windowX = this.getX() - windowWidth - gap;
        float windowY = this.getY();
        
        super.init();
    }
    
    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        if (closing) {
            alpha.run(0);
        } else {
            alpha.run(1);
        }
        
        if (closing && alpha.getValue() <= 0.01f) {
            mc.setScreen(null);
            return;
        }
        
        context.getMatrices().push();
        
        blur.render(ShapeProperties.create(context.getMatrices(), x - 1, y - 1, width + 2, height + 2)
                .round(round)
                .softness(1.5f)
                .thickness(2.5f)
                .outlineColor(TempColor.getGuiBorder().alpha(alpha.getValue()).getRGB())
                .color(TempColor.getGuiBackground().alpha(alpha.getValue()).getRGB())
                .build());
        
        sidebar.render(context, mouseX, mouseY, delta);
        

        currentScreen.render(context, mouseX, mouseY, delta);

        context.getMatrices().pop();
        
        super.render(context, mouseX, mouseY, delta);
    }
    
    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {

        if (isHovered(x, y, width, height, mouseX, mouseY)) {
            sidebar.mouseClicked(mouseX, mouseY, button);
            currentScreen.mouseClicked(mouseX, mouseY, button);
        }
        
        return super.mouseClicked(mouseX, mouseY, button);
    }
    
    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        dWheel += (int) verticalAmount;
        currentScreen.mouseScrolled(mouseX, mouseY, verticalAmount);
        return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
    }
    
    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        currentScreen.mouseReleased(mouseX, mouseY, button);
        return super.mouseReleased(mouseX, mouseY, button);
    }
    
    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
        if (currentScreen instanceof ru.etc1337.api.ui.clickgui.impl.module.ModuleScreen) {
            ((ru.etc1337.api.ui.clickgui.impl.module.ModuleScreen) currentScreen).mouseDragged(mouseX, mouseY, button);
        }
        return super.mouseDragged(mouseX, mouseY, button, deltaX, deltaY);
    }
    
    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == 70 && (modifiers & 0x2) != 0) { 
            sidebar.focusSearch();
            return true; 
        }
        

        if (keyCode == 256) { 
            if (hasActiveFocus()) {
                sidebar.keyPressed(keyCode, scanCode, modifiers);
                currentScreen.keyPressed(keyCode, scanCode, modifiers);
                return true; 
            } else {
                closing = true;
                return true;
            }
        }
        
        sidebar.keyPressed(keyCode, scanCode, modifiers);
        currentScreen.keyPressed(keyCode, scanCode, modifiers);
        
        return super.keyPressed(keyCode, scanCode, modifiers);
    }
    
    private boolean hasActiveFocus() {
        boolean searchFocused = sidebar.isSearchFocused();
        if (searchFocused) {
            return true;
        }
        
        for (ModuleComponent component : moduleList) {
            if (component.isBinding()) {
                return true;
            }
        }
        
        return false;
    }
    
    @Override
    public boolean charTyped(char codePoint, int modifiers) {
        sidebar.charTyped(codePoint, modifiers);
        currentScreen.charTyped(codePoint, modifiers);
        return super.charTyped(codePoint, modifiers);
    }
    
    @Override
    public boolean shouldPause() {
        return false;
    }
    
    public void rebuildModules() {
        moduleList.clear();
        
        List<Module> sortedModules = new ArrayList<>(Client.getInstance().getModuleManager().getModules());
        sortedModules.sort((o1, o2) -> Collator.getInstance().compare(o1.getName(), o2.getName()));
        sortedModules.forEach(module -> moduleList.add(new ModuleComponent(module)));
    }
    
    public void switchScreen(ModuleCategory moduleCategory) {
        if (!moduleCategory.getScreen().equals(this.currentScreen)) {
            lastScreen = this.currentScreen;
            currentScreen = moduleCategory.getScreen();
            currentScreen.init();
        }
    }
    
    @Override
    public boolean shouldCloseOnEsc() {
        return false;
    }
    
    private boolean isHovered(float x, float y, float width, float height, double mouseX, double mouseY) {
        return mouseX >= x && mouseX <= x + width && mouseY >= y && mouseY <= y + height;
    }

    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {

    }
}
