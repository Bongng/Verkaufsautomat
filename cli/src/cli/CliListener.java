package cli;

import java.util.EventListener;

public interface CliListener extends EventListener {
    default void ifInsert(InsertEvent e) {}
    default void ifAddHersteller(AddHerstellerEvent e) {}
    default void ifDelete(DeleteEvent e) {}
    default void ifDeleteHersteller(DeleteHerstellerEvent e) {}
    default void ifInspect(InspectEvent e) {}
    default void ifList(ListEvent e) {}
    default void ifListHersteller(ListHerstellerEvent e) {}
    default void ifListAllergene(ListAllergeneEvent e) {}
    default void ifPersistenz(PersistenzEvent e) {}
}