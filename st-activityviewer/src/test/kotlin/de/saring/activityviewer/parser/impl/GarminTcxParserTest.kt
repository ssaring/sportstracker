package de.saring.activityviewer.parser.impl

import de.saring.activityviewer.core.AVException
import de.saring.activityviewer.data.AVActivity
import de.saring.activityviewer.parser.ActivityParser
import java.time.LocalDateTime
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test

/**
 * This class contains all unit tests for the GarminTcxParser class.
 *
 * @author Stefan Saring
 */
class GarminTcxParserTest {

  /** Instance to be tested. */
  private val parser: ActivityParser = GarminTcxParser()

  /** This method must fail on parsing an activity file which doesn't exists. */
  @Test
  fun testParseActivityMissingFile() {
    assertThrows(AVException::class.java) {
      parser.parseActivity("misc/testdata/garmin-tcx/unknown-file.tcx")
    }
  }

  /** This test parses a TCX file from a Garmin Forerunner 305 (Running, no heartrate data, 1 lap). */
  @Test
  fun testForerunner305_Running_NoHeartrate_1Lap() {

    val activity = parser.parseActivity("misc/testdata/garmin-tcx/Forerunner305-Running-NoHeartrate-1Lap.tcx")
    assertEquals(AVActivity.ActivityFileType.GARMIN_TCX, activity.fileType)
    assertEquals("Garmin Forerunner305", activity.deviceName)
    assertEquals(AVActivity.DYNAMIC_RECORDING_INTERVAL, activity.recordingInterval)
    assertFalse(activity.recordingMode.isHeartRate)
    assertTrue(activity.recordingMode.isAltitude)
    assertTrue(activity.recordingMode.isSpeed)
    assertFalse(activity.recordingMode.isCadence)
    assertTrue(activity.recordingMode.isLocation)
    assertEquals(LocalDateTime.of(2007, 8, 7, 2, 42, 41), activity.dateTime)
    assertEquals((39 * 60 + 5) * 10, activity.duration)

    // heart rates
    assertNull(activity.heartRateAVG)
    assertNull(activity.heartRateMax)
    assertEquals(285, activity.energy)

    // heartrate limits not available in TCX files
    assertTrue(activity.heartRateLimits.isEmpty())

    // distance & speed & odometer
    assertEquals(8349, activity.speed!!.distance)
    assertEquals(72.284f, activity.speed!!.speedMax, 0.001f)
    assertEquals(12.817f, activity.speed!!.speedAvg, 0.001f)

    // altitude
    assertEquals((-4).toShort(), activity.altitude!!.altitudeMin)
    assertEquals(8.toShort(), activity.altitude!!.altitudeAvg)
    assertEquals(21.toShort(), activity.altitude!!.altitudeMax)
    assertEquals(149, activity.altitude!!.ascent)

    // cadence
    assertNull(activity.cadence)

    // lap data
    assertEquals(1, activity.lapList.size)

    assertEquals((39 * 60 + 5) * 10, activity.lapList[0].timeSplit)
    assertNull(activity.lapList[0].heartRateSplit)
    assertNull(activity.lapList[0].heartRateAVG)
    assertNull(activity.lapList[0].heartRateMax)
    assertEquals(8349, activity.lapList[0].speed!!.distance)
    assertEquals(12.8164f, activity.lapList[0].speed!!.speedAVG, 0.001f)
    assertEquals(0.0f, activity.lapList[0].speed!!.speedEnd)
    assertNull(activity.lapList[0].speed!!.cadence)
    assertEquals(10.toShort(), activity.lapList[0].altitude!!.altitude)
    assertEquals(149, activity.lapList[0].altitude!!.ascent)
    assertEquals(37.8765614, activity.lapList[0].positionSplit!!.latitude, 0.001)
    assertEquals(-122.4601646, activity.lapList[0].positionSplit!!.longitude, 0.001)

    // sample data
    assertEquals(379, activity.sampleList.size)

    assertEquals(0 * 1000L, activity.sampleList[0].timestamp)
    assertEquals(37.8959665, activity.sampleList[0].position!!.latitude, 0.001)
    assertEquals(-122.4896709, activity.sampleList[0].position!!.longitude, 0.001)
    assertNull(activity.sampleList[0].heartRate)
    assertEquals(4.toShort(), activity.sampleList[0].altitude)
    assertEquals(0.0f, activity.sampleList[0].speed)
    assertNull(activity.sampleList[0].cadence)
    assertEquals(0, activity.sampleList[0].distance)

    assertEquals(129 * 1000L, activity.sampleList[20].timestamp)
    assertEquals(37.8943428, activity.sampleList[20].position!!.latitude, 0.001)
    assertEquals(-122.4870681, activity.sampleList[20].position!!.longitude, 0.001)
    assertNull(activity.sampleList[20].heartRate)
    assertEquals(6.toShort(), activity.sampleList[20].altitude)
    assertEquals(5.9811f, activity.sampleList[20].speed!!, 0.001f)
    assertNull(activity.sampleList[20].cadence)
    assertEquals(301, activity.sampleList[20].distance)

    assertEquals(((39 * 60) + 5) * 1000L, activity.sampleList[378].timestamp)
    assertEquals(37.8765614, activity.sampleList[378].position!!.latitude, 0.001)
    assertEquals(-122.4601646, activity.sampleList[378].position!!.longitude, 0.001)
    assertNull(activity.sampleList[378].heartRate)
    assertEquals(10.toShort(), activity.sampleList[378].altitude)
    // speed must be 0 (corrected, because distance is decreased in the last sample)
    assertEquals(0f, activity.sampleList[378].speed!!, 0.001f)
    assertNull(activity.sampleList[378].cadence)
    assertEquals(8349, activity.sampleList[378].distance)
  }

  /** This test parses a TCX file from a Garmin Edge 705 (Running, heartrate data, 2 laps). */
  @Test
  fun testEdge705_Running_Heartrate_2Laps() {

    val activity = parser.parseActivity("misc/testdata/garmin-tcx/Edge705-Running-Heartrate-2Laps.tcx")
    assertEquals(AVActivity.ActivityFileType.GARMIN_TCX, activity.fileType)
    assertEquals("Garmin EDGE705", activity.deviceName)
    assertEquals(AVActivity.DYNAMIC_RECORDING_INTERVAL, activity.recordingInterval)
    assertTrue(activity.recordingMode.isHeartRate)
    assertTrue(activity.recordingMode.isAltitude)
    assertTrue(activity.recordingMode.isSpeed)
    assertTrue(activity.recordingMode.isCadence)
    assertTrue(activity.recordingMode.isLocation)
    assertEquals(LocalDateTime.of(2009, 12, 9, 6, 54, 25), activity.dateTime)
    assertEquals(6086 * 10, activity.duration)

    // heart rates
    assertEquals(157.toShort(), activity.heartRateAVG)
    assertEquals(173.toShort(), activity.heartRateMax)
    assertEquals(2251, activity.energy)

    // heartrate limits not available in TCX files
    assertTrue(activity.heartRateLimits.isEmpty())

    // distance & speed & odometer
    assertEquals(18990, activity.speed!!.distance)
    assertEquals(164.425f, activity.speed!!.speedMax, 0.001f)
    assertEquals(11.232f, activity.speed!!.speedAvg, 0.001f)

    // altitude
    assertEquals(94.toShort(), activity.altitude!!.altitudeMin)
    assertEquals(115.toShort(), activity.altitude!!.altitudeAvg)
    assertEquals(153.toShort(), activity.altitude!!.altitudeMax)
    assertEquals(388, activity.altitude!!.ascent)

    // cadence
    assertEquals(88.toShort(), activity.cadence!!.cadenceAvg)
    assertEquals(90.toShort(), activity.cadence!!.cadenceMax)

    // lap data
    assertEquals(2, activity.lapList.size)

    assertEquals((56 * 60 + 20) * 10, activity.lapList[0].timeSplit)
    assertEquals(168.toShort(), activity.lapList[0].heartRateSplit)
    assertEquals(158.toShort(), activity.lapList[0].heartRateAVG)
    assertEquals(173.toShort(), activity.lapList[0].heartRateMax)
    assertEquals(10618, activity.lapList[0].speed!!.distance)
    assertEquals(11.310f, activity.lapList[0].speed!!.speedAVG, 0.001f)
    assertEquals(135.toShort(), activity.lapList[0].altitude!!.altitude)
    assertEquals(213, activity.lapList[0].altitude!!.ascent)
    assertEquals(9.009f, activity.lapList[0].speed!!.speedEnd, 0.001f)
    assertEquals(86.toShort(), activity.lapList[0].speed!!.cadence)
    assertEquals(51.030515, activity.lapList[0].positionSplit!!.latitude, 0.001)
    assertEquals(13.730152, activity.lapList[0].positionSplit!!.longitude, 0.001)

    assertEquals(((56 * 60 + 20) + (45 * 60 + 6)) * 10, activity.lapList[1].timeSplit)
    assertEquals(160.toShort(), activity.lapList[1].heartRateSplit)
    assertEquals(155.toShort(), activity.lapList[1].heartRateAVG)
    assertEquals(166.toShort(), activity.lapList[1].heartRateMax)
    assertEquals(10618 + 8372, activity.lapList[1].speed!!.distance)
    assertEquals(11.138f, activity.lapList[1].speed!!.speedAVG, 0.001f)
    assertEquals(12.568f, activity.lapList[1].speed!!.speedEnd, 0.01f)
    assertEquals(112.toShort(), activity.lapList[1].altitude!!.altitude)
    assertEquals(175, activity.lapList[1].altitude!!.ascent)
    assertNull(activity.lapList[1].speed!!.cadence)
    assertEquals(51.045960, activity.lapList[1].positionSplit!!.latitude, 0.001)
    assertEquals(13.809391, activity.lapList[1].positionSplit!!.longitude, 0.001)

    // sample data
    assertEquals(1254, activity.sampleList.size)

    assertEquals(1 * 1000L, activity.sampleList[0].timestamp)
    assertEquals(51.045824, activity.sampleList[0].position!!.latitude, 0.001)
    assertEquals(13.809552, activity.sampleList[0].position!!.longitude, 0.001)
    assertEquals(81.toShort(), activity.sampleList[0].heartRate)
    assertEquals(110.toShort(), activity.sampleList[0].altitude)
    assertEquals(0f, activity.sampleList[0].speed)
    assertEquals(90.toShort(), activity.sampleList[0].cadence)
    assertEquals(0, activity.sampleList[0].distance)

    assertEquals(72 * 1000L, activity.sampleList[20].timestamp)
    assertEquals(51.044963, activity.sampleList[20].position!!.latitude, 0.001)
    assertEquals(13.807715, activity.sampleList[20].position!!.longitude, 0.001)
    assertEquals(121.toShort(), activity.sampleList[20].heartRate)
    assertEquals(108.toShort(), activity.sampleList[20].altitude)
    assertEquals(13.739f, activity.sampleList[20].speed!!, 0.001f)
    assertEquals(88.toShort(), activity.sampleList[20].cadence)
    assertEquals(168, activity.sampleList[20].distance)

    // last sample of last lap
    assertEquals(6086 * 1000L, activity.sampleList[1253].timestamp)
    assertEquals(51.045960, activity.sampleList[1253].position!!.latitude, 0.001)
    assertEquals(13.809391, activity.sampleList[1253].position!!.longitude, 0.001)
    assertEquals(160.toShort(), activity.sampleList[1253].heartRate)
    assertEquals(112.toShort(), activity.sampleList[1253].altitude)
    assertEquals(12.5676f, activity.sampleList[1253].speed!!, 0.001f)
    assertNull(activity.sampleList[1253].cadence)
    assertEquals(18990, activity.sampleList[1253].distance)
  }

  /**
   * This test parses a TCX file from a Garmin Forerunner 405 (Running, 6 laps, with heartrate and run cadence data).
   */
  @Test
  fun testForerunner405_Running_Heartrate_RunCadence() {

    val activity = parser.parseActivity("misc/testdata/garmin-tcx/Forerunner405-Running_CadenceSensor.tcx")
    assertEquals(AVActivity.ActivityFileType.GARMIN_TCX, activity.fileType)
    assertEquals("Garmin Forerunner 405 Software Version 2.80", activity.deviceName)
    assertEquals(AVActivity.DYNAMIC_RECORDING_INTERVAL, activity.recordingInterval)
    assertTrue(activity.recordingMode.isHeartRate)
    assertFalse(activity.recordingMode.isAltitude)
    assertTrue(activity.recordingMode.isSpeed)
    assertTrue(activity.recordingMode.isCadence)
    assertFalse(activity.recordingMode.isLocation)
    assertEquals(LocalDateTime.of(2017, 1, 16, 19, 2, 0), activity.dateTime)
    assertEquals(1542 * 10, activity.duration)

    // heart rates
    assertEquals(173.toShort(), activity.heartRateAVG)
    assertEquals(191.toShort(), activity.heartRateMax)
    assertEquals(446, activity.energy)

    // heartrate limits not available in TCX files
    assertTrue(activity.heartRateLimits.isEmpty())

    // distance & speed & odometer
    assertEquals(5599, activity.speed!!.distance)
    assertEquals(16.5737f, activity.speed!!.speedMax, 0.001f)
    assertEquals(13.0716f, activity.speed!!.speedAvg, 0.001f)

    // altitude
    assertNull(activity.altitude)

    // (run) cadence
    assertEquals(80.toShort(), activity.cadence!!.cadenceAvg)
    assertEquals(90.toShort(), activity.cadence!!.cadenceMax)

    // lap data (check the first only)
    assertEquals(6, activity.lapList.size)

    assertEquals((4 * 60 + 56) * 10, activity.lapList[0].timeSplit)
    assertEquals(164.toShort(), activity.lapList[0].heartRateSplit)
    assertEquals(150.toShort(), activity.lapList[0].heartRateAVG)
    assertEquals(164.toShort(), activity.lapList[0].heartRateMax)
    assertEquals(1000, activity.lapList[0].speed!!.distance)
    assertEquals(12.1622f, activity.lapList[0].speed!!.speedAVG, 0.001f)
    assertEquals(12.3965f, activity.lapList[0].speed!!.speedEnd, 0.001f)
    assertNull(activity.lapList[0].altitude)
    assertEquals(80.toShort(), activity.lapList[0].speed!!.cadence)
    assertNull(activity.lapList[0].positionSplit)

    // sample data
    assertEquals(270, activity.sampleList.size)

    assertEquals(1 * 1000L, activity.sampleList[0].timestamp)
    assertEquals(94.toShort(), activity.sampleList[0].heartRate)
    assertEquals(0f, activity.sampleList[0].speed)
    assertEquals(50.toShort(), activity.sampleList[0].cadence)
    assertEquals(2, activity.sampleList[0].distance)
    assertNull(activity.sampleList[0].altitude)
    assertNull(activity.sampleList[0].position)

    assertEquals(31 * 1000L, activity.sampleList[10].timestamp)
    assertEquals(125.toShort(), activity.sampleList[10].heartRate)
    assertEquals(11.5263f, activity.sampleList[10].speed!!, 0.001f)
    assertEquals(90.toShort(), activity.sampleList[10].cadence)
    assertEquals(92, activity.sampleList[10].distance)
    assertNull(activity.sampleList[10].altitude)
    assertNull(activity.sampleList[10].position)

    assertEquals(86 * 1000L, activity.sampleList[20].timestamp)
    assertEquals(150.toShort(), activity.sampleList[20].heartRate)
    assertEquals(12.0612f, activity.sampleList[20].speed!!, 0.001f)
    assertEquals(79.toShort(), activity.sampleList[20].cadence)
    assertEquals(278, activity.sampleList[20].distance)
    assertNull(activity.sampleList[20].altitude)
    assertNull(activity.sampleList[20].position)
  }
}
