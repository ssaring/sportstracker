package de.saring.sportstracker.gui.views;

import de.saring.sportstracker.data.Activity;
import java.time.LocalDate;
import javafx.event.ActionEvent;

/**
 * Interface for handling all events which are triggered by the entry views, but can't be handled by the entry view
 * controller itself.
 *
 * @author Stefan Saring
 */
public interface EntryViewEventHandler {

  /** Event handler for action "Add new Activity". */
  void onAddActivity(ActionEvent event);

  /** Event handler for action "Add new Note". */
  void onAddNote(ActionEvent event);

  /** Event handler for action "Add new Weight". */
  void onAddWeight(ActionEvent event);

  /**
   * Sets the date to be used when new entries (e.g. activities) will be created. When set to null then the current date
   * will be used instead.
   *
   * @param date the date to be used (the time will be set to 12:00)
   */
  void setDateForNewEntries(LocalDate date);

  /** Event handler for action "Edit selected Entry". */
  void onEditEntry(ActionEvent event);

  /** Event handler for action "Copy selected Entry". */
  void onCopyEntry(ActionEvent event);

  /** Event handler for action "Delete selected Entry". */
  void onDeleteEntry(ActionEvent event);

  /** Event handler for action "Statistics since selected Entry". */
  void onStatisticsSinceEntry(ActionEvent event);

  /**
   * Starts the action for adding a new activity for the specified HRM file (called when a HRM file has been dropped on
   * a day cell in the calendar view). The new activity will contain the data imported from the specified HRM file.
   *
   * @param hrmFilePath the absolute path of the HRM file
   */
  void onAddActivityForDroppedHrmFile(String hrmFilePath);

  /**
   * Assigns the specified HRM filename to the specified activity (called when a HRM file has been dropped on an
   * activity entry in the calendar view). If the activity is null, then a new activity will be created and displayed in
   * the Activity dialog (the HRM data will be imported).
   *
   * @param hrmFilePath the absolute path of the HRM file
   * @param activity the activity on which the file has been dropped
   */
  void onAssignDroppedHrmFileToActivity(String hrmFilePath, Activity activity);

  /**
   * Updates the action status properties and the status bar content according to the current entry selection in the
   * current view. The actions are enabled or disabled depending on the current entry selection, document state and
   * displayed view. The status bar displays a summary of the currently selected entries.
   */
  void updateActionsAndStatusBar();
}
