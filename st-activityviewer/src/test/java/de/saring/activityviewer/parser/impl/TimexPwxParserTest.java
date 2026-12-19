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
 * This class contains all unit tests for the TimexPwxParser class.
 *
 * <p>This file is based on PolarHsrRawParser.java by Remco den Breeje which is based PolarSRawParser.java by Stefan
 * Saring
 *
 * <p>09/10/2010 - Added test for Timex Global Trainer PWX Parsing 06/01/2013 - Added test for Timex Ironman Run Trainer
 * PWX Parsing
 *
 * @author Robert C. Schultz, Stefan Saring
 */
public class TimexPwxParserTest {

  /** Instance to be tested. */
  private AbstractActivityParser parser;

  /** This method initializes the environment for testing. */
  @BeforeEach
  public void setUp() throws Exception {
    parser = new TimexPwxParser();
  }

  /** This method must fail on parsing an exerise file which doesn't exists. */
  @Test
  public void testParseActivityMissingFile() {
    assertThrows(AVException.class, () -> parser.parseActivity("missing-file.srd"));
  }

  /**
   * This method tests the parser with an Timex Pwx Chrono Workout file recorded in metric units.?? Need to verify units
   */
  @Test
  public void testParseTimexPwxChronoWorkoutFile() throws AVException {
    // parse activity file
    AVActivity activity = parser.parseActivity("misc/testdata/timex-racetrainer-pwx/Timex20100618201200_1.pwx");

    // check activity data
    assertEquals(activity.getFileType(), AVActivity.ActivityFileType.TIMEX_PWX);
    assertEquals("Timex 843", activity.getDeviceName());
    assertEquals(LocalDateTime.of(2010, 6, 18, 20, 12, 0), activity.getDateTime());
    assertEquals("Run", activity.getSportType());
    assertTrue(activity.getRecordingMode().isHeartRate());
    assertTrue(activity.getRecordingMode().isHeartRate());
    assertEquals(false, activity.getRecordingMode().isAltitude());
    assertEquals(false, activity.getRecordingMode().isSpeed());
    assertEquals(false, activity.getRecordingMode().isCadence());
    assertEquals(false, activity.getRecordingMode().isPower());
    assertNull(activity.getRecordingMode().getBikeNumber());
    assertEquals(10 * ((0 * 60 * 60) + (36 * 60) + 11) + 0, activity.getDuration().intValue());
    assertEquals(2, activity.getRecordingInterval().intValue());
    assertEquals(141, activity.getHeartRateAVG().intValue());
    assertEquals(160, activity.getHeartRateMax().intValue());
    assertEquals(null, activity.getSpeed());
    assertEquals(null, activity.getCadence());
    assertEquals(null, activity.getAltitude());
    assertEquals(null, activity.getTemperature());
    assertEquals(512, activity.getEnergy().intValue()); // This is calculated from Work
    assertEquals(513, activity.getEnergyTotal().intValue()); // This is per the device
    assertEquals(36, activity.getSumActivityTime().intValue());
    assertEquals(36, activity.getSumRideTime().intValue());
    assertEquals(0, activity.getOdometer().intValue());

    // check heart rate limits
    assertEquals(6, activity.getHeartRateLimits().size());
    assertTrue(activity.getHeartRateLimits().get(0).isAbsoluteRange());
    assertEquals((short) 191, activity.getHeartRateLimits().get(0).getUpperHeartRate());
    assertEquals((short) 172, activity.getHeartRateLimits().get(0).getLowerHeartRate());
    assertEquals((36 * 60) + 11, activity.getHeartRateLimits().get(0).getTimeBelow().intValue());
    assertEquals((0 * 60) + 0, activity.getHeartRateLimits().get(0).getTimeWithin());
    assertEquals((0 * 60) + 0, activity.getHeartRateLimits().get(0).getTimeAbove().intValue());

    assertTrue(activity.getHeartRateLimits().get(1).isAbsoluteRange());
    assertEquals((short) 171, activity.getHeartRateLimits().get(1).getUpperHeartRate());
    assertEquals((short) 153, activity.getHeartRateLimits().get(1).getLowerHeartRate());
    assertEquals((26 * 60) + 55, activity.getHeartRateLimits().get(1).getTimeBelow().intValue());
    assertEquals((9 * 60) + 16, activity.getHeartRateLimits().get(1).getTimeWithin());
    assertEquals((0 * 60) + 0, activity.getHeartRateLimits().get(1).getTimeAbove().intValue());

    assertTrue(activity.getHeartRateLimits().get(2).isAbsoluteRange());
    assertEquals((short) 152, activity.getHeartRateLimits().get(2).getUpperHeartRate());
    assertEquals((short) 134, activity.getHeartRateLimits().get(2).getLowerHeartRate());
    assertEquals((8 * 60) + 33, activity.getHeartRateLimits().get(2).getTimeBelow().intValue());
    assertEquals((18 * 60) + 22, activity.getHeartRateLimits().get(2).getTimeWithin());
    assertEquals((9 * 60) + 16, activity.getHeartRateLimits().get(2).getTimeAbove().intValue());

    assertTrue(activity.getHeartRateLimits().get(3).isAbsoluteRange());
    assertEquals((short) 133, activity.getHeartRateLimits().get(3).getUpperHeartRate());
    assertEquals((short) 115, activity.getHeartRateLimits().get(3).getLowerHeartRate());
    assertEquals((4 * 60) + 00, activity.getHeartRateLimits().get(3).getTimeBelow().intValue());
    assertEquals((4 * 60) + 33, activity.getHeartRateLimits().get(3).getTimeWithin());
    assertEquals((27 * 60) + 38, activity.getHeartRateLimits().get(3).getTimeAbove().intValue());

    assertTrue(activity.getHeartRateLimits().get(4).isAbsoluteRange());
    assertEquals((short) 114, activity.getHeartRateLimits().get(4).getUpperHeartRate());
    assertEquals((short) 96, activity.getHeartRateLimits().get(4).getLowerHeartRate());
    assertEquals((0 * 60) + 32, activity.getHeartRateLimits().get(4).getTimeBelow().intValue());
    assertEquals((3 * 60) + 28, activity.getHeartRateLimits().get(4).getTimeWithin());
    assertEquals((32 * 60) + 11, activity.getHeartRateLimits().get(4).getTimeAbove().intValue());

    assertTrue(activity.getHeartRateLimits().get(5).isAbsoluteRange());
    assertEquals((short) 159, activity.getHeartRateLimits().get(5).getUpperHeartRate());
    assertEquals((short) 150, activity.getHeartRateLimits().get(5).getLowerHeartRate());
    assertEquals((21 * 60) + 15, activity.getHeartRateLimits().get(5).getTimeBelow().intValue());
    assertEquals((14 * 60) + 44, activity.getHeartRateLimits().get(5).getTimeWithin());
    assertEquals((0 * 60) + 12, activity.getHeartRateLimits().get(5).getTimeAbove().intValue());

    // check lap data (first, two from middle and last only)
    float delta = 0.001f;
    assertEquals(activity.getLapList().size(), 12);
    assertEquals(activity.getLapList().get(0).getTimeSplit(), 10 * ((0 * 60 * 60) + (3 * 60) + 45) + 4);
    assertNull(activity.getLapList().get(0).getHeartRateSplit());
    assertEquals(activity.getLapList().get(0).getHeartRateAVG().intValue(), 98);
    assertNull(activity.getLapList().get(0).getHeartRateMax());
    assertEquals(
        (float) (36 * 402.336 / (10 * ((0 * 60 * 60) + (3 * 60) + 45) + 4.9)),
        activity.getLapList().get(0).getSpeed().getSpeedAVG(),
        delta);
    assertEquals((short) 402, activity.getLapList().get(0).getSpeed().getDistance());
    assertNull(activity.getLapList().get(0).getAltitude());
    assertEquals(25, activity.getLapList().get(0).getTemperature().getTemperature());

    assertEquals(activity.getLapList().get(2).getTimeSplit(), 10 * ((0 * 60 * 60) + (9 * 60) + 2) + 1);
    assertNull(activity.getLapList().get(2).getHeartRateSplit());
    assertEquals(activity.getLapList().get(2).getHeartRateAVG().intValue(), 151);
    assertNull(activity.getLapList().get(2).getHeartRateMax());
    assertEquals((float) (36 * 402.336 / (1653.8)), activity.getLapList().get(2).getSpeed().getSpeedAVG(), delta);
    assertEquals((short) 1207, activity.getLapList().get(2).getSpeed().getDistance());
    assertNull(activity.getLapList().get(2).getAltitude());
    assertEquals(25, activity.getLapList().get(2).getTemperature().getTemperature());

    assertEquals(activity.getLapList().get(4).getTimeSplit(), 10 * ((0 * 60 * 60) + (15 * 60) + 3) + 3);
    assertNull(activity.getLapList().get(4).getHeartRateSplit());
    assertEquals(activity.getLapList().get(4).getHeartRateAVG().intValue(), 148);
    assertNull(activity.getLapList().get(4).getHeartRateMax());
    assertEquals((float) (36 * 402.336 / (1801.5)), activity.getLapList().get(4).getSpeed().getSpeedAVG(), delta);
    assertEquals((short) 2011, activity.getLapList().get(4).getSpeed().getDistance());
    assertNull(activity.getLapList().get(4).getAltitude());
    assertEquals(25, activity.getLapList().get(4).getTemperature().getTemperature());

    assertEquals(activity.getLapList().get(11).getTimeSplit(), 10 * ((0 * 60 * 60) + (36 * 60) + 11) + 8);
    assertNull(activity.getLapList().get(11).getHeartRateSplit());
    assertEquals(activity.getLapList().get(11).getHeartRateAVG().intValue(), 138);
    assertNull(activity.getLapList().get(11).getHeartRateMax());
    assertEquals((float) (36 * 402.336 / (1985.9)), activity.getLapList().get(11).getSpeed().getSpeedAVG(), delta);
    assertEquals((short) 4828, activity.getLapList().get(11).getSpeed().getDistance());
    assertNull(activity.getLapList().get(11).getAltitude());
    assertEquals(25, activity.getLapList().get(11).getTemperature().getTemperature());

    // check sample data (first, two from middle and last only)
    assertEquals(activity.getSampleList().size(), 1099);
    assertEquals(activity.getSampleList().get(0).getHeartRate().intValue(), 66);
    assertNull(activity.getSampleList().get(0).getAltitude());
    assertNull(activity.getSampleList().get(0).getSpeed());
    assertNull(activity.getSampleList().get(0).getCadence());
    assertNull(activity.getSampleList().get(0).getDistance());

    assertEquals(activity.getSampleList().get(333).getHeartRate().intValue(), 149);
    assertNull(activity.getSampleList().get(333).getAltitude());
    assertNull(activity.getSampleList().get(333).getSpeed());
    assertNull(activity.getSampleList().get(333).getCadence());
    assertNull(activity.getSampleList().get(333).getDistance());

    assertEquals(activity.getSampleList().get(555).getHeartRate().intValue(), 147);
    assertNull(activity.getSampleList().get(555).getAltitude());
    assertNull(activity.getSampleList().get(555).getSpeed());
    assertNull(activity.getSampleList().get(555).getCadence());
    assertNull(activity.getSampleList().get(555).getDistance());

    assertEquals(activity.getSampleList().get(1098).getHeartRate().intValue(), 130);
    assertNull(activity.getSampleList().get(1098).getAltitude());
    assertNull(activity.getSampleList().get(1098).getSpeed());
    assertNull(activity.getSampleList().get(1098).getCadence());
    assertNull(activity.getSampleList().get(1098).getDistance());
  }

  /** This method tests the parser with an Timex Global Trainer Pwx Workout file. */
  @Test
  public void testParseTimexGlobalTrainerPwxWorkoutFile() throws AVException {
    // parse activity file
    AVActivity activity = parser.parseActivity("misc/testdata/timex-globaltrainer-pwx/Timex_Global_Trainer_5Laps.pwx");

    // check activity data
    assertEquals(activity.getFileType(), AVActivity.ActivityFileType.TIMEX_PWX);
    assertEquals("Timex Global Trainer", activity.getDeviceName());
    assertEquals(LocalDateTime.of(2010, 9, 9, 17, 53, 21), activity.getDateTime());
    assertEquals("Bike", activity.getSportType());
    assertTrue(activity.getRecordingMode().isHeartRate());
    assertTrue(activity.getRecordingMode().isHeartRate());
    assertEquals(true, activity.getRecordingMode().isAltitude());
    assertEquals(true, activity.getRecordingMode().isSpeed());
    assertEquals(false, activity.getRecordingMode().isCadence());
    assertEquals(false, activity.getRecordingMode().isPower());
    assertNull(activity.getRecordingMode().getBikeNumber());
    assertEquals(10 * ((0 * 60 * 60) + (10 * 60) + 06) + 0, activity.getDuration().intValue());
    assertEquals(2, activity.getRecordingInterval().intValue());
    assertEquals(145, activity.getHeartRateAVG().intValue());
    assertEquals(197, activity.getHeartRateMax().intValue());
    assertEquals(activity.getSpeed().getDistance(), 5319);
    assertEquals(activity.getSpeed().getSpeedAvg(), 31.550005, .001);
    assertEquals(activity.getSpeed().getSpeedMax(), 39.579838, .001);
    assertEquals(activity.getCadence(), null);
    assertEquals(activity.getAltitude().getAltitudeMin(), 0);
    assertEquals(activity.getAltitude().getAltitudeMax(), 59);
    assertEquals(activity.getAltitude().getAltitudeAvg(), 0); // Global Trainer doesn't provide this data.
    assertEquals(activity.getAltitude().getAscent(), 52);
    assertEquals(activity.getTemperature(), null);
    assertEquals(108, activity.getEnergy().intValue()); // This is calculated from Work
    assertNull(activity.getEnergyTotal()); // This is per the device
    assertEquals(10, activity.getSumActivityTime().intValue());
    assertEquals(10, activity.getSumRideTime().intValue());
    assertEquals(5.319, activity.getOdometer(), .4);

    // check heart rate limits
    assertEquals(6, activity.getHeartRateLimits().size());
    assertTrue(activity.getHeartRateLimits().get(5).isAbsoluteRange());
    assertEquals((short) 200, activity.getHeartRateLimits().get(5).getUpperHeartRate());
    assertEquals((short) 175, activity.getHeartRateLimits().get(5).getLowerHeartRate());
    assertEquals((8 * 60) + 27, activity.getHeartRateLimits().get(5).getTimeBelow().intValue());
    assertEquals((1 * 60) + 39, activity.getHeartRateLimits().get(5).getTimeWithin());
    assertEquals((0 * 60) + 0, activity.getHeartRateLimits().get(5).getTimeAbove().intValue());

    assertTrue(activity.getHeartRateLimits().get(4).isAbsoluteRange());
    assertEquals((short) 175, activity.getHeartRateLimits().get(4).getUpperHeartRate());
    assertEquals((short) 150, activity.getHeartRateLimits().get(4).getLowerHeartRate());
    assertEquals((6 * 60) + 36, activity.getHeartRateLimits().get(4).getTimeBelow().intValue());
    assertEquals((1 * 60) + 51, activity.getHeartRateLimits().get(4).getTimeWithin());
    assertEquals((1 * 60) + 39, activity.getHeartRateLimits().get(4).getTimeAbove().intValue());

    assertTrue(activity.getHeartRateLimits().get(3).isAbsoluteRange());
    assertEquals((short) 150, activity.getHeartRateLimits().get(3).getUpperHeartRate());
    assertEquals((short) 125, activity.getHeartRateLimits().get(3).getLowerHeartRate());
    assertEquals((0 * 60) + 59, activity.getHeartRateLimits().get(3).getTimeBelow().intValue());
    assertEquals((5 * 60) + 46, activity.getHeartRateLimits().get(3).getTimeWithin());
    assertEquals((3 * 60) + 20, activity.getHeartRateLimits().get(3).getTimeAbove().intValue());

    assertTrue(activity.getHeartRateLimits().get(2).isAbsoluteRange());
    assertEquals((short) 125, activity.getHeartRateLimits().get(2).getUpperHeartRate());
    assertEquals((short) 100, activity.getHeartRateLimits().get(2).getLowerHeartRate());
    assertEquals((0 * 60) + 14, activity.getHeartRateLimits().get(2).getTimeBelow().intValue());
    assertEquals((0 * 60) + 55, activity.getHeartRateLimits().get(2).getTimeWithin());
    assertEquals((8 * 60) + 57, activity.getHeartRateLimits().get(2).getTimeAbove().intValue());

    assertTrue(activity.getHeartRateLimits().get(1).isAbsoluteRange());
    assertEquals((short) 100, activity.getHeartRateLimits().get(1).getUpperHeartRate());
    assertEquals((short) 75, activity.getHeartRateLimits().get(1).getLowerHeartRate());
    assertEquals((0 * 60) + 0, activity.getHeartRateLimits().get(1).getTimeBelow().intValue());
    assertEquals((0 * 60) + 14, activity.getHeartRateLimits().get(1).getTimeWithin());
    assertEquals((9 * 60) + 52, activity.getHeartRateLimits().get(1).getTimeAbove().intValue());

    assertTrue(activity.getHeartRateLimits().get(0).isAbsoluteRange());
    assertEquals((short) 75, activity.getHeartRateLimits().get(0).getUpperHeartRate());
    assertEquals((short) 50, activity.getHeartRateLimits().get(0).getLowerHeartRate());
    assertEquals((0 * 60) + 0, activity.getHeartRateLimits().get(0).getTimeBelow().intValue());
    assertEquals((0 * 60) + 0, activity.getHeartRateLimits().get(0).getTimeWithin());
    assertEquals((10 * 60) + 6, activity.getHeartRateLimits().get(0).getTimeAbove().intValue());

    // check last lap data
    assertEquals(activity.getLapList().size(), 5);
    assertEquals(activity.getLapList().get(4).getTimeSplit(), 10 * ((0 * 60 * 60) + (10 * 60) + 6) + 9);
    assertNull(activity.getLapList().get(4).getHeartRateSplit());
    assertEquals(activity.getLapList().get(4).getHeartRateAVG().intValue(), 128);
    assertEquals(activity.getLapList().get(4).getHeartRateMax().intValue(), 135);
    assertEquals((float) (32.86), activity.getLapList().get(4).getSpeed().getSpeedAVG(), .01);
    assertEquals((short) 5316, activity.getLapList().get(4).getSpeed().getDistance());
    assertEquals(26, activity.getLapList().get(4).getAltitude().getAltitude());
    assertEquals(26, activity.getLapList().get(4).getAltitude().getAscent());
    assertEquals(25, activity.getLapList().get(4).getTemperature().getTemperature());

    // check sample data (first, two from middle and last only)
    assertEquals(activity.getSampleList().size(), 300);
    assertEquals(activity.getSampleList().get(0).getHeartRate().intValue(), 76);
    assertEquals(activity.getSampleList().get(0).getAltitude().intValue(), 38);
    assertEquals(activity.getSampleList().get(0).getSpeed(), 1.56, 0.01f);
    assertNull(activity.getSampleList().get(0).getCadence());
    assertEquals(activity.getSampleList().get(0).getDistance().intValue(), 0);

    assertEquals(activity.getSampleList().get(5).getHeartRate().intValue(), 90);
    assertEquals(activity.getSampleList().get(5).getAltitude().intValue(), 39);
    assertEquals(activity.getSampleList().get(5).getSpeed(), 17.89, .1f);
    assertNull(activity.getSampleList().get(5).getCadence());
    assertEquals(activity.getSampleList().get(5).getDistance().intValue(), 28);

    assertEquals(activity.getSampleList().get(299).getHeartRate().intValue(), 124);
    assertEquals(activity.getSampleList().get(299).getAltitude().intValue(), 13);
    assertEquals(activity.getSampleList().get(299).getSpeed(), 10.17f, 0.01f);
    assertNull(activity.getSampleList().get(299).getCadence());
    assertEquals(activity.getSampleList().get(299).getDistance().intValue(), 5310);
  }

  /** This method tests the parser with an Timex Ironman Run Trainer Pwx workout file. */
  @Test
  public void testParseTimexRunTrainerPwxFile() throws AVException {
    // parse activity file
    AVActivity activity =
        parser.parseActivity("misc/testdata/timex-runtrainer-pwx/Timex_Run_Trainer_2013_01_01_08_22_52.pwx");

    // check activity data
    assertEquals(activity.getFileType(), AVActivity.ActivityFileType.TIMEX_PWX);
    assertEquals("Timex Run Trainer", activity.getDeviceName());
    assertEquals(LocalDateTime.of(2013, 1, 1, 8, 22, 52), activity.getDateTime());
    assertEquals("Run", activity.getSportType());
    assertTrue(activity.getRecordingMode().isHeartRate());
    assertTrue(activity.getRecordingMode().isHeartRate());
    assertEquals(true, activity.getRecordingMode().isAltitude());
    assertEquals(true, activity.getRecordingMode().isSpeed());
    assertEquals(false, activity.getRecordingMode().isCadence());
    assertEquals(false, activity.getRecordingMode().isPower());
    assertNull(activity.getRecordingMode().getBikeNumber());
    assertEquals(39 * 60 * 10 + 41 * 10 + 0, activity.getDuration().intValue());
    assertEquals(2, activity.getRecordingInterval().intValue());
    assertEquals(141, activity.getHeartRateAVG().intValue());
    assertEquals(159, activity.getHeartRateMax().intValue());
    assertEquals(3869, activity.getSpeed().getDistance());
    assertEquals(5.85, activity.getSpeed().getSpeedAvg(), 0.001);
    assertEquals(7.938, activity.getSpeed().getSpeedMax(), 0.001);
    assertNull(activity.getCadence());
    assertEquals(12, activity.getAltitude().getAltitudeMin());
    assertEquals(44, activity.getAltitude().getAltitudeAvg());
    assertEquals(64, activity.getAltitude().getAltitudeMax());
    assertEquals(117, activity.getAltitude().getAscent());
    assertNull(activity.getTemperature());
    assertEquals(2324, activity.getEnergy().intValue()); // this is probably wrong, proper parsing is unknown yet
    assertNull(activity.getEnergyTotal()); // This is per the device
    assertEquals(39, activity.getSumActivityTime().intValue());
    assertEquals(39, activity.getSumRideTime().intValue());
    assertEquals(3, activity.getOdometer().intValue());

    // check heart rate limits
    assertEquals(6, activity.getHeartRateLimits().size());
    assertTrue(activity.getHeartRateLimits().get(5).isAbsoluteRange());
    assertEquals((short) 200, activity.getHeartRateLimits().get(5).getUpperHeartRate());
    assertEquals((short) 175, activity.getHeartRateLimits().get(5).getLowerHeartRate());
    assertEquals((39 * 60) + 41, activity.getHeartRateLimits().get(5).getTimeBelow().intValue());
    assertEquals((0 * 60) + 0, activity.getHeartRateLimits().get(5).getTimeWithin());
    assertEquals((0 * 60) + 0, activity.getHeartRateLimits().get(5).getTimeAbove().intValue());

    assertTrue(activity.getHeartRateLimits().get(4).isAbsoluteRange());
    assertEquals((short) 175, activity.getHeartRateLimits().get(4).getUpperHeartRate());
    assertEquals((short) 150, activity.getHeartRateLimits().get(4).getLowerHeartRate());
    assertEquals((29 * 60) + 57, activity.getHeartRateLimits().get(4).getTimeBelow().intValue());
    assertEquals((9 * 60) + 44, activity.getHeartRateLimits().get(4).getTimeWithin());
    assertEquals((0 * 60) + 0, activity.getHeartRateLimits().get(4).getTimeAbove().intValue());

    assertTrue(activity.getHeartRateLimits().get(3).isAbsoluteRange());
    assertEquals((short) 150, activity.getHeartRateLimits().get(3).getUpperHeartRate());
    assertEquals((short) 125, activity.getHeartRateLimits().get(3).getLowerHeartRate());
    assertEquals((3 * 60) + 33, activity.getHeartRateLimits().get(3).getTimeBelow().intValue());
    assertEquals((27 * 60) + 58, activity.getHeartRateLimits().get(3).getTimeWithin());
    assertEquals((8 * 60) + 10, activity.getHeartRateLimits().get(3).getTimeAbove().intValue());

    assertTrue(activity.getHeartRateLimits().get(2).isAbsoluteRange());
    assertEquals((short) 125, activity.getHeartRateLimits().get(2).getUpperHeartRate());
    assertEquals((short) 100, activity.getHeartRateLimits().get(2).getLowerHeartRate());
    assertEquals((0 * 60) + 9, activity.getHeartRateLimits().get(2).getTimeBelow().intValue());
    assertEquals((4 * 60) + 0, activity.getHeartRateLimits().get(2).getTimeWithin());
    assertEquals((35 * 60) + 32, activity.getHeartRateLimits().get(2).getTimeAbove().intValue());

    assertTrue(activity.getHeartRateLimits().get(1).isAbsoluteRange());
    assertEquals((short) 100, activity.getHeartRateLimits().get(1).getUpperHeartRate());
    assertEquals((short) 75, activity.getHeartRateLimits().get(1).getLowerHeartRate());
    assertEquals((0 * 60) + 0, activity.getHeartRateLimits().get(1).getTimeBelow().intValue());
    assertEquals((0 * 60) + 9, activity.getHeartRateLimits().get(1).getTimeWithin());
    assertEquals((39 * 60) + 32, activity.getHeartRateLimits().get(1).getTimeAbove().intValue());

    assertTrue(activity.getHeartRateLimits().get(0).isAbsoluteRange());
    assertEquals((short) 75, activity.getHeartRateLimits().get(0).getUpperHeartRate());
    assertEquals((short) 50, activity.getHeartRateLimits().get(0).getLowerHeartRate());
    assertEquals((0 * 60) + 0, activity.getHeartRateLimits().get(0).getTimeBelow().intValue());
    assertEquals((0 * 60) + 0, activity.getHeartRateLimits().get(0).getTimeWithin());
    assertEquals((39 * 60) + 41, activity.getHeartRateLimits().get(0).getTimeAbove().intValue());

    // check last lap data
    assertEquals(1, activity.getLapList().size());
    assertEquals(39 * 60 * 10 + 41 * 10 + 2, activity.getLapList().get(0).getTimeSplit());
    assertNull(activity.getLapList().get(0).getHeartRateSplit());
    assertNull(activity.getLapList().get(0).getHeartRateAVG());
    assertNull(activity.getLapList().get(0).getHeartRateMax());
    assertEquals(5.85f, activity.getLapList().get(0).getSpeed().getSpeedAVG(), 0.01);
    assertEquals(3868, activity.getLapList().get(0).getSpeed().getDistance());
    assertNull(activity.getLapList().get(0).getAltitude());
    assertEquals(25, activity.getLapList().get(0).getTemperature().getTemperature());

    // check sample data (first, two from middle and last only)
    assertEquals(1191, activity.getSampleList().size());
    assertEquals(1 * 1000, activity.getSampleList().get(0).getTimestamp().intValue());
    assertEquals(93, activity.getSampleList().get(0).getHeartRate().intValue());
    assertEquals(16, activity.getSampleList().get(0).getAltitude().intValue());
    assertEquals(0f, activity.getSampleList().get(0).getSpeed(), 0.01f);
    assertNull(activity.getSampleList().get(0).getCadence());
    assertEquals(0, activity.getSampleList().get(0).getDistance().intValue());

    assertEquals((16 * 60 + 41) * 1000, activity.getSampleList().get(500).getTimestamp().intValue());
    assertEquals(136, activity.getSampleList().get(500).getHeartRate().intValue());
    assertEquals(51, activity.getSampleList().get(500).getAltitude().intValue());
    assertEquals(5.19f, activity.getSampleList().get(500).getSpeed(), 0.01f);
    assertNull(activity.getSampleList().get(500).getCadence());
    assertEquals(1608, activity.getSampleList().get(500).getDistance().intValue());

    assertEquals((39 * 60 + 41) * 1000, activity.getSampleList().get(1190).getTimestamp().intValue());
    assertEquals(141, activity.getSampleList().get(1190).getHeartRate().intValue());
    assertEquals(38, activity.getSampleList().get(1190).getAltitude().intValue());
    assertEquals(5.49f, activity.getSampleList().get(1190).getSpeed(), 0.01f);
    assertNull(activity.getSampleList().get(1190).getCadence());
    assertEquals(3869, activity.getSampleList().get(1190).getDistance().intValue());
  }
}
