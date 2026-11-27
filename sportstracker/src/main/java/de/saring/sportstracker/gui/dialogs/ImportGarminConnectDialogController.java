package de.saring.sportstracker.gui.dialogs;

import com.garmin.fit.Sport;
import de.saring.sportstracker.gui.STContext;
import de.saring.sportstracker.gui.STController;
import de.saring.sportstracker.gui.STDocument;
import de.saring.sportstracker.integration.garminconnect.GarminConnectProvider;
import de.saring.sportstracker.integration.garminconnect.binding.GcActivity;
import de.saring.util.unitcalc.TimeUtils;
import jakarta.inject.Inject;
import java.nio.file.Path;
import java.time.format.DateTimeFormatter;
import java.time.format.FormatStyle;
import java.util.List;
import java.util.Locale;
import java.util.logging.Level;
import java.util.logging.Logger;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.concurrent.Task;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Cursor;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.DialogPane;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.stage.Window;

/// Controller (MVC) class of the Import From Garmin Connect dialog.
///
/// @author Stefan Saring
public class ImportGarminConnectDialogController extends AbstractDialogController {

  private static final Logger LOGGER = Logger.getLogger(ImportGarminConnectDialogController.class.getName());

  private STController controller;
  private GarminConnectProvider garminConnectProvider;
  private Path gcActivitiesDirectory;

  private List<GcActivity> gcActivities;

  @FXML private TableView<GcActivity> tvActivities;
  @FXML private TableColumn<GcActivity, String> tcDateTime;
  @FXML private TableColumn<GcActivity, String> tcSportType;
  @FXML private TableColumn<GcActivity, String> tcDuration;
  @FXML private TableColumn<GcActivity, String> tcName;

  @Inject
  public ImportGarminConnectDialogController(
      final STContext context, STController controller, final STDocument document) {
    super(context);
    this.controller = controller;
    this.garminConnectProvider = document.getGarminConnectProvider();
    this.gcActivitiesDirectory = Path.of(document.getDataDirectory(), "garmin-connect-activities");
  }

  /// Displays the Import dialog for the specified GarminConnect activities.
  ///
  /// @param parent window of the dialog
  /// @param gcActivities list of Garmin Connect activities for import selection
  public void show(final Window parent, final List<GcActivity> gcActivities) {
    this.gcActivities = gcActivities;

    showInfoDialog(
        "/fxml/dialogs/ImportGarminConnectDialog.fxml",
        parent,
        context.getResources().getString("st.dlg.import_garmin_connect.title"));
  }

  @Override
  protected void setupDialogControls() {
    tvActivities.setItems(FXCollections.observableArrayList(gcActivities));

    // setup factories for providing cell values
    tcDateTime.setCellValueFactory(cellData ->
        new SimpleStringProperty(
            cellData
                .getValue()
                .startTimeLocal()
                .format(DateTimeFormatter.ofLocalizedDateTime(FormatStyle.MEDIUM, FormatStyle.SHORT))));
    tcSportType.setCellValueFactory(
        cellData -> new SimpleStringProperty(formatSportTypeName(cellData.getValue().sportTypeId())));
    tcDuration.setCellValueFactory(cellData ->
        new SimpleStringProperty(
            TimeUtils.seconds2TimeString(Double.valueOf(cellData.getValue().duration()).intValue())));
    tcName.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().activityName()));

    // set table resize policy to prevent horizontal scrollbar when a vertical scrollbar is being shown
    tvActivities.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
    tvActivities.setSortPolicy(tableView -> false);
    tvActivities.getColumns().forEach(column -> column.setSortable(false));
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

    // disable 'Import' button if no activity is selected
    buttonImport.disableProperty().bind(tvActivities.getSelectionModel().selectedItemProperty().isNull());

    // set action event filter for this custom button
    // => the event must be consumed, otherwise the dialog will be closed
    buttonImport.addEventFilter(
        ActionEvent.ACTION,
        event -> {
          event.consume();
          onImportActivity(event);
        });

    // invoke 'Import' action on double-click in table rows
    tvActivities.setRowFactory(tableView -> {
      final TableRow<GcActivity> row = new TableRow<>();
      row.setOnMouseClicked(event -> {
        if (event.getClickCount() == 2 && !row.isEmpty()) {
          buttonImport.fire();
        }
      });
      return row;
    });
  }

  /// Action for import of the selected GC activity.
  private void onImportActivity(final ActionEvent event) {
    var activity = tvActivities.getSelectionModel().getSelectedItem();
    new Thread(new ActivityFileDownloadTask(activity)).start();
  }

  /// Converts the sport type name from enum name (e.g. 'ICE_SKATING') to a human-readable format (e.g. 'Ice Skating').
  private static String formatSportTypeName(final int sportTypeId) {
    final String[] words = Sport.getByValue((short) sportTypeId).name().split("_");
    final StringBuilder formattedName = new StringBuilder();
    for (final String word : words) {
      if (formattedName.length() > 0) {
        formattedName.append(' ');
      }
      formattedName.append(word.charAt(0)).append(word.substring(1).toLowerCase(Locale.ROOT));
    }
    return formattedName.toString();
  }

  private void showWaitCursor(boolean waitCursor) {
    getWindow(tvActivities).getScene().setCursor(waitCursor ? Cursor.WAIT : Cursor.DEFAULT);
  }

  /// Task for downloading the activity file from Garmin Connect in background without blocking the UI thread.
  private class ActivityFileDownloadTask extends Task<Path> {
    private GcActivity activity;

    private ActivityFileDownloadTask(GcActivity activity) {
      this.activity = activity;
    }

    @Override
    protected Path call() throws Exception {
      LOGGER.info("Downloading activity file from Garmin Connect for activity ID " + activity.activityId());

      // TODO block window
      showWaitCursor(true);
      return garminConnectProvider.downloadActivityFile(activity, gcActivitiesDirectory);
    }

    @Override
    protected void succeeded() {
      super.succeeded();
      // TODO unblock window
      showWaitCursor(false);

      var activityFile = this.resultNow();
      LOGGER.info("Adding exercise for downloaded activity file '" + activityFile + "'");
      controller.addExerciseForActivityFile(activityFile, activity.activityName());
    }

    @Override
    protected void failed() {
      super.failed();
      // TODO unblock window
      showWaitCursor(false);

      LOGGER.log(
          Level.SEVERE, "Failed to download activity file for activity ID " + activity.activityId(), getException());
      context.showMessageDialog(
          context.getPrimaryStage(),
          Alert.AlertType.ERROR,
          "common.error",
          "st.dlg.import_garmin_connect.error.download_activity_file");
    }
  }
}
