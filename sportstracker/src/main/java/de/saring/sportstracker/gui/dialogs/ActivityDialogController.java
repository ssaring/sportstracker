package de.saring.sportstracker.gui.dialogs;

import de.saring.activityviewer.data.AVActivity;
import de.saring.activityviewer.parser.ActivityParser;
import de.saring.activityviewer.parser.ActivityParserFactory;
import de.saring.sportstracker.core.STException;
import de.saring.sportstracker.data.Activity;
import de.saring.sportstracker.data.Activity.IntensityType;
import de.saring.sportstracker.data.Equipment;
import de.saring.sportstracker.data.SportSubType;
import de.saring.sportstracker.data.SportType;
import de.saring.sportstracker.gui.STContext;
import de.saring.sportstracker.gui.STDocument;
import de.saring.util.StringUtils;
import de.saring.util.ValidationUtils;
import de.saring.util.gui.javafx.FxWorkarounds;
import de.saring.util.gui.javafx.NameableStringConverter;
import de.saring.util.gui.javafx.TimeInSecondsToStringConverter;
import de.saring.util.gui.javafx.TimeToStringConverter;
import de.saring.util.unitcalc.ConvertUtils;
import de.saring.util.unitcalc.SpeedMode;
import de.saring.util.unitcalc.UnitSystem;
import jakarta.inject.Inject;
import java.io.File;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;
import java.util.logging.Level;
import java.util.logging.Logger;
import javafx.application.Platform;
import javafx.beans.binding.Bindings;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Window;
import javafx.util.StringConverter;
import javafx.util.converter.NumberStringConverter;
import org.controlsfx.validation.ValidationResult;
import org.controlsfx.validation.Validator;

/**
 * Controller (MVC) class of the Activity dialog for editing / adding Activity entries.
 *
 * @author Stefan Saring
 */
public class ActivityDialogController extends AbstractDialogController {

  private static final Logger LOGGER = Logger.getLogger(ActivityDialogController.class.getName());

  private final STDocument document;
  private final DialogProvider dialogProvider;

  @FXML private DatePicker dpDate;

  @FXML private TextField tfTime;

  @FXML private ChoiceBox<SportType> cbSportType;

  @FXML private ChoiceBox<SportSubType> cbSportSubtype;

  @FXML private ChoiceBox<IntensityType> cbIntensity;

  @FXML private ChoiceBox<Equipment> cbEquipment;

  @FXML private TextField tfDistance;

  @FXML private TextField tfAvgSpeed;

  @FXML private TextField tfDuration;

  @FXML private RadioButton rbAutoCalcDistance;

  @FXML private RadioButton rbAutoCalcAvgSpeed;

  @FXML private RadioButton rbAutoCalcDuration;

  @FXML private TextField tfAscent;

  @FXML private TextField tfDescent;

  @FXML private TextField tfAvgHeartrate;

  @FXML private TextField tfCalories;

  @FXML private TextField tfHrmFile;

  @FXML private TextArea taComment;

  @FXML private Label laDistance;

  @FXML private Label laAvgSpeed;

  @FXML private Label laAscent;

  @FXML private Label laDescent;

  @FXML private Button btViewHrmFile;

  @FXML private Button btImportHrmFile;

  /** ViewModel of the edited Activity. */
  private ActivityViewModel activityViewModel;

  /** Flag whether the HRM file specified in the passed activity needs to be imported when starting the dialog. */
  private boolean importHrmFileOnStart = false;

  /** Equipment for selection "none", same for all sport types. */
  private final Equipment equipmentNone;

  /**
   * Index of the previous similar activity in the activity list from which the last comment has been copied. It's null
   * when it was not used yet.
   */
  private Integer previousActivityIndex = null;

  /**
   * Standard c'tor for dependency injection.
   *
   * @param context the SportsTracker UI context
   * @param document the SportsTracker model/document
   * @param dialogProvider provider for the dialogs
   */
  @Inject
  public ActivityDialogController(
      final STContext context, final STDocument document, final DialogProvider dialogProvider) {
    super(context);
    this.document = document;
    this.dialogProvider = dialogProvider;

    equipmentNone = new Equipment(Long.MAX_VALUE);
    equipmentNone.setName(context.getResources().getString("st.dlg.activity.equipment.none.text"));
  }

  /**
   * Displays the Activity dialog for the passed Activity instance.
   *
   * @param parent parent window of the dialog
   * @param activity Activity to be edited
   * @param importHrmFileOnStart flag for importing the HRM file specified in the activity (e.g. when dropping activity
   *     files to main window)
   */
  public void show(final Window parent, final Activity activity, boolean importHrmFileOnStart) {
    this.activityViewModel =
        new ActivityViewModel(activity, context.getFormatUtils(), document.getOptions().getPreferredSpeedMode());
    this.importHrmFileOnStart = importHrmFileOnStart;

    // if no equipment is specified for activity => use dummy equipment "none"
    if (activityViewModel.equipment.get() == null) {
      activityViewModel.equipment.set(equipmentNone);
    }

    final String dlgTitleKey = activity.getId() == null ? "st.dlg.activity.title.add" : "st.dlg.activity.title";
    final String dlgTitle = context.getResources().getString(dlgTitleKey);

    showEditDialog("/fxml/dialogs/ActivityDialog.fxml", parent, dlgTitle);
  }

  @Override
  protected void setupDialogControls() {

    // insert unit names in input labels with placeholders
    laDistance.setText(String.format(laDistance.getText(), context.getFormatUtils().getDistanceUnitName()));
    laAvgSpeed.setText(
        String.format(
            laAvgSpeed.getText(),
            context.getFormatUtils().getSpeedUnitName(document.getOptions().getPreferredSpeedMode())));
    laAscent.setText(String.format(laAscent.getText(), context.getFormatUtils().getAltitudeUnitName()));
    laDescent.setText(String.format(laDescent.getText(), context.getFormatUtils().getAltitudeUnitName()));

    setupChoiceBoxes();
    fillSportTypeDependentControls();

    setupBinding();
    // due to a ControlsFX bug the validation setup must be executed after the dialog has been shown
    Platform.runLater(this::setupValidation);
    setupAutoCalculation();

    FxWorkarounds.fixDatePickerTextEntry(dpDate);

    // enable View and Import HRM buttons only when an HRM file is specified
    btViewHrmFile.disableProperty().bind(Bindings.isEmpty(tfHrmFile.textProperty()));
    btImportHrmFile.disableProperty().bind(Bindings.isEmpty(tfHrmFile.textProperty()));

    // don't display value '0' for optional inputs when no data available (IntegerProperty can't handle null values)
    if (activityViewModel.ascent.get() == 0) {
      tfAscent.setText("");
    }
    if (activityViewModel.descent.get() == 0) {
      tfDescent.setText("");
    }
    if (activityViewModel.avgHeartRate.get() == 0) {
      tfAvgHeartrate.setText("");
    }
    if (activityViewModel.calories.get() == 0) {
      tfCalories.setText("");
    }

    // import HRM file when requested at dialog startup
    if (importHrmFileOnStart && StringUtils.getTrimmedTextOrNull(activityViewModel.hrmFile.get()) != null) {
      Platform.runLater(() -> onImportHrmFile(null));
    }
  }

  @Override
  protected boolean validateAndStore() {
    Activity newActivity = activityViewModel.getActivity();

    if (!checkForNoEquipmentSelection(newActivity)) {
      return false;
    }

    // store the new Activity, no further validation needed
    try {
      if (newActivity.getId() == null) {
        newActivity = document.getStorage().getActivityRepository().create(newActivity);
      } else {
        document.getStorage().getActivityRepository().update(newActivity);
      }
      document.updateApplicationData(newActivity);
      return true;
    } catch (STException e) {
      LOGGER.log(Level.SEVERE, "Failed to store Activity '" + newActivity.getId() + "'!", e);
      return false;
    }
  }

  private boolean checkForNoEquipmentSelection(Activity activity) {
    if (equipmentNone.equals(activity.getEquipment())) {

      // when there are equipments for the selected sport type => ask user whether he wants to store without
      if (activity.getSportType().getEquipmentList().size() > 0) {
        final Optional<ButtonType> resultNoEquipment =
            context.showConfirmationDialog(getWindow(cbEquipment), "common.info", "st.dlg.activity.info.no_equipment");
        if (!resultNoEquipment.isPresent() || resultNoEquipment.get() != ButtonType.OK) {
          return false;
        }
      }

      // remove the "none" dummy selection when the user wants to store without equipment
      activity.setEquipment(null);
    }
    return true;
  }

  /** Setup of the binding between view model and the UI controls. */
  private void setupBinding() {

    dpDate.valueProperty().bindBidirectional(activityViewModel.date);

    // use comment formatter for time values => makes sure that the value is also valid
    final TextFormatter<LocalTime> timeTextFormatter = new TextFormatter<>(new TimeToStringConverter());
    timeTextFormatter.valueProperty().bindBidirectional(activityViewModel.time);
    tfTime.setTextFormatter(timeTextFormatter);

    cbSportType.valueProperty().bindBidirectional(activityViewModel.sportType);
    cbSportSubtype.valueProperty().bindBidirectional(activityViewModel.sportSubType);
    cbIntensity.valueProperty().bindBidirectional(activityViewModel.intensity);
    tfDistance.textProperty().bindBidirectional(activityViewModel.distance, new NumberStringConverter());
    tfAvgSpeed.textProperty().bindBidirectional(activityViewModel.avgSpeed);
    tfDuration.textProperty().bindBidirectional(activityViewModel.duration, new TimeInSecondsToStringConverter());

    tfAscent.textProperty().bindBidirectional(activityViewModel.ascent, new NumberStringConverter());
    tfDescent.textProperty().bindBidirectional(activityViewModel.descent, new NumberStringConverter());
    tfAvgHeartrate.textProperty().bindBidirectional(activityViewModel.avgHeartRate, new NumberStringConverter());
    tfCalories.textProperty().bindBidirectional(activityViewModel.calories, new NumberStringConverter());
    cbEquipment.valueProperty().bindBidirectional(activityViewModel.equipment);
    tfHrmFile.textProperty().bindBidirectional(activityViewModel.hrmFile);
    taComment.textProperty().bindBidirectional(activityViewModel.comment);
  }

  /** Setup of the validation of the UI controls. */
  private void setupValidation() {

    validationSupport.registerValidator(
        dpDate, //
        Validator.createEmptyValidator(context.getResources().getString("st.dlg.activity.error.date")));
    validationSupport.registerValidator(
        tfTime, //
        Validator.createEmptyValidator(context.getResources().getString("st.dlg.activity.error.time")));
    validationSupport.registerValidator(
        cbSportType, //
        Validator.createEmptyValidator(context.getResources().getString("st.dlg.activity.error.no_sport_type")));
    validationSupport.registerValidator(
        cbSportSubtype, //
        Validator.createEmptyValidator(context.getResources().getString("st.dlg.activity.error.no_sport_subtype")));
    validationSupport.registerValidator(
        cbIntensity, //
        Validator.createEmptyValidator(context.getResources().getString("st.dlg.activity.error.no_intensity")));

    validationSupport.registerValidator(
        tfDistance,
        true,
        (Control control, String newValue) ->
            ValidationResult.fromErrorIf(
                tfDistance,
                context.getResources().getString("st.dlg.activity.error.distance"),
                !ValidationUtils.isValueDoubleBetween(
                    newValue, activityViewModel.sportTypeRecordDistance.get() ? 0.001f : 0, Float.MAX_VALUE)));
    validationSupport.registerValidator(
        tfAvgSpeed,
        true,
        (Control control, String newValue) ->
            ValidationResult.fromErrorIf(
                tfAvgSpeed,
                context.getResources().getString("st.dlg.activity.error.avg_speed"),
                !ValidationUtils.isValueSpeed(
                    newValue, activityViewModel.getSpeedConverter(), activityViewModel.sportTypeRecordDistance.get())));
    validationSupport.registerValidator(
        tfDuration,
        true,
        (Control control, String newValue) ->
            ValidationResult.fromErrorIf(
                tfDuration,
                context.getResources().getString("st.dlg.activity.error.duration"),
                !ValidationUtils.isValueTimeInSecondsBetween(newValue, 1, Integer.MAX_VALUE)));

    validationSupport.registerValidator(
        tfAscent,
        false,
        (Control control, String newValue) ->
            ValidationResult.fromErrorIf(
                tfAscent,
                context.getResources().getString("st.dlg.activity.error.ascent"),
                !ValidationUtils.isOptionalValueIntegerBetween(newValue, 0, Integer.MAX_VALUE)));
    validationSupport.registerValidator(
        tfDescent,
        false,
        (Control control, String newValue) ->
            ValidationResult.fromErrorIf(
                tfDescent,
                context.getResources().getString("st.dlg.activity.error.descent"),
                !ValidationUtils.isOptionalValueIntegerBetween(newValue, 0, Integer.MAX_VALUE)));
    validationSupport.registerValidator(
        tfAvgHeartrate,
        false,
        (Control control, String newValue) ->
            ValidationResult.fromErrorIf(
                tfAvgHeartrate,
                context.getResources().getString("st.dlg.activity.error.avg_heartrate"),
                !ValidationUtils.isOptionalValueIntegerBetween(newValue, 0, 299)));
    validationSupport.registerValidator(
        tfCalories,
        false,
        (Control control, String newValue) ->
            ValidationResult.fromErrorIf(
                tfCalories,
                context.getResources().getString("st.dlg.activity.error.calories"),
                !ValidationUtils.isOptionalValueIntegerBetween(newValue, 0, Integer.MAX_VALUE)));
  }

  /**
   * Initializes all ChoiceBoxes by defining the String converters. ChoiceBoxes with fixed values (SportType, Intensity)
   * will be filled with possible values.
   */
  private void setupChoiceBoxes() {

    cbSportType.setConverter(new NameableStringConverter<>());
    cbSportSubtype.setConverter(new NameableStringConverter<>());
    cbEquipment.setConverter(new NameableStringConverter<>());

    document.getSportTypeList().forEach(sportType -> cbSportType.getItems().add(sportType));

    cbIntensity.setConverter(new IntensityToStringConverter());
    cbIntensity.getItems().addAll(List.of(IntensityType.values()));

    // update the sport type dependent controls on each sport type selection change
    cbSportType.addEventHandler(ActionEvent.ACTION, event -> fillSportTypeDependentControls());

    // reset the previous activity index for copying the comment on sport type / subtype changes
    cbSportSubtype.addEventHandler(ActionEvent.ACTION, event -> previousActivityIndex = null);
  }

  /** Fills all controls (choice boxes and labels) with values dependent on the selected sport type. */
  private void fillSportTypeDependentControls() {
    cbSportSubtype.getItems().clear();
    cbEquipment.getItems().clear();
    cbEquipment.getItems().add(equipmentNone);

    final SportType selectedSportType = cbSportType.getValue();
    if (selectedSportType != null) {

      selectedSportType.getSportSubTypeList().forEach(sportSubType -> cbSportSubtype.getItems().add(sportSubType));

      // add all active equipments or if the equipment is set in the activity (even if notInUse has been set)
      Equipment selectedEquipment = activityViewModel.equipment.get();
      cbEquipment
          .getItems()
          .addAll(
              selectedSportType.getEquipmentList().stream()
                  .filter(equipment -> !equipment.isNotInUse() || equipment.equals(selectedEquipment))
                  .toList());

      // label for average speed needs to show the unit for the sport types speed mode
      laAvgSpeed.setText(
          context
              .getResources()
              .getString(
                  "st.dlg.activity.avg_speed.text",
                  context.getFormatUtils().getSpeedUnitName(selectedSportType.getSpeedMode())));
    }

    // select equipment "none" when activity contains no equipment
    if (activityViewModel.equipment.get() == null) {
      activityViewModel.equipment.set(equipmentNone);
    }

    // disable equipment choice box when no sport type selected
    cbEquipment.setDisable(selectedSportType == null);
  }

  /**
   * Setup of the automatic calculation of distance, avg speed or duration depending on the user preferences. The
   * selected auto calculation textfield will get disabled. The user can also select another field for auto calculation.
   * <br>
   * The automatic calculation selection will be disabled when the current sport type does not record the distance.
   */
  private void setupAutoCalculation() {

    // disable the textfields for distance and avg speed when the value is calculated automatically
    // or when the current sport type does not record the distance
    tfDistance
        .disableProperty()
        .bind(Bindings.or(rbAutoCalcDistance.selectedProperty(), activityViewModel.sportTypeRecordDistance.not()));
    tfAvgSpeed
        .disableProperty()
        .bind(Bindings.or(rbAutoCalcAvgSpeed.selectedProperty(), activityViewModel.sportTypeRecordDistance.not()));

    // disable the textfield for duration when the value is calculated automatically
    // and when the current sport type records the distance
    tfDuration
        .disableProperty()
        .bind(Bindings.and(rbAutoCalcDuration.selectedProperty(), activityViewModel.sportTypeRecordDistance));

    rbAutoCalcDistance.selectedProperty().bindBidirectional(activityViewModel.autoCalcDistance);
    rbAutoCalcAvgSpeed.selectedProperty().bindBidirectional(activityViewModel.autoCalcAvgSpeed);
    rbAutoCalcDuration.selectedProperty().bindBidirectional(activityViewModel.autoCalcDuration);

    // disable automatic calculation radioboxes when the current sport type does not record the distance
    rbAutoCalcDistance.disableProperty().bind(activityViewModel.sportTypeRecordDistance.not());
    rbAutoCalcAvgSpeed.disableProperty().bind(activityViewModel.sportTypeRecordDistance.not());
    rbAutoCalcDuration.disableProperty().bind(activityViewModel.sportTypeRecordDistance.not());

    // set initial automatic calculation type from preferences
    switch (document.getOptions().getDefaultAutoCalcuation()) {
      case Distance:
        activityViewModel.autoCalcDistance.set(true);
        break;
      case AvgSpeed:
        activityViewModel.autoCalcAvgSpeed.set(true);
        break;
      default:
        activityViewModel.autoCalcDuration.set(true);
    }
  }

  /** Action handler for selecting an HRM activity file in the FileChooser. */
  @FXML
  private void onBrowseHrmFile(final ActionEvent event) {

    // do we have an initial HRM file for the dialog?
    final String hrmFile = StringUtils.getTrimmedTextOrNull(activityViewModel.hrmFile.get());

    // show file open dialog and display selected filename
    final File selectedFile =
        dialogProvider.prHRMFileOpenDialog.get().selectHRMFile(getWindow(tfHrmFile), document.getOptions(), hrmFile);
    if (selectedFile != null) {
      activityViewModel.hrmFile.set(selectedFile.getAbsolutePath());
    }
  }

  /**
   * Action handler for viewing the selected HRM. It starts the ActivityViewer sub-application, which parses the HRM
   * file and displays the data.
   */
  @FXML
  private void onViewHrmFile(final ActionEvent event) {

    final String hrmFile = StringUtils.getTrimmedTextOrNull(activityViewModel.hrmFile.getValue());
    if (hrmFile != null) {

      final SportType selectedSportType = activityViewModel.sportType.get();
      final SpeedMode speedMode =
          selectedSportType == null ? document.getOptions().getPreferredSpeedMode() : selectedSportType.getSpeedMode();
      dialogProvider.prActivityViewer.get().showActivity(hrmFile, context.getPrimaryStage(), true, speedMode);
    }
  }

  /** Action handler for importing the activity data from the selected HRM file. */
  @FXML
  private void onImportHrmFile(final ActionEvent event) {

    final String hrmFile = StringUtils.getTrimmedTextOrNull(activityViewModel.hrmFile.get());
    if (hrmFile == null) {
      return;
    }

    // parse activity file
    AVActivity evActivity = null;
    try {
      ActivityParser parser = ActivityParserFactory.INSTANCE.getParser(hrmFile);
      evActivity = parser.parseActivity(hrmFile);
    } catch (Exception e) {
      LOGGER.log(Level.SEVERE, "Failed to parse activity file!", e);
      context.showMessageDialog(
          getWindow(tfHrmFile), Alert.AlertType.ERROR, "common.error", "st.dlg.activity.error.import_console", hrmFile);
      return;
    }

    // fill dialog widgets with values from parsed HRM activity
    mapFitToStSportTypes(evActivity);
    final LocalDateTime pvActivityDateTime = evActivity.getDateTime();
    if (pvActivityDateTime != null) {
      activityViewModel.date.setValue(pvActivityDateTime.toLocalDate());
      activityViewModel.time.set(pvActivityDateTime.toLocalTime());
    }

    activityViewModel.avgHeartRate.setValue(evActivity.getHeartRateAVG());
    activityViewModel.calories.setValue(evActivity.getEnergy());

    if (evActivity.getDuration() != null) {
      int importedDuration = evActivity.getDuration() / 10;

      // fill speed-related values if available and recorded for the selected sport type,
      // otherwise import just the duration
      boolean isSpeedDataContained = evActivity.getSpeed() != null && evActivity.getSpeed().getDistance() > 0;
      if (activityViewModel.sportTypeRecordDistance.get() && isSpeedDataContained) {
        activityViewModel.setAutoCalcFields(
            evActivity.getSpeed().getDistance() / 1000f, evActivity.getSpeed().getSpeedAvg(), importedDuration);
      } else {
        activityViewModel.distance.set(0f);
        activityViewModel.setAvgSpeedDoubleValue(0f);
        activityViewModel.duration.set(importedDuration);
      }
    } else {
      activityViewModel.distance.set(0f);
      activityViewModel.setAvgSpeedDoubleValue(0f);
      activityViewModel.duration.set(0);
    }

    // fill ascent- and descent-related values
    if (evActivity.getAltitude() != null) {
      activityViewModel.ascent.set(evActivity.getAltitude().getAscent());
      activityViewModel.descent.set(evActivity.getAltitude().getDescent());

      if (document.getOptions().getUnitSystem() == UnitSystem.ENGLISH) {
        activityViewModel.ascent.set(ConvertUtils.convertMeter2Feet(activityViewModel.ascent.get()));
        activityViewModel.descent.set(ConvertUtils.convertMeter2Feet(activityViewModel.descent.get()));
      }
    }
  }

  /**
   * Maps the optional Garmin FIT sport types and subtypes to the SportsTracker equivalents and selects them in the
   * choice-boxes.
   *
   * @param evActivity activity
   */
  private void mapFitToStSportTypes(AVActivity evActivity) {
    if (evActivity.getSportTypeFit() != null) {

      var sportTypeFit = evActivity.getSportTypeFit();
      var fitSportTypeId = sportTypeFit.getSportTypeId();

      var oMappedSportType =
          cbSportType.getItems().stream()
              .filter(sportType -> sportType.getFitId() != null)
              .filter(sportType -> sportType.getFitId().shortValue() == fitSportTypeId)
              .findFirst();

      if (oMappedSportType.isPresent()) {
        cbSportType.getSelectionModel().select(oMappedSportType.get());

        var fitSportSubTypeId = sportTypeFit.getSportSubTypeId();
        if (fitSportSubTypeId != null) {
          cbSportSubtype.getItems().stream()
              .filter(subType -> subType.getFitId() != null)
              .filter(subType -> subType.getFitId().equals(fitSportSubTypeId))
              .limit(1)
              .forEach(subType -> cbSportSubtype.getSelectionModel().select(subType));
        }
      }
    }
  }

  /** Action handler for copying the comment from the previous similar activity. */
  @FXML
  private void onCopyComment(final ActionEvent event) {

    // get selected sport type and subtype (must be selected)
    final SportType selectedSportType = activityViewModel.sportType.get();
    final SportSubType selectedSportSubType = activityViewModel.sportSubType.get();

    if (selectedSportType == null || selectedSportSubType == null) {
      context.showMessageDialog(
          getWindow(taComment), Alert.AlertType.ERROR, "common.error", "st.dlg.activity.error.no_sport_and_subtype");
      return;
    }

    // find the start index for searching the previous activity when not done yet
    // => get index of current activity or use the last index when not found
    if (previousActivityIndex == null) {
      int indexCurrentActivity = document.getActivityList().indexOf(activityViewModel.getActivity());
      if (indexCurrentActivity == -1) {
        indexCurrentActivity = document.getActivityList().size();
      }
      previousActivityIndex = indexCurrentActivity;
    }

    // check all activities before the previous activity
    int currentSearchIndex = previousActivityIndex - 1;
    while (currentSearchIndex >= 0) {

      Activity tempActivity = document.getActivityList().getAt(currentSearchIndex);

      // has the current checked activity the same sport type and subtype?
      if ((tempActivity.getSportType().getId() == selectedSportType.getId())
          && (tempActivity.getSportSubType().getId() == selectedSportSubType.getId())) {

        // the current checked activity is similar => copy comment when there is one
        if (tempActivity.getComment() != null && tempActivity.getComment().length() > 0) {
          activityViewModel.comment.set(tempActivity.getComment());
          previousActivityIndex = currentSearchIndex;
          return;
        }
      }
      currentSearchIndex--;
    }

    // nothing found => delete previous index, so searching will start from the end again
    previousActivityIndex = null;
    context.showMessageDialog(
        getWindow(taComment), Alert.AlertType.INFORMATION, "common.info", "st.dlg.activity.error.no_previous_activity");
  }

  /** Custom JavaFX StringConverter class for converting a activity intensity to a localized string. */
  public class IntensityToStringConverter extends StringConverter<IntensityType> {

    @Override
    public String toString(final IntensityType iValue) {
      return iValue == null ? "" : context.getResources().getString(iValue.getResourceKey());
    }

    @Override
    public IntensityType fromString(final String strValue) {
      throw new UnsupportedOperationException();
    }
  }
}
