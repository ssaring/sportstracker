package de.saring.sportstracker.gui;

import de.saring.sportstracker.core.ApplicationDataChangeListener;
import de.saring.sportstracker.core.STException;
import de.saring.sportstracker.core.STOptions;
import de.saring.sportstracker.data.Activity;
import de.saring.sportstracker.data.ActivityList;
import de.saring.sportstracker.data.EntryFilter;
import de.saring.sportstracker.data.EntryList;
import de.saring.sportstracker.data.Note;
import de.saring.sportstracker.data.NoteList;
import de.saring.sportstracker.data.SportTypeList;
import de.saring.sportstracker.data.Weight;
import de.saring.sportstracker.data.WeightList;
import de.saring.sportstracker.integration.garminconnect.GarminConnectProvider;
import de.saring.sportstracker.storage.db.DbStorage;
import de.saring.util.data.IdObject;
import de.saring.util.unitcalc.SpeedMode;
import java.util.List;

/**
 * This interface provides all document (MVC) related data and functionality of the SportsTracker application.
 *
 * @author Stefan Saring
 */
public interface STDocument {

  /** Command line parameter for a specific data directory (optional). */
  String PARAMETER_DATA_DIR = "--datadir=";

  // //// BEGIN: Getters and Setters for application data

  SportTypeList getSportTypeList();

  ActivityList getActivityList();

  NoteList getNoteList();

  WeightList getWeightList();

  DbStorage getStorage();

  STOptions getOptions();

  boolean isDirtyData();

  boolean isFilterEnabled();

  void setFilterEnabled(boolean filterEnabled);

  EntryFilter getCurrentFilter();

  void setCurrentFilter(EntryFilter currentFilter);

  String getDataDirectory();

  // //// END: Getters and Setters for application data

  /**
   * Evaluates the passed command line parameters.
   *
   * @param parameters list of specified command line parameters
   */
  void evaluateCommandLineParameters(List<String> parameters);

  /** Loads the application options or creates default options when not available. */
  void loadOptions();

  /** Stores the application options to file. */
  void storeOptions();

  /**
   * This method makes sure that the application data directory exists, otherwise it creates it.
   *
   * @throws STException thrown on problems creating application directory
   */
  void createApplicationDirectory() throws STException;

  /**
   * This method returns the list of activities for display in the GUI. If the filter is enabled, the returned list will
   * contain just the filtered activities, otherwise it will contain all.
   *
   * @return list of Activity objects
   */
  EntryList<Activity> getFilterableActivityList();

  /**
   * This method returns the list of notes for display in the GUI. If the filter is enabled, the returned list will
   * contain just the filtered notes, otherwise it will contain all.
   *
   * @return list of Note objects
   */
  EntryList<Note> getFilterableNoteList();

  /**
   * This method returns the list of weights for display in the GUI. If the filter is enabled, the returned list will
   * contain just the filtered weights, otherwise it will contain all.
   *
   * @return list of Weight objects
   */
  EntryList<Weight> getFilterableWeightList();

  /**
   * This method reads all application data (notes, weights, activities, sport types) from the database storage.
   *
   * @throws STException thrown on read problems
   */
  void readApplicationData() throws STException;

  /**
   * This method stores / commits all application data changes (notes, weights, activities, sport types) in the database
   * storage. All data changes done by the repository classes before were not committed to the database, this is done
   * here.
   *
   * @throws STException thrown on store / commit problems
   */
  void storeApplicationData() throws STException;

  /**
   * Reloads all application data (notes, weights, activities, sport types) from the storage. Needs to be called
   * whenever some application data has been modified by one of the storage repositories. After reload all registered
   * {@link ApplicationDataChangeListener} will be notified.
   *
   * @param changedObject the added / changed object (or null when removed or all objects changed)
   * @throws STException thrown on read problems
   */
  void updateApplicationData(IdObject changedObject) throws STException;

  /**
   * Checks all activities for the existence of the attached activity files (if there is one).
   *
   * @return List of Activity objects, where the specified file is missing
   */
  List<Activity> checkActivityFiles();

  /**
   * Register the specified listener for notification on all application data changes.
   *
   * @param listener the listener to register
   */
  void registerChangeListener(ApplicationDataChangeListener listener);

  /**
   * Returns the speed mode of the specified activities which has to be used for displaying the speed for them (e.g. for
   * a bunch of selected activities). When there are multiple activities with multiple speed modes, then the preferred
   * speed mode will be used.
   *
   * @param activityIds IDs of activities to check
   * @return speed mode to use for them
   */
  SpeedMode getSpeedModeForActivities(final long[] activityIds);

  /**
   * Returns the provider for data from the Garmin Connect user account.
   *
   * @return GarminConnectProvider
   */
  GarminConnectProvider getGarminConnectProvider();
}
