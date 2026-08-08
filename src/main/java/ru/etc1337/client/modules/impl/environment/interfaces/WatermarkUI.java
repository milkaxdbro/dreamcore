package ru.etc1337.client.modules.impl.environment.interfaces;

import ru.etc1337.api.TempColor;
import ru.etc1337.api.events.impl.render.EventRender2D;
import ru.etc1337.api.interfaces.QuickImports;
import ru.etc1337.api.render.font.Fonts;
import ru.etc1337.api.render.rect.ShapeProperties;
import ru.etc1337.client.modules.impl.environment.interfaces.api.UIElement;

import java.awt.*;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public class WatermarkUI implements UIElement, QuickImports {

    @Override
    public void render(EventRender2D eventRender2D) {
        Color bgColor = TempColor.getModuleBackground().alpha(1).getColor();
        Color outlineColor = TempColor.getClientColor().alpha(1 * 0.28f).getColor();

        float offset = 0;
        offset += drawIsland(eventRender2D, 5, 5, bgColor, outlineColor, "Dreamcore", true) + 1;
        offset += drawIsland(eventRender2D, 5 + offset, 5, bgColor, outlineColor, "etc1337", false) + 1;

        String currentTime = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm"));
        drawIslandWithPartialColor(eventRender2D, 5 + offset, 5, bgColor, outlineColor, "%s PM".formatted(currentTime), "PM", TempColor.getTextSecondary());

        offset = 0;
        offset += drawIslandWithPartialColor(eventRender2D, 5, 5 + 16, bgColor, outlineColor, "%s FPS".formatted(mc.getCurrentFps()), "FPS", TempColor.getTextSecondary()) + 1;
    }

    public float drawIsland(EventRender2D eventRender2D, float x, float y, Color bgColor, Color outlineColor, String text, boolean gradient) {
        float textWidth = Fonts.DEFAULT.get(14).getStringWidth(text);
        float width = textWidth + 10f;
        float textX = x + (width - textWidth) / 2f;

        blur.render(ShapeProperties.create(eventRender2D.getDrawContext().getMatrices(),
                        x, y,
                        width,
                        15)
                .round(6.5f)
                .softness(1.5f)
                .thickness(2.5f)
                .outlineColor(outlineColor.getRGB())
                .color(bgColor.getRGB())
                .build());

        if (gradient) {
            Fonts.DEFAULT.get(14).drawGradientString(eventRender2D.getDrawContext().getMatrices(), text, textX, y + 6,
                    TempColor.getClientColor().getRGB(), TempColor.getTextPrimary().getRGB());
        } else {
            Fonts.DEFAULT.get(14).drawString(eventRender2D.getDrawContext().getMatrices(), text, textX, y + 6, TempColor.getTextPrimary().getRGB());
        }
        return width;
    }

    public float drawIslandWithPartialColor(EventRender2D eventRender2D, float x, float y, Color bgColor, Color outlineColor, String text, String coloredPart, Color color) {
        float fullTextWidth = Fonts.DEFAULT.get(14).getStringWidth(text);
        float width = fullTextWidth + 10f;
        float textX = x + (width - fullTextWidth) / 2f;

        blur.render(ShapeProperties.create(eventRender2D.getDrawContext().getMatrices(),
                        x, y,
                        width,
                        15)
                .round(6.5f)
                .softness(1.5f)
                .thickness(2.5f)
                .outlineColor(outlineColor.getRGB())
                .color(bgColor.getRGB())
                .build());

        int coloredIndex = text.indexOf(coloredPart);
        if (coloredIndex != -1) {
            String beforeColored = text.substring(0, coloredIndex);
            float beforeWidth = Fonts.DEFAULT.get(14).getStringWidth(beforeColored);
            Fonts.DEFAULT.get(14).drawString(eventRender2D.getDrawContext().getMatrices(), beforeColored, textX, y + 6, TempColor.getTextPrimary().getRGB());

            float coloredX = textX + beforeWidth;
            Fonts.DEFAULT.get(14).drawString(eventRender2D.getDrawContext().getMatrices(), coloredPart, coloredX, y + 6, color.getRGB());
        } else {
            Fonts.DEFAULT.get(14).drawString(eventRender2D.getDrawContext().getMatrices(), text, textX, y + 6, TempColor.getTextPrimary().getRGB());
        }

        return width;
    }
}