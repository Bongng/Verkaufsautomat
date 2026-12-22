package cli;

import java.util.EventObject;

public class AddHerstellerEvent extends EventObject {
    private final String name;
    public AddHerstellerEvent(Object source, String name) {
        super(source);
        this.name = name;
    }
    public String getName() {
        return name;
    }
}