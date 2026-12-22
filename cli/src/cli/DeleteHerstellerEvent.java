package cli;

import java.util.EventObject;

public class DeleteHerstellerEvent extends EventObject {
    private final String name;
    public DeleteHerstellerEvent(Object source, String name) {
        super(source);
        this.name = name;
    }
    public String getName() {
        return name;
    }
}