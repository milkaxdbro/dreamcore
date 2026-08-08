package ru.etc1337.api.interfaces;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.util.Window;

import ru.etc1337.api.render.rect.impl.Arc;
import ru.etc1337.api.render.rect.impl.Blur;
import ru.etc1337.api.render.rect.impl.Image;
import ru.etc1337.api.render.rect.impl.Rectangle;

public interface QuickImports {
    MinecraftClient mc = MinecraftClient.getInstance();
    RenderTickCounter tickCounter = mc.getRenderTickCounter();
    Window window = mc.getWindow();
    Tessellator tessellator = Tessellator.getInstance();


    Rectangle rectangle = new Rectangle();
    Blur blur = new Blur();
    Arc arc = new Arc();
    Image image = new Image();
}
