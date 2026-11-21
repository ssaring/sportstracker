import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Cursor;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

/// Demo app for repoducing the problem of the not displayed WAIT cursor on macOS.<br>
/// Used for bug reporting to Java Bug System (JBS) on 21.11.2026.
public class CursorTest extends Application {

  @Override
  public void start(final Stage stage) {
    final Button waitButton = new Button("Show Wait cursor");
    final Button crosshairButton = new Button("Show Crosshair cursor");
    final Button defaultButton = new Button("Show Default cursor");

    final VBox root = new VBox(10, waitButton, crosshairButton, defaultButton);
    root.setPadding(new Insets(10));

    final Scene scene = new Scene(root);
    waitButton.setOnAction(event -> scene.setCursor(Cursor.WAIT));
    crosshairButton.setOnAction(event -> scene.setCursor(Cursor.CROSSHAIR));
    defaultButton.setOnAction(event -> scene.setCursor(Cursor.DEFAULT));

    stage.setTitle("Cursor Test");
    stage.setScene(scene);
    stage.show();
  }

  public static void main(final String[] args) {
    launch(args);
  }
}
