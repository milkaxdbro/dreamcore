package ru.etc1337.api.events.impl.render;

import lombok.AllArgsConstructor;
import lombok.Getter;
import net.minecraft.client.gui.DrawContext;
import ru.etc1337.api.events.Event;

@Getter
@AllArgsConstructor
public class EventRender2D extends Event {
    DrawContext drawContext;
    float partialTicks;
}
