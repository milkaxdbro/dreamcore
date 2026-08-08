package ru.etc1337.api.events;

import lombok.Getter;
import lombok.Setter;
import ru.etc1337.Client;

@Getter @Setter
public class Event {
    boolean cancelled;

    @SuppressWarnings("unchecked")
    public <T extends Event> T call() {
        Client.getInstance().getBus().post(this);
        return (T) this;
    }
}
