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
 * This class contains all unit tests for the PolarHsrRawParser class.
 *
 * <p>This file is based on PolarSRawParser.java by Stefan Saring
 *
 * @author Remco den Breeje
 */
public class PolarHsrParserTest {

  /** Instance to be tested. */
  private AbstractActivityParser parser;

  /** This method initializes the environment for testing. */
  @BeforeEach
  public void setUp() throws Exception {
    parser = new PolarHsrRawParser();
  }

  /** This method must fail on parsing an exerise file which doesn't exists. */
  @Test
  public void testParseActivityMissingFile() {
    assertThrows(AVException.class, () -> parser.parseActivity("missing-file.srd"));
  }

  /**
   * This method tests the parser with an Polar S510 raw activity file recorded in metric units. This test is taken from
   * the C# test class so the code could be better :-)
   */
  @Test
  public void testParseS510ActivityCyclingWithMetricUnits() throws AVException {
    // parse activity file
    AVActivity activity = parser.parseActivity("misc/testdata/s510/cycling-metric.hsr");

    // check activity data
    assertEquals(activity.getFileType(), AVActivity.ActivityFileType.S510RAW);
    assertEquals("Polar S4xx/S5xx Series", activity.getDeviceName());
    assertEquals(LocalDateTime.of(2007, 11, 3, 11, 03, 53), activity.getDateTime());
    assertEquals(activity.getSportType(), "BasicUse");
    assertTrue(activity.getRecordingMode().isHeartRate());
    assertEquals(activity.getRecordingMode().isAltitude(), false);
    assertEquals(activity.getRecordingMode().isSpeed(), true);
    assertEquals(activity.getRecordingMode().isCadence(), false);
    assertEquals(activity.getRecordingMode().isPower(), false);
    assertEquals(2, activity.getRecordingMode().getBikeNumber().intValue());
    assertEquals(activity.getDuration().intValue(), 10 * ((2 * 60 * 60) + (14 * 60) + 51) + 5);
    assertEquals(activity.getRecordingInterval().intValue(), 120);
    assertEquals(activity.getHeartRateAVG().intValue(), 171);
    assertEquals(activity.getHeartRateMax().intValue(), 194);
    assertEquals(activity.getSpeed().getDistance(), 45800);

    assertEquals(Math.round(activity.getSpeed().getSpeedAvg() * 10), 206);
    assertEquals(Math.round(activity.getSpeed().getSpeedMax() * 10), 494);
    assertEquals(activity.getCadence(), null);
    assertEquals(activity.getAltitude(), null);
    assertEquals(activity.getTemperature(), null);
    assertEquals(activity.getEnergy().intValue(), 1616);
    assertEquals(activity.getEnergyTotal().intValue(), 160947);
    assertEquals(activity.getSumActivityTime().intValue(), (644 * 60) + 41);
    assertEquals(activity.getSumRideTime().intValue(), 8173);
    assertEquals(activity.getOdometer().intValue(), 3007);

    // check heart rate limits
    assertEquals(activity.getHeartRateLimits().size(), 3);
    assertTrue(activity.getHeartRateLimits().get(0).isAbsoluteRange());
    assertEquals(activity.getHeartRateLimits().get(0).getLowerHeartRate(), (short) 150);
    assertEquals(activity.getHeartRateLimits().get(0).getUpperHeartRate(), (short) 160);
    assertEquals(activity.getHeartRateLimits().get(0).getTimeBelow().intValue(), (0 * 60 * 60) + (0 * 60) + 0);
    assertEquals(activity.getHeartRateLimits().get(0).getTimeWithin(), (0 * 60 * 60) + (0 * 60) + 0);
    assertEquals(activity.getHeartRateLimits().get(0).getTimeAbove().intValue(), (0 * 60 * 60) + (0 * 60) + 0);

    assertTrue(activity.getHeartRateLimits().get(1).isAbsoluteRange());
    assertEquals(activity.getHeartRateLimits().get(1).getLowerHeartRate(), (short) 183);
    assertEquals(activity.getHeartRateLimits().get(1).getUpperHeartRate(), (short) 187);
    assertEquals(activity.getHeartRateLimits().get(1).getTimeBelow().intValue(), (0 * 60 * 60) + (0 * 60) + 0);
    assertEquals(activity.getHeartRateLimits().get(1).getTimeWithin(), (0 * 60 * 60) + (0 * 60) + 0);
    assertEquals(activity.getHeartRateLimits().get(1).getTimeAbove().intValue(), (0 * 60 * 60) + (0 * 60) + 0);

    assertTrue(activity.getHeartRateLimits().get(2).isAbsoluteRange());
    assertEquals(activity.getHeartRateLimits().get(2).getLowerHeartRate(), (short) 90);
    assertEquals(activity.getHeartRateLimits().get(2).getUpperHeartRate(), (short) 130);
    assertEquals(activity.getHeartRateLimits().get(2).getTimeBelow().intValue(), (0 * 60 * 60) + (0 * 60) + 0);
    assertEquals(activity.getHeartRateLimits().get(2).getTimeWithin(), (0 * 60 * 60) + (0 * 60) + 0);
    assertEquals(activity.getHeartRateLimits().get(2).getTimeAbove().intValue(), (0 * 60 * 60) + (0 * 60) + 0);

    // check lap data
    assertEquals(activity.getLapList().size(), 2);
    assertEquals(activity.getLapList().get(0).getTimeSplit(), (1 * 60 * 60 * 10) + (31 * 60 * 10) + (11 * 10) + 7);
    assertEquals(activity.getLapList().get(0).getHeartRateSplit().intValue(), 156);
    assertEquals(activity.getLapList().get(0).getHeartRateAVG().intValue(), 173);
    assertEquals(activity.getLapList().get(0).getHeartRateMax().intValue(), 194);
    assertEquals(Math.round(activity.getLapList().get(0).getSpeed().getSpeedEnd() * 10), 164);
    assertEquals(Math.round(activity.getLapList().get(0).getSpeed().getDistance() / 100f), 310);
    assertEquals(activity.getLapList().get(0).getAltitude(), null);
    assertEquals(activity.getLapList().get(0).getTemperature(), null);

    assertEquals(activity.getLapList().get(1).getTimeSplit(), (2 * 60 * 60 * 10) + (14 * 60 * 10) + (51 * 10) + 5);
    assertEquals(activity.getLapList().get(1).getHeartRateSplit().intValue(), 155);
    assertEquals(activity.getLapList().get(1).getHeartRateAVG().intValue(), 169);
    assertEquals(activity.getLapList().get(1).getHeartRateMax().intValue(), 189);
    assertEquals(Math.round(activity.getLapList().get(1).getSpeed().getSpeedEnd() * 10), 3);
    assertEquals(Math.round(activity.getLapList().get(1).getSpeed().getDistance() / 100), 458);
    assertEquals(activity.getLapList().get(1).getAltitude(), null);
    assertEquals(activity.getLapList().get(1).getTemperature(), null);

    // check sample data (first, two from middle and last only)
    assertEquals(activity.getSampleList().size(), 67);
    assertEquals(0, activity.getSampleList().get(0).getTimestamp().intValue());
    assertEquals(activity.getSampleList().get(0).getHeartRate().intValue(), 152);
    assertNull(activity.getSampleList().get(0).getAltitude());
    assertEquals(Math.round(activity.getSampleList().get(0).getSpeed() * 10), 230);
    assertNull(activity.getSampleList().get(0).getCadence());
    assertEquals(activity.getSampleList().get(0).getDistance().intValue(), 0);

    assertEquals(24 * 120 * 1000, activity.getSampleList().get(24).getTimestamp().intValue());
    assertEquals(activity.getSampleList().get(24).getHeartRate().intValue(), 165);
    assertNull(activity.getSampleList().get(24).getAltitude());
    assertEquals(Math.round(activity.getSampleList().get(24).getSpeed() * 10), 270);
    assertNull(activity.getSampleList().get(24).getCadence());
    assertEquals(activity.getSampleList().get(24).getDistance().intValue(), 16500);

    assertEquals(48 * 120 * 1000, activity.getSampleList().get(48).getTimestamp().intValue());
    assertEquals(activity.getSampleList().get(48).getHeartRate().intValue(), 164);
    assertNull(activity.getSampleList().get(48).getAltitude());
    assertEquals(Math.round(activity.getSampleList().get(48).getSpeed() * 10), 190);
    assertNull(activity.getSampleList().get(48).getCadence());
    assertEquals(activity.getSampleList().get(48).getDistance().intValue(), 32933);

    assertEquals(66 * 120 * 1000, activity.getSampleList().get(66).getTimestamp().intValue());
    assertEquals(activity.getSampleList().get(66).getHeartRate().intValue(), 161);
    assertNull(activity.getSampleList().get(66).getAltitude());
    assertEquals(Math.round(activity.getSampleList().get(66).getSpeed() * 10), 210);
    assertNull(activity.getSampleList().get(66).getCadence());
    assertEquals(activity.getSampleList().get(66).getDistance().intValue(), 45800);
  }

  /**
   * This method tests the parser with an Polar S510 raw activity file recorded in metric units. This test is taken from
   * the C# test class so the code could be better :-)
   */
  @Test
  public void testParseS510ActivityRunningIntervaltrainingWithMetricUnits() throws AVException {
    // parse activity file
    AVActivity activity = parser.parseActivity("misc/testdata/s510/running-interval-metric.hsr");

    // check activity data
    assertEquals(activity.getFileType(), AVActivity.ActivityFileType.S510RAW);
    assertEquals("Polar S4xx/S5xx Series", activity.getDeviceName());
    assertEquals(LocalDateTime.of(2007, 8, 20, 21, 10, 11), activity.getDateTime());
    assertEquals(activity.getSportType(), "ExeSet5");
    assertTrue(activity.getRecordingMode().isHeartRate());
    assertEquals(activity.getRecordingMode().isAltitude(), false);
    assertEquals(activity.getRecordingMode().isSpeed(), false);
    assertEquals(activity.getRecordingMode().isCadence(), false);
    assertEquals(activity.getRecordingMode().isPower(), false);
    assertNull(activity.getRecordingMode().getBikeNumber());
    assertEquals(activity.getDuration().intValue(), 10 * ((0 * 60 * 60) + (59 * 60) + 31) + 7);
    assertEquals(activity.getRecordingInterval().intValue(), 30);
    assertEquals(activity.getHeartRateAVG().intValue(), 161);
    assertEquals(activity.getHeartRateMax().intValue(), 190);
    assertEquals(activity.getSpeed(), null);
    assertEquals(activity.getCadence(), null);
    assertEquals(activity.getAltitude(), null);
    assertEquals(activity.getTemperature(), null);
    assertEquals(activity.getEnergy().intValue(), 645);
    assertEquals(activity.getEnergyTotal().intValue(), 142456);
    assertEquals(activity.getSumActivityTime().intValue(), (617 * 60) + 29);
    assertEquals(activity.getSumRideTime().intValue(), 7516);
    assertEquals(activity.getOdometer().intValue(), 2793);

    // check heart rate limits
    assertEquals(activity.getHeartRateLimits().size(), 3);
    assertTrue(activity.getHeartRateLimits().get(0).isAbsoluteRange());
    assertEquals(activity.getHeartRateLimits().get(0).getLowerHeartRate(), (short) 150);
    assertEquals(activity.getHeartRateLimits().get(0).getUpperHeartRate(), (short) 160);
    assertEquals(activity.getHeartRateLimits().get(0).getTimeBelow().intValue(), (0 * 60 * 60) + (13 * 60) + 42);
    assertEquals(activity.getHeartRateLimits().get(0).getTimeWithin(), (0 * 60 * 60) + (23 * 60) + 30);
    assertEquals(activity.getHeartRateLimits().get(0).getTimeAbove().intValue(), (0 * 60 * 60) + (22 * 60) + 19);

    assertTrue(activity.getHeartRateLimits().get(1).isAbsoluteRange());
    assertEquals(activity.getHeartRateLimits().get(1).getLowerHeartRate(), (short) 183);
    assertEquals(activity.getHeartRateLimits().get(1).getUpperHeartRate(), (short) 187);
    assertEquals(activity.getHeartRateLimits().get(1).getTimeBelow().intValue(), (0 * 60 * 60) + (46 * 60) + 10);
    assertEquals(activity.getHeartRateLimits().get(1).getTimeWithin(), (0 * 60 * 60) + (12 * 60) + 46);
    assertEquals(activity.getHeartRateLimits().get(1).getTimeAbove().intValue(), (0 * 60 * 60) + (0 * 60) + 35);

    assertTrue(activity.getHeartRateLimits().get(2).isAbsoluteRange());
    assertEquals(activity.getHeartRateLimits().get(2).getLowerHeartRate(), (short) 90);
    assertEquals(activity.getHeartRateLimits().get(2).getUpperHeartRate(), (short) 130);
    assertEquals(activity.getHeartRateLimits().get(2).getTimeBelow().intValue(), (0 * 60 * 60) + (0 * 60) + 9);
    assertEquals(activity.getHeartRateLimits().get(2).getTimeWithin(), (0 * 60 * 60) + (0 * 60) + 17);
    assertEquals(activity.getHeartRateLimits().get(2).getTimeAbove().intValue(), (0 * 60 * 60) + (59 * 60) + 5);

    // check lap data (first, two from middle and last only)
    assertEquals(activity.getLapList().size(), 7);
    assertEquals(activity.getLapList().get(0).getTimeSplit(), 10 * ((0 * 60 * 60) + (15 * 60) + 0) + 0);
    assertEquals(activity.getLapList().get(0).getHeartRateSplit().intValue(), 154);
    assertEquals(activity.getLapList().get(0).getHeartRateAVG().intValue(), 155);
    assertEquals(activity.getLapList().get(0).getHeartRateMax().intValue(), 168);
    assertEquals(activity.getLapList().get(0).getSpeed(), null);
    assertEquals(activity.getLapList().get(0).getAltitude(), null);
    assertEquals(activity.getLapList().get(0).getTemperature(), null);

    assertEquals(activity.getLapList().get(2).getTimeSplit(), 10 * ((0 * 60 * 60) + (27 * 60) + 20) + 0);
    assertEquals(activity.getLapList().get(2).getHeartRateSplit().intValue(), 187);
    assertEquals(activity.getLapList().get(2).getHeartRateAVG().intValue(), 182);
    assertEquals(activity.getLapList().get(2).getHeartRateMax().intValue(), 188);

    assertEquals(activity.getLapList().get(4).getTimeSplit(), 10 * ((0 * 60 * 60) + (39 * 60) + 30) + 0);
    assertEquals(activity.getLapList().get(4).getHeartRateSplit().intValue(), 147);
    assertEquals(activity.getLapList().get(4).getHeartRateAVG().intValue(), 182);
    assertEquals(activity.getLapList().get(4).getHeartRateMax().intValue(), 147);

    assertEquals(activity.getLapList().get(6).getTimeSplit(), 10 * ((0 * 60 * 60) + (59 * 60) + 31) + 7);
    assertEquals(activity.getLapList().get(6).getHeartRateSplit().intValue(), 126);
    assertEquals(activity.getLapList().get(6).getHeartRateAVG().intValue(), 161);
    assertEquals(activity.getLapList().get(6).getHeartRateMax().intValue(), 190);

    // check sample data (first, two from middle and last only)
    assertEquals(activity.getSampleList().size(), 119);
    assertEquals(0, activity.getSampleList().get(0).getTimestamp().intValue());
    assertEquals(activity.getSampleList().get(0).getHeartRate().intValue(), 143);
    assertNull(activity.getSampleList().get(0).getAltitude());
    assertNull(activity.getSampleList().get(0).getSpeed());
    assertNull(activity.getSampleList().get(0).getCadence());
    assertNull(activity.getSampleList().get(0).getDistance());

    assertEquals(44 * 30 * 1000, activity.getSampleList().get(44).getTimestamp().intValue());
    assertEquals(activity.getSampleList().get(44).getHeartRate().intValue(), 151);
    assertNull(activity.getSampleList().get(44).getAltitude());
    assertNull(activity.getSampleList().get(44).getSpeed());
    assertNull(activity.getSampleList().get(44).getCadence());
    assertNull(activity.getSampleList().get(44).getDistance());

    assertEquals(88 * 30 * 1000, activity.getSampleList().get(88).getTimestamp().intValue());
    assertEquals(activity.getSampleList().get(88).getHeartRate().intValue(), 153);
    assertNull(activity.getSampleList().get(88).getAltitude());
    assertNull(activity.getSampleList().get(88).getSpeed());
    assertNull(activity.getSampleList().get(88).getCadence());
    assertNull(activity.getSampleList().get(88).getDistance());

    assertEquals(118 * 30 * 1000, activity.getSampleList().get(118).getTimestamp().intValue());
    assertEquals(activity.getSampleList().get(118).getHeartRate().intValue(), 140);
    assertNull(activity.getSampleList().get(118).getAltitude());
    assertNull(activity.getSampleList().get(118).getSpeed());
    assertNull(activity.getSampleList().get(118).getCadence());
    assertNull(activity.getSampleList().get(118).getDistance());
  }
}
