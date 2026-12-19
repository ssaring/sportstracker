package de.saring.sportstracker.gui.views.listviews;

import de.saring.sportstracker.core.STOptions;
import de.saring.sportstracker.data.Activity;
import de.saring.sportstracker.data.Activity.IntensityType;
import de.saring.sportstracker.data.SportSubType;
import de.saring.sportstracker.data.SportType;
import de.saring.sportstracker.gui.STContext;
import de.saring.sportstracker.gui.STDocument;
import de.saring.sportstracker.gui.views.ViewPrinter;
import de.saring.util.StringUtils;
import de.saring.util.data.IdObject;
import de.saring.util.gui.javafx.ColorUtils;
import de.saring.util.gui.javafx.FormattedNumberCellFactory;
import de.saring.util.gui.javafx.LocalDateCellFactory;
import de.saring.util.unitcalc.SpeedMode;
import de.saring.util.unitcalc.TimeUtils;
import jakarta.inject.Inject;
import jakarta.inject.Singleton;
import java.time.LocalDateTime;
import java.util.List;
import javafx.beans.property.SimpleObjectProperty;
import javafx.fxml.FXML;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.util.Callback;

/**
 * Controller class of the Activity List View, which displays all the user activities (or a filtered list) in a table
 * view.
 *
 * @author Stefan Saring
 */
@Singleton
public class ActivityListViewController extends AbstractListViewController<Activity> {

  @FXML private TableView<Activity> tvActivities;

  @FXML private TableColumn<Activity, LocalDateTime> tcDate;
  @FXML private TableColumn<Activity, Object> tcSportType;
  @FXML private TableColumn<Activity, Object> tcSportSubtype;
  @FXML private TableColumn<Activity, Number> tcDuration;
  @FXML private TableColumn<Activity, Activity.IntensityType> tcIntensity;
  @FXML private TableColumn<Activity, Number> tcDistance;
  @FXML private TableColumn<Activity, SpeedInfo> tcAvgSpeed;
  @FXML private TableColumn<Activity, Number> tcAvgHeartrate;
  @FXML private TableColumn<Activity, Number> tcAscent;
  @FXML private TableColumn<Activity, Number> tcDescent;
  @FXML private TableColumn<Activity, Number> tcEnergy;
  @FXML private TableColumn<Activity, Object> tcEquipment;
  @FXML private TableColumn<Activity, Object> tcComment;

  /**
   * Standard c'tor for dependency injection.
   *
   * @param context the SportsTracker UI context
   * @param document the SportsTracker document / model
   * @param viewPrinter the printer of the SportsTracker views
   */
  @Inject
  public ActivityListViewController(final STContext context, final STDocument document, final ViewPrinter viewPrinter) {
    super(context, document, viewPrinter);
  }

  @Override
  public ViewType getViewType() {
    return ViewType.ACTIVITY_LIST;
  }

  @Override
  public int getSelectedActivityCount() {
    return getSelectedEntryCount();
  }

  @Override
  public long[] getSelectedActivityIDs() {
    return getSelectedEntryIDs();
  }

  @Override
  public void selectEntry(final IdObject entry) {
    if (entry != null && entry instanceof Activity activity) {
      selectAndScrollToEntry(activity);
    }
  }

  @Override
  protected String getFxmlFilename() {
    return "/fxml/views/ActivityListView.fxml";
  }

  @Override
  protected TableView<Activity> getTableView() {
    return tvActivities;
  }

  @Override
  protected void setupTableColumns() {

    // setup factories for providing cell values
    tcDate.setCellValueFactory(new PropertyValueFactory<>("dateTime"));
    tcSportType.setCellValueFactory(cellData -> {
      final SportType sportType = cellData.getValue().getSportType();
      return new SimpleObjectProperty<>(sportType == null ? null : sportType.getName());
    });
    tcSportSubtype.setCellValueFactory(cellData -> {
      final SportSubType sportSubType = cellData.getValue().getSportSubType();
      return new SimpleObjectProperty<>(sportSubType == null ? null : sportSubType.getName());
    });
    tcDuration.setCellValueFactory(new PropertyValueFactory<>("duration"));
    tcIntensity.setCellValueFactory(new PropertyValueFactory<>("intensity"));
    tcDistance.setCellValueFactory(new PropertyValueFactory<>("distance"));
    tcAvgSpeed.setCellValueFactory(cellData -> {
      final Activity activity = cellData.getValue();
      return new SimpleObjectProperty<>(
          activity == null ? null : new SpeedInfo(activity.getAvgSpeed(), activity.getSportType().getSpeedMode()));
    });
    tcAvgHeartrate.setCellValueFactory(new PropertyValueFactory<>("avgHeartRate"));
    tcAscent.setCellValueFactory(new PropertyValueFactory<>("ascent"));
    tcDescent.setCellValueFactory(new PropertyValueFactory<>("descent"));
    tcEnergy.setCellValueFactory(new PropertyValueFactory<>("calories"));
    tcEquipment.setCellValueFactory(cellData ->
        new SimpleObjectProperty<>( //
            cellData.getValue().getEquipment() == null ? null : cellData.getValue().getEquipment().getName()));
    tcComment.setCellValueFactory(cellData ->
        new SimpleObjectProperty<>( //
            StringUtils.getFirstLineOfText(cellData.getValue().getComment())));

    // setup custom factories for displaying cells
    tcDate.setCellFactory(new LocalDateCellFactory<>());
    tcDuration.setCellFactory(
        new FormattedNumberCellFactory<>(
            value -> //
            value == null ? null : TimeUtils.seconds2TimeString(value.intValue())));
    tcIntensity.setCellFactory(new IntensityCellFactory());
    tcDistance.setCellFactory(
        new FormattedNumberCellFactory<>(
            value -> //
            value == null ? null : getContext().getFormatUtils().distanceToString(value.doubleValue(), 3)));
    tcAvgSpeed.setCellFactory(new SpeedCellFactory());
    tcAvgHeartrate.setCellFactory(
        new FormattedNumberCellFactory<>(
            value -> //
            value == null ? null : getContext().getFormatUtils().heartRateToString(value.intValue())));
    tcAscent.setCellFactory(
        new FormattedNumberCellFactory<>(
            value -> //
            value == null ? null : getContext().getFormatUtils().heightToString(value.intValue())));
    tcDescent.setCellFactory(
        new FormattedNumberCellFactory<>(
            value -> //
            value == null ? null : getContext().getFormatUtils().heightToString(value.intValue())));
    tcEnergy.setCellFactory(
        new FormattedNumberCellFactory<>(
            value -> //
            value == null ? null : getContext().getFormatUtils().caloriesToString(value.intValue())));

    // set initial visibility of optional columns as configured in preferences
    final STOptions options = getDocument().getOptions();
    tcAvgHeartrate.setVisible(options.isListViewShowAvgHeartrate());
    tcAscent.setVisible(options.isListViewShowAscent());
    tcDescent.setVisible(options.isListViewShowDescent());
    tcEnergy.setVisible(options.isListViewShowEnergy());
    tcEquipment.setVisible(options.isListViewShowEquipment());
    tcComment.setVisible(options.isListViewShowComment());
  }

  @SuppressWarnings("unchecked")
  @Override
  protected void setupDefaultSorting() {
    // default sort order is by date descending
    tcDate.setSortType(TableColumn.SortType.DESCENDING);
    tvActivities.getSortOrder().addAll(tcDate);
  }

  @Override
  protected List<Activity> getTableEntries() {
    return getDocument().getFilterableActivityList().stream().toList();
  }

  @Override
  protected void updateTableRowColor(final TableRow<Activity> tableRow) {

    // use text color of sport type for the table row (or white when the row is selected and the table is focused)
    // => tableRow.setTextFill() does not work here, color must be set by a CSS style
    final Activity activity = tableRow.getItem();
    if (activity != null) {
      final boolean useDefaultColor = tableRow.isSelected() && tvActivities.isFocused();
      final String color = useDefaultColor ? "white" : ColorUtils.toRGBCode(activity.getSportType().getColor());
      tableRow.setStyle("-fx-text-background-color: " + color + ";");
    }
  }

  /**
   * TableColumn cell factory implementation for displaying the activity intensity name as localized text inside table
   * cells.
   */
  private class IntensityCellFactory
      implements Callback<TableColumn<Activity, IntensityType>, TableCell<Activity, IntensityType>> {

    @Override
    public TableCell<Activity, IntensityType> call(final TableColumn<Activity, IntensityType> column) {
      return new TableCell<>() {

        @Override
        protected void updateItem(final IntensityType value, final boolean empty) {
          super.updateItem(value, empty);

          String text = empty || value == null ? null : getContext().getResources().getString(value.getResourceKey());
          setText(text);
        }
      };
    }
  }

  /** TableColumn cell factory implementation for displaying the speed values by using the appropriate speed modes. */
  private class SpeedCellFactory implements Callback<TableColumn<Activity, SpeedInfo>, TableCell<Activity, SpeedInfo>> {

    @Override
    public TableCell<Activity, SpeedInfo> call(final TableColumn<Activity, SpeedInfo> column) {
      return new TableCell<>() {

        @Override
        protected void updateItem(final SpeedInfo speedInfo, final boolean empty) {
          super.updateItem(speedInfo, empty);

          String text =
              empty || speedInfo == null
                  ? null
                  : getContext().getFormatUtils().speedToString(speedInfo.speedValue, 2, speedInfo.speedMode);
          setText(text);
        }
      };
    }
  }

  /** Container class for storing both the speed value and the speed mode (for displaying) in one table column. */
  private static class SpeedInfo implements Comparable<SpeedInfo> {
    final double speedValue;
    final SpeedMode speedMode;

    public SpeedInfo(double speedValue, SpeedMode speedMode) {
      this.speedValue = speedValue;
      this.speedMode = speedMode;
    }

    @Override
    public int compareTo(SpeedInfo other) {
      return Double.compare(this.speedValue, other.speedValue);
    }
  }
}
