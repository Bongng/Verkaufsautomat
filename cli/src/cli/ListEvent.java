package cli;

import java.util.EventObject;

public class ListEvent extends EventObject {
    private final String sorte;
    public ListEvent(Object source, String sorte) {
        super(source);
        this.sorte = sorte;
    }
    public String getSorte() {
        return sorte;
    }
}