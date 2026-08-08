package ru.etc1337.api.ui.clickgui.impl.sidebar;

import lombok.Getter;
import net.minecraft.client.gui.DrawContext;
import org.joml.Vector4f;
import ru.etc1337.api.TempColor;
import ru.etc1337.api.interfaces.QuickImports;
import ru.etc1337.api.render.font.Fonts;
import ru.etc1337.api.render.rect.ShapeProperties;
import ru.etc1337.api.ui.clickgui.InterfaceScreen;
import ru.etc1337.api.ui.clickgui.api.MenuComponent;
import ru.etc1337.api.ui.clickgui.components.SearchBar;
import ru.etc1337.client.modules.api.ModuleCategory;

import java.awt.*;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Getter
public class Sidebar extends MenuComponent {
    

    private static final float PADDING = 5f;
    private static final float ICON_TOP_MARGIN = 10f;
    private static final float ICON_BOTTOM_MARGIN = 15f;
    private static final float SEPARATOR_BOTTOM_MARGIN = 20f;
    private static final float TAB_GAP = 22f;
    private static final float COMPONENT_TEXT_OFFSET = 9f;


    private static final float USER_INFO_HEIGHT_OFFSET = 25f;
    private static final float AVATAR_SIZE = 16f;
    private static final float AVATAR_X_OFFSET = 7.5f;
    private static final float AVATAR_Y_OFFSET = 2.5f;
    private static final float STATUS_INDICATOR_SIZE = 4f;




    private static final String USERNAME = "etc1337";
    private static final String USER_UID = "UID: 666";

    private final List<ModuleCategory> categories;
    private float iconTopMargin;


    private SearchBar searchBar;

    public Sidebar() {
        this.categories = Arrays.stream(ModuleCategory.values())
                .collect(Collectors.toList());
    }

    @Override
    public void init() {

        width = 169/2f + 15;
        height = getClickGUI().getHeight();
        this.x = getClickGUI().getX();
        this.y = getClickGUI().getY();

        iconTopMargin = ICON_TOP_MARGIN;
        

        float searchBarX = getClickGUI().getX() + width + 16;
        float searchBarY = getClickGUI().getY() + 5.5f;
        searchBar = new SearchBar(searchBarX, searchBarY, 69f, 13f);

        super.init();
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float partialTicks) {
        renderBackground(context);
        renderHeader(context);
        renderTabs(context, mouseX, mouseY);
        renderSeparators(context);
        renderSearchBar(context, mouseX, mouseY, partialTicks);
        renderUserInfo(context);

        super.render(context, mouseX, mouseY, partialTicks);
    }

    @Override
    public void mouseClicked(double mouseX, double mouseY, int button) {

        if (searchBar != null) {
            searchBar.mouseClicked(mouseX, mouseY, button);
        }
        
        float separatorHeight = 0.5f;
        float offset = iconTopMargin + ICON_BOTTOM_MARGIN + separatorHeight + SEPARATOR_BOTTOM_MARGIN;

        for (int i = 0; i < categories.size(); i++) {
            ModuleCategory category = categories.get(i);


            if (i == categories.size() - 1) {
                offset += COMPONENT_TEXT_OFFSET;
            }

            float tabY = y + 5 + offset;
            handleTabClick(mouseX, mouseY, button, category, tabY);
            offset += TAB_GAP;
        }

        super.mouseClicked(mouseX, mouseY, button);
    }
    
    @Override
    public void keyPressed(int keyCode, int scanCode, int modifiers) {
        if (searchBar != null) {
            searchBar.keyPressed(keyCode, scanCode, modifiers);
        }
        super.keyPressed(keyCode, scanCode, modifiers);
    }
    
    @Override
    public void charTyped(char codePoint, int modifiers) {
        if (searchBar != null) {
            searchBar.charTyped(codePoint, modifiers);
        }
        super.charTyped(codePoint, modifiers);
    }

    private InterfaceScreen getClickGUI() {
        return (InterfaceScreen) mc.currentScreen;
    }
    
    public String getSearchText() {
        return searchBar != null ? searchBar.getSearchText() : "";
    }
    
    public boolean isSearchActive() {
        return searchBar != null && !searchBar.isEmpty();
    }
    
    public void focusSearch() {
        if (searchBar != null) {
            searchBar.setFocused(true);
        }
    }
    
    public boolean isSearchFocused() {
        return searchBar != null && searchBar.isFocused();
    }

    private void renderTab(DrawContext context, float x, float y, int mouseX, int mouseY, ModuleCategory category) {

        boolean isActive = getClickGUI().getCurrentScreen().equals(category.getScreen());
        

        float alpha = getClickGUI().getAlpha().getValue();
        

        Color color;
        if (isActive) {
            color = TempColor.getTextPrimary().alpha(alpha).getColor();
        } else {
            color = TempColor.getTextSecondary().alpha(alpha).getColor();
        }


        if (getClickGUI().getAlpha().getValue() > 0.05) {

            if (isActive) {
                Color bgColor = TempColor.getModuleBackground().alpha(alpha).getColor();
                Color outlineColor = TempColor.getClientColor().alpha(alpha * 0.28f).getColor();
                
                blur.render(ShapeProperties.create(context.getMatrices(), x + 15, y - 2, 70, 14)
                        .round(4)
                        .softness(1.5f)
                        .thickness(2.5f)
                        .outlineColor(outlineColor.getRGB())
                        .color(bgColor.getRGB())
                        .build());
            }


            String icon = category.getIcon();
            String displayName = category.getDisplayName();
            

            Fonts.ICONS.get(14).drawString(context.getMatrices(),
                    icon,
                    x + 15 + 10 / 2f, y + Fonts.ICONS.get(14).getStringHeight(icon) / 2f - 3.5f,
                    color.getRGB());
            

            Fonts.DEFAULT.get(14).drawString(context.getMatrices(),
                    displayName,
                    x + 15 + 12.5f / 2f + Fonts.ICONS.get(14).getStringWidth(icon) + 3,
                    y + Fonts.DEFAULT.get(14).getStringHeight(displayName) / 2f - 5.5f,
                    color.getRGB());
        }
    }

    private void handleTabClick(double mouseX, double mouseY, int button, ModuleCategory category, float tabY) {

        float tabX = x + 15; 
        float tabWidth = 70; 
        float tabHeight = 14; 
        

        if (isHovered(tabX, tabY - 2, tabWidth, tabHeight, mouseX, mouseY) && button == 0) {
            getClickGUI().switchScreen(category);
        }
    }

    protected boolean isHovered(float x, float y, float width, float height, double mouseX, double mouseY) {
        return mouseX >= x && mouseX <= x + width && mouseY >= y && mouseY <= y + height;
    }

    private void renderBackground(DrawContext context) {
        float alpha = getClickGUI().getAlpha().getValue();
        blur.render(ShapeProperties.create(context.getMatrices(), x, y, width, height)
                .round(new Vector4f(0, 0, getClickGUI().round, getClickGUI().round))
                .color(TempColor.getSidebarBackground().alpha(alpha).getRGB())
                .build());
    }

    private void renderHeader(DrawContext context) {
        float alpha = getClickGUI().getAlpha().getValue();
        

        blur.render(ShapeProperties.create(context.getMatrices(), x + width - 0.5f, y,
                getClickGUI().getWidth() - width + 0.5f, 24f)
                .round(new Vector4f(getClickGUI().round, 0, 0, 0))
                .color(TempColor.getSidebarBackground().alpha(alpha).getRGB())
                .build());


        if (alpha > 0.05) {
            Fonts.DEFAULT.get(16).drawCenteredString(context.getMatrices(), "Dreamcore Recode",
                    x + width / 2f, y + 10,
                    TempColor.getTextPrimary().alpha(alpha).getRGB());
        }
    }

    private void renderTabs(DrawContext context, int mouseX, int mouseY) {
        float separatorHeight = 0.5f;
        float offset = iconTopMargin + ICON_BOTTOM_MARGIN + separatorHeight + SEPARATOR_BOTTOM_MARGIN;


        float alpha = getClickGUI().getAlpha().getValue();
        

        Fonts.DEFAULT.get(12).drawString(context.getMatrices(), "menu",
                x + 15, y - 6 + offset, TempColor.getTextMenu().alpha(alpha).getRGB());


        for (int i = 0; i < categories.size(); i++) {
            ModuleCategory category = categories.get(i);


            if (i == categories.size() - 1) {
                Fonts.DEFAULT.get(12).drawString(context.getMatrices(), "component",
                        x + 15, y + 3 + offset, TempColor.getTextComponent().alpha(alpha).getRGB());
                offset += COMPONENT_TEXT_OFFSET;
            }

            renderTab(context, x, y + 5 + offset, mouseX, mouseY, category);
            offset += TAB_GAP;
        }
    }

    private void renderSeparators(DrawContext context) {

        float alpha = getClickGUI().getAlpha().getValue();
        

        rectangle.render(ShapeProperties.create(context.getMatrices(), x + 0.5f, y + 24f - 0.5f,
                getClickGUI().getWidth() - 0.5f, 1)
                .round(0)
                .color(TempColor.getSeparatorHorizontal().alpha(alpha).getRGB())
                .build());


        boolean razmetkaFull = false;
        float header = (razmetkaFull ? 0 : 24);
        rectangle.render(ShapeProperties.create(context.getMatrices(), x + width, y + header + 0.5f,
                1, height - header - 0.5f)
                .round(0)
                .color(TempColor.getSeparatorVertical().alpha(alpha).getRGB())
                .build());
    }

    private void renderSearchBar(DrawContext context, int mouseX, int mouseY, float partialTicks) {
        if (searchBar != null) {

            float searchBarX = getClickGUI().getX() + width + 16;
            float searchBarY = getClickGUI().getY() + 5.5f;
            searchBar.setX(searchBarX);
            searchBar.setY(searchBarY);
            

            float alpha = getClickGUI().getAlpha().getValue();
            

            searchBar.render(context, mouseX, mouseY, partialTicks);
            
/*            
            if (getClickGUI().getAlpha().getValue() > 0.05) {
                Fonts.DEFAULT.get(10).drawString(context.getMatrices(), "Ctrl+F",
                        searchBarX + searchBar.getWidth() + 5, searchBarY + 2,
                        new Color(150, 150, 150, (int)(150 * getClickGUI().getAlpha().getValue())).getRGB());
            }*/
        }
    }

    private void renderUserInfo(DrawContext context) {
        float userInfoY = y + getClickGUI().getHeight() - USER_INFO_HEIGHT_OFFSET;
        float avatarX = x + AVATAR_X_OFFSET;
        float avatarY = userInfoY + AVATAR_Y_OFFSET;


        float alpha = getClickGUI().getAlpha().getValue();
        

        rectangle.render(ShapeProperties.create(context.getMatrices(), avatarX, avatarY, AVATAR_SIZE, AVATAR_SIZE)
                .round(AVATAR_SIZE / 2f)
                .color(TempColor.getAvatarColor().alpha(alpha).getRGB())
                .build());


        rectangle.render(ShapeProperties.create(context.getMatrices(),
                avatarX + AVATAR_SIZE - STATUS_INDICATOR_SIZE, avatarY + AVATAR_SIZE - STATUS_INDICATOR_SIZE,
                STATUS_INDICATOR_SIZE, STATUS_INDICATOR_SIZE)
                .round(2)
                .color(TempColor.getStatusColor().alpha(alpha).getRGB())
                .build());


        if (alpha > 0.05) {
            Fonts.DEFAULT.get(12).drawString(context.getMatrices(), USERNAME,
                    avatarX + AVATAR_SIZE + 5, avatarY + 4,
                    TempColor.getTextPrimary().alpha(alpha).getRGB());

            Fonts.DEFAULT.get(12).drawString(context.getMatrices(), USER_UID,
                    avatarX + AVATAR_SIZE + 5, avatarY + 11,
                    TempColor.getTextSecondary().alpha(alpha).getRGB());
        }
    }

}
