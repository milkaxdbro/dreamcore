package ru.etc1337.api.events.impl.game;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import net.minecraft.screen.slot.SlotActionType;
import ru.etc1337.api.events.Event;

@Getter
@Setter
@AllArgsConstructor
public class EventClickSlot extends Event {
    private final SlotActionType slotActionType;
    private final int slot, button, id;
}
