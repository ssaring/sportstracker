package de.saring.sportstracker.gui.dialogs;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import de.saring.sportstracker.data.Activity;
import de.saring.sportstracker.data.Equipment;
import de.saring.sportstracker.data.SportSubType;
import de.saring.sportstracker.data.SportType;
import de.saring.util.unitcalc.FormatUtils;
import de.saring.util.unitcalc.SpeedMode;
import de.saring.util.unitcalc.UnitSystem;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Locale;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Unit tests of class ActivityViewModel.
 *
 * @author Stefan Saring
 */
public class ActivityViewModelTest {

  private static Locale defaultLocale;

  private Activity activity;

  @BeforeEach
  public void setUp() {
    activity = new Activity(123L);
    activity.setDateTime(LocalDateTime.of(2014, 10, 20, 7, 30, 0));
    activity.setSportType(new SportType(234L));
    activity.setSportSubType(new SportSubType(345L));
    activity.setDuration(3600);
    activity.setIntensity(Activity.IntensityType.HIGH);
    activity.setDistance(115);
    activity.setAvgSpeed(28.5);
    activity.setAvgHeartRate(128);
    activity.setAscent(1240);
    activity.setDescent(1230);
    activity.setCalories(1950);
    activity.setHrmFile("foo.hrm");
    activity.setEquipment(new Equipment(456L));
    activity.setComment("Foo Bar");
  }

  /** The tests needs to use the English locale, results look different for other. */
  @BeforeAll
  static void setUpLocale() {
    defaultLocale = Locale.getDefault();
    Locale.setDefault(Locale.ENGLISH);
  }

  /** Restore default Locale afterwards. */
  @AfterAll
  static void cleanLocale() {
    Locale.setDefault(defaultLocale);
  }

  /** Test of method getActivity() with metric unit system. */
  @Test
  public void testGetActivityWithMetricUnits() {
    ActivityViewModel viewModel = new ActivityViewModel(activity, new FormatUtils(UnitSystem.METRIC), SpeedMode.SPEED);

    // test that metric units are not converted
    assertEquals(activity.getDistance(), viewModel.distance.get(), 0.0001);
    assertEquals("28.5", viewModel.avgSpeed.get());
    assertEquals(activity.getAscent(), viewModel.ascent.get());

    // test without modifications
    Activity unmodifiedActivity = viewModel.getActivity();
    assertEquals(activity.getId(), unmodifiedActivity.getId());
    assertEquals(activity.getDateTime(), unmodifiedActivity.getDateTime());
    assertEquals(activity.getSportType(), unmodifiedActivity.getSportType());
    assertEquals(activity.getSportSubType(), unmodifiedActivity.getSportSubType());
    assertEquals(activity.getDuration(), unmodifiedActivity.getDuration());
    assertEquals(activity.getIntensity(), unmodifiedActivity.getIntensity());
    assertEquals(activity.getDistance(), unmodifiedActivity.getDistance(), 0.0001);
    assertEquals(activity.getAvgSpeed(), unmodifiedActivity.getAvgSpeed(), 0.0001);
    assertEquals(activity.getAvgHeartRate(), unmodifiedActivity.getAvgHeartRate());
    assertEquals(activity.getAscent(), unmodifiedActivity.getAscent());
    assertEquals(activity.getDescent(), unmodifiedActivity.getDescent());
    assertEquals(activity.getCalories(), unmodifiedActivity.getCalories());
    assertEquals(activity.getHrmFile(), unmodifiedActivity.getHrmFile());
    assertEquals(activity.getEquipment(), unmodifiedActivity.getEquipment());
    assertEquals(activity.getComment(), unmodifiedActivity.getComment());

    // test after modifications
    viewModel.time.set(LocalTime.of(14, 45));
    viewModel.distance.set(150);
    viewModel.comment.set("  Bar Foo  ");

    Activity modifiedActivity = viewModel.getActivity();
    assertEquals(LocalDateTime.of(2014, 10, 20, 14, 45, 0), modifiedActivity.getDateTime());
    assertEquals(150, modifiedActivity.getDistance(), 0.0001);
    assertEquals("Bar Foo", modifiedActivity.getComment());
  }

  /** Test of method getActivity() with optional Integer values set to null. */
  @Test
  public void testGetActivityWithOptionalNullValues() {

    activity.setAvgHeartRate(null);
    activity.setAscent(null);
    activity.setDescent(null);
    activity.setCalories(null);

    ActivityViewModel viewModel = new ActivityViewModel(activity, new FormatUtils(UnitSystem.METRIC), SpeedMode.SPEED);

    // test ViewModel, null values needs to be 0 there
    assertEquals(Integer.valueOf(0), viewModel.avgHeartRate.getValue());
    assertEquals(Integer.valueOf(0), viewModel.ascent.getValue());
    assertEquals(Integer.valueOf(0), viewModel.descent.getValue());
    assertEquals(Integer.valueOf(0), viewModel.calories.getValue());

    // test created Activity, all 0 values must be null
    Activity createdActivity = viewModel.getActivity();
    assertNull(createdActivity.getAvgHeartRate());
    assertNull(createdActivity.getAscent());
    assertNull(createdActivity.getDescent());
    assertNull(createdActivity.getCalories());
  }

  /** Test of method getActivity() with english unit system. */
  @Test
  public void testGetActivityWithEnglishUnits() {
    ActivityViewModel viewModel = new ActivityViewModel(activity, new FormatUtils(UnitSystem.ENGLISH), SpeedMode.SPEED);

    // test that metric units are converted to english units
    assertEquals(71.4577, viewModel.distance.get(), 0.0001);
    assertEquals("17.709", viewModel.avgSpeed.get());
    assertEquals(4068, viewModel.ascent.get());

    // test without modifications, english units must be converted back to metric units
    // (a tiny delta needs to be accepted due to metric to english unit system conversion)
    Activity unmodifiedActivity = viewModel.getActivity();
    assertEquals(activity.getDistance(), unmodifiedActivity.getDistance(), 0.0002);
    assertEquals(activity.getAvgSpeed(), unmodifiedActivity.getAvgSpeed(), 0.0002);
    assertEquals(activity.getAscent(), unmodifiedActivity.getAscent());
  }

  /** Test of method getActivity() with english unit system and the speed mode 'pace'. */
  @Test
  public void testGetActivityWithEnglishUnitsAndSpeedModePace() {
    activity.getSportType().setSpeedMode(SpeedMode.PACE);
    ActivityViewModel viewModel = new ActivityViewModel(activity, new FormatUtils(UnitSystem.ENGLISH), SpeedMode.SPEED);

    // test that metric units are converted to english units
    assertEquals(71.4577, viewModel.distance.get(), 0.0001);
    // test that avg speed is formatted as pace by using the minutes/mile unit
    assertEquals("03:23", viewModel.avgSpeed.get());

    // test without modifications, the avg speed must be converted back to a double value for metric units
    // (a small delta needs to be accepted due to unit system and speed mode conversion)
    Activity unmodifiedActivity = viewModel.getActivity();
    assertEquals(activity.getAvgSpeed(), unmodifiedActivity.getAvgSpeed(), 0.1);
  }

  /**
   * Test of the sport type change listener, which resets the distance and avg speed properties when the new sport type
   * does not records the distance.
   */
  @Test
  public void testSportTypeListener() {
    ActivityViewModel viewModel = new ActivityViewModel(activity, new FormatUtils(UnitSystem.METRIC), SpeedMode.SPEED);

    // test with sport type where the distance is recorded
    SportType stWithDistance = new SportType(100L);
    stWithDistance.setRecordDistance(true);
    viewModel.sportType.set(stWithDistance);

    assertEquals(activity.getDistance(), viewModel.distance.get(), 0.0001);
    assertEquals("28.5", viewModel.avgSpeed.get());
    assertTrue(activity.getDuration() > 0);
    assertTrue(viewModel.sportTypeRecordDistance.get());

    // test with sport type where the distance is not recorded
    SportType stWithoutDistance = new SportType(101L);
    stWithoutDistance.setRecordDistance(false);
    viewModel.sportType.set(stWithoutDistance);

    assertEquals(0.0, viewModel.distance.get());
    assertEquals("0", viewModel.avgSpeed.get());
    assertTrue(activity.getDuration() > 0);
    assertFalse(viewModel.sportTypeRecordDistance.get());
  }

  /**
   * Test of the automatic calculation of the distance on changes of the avg speed or duration values in speed mode
   * 'speed'.
   */
  @Test
  public void testAutoCalculationOfDistanceForSpeedModeSpeed() {

    activity.setDistance(100);
    activity.setAvgSpeed(25);
    activity.setDuration(4 * 3600);

    ActivityViewModel viewModel = new ActivityViewModel(activity, new FormatUtils(UnitSystem.METRIC), SpeedMode.SPEED);
    viewModel.autoCalcDistance.set(true);
    viewModel.autoCalcAvgSpeed.set(false);
    viewModel.autoCalcDuration.set(false);

    // change avg speed
    viewModel.avgSpeed.set("20.0");
    assertEquals(80, viewModel.distance.get(), 0.0001);
    assertEquals(4 * 3600, viewModel.duration.get());

    // change duration
    viewModel.duration.set((int) (4.75 * 3600));
    assertEquals(95, viewModel.distance.get(), 0.0001);
    assertEquals("20.0", viewModel.avgSpeed.get());
  }

  /**
   * Test of the automatic calculation of the distance on changes of the avg speed or duration values in speed mode
   * 'pace'.
   */
  @Test
  public void testAutoCalculationOfDistanceForSpeedModePace() {

    activity.setDistance(100);
    activity.setAvgSpeed(25);
    activity.setDuration(4 * 3600);
    activity.getSportType().setSpeedMode(SpeedMode.PACE);

    ActivityViewModel viewModel = new ActivityViewModel(activity, new FormatUtils(UnitSystem.METRIC), SpeedMode.SPEED);
    viewModel.autoCalcDistance.set(true);
    viewModel.autoCalcAvgSpeed.set(false);
    viewModel.autoCalcDuration.set(false);

    // change avg speed
    viewModel.avgSpeed.set("02:00");
    assertEquals(120, viewModel.distance.get(), 0.0001);
    assertEquals(4 * 3600, viewModel.duration.get());

    // change duration
    viewModel.duration.set((int) (5 * 3600));
    assertEquals(150, viewModel.distance.get(), 0.0001);
    assertEquals("02:00", viewModel.avgSpeed.get());
  }

  /**
   * Test of the automatic calculation of the avg speed on changes of the distance or duration values in speed mode
   * 'speed'.
   */
  @Test
  public void testAutoCalculationOfAvgSpeedForSpeedModeSpeed() {

    activity.setDistance(100);
    activity.setAvgSpeed(25);
    activity.setDuration(4 * 3600);

    ActivityViewModel viewModel = new ActivityViewModel(activity, new FormatUtils(UnitSystem.METRIC), SpeedMode.SPEED);
    viewModel.autoCalcDistance.set(false);
    viewModel.autoCalcAvgSpeed.set(true);
    viewModel.autoCalcDuration.set(false);

    // change distance
    viewModel.distance.set(110);
    assertEquals("27.5", viewModel.avgSpeed.get());
    assertEquals(4 * 3600, viewModel.duration.get());

    // change duration
    viewModel.duration.set((int) (3.5 * 3600));
    assertEquals(110, viewModel.distance.get(), 0.0001);
    assertEquals("31.429", viewModel.avgSpeed.get());
  }

  /**
   * Test of the automatic calculation of the avg speed on changes of the distance or duration values in speed mode
   * 'pace'.
   */
  @Test
  public void testAutoCalculationOfAvgSpeedForSpeedModePace() {

    activity.setDistance(100);
    activity.setAvgSpeed(25);
    activity.setDuration(4 * 3600);
    activity.getSportType().setSpeedMode(SpeedMode.PACE);

    ActivityViewModel viewModel = new ActivityViewModel(activity, new FormatUtils(UnitSystem.METRIC), SpeedMode.SPEED);
    viewModel.autoCalcDistance.set(false);
    viewModel.autoCalcAvgSpeed.set(true);
    viewModel.autoCalcDuration.set(false);

    // change distance
    viewModel.distance.set(110);
    assertEquals("02:10", viewModel.avgSpeed.get());
    assertEquals(4 * 3600, viewModel.duration.get());

    // change duration
    viewModel.duration.set((int) (3.5 * 3600));
    assertEquals(110, viewModel.distance.get(), 0.0001);
    assertEquals("01:54", viewModel.avgSpeed.get());
  }

  /** Test of the automatic calculation of the duration on changes of the distance or avg speed values. */
  @Test
  public void testAutoCalculationOfDuration() {

    activity.setDistance(100);
    activity.setAvgSpeed(25);
    activity.setDuration(4 * 3600);

    ActivityViewModel viewModel = new ActivityViewModel(activity, new FormatUtils(UnitSystem.METRIC), SpeedMode.SPEED);
    viewModel.autoCalcDistance.set(false);
    viewModel.autoCalcAvgSpeed.set(false);
    viewModel.autoCalcDuration.set(true);

    // change distance
    viewModel.distance.set(112.5);
    assertEquals("25", viewModel.avgSpeed.get());
    assertEquals((int) (4.5 * 3600), viewModel.duration.get());

    // change avg speed
    viewModel.avgSpeed.set("30");
    assertEquals(112.5, viewModel.distance.get(), 0.0001);
    assertEquals((int) (3.75 * 3600), viewModel.duration.get());
  }

  /** Test of method setAutoCalcFields() when the distance is being calculated automatically. */
  @Test
  public void testSetAutoCalcFieldsWithAutomaticDistance() {

    activity.setDistance(100);
    activity.setAvgSpeed(25);
    activity.setDuration(4 * 3600);

    ActivityViewModel viewModel = new ActivityViewModel(activity, new FormatUtils(UnitSystem.METRIC), SpeedMode.SPEED);
    viewModel.autoCalcDistance.set(true);
    viewModel.autoCalcAvgSpeed.set(false);
    viewModel.autoCalcDuration.set(false);

    viewModel.setAutoCalcFields(120, 40, 5 * 3600);

    // the distance must not be set, must be calculated properly instead
    assertEquals(200, viewModel.distance.get(), 0.0001);
    assertEquals("40", viewModel.avgSpeed.get());
    assertEquals(5 * 3600, viewModel.duration.get());
  }

  /** Test of method setAutoCalcFields() when the avg speed is being calculated automatically. */
  @Test
  public void testSetAutoCalcFieldsWithAutomaticAvgSpeed() {

    activity.setDistance(100);
    activity.setAvgSpeed(25);
    activity.setDuration(4 * 3600);

    ActivityViewModel viewModel = new ActivityViewModel(activity, new FormatUtils(UnitSystem.METRIC), SpeedMode.SPEED);
    viewModel.autoCalcDistance.set(false);
    viewModel.autoCalcAvgSpeed.set(true);
    viewModel.autoCalcDuration.set(false);

    viewModel.setAutoCalcFields(120, 40, 5 * 3600);

    // the avg speed must not be set, must be calculated properly instead
    assertEquals(120, viewModel.distance.get(), 0.0001);
    assertEquals("24", viewModel.avgSpeed.get());
    assertEquals(5 * 3600, viewModel.duration.get());
  }

  /** Test of method setAutoCalcFields() when the duration is being calculated automatically. */
  @Test
  public void testSetAutoCalcFieldsWithAutomaticDuration() {

    activity.setDistance(100);
    activity.setAvgSpeed(25);
    activity.setDuration(4 * 3600);

    ActivityViewModel viewModel = new ActivityViewModel(activity, new FormatUtils(UnitSystem.METRIC), SpeedMode.SPEED);
    viewModel.autoCalcDistance.set(false);
    viewModel.autoCalcAvgSpeed.set(false);
    viewModel.autoCalcDuration.set(true);

    viewModel.setAutoCalcFields(120, 40, 5 * 3600);

    // the duration must not be set, must be calculated properly instead
    assertEquals(120, viewModel.distance.get(), 0.0001);
    assertEquals("40", viewModel.avgSpeed.get());
    assertEquals(3 * 3600, viewModel.duration.get());
  }

  /**
   * Test of method setAutoCalcFields() when the duration is being calculated automatically. The specified distance and
   * avg speed must be converted to english unit system.
   */
  @Test
  public void testSetAutoCalcFieldsWithAutomaticDurationAndEnglishUnits() {

    activity.setDistance(100);
    activity.setAvgSpeed(25);
    activity.setDuration(4 * 3600);

    ActivityViewModel viewModel = new ActivityViewModel(activity, new FormatUtils(UnitSystem.ENGLISH), SpeedMode.SPEED);
    viewModel.autoCalcDistance.set(false);
    viewModel.autoCalcAvgSpeed.set(false);
    viewModel.autoCalcDuration.set(true);

    viewModel.setAutoCalcFields(120, 40, 5 * 3600);

    // the duration must not be set, must be calculated properly instead
    assertEquals(74.5645, viewModel.distance.get(), 0.0001);
    assertEquals("24.855", viewModel.avgSpeed.get());
    // (a tiny delta needs to be accepted due to metric to english unit system conversion)
    assertEquals(3 * 3600, viewModel.duration.get(), 1);
  }

  /**
   * Test of method setAvgSpeedDoubleValue(): the activity view model uses the metric units and the 'speed' speed mode.
   * So the avg string needs to be the same formatted value (km/h).
   */
  @Test
  public void testSetAvgSpeedDoubleValueMetricSpeed() {

    ActivityViewModel viewModel = new ActivityViewModel(activity, new FormatUtils(UnitSystem.METRIC), SpeedMode.SPEED);

    viewModel.setAvgSpeedDoubleValue(21.3);
    assertEquals("21.3", viewModel.avgSpeed.get());
  }

  /**
   * Test of method setAvgSpeedDoubleValue(): the activity view model uses the english units and the 'pace' speed mode.
   * So the avg string needs to be the converted formatted value (minutes/mile).
   */
  @Test
  public void testSetAvgSpeedDoubleValueEnglishPace() {

    activity.getSportType().setSpeedMode(SpeedMode.PACE);
    ActivityViewModel viewModel = new ActivityViewModel(activity, new FormatUtils(UnitSystem.ENGLISH), SpeedMode.SPEED);

    viewModel.setAvgSpeedDoubleValue(21.3);
    assertEquals("04:32", viewModel.avgSpeed.get());
  }

  /**
   * Test of method setAvgSpeedDoubleValue(): the activity view model uses the english units and the 'pace' speed mode.
   * The avg speed is 0, so the avg string needs to be the converted formatted value "00:00" (minutes/mile).
   */
  @Test
  public void testSetAvgSpeedDoubleValueEnglishPaceZero() {

    activity.getSportType().setSpeedMode(SpeedMode.PACE);
    ActivityViewModel viewModel = new ActivityViewModel(activity, new FormatUtils(UnitSystem.ENGLISH), SpeedMode.SPEED);

    viewModel.setAvgSpeedDoubleValue(0.0);
    assertEquals("00:00", viewModel.avgSpeed.get());
  }

  /**
   * Test of the proper conversion of the avg speed when the sport type and so the speed mode changes. Scenario: the
   * model uses the 'speed' speed mode and the new sport type uses the same speed mode. So the avg speed must not be
   * changed.
   */
  @Test
  public void testAvgSpeedConversionOnSpeedModeChangesSame() {

    ActivityViewModel viewModel = new ActivityViewModel(activity, new FormatUtils(UnitSystem.METRIC), SpeedMode.SPEED);
    assertEquals("28.5", viewModel.avgSpeed.get());

    viewModel.sportType.set(createSportType(432, SpeedMode.SPEED));
    assertEquals("28.5", viewModel.avgSpeed.get());
  }

  /**
   * Test of the proper conversion of the avg speed when the sport type and so the speed mode changes. Scenario: the
   * model uses the 'speed' speed mode and the new sport type uses the 'pace' speed mode. So the avg speed must be
   * formatted as minutes/kilometer.
   */
  @Test
  public void testAvgSpeedConversionOnSpeedModeChangesOther() {

    ActivityViewModel viewModel = new ActivityViewModel(activity, new FormatUtils(UnitSystem.METRIC), SpeedMode.SPEED);
    assertEquals("28.5", viewModel.avgSpeed.get());

    viewModel.sportType.set(createSportType(432, SpeedMode.PACE));
    assertEquals("02:06", viewModel.avgSpeed.get());
  }

  /**
   * Test of the proper conversion of the avg speed when the sport type and so the speed mode changes. Scenario: the
   * model uses the 'speed' speed mode and the avg speed is 0. The new sport type uses the 'pace' speed mode. So the avg
   * speed must be 00:00 (minutes/kilometer).
   */
  @Test
  public void testAvgSpeedConversionOnSpeedModeChangesOtherNull() {

    activity.setAvgSpeed(0.0);
    ActivityViewModel viewModel = new ActivityViewModel(activity, new FormatUtils(UnitSystem.METRIC), SpeedMode.SPEED);
    assertEquals("0", viewModel.avgSpeed.get());

    viewModel.sportType.set(createSportType(432, SpeedMode.PACE));
    assertEquals("00:00", viewModel.avgSpeed.get());
  }

  /**
   * Test of the proper conversion of the avg speed when the sport type and so the speed mode changes. Scenario: the
   * model uses the 'speed' speed mode and the english unit system. The new sport type uses the 'pace' speed mode. So
   * the avg speed must be formatted as minutes/miles.
   */
  @Test
  public void testAvgSpeedConversionOnSpeedModeChangesEnglish() {

    ActivityViewModel viewModel = new ActivityViewModel(activity, new FormatUtils(UnitSystem.ENGLISH), SpeedMode.SPEED);
    assertEquals("17.709", viewModel.avgSpeed.get());

    viewModel.sportType.set(createSportType(432, SpeedMode.PACE));
    assertEquals("03:23", viewModel.avgSpeed.get());
  }

  private SportType createSportType(long id, SpeedMode speedMode) {
    SportType sportType = new SportType(id);
    sportType.setSpeedMode(speedMode);
    return sportType;
  }
}
