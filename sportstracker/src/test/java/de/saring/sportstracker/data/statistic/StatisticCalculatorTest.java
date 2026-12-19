package de.saring.sportstracker.data.statistic;

import static org.junit.jupiter.api.Assertions.assertEquals;

import de.saring.sportstracker.data.Activity;
import de.saring.sportstracker.data.SportSubType;
import de.saring.sportstracker.data.SportType;
import de.saring.util.data.IdObjectList;
import java.time.LocalDateTime;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * This class contains all unit tests for the StatisticCalculator class.
 *
 * @author Stefan Saring
 * @version 1.0
 */
public class StatisticCalculatorTest {

  private IdObjectList<Activity> lActivities;

  /** This method initializes the environment for testing. */
  @BeforeEach
  public void setUp() {

    // create one sport type with one subtype
    SportType sportType1 = new SportType(1L);
    SportSubType sportSubType1 = new SportSubType(1L);
    sportType1.getSportSubTypeList().set(sportSubType1);

    // create some activities for statistic calculation
    lActivities = new IdObjectList<>();

    Activity tempActivity = new Activity(1L);
    tempActivity.setSportType(sportType1);
    tempActivity.setSportSubType(sportSubType1);
    tempActivity.setDateTime(LocalDateTime.now());
    tempActivity.setIntensity(Activity.IntensityType.NORMAL);
    tempActivity.setDistance(20f);
    tempActivity.setAvgSpeed(20f);
    tempActivity.setDuration(3600);
    tempActivity.setAscent(350);
    tempActivity.setDescent(330);
    tempActivity.setAvgHeartRate(138);
    tempActivity.setCalories(830);
    lActivities.set(tempActivity);

    tempActivity = new Activity(2L);
    tempActivity.setSportType(sportType1);
    tempActivity.setSportSubType(sportSubType1);
    tempActivity.setDateTime(LocalDateTime.now());
    tempActivity.setIntensity(Activity.IntensityType.NORMAL);
    tempActivity.setDistance(6f);
    tempActivity.setAvgSpeed(8.2f);
    tempActivity.setDuration(2634);
    tempActivity.setAvgHeartRate(140);
    tempActivity.setCalories(890);
    lActivities.set(tempActivity);

    tempActivity = new Activity(3L);
    tempActivity.setSportType(sportType1);
    tempActivity.setSportSubType(sportSubType1);
    tempActivity.setDateTime(LocalDateTime.now());
    tempActivity.setIntensity(Activity.IntensityType.NORMAL);
    tempActivity.setDistance(31f);
    tempActivity.setAvgSpeed(19f);
    tempActivity.setDuration(5873);
    tempActivity.setAscent(310);
    tempActivity.setDescent(320);
    tempActivity.setCalories(620);
    lActivities.set(tempActivity);

    tempActivity = new Activity(4L);
    tempActivity.setSportType(sportType1);
    tempActivity.setSportSubType(sportSubType1);
    tempActivity.setDateTime(LocalDateTime.now());
    tempActivity.setIntensity(Activity.IntensityType.LOW);
    tempActivity.setDistance(0);
    tempActivity.setAvgSpeed(0);
    tempActivity.setDuration(7200);
    tempActivity.setAscent(null);
    tempActivity.setDescent(null);
    tempActivity.setCalories(null);
    lActivities.set(tempActivity);
  }

  /** Tests the calculation. */
  @Test
  public void testStatisticCalculator() {
    // calculate statistics
    StatisticCalculator calculator = new StatisticCalculator(lActivities);

    // check statistic results
    assertEquals(4, calculator.getActivityCount());
    assertEquals(57d, calculator.getTotalDistance(), 0.01f);
    assertEquals(19307, calculator.getTotalDuration());
    assertEquals(660, calculator.getTotalAscent());
    assertEquals(2340, calculator.getTotalCalories());

    assertEquals(57 / 4f, calculator.getAvgDistance(), 0.01f);
    assertEquals(47.2f / 4, calculator.getAvgSpeed(), 0.01f);
    assertEquals(19307 / 4, calculator.getAvgDuration());
    assertEquals(660 / 2, calculator.getAvgAscent());
    assertEquals(650 / 2, calculator.getAvgDescent());
    assertEquals(278 / 2, calculator.getAvgHeartRate());
    assertEquals(2340 / 3, calculator.getAvgCalories());

    assertEquals(0f, calculator.getMinDistance(), 0.001f);
    assertEquals(0f, calculator.getMinAvgSpeed(), 0.001f);
    assertEquals(2634, calculator.getMinDuration());
    assertEquals(310, calculator.getMinAscent());
    assertEquals(320, calculator.getMinDescent());
    assertEquals(138, calculator.getMinAvgHeartRate());
    assertEquals(620, calculator.getMinCalories());

    assertEquals(31f, calculator.getMaxDistance(), 0.01f);
    assertEquals(20f, calculator.getMaxAvgSpeed(), 0.01f);
    assertEquals(7200, calculator.getMaxDuration());
    assertEquals(350, calculator.getMaxAscent());
    assertEquals(330, calculator.getMaxDescent());
    assertEquals(140, calculator.getMaxAvgHeartRate());
    assertEquals(890, calculator.getMaxCalories());
  }
}
