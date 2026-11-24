package de.saring.sportstracker.gui.dialogs;

import de.saring.sportstracker.gui.STContext;
import de.saring.sportstracker.integration.garminconnect.binding.GcActivity;
import jakarta.inject.Inject;
import java.util.List;
import javafx.event.ActionEvent;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.DialogPane;
import javafx.stage.Window;

/// Controller (MVC) class of the Import From Garmin Connect dialog.
///
/// @author Stefan Saring
public class ImportGarminConnectDialogController extends AbstractDialogController {

  private List<GcActivity> gcActivities;

  @Inject
  public ImportGarminConnectDialogController(final STContext context) {
    super(context);
  }

  /// Displays the Import dialog for the specified GarminConnect activities.
  ///
  /// @param parent window of the dialog
  /// @param gcActivities list of Garmin Connect activities for import selection
  public void show(final Window parent, final List<GcActivity> gcActivities) {
    this.gcActivities = gcActivities;

    // TODO remove
    gcActivities.forEach(gcActivity -> System.out.println(gcActivity));

    showInfoDialog(
        "/fxml/dialogs/ImportGarminConnectDialog.fxml",
        parent,
        context.getResources().getString("st.dlg.import_garmin_connect.title"));
  }

  @Override
  protected void setupDialogControls() {
    // the controls are read only, so binding and view model is not needed here
    // TODO display table content
    // TODO disable sorting in table
  }

  @Override
  protected void addCustomButtons(final DialogPane dialogPane) {

    // add 'Import' button to button bar
    final ButtonType btImport =
        new ButtonType(
            context.getResources().getString("st.dlg.import_garmin_connect.import.Action.text"),
            ButtonBar.ButtonData.OK_DONE);
    dialogPane.getButtonTypes().add(btImport);
    final Button buttonImport = (Button) dialogPane.lookupButton(btImport);

    // set action event filter for this custom button
    // => the event must be consumed, otherwise the dialog will be closed
    buttonImport.addEventFilter(
        ActionEvent.ACTION,
        event -> {
          event.consume();
          onImportActivity(event);
        });
  }

  /// Action for import of the selected GC activity.
  private void onImportActivity(final ActionEvent event) {
    // TODO
  }
}
