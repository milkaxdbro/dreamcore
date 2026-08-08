package ru.etc1337.api.events.impl.game;

import lombok.Getter;
import lombok.Setter;
import ru.etc1337.api.events.Event;

@Getter @Setter
public class EventFog extends Event {
    float distance;
    int color;
}
