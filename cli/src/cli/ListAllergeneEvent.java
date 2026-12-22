package cli;

import java.util.EventObject;

public class ListAllergeneEvent extends EventObject {
    private final boolean enthalten;

    public ListAllergeneEvent(Object source, boolean enthalten) {
        super(source);
        this.enthalten = enthalten;
    }

    public boolean isEnthalten() {
        return enthalten;
    }
}