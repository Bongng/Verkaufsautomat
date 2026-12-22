import domainLogic.Geschaeftslogik;
import gui.AutomatGuiController;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class GuiMain extends Application {

    private static int kapazitaet = 10;
    private AutomatGuiController controller;

    public static void main(String[] args) {
        if (args.length > 0) {
            try {
                kapazitaet = Integer.parseInt(args[0]);
            } catch (NumberFormatException ignored) {
                System.out.println("Ungültige Kapazität, verwende Standardwert 10.");
            }
        }
        launch(args);
    }

    @Override
    public void start(Stage stage) throws Exception {
        FXMLLoader loader = new FXMLLoader(AutomatGuiController.class.getResource("AutomatGuiView.fxml"));
        Parent root = loader.load();

        controller = loader.getController();
        controller.setAutomat(new Geschaeftslogik(kapazitaet));

        stage.setTitle("Verkaufsautomat - Verwaltung (Kapazität: " + kapazitaet + ")");
        stage.setScene(new Scene(root));
        stage.setMinWidth(860);
        stage.setMinHeight(560);
        stage.show();
    }

    @Override
    public void stop() {
        if (controller != null) {
            controller.shutdown();
        }
    }
}