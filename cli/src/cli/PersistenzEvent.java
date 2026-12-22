package cli;

import java.util.EventObject;

public class PersistenzEvent extends EventObject {
    private final String aktion;
    private final String typ;
    public PersistenzEvent(Object source, String aktion, String typ) {
        super(source);
        this.aktion = aktion;
        this.typ = typ;
    }
    public String getAktion() {
        return aktion;
    }
    public String getTyp() {
        return typ;
    }
}