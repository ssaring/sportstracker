package de.saring.sportstracker.gui.views;

import de.saring.util.data.IdObject;
import javafx.scene.Parent;

/**
 * Interface for all content view controllers for displaying SportsTracker entries (e.g. in a list or a calendar).
 *
 * @author Stefan Saring
 */
public interface EntryViewController {

  /** Enumeration of all available entry view types. */
  enum ViewType {
    CALENDAR,
    ACTIVITY_LIST,
    NOTE_LIST,
    WEIGHT_LIST
  }

  /**
   * Returns the type of this view.
   *
   * @return ViewType
   */
  ViewType getViewType();

  /**
   * Initializes the controller, loads the view content from FXML and set up all the controls. The root node of the
   * loaded view can be accessed via {@link #getRootNode()} afterwards.
   *
   * @param eventHandler event handler for this entry view
   */
  void initAndSetupViewContent(EntryViewEventHandler eventHandler);

  /**
   * Returns the root node of the view content. It needs to be loaded with {@link
   * #initAndSetupViewContent(EntryViewEventHandler)} before.
   *
   * @return root of the view
   */
  Parent getRootNode();

  /** Updates the view after data was modified. */
  void updateView();

  /**
   * This methods returns the number of selected activities.
   *
   * @return number of selected activities
   */
  int getSelectedActivityCount();

  /**
   * This methods returns the list of the currently selected activity ID's.
   *
   * @return array of the selected activity ID's (can be empty)
   */
  long[] getSelectedActivityIDs();

  /**
   * This methods returns the number of selected notes.
   *
   * @return number of selected notes
   */
  int getSelectedNoteCount();

  /**
   * This methods returns the list of the currently selected note ID's.
   *
   * @return array of the selected note ID's (can be empty)
   */
  long[] getSelectedNoteIDs();

  /**
   * This methods returns the number of selected weights.
   *
   * @return number of selected weights
   */
  int getSelectedWeightCount();

  /**
   * This methods returns the list of the currently selected weight ID's.
   *
   * @return array of the selected weight ID's (can be empty)
   */
  long[] getSelectedWeightIDs();

  /**
   * Selects the specified entry (of type Activity, Weight or Note) in this view. Not all views support all entry types
   * (e.g. no Weight entry in Note list). If not supported or the entry is not displayed, this method does nothing.
   *
   * @param entry the entry to select
   */
  void selectEntry(IdObject entry);

  /** Removes the current selection in the page. */
  void removeSelection();

  /** Prints the entries displayed in this view. */
  void print();
}
