package de.saring.activityviewer.parser.impl

import de.saring.activityviewer.core.AVException
import de.saring.activityviewer.data.AVActivity
import de.saring.activityviewer.parser.ActivityParser
import java.time.LocalDateTime
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test

/**
 * This class contains all unit tests for the PolarHRMParser class.
 *
 * @author Stefan Saring
 */
class PolarHRMParserTest {

  /** Instance to be tested. */
  private val parser: ActivityParser = PolarHRMParser()

  /** This method must fail on parsing an exerise file which doesn't exists. */
  @Test
  fun testParseActivityMissingFile() {
    assertThrows(AVException::class.java) {
      parser.parseActivity("misc/testdata/sample-123.hrm")
    }
  }

  /** This method tests the parser by with an cycling activity file recorded in metric units. */
  @Test
  fun testParseActivityWithMetricUnits() {

    // parse activity file
    val activity = parser.parseActivity("misc/testdata/s710/cycling-metric.hrm")

    // check activity data
    assertEquals(AVActivity.ActivityFileType.HRM, activity.fileType)
    assertEquals("Polar HRM", activity.deviceName)
    assertTrue(activity.recordingMode.isHeartRate)
    assertTrue(activity.recordingMode.isAltitude)
    assertTrue(activity.recordingMode.isSpeed)
    assertFalse(activity.recordingMode.isCadence)
    assertFalse(activity.recordingMode.isPower)

    assertEquals(LocalDateTime.of(2002, 11, 20, 14, 7, 44), activity.dateTime)
    assertEquals((1 * 60 * 60 * 10) + (13 * 60 * 10) + 15 * 10, activity.duration)
    assertEquals(15.toShort(), activity.recordingInterval)

    assertEquals(135.toShort(), activity.heartRateAVG)
    assertEquals(218.toShort(), activity.heartRateMax)
    assertEquals(251, Math.round(activity.speed!!.speedAvg * 10))
    assertEquals(969, Math.round(activity.speed!!.speedMax * 10))
    assertEquals(29900, activity.speed!!.distance)

    assertNull(activity.cadence)
    assertEquals(215.toShort(), activity.altitude!!.altitudeMin)
    assertEquals(253.toShort(), activity.altitude!!.altitudeAvg)
    assertEquals(300.toShort(), activity.altitude!!.altitudeMax)
    assertEquals(1024, activity.odometer)

    // check heart rate limits
    assertEquals(3, activity.heartRateLimits.size)
    assertEquals(120.toShort(), activity.heartRateLimits[0].lowerHeartRate)
    assertEquals(155.toShort(), activity.heartRateLimits[0].upperHeartRate)
    assertEquals((0 * 60 * 60) + (5 * 60) + 0, activity.heartRateLimits[0].timeBelow)
    assertEquals((1 * 60 * 60) + (3 * 60) + 45, activity.heartRateLimits[0].timeWithin)
    assertEquals((0 * 60 * 60) + (4 * 60) + 15, activity.heartRateLimits[0].timeAbove)

    assertEquals(80.toShort(), activity.heartRateLimits[1].lowerHeartRate)
    assertEquals(160.toShort(), activity.heartRateLimits[1].upperHeartRate)
    assertEquals(
        (0 * 60 * 60) + (5 * 60) + 0,
        activity.heartRateLimits[1].timeBelow,
    ) // same as for first range, but they should be different ???
    assertEquals(
        (1 * 60 * 60) + (3 * 60) + 45,
        activity.heartRateLimits[1].timeWithin,
    ) // same as for first range, but they should be different ???
    assertEquals(
        (0 * 60 * 60) + (4 * 60) + 15,
        activity.heartRateLimits[1].timeAbove,
    ) // same as for first range, but they should be different ???

    assertEquals(80.toShort(), activity.heartRateLimits[2].lowerHeartRate)
    assertEquals(160.toShort(), activity.heartRateLimits[2].upperHeartRate)
    assertEquals(
        (0 * 60 * 60) + (0 * 60) + 0,
        activity.heartRateLimits[2].timeBelow,
    ) // 0 for some reason, although should be same as for second range ???
    assertEquals(
        (0 * 60 * 60) + (0 * 60) + 0,
        activity.heartRateLimits[2].timeWithin,
    ) // 0 for some reason, although should be same as for second range ???
    assertEquals(
        (0 * 60 * 60) + (0 * 60) + 0,
        activity.heartRateLimits[2].timeAbove,
    ) // 0 for some reason, although should be same as for second range ???

    // check lap data (first, one from middle and last lap only)
    assertEquals(5, activity.lapList.size)
    assertEquals((0 * 60 * 60 * 10) + (6 * 60 * 10) + (59 * 10) + 2, activity.lapList[0].timeSplit)
    assertEquals(136.toShort(), activity.lapList[0].heartRateSplit)
    assertEquals(128.toShort(), activity.lapList[0].heartRateAVG)
    assertEquals(151.toShort(), activity.lapList[0].heartRateMax)
    assertEquals(141, Math.round(activity.lapList[0].speed!!.speedEnd * 10))
    assertEquals(258, Math.round(activity.lapList[0].speed!!.speedAVG * 10))
    assertEquals(2998, activity.lapList[0].speed!!.distance)
    assertNull(activity.lapList[0].speed!!.cadence)
    assertEquals(231.toShort(), activity.lapList[0].altitude!!.altitude)
    assertEquals(4.toShort(), activity.lapList[0].temperature!!.temperature)

    assertEquals((0 * 60 * 60 * 10) + (40 * 60 * 10) + (18 * 10) + 8, activity.lapList[2].timeSplit)
    assertEquals(136.toShort(), activity.lapList[2].heartRateSplit)
    assertEquals(133.toShort(), activity.lapList[2].heartRateAVG)
    assertEquals(168.toShort(), activity.lapList[2].heartRateMax)
    assertEquals(193, Math.round(activity.lapList[2].speed!!.speedEnd * 10))
    assertEquals(247, Math.round(activity.lapList[2].speed!!.speedAVG * 10))
    assertEquals(15874, activity.lapList[2].speed!!.distance)
    assertNull(activity.lapList[2].speed!!.cadence)
    assertEquals(247.toShort(), activity.lapList[2].altitude!!.altitude)
    assertEquals(4.toShort(), activity.lapList[2].temperature!!.temperature)

    assertEquals((1 * 60 * 60 * 10) + (13 * 60 * 10) + (34 * 10) + 3, activity.lapList[4].timeSplit)
    assertEquals(123.toShort(), activity.lapList[4].heartRateSplit)
    assertEquals(60.toShort(), activity.lapList[4].heartRateAVG) // this value is impossible ???
    assertEquals(121.toShort(), activity.lapList[4].heartRateMax) // hoe can this be, the split HR is higher ???
    assertEquals(0, Math.round(activity.lapList[4].speed!!.speedEnd * 10))
    assertEquals(0, Math.round(activity.lapList[4].speed!!.speedAVG * 10))
    assertEquals(29900, activity.lapList[4].speed!!.distance)
    assertNull(activity.lapList[4].speed!!.cadence)
    assertEquals(229.toShort(), activity.lapList[4].altitude!!.altitude)
    assertEquals(4.toShort(), activity.lapList[4].temperature!!.temperature)

    // check sample data (first, two from middle and last only)
    assertEquals(294, activity.sampleList.size)
    assertEquals(0L, activity.sampleList[0].timestamp)
    assertEquals(101.toShort(), activity.sampleList[0].heartRate)
    assertEquals(240.toShort(), activity.sampleList[0].altitude)
    assertEquals(42, Math.round(activity.sampleList[0].speed!! * 10))
    assertNull(activity.sampleList[0].cadence)
    assertEquals(0, activity.sampleList[0].distance)

    assertEquals(100 * 15 * 1000L, activity.sampleList[100].timestamp)
    assertEquals(147.toShort(), activity.sampleList[100].heartRate)
    assertEquals(278.toShort(), activity.sampleList[100].altitude)
    assertEquals(171, Math.round(activity.sampleList[100].speed!! * 10))
    assertNull(activity.sampleList[100].cadence)
    assertEquals(9499, activity.sampleList[100].distance)

    assertEquals(200 * 15 * 1000L, activity.sampleList[200].timestamp)
    assertEquals(166.toShort(), activity.sampleList[200].heartRate)
    assertEquals(275.toShort(), activity.sampleList[200].altitude)
    assertEquals(141, Math.round(activity.sampleList[200].speed!! * 10))
    assertNull(activity.sampleList[200].cadence)
    assertEquals(19296, activity.sampleList[200].distance)

    assertEquals(293 * 15 * 1000L, activity.sampleList[293].timestamp)
    assertEquals(121.toShort(), activity.sampleList[293].heartRate)
    assertEquals(228.toShort(), activity.sampleList[293].altitude)
    assertEquals(153, Math.round(activity.sampleList[293].speed!! * 10))
    assertNull(activity.sampleList[293].cadence)
    assertEquals(29900, activity.sampleList[293].distance)
  }

  /** This method tests the parser by with an cycling activity file recorded in english units. */
  @Test
  fun testParseCyclingActivityWithEnglishUnits() {
    // parse activity file
    val activity = parser.parseActivity("misc/testdata/s710/cycling-english.hrm")

    // check activity data
    assertEquals(activity.fileType, AVActivity.ActivityFileType.HRM)
    assertEquals("Polar HRM", activity.deviceName)
    assertTrue(activity.recordingMode.isHeartRate)
    assertTrue(activity.recordingMode.isAltitude)
    assertTrue(activity.recordingMode.isSpeed)
    assertFalse(activity.recordingMode.isCadence)
    assertFalse(activity.recordingMode.isPower)

    assertEquals(LocalDateTime.of(2002, 11, 20, 13, 10, 42), activity.dateTime)
    assertEquals((0 * 60 * 60 * 10) + (51 * 60 * 10) + 0 * 10, activity.duration)
    assertEquals(15.toShort(), activity.recordingInterval)

    assertEquals(136.toShort(), activity.heartRateAVG)
    assertEquals(232.toShort(), activity.heartRateMax)
    assertEquals(247, Math.round(activity.speed!!.speedAvg * 10))
    assertEquals(1077, Math.round(activity.speed!!.speedMax * 10))
    assertEquals(20921, activity.speed!!.distance)
    assertNull(activity.cadence)
    assertEquals(221.toShort(), activity.altitude!!.altitudeMin)
    assertEquals(245.toShort(), activity.altitude!!.altitudeAvg)
    assertEquals(277.toShort(), activity.altitude!!.altitudeMax)
    assertEquals(activity.odometer, 993)

    // check heart rate limits
    assertEquals(3, activity.heartRateLimits.size)
    assertEquals(120.toShort(), activity.heartRateLimits[0].lowerHeartRate)
    assertEquals(155.toShort(), activity.heartRateLimits[0].upperHeartRate)
    assertEquals((0 * 60 * 60) + (1 * 60) + 45, activity.heartRateLimits[0].timeBelow)
    assertEquals((0 * 60 * 60) + (45 * 60) + 15, activity.heartRateLimits[0].timeWithin)
    assertEquals((0 * 60 * 60) + (2 * 60) + 0, activity.heartRateLimits[0].timeAbove)

    assertEquals(activity.heartRateLimits[1].lowerHeartRate, 80.toShort())
    assertEquals(activity.heartRateLimits[1].upperHeartRate, 160.toShort())
    assertEquals(
        (0 * 60 * 60) + (1 * 60) + 45,
        activity.heartRateLimits[1].timeBelow,
    ) // same as for first range, but they should be different ???
    assertEquals(
        (0 * 60 * 60) + (45 * 60) + 15,
        activity.heartRateLimits[1].timeWithin,
    ) // same as for first range, but they should be different ???
    assertEquals(
        (0 * 60 * 60) + (2 * 60) + 0,
        activity.heartRateLimits[1].timeAbove,
    ) // same as for first range, but they should be different ???

    assertEquals(80.toShort(), activity.heartRateLimits[2].lowerHeartRate)
    assertEquals(160.toShort(), activity.heartRateLimits[2].upperHeartRate)
    assertEquals(
        (0 * 60 * 60) + (0 * 60) + 0,
        activity.heartRateLimits[2].timeBelow,
    ) // 0 for some reason, although should be same as for second range ???
    assertEquals(
        (0 * 60 * 60) + (0 * 60) + 0,
        activity.heartRateLimits[2].timeWithin,
    ) // 0 for some reason, although should be same as for second range ???
    assertEquals(
        (0 * 60 * 60) + (0 * 60) + 0,
        activity.heartRateLimits[2].timeAbove,
    ) // 0 for some reason, although should be same as for second range ???

    // check lap data (first, one from middle and last lap only)
    assertEquals(4, activity.lapList.size)
    assertEquals((0 * 60 * 60 * 10) + (20 * 60 * 10) + (34 * 10) + 6, activity.lapList[0].timeSplit)
    assertEquals(143.toShort(), activity.lapList[0].heartRateSplit)
    assertEquals(140.toShort(), activity.lapList[0].heartRateAVG)
    assertEquals(232.toShort(), activity.lapList[0].heartRateMax)
    assertEquals(206, Math.round(activity.lapList[0].speed!!.speedEnd * 10))
    assertEquals(243, Math.round(activity.lapList[0].speed!!.speedAVG * 10))
    assertEquals(8332, activity.lapList[0].speed!!.distance)
    assertNull(activity.lapList[0].speed!!.cadence)
    assertEquals(273.toShort(), activity.lapList[0].altitude!!.altitude)
    assertEquals(3.toShort(), activity.lapList[0].temperature!!.temperature)

    assertEquals((0 * 60 * 60 * 10) + (46 * 60 * 10) + (51 * 10) + 2, activity.lapList[1].timeSplit)
    assertEquals(129.toShort(), activity.lapList[1].heartRateSplit)
    assertEquals(133.toShort(), activity.lapList[1].heartRateAVG)
    assertEquals(159.toShort(), activity.lapList[1].heartRateMax)
    assertEquals(352, Math.round(activity.lapList[1].speed!!.speedEnd * 10))
    assertEquals(254, Math.round(activity.lapList[1].speed!!.speedAVG * 10))
    assertEquals(19437, activity.lapList[1].speed!!.distance)
    assertNull(activity.lapList[1].speed!!.cadence)
    assertEquals(248.toShort(), activity.lapList[1].altitude!!.altitude)
    assertEquals(3.toShort(), activity.lapList[1].temperature!!.temperature)

    assertEquals((0 * 60 * 60 * 10) + (51 * 60 * 10) + (22 * 10) + 6, activity.lapList[3].timeSplit)
    assertEquals(116.toShort(), activity.lapList[3].heartRateSplit)
    assertEquals(60.toShort(), activity.lapList[3].heartRateAVG) // this value is impossible ???
    assertEquals(121.toShort(), activity.lapList[3].heartRateMax)
    assertEquals(0 * 10, Math.round(activity.lapList[3].speed!!.speedEnd * 10))
    assertEquals(0 * 10, Math.round(activity.lapList[3].speed!!.speedAVG * 10))
    assertEquals(20921, activity.lapList[3].speed!!.distance)
    assertNull(activity.lapList[3].speed!!.cadence)
    assertEquals(239.toShort(), activity.lapList[3].altitude!!.altitude)
    assertEquals(4.toShort(), activity.lapList[3].temperature!!.temperature)

    // check sample data (first, two from middle and last only)
    assertEquals(205, activity.sampleList.size)
    assertEquals(83.toShort(), activity.sampleList[0].heartRate)
    assertEquals(221.toShort(), activity.sampleList[0].altitude)
    assertEquals(0 * 10, Math.round(activity.sampleList[0].speed!! * 10))
    assertNull(activity.sampleList[0].cadence)
    assertEquals(0, activity.sampleList[0].distance)

    assertEquals(100 * 15 * 1000L, activity.sampleList[100].timestamp)
    assertEquals(124.toShort(), activity.sampleList[100].heartRate)
    assertEquals(270.toShort(), activity.sampleList[100].altitude)
    assertEquals(351, Math.round(activity.sampleList[100].speed!! * 10))
    assertNull(activity.sampleList[100].cadence)
    assertEquals(9970, activity.sampleList[100].distance)

    assertEquals(200 * 15 * 1000L, activity.sampleList[200].timestamp)
    assertEquals(138.toShort(), activity.sampleList[200].heartRate)
    assertEquals(242.toShort(), activity.sampleList[200].altitude)
    assertEquals(291, Math.round(activity.sampleList[200].speed!! * 10))
    assertNull(activity.sampleList[200].cadence)
    assertEquals(20452, activity.sampleList[200].distance)

    assertEquals(204 * 15 * 1000L, activity.sampleList[204].timestamp)
    assertEquals(121.toShort(), activity.sampleList[204].heartRate)
    assertEquals(241.toShort(), activity.sampleList[204].altitude)
    assertEquals(0, Math.round(activity.sampleList[204].speed!! * 10))
    assertNull(activity.sampleList[204].cadence)
    assertEquals(20921, activity.sampleList[204].distance)
  }

  /** This method tests the parser by with an running activity file recorded in metric units. */
  @Test
  fun testParseRunningActivityWithMetricUnits() {
    val activity = parser.parseActivity("misc/testdata/s710/running-metric.hrm")

    // check activity data
    assertEquals(activity.fileType, AVActivity.ActivityFileType.HRM)
    assertEquals("Polar HRM", activity.deviceName)
    assertTrue(activity.recordingMode.isHeartRate)
    assertTrue(activity.recordingMode.isAltitude)
    assertFalse(activity.recordingMode.isSpeed)
    assertFalse(activity.recordingMode.isCadence)
    assertFalse(activity.recordingMode.isPower)

    assertEquals(LocalDateTime.of(2002, 12, 25, 10, 21, 4), activity.dateTime)
    assertEquals((0 * 60 * 60 * 10) + (42 * 60 * 10) + 24 * 10 + 7, activity.duration)
    assertEquals(15.toShort(), activity.recordingInterval)

    assertEquals(147.toShort(), activity.heartRateAVG)
    assertEquals(158.toShort(), activity.heartRateMax)
    assertNull(activity.speed)
    assertNull(activity.cadence)
    assertEquals(86.toShort(), activity.altitude!!.altitudeMin)
    assertEquals(93.toShort(), activity.altitude!!.altitudeAvg)
    assertEquals(101.toShort(), activity.altitude!!.altitudeMax)
    assertEquals(1200, activity.odometer)

    // check heart rate limits
    assertEquals(3, activity.heartRateLimits.size)
    assertEquals(130.toShort(), activity.heartRateLimits[0].lowerHeartRate)
    assertEquals(150.toShort(), activity.heartRateLimits[0].upperHeartRate)
    assertEquals((0 * 60 * 60) + (0 * 60) + 45, activity.heartRateLimits[0].timeBelow)
    assertEquals((0 * 60 * 60) + (31 * 60) + 0, activity.heartRateLimits[0].timeWithin)
    assertEquals((0 * 60 * 60) + (10 * 60) + 15, activity.heartRateLimits[0].timeAbove)

    assertEquals(80.toShort(), activity.heartRateLimits[1].lowerHeartRate)
    assertEquals(160.toShort(), activity.heartRateLimits[1].upperHeartRate)
    assertEquals(
        (0 * 60 * 60) + (0 * 60) + 45,
        activity.heartRateLimits[1].timeBelow,
    ) // same as for first range, but they should be different ???
    assertEquals(
        (0 * 60 * 60) + (31 * 60) + 0,
        activity.heartRateLimits[1].timeWithin,
    ) // same as for first range, but they should be different ???
    assertEquals(
        (0 * 60 * 60) + (10 * 60) + 15,
        activity.heartRateLimits[1].timeAbove,
    ) // same as for first range, but they should be different ???

    assertEquals(80.toShort(), activity.heartRateLimits[2].lowerHeartRate)
    assertEquals(160.toShort(), activity.heartRateLimits[2].upperHeartRate)
    assertEquals(
        (0 * 60 * 60) + (0 * 60) + 0,
        activity.heartRateLimits[2].timeBelow,
    ) // 0 for some reason, although should be same as for second range ???
    assertEquals(
        (0 * 60 * 60) + (0 * 60) + 0,
        activity.heartRateLimits[2].timeWithin,
    ) // 0 for some reason, although should be same as for second range ???
    assertEquals(
        (0 * 60 * 60) + (0 * 60) + 0,
        activity.heartRateLimits[2].timeAbove,
    ) // 0 for some reason, although should be same as for second range ???

    // check lap data (one lap only)
    assertEquals(1, activity.lapList.size)
    assertEquals((0 * 60 * 60 * 10) + (42 * 60 * 10) + (24 * 10) + 7, activity.lapList[0].timeSplit)
    assertEquals(146.toShort(), activity.lapList[0].heartRateSplit)
    assertEquals(146.toShort(), activity.lapList[0].heartRateAVG)
    assertEquals(158.toShort(), activity.lapList[0].heartRateMax)
    assertNull(activity.lapList[0].speed)
    assertEquals(88.toShort(), activity.lapList[0].altitude!!.altitude)
    assertEquals(19.toShort(), activity.lapList[0].temperature!!.temperature)

    // check sample data (first, two from middle and last only)
    assertEquals(170, activity.sampleList.size)
    assertEquals(0L, activity.sampleList[0].timestamp)
    assertEquals(0.toShort(), activity.sampleList[0].heartRate)
    assertEquals(91.toShort(), activity.sampleList[0].altitude)
    assertNull(activity.sampleList[0].speed)
    assertNull(activity.sampleList[0].cadence)
    assertNull(activity.sampleList[0].distance)

    assertEquals(100 * 15 * 1000L, activity.sampleList[100].timestamp)
    assertEquals(149.toShort(), activity.sampleList[100].heartRate)
    assertEquals(98.toShort(), activity.sampleList[100].altitude)
    assertNull(activity.sampleList[100].speed)
    assertNull(activity.sampleList[100].cadence)
    assertNull(activity.sampleList[100].distance)

    assertEquals(150 * 15 * 1000L, activity.sampleList[150].timestamp)
    assertEquals(142.toShort(), activity.sampleList[150].heartRate)
    assertEquals(89.toShort(), activity.sampleList[150].altitude)
    assertNull(activity.sampleList[150].speed)
    assertNull(activity.sampleList[150].cadence)
    assertNull(activity.sampleList[150].distance)

    assertEquals(169 * 15 * 1000L, activity.sampleList[169].timestamp)
    assertEquals(147.toShort(), activity.sampleList[169].heartRate)
    assertEquals(88.toShort(), activity.sampleList[169].altitude)
    assertNull(activity.sampleList[169].speed)
    assertNull(activity.sampleList[169].cadence)
    assertNull(activity.sampleList[169].distance)
  }
}
