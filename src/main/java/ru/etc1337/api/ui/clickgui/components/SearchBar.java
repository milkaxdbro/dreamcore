package ru.etc1337.api.ui.clickgui.components;

import lombok.Getter;
import lombok.Setter;
import net.minecraft.client.gui.DrawContext;
import ru.etc1337.api.TempColor;
import ru.etc1337.api.interfaces.QuickImports;
import ru.etc1337.api.render.font.Fonts;
import ru.etc1337.api.render.rect.ShapeProperties;
import ru.etc1337.api.animation.Animation;
import ru.etc1337.api.animation.Easing;
import ru.etc1337.api.translation.Translations;

import java.awt.*;

@Getter @Setter
public class SearchBar implements QuickImports {
    
    private float x, y, width, height;
    private String searchText = "";
    private boolean focused = false;
    private static final int MAX_CHARACTERS = 32;

    private final Animation focusAnimation = new Animation(Easing.EASE_IN_OUT_SINE, 200);
    
    public SearchBar(float x, float y, float width, float height) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
    }
    
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        boolean hovered = isHovered(mouseX, mouseY);
        focusAnimation.run(focused ? 1 : 0);
        
        float alpha = getClickGUI().getAlpha().getValue();
        
        Color borderColor = focused ? 
            TempColor.getClientColor().alpha(alpha * 0.28f).getColor() :
            TempColor.getSearchBorderUnfocused().alpha(alpha).getColor();
        
        blur.render(ShapeProperties.create(context.getMatrices(), x - 0.5f, y - 0.5f, width + 1, height + 1)
                .round(4)
                .softness(1.5f)
                .thickness(2.5f)
                .outlineColor(borderColor.getRGB())
                .color(TempColor.getSearchBackground().alpha(alpha).getRGB())
                .build());
        
        String icon = "u";

        Fonts.ICONS.get(10).drawString(context.getMatrices(),
                icon,
                x + 4, y + height / 2f,
                TempColor.getTextSecondary().alpha(alpha).getRGB());
        
        String displayText = searchText.isEmpty() ? Translations.tr("search.placeholder") : searchText;
        Color textColor = searchText.isEmpty() ? 
            TempColor.getTextPlaceholder().alpha(alpha).getColor() : 
            TempColor.getTextPrimary().alpha(alpha).getColor();

        float textX = x + 5 + Fonts.ICONS.get(10).getStringWidth(icon) + 2;
        float textY = y + height / 2f - 1;
        float textWidth = width - (textX - x) - 8;
        
        context.enableScissor((int) textX, (int) (y + 1), (int) (textX + textWidth + 5), (int) (y + height - 1));
        Fonts.DEFAULT.get(12).drawString(context.getMatrices(), displayText, textX, textY, textColor.getRGB());
        context.disableScissor();

        if (focused && System.currentTimeMillis() % 1000 < 500) {
            float cursorX = textX + Fonts.DEFAULT.get(12).getStringWidth(searchText);
            if (cursorX < textX + textWidth) {
                context.enableScissor((int) textX, (int) (y + 1), (int) (textX + textWidth), (int) (y + height - 1));
                rectangle.render(ShapeProperties.create(context.getMatrices(), cursorX, y + 3, 1, height - 6)
                        .round(0)
                        .color(TempColor.getCursorColor().alpha(alpha).getRGB())
                        .build());
                context.disableScissor();
            }
        }
    }
    
    public void mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) {
            focused = isHovered((int) mouseX, (int) mouseY);
        }
    }
    
    public void keyPressed(int keyCode, int scanCode, int modifiers) {
        if (!focused) return;
        

        switch (keyCode) {
            case 259 -> { 
                if (!searchText.isEmpty()) {
                    searchText = searchText.substring(0, searchText.length() - 1);
                }
            }
            case 257 -> { 
                focused = false;
            }
            case 256 -> { 
                searchText = "";
                focused = false;
            }
            case 261 -> { 
                focused = false;
            }
        }
    }
    
    public void charTyped(char codePoint, int modifiers) {
        if (!focused) return;
        
        if (codePoint >= 32 && codePoint <= 126 && searchText.length() < MAX_CHARACTERS) {
            searchText += codePoint;
        }
    }
    
    private boolean isHovered(int mouseX, int mouseY) {
        return mouseX >= x && mouseX <= x + width && mouseY >= y && mouseY <= y + height;
    }
    
    public boolean isEmpty() {
        return searchText.isEmpty();
    }
    
    public String getSearchText() {
        return searchText.toLowerCase();
    }
    
    public boolean isFocused() {
        return focused;
    }
    
    private ru.etc1337.api.ui.clickgui.InterfaceScreen getClickGUI() {
        return (ru.etc1337.api.ui.clickgui.InterfaceScreen) mc.currentScreen;
    }
}
