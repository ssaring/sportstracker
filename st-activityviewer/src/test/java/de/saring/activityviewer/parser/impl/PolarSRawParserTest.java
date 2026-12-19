package de.saring.activityviewer.parser.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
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
 * This class contains all unit tests for the PolarSRawParser class.
 *
 * @author Stefan Saring
 */
public class PolarSRawParserTest {

  /** Instance to be tested. */
  private AbstractActivityParser parser;

  /** This method initializes the environment for testing. */
  @BeforeEach
  public void setUp() throws Exception {
    parser = new PolarSRawParser();
  }

  /** This method must fail on parsing an exerise file which doesn't exists. */
  @Test
  public void testParseActivityMissingFile() {
    assertThrows(AVException.class, () -> parser.parseActivity("missing-file.srd"));
  }

  /**
   * This method tests the parser with an Polar S610 raw activity file recorded in metric units. This test is taken from
   * the C# test class so the code could be better :-)
   */
  @Test
  public void testParseS610ActivityWithMetricUnits() throws AVException {
    // parse activity file
    AVActivity activity = parser.parseActivity("misc/testdata/s610/ma_br_20040912T072607.srd");

    // check activity data
    assertEquals(activity.getFileType(), AVActivity.ActivityFileType.S610RAW);
    assertEquals("Polar S6xx/S7xx Series", activity.getDeviceName());
    assertEquals(LocalDateTime.of(2004, 9, 12, 7, 26, 7), activity.getDateTime());
    assertEquals(activity.getSportType(), "TB2    ");
    assertTrue(activity.getRecordingMode().isHeartRate());
    assertEquals(activity.getRecordingMode().isAltitude(), false);
    assertEquals(activity.getRecordingMode().isSpeed(), false);
    assertEquals(activity.getRecordingMode().isCadence(), false);
    assertEquals(activity.getRecordingMode().isPower(), false);
    assertNull(activity.getRecordingMode().getBikeNumber());
    assertEquals(activity.getDuration().intValue(), (1 * 60 * 60 * 10) + (36 * 60 * 10) + 50 * 10 + 8);
    assertEquals(activity.getRecordingInterval().intValue(), 5);
    assertEquals(activity.getHeartRateAVG().intValue(), 158);
    assertEquals(activity.getHeartRateMax().intValue(), 176);
    assertEquals(activity.getSpeed(), null);
    assertEquals(activity.getCadence(), null);
    assertEquals(activity.getAltitude(), null);
    assertEquals(activity.getTemperature(), null);
    assertEquals(activity.getEnergy().intValue(), 1214);
    assertEquals(activity.getEnergyTotal().intValue(), 22552);
    assertEquals(activity.getSumActivityTime().intValue(), (25 * 60) + 58);
    assertNull(activity.getSumRideTime());
    assertNull(activity.getOdometer());

    // check heart rate limits
    assertEquals(activity.getHeartRateLimits().size(), 3);
    assertTrue(activity.getHeartRateLimits().get(0).isAbsoluteRange());
    assertEquals(activity.getHeartRateLimits().get(0).getLowerHeartRate(), (short) 143);
    assertEquals(activity.getHeartRateLimits().get(0).getUpperHeartRate(), (short) 162);
    assertEquals(activity.getHeartRateLimits().get(0).getTimeBelow().intValue(), (0 * 60 * 60) + (2 * 60) + 11);
    assertEquals(activity.getHeartRateLimits().get(0).getTimeWithin(), (1 * 60 * 60) + (17 * 60) + 34);
    assertEquals(activity.getHeartRateLimits().get(0).getTimeAbove().intValue(), (0 * 60 * 60) + (17 * 60) + 5);

    assertTrue(activity.getHeartRateLimits().get(1).isAbsoluteRange());
    assertEquals(activity.getHeartRateLimits().get(1).getLowerHeartRate(), (short) 80);
    assertEquals(activity.getHeartRateLimits().get(1).getUpperHeartRate(), (short) 160);
    assertEquals(activity.getHeartRateLimits().get(1).getTimeBelow().intValue(), (0 * 60 * 60) + (0 * 60) + 0);
    assertEquals(activity.getHeartRateLimits().get(1).getTimeWithin(), (0 * 60 * 60) + (0 * 60) + 0);
    assertEquals(activity.getHeartRateLimits().get(1).getTimeAbove().intValue(), (0 * 60 * 60) + (0 * 60) + 0);

    assertTrue(activity.getHeartRateLimits().get(2).isAbsoluteRange());
    assertEquals(activity.getHeartRateLimits().get(2).getLowerHeartRate(), (short) 80);
    assertEquals(activity.getHeartRateLimits().get(2).getUpperHeartRate(), (short) 160);
    assertEquals(activity.getHeartRateLimits().get(2).getTimeBelow().intValue(), (0 * 60 * 60) + (0 * 60) + 0);
    assertEquals(activity.getHeartRateLimits().get(2).getTimeWithin(), (0 * 60 * 60) + (0 * 60) + 0);
    assertEquals(activity.getHeartRateLimits().get(2).getTimeAbove().intValue(), (0 * 60 * 60) + (0 * 60) + 0);

    // check lap data (first and last lap only)
    assertEquals(activity.getLapList().size(), 3);
    assertEquals(activity.getLapList().get(0).getTimeSplit(), (0 * 60 * 60 * 10) + (50 * 60 * 10) + (17 * 10) + 2);
    assertEquals(activity.getLapList().get(0).getHeartRateSplit().intValue(), 165);
    assertEquals(activity.getLapList().get(0).getHeartRateAVG().intValue(), 157);
    assertEquals(activity.getLapList().get(0).getHeartRateMax().intValue(), 176);
    assertEquals(activity.getLapList().get(0).getSpeed(), null);
    assertEquals(activity.getLapList().get(0).getAltitude(), null);
    assertEquals(activity.getLapList().get(0).getTemperature(), null);

    assertEquals(activity.getLapList().get(2).getTimeSplit(), (1 * 60 * 60 * 10) + (36 * 60 * 10) + (50 * 10) + 8);
    assertEquals(activity.getLapList().get(2).getHeartRateSplit().intValue(), 159);
    assertEquals(activity.getLapList().get(2).getHeartRateAVG().intValue(), 160);
    assertEquals(activity.getLapList().get(2).getHeartRateMax().intValue(), 171);
    assertEquals(activity.getLapList().get(2).getSpeed(), null);
    assertEquals(activity.getLapList().get(2).getAltitude(), null);
    assertEquals(activity.getLapList().get(2).getTemperature(), null);

    // check sample data (first, two from middle and last only)
    assertEquals(activity.getSampleList().size(), 1163);
    assertEquals(0L, activity.getSampleList().get(0).getTimestamp().longValue());
    assertEquals(activity.getSampleList().get(0).getHeartRate().intValue(), 109);
    assertNull(activity.getSampleList().get(0).getAltitude());
    assertNull(activity.getSampleList().get(0).getSpeed());
    assertNull(activity.getSampleList().get(0).getCadence());
    assertNull(activity.getSampleList().get(0).getDistance());

    assertEquals(240 * 5 * 1000L, activity.getSampleList().get(240).getTimestamp().longValue());
    assertEquals(activity.getSampleList().get(240).getHeartRate().intValue(), 160);
    assertNull(activity.getSampleList().get(240).getAltitude());
    assertNull(activity.getSampleList().get(240).getSpeed());
    assertNull(activity.getSampleList().get(240).getCadence());
    assertNull(activity.getSampleList().get(240).getDistance());

    assertEquals(480 * 5 * 1000L, activity.getSampleList().get(480).getTimestamp().longValue());
    assertEquals(activity.getSampleList().get(480).getHeartRate().intValue(), 161);
    assertNull(activity.getSampleList().get(480).getAltitude());
    assertNull(activity.getSampleList().get(480).getSpeed());
    assertNull(activity.getSampleList().get(480).getCadence());
    assertNull(activity.getSampleList().get(480).getDistance());

    assertEquals(1162 * 5 * 1000L, activity.getSampleList().get(1162).getTimestamp().longValue());
    assertEquals(activity.getSampleList().get(1162).getHeartRate().intValue(), 159);
    assertNull(activity.getSampleList().get(1162).getAltitude());
    assertNull(activity.getSampleList().get(1162).getSpeed());
    assertNull(activity.getSampleList().get(1162).getCadence());
    assertNull(activity.getSampleList().get(1162).getDistance());
  }

  /** This method tests the parser with an cycling activity file recorded in metric units from Polar S710. */
  @Test
  public void testParseS710CyclingActivityWithMetricUnits() throws AVException {

    // parse activity file
    AVActivity activity = parser.parseActivity("misc/testdata/s710/cycling-metric.srd");

    // check activity data
    assertEquals(AVActivity.ActivityFileType.S710RAW, activity.getFileType());
    assertEquals("Polar S6xx/S7xx Series", activity.getDeviceName());
    assertEquals(LocalDateTime.of(2002, 11, 20, 14, 7, 44), activity.getDateTime());
    assertEquals("ExeSet1", activity.getSportType());
    assertEquals((1 * 60 * 60 * 10) + (13 * 60 * 10) + 34 * 10 + 3, activity.getDuration().intValue());
    assertTrue(activity.getRecordingMode().isHeartRate());
    assertTrue(activity.getRecordingMode().isAltitude());
    assertTrue(activity.getRecordingMode().isSpeed());
    assertFalse(activity.getRecordingMode().isCadence());
    assertFalse(activity.getRecordingMode().isPower());
    assertEquals(2, activity.getRecordingMode().getBikeNumber().intValue());
    assertEquals(15, activity.getRecordingInterval().intValue());
    assertEquals(135, activity.getHeartRateAVG().intValue());
    assertEquals(232, activity.getHeartRateMax().intValue());
    assertEquals(251, Math.round(activity.getSpeed().getSpeedAvg() * 10));
    assertEquals(1093, Math.round(activity.getSpeed().getSpeedMax() * 10));
    assertEquals(29900, activity.getSpeed().getDistance());
    assertNull(activity.getCadence());
    assertEquals((short) 215, activity.getAltitude().getAltitudeMin(), 215);
    assertEquals((short) 253, activity.getAltitude().getAltitudeAvg(), 253);
    assertEquals((short) 300, activity.getAltitude().getAltitudeMax(), 300);
    assertEquals((short) 3, activity.getTemperature().getTemperatureMin(), 3);
    assertEquals((short) 3, activity.getTemperature().getTemperatureAvg(), 3);
    assertEquals((short) 5, activity.getTemperature().getTemperatureMax(), 5);
    assertEquals(591, activity.getEnergy().intValue());
    assertEquals(24099, activity.getEnergyTotal().intValue());
    assertEquals((56 * 60) + 34, activity.getSumActivityTime().intValue());
    assertEquals((42 * 60) + 56, activity.getSumRideTime().intValue());
    assertEquals(1024, activity.getOdometer().intValue());

    // check heart rate limits
    assertEquals(3, activity.getHeartRateLimits().size(), 3);
    assertTrue(activity.getHeartRateLimits().get(0).isAbsoluteRange());
    assertEquals((short) 120, activity.getHeartRateLimits().get(0).getLowerHeartRate(), 120);
    assertEquals((short) 155, activity.getHeartRateLimits().get(0).getUpperHeartRate(), 155);
    assertEquals((0 * 60 * 60) + (5 * 60) + 32, activity.getHeartRateLimits().get(0).getTimeBelow().intValue());
    assertEquals((1 * 60 * 60) + (3 * 60) + 19, activity.getHeartRateLimits().get(0).getTimeWithin());
    assertEquals((0 * 60 * 60) + (4 * 60) + 43, activity.getHeartRateLimits().get(0).getTimeAbove().intValue());

    assertTrue(activity.getHeartRateLimits().get(1).isAbsoluteRange());
    assertEquals((short) 80, activity.getHeartRateLimits().get(1).getLowerHeartRate(), 80);
    assertEquals((short) 160, activity.getHeartRateLimits().get(1).getUpperHeartRate(), 160);
    assertEquals((0 * 60 * 60) + (0 * 60) + 0, activity.getHeartRateLimits().get(1).getTimeBelow().intValue());
    assertEquals((1 * 60 * 60) + (10 * 60) + 55, activity.getHeartRateLimits().get(1).getTimeWithin());
    assertEquals((0 * 60 * 60) + (2 * 60) + 39, activity.getHeartRateLimits().get(1).getTimeAbove().intValue());

    assertTrue(activity.getHeartRateLimits().get(2).isAbsoluteRange());
    assertEquals((short) 80, activity.getHeartRateLimits().get(2).getLowerHeartRate(), 80);
    assertEquals((short) 160, activity.getHeartRateLimits().get(2).getUpperHeartRate(), 160);
    assertEquals((0 * 60 * 60) + (0 * 60) + 0, activity.getHeartRateLimits().get(2).getTimeBelow().intValue());
    assertEquals((1 * 60 * 60) + (10 * 60) + 55, activity.getHeartRateLimits().get(2).getTimeWithin());
    assertEquals((0 * 60 * 60) + (2 * 60) + 39, activity.getHeartRateLimits().get(2).getTimeAbove().intValue());

    // check lap data (first, one from middle and last lap only)
    assertEquals(5, activity.getLapList().size());
    assertEquals((0 * 60 * 60 * 10) + (06 * 60 * 10) + (59 * 10) + 2, activity.getLapList().get(0).getTimeSplit());
    assertEquals(136, activity.getLapList().get(0).getHeartRateSplit().intValue());
    assertEquals(128, activity.getLapList().get(0).getHeartRateAVG().intValue());
    assertEquals(152, activity.getLapList().get(0).getHeartRateMax().intValue());
    assertEquals(141, Math.round(activity.getLapList().get(0).getSpeed().getSpeedEnd() * 10));
    assertEquals(258, Math.round(activity.getLapList().get(0).getSpeed().getSpeedAVG() * 10));
    assertEquals(3 * 1000, activity.getLapList().get(0).getSpeed().getDistance());
    assertNull(activity.getLapList().get(0).getSpeed().getCadence());
    assertEquals((short) 231, activity.getLapList().get(0).getAltitude().getAltitude());
    assertEquals(25, activity.getLapList().get(0).getAltitude().getAscent());
    assertEquals((short) 4, activity.getLapList().get(0).getTemperature().getTemperature());

    assertEquals((0 * 60 * 60 * 10) + (40 * 60 * 10) + (18 * 10) + 8, activity.getLapList().get(2).getTimeSplit());
    assertEquals(136, activity.getLapList().get(2).getHeartRateSplit().intValue());
    assertEquals(134, activity.getLapList().get(2).getHeartRateAVG().intValue());
    assertEquals(168, activity.getLapList().get(2).getHeartRateMax().intValue());
    assertEquals(193, Math.round(activity.getLapList().get(2).getSpeed().getSpeedEnd() * 10));
    assertEquals(242, Math.round(activity.getLapList().get(2).getSpeed().getSpeedAVG() * 10));
    assertEquals(15700, activity.getLapList().get(2).getSpeed().getDistance());
    assertNull(activity.getLapList().get(2).getSpeed().getCadence());
    assertEquals((short) 247, activity.getLapList().get(2).getAltitude().getAltitude());
    assertEquals(135, activity.getLapList().get(2).getAltitude().getAscent());
    assertEquals((short) 4, activity.getLapList().get(2).getTemperature().getTemperature());

    assertEquals((1 * 60 * 60 * 10) + (13 * 60 * 10) + (34 * 10) + 3, activity.getLapList().get(4).getTimeSplit());
    assertEquals(123, activity.getLapList().get(4).getHeartRateSplit().intValue());
    assertEquals(121, activity.getLapList().get(4).getHeartRateAVG().intValue());
    assertEquals(123, activity.getLapList().get(4).getHeartRateMax().intValue());
    assertEquals(0 * 10, Math.round(activity.getLapList().get(4).getSpeed().getSpeedEnd() * 10));
    assertEquals(0 * 10, Math.round(activity.getLapList().get(4).getSpeed().getSpeedAVG() * 10));
    assertEquals(29900, activity.getLapList().get(4).getSpeed().getDistance());
    assertNull(activity.getLapList().get(4).getSpeed().getCadence());
    assertEquals((short) 229, activity.getLapList().get(4).getAltitude().getAltitude());
    assertEquals(240, activity.getLapList().get(4).getAltitude().getAscent());
    assertEquals((short) 4, activity.getLapList().get(4).getTemperature().getTemperature());

    // check sample data (first, two from middle and last only)
    assertEquals(295, activity.getSampleList().size());
    assertEquals(0L, activity.getSampleList().get(0).getTimestamp().longValue());
    assertEquals(101, activity.getSampleList().get(0).getHeartRate().intValue());
    assertEquals(240, activity.getSampleList().get(0).getAltitude().intValue());
    assertEquals(42, Math.round(activity.getSampleList().get(0).getSpeed() * 10));
    assertNull(activity.getSampleList().get(0).getCadence());
    assertEquals(0, activity.getSampleList().get(0).getDistance().intValue());

    assertEquals(100 * 15 * 1000L, activity.getSampleList().get(100).getTimestamp().longValue());
    assertEquals(147, activity.getSampleList().get(100).getHeartRate().intValue());
    assertEquals(278, activity.getSampleList().get(100).getAltitude().intValue());
    assertEquals(171, Math.round(activity.getSampleList().get(100).getSpeed() * 10));
    assertNull(activity.getSampleList().get(100).getCadence());
    assertEquals(9479, activity.getSampleList().get(100).getDistance().intValue());

    assertEquals(200 * 15 * 1000L, activity.getSampleList().get(200).getTimestamp().longValue());
    assertEquals(166, activity.getSampleList().get(200).getHeartRate().intValue());
    assertEquals(275, activity.getSampleList().get(200).getAltitude().intValue());
    assertEquals(141, Math.round(activity.getSampleList().get(200).getSpeed() * 10));
    assertNull(activity.getSampleList().get(200).getCadence());
    assertEquals(19256, activity.getSampleList().get(200).getDistance().intValue());

    assertEquals(294 * 15 * 1000L, activity.getSampleList().get(294).getTimestamp().longValue());
    assertEquals(123, activity.getSampleList().get(294).getHeartRate().intValue());
    assertEquals(229, activity.getSampleList().get(294).getAltitude().intValue());
    assertEquals(0, Math.round(activity.getSampleList().get(294).getSpeed() * 10));
    assertNull(activity.getSampleList().get(294).getCadence());
    assertEquals(29900, activity.getSampleList().get(294).getDistance().intValue());
  }

  /**
   * This method tests the parser with an cycling activity file recorded in english units from Polar S710. This test is
   * taken from the C# test class so the code could be better :-)
   */
  @Test
  public void testParseS710CyclingActivityWithEnglishUnits() throws AVException {

    // parse activity file
    AVActivity activity = parser.parseActivity("misc/testdata/s710/cycling-english.srd");

    // check activity data
    assertEquals(activity.getFileType(), AVActivity.ActivityFileType.S710RAW);
    assertEquals("Polar S6xx/S7xx Series", activity.getDeviceName());
    assertEquals(LocalDateTime.of(2002, 11, 20, 13, 10, 42), activity.getDateTime());
    assertEquals(activity.getSportType(), "ExeSet1");
    assertTrue(activity.getRecordingMode().isHeartRate());
    assertEquals(activity.getRecordingMode().isAltitude(), true);
    assertEquals(activity.getRecordingMode().isSpeed(), true);
    assertEquals(activity.getRecordingMode().isCadence(), false);
    assertEquals(activity.getRecordingMode().isPower(), false);
    assertEquals(2, activity.getRecordingMode().getBikeNumber().intValue());
    assertEquals(activity.getDuration().intValue(), (0 * 60 * 60 * 10) + (51 * 60 * 10) + 22 * 10 + 6);
    assertEquals(activity.getRecordingInterval().intValue(), 15);
    assertEquals(activity.getHeartRateAVG().intValue(), 137);
    assertEquals(activity.getHeartRateMax().intValue(), 232);
    assertEquals(Math.round(activity.getSpeed().getSpeedAvg() * 10), 247);
    assertEquals(Math.round(activity.getSpeed().getSpeedMax() * 10), 1076);
    assertEquals(activity.getSpeed().getDistance(), 20921);
    assertEquals(activity.getCadence(), null);
    assertEquals(activity.getAltitude().getAltitudeMin(), (short) 221);
    assertEquals(activity.getAltitude().getAltitudeAvg(), (short) 245);
    assertEquals(activity.getAltitude().getAltitudeMax(), (short) 277);
    assertEquals(activity.getTemperature().getTemperatureMin(), (short) 3);
    assertEquals(activity.getTemperature().getTemperatureAvg(), (short) 4);
    assertEquals(activity.getTemperature().getTemperatureMax(), (short) 15);
    assertEquals(activity.getEnergy().intValue(), 418);
    assertEquals(activity.getEnergyTotal().intValue(), 23508);
    assertEquals(activity.getSumActivityTime().intValue(), (55 * 60) + 21);
    assertEquals(activity.getSumRideTime().intValue(), (41 * 60) + 45);
    assertEquals(activity.getOdometer().intValue(), 993);

    // check heart rate limits
    assertEquals(activity.getHeartRateLimits().size(), 3);
    assertTrue(activity.getHeartRateLimits().get(0).isAbsoluteRange());
    assertEquals(activity.getHeartRateLimits().get(0).getLowerHeartRate(), (short) 120);
    assertEquals(activity.getHeartRateLimits().get(0).getUpperHeartRate(), (short) 155);
    assertEquals(activity.getHeartRateLimits().get(0).getTimeBelow().intValue(), (0 * 60 * 60) + (2 * 60) + 4);
    assertEquals(activity.getHeartRateLimits().get(0).getTimeWithin(), (0 * 60 * 60) + (45 * 60) + 21);
    assertEquals(activity.getHeartRateLimits().get(0).getTimeAbove().intValue(), (0 * 60 * 60) + (3 * 60) + 57);

    assertTrue(activity.getHeartRateLimits().get(1).isAbsoluteRange());
    assertEquals(activity.getHeartRateLimits().get(1).getLowerHeartRate(), (short) 80);
    assertEquals(activity.getHeartRateLimits().get(1).getUpperHeartRate(), (short) 160);
    assertEquals(activity.getHeartRateLimits().get(1).getTimeBelow().intValue(), (0 * 60 * 60) + (0 * 60) + 1);
    assertEquals(activity.getHeartRateLimits().get(1).getTimeWithin(), (0 * 60 * 60) + (48 * 60) + 51);
    assertEquals(activity.getHeartRateLimits().get(1).getTimeAbove().intValue(), (0 * 60 * 60) + (2 * 60) + 30);

    assertTrue(activity.getHeartRateLimits().get(2).isAbsoluteRange());
    assertEquals(activity.getHeartRateLimits().get(2).getLowerHeartRate(), (short) 80);
    assertEquals(activity.getHeartRateLimits().get(2).getUpperHeartRate(), (short) 160);
    assertEquals(activity.getHeartRateLimits().get(2).getTimeBelow().intValue(), (0 * 60 * 60) + (0 * 60) + 1);
    assertEquals(activity.getHeartRateLimits().get(2).getTimeWithin(), (0 * 60 * 60) + (48 * 60) + 51);
    assertEquals(activity.getHeartRateLimits().get(2).getTimeAbove().intValue(), (0 * 60 * 60) + (2 * 60) + 30);

    // check lap data (first, one from middle and last lap only)
    assertEquals(activity.getLapList().size(), 4);
    assertEquals(activity.getLapList().get(0).getTimeSplit(), (0 * 60 * 60 * 10) + (20 * 60 * 10) + (34 * 10) + 6);
    assertEquals(activity.getLapList().get(0).getHeartRateSplit().intValue(), 143);
    assertEquals(activity.getLapList().get(0).getHeartRateAVG().intValue(), 141);
    assertEquals(activity.getLapList().get(0).getHeartRateMax().intValue(), 232);
    assertEquals(Math.round(activity.getLapList().get(0).getSpeed().getSpeedEnd() * 10), 206);
    assertEquals(Math.round(activity.getLapList().get(0).getSpeed().getSpeedAVG() * 10), 230);
    assertEquals(activity.getLapList().get(0).getSpeed().getDistance(), 7886);
    assertNull(activity.getLapList().get(0).getSpeed().getCadence());
    assertEquals(activity.getLapList().get(0).getAltitude().getAltitude(), (short) 273);
    assertEquals(activity.getLapList().get(0).getAltitude().getAscent(), 73);
    assertEquals(activity.getLapList().get(0).getTemperature().getTemperature(), (short) 3);

    assertEquals(activity.getLapList().get(1).getTimeSplit(), (0 * 60 * 60 * 10) + (46 * 60 * 10) + (51 * 10) + 2);
    assertEquals(activity.getLapList().get(1).getHeartRateSplit().intValue(), 129);
    assertEquals(activity.getLapList().get(1).getHeartRateAVG().intValue(), 133);
    assertEquals(activity.getLapList().get(1).getHeartRateMax().intValue(), 160);
    assertEquals(Math.round(activity.getLapList().get(1).getSpeed().getSpeedEnd() * 10), 353);
    assertEquals(Math.round(activity.getLapList().get(1).getSpeed().getSpeedAVG() * 10), 253);
    assertEquals(activity.getLapList().get(1).getSpeed().getDistance(), 18990);
    assertNull(activity.getLapList().get(1).getSpeed().getCadence());
    assertEquals(activity.getLapList().get(1).getAltitude().getAltitude(), (short) 248);
    assertEquals(activity.getLapList().get(1).getAltitude().getAscent(), 146);
    assertEquals(activity.getLapList().get(1).getTemperature().getTemperature(), (short) 3);

    assertEquals(activity.getLapList().get(3).getTimeSplit(), (0 * 60 * 60 * 10) + (51 * 60 * 10) + (22 * 10) + 6);
    assertEquals(activity.getLapList().get(3).getHeartRateSplit().intValue(), 116);
    assertEquals(activity.getLapList().get(3).getHeartRateAVG().intValue(), 119);
    assertEquals(activity.getLapList().get(3).getHeartRateMax().intValue(), 125);
    assertEquals(Math.round(activity.getLapList().get(3).getSpeed().getSpeedEnd() * 10), 0);
    assertEquals(Math.round(activity.getLapList().get(3).getSpeed().getSpeedAVG() * 10), 0);
    assertEquals(activity.getLapList().get(3).getSpeed().getDistance(), 20921);
    assertNull(activity.getLapList().get(3).getSpeed().getCadence());
    assertEquals(activity.getLapList().get(3).getAltitude().getAltitude(), (short) 239);
    assertEquals(activity.getLapList().get(3).getAltitude().getAscent(), 152);
    assertEquals(activity.getLapList().get(3).getTemperature().getTemperature(), (short) 4);

    // check sample data (first, two from middle and last only)
    assertEquals(activity.getSampleList().size(), 206);
    assertEquals(0L, activity.getSampleList().get(0).getTimestamp().longValue());
    assertEquals(activity.getSampleList().get(0).getHeartRate().intValue(), 83);
    assertEquals(activity.getSampleList().get(0).getAltitude().intValue(), 221);
    assertEquals(Math.round(activity.getSampleList().get(0).getSpeed() * 10), 0 * 10);
    assertNull(activity.getSampleList().get(0).getCadence());
    assertEquals(activity.getSampleList().get(0).getDistance().intValue(), 0);

    assertEquals(100 * 15 * 1000L, activity.getSampleList().get(100).getTimestamp().longValue());
    assertEquals(activity.getSampleList().get(100).getHeartRate().intValue(), 124);
    assertEquals(activity.getSampleList().get(100).getAltitude().intValue(), 270);
    assertEquals(Math.round(activity.getSampleList().get(100).getSpeed() * 10), 350);
    assertNull(activity.getSampleList().get(100).getCadence());
    assertEquals(activity.getSampleList().get(100).getDistance().intValue(), 9972);

    assertEquals(200 * 15 * 1000L, activity.getSampleList().get(200).getTimestamp().longValue());
    assertEquals(activity.getSampleList().get(200).getHeartRate().intValue(), 138);
    assertEquals(activity.getSampleList().get(200).getAltitude().intValue(), 242);
    assertEquals(Math.round(activity.getSampleList().get(200).getSpeed() * 10), 291);
    assertNull(activity.getSampleList().get(200).getCadence());
    assertEquals(activity.getSampleList().get(200).getDistance().intValue(), 20451);

    assertEquals(205 * 15 * 1000L, activity.getSampleList().get(205).getTimestamp().longValue());
    assertEquals(activity.getSampleList().get(205).getHeartRate().intValue(), 113);
    assertEquals(activity.getSampleList().get(205).getAltitude().intValue(), 239);
    assertEquals(Math.round(activity.getSampleList().get(205).getSpeed() * 10), 0);
    assertNull(activity.getSampleList().get(205).getCadence());
    assertEquals(activity.getSampleList().get(205).getDistance().intValue(), 20921);
  }

  /**
   * This method tests the parser with an running activity file recorded in metric units from Polar S710. This test is
   * taken from the C# test class so the code could be better :-)
   */
  @Test
  public void testParseS710RunningActivityWithMetricUnits() throws AVException {

    // parse activity file
    AVActivity activity = parser.parseActivity("misc/testdata/s710/running-metric.srd");

    // check activity data
    assertEquals(activity.getFileType(), AVActivity.ActivityFileType.S710RAW);
    assertEquals("Polar S6xx/S7xx Series", activity.getDeviceName());
    assertEquals(LocalDateTime.of(2002, 12, 25, 10, 21, 4), activity.getDateTime());
    assertEquals(activity.getSportType(), "ExeSet2");
    assertTrue(activity.getRecordingMode().isHeartRate());
    assertEquals(activity.getRecordingMode().isAltitude(), true);
    assertEquals(activity.getRecordingMode().isSpeed(), false);
    assertEquals(activity.getRecordingMode().isCadence(), false);
    assertEquals(activity.getRecordingMode().isPower(), false);
    assertNull(activity.getRecordingMode().getBikeNumber());
    assertEquals(activity.getDuration().intValue(), (0 * 60 * 60 * 10) + (42 * 60 * 10) + 24 * 10 + 7);
    assertEquals(activity.getRecordingInterval().intValue(), 15);
    assertEquals(activity.getHeartRateAVG().intValue(), 148);
    assertEquals(activity.getHeartRateMax().intValue(), 159);
    assertEquals(activity.getSpeed(), null);
    assertEquals(activity.getCadence(), null);
    assertEquals(activity.getAltitude().getAltitudeMin(), (short) 86);
    assertEquals(activity.getAltitude().getAltitudeAvg(), (short) 93);
    assertEquals(activity.getAltitude().getAltitudeMax(), (short) 101);
    assertEquals(activity.getTemperature().getTemperatureMin(), (short) 18);
    assertEquals(activity.getTemperature().getTemperatureAvg(), (short) 21);
    assertEquals(activity.getTemperature().getTemperatureMax(), (short) 27);
    assertEquals(activity.getEnergy().intValue(), 399);
    assertEquals(activity.getEnergyTotal().intValue(), 30058);
    assertEquals(activity.getSumActivityTime().intValue(), (72 * 60) + 7);
    assertEquals(activity.getSumRideTime().intValue(), (51 * 60) + 54);
    assertEquals(activity.getOdometer().intValue(), 1200);

    // check heart rate limits
    assertEquals(activity.getHeartRateLimits().size(), 3);
    assertTrue(activity.getHeartRateLimits().get(0).isAbsoluteRange());
    assertEquals(activity.getHeartRateLimits().get(0).getLowerHeartRate(), (short) 130);
    assertEquals(activity.getHeartRateLimits().get(0).getUpperHeartRate(), (short) 150);
    assertEquals(activity.getHeartRateLimits().get(0).getTimeBelow().intValue(), (0 * 60 * 60) + (0 * 60) + 54);
    assertEquals(activity.getHeartRateLimits().get(0).getTimeWithin(), (0 * 60 * 60) + (30 * 60) + 36);
    assertEquals(activity.getHeartRateLimits().get(0).getTimeAbove().intValue(), (0 * 60 * 60) + (10 * 60) + 54);

    assertTrue(activity.getHeartRateLimits().get(1).isAbsoluteRange());
    assertEquals(activity.getHeartRateLimits().get(1).getLowerHeartRate(), (short) 80);
    assertEquals(activity.getHeartRateLimits().get(1).getUpperHeartRate(), (short) 160);
    assertEquals(activity.getHeartRateLimits().get(1).getTimeBelow().intValue(), (0 * 60 * 60) + (0 * 60) + 4);
    assertEquals(activity.getHeartRateLimits().get(1).getTimeWithin(), (0 * 60 * 60) + (42 * 60) + 20);
    assertEquals(activity.getHeartRateLimits().get(1).getTimeAbove().intValue(), (0 * 60 * 60) + (0 * 60) + 0);

    assertTrue(activity.getHeartRateLimits().get(2).isAbsoluteRange());
    assertEquals(activity.getHeartRateLimits().get(2).getLowerHeartRate(), (short) 80);
    assertEquals(activity.getHeartRateLimits().get(2).getUpperHeartRate(), (short) 160);
    assertEquals(activity.getHeartRateLimits().get(2).getTimeBelow().intValue(), (0 * 60 * 60) + (0 * 60) + 4);
    assertEquals(activity.getHeartRateLimits().get(2).getTimeWithin(), (0 * 60 * 60) + (42 * 60) + 20);
    assertEquals(activity.getHeartRateLimits().get(2).getTimeAbove().intValue(), (0 * 60 * 60) + (0 * 60) + 0);

    // check lap data (one lap only)
    assertEquals(activity.getLapList().size(), 1);
    assertEquals(activity.getLapList().get(0).getTimeSplit(), (0 * 60 * 60 * 10) + (42 * 60 * 10) + (24 * 10) + 7);
    assertEquals(activity.getLapList().get(0).getHeartRateSplit().intValue(), 146);
    assertEquals(activity.getLapList().get(0).getHeartRateAVG().intValue(), 148);
    assertEquals(activity.getLapList().get(0).getHeartRateMax().intValue(), 159);
    assertEquals(activity.getLapList().get(0).getSpeed(), null);
    assertEquals(activity.getLapList().get(0).getAltitude().getAltitude(), (short) 88);
    assertEquals(activity.getLapList().get(0).getAltitude().getAscent(), 20);
    assertEquals(activity.getLapList().get(0).getTemperature().getTemperature(), (short) 19);

    // check sample data (first, two from middle and last only)
    assertEquals(activity.getSampleList().size(), 170);
    assertEquals(0 * 15 * 1000L, activity.getSampleList().get(0).getTimestamp().longValue());
    assertEquals(activity.getSampleList().get(0).getHeartRate().intValue(), 0);
    assertEquals(activity.getSampleList().get(0).getAltitude().intValue(), 91);
    assertNull(activity.getSampleList().get(0).getSpeed());
    assertNull(activity.getSampleList().get(0).getCadence());
    assertNull(activity.getSampleList().get(0).getDistance());

    assertEquals(100 * 15 * 1000L, activity.getSampleList().get(100).getTimestamp().longValue());
    assertEquals(activity.getSampleList().get(100).getHeartRate().intValue(), 149);
    assertEquals(activity.getSampleList().get(100).getAltitude().intValue(), 98);
    assertNull(activity.getSampleList().get(100).getSpeed());
    assertNull(activity.getSampleList().get(100).getCadence());
    assertNull(activity.getSampleList().get(100).getDistance());

    assertEquals(150 * 15 * 1000L, activity.getSampleList().get(150).getTimestamp().longValue());
    assertEquals(activity.getSampleList().get(150).getHeartRate().intValue(), 142);
    assertEquals(activity.getSampleList().get(150).getAltitude().intValue(), 89);
    assertNull(activity.getSampleList().get(150).getSpeed());
    assertNull(activity.getSampleList().get(150).getCadence());
    assertNull(activity.getSampleList().get(150).getDistance());

    assertEquals(169 * 15 * 1000L, activity.getSampleList().get(169).getTimestamp().longValue());
    assertEquals(activity.getSampleList().get(169).getHeartRate().intValue(), 147);
    assertEquals(activity.getSampleList().get(169).getAltitude().intValue(), 88);
    assertNull(activity.getSampleList().get(169).getSpeed());
    assertNull(activity.getSampleList().get(169).getCadence());
    assertNull(activity.getSampleList().get(169).getDistance());
  }

  /**
   * This method tests the parser with an cycling activity file recorded in metric units from Polar S725. This test is
   * taken from the C# test class so the code could be better :-)
   */
  @Test
  public void testParseS725CyclingActivityWithMetricUnits() throws AVException {

    // parse activity file
    AVActivity activity = parser.parseActivity("misc/testdata/s725/cycling-metric.srd");

    // check activity data
    assertEquals(activity.getFileType(), AVActivity.ActivityFileType.S710RAW);
    assertEquals("Polar S6xx/S7xx Series", activity.getDeviceName());
    assertEquals(LocalDateTime.of(2005, 4, 16, 9, 56, 32), activity.getDateTime());
    assertEquals(activity.getSportType(), "ExeSet1");
    assertTrue(activity.getRecordingMode().isHeartRate());
    assertEquals(activity.getRecordingMode().isAltitude(), true);
    assertEquals(activity.getRecordingMode().isSpeed(), true);
    assertEquals(activity.getRecordingMode().isCadence(), false);
    assertEquals(activity.getRecordingMode().isPower(), false);
    assertEquals(1, activity.getRecordingMode().getBikeNumber().intValue());
    assertEquals(activity.getDuration().intValue(), (5 * 60 * 60 * 10) + (9 * 60 * 10) + 58 * 10 + 5);
    assertEquals(activity.getRecordingInterval().intValue(), 5);
    assertEquals(activity.getHeartRateAVG().intValue(), 134);
    assertEquals(activity.getHeartRateMax().intValue(), 232); // recording error due to electric tram
    assertEquals(Math.round(activity.getSpeed().getSpeedAvg() * 10), 246);
    assertEquals(Math.round(activity.getSpeed().getSpeedMax() * 10), 1103); // recording error due to electric tram
    assertEquals(activity.getSpeed().getDistance(), 111700);
    assertEquals(activity.getCadence(), null);
    assertEquals(activity.getAltitude().getAltitudeMin(), (short) 174);
    assertEquals(activity.getAltitude().getAltitudeAvg(), (short) 276);
    assertEquals(activity.getAltitude().getAltitudeMax(), (short) 403);
    assertEquals(activity.getTemperature().getTemperatureMin(), (short) 19);
    assertEquals(activity.getTemperature().getTemperatureAvg(), (short) 22);
    assertEquals(activity.getTemperature().getTemperatureMax(), (short) 33);
    assertEquals(activity.getEnergy().intValue(), 2344);
    assertEquals(activity.getEnergyTotal().intValue(), 2344); // first recorded activity, so the sums are low
    assertEquals(activity.getSumActivityTime().intValue(), (5 * 60) + 9);
    assertEquals(activity.getSumRideTime().intValue(), (4 * 60) + 32);
    assertEquals(activity.getOdometer().intValue(), 111);

    // check heart rate limits
    assertEquals(activity.getHeartRateLimits().size(), 3);
    assertTrue(activity.getHeartRateLimits().get(0).isAbsoluteRange());
    assertEquals(activity.getHeartRateLimits().get(0).getLowerHeartRate(), (short) 120);
    assertEquals(activity.getHeartRateLimits().get(0).getUpperHeartRate(), (short) 155);
    assertEquals(activity.getHeartRateLimits().get(0).getTimeBelow().intValue(), (1 * 60 * 60) + (0 * 60) + 55);
    assertEquals(activity.getHeartRateLimits().get(0).getTimeWithin(), (3 * 60 * 60) + (59 * 60) + 21);
    assertEquals(activity.getHeartRateLimits().get(0).getTimeAbove().intValue(), (0 * 60 * 60) + (9 * 60) + 42);

    assertTrue(activity.getHeartRateLimits().get(1).isAbsoluteRange());
    assertEquals(activity.getHeartRateLimits().get(1).getLowerHeartRate(), (short) 80);
    assertEquals(activity.getHeartRateLimits().get(1).getUpperHeartRate(), (short) 160);
    assertEquals(activity.getHeartRateLimits().get(1).getTimeBelow().intValue(), (0 * 60 * 60) + (0 * 60) + 0);
    assertEquals(activity.getHeartRateLimits().get(1).getTimeWithin(), (0 * 60 * 60) + (0 * 60) + 0);
    assertEquals(activity.getHeartRateLimits().get(1).getTimeAbove().intValue(), (0 * 60 * 60) + (0 * 60) + 0);

    assertTrue(activity.getHeartRateLimits().get(2).isAbsoluteRange());
    assertEquals(activity.getHeartRateLimits().get(2).getLowerHeartRate(), (short) 80);
    assertEquals(activity.getHeartRateLimits().get(2).getUpperHeartRate(), (short) 160);
    assertEquals(activity.getHeartRateLimits().get(2).getTimeBelow().intValue(), (0 * 60 * 60) + (0 * 60) + 0);
    assertEquals(activity.getHeartRateLimits().get(2).getTimeWithin(), (0 * 60 * 60) + (0 * 60) + 0);
    assertEquals(activity.getHeartRateLimits().get(2).getTimeAbove().intValue(), (0 * 60 * 60) + (0 * 60) + 0);

    // check lap data (just 2 laps)
    assertEquals(activity.getLapList().size(), 2);
    assertEquals(activity.getLapList().get(0).getTimeSplit(), (2 * 60 * 60 * 10) + (24 * 60 * 10) + (19 * 10) + 9);
    assertEquals(activity.getLapList().get(0).getHeartRateSplit().intValue(), 122);
    assertEquals(activity.getLapList().get(0).getHeartRateAVG().intValue(), 133);
    assertEquals(activity.getLapList().get(0).getHeartRateMax().intValue(), 229);
    assertEquals(Math.round(activity.getLapList().get(0).getSpeed().getSpeedEnd() * 10), 0 * 10);
    assertEquals(Math.round(activity.getLapList().get(0).getSpeed().getSpeedAVG() * 10), 202);
    assertEquals(activity.getLapList().get(0).getSpeed().getDistance(), 48600);
    assertNull(activity.getLapList().get(0).getSpeed().getCadence());
    assertEquals(activity.getLapList().get(0).getAltitude().getAltitude(), (short) 392);
    assertEquals(activity.getLapList().get(0).getAltitude().getAscent(), 675);
    assertEquals(activity.getLapList().get(0).getTemperature().getTemperature(), (short) 20);

    assertEquals(activity.getLapList().get(1).getTimeSplit(), (5 * 60 * 60 * 10) + (9 * 60 * 10) + (58 * 10) + 5);
    assertEquals(activity.getLapList().get(1).getHeartRateSplit().intValue(), 123);
    assertEquals(activity.getLapList().get(1).getHeartRateAVG().intValue(), 135);
    assertEquals(activity.getLapList().get(1).getHeartRateMax().intValue(), 232);
    assertEquals(Math.round(activity.getLapList().get(1).getSpeed().getSpeedEnd() * 10), 38);
    assertEquals(Math.round(activity.getLapList().get(1).getSpeed().getSpeedAVG() * 10), 229);
    assertEquals(activity.getLapList().get(1).getSpeed().getDistance(), 111700);
    assertNull(activity.getLapList().get(1).getSpeed().getCadence());
    assertEquals(activity.getLapList().get(1).getAltitude().getAltitude(), (short) 244);
    assertEquals(activity.getLapList().get(1).getAltitude().getAscent(), 1255);
    assertEquals(activity.getLapList().get(1).getTemperature().getTemperature(), (short) 25);

    // check sample data (first, two from middle and last only)
    assertEquals(activity.getSampleList().size(), 3720);
    assertEquals(0L, activity.getSampleList().get(0).getTimestamp().longValue());
    assertEquals(activity.getSampleList().get(0).getHeartRate().intValue(), 81);
    assertEquals(activity.getSampleList().get(0).getAltitude().intValue(), 219);
    assertEquals(Math.round(activity.getSampleList().get(0).getSpeed() * 10), 0 * 10);
    assertNull(activity.getSampleList().get(0).getCadence());
    assertEquals(activity.getSampleList().get(0).getDistance().intValue(), 0);

    assertEquals(1020 * 5 * 1000L, activity.getSampleList().get(1020).getTimestamp().longValue());
    assertEquals(activity.getSampleList().get(1020).getHeartRate().intValue(), 134);
    assertEquals(activity.getSampleList().get(1020).getAltitude().intValue(), 190);
    assertEquals(Math.round(activity.getSampleList().get(1020).getSpeed() * 10), 246);
    assertNull(activity.getSampleList().get(1020).getCadence());
    assertEquals(activity.getSampleList().get(1020).getDistance().intValue(), 30927);

    assertEquals(2880 * 5 * 1000L, activity.getSampleList().get(2880).getTimestamp().longValue());
    assertEquals(activity.getSampleList().get(2880).getHeartRate().intValue(), 131);
    assertEquals(activity.getSampleList().get(2880).getAltitude().intValue(), 276);
    assertEquals(Math.round(activity.getSampleList().get(2880).getSpeed() * 10), 383);
    assertNull(activity.getSampleList().get(2880).getCadence());
    assertEquals(activity.getSampleList().get(2880).getDistance().intValue(), 79820);

    assertEquals(3719 * 5 * 1000L, activity.getSampleList().get(3719).getTimestamp().longValue());
    assertEquals(activity.getSampleList().get(3719).getHeartRate().intValue(), 123);
    assertEquals(activity.getSampleList().get(3719).getAltitude().intValue(), 243);
    assertEquals(Math.round(activity.getSampleList().get(3719).getSpeed() * 10), 54);
    assertNull(activity.getSampleList().get(3719).getCadence());
    assertEquals(activity.getSampleList().get(3719).getDistance().intValue(), 111700);
  }

  /**
   * This method tests the parser with an no-speed (same as running) activity file recorded in metric units from Polar
   * S725. This test is taken from the C# test class so the code could be better :-)
   */
  @Test
  public void testParseS725NoSpeedActivityWithMetricUnits() throws AVException {

    // parse activity file
    AVActivity activity = parser.parseActivity("misc/testdata/s725/nospeed-metric.srd");

    // check activity data
    assertEquals(activity.getFileType(), AVActivity.ActivityFileType.S710RAW);
    assertEquals("Polar S6xx/S7xx Series", activity.getDeviceName());
    assertEquals(LocalDateTime.of(2005, 4, 17, 8, 59, 3), activity.getDateTime());
    assertEquals(activity.getSportType(), "ExeSet1");
    assertTrue(activity.getRecordingMode().isHeartRate());
    assertEquals(activity.getRecordingMode().isAltitude(), true);
    assertEquals(activity.getRecordingMode().isSpeed(), false);
    assertEquals(activity.getRecordingMode().isCadence(), false);
    assertEquals(activity.getRecordingMode().isPower(), false);
    assertNull(activity.getRecordingMode().getBikeNumber());
    assertEquals(activity.getDuration().intValue(), (2 * 60 * 60 * 10) + (29 * 60 * 10) + 1 * 10 + 9);
    assertEquals(activity.getRecordingInterval().intValue(), 5);
    assertEquals(activity.getHeartRateAVG().intValue(), 112);
    assertEquals(activity.getHeartRateMax().intValue(), 147);
    assertEquals(activity.getSpeed(), null);
    assertEquals(activity.getCadence(), null);
    assertEquals(activity.getAltitude().getAltitudeMin(), (short) 142);
    assertEquals(activity.getAltitude().getAltitudeAvg(), (short) 186);
    assertEquals(activity.getAltitude().getAltitudeMax(), (short) 284);
    assertEquals(activity.getTemperature().getTemperatureMin(), (short) 16);
    assertEquals(activity.getTemperature().getTemperatureAvg(), (short) 18);
    assertEquals(activity.getTemperature().getTemperatureMax(), (short) 27);
    assertEquals(activity.getEnergy().intValue(), 806);
    assertEquals(activity.getEnergyTotal().intValue(), 3150);
    assertEquals(activity.getSumActivityTime().intValue(), (7 * 60) + 38);
    assertEquals(activity.getSumRideTime().intValue(), (4 * 60) + 32);
    assertEquals(activity.getOdometer().intValue(), 111);

    // check heart rate limits
    assertEquals(activity.getHeartRateLimits().size(), 3);
    assertTrue(activity.getHeartRateLimits().get(0).isAbsoluteRange());
    assertEquals(activity.getHeartRateLimits().get(0).getLowerHeartRate(), (short) 120);
    assertEquals(activity.getHeartRateLimits().get(0).getUpperHeartRate(), (short) 155);
    assertEquals(activity.getHeartRateLimits().get(0).getTimeBelow().intValue(), (1 * 60 * 60) + (43 * 60) + 51);
    assertEquals(activity.getHeartRateLimits().get(0).getTimeWithin(), (0 * 60 * 60) + (44 * 60) + 59);
    assertEquals(activity.getHeartRateLimits().get(0).getTimeAbove().intValue(), (0 * 60 * 60) + (0 * 60) + 0);

    assertTrue(activity.getHeartRateLimits().get(1).isAbsoluteRange());
    assertEquals(activity.getHeartRateLimits().get(1).getLowerHeartRate(), (short) 80);
    assertEquals(activity.getHeartRateLimits().get(1).getUpperHeartRate(), (short) 160);
    assertEquals(
        activity.getHeartRateLimits().get(1).getTimeBelow().intValue(),
        (0 * 60 * 60) + (0 * 60) + 7); // ==> shoudn't this be 0 ?
    assertEquals(activity.getHeartRateLimits().get(1).getTimeWithin(), (0 * 60 * 60) + (0 * 60) + 0);
    assertEquals(activity.getHeartRateLimits().get(1).getTimeAbove().intValue(), (0 * 60 * 60) + (0 * 60) + 0);

    assertTrue(activity.getHeartRateLimits().get(2).isAbsoluteRange());
    assertEquals(activity.getHeartRateLimits().get(2).getLowerHeartRate(), (short) 80);
    assertEquals(activity.getHeartRateLimits().get(2).getUpperHeartRate(), (short) 160);
    assertEquals(
        activity.getHeartRateLimits().get(2).getTimeBelow().intValue(),
        (0 * 60 * 60) + (0 * 60) + 4); // ==> shoudn't this be 0 ?
    assertEquals(activity.getHeartRateLimits().get(2).getTimeWithin(), (0 * 60 * 60) + (0 * 60) + 0);
    assertEquals(activity.getHeartRateLimits().get(2).getTimeAbove().intValue(), (0 * 60 * 60) + (0 * 60) + 0);

    // check lap data (first and last lap only)
    assertEquals(activity.getLapList().size(), 3);
    assertEquals(activity.getLapList().get(0).getTimeSplit(), (1 * 60 * 60 * 10) + (31 * 60 * 10) + (8 * 10) + 8);
    assertEquals(activity.getLapList().get(0).getHeartRateSplit().intValue(), 70);
    assertEquals(activity.getLapList().get(0).getHeartRateAVG().intValue(), 112);
    assertEquals(activity.getLapList().get(0).getHeartRateMax().intValue(), 147);
    assertEquals(activity.getLapList().get(0).getSpeed(), null);
    assertEquals(activity.getLapList().get(0).getAltitude().getAltitude(), (short) 174);
    assertEquals(activity.getLapList().get(0).getAltitude().getAscent(), 160);
    assertEquals(activity.getLapList().get(0).getTemperature().getTemperature(), (short) 17);

    assertEquals(activity.getLapList().get(2).getTimeSplit(), (2 * 60 * 60 * 10) + (29 * 60 * 10) + (1 * 10) + 9);
    assertEquals(activity.getLapList().get(2).getHeartRateSplit().intValue(), 86);
    assertEquals(activity.getLapList().get(2).getHeartRateAVG().intValue(), 117);
    assertEquals(activity.getLapList().get(2).getHeartRateMax().intValue(), 142);
    assertEquals(activity.getLapList().get(2).getSpeed(), null);
    assertEquals(activity.getLapList().get(2).getAltitude().getAltitude(), (short) 281);
    assertEquals(activity.getLapList().get(2).getAltitude().getAscent(), 315);
    assertEquals(activity.getLapList().get(2).getTemperature().getTemperature(), (short) 21);

    // check sample data (first, two from middle and last only)
    assertEquals(activity.getSampleList().size(), 1789);
    assertEquals(0L, activity.getSampleList().get(0).getTimestamp().longValue());
    assertEquals(activity.getSampleList().get(0).getHeartRate().intValue(), 76);
    assertEquals(activity.getSampleList().get(0).getAltitude().intValue(), 274);
    assertNull(activity.getSampleList().get(0).getSpeed());
    assertNull(activity.getSampleList().get(0).getCadence());
    assertNull(activity.getSampleList().get(0).getDistance());

    assertEquals(720 * 5 * 1000L, activity.getSampleList().get(720).getTimestamp().longValue());
    assertEquals(activity.getSampleList().get(720).getHeartRate().intValue(), 125);
    assertEquals(activity.getSampleList().get(720).getAltitude().intValue(), 202);
    assertNull(activity.getSampleList().get(720).getSpeed());
    assertNull(activity.getSampleList().get(720).getCadence());
    assertNull(activity.getSampleList().get(720).getDistance());

    assertEquals(1440 * 5 * 1000L, activity.getSampleList().get(1440).getTimestamp().longValue());
    assertEquals(activity.getSampleList().get(1440).getAltitude().intValue(), 143);
    assertNull(activity.getSampleList().get(1440).getSpeed());
    assertNull(activity.getSampleList().get(1440).getCadence());
    assertNull(activity.getSampleList().get(1440).getDistance());

    assertEquals(1788 * 5 * 1000L, activity.getSampleList().get(1788).getTimestamp().longValue());
    assertEquals(activity.getSampleList().get(1788).getHeartRate().intValue(), 86);
    assertEquals(activity.getSampleList().get(1788).getAltitude().intValue(), 281);
    assertNull(activity.getSampleList().get(1788).getSpeed());
    assertNull(activity.getSampleList().get(1788).getCadence());
    assertNull(activity.getSampleList().get(1788).getDistance());
  }

  /**
   * This method tests the parser with an no-speed (same as running) activity file recorded in metric units from Polar
   * S725. This test is taken from the C# test class so the code could be better :-)
   */
  @Test
  public void testParseS625PercentualHeartRateRanges() throws AVException {

    // parse activity file
    AVActivity activity = parser.parseActivity("misc/testdata/s625x/20080224T113030-percentual_ranges.srd");
    assertEquals("Polar S6xx/S7xx Series", activity.getDeviceName());

    // check activity data (only the relevant heartrate range values)
    assertEquals(activity.getHeartRateAVG().intValue(), 146);
    assertEquals(activity.getHeartRateMax().intValue(), 177);

    // check heart rate limits
    assertEquals(activity.getHeartRateLimits().size(), 3);
    assertFalse(activity.getHeartRateLimits().get(0).isAbsoluteRange());
    assertEquals(activity.getHeartRateLimits().get(0).getLowerHeartRate(), (short) 70);
    assertEquals(activity.getHeartRateLimits().get(0).getUpperHeartRate(), (short) 80);

    assertFalse(activity.getHeartRateLimits().get(1).isAbsoluteRange());
    assertEquals(activity.getHeartRateLimits().get(1).getLowerHeartRate(), (short) 80);
    assertEquals(activity.getHeartRateLimits().get(1).getUpperHeartRate(), (short) 90);

    assertFalse(activity.getHeartRateLimits().get(2).isAbsoluteRange());
    assertEquals(activity.getHeartRateLimits().get(2).getLowerHeartRate(), (short) 90);
    assertEquals(activity.getHeartRateLimits().get(2).getUpperHeartRate(), (short) 100);

    // check some lap data
    assertEquals(activity.getLapList().size(), 12);
    assertEquals(activity.getLapList().get(0).getHeartRateSplit().intValue(), 141);
    assertEquals(activity.getLapList().get(10).getHeartRateSplit().intValue(), 130);

    // check some sample data
    assertEquals(activity.getSampleList().get(0).getHeartRate().intValue(), 116);
    assertEquals(activity.getSampleList().get(10).getHeartRate().intValue(), 135);
  }
}
