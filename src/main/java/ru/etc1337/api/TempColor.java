package ru.etc1337.api;

import lombok.Getter;
import ru.etc1337.api.util.color.FixColor;

public class TempColor {

    private static final FixColor DARK_ACCENT = new FixColor(213, 180, 255);



    private static final FixColor GUI_BACKGROUND = new FixColor(0, 0, 0, 160);
    private static final FixColor SIDEBAR_BACKGROUND = new FixColor(0, 0, 0, 200);
    private static final FixColor MODULE_BACKGROUND = new FixColor(0, 0, 0, 120);
    private static final FixColor SEARCH_BACKGROUND = new FixColor(0, 0, 0, 160);
    

    private static final FixColor GUI_BORDER = new FixColor(255, 255, 255, 28);
    private static final FixColor SEARCH_BORDER_UNFOCUSED = new FixColor(255, 255, 255, 28);
    private static final FixColor MODULE_BORDER = new FixColor(255, 255, 255, 25);
    private static final FixColor TAB_BORDER_HOVER = new FixColor(150, 150, 150, 255);
    

    private static final FixColor TEXT_PRIMARY = new FixColor(255, 255, 255, 255);
    private static final FixColor TEXT_SECONDARY = new FixColor(170, 170, 170, 255);
    private static final FixColor TEXT_HOVER = new FixColor(200, 200, 200, 255);
    private static final FixColor TEXT_PLACEHOLDER = new FixColor(229, 229, 234, 90);
    private static final FixColor TEXT_MENU = new FixColor(240, 228, 255, 168);
    private static final FixColor TEXT_COMPONENT = new FixColor(240, 228, 255, 168);
    

    private static final FixColor SEPARATOR_HORIZONTAL = new FixColor(255, 255, 255, 25);
    private static final FixColor SEPARATOR_VERTICAL = new FixColor(255, 255, 255, 25);
    

    private static final FixColor AVATAR_COLOR = new FixColor(100, 50, 150, 255);
    private static final FixColor STATUS_COLOR = new FixColor(0, 255, 0, 255);
    

    private static final FixColor KEY_BACKGROUND = new FixColor(0, 0, 0, 100);
    private static final FixColor KEY_BORDER = new FixColor(255, 255, 255, 50);
    private static final FixColor KEY_TEXT = new FixColor(255, 255, 255, 255);
    

    private static final FixColor CURSOR_COLOR = new FixColor(255, 255, 255, 255);

    @Getter
    private static FixColor clientColor;


    @Getter
    private static final FixColor guiBackground = GUI_BACKGROUND;
    @Getter
    private static final FixColor sidebarBackground = SIDEBAR_BACKGROUND;
    @Getter
    private static final FixColor moduleBackground = MODULE_BACKGROUND;
    @Getter
    private static final FixColor searchBackground = SEARCH_BACKGROUND;
    
    @Getter
    private static final FixColor guiBorder = GUI_BORDER;
    @Getter
    private static final FixColor searchBorderUnfocused = SEARCH_BORDER_UNFOCUSED;
    @Getter
    private static final FixColor moduleBorder = MODULE_BORDER;
    @Getter
    private static final FixColor tabBorderHover = TAB_BORDER_HOVER;
    
    @Getter
    private static final FixColor textPrimary = TEXT_PRIMARY;
    @Getter
    private static final FixColor textSecondary = TEXT_SECONDARY;
    @Getter
    private static final FixColor textHover = TEXT_HOVER;
    @Getter
    private static final FixColor textPlaceholder = TEXT_PLACEHOLDER;
    @Getter
    private static final FixColor textMenu = TEXT_MENU;
    @Getter
    private static final FixColor textComponent = TEXT_COMPONENT;
    
    @Getter
    private static final FixColor separatorHorizontal = SEPARATOR_HORIZONTAL;
    @Getter
    private static final FixColor separatorVertical = SEPARATOR_VERTICAL;
    
    @Getter
    private static final FixColor avatarColor = AVATAR_COLOR;
    @Getter
    private static final FixColor statusColor = STATUS_COLOR;
    
    @Getter
    private static final FixColor keyBackground = KEY_BACKGROUND;
    @Getter
    private static final FixColor keyBorder = KEY_BORDER;
    @Getter
    private static final FixColor keyText = KEY_TEXT;
    
    @Getter
    private static final FixColor cursorColor = CURSOR_COLOR;

    static {
        updateColors();
    }

    public static void updateColors() {
        clientColor = DARK_ACCENT;
    }
}
