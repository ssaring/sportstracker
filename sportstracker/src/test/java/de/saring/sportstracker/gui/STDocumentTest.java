package de.saring.sportstracker.gui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;

import de.saring.sportstracker.data.Activity;
import de.saring.sportstracker.data.SportType;
import de.saring.sportstracker.storage.db.DbStorage;
import de.saring.util.unitcalc.SpeedMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Unit tests of class STDocument/Impl. All the involved components will be mocked via Mockito.
 *
 * @author Stefan Saring
 */
public class STDocumentTest {

  private STDocument document;
  private long nextEntityId = 1;

  @BeforeEach
  public void setUp() {
    // STContext needs to be mocked
    STContext contextMock = mock(STContext.class);
    document = new STDocumentImpl(contextMock, mock(DbStorage.class));
    document.loadOptions();
    nextEntityId = 1;
  }

  /** Test of method evaluateCommandLineParameters(). */
  @Test
  public void testEvaluateCommandLineParameters() {
    final String defaultDataDirectory = System.getProperty("user.home") + "/.sportstracker";

    // the document implementation must be used for checking
    STDocumentImpl documentImpl = (STDocumentImpl) document;

    document.evaluateCommandLineParameters(new ArrayList<>());
    assertEquals(defaultDataDirectory, documentImpl.getDataDirectory());

    // must not work, the user must use the '=' character
    document.evaluateCommandLineParameters(List.of("--datadir", "temp"));
    assertEquals(defaultDataDirectory, documentImpl.getDataDirectory());

    document.evaluateCommandLineParameters(List.of("--foo", "--datadir=temp"));
    assertEquals("temp", documentImpl.getDataDirectory());
  }

  /**
   * Test of method getSpeedModeForActivities(): when no activity IDs were passed, then an IllegalArgumentException
   * needs to be thrown.
   */
  @Test
  public void testGetSpeedModeForActivitiesEmpty() {
    assertThrows(IllegalArgumentException.class, () -> document.getSpeedModeForActivities(null));
  }

  /**
   * Test of method getSpeedModeForActivities(): when there are multiple activities to check and they have the same
   * speed mode in their sport types, then this speed mode needs to be returned.
   */
  @Test
  public void testGetSpeedModeForActivitiesWithSameSpeedMode() {
    final long activityId1 = appendActivityWithSpeedMode(SpeedMode.PACE);
    final long activityId2 = appendActivityWithSpeedMode(SpeedMode.PACE);

    final SpeedMode speedMode = document.getSpeedModeForActivities(new long[] {activityId1, activityId2});

    assertEquals(SpeedMode.PACE, speedMode);
  }

  /**
   * Test of method getSpeedModeForActivities(): when there are multiple activities to check and they have different
   * speed modes in their sport types, then the preferred speed mode needs to be returned.
   */
  @Test
  public void testGetSpeedModeForActivitiesWithDifferentSpeedMode() {
    final long activityId1 = appendActivityWithSpeedMode(SpeedMode.PACE);
    final long activityId2 = appendActivityWithSpeedMode(SpeedMode.SPEED);

    final SpeedMode speedMode = document.getSpeedModeForActivities(new long[] {activityId1, activityId2});

    assertEquals(document.getOptions().getPreferredSpeedMode(), speedMode);
  }

  private long appendActivityWithSpeedMode(SpeedMode speedMode) {
    final Activity activity = new Activity(nextEntityId++);
    activity.setDateTime(LocalDateTime.now());
    final SportType sportType = new SportType(nextEntityId++);
    sportType.setSpeedMode(speedMode);
    activity.setSportType(sportType);
    document.getActivityList().set(activity);
    return activity.getId();
  }
}
