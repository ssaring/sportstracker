package de.saring.activityviewer.parser.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import de.saring.activityviewer.core.AVException;
import de.saring.activityviewer.data.AVActivity;
import de.saring.activityviewer.parser.AbstractActivityParser;
import java.time.LocalDateTime;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * This class contains all unit tests for the PolarF6RawParser class using a F11 RAW file.
 *
 * <p>Based on the PolarF6RawParserTest.
 *
 * @author Roland Hostettler
 */
public class PolarF11RawParserTest {

  /** Instance to be tested. */
  private AbstractActivityParser parser;

  /** This method initializes the environment for testing. */
  @BeforeEach
  public void setUp() throws Exception {
    parser = new PolarF6RawParser();
  }

  /** This method must fail on parsing an exerise file which doesn't exists. */
  @Test
  public void testParseActivityMissingFile() {
    assertThrows(AVException.class, () -> parser.parseActivity("missing-file.frd"));
  }

  /** This method tests the parser with a Polar F11 raw activity file. */
  @Test
  public void testParseF11() throws AVException {
    // parse activity file
    AVActivity activity = parser.parseActivity("misc/testdata/f11-test.frd");

    // check activity data
    assertEquals(activity.getFileType(), AVActivity.ActivityFileType.F6RAW);
    assertEquals("Polar F Series", activity.getDeviceName());
    assertEquals(LocalDateTime.of(2008, 9, 1, 19, 27, 48), activity.getDateTime());
    assertEquals("Normal1", activity.getSportType());
    assertTrue(activity.getRecordingMode().isHeartRate());
    assertEquals(false, activity.getRecordingMode().isAltitude());
    assertEquals(false, activity.getRecordingMode().isSpeed());
    assertEquals(false, activity.getRecordingMode().isCadence());
    assertEquals(false, activity.getRecordingMode().isPower());
    assertNull(activity.getRecordingMode().getBikeNumber());
    assertEquals((54 * 60 * 10) + 31 * 10, activity.getDuration().intValue());
    assertNull(activity.getRecordingInterval());
    assertEquals(156, activity.getHeartRateAVG().intValue());
    assertEquals(193, activity.getHeartRateMax().intValue());
    assertEquals(null, activity.getSpeed());
    assertEquals(null, activity.getCadence());
    assertEquals(null, activity.getAltitude());
    assertEquals(null, activity.getTemperature());
    assertEquals(601, activity.getEnergy().intValue());
    assertEquals(2776, activity.getEnergyTotal().intValue());
    assertEquals((4 * 60) + 23, activity.getSumActivityTime().intValue());
    assertNull(activity.getSumRideTime());
    assertNull(activity.getOdometer());

    // check heart rate limits
    assertEquals(4, activity.getHeartRateLimits().size()); // --
    assertEquals((short) 141, activity.getHeartRateLimits().get(0).getLowerHeartRate());
    assertEquals((short) 160, activity.getHeartRateLimits().get(0).getUpperHeartRate());
    assertEquals(true, activity.getHeartRateLimits().get(0).isAbsoluteRange());
    assertNull(activity.getHeartRateLimits().get(0).getTimeBelow());
    assertEquals((31 * 60) + 38, activity.getHeartRateLimits().get(0).getTimeWithin());
    assertNull(activity.getHeartRateLimits().get(0).getTimeAbove());

    assertEquals((short) 60, activity.getHeartRateLimits().get(1).getLowerHeartRate());
    assertEquals((short) 70, activity.getHeartRateLimits().get(1).getUpperHeartRate());
    assertEquals(false, activity.getHeartRateLimits().get(1).isAbsoluteRange());
    assertNull(activity.getHeartRateLimits().get(1).getTimeBelow());
    assertEquals((6 * 60) + 3, activity.getHeartRateLimits().get(1).getTimeWithin());
    assertNull(activity.getHeartRateLimits().get(1).getTimeAbove());

    assertEquals((short) 71, activity.getHeartRateLimits().get(2).getLowerHeartRate());
    assertEquals((short) 80, activity.getHeartRateLimits().get(2).getUpperHeartRate());
    assertEquals(false, activity.getHeartRateLimits().get(2).isAbsoluteRange());
    assertNull(activity.getHeartRateLimits().get(2).getTimeBelow());
    assertEquals((31 * 60) + 38, activity.getHeartRateLimits().get(2).getTimeWithin());
    assertNull(activity.getHeartRateLimits().get(2).getTimeAbove());

    assertEquals((short) 81, activity.getHeartRateLimits().get(3).getLowerHeartRate());
    assertEquals((short) 90, activity.getHeartRateLimits().get(3).getUpperHeartRate());
    assertEquals(false, activity.getHeartRateLimits().get(3).isAbsoluteRange());
    assertNull(activity.getHeartRateLimits().get(3).getTimeBelow());
    assertEquals((16 * 60) + 50, activity.getHeartRateLimits().get(3).getTimeWithin());
    assertNull(activity.getHeartRateLimits().get(3).getTimeAbove());

    // check lap data
    assertTrue(activity.getLapList().isEmpty());

    // check sample data
    assertTrue(activity.getSampleList().isEmpty());
  }
}
