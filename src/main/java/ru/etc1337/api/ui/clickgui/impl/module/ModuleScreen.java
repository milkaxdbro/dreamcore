package ru.etc1337.api.ui.clickgui.impl.module;

import lombok.Getter;
import net.minecraft.client.gui.DrawContext;
import ru.etc1337.api.ui.clickgui.InterfaceScreen;
import ru.etc1337.api.ui.clickgui.ModuleComponent;
import ru.etc1337.api.ui.clickgui.api.MenuScreen;
import ru.etc1337.api.util.other.ScrollUtility;
import ru.etc1337.client.modules.api.ModuleCategory;

import java.util.ArrayList;
import java.util.stream.Collectors;

@Getter
public class ModuleScreen extends MenuScreen {
    
    public ArrayList<ModuleComponent> moduleComponents;
    private final ScrollUtility scroll = new ScrollUtility();


    private float margin;
    
    @Override
    public void init() {
        updateModuleComponents();
        

        margin = 10;
        

        this.x = getClickGUI().getX() + 55;
        this.y = getClickGUI().getY();
        
        super.init();
    }
    
    private void updateModuleComponents() {
        String searchText = getSidebar().getSearchText();
        
        if (!searchText.isEmpty()) {

            moduleComponents = getClickGUI().getModuleList().stream()
                    .filter(component -> {
                        String moduleName = component.getModule().getName().toLowerCase();
                        String moduleDescription = component.getModule().getDescription().toLowerCase();
                        return moduleName.contains(searchText) || moduleDescription.contains(searchText);
                    })
                    .collect(Collectors.toCollection(ArrayList::new));
        } else {

            moduleComponents = getClickGUI().getModuleList().stream()
                    .filter(moduleComponent -> moduleComponent.getModule().getCategory().equals(getCategory()))
                    .collect(Collectors.toCollection(ArrayList::new));
        }
        

        for (ModuleComponent component : moduleComponents) {
            component.init();
        }
    }
    
    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float partialTicks) {

        updateModuleComponents();
        

        context.getMatrices().push();
        context.enableScissor((int)x, (int)(y + 25f), (int)(x + getClickGUI().getWidth()), (int)(y + getClickGUI().getHeight()));
        
        float leftSideHeight = 0, rightSideHeight = 0, count = 0, overallHeight = 0;
        float moduleSpacing = 8;


        for (ModuleComponent component : getModuleComponents()) {
            overallHeight += component.getTotalHeight() + moduleSpacing;
        }
        


        float availableHeight = getClickGUI().getHeight() - 32; 
        if (overallHeight > availableHeight) {
            scroll.setMax(-(overallHeight - availableHeight));
        } else {
            scroll.setMax(0);
        }


        for (ModuleComponent component : getModuleComponents()) {
            boolean rightSide = count % 2 == 1;
            

            float totalHeight = component.getTotalHeight();
            
            component.render(context, 
                    x + getClickGUI().getWidth() / 2f - component.getWidth() + (rightSide ? component.getWidth() + moduleSpacing : -moduleSpacing / 2f) - 7f,
                    y + (rightSide ? rightSideHeight : leftSideHeight) + moduleSpacing + 32 + scroll.getScroll(),
                    mouseX, mouseY, partialTicks);
            
            if (rightSide) {
                rightSideHeight += totalHeight + moduleSpacing;
            } else {
                leftSideHeight += totalHeight + moduleSpacing;
            }
            count++;
        }
        scroll.handle();

        context.disableScissor();
        context.getMatrices().pop();
        
        super.render(context, mouseX, mouseY, partialTicks);
    }
    
    @Override
    public void mouseClicked(double mouseX, double mouseY, int button) {

        for (int i = moduleComponents.size() - 1; i >= 0; i--) {
            ModuleComponent component = moduleComponents.get(i);
            component.mouseClicked(mouseX, mouseY, button);
        }
        super.mouseClicked(mouseX, mouseY, button);
    }
    
    @Override
    public void keyPressed(int keyCode, int scanCode, int modifiers) {
        for (ModuleComponent component : moduleComponents) {
            component.keyPressed(keyCode, scanCode, modifiers);
        }
        super.keyPressed(keyCode, scanCode, modifiers);
    }
    
    @Override
    public void mouseReleased(double mouseX, double mouseY, int button) {

        for (int i = moduleComponents.size() - 1; i >= 0; i--) {
            ModuleComponent component = moduleComponents.get(i);
            component.mouseReleased(mouseX, mouseY, button);
        }
        super.mouseReleased(mouseX, mouseY, button);
    }
    
    public void mouseDragged(double mouseX, double mouseY, int button) {

        for (int i = moduleComponents.size() - 1; i >= 0; i--) {
            ModuleComponent component = moduleComponents.get(i);
            component.mouseDragged(mouseX, mouseY, button);
        }
    }
    
    @Override
    public void mouseScrolled(double mouseX, double mouseY, double delta) {

        if (mouseX >= x && mouseX <= x + getClickGUI().getWidth() && 
            mouseY >= y && mouseY <= y + getClickGUI().getHeight()) {

        }
        super.mouseScrolled(mouseX, mouseY, delta);
    }
    
    @Override
    public void charTyped(char codePoint, int modifiers) {
        for (ModuleComponent component : moduleComponents) {
            component.charTyped(codePoint, modifiers);
        }
        super.charTyped(codePoint, modifiers);
    }
    
    private ModuleCategory getCategory() {
        for (final ModuleCategory moduleCategory : ModuleCategory.values()) {
            if (moduleCategory.getScreen() == this.getClickGUI().getCurrentScreen()) {
                return moduleCategory;
            }
        }
        return null;
    }
    
    private InterfaceScreen getClickGUI() {
        return (InterfaceScreen) mc.currentScreen;
    }
    
    private ru.etc1337.api.ui.clickgui.impl.sidebar.Sidebar getSidebar() {
        return getClickGUI().getSidebar();
    }
}
