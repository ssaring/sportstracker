package de.saring.activityviewer.parser.impl

import de.saring.activityviewer.core.AVException
import de.saring.activityviewer.data.AVActivity
import de.saring.activityviewer.parser.ActivityParser
import java.time.LocalDateTime
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test

/**
 * This class contains all unit tests for the TopoGrafixGpxParser class.
 *
 * @author Stefan Saring
 */
class TopoGrafixGpxParserTest {

  /** Instance to be tested. */
  private val parser: ActivityParser = TopoGrafixGpxParser()

  /** This method must fail on parsing an exerise file which doesn't exists. */
  @Test
  fun testParseActivityMissingFile() {
    assertThrows(AVException::class.java) {
      parser.parseActivity("misc/testdata/gpx/unknown-file.gpx")
    }
  }

  /**
   * This test parses a GPX file for a bike tour created by GPSies.com. It contains track (location), time and altitude
   * data.
   */
  @Test
  fun testGpxBikeTour() {

    val activity = parser.parseActivity("misc/testdata/gpx/bike-tour-gpsies.gpx")

    // check basic activity data
    assertEquals(AVActivity.ActivityFileType.GPX, activity.fileType)
    assertEquals("Garmin GPX", activity.deviceName)
    assertEquals(AVActivity.DYNAMIC_RECORDING_INTERVAL, activity.recordingInterval)
    assertFalse(activity.recordingMode.isHeartRate)
    assertTrue(activity.recordingMode.isAltitude)
    assertTrue(activity.recordingMode.isSpeed)
    assertFalse(activity.recordingMode.isHeartRate)
    assertFalse(activity.recordingMode.isCadence)
    assertFalse(activity.recordingMode.isPower)
    assertFalse(activity.recordingMode.isTemperature)
    assertTrue(activity.recordingMode.isLocation)
    assertFalse(activity.recordingMode.isIntervalActivity)

    // Check activity time and duration
    assertEquals(LocalDateTime.of(2010, 8, 10, 17, 27, 47), activity.dateTime)
    assertEquals(((47 * 60) + 6) * 10, activity.duration)

    // check altitude data
    assertEquals(236.toShort(), activity.altitude!!.altitudeMin)
    assertEquals(270.toShort(), activity.altitude!!.altitudeAvg)
    assertEquals(315.toShort(), activity.altitude!!.altitudeMax)
    assertEquals(245, activity.altitude!!.ascent)

    // check speed summary data
    assertEquals(39.38832f, activity.speed!!.speedMax)
    assertEquals(16484, activity.speed!!.distance)
    assertEquals(20.998724f, activity.speed!!.speedAvg, 0.0001f)

    // check sample data
    assertEquals(199, activity.sampleList.size)

    assertEquals(0L, activity.sampleList[0].timestamp)
    assertEquals(51.05423620, activity.sampleList[0].position!!.latitude, 0.00001)
    assertEquals(13.83243080, activity.sampleList[0].position!!.longitude, 0.00001)
    assertEquals(236.toShort(), activity.sampleList[0].altitude)
    assertEquals(0f, activity.sampleList[0].speed)
    assertNull(activity.sampleList[0].heartRate)
    assertNull(activity.sampleList[0].cadence)
    assertEquals(0, activity.sampleList[0].distance)

    assertEquals(77000L, activity.sampleList[10].timestamp)
    assertEquals(51.05160000, activity.sampleList[10].position!!.latitude, 0.00001)
    assertEquals(13.82978000, activity.sampleList[10].position!!.longitude, 0.00001)
    assertEquals(255.toShort(), activity.sampleList[10].altitude)
    assertEquals(22.800179f, activity.sampleList[10].speed)

    assertEquals(2826000L, activity.sampleList[198].timestamp)
    assertEquals(51.01730000, activity.sampleList[198].position!!.latitude, 0.00001)
    assertEquals(13.95372000, activity.sampleList[198].position!!.longitude, 0.00001)
    assertEquals(243.toShort(), activity.sampleList[198].altitude)
    assertEquals(21.250275f, activity.sampleList[198].speed)
  }

  /**
   * This test parses a GPX file for a bike tour created by Garmin Oregon with heart rate monitor. It contains track
   * (location), time, altitude and heart rate data.
   */
  @Test
  fun testGpxGarminOregonHeartRateBikeTour() {
    val activity = parser.parseActivity("misc/testdata/gpx/bike-tour-garmin-oregon-with-heartrate.gpx")

    // check basic activity data
    assertEquals(AVActivity.ActivityFileType.GPX, activity.fileType)
    assertEquals("Garmin GPX", activity.deviceName)
    assertEquals(AVActivity.DYNAMIC_RECORDING_INTERVAL, activity.recordingInterval)
    assertTrue(activity.recordingMode.isHeartRate)
    assertTrue(activity.recordingMode.isAltitude)
    assertTrue(activity.recordingMode.isSpeed)
    assertTrue(activity.recordingMode.isHeartRate)
    assertFalse(activity.recordingMode.isCadence)
    assertFalse(activity.recordingMode.isPower)
    assertFalse(activity.recordingMode.isTemperature)
    assertTrue(activity.recordingMode.isLocation)
    assertFalse(activity.recordingMode.isIntervalActivity)

    // Check activity time and duration
    assertEquals(LocalDateTime.of(2012, 3, 2, 6, 53, 51), activity.dateTime)
    assertEquals(6090, activity.duration)

    // check altitude data
    assertEquals(32.toShort(), activity.altitude!!.altitudeMin)
    assertEquals(41.toShort(), activity.altitude!!.altitudeAvg)
    assertEquals(53.toShort(), activity.altitude!!.altitudeMax)
    assertEquals(41, activity.altitude!!.ascent)

    // check speed summary data
    assertEquals(37.978153f, activity.speed!!.speedMax)
    assertEquals(4494, activity.speed!!.distance)
    assertEquals(26.565517f, activity.speed!!.speedAvg)

    // check heartRate data
    assertEquals(152.toShort(), activity.heartRateAVG)
    assertEquals(169.toShort(), activity.heartRateMax)

    // check sample data
    assertEquals(204, activity.sampleList.size)

    assertEquals(0L, activity.sampleList[0].timestamp)
    assertEquals(50.823521, activity.sampleList[0].position!!.latitude, 0.00001)
    assertEquals(4.672067, activity.sampleList[0].position!!.longitude, 0.00001)
    assertEquals(52.toShort(), activity.sampleList[0].altitude)
    assertEquals(0f, activity.sampleList[0].speed)
    assertEquals(158.toShort(), activity.sampleList[0].heartRate)
    assertNull(activity.sampleList[0].cadence)
    assertEquals(0, activity.sampleList[0].distance)

    assertEquals(303000L, activity.sampleList[101].timestamp)
    assertEquals(50.816284, activity.sampleList[101].position!!.latitude, 0.00001)
    assertEquals(4.65173, activity.sampleList[101].position!!.longitude, 0.00001)
    assertEquals(45.toShort(), activity.sampleList[101].altitude)
    assertEquals(36.26108f, activity.sampleList[101].speed)
    assertEquals(156.toShort(), activity.sampleList[101].heartRate)

    assertEquals(609000L, activity.sampleList[203].timestamp)
    assertEquals(50.802288, activity.sampleList[203].position!!.latitude, 0.00001)
    assertEquals(4.639261, activity.sampleList[203].position!!.longitude, 0.00001)
    assertEquals(33.toShort(), activity.sampleList[203].altitude)
    assertEquals(32.644943f, activity.sampleList[203].speed)
    assertEquals(154.toShort(), activity.sampleList[203].heartRate)
  }

  /**
   * This test parses a GPX file for a bike tour created by Garmin Oregon with heart rate monitor. It's almost identical
   * to the file "bike-tour-garmin-oregon-with-heartrate.gpx", but it's using the "TrackPointExtensionv2" XML schema
   * instead of v1. The v2 schema is being used by modern GPS tools, e.g. the GPX export of the OpenTracks app.
   */
  @Test
  fun testGpxTrackPointExtensionv2() {
    val activity = parser.parseActivity("misc/testdata/gpx/bike-tour-garmin-oregon-trackpointextension-v2.gpx")

    // check basic activity data
    assertEquals(AVActivity.ActivityFileType.GPX, activity.fileType)
    assertEquals("Garmin GPX", activity.deviceName)
    assertEquals(AVActivity.DYNAMIC_RECORDING_INTERVAL, activity.recordingInterval)
    assertTrue(activity.recordingMode.isHeartRate)
    assertTrue(activity.recordingMode.isAltitude)
    assertTrue(activity.recordingMode.isSpeed)
    assertTrue(activity.recordingMode.isHeartRate)
    assertFalse(activity.recordingMode.isCadence)
    assertFalse(activity.recordingMode.isPower)
    assertFalse(activity.recordingMode.isTemperature)
    assertTrue(activity.recordingMode.isLocation)
    assertFalse(activity.recordingMode.isIntervalActivity)

    // Check activity time and duration
    assertEquals(LocalDateTime.of(2012, 3, 2, 6, 53, 51), activity.dateTime)
    assertEquals(6090, activity.duration)

    // check altitude data
    assertEquals(32.toShort(), activity.altitude!!.altitudeMin)
    assertEquals(41.toShort(), activity.altitude!!.altitudeAvg)
    assertEquals(53.toShort(), activity.altitude!!.altitudeMax)
    assertEquals(41, activity.altitude!!.ascent)

    // check speed summary data
    assertEquals(37.978153f, activity.speed!!.speedMax)
    assertEquals(4494, activity.speed!!.distance)
    assertEquals(26.565517f, activity.speed!!.speedAvg)

    // check heartRate data
    assertEquals(152.toShort(), activity.heartRateAVG)
    assertEquals(169.toShort(), activity.heartRateMax)

    // check sample data
    assertEquals(204, activity.sampleList.size)

    assertEquals(0L, activity.sampleList[0].timestamp)
    assertEquals(50.823521, activity.sampleList[0].position!!.latitude, 0.00001)
    assertEquals(4.672067, activity.sampleList[0].position!!.longitude, 0.00001)
    assertEquals(52.toShort(), activity.sampleList[0].altitude)
    assertEquals(0f, activity.sampleList[0].speed)
    assertEquals(158.toShort(), activity.sampleList[0].heartRate)
    assertNull(activity.sampleList[0].cadence)
    assertEquals(0, activity.sampleList[0].distance)

    assertEquals(303000L, activity.sampleList[101].timestamp)
    assertEquals(50.816284, activity.sampleList[101].position!!.latitude, 0.00001)
    assertEquals(4.65173, activity.sampleList[101].position!!.longitude, 0.00001)
    assertEquals(45.toShort(), activity.sampleList[101].altitude)
    assertEquals(36.26108f, activity.sampleList[101].speed)
    assertEquals(156.toShort(), activity.sampleList[101].heartRate)

    assertEquals(609000L, activity.sampleList[203].timestamp)
    assertEquals(50.802288, activity.sampleList[203].position!!.latitude, 0.00001)
    assertEquals(4.639261, activity.sampleList[203].position!!.longitude, 0.00001)
    assertEquals(33.toShort(), activity.sampleList[203].altitude)
    assertEquals(32.644943f, activity.sampleList[203].speed)
    assertEquals(154.toShort(), activity.sampleList[203].heartRate)
  }

  /**
   * This test parses a GPX file for a bike tour created by Holux FunTrek 130 pro with heart rate monitor. It contains
   * track (location), time, altitude and heart rate data. Note that first version of the test file is derived from a
   * Garmin Oregon track file, which has been manually patched to be aligned with the example shown in feature request
   * 3432983
   */
  @Test
  fun testGpxHoluxFunTrek130ProHeartRateBikeTour() {
    val activity = parser.parseActivity("misc/testdata/gpx/bike-tour-holux-funtrek-130-pro-with-heartrate.gpx")

    // check basic activity data
    assertEquals(AVActivity.ActivityFileType.GPX, activity.fileType)
    assertEquals("Garmin GPX", activity.deviceName)
    assertEquals(AVActivity.DYNAMIC_RECORDING_INTERVAL, activity.recordingInterval)
    assertTrue(activity.recordingMode.isHeartRate)
    assertTrue(activity.recordingMode.isAltitude)
    assertTrue(activity.recordingMode.isSpeed)
    assertTrue(activity.recordingMode.isHeartRate)
    assertFalse(activity.recordingMode.isCadence)
    assertFalse(activity.recordingMode.isPower)
    assertFalse(activity.recordingMode.isTemperature)
    assertTrue(activity.recordingMode.isLocation)
    assertFalse(activity.recordingMode.isIntervalActivity)

    // Check activity time and duration
    assertEquals(LocalDateTime.of(2011, 11, 3, 9, 9, 25), activity.dateTime)
    assertEquals(1780, activity.duration)

    // check altitude data
    assertEquals(212.toShort(), activity.altitude!!.altitudeMin)
    assertEquals(221.toShort(), activity.altitude!!.altitudeAvg)
    assertEquals(226.toShort(), activity.altitude!!.altitudeMax)
    assertEquals(22, activity.altitude!!.ascent)

    // check speed summary data
    assertEquals(39.3484f, activity.speed!!.speedMax)
    assertEquals(1055, activity.speed!!.distance)
    assertEquals(21.337078f, activity.speed!!.speedAvg)

    // check heartRate data
    assertEquals(140.toShort(), activity.heartRateAVG)
    assertEquals(166.toShort(), activity.heartRateMax)

    // check sample data
    assertEquals(179, activity.sampleList.size)

    assertEquals(0L, activity.sampleList[0].timestamp)
    assertEquals(49.990125, activity.sampleList[0].position!!.latitude, 0.00001)
    assertEquals(36.34850472, activity.sampleList[0].position!!.longitude, 0.00001)
    assertEquals(224.toShort(), activity.sampleList[0].altitude)
    assertEquals(0f, activity.sampleList[0].speed)
    assertEquals(81.toShort(), activity.sampleList[0].heartRate)
    assertNull(activity.sampleList[0].cadence)
    assertEquals(0, activity.sampleList[0].distance)

    assertEquals(90000L, activity.sampleList[90].timestamp)
    assertEquals(49.98855833, activity.sampleList[90].position!!.latitude, 0.00001)
    assertEquals(36.34222333, activity.sampleList[90].position!!.longitude, 0.00001)
    assertEquals(220.toShort(), activity.sampleList[90].altitude)
    assertEquals(25.607729f, activity.sampleList[90].speed)
    assertEquals(157.toShort(), activity.sampleList[90].heartRate)

    assertEquals(178000L, activity.sampleList[178].timestamp)
    assertEquals(49.98728833, activity.sampleList[178].position!!.latitude, 0.00001)
    assertEquals(36.33563333, activity.sampleList[178].position!!.longitude, 0.00001)
    assertEquals(212.toShort(), activity.sampleList[178].altitude)
    assertEquals(38.86589f, activity.sampleList[178].speed)
    assertEquals(165.toShort(), activity.sampleList[178].heartRate)
  }

  /** This test parses a GPX file, which contains just the track (location) data. */
  @Test
  fun testGpxBikeTourLocationDataOnly() {

    val activity = parser.parseActivity("misc/testdata/gpx/bike-tour-track_only.gpx")

    // check basic activity data
    assertEquals(AVActivity.ActivityFileType.GPX, activity.fileType)
    assertEquals("Garmin GPX", activity.deviceName)
    assertEquals(AVActivity.DYNAMIC_RECORDING_INTERVAL, activity.recordingInterval)
    assertFalse(activity.recordingMode.isHeartRate)
    assertFalse(activity.recordingMode.isAltitude)
    assertFalse(activity.recordingMode.isHeartRate)
    assertFalse(activity.recordingMode.isSpeed)
    assertFalse(activity.recordingMode.isCadence)
    assertFalse(activity.recordingMode.isPower)
    assertFalse(activity.recordingMode.isTemperature)
    assertTrue(activity.recordingMode.isLocation)
    assertFalse(activity.recordingMode.isIntervalActivity)

    // check activity time and duration
    assertNull(activity.dateTime)
    assertNull(activity.duration)
    assertNull(activity.altitude)

    // check sample data
    assertEquals(142, activity.sampleList.size)

    assertNull(activity.sampleList[0].timestamp)
    assertEquals(51.41659034, activity.sampleList[0].position!!.latitude, 0.00001)
    assertEquals(14.94992411, activity.sampleList[0].position!!.longitude, 0.00001)
    assertNull(activity.sampleList[0].heartRate)
    assertNull(activity.sampleList[0].altitude)
    assertNull(activity.sampleList[0].speed)
    assertNull(activity.sampleList[0].cadence)
    assertNull(activity.sampleList[0].distance)

    assertNull(activity.sampleList[10].timestamp)
    assertEquals(51.4178715, activity.sampleList[10].position!!.latitude, 0.00001)
    assertEquals(14.94420463, activity.sampleList[10].position!!.longitude, 0.00001)
    assertNull(activity.sampleList[10].altitude)

    assertNull(activity.sampleList[141].timestamp)
    assertEquals(51.32114, activity.sampleList[141].position!!.latitude, 0.00001)
    assertEquals(14.99391, activity.sampleList[141].position!!.longitude, 0.00001)
    assertNull(activity.sampleList[141].altitude)
  }
}
