package ru.etc1337.api.events.impl.render;

import lombok.AllArgsConstructor;
import lombok.Getter;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.util.math.MatrixStack;
import ru.etc1337.api.events.Event;

@Getter
@AllArgsConstructor
public class EventRender3D extends Event {
    MatrixStack matrixStack;
    float partialTicks;
}
