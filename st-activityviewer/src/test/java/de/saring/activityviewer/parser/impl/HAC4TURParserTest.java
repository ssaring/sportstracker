package de.saring.activityviewer.parser.impl;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assertions.assertEquals;

import de.saring.activityviewer.core.AVException;
import de.saring.activityviewer.data.AVActivity;
import de.saring.activityviewer.parser.AbstractActivityParser;
import java.time.LocalDateTime;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * This class contains all unit tests for the HAC4TURParser class.
 *
 * @author Stefan Saring (the C# version was done by Ilja Booij)
 */
public class HAC4TURParserTest {

  /** Instance to be tested. */
  private AbstractActivityParser parser;

  /** This method initializes the environment for testing. */
  @BeforeEach
  public void setUp() throws Exception {
    parser = new HAC4TURParser();
  }

  /** This method must fail on parsing an exerise file which doesn't exists. */
  @Test
  public void testParseActivityMissingFile() {
    assertThrows(AVException.class, () -> parser.parseActivity("missing-file.tur"));
  }

  /** This method test the parser by using a HAC4 cycling activity file. */
  @Test
  public void testParseCyclingActivity() throws AVException {

    // parse activity
    AVActivity activity = parser.parseActivity("misc/testdata/hac4/pailheres.tur");

    assertEquals(AVActivity.ActivityFileType.HAC4TUR, activity.getFileType());
    assertEquals("HACtronic - Tour", activity.getDeviceName());
    assertEquals(20, activity.getRecordingInterval().intValue());
    // check recording mode
    assertTrue(activity.getRecordingMode().isHeartRate());
    assertTrue(activity.getRecordingMode().isSpeed());
    assertFalse(activity.getRecordingMode().isCadence());
    assertTrue(activity.getRecordingMode().isAltitude());
    assertFalse(activity.getRecordingMode().isPower());
    assertTrue(activity.getRecordingMode().isTemperature());

    // time information
    assertEquals(LocalDateTime.of(2005, 10, 10, 14, 5, 0), activity.getDateTime());
    assertEquals(9037 * 10, activity.getDuration().intValue());
    assertEquals(183 * 60 + 14, activity.getSumActivityTime().intValue());

    // heart rates
    assertEquals(159, activity.getHeartRateAVG().intValue());
    assertEquals(184, activity.getHeartRateMax().intValue());

    // distance & speed & odometer
    assertEquals(40.1f, activity.getSpeed().getDistance() / 1000f, 0.01f);
    assertEquals(72f, activity.getSpeed().getSpeedMax(), 0.01f);
    assertEquals(22.21f, activity.getSpeed().getSpeedAvg(), 0.01f);
    assertEquals(4817, activity.getOdometer().intValue());

    // altitudes
    assertEquals((short) 1901, activity.getAltitude().getAltitudeMax());
    assertEquals((short) 624, activity.getAltitude().getAltitudeMin());
    assertEquals((short) 1352, activity.getAltitude().getAltitudeAvg());
    assertEquals(1281, activity.getAltitude().getAscent());

    // temperatures
    assertEquals((short) 15, activity.getTemperature().getTemperatureMin());
    assertEquals((short) 17, activity.getTemperature().getTemperatureAvg());
    assertEquals((short) 23, activity.getTemperature().getTemperatureMax());

    // heart rate limits
    assertEquals(1, activity.getHeartRateLimits().size());
    assertEquals((short) 140, activity.getHeartRateLimits().get(0).getLowerHeartRate());
    assertEquals((short) 150, activity.getHeartRateLimits().get(0).getUpperHeartRate());
    assertEquals(61 * 60, activity.getHeartRateLimits().get(0).getTimeBelow().intValue());
    assertEquals(6 * 60 + 20, activity.getHeartRateLimits().get(0).getTimeWithin());
    assertEquals((1 * 60 + 23) * 60 + 40, activity.getHeartRateLimits().get(0).getTimeAbove().intValue());

    // we don't have any lap data yet:
    assertEquals(1, activity.getLapList().size());

    // too lazy to check samples for now..
    assertEquals(0L, activity.getSampleList().get(0).getTimestamp().longValue());
    assertEquals(50 * 20 * 1000L, activity.getSampleList().get(50).getTimestamp().longValue());
    assertEquals(100 * 20 * 1000L, activity.getSampleList().get(100).getTimestamp().longValue());
  }

  /** This method test the parser by using a HAC5 cycling activity file. */
  @Test
  public void testParseHAC5CyclingActivity() throws AVException {

    AVActivity activity = parser.parseActivity("misc/testdata/hac4/hac5.tur");

    assertEquals(AVActivity.ActivityFileType.HAC4TUR, activity.getFileType());
    assertEquals("HACtronic - Tour", activity.getDeviceName());
    assertEquals(5, activity.getRecordingInterval().intValue());
    // check recording mode
    assertTrue(activity.getRecordingMode().isHeartRate());
    assertTrue(activity.getRecordingMode().isSpeed());
    assertTrue(activity.getRecordingMode().isCadence());
    assertTrue(activity.getRecordingMode().isAltitude());
    assertFalse(activity.getRecordingMode().isPower());
    assertTrue(activity.getRecordingMode().isTemperature());

    // time information
    assertEquals(LocalDateTime.of(2006, 2, 4, 10, 34, 0), activity.getDateTime());
    assertEquals(16675 * 10, activity.getDuration().intValue());
    assertEquals(13965 / 60, activity.getSumActivityTime().intValue());

    // heart rates
    assertEquals(128, activity.getHeartRateAVG().intValue());
    assertEquals(157, activity.getHeartRateMax().intValue());

    // distance & speed & odometer
    assertEquals(105.56f, activity.getSpeed().getDistance() / 1000f, 0.01f);
    assertEquals(43.2f, activity.getSpeed().getSpeedMax(), 0.01f);
    assertEquals(27.21f, activity.getSpeed().getSpeedAvg(), 0.01f);
    assertEquals(105, activity.getOdometer().intValue());

    // Cadence values
    assertEquals((short) 58, activity.getCadence().getCadenceAvg());
    assertEquals((short) 110, activity.getCadence().getCadenceMax());
    // altitudes
    assertEquals((short) 5, activity.getAltitude().getAltitudeMax());
    assertEquals((short) 2, activity.getAltitude().getAltitudeMin());
    assertEquals((short) 2, activity.getAltitude().getAltitudeAvg());
    assertEquals(10, activity.getAltitude().getAscent());

    // temperatures
    assertEquals((short) 6, activity.getTemperature().getTemperatureMin());
    assertEquals((short) 7, activity.getTemperature().getTemperatureAvg());
    assertEquals((short) 16, activity.getTemperature().getTemperatureMax());

    // heart rate limits
    assertEquals(1, activity.getHeartRateLimits().size());
    assertEquals((short) 42, activity.getHeartRateLimits().get(0).getLowerHeartRate());
    assertEquals((short) 195, activity.getHeartRateLimits().get(0).getUpperHeartRate());
    assertEquals(0, activity.getHeartRateLimits().get(0).getTimeBelow().intValue());
    assertEquals(16680, activity.getHeartRateLimits().get(0).getTimeWithin());
    assertEquals(0, activity.getHeartRateLimits().get(0).getTimeAbove().intValue());

    // we don't have any lap data yet:
    assertEquals(1, activity.getLapList().size());

    // too lazy to check samples for now..
    assertEquals(0L, activity.getSampleList().get(0).getTimestamp().longValue());
    assertEquals(50 * 5 * 1000L, activity.getSampleList().get(50).getTimestamp().longValue());
    assertEquals(100 * 5 * 1000L, activity.getSampleList().get(100).getTimestamp().longValue());
  }
}
