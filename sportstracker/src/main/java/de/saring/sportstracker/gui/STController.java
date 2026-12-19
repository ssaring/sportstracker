package de.saring.sportstracker.gui;

import de.saring.sportstracker.gui.views.EntryViewEventHandler;
import java.io.IOException;
import java.nio.file.Path;
import javafx.event.ActionEvent;

/**
 * This interface provides all controller (MVC) functionality of the SportsTracker main application window.
 *
 * @author Stefan Saring
 */
public interface STController extends EntryViewEventHandler {

  /** Initializes the main SportsTracker application window (loaded from FXML). */
  void initApplicationWindow() throws IOException;

  /**
   * Loads the SportsTracker user data asynchronously without blocking the UI. After completion the loaded data is
   * displayed in the FX application thread (or showing an error message when failed).
   */
  void loadApplicationData();

  /** Event handler for action "Open HRM file in ActivityViewer". */
  void onOpenHrmFile(ActionEvent event);

  /** Event handler for action "Save changes". */
  void onSave(ActionEvent event);

  /** Event handler for action "Import from Garmin Connect". */
  void onImportFromGarminConnect(ActionEvent event);

  /** Event handler for action "Print current view". */
  void onPrint(ActionEvent event);

  /** Event handler for action "Quit SportsTracker". */
  void onQuit(ActionEvent event);

  /** Event handler for action "View HRM file of selected entry in ActivityViewer". */
  void onViewHrmFile(ActionEvent event);

  /** Event handler for action "Open selected activity in Garmin Connect". */
  void onOpenInGarminConnect(ActionEvent event);

  /** Event handler for action "Edit SportsTracker Preferences". */
  void onPreferences(ActionEvent event);

  /** Event handler for action "Show Calendar View". */
  void onCalendarView(ActionEvent event);

  /** Event handler for action "Show Activity List View". */
  void onActivityListView(ActionEvent event);

  /** Event handler for action "Show Note List View". */
  void onNoteListView(ActionEvent event);

  /** Event handler for action "Show Weight List View". */
  void onWeightListView(ActionEvent event);

  /** Event handler for action "Filter Entries". */
  void onFilterEntries(ActionEvent event);

  /** Event handler for action "Disable Activity Filter". */
  void onFilterDisable(ActionEvent event);

  /** Event handler for action "Edit Sport Types". */
  void onSportTypeEditor(ActionEvent event);

  /** Event handler for action "Calculate Statistics". */
  void onStatistics(ActionEvent event);

  /** Event handler for action "Show Overview Diagram". */
  void onOverviewDiagram(ActionEvent event);

  /** Event handler for action "Equipment Usage". */
  void onEquipmentUsage(ActionEvent event);

  /** Event handler for action "Project Website". */
  void onWebsite(ActionEvent event);

  /** Event handler for action "About SportsTracker". */
  void onAbout(ActionEvent event);

  /**
   * Checks for existing sport types. A message dialog will be displayed when there are no sport types available yet.
   *
   * @return true when there's at least one sport type
   */
  boolean checkForExistingSportTypes();

  /**
   * Checks for existing activities. A message dialog will be displayed when there are no activities available yet.
   *
   * @return true when there's at least one activity
   */
  boolean checkForExistingActivities();

  /** Updates the complete view to show the current application data. */
  void updateView();

  /// Opens the ActivityDialog for adding a new activity imported from the specified activity file (e.g. a FIT file
  /// downloaded from Garmin Connect). If the user does not add the new activity, the specified activity file will be
  /// deleted.
  ///
  /// @param activityFile activity file to be added as a new activity
  /// @param activityName original name of the activity, will be set as activity comment (optional)
  void addActivityForActivityFile(final Path activityFile, String activityName);
}
