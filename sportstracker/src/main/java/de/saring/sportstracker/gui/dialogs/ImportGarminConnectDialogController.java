package de.saring.sportstracker.gui.dialogs;

import com.garmin.fit.Sport;
import de.saring.sportstracker.core.STException;
import de.saring.sportstracker.data.Exercise;
import de.saring.sportstracker.gui.STContext;
import de.saring.sportstracker.gui.STController;
import de.saring.sportstracker.gui.STDocument;
import de.saring.sportstracker.integration.garminconnect.binding.GcActivity;
import de.saring.util.unitcalc.TimeUtils;
import jakarta.inject.Inject;
import java.nio.file.Path;
import java.time.format.DateTimeFormatter;
import java.time.format.FormatStyle;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Locale;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.stream.Collectors;
import javafx.application.Platform;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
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
  private STDocument document;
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
    this.document = document;
    this.gcActivitiesDirectory = Path.of(document.getDataDirectory(), "garmin-connect-activities");
  }

  /// Displays the Import dialog for the specified GarminConnect activities.
  ///
  /// @param parent window of the dialog
  /// @param gcActivities list of Garmin Connect activities for import selection
  public void show(final Window parent, final List<GcActivity> gcActivities) {
    this.gcActivities = gcActivities;
    removeExistingActivities();

    showInfoDialog(
        "/fxml/dialogs/ImportGarminConnectDialog.fxml",
        parent,
        context.getResources().getString("st.dlg.import_garmin_connect.title"));
  }

  @Override
  protected void setupDialogControls() {
    updateActivityTableRows();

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

  private void updateActivityTableRows() {
    tvActivities.getSelectionModel().clearSelection();
    removeExistingActivities();
    tvActivities.setItems(FXCollections.observableArrayList(gcActivities));
  }

  /// Removes all fetched Garmin activities that already exist in SportsTracker. An activity exists when there's already
  /// an exercise with the same start date and time (compared on hour and minute level).
  private void removeExistingActivities() {
    var setExistingExerciseStartDateTimes =
        document.getExerciseList().stream()
            .map(Exercise::getDateTime)
            .map(dateTime -> dateTime.truncatedTo(ChronoUnit.MINUTES))
            .collect(Collectors.toSet());

    this.gcActivities =
        this.gcActivities.stream()
            .filter(activity -> {
              var activityStartDateTime = activity.startTimeLocal().truncatedTo(ChronoUnit.MINUTES);
              return !setExistingExerciseStartDateTimes.contains(activityStartDateTime);
            })
            .toList();
  }

  /// Action for import of the selected GC activity.
  private void onImportActivity(final ActionEvent event) {
    var activity = tvActivities.getSelectionModel().getSelectedItem();
    LOGGER.info("Downloading activity file from Garmin Connect for activity ID " + activity.activityId());

    showWaitCursor(true);
    try {
      var activityFile = document.getGarminConnectProvider().downloadActivityFile(activity, gcActivitiesDirectory);
      showWaitCursor(false);

      // display Exercise dialog after this UI action was completed to prevent problem of hidden Exercise dialog behind
      // this dialog
      LOGGER.info("Adding exercise for downloaded activity file '" + activityFile + "'");
      Platform.runLater(() -> {
        controller.addExerciseForActivityFile(activityFile, activity.activityName());
        // update table for removing the imported activity (if it was added)
        updateActivityTableRows();
      });
    } catch (STException e) {
      showWaitCursor(false);

      LOGGER.log(Level.SEVERE, "Failed to download activity file for activity ID " + activity.activityId(), e);
      context.showMessageDialog(
          context.getPrimaryStage(),
          Alert.AlertType.ERROR,
          "common.error",
          "st.dlg.import_garmin_connect.error.download_activity_file");
    }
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
}
