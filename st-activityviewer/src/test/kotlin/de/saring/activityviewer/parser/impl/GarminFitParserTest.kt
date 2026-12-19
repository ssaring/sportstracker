package de.saring.activityviewer.parser.impl

import com.garmin.fit.Sport
import com.garmin.fit.SubSport
import de.saring.activityviewer.core.AVException
import de.saring.activityviewer.data.AVActivity
import de.saring.activityviewer.parser.ActivityParser
import de.saring.activityviewer.parser.impl.garminfit.GarminFitParser
import java.io.File
import java.time.LocalDateTime
import java.util.Locale
import java.util.TimeZone
import org.junit.jupiter.api.AfterAll
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestInstance

/**
 * This class contains all unit tests for the GarminFitParser class.
 *
 * @author Stefan Saring
 */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class GarminFitParserTest {

  /** Instance to be tested. */
  private val parser: ActivityParser = GarminFitParser()

  private val defaultLocale = Locale.getDefault()
  private val defaultTimeZone = TimeZone.getDefault()

  /** Change locale/timezone to Germany (files recorded there), otherwise the datetime comparison fails. */
  @BeforeAll
  fun setUp() {
    Locale.setDefault(Locale.GERMANY)
    TimeZone.setDefault(TimeZone.getTimeZone("Europe/Berlin"))
  }

  /** Reset default locale/timezone afterwards. */
  @AfterAll
  fun tearDown() {
    Locale.setDefault(defaultLocale)
    TimeZone.setDefault(defaultTimeZone)
  }

  /** This method must fail on parsing an activity file which doesn't exists. */
  @Test
  fun testParseActivityMissingFile() {
    assertThrows(AVException::class.java) {
      parser.parseActivity("missing-file.fit")
    }
  }

  /**
   * This method tests the parser with an FIT file which contains only settings data, no activity data. An exception
   * needs to be thrown.
   */
  @Test
  fun testParseActivitySettingsFile() {
    val filename = "misc/testdata/garmin-fit/Settings.fit"
    assertTrue(File(filename).exists())

    assertThrows(AVException::class.java) {
      parser.parseActivity(filename)
    }
  }

  /**
   * This method tests the parser with an activity file with cycling data (contains speed, heartrate, altitude and
   * cadence data).
   */
  @Test
  @Throws(AVException::class)
  fun testParseActivity() {
    // parse activity file
    val activity = parser.parseActivity("misc/testdata/garmin-fit/2010-07-04-06-07-36.fit")

    // check activity data
    assertEquals(AVActivity.ActivityFileType.GARMIN_FIT, activity.fileType)
    assertEquals("GARMIN EDGE500 (SW 2.3)", activity.deviceName)
    assertTrue(activity.recordingMode.isHeartRate)
    assertTrue(activity.recordingMode.isSpeed)
    assertTrue(activity.recordingMode.isLocation)
    assertTrue(activity.recordingMode.isAltitude)
    assertTrue(activity.recordingMode.isCadence)
    assertTrue(activity.recordingMode.isTemperature)

    assertEquals(LocalDateTime.of(2010, 7, 4, 6, 7, 36), activity.dateTime)
    assertEquals(146499, activity.duration)
    assertEquals(160947, activity.totalDuration)

    assertEquals(121, activity.heartRateAVG?.toInt())
    assertEquals(180, activity.heartRateMax?.toInt())
    assertEquals(1567, activity.energy)

    assertEquals(101710, activity.speed?.distance)
    assertEquals(24.9948, activity.speed?.speedAvg!!.toDouble(), 0.001)
    assertEquals(68.4648, activity.speed?.speedMax!!.toDouble(), 0.001)

    assertEquals(1115, activity.altitude?.ascent)
    assertEquals(1110, activity.altitude?.descent)
    assertEquals(127, activity.altitude?.altitudeMin?.toInt())
    assertEquals(290, activity.altitude?.altitudeAvg?.toInt())
    assertEquals(419, activity.altitude?.altitudeMax?.toInt())

    assertEquals(84, activity.cadence?.cadenceAvg?.toInt())
    assertEquals(119, activity.cadence?.cadenceMax?.toInt())
    assertNull(activity.cadence?.cyclesTotal)

    assertEquals(19, activity.temperature?.temperatureMin?.toInt())
    assertEquals(24, activity.temperature?.temperatureAvg?.toInt())
    assertEquals(32, activity.temperature?.temperatureMax?.toInt())

    assertEquals("Cycling", activity.sportType)
    assertEquals(Sport.CYCLING.value.toInt(), activity.sportTypeFit!!.sportTypeId)
    assertNull(activity.sportTypeFit!!.sportSubTypeId)

    // check lap data
    assertEquals(5, activity.lapList.size)
    assertEquals(0 * 36000 + 29 * 600 + 14 * 10 + 9, activity.lapList[0].timeSplit)
    assertEquals(126, activity.lapList[0].heartRateAVG?.toInt())
    assertEquals(146, activity.lapList[0].heartRateMax?.toInt())
    assertEquals(122, activity.lapList[0].heartRateSplit?.toInt())
    assertEquals(11084, activity.lapList[0].speed?.distance)
    assertEquals(22.7334, activity.lapList[0].speed?.speedAVG!!.toDouble(), 0.001)
    assertEquals(22.1364, activity.lapList[0].speed?.speedEnd!!.toDouble(), 0.001)
    assertEquals(151, activity.lapList[0].altitude?.ascent)
    assertEquals(81, activity.lapList[0].altitude?.descent)
    assertEquals(302, activity.lapList[0].altitude?.altitude?.toInt())
    assertEquals(20, activity.lapList[0].temperature?.temperature?.toInt())
    assertEquals(51.05553, activity.lapList[0].positionSplit?.latitude!!, 0.001)
    assertEquals(13.93589, activity.lapList[0].positionSplit?.longitude!!, 0.001)

    assertEquals(2 * 36000 + 11 * 600 + 45 * 10 + 4, activity.lapList[2].timeSplit)
    assertEquals(124, activity.lapList[2].heartRateAVG!!.toInt())
    assertEquals(145, activity.lapList[2].heartRateMax!!.toInt())
    assertEquals(98, activity.lapList[2].heartRateSplit!!.toInt())
    assertEquals(48391, activity.lapList[2].speed!!.distance)
    assertEquals(21.7080, activity.lapList[2].speed!!.speedAVG.toDouble(), 0.001)
    assertEquals(1.0440, activity.lapList[2].speed!!.speedEnd.toDouble(), 0.001)
    assertEquals(342, activity.lapList[2].altitude!!.ascent)
    assertEquals(183, activity.lapList[2].altitude!!.descent)
    assertEquals(417, activity.lapList[2].altitude!!.altitude.toInt())
    assertEquals(24, activity.lapList[2].temperature!!.temperature.toInt())
    assertEquals(51.00746, activity.lapList[2].positionSplit!!.latitude, 0.001)
    assertEquals(14.20151, activity.lapList[2].positionSplit!!.longitude, 0.001)

    assertEquals(4 * 36000 + 28 * 600 + 14 * 10 + 7, activity.lapList[4].timeSplit)
    assertEquals(120, activity.lapList[4].heartRateAVG!!.toInt())
    assertEquals(144, activity.lapList[4].heartRateMax!!.toInt())
    assertEquals(94, activity.lapList[4].heartRateSplit!!.toInt())
    assertEquals(101711, activity.lapList[4].speed!!.distance)
    assertEquals(26.0136, activity.lapList[4].speed!!.speedAVG.toDouble(), 0.001)
    assertEquals(0.0, activity.lapList[4].speed!!.speedEnd.toDouble(), 0.001)
    assertEquals(206, activity.lapList[4].altitude!!.ascent)
    assertEquals(220, activity.lapList[4].altitude!!.descent)
    assertEquals(237, activity.lapList[4].altitude!!.altitude.toInt())
    assertEquals(30, activity.lapList[4].temperature!!.temperature.toInt())
    assertEquals(51.05450, activity.lapList[4].positionSplit!!.latitude, 0.001)
    assertEquals(13.83227, activity.lapList[4].positionSplit!!.longitude, 0.001)

    // check sample data
    assertEquals(8235, activity.sampleList.size)
    assertEquals(1000, activity.sampleList[0].timestamp!!.toInt())
    assertEquals(97, activity.sampleList[0].heartRate!!.toInt())
    assertEquals(0, activity.sampleList[0].distance!!)
    assertEquals(13.8744, activity.sampleList[0].speed!!.toDouble(), 0.001)
    assertEquals(232, activity.sampleList[0].altitude!!.toInt())
    assertEquals(67, activity.sampleList[0].cadence!!.toInt())
    assertEquals(51.05350, activity.sampleList[0].position!!.latitude, 0.001)
    assertEquals(13.83309, activity.sampleList[0].position!!.longitude, 0.001)
    assertEquals(20, activity.sampleList[0].temperature!!.toInt())

    assertEquals(10 * 1000, activity.sampleList[5].timestamp!!.toInt())
    assertEquals(110, activity.sampleList[5].heartRate!!.toInt())
    assertEquals(34, activity.sampleList[5].distance!!)
    assertEquals(12.2364, activity.sampleList[5].speed!!.toDouble(), 0.001)
    assertEquals(233, activity.sampleList[5].altitude!!.toInt())
    assertEquals(69, activity.sampleList[5].cadence!!.toInt())
    assertEquals(51.05323, activity.sampleList[5].position!!.latitude, 0.001)
    assertEquals(13.83324, activity.sampleList[5].position!!.longitude, 0.001)
    assertEquals(20, activity.sampleList[5].temperature!!.toInt())

    assertEquals((4 * 3600 + 28 * 60 + 15) * 1000, activity.sampleList[8234].timestamp!!.toInt())
    assertEquals(94, activity.sampleList[8234].heartRate!!.toInt())
    assertEquals(101710, activity.sampleList[8234].distance!!)
    assertEquals(0.0, activity.sampleList[8234].speed!!.toDouble(), 0.001)
    assertEquals(237, activity.sampleList[8234].altitude!!.toInt())
    assertEquals(0, activity.sampleList[8234].cadence!!.toInt())
    assertEquals(51.05450, activity.sampleList[8234].position!!.latitude, 0.001)
    assertEquals(13.83227, activity.sampleList[8234].position!!.longitude, 0.001)
    assertEquals(30, activity.sampleList[8234].temperature!!.toInt())
  }

  /**
   * This method tests the parser with an activity file with running data recorded by a Garmin Forerunner 910XT. Mostly
   * the differences of this device are tested here.
   */
  @Test
  @Throws(AVException::class)
  fun testParseActivityForerunner910XT() {
    // parse activity file
    val activity = parser.parseActivity("misc/testdata/garmin-fit/Garmin_Forerunner_910XT-Running.fit")

    // check activity data
    assertEquals(AVActivity.ActivityFileType.GARMIN_FIT, activity.fileType)
    assertEquals("GARMIN FR910XT (SW 2.5)", activity.deviceName)
    assertTrue(activity.recordingMode.isHeartRate)
    assertTrue(activity.recordingMode.isSpeed)
    assertTrue(activity.recordingMode.isLocation)
    assertTrue(activity.recordingMode.isAltitude)
    assertFalse(activity.recordingMode.isCadence)
    assertFalse(activity.recordingMode.isTemperature)

    assertEquals(LocalDateTime.of(2012, 9, 29, 17, 2, 19), activity.dateTime)
    assertEquals(30067, activity.duration!!)
    assertEquals(30106, activity.totalDuration!!)

    assertEquals(155, activity.heartRateAVG!!.toInt())
    assertEquals(168, activity.heartRateMax!!.toInt())
    assertEquals(681, activity.energy!!)

    assertEquals(9843, activity.speed!!.distance)
    assertEquals(11.7841, activity.speed!!.speedAvg.toDouble(), 0.001)
    assertEquals(15.2424, activity.speed!!.speedMax.toDouble(), 0.001)

    assertEquals(69, activity.altitude!!.ascent)
    assertEquals(68, activity.altitude!!.descent)
    assertEquals(97, activity.altitude!!.altitudeMin.toInt())
    assertEquals(108, activity.altitude!!.altitudeAvg.toInt())
    assertEquals(116, activity.altitude!!.altitudeMax.toInt())

    assertNull(activity.cadence)
    assertNull(activity.temperature)

    assertEquals("Running / Generic", activity.sportType)
    assertEquals(Sport.RUNNING.value.toInt(), activity.sportTypeFit!!.sportTypeId)
    assertEquals(SubSport.GENERIC.value.toInt(), activity.sportTypeFit!!.sportSubTypeId)

    // check some lap data
    assertEquals(10, activity.lapList.size)

    assertEquals(0 * 36000 + 25 * 600 + 55 * 10 + 4, activity.lapList[4].timeSplit)
    assertEquals(155, activity.lapList[4].heartRateAVG!!.toInt())
    assertEquals(159, activity.lapList[4].heartRateMax!!.toInt())
    assertEquals(159, activity.lapList[4].heartRateSplit!!.toInt())
    assertEquals(5000, activity.lapList[4].speed!!.distance)
    assertEquals(11.5756, activity.lapList[4].speed!!.speedAVG.toDouble(), 0.001)
    assertEquals(11.5848, activity.lapList[4].speed!!.speedEnd.toDouble(), 0.001)
    assertEquals(5, activity.lapList[4].altitude!!.ascent)
    assertEquals(2, activity.lapList[4].altitude!!.descent)
    assertEquals(104, activity.lapList[4].altitude!!.altitude.toInt())
    assertNull(activity.lapList[4].temperature)
    assertEquals(49.42301, activity.lapList[4].positionSplit!!.latitude, 0.001)
    assertEquals(8.620427, activity.lapList[4].positionSplit!!.longitude, 0.001)

    // check some sample data
    assertEquals(743, activity.sampleList.size)
    assertEquals(0, activity.sampleList[0].timestamp!!.toInt())
    assertEquals(79, activity.sampleList[0].heartRate!!.toInt())
    assertEquals(1, activity.sampleList[0].distance!!)
    assertEquals(2.5452, activity.sampleList[0].speed!!.toDouble(), 0.001)
    assertEquals(109, activity.sampleList[0].altitude!!.toInt())
    assertNull(activity.sampleList[0].cadence)
    assertEquals(49.41165, activity.sampleList[0].position!!.latitude, 0.001)
    assertEquals(8.65186, activity.sampleList[0].position!!.longitude, 0.001)
    assertNull(activity.sampleList[0].temperature)

    assertEquals(2048000, activity.sampleList[500].timestamp!!.toInt())
    assertEquals(157, activity.sampleList[500].heartRate!!.toInt())
    assertEquals(6670, activity.sampleList[500].distance!!)
    assertEquals(12.2508, activity.sampleList[500].speed!!.toDouble(), 0.001)
    assertEquals(102, activity.sampleList[500].altitude!!.toInt())
    assertNull(activity.sampleList[500].cadence)
    assertEquals(49.42749, activity.sampleList[500].position!!.latitude, 0.001)
    assertEquals(8.63364, activity.sampleList[500].position!!.longitude, 0.001)
    assertNull(activity.sampleList[500].temperature)
  }

  /**
   * This method tests the parser with an activity file with running data recorded by a Garmin Fenix 2. Mostly the
   * differences of this device are tested here.
   */
  @Test
  @Throws(AVException::class)
  fun testParseActivityFenix2() {
    val activity = parser.parseActivity("misc/testdata/garmin-fit/Garmin_Fenix2_running_with_hrm.fit")

    // check activity data
    assertEquals(AVActivity.ActivityFileType.GARMIN_FIT, activity.fileType)
    assertEquals("GARMIN FENIX2 (SW 4.4)", activity.deviceName)
    assertTrue(activity.recordingMode.isHeartRate)
    assertTrue(activity.recordingMode.isSpeed)
    assertTrue(activity.recordingMode.isLocation)
    assertTrue(activity.recordingMode.isAltitude)
    assertFalse(activity.recordingMode.isCadence)
    assertTrue(activity.recordingMode.isTemperature)

    assertEquals(LocalDateTime.of(2015, 7, 21, 19, 8, 50), activity.dateTime)
    assertEquals(23960, activity.duration!!)
    assertEquals(23960, activity.totalDuration!!)

    assertEquals(169, activity.heartRateAVG!!.toInt())
    assertEquals(192, activity.heartRateMax!!.toInt())
    assertEquals(553, activity.energy!!)

    assertEquals(6235, activity.speed!!.distance)
    assertEquals(9.36, activity.speed!!.speedAvg.toDouble(), 0.01)
    assertEquals(15.58, activity.speed!!.speedMax.toDouble(), 0.01)

    assertEquals(4, activity.altitude!!.ascent)
    assertEquals(4, activity.altitude!!.descent)
    assertEquals(304, activity.altitude!!.altitudeMin.toInt())
    assertEquals(305, activity.altitude!!.altitudeAvg.toInt())
    assertEquals(307, activity.altitude!!.altitudeMax.toInt())

    assertNull(activity.cadence)

    assertEquals(30, activity.temperature!!.temperatureMin.toInt())
    assertEquals(31, activity.temperature!!.temperatureAvg.toInt())
    assertEquals(34, activity.temperature!!.temperatureMax.toInt())

    assertEquals("Generic", activity.sportType)
    assertEquals(Sport.GENERIC.value.toInt(), activity.sportTypeFit!!.sportTypeId)
    assertNull(activity.sportTypeFit!!.sportSubTypeId)

    // check some lap data
    assertEquals(7, activity.lapList.size)

    val lap5 = activity.lapList[4]
    assertEquals(19480, lap5.timeSplit)

    // average values of heart rate are still missing
    // assertEquals(169, lap5.getHeartRateAVG());
    // assertEquals(173, lap5.getHeartRateMax());
    assertEquals(170, lap5.heartRateSplit!!.toInt())
    assertEquals(5000, lap5.speed!!.distance)
    assertEquals(9.24, lap5.speed!!.speedAVG.toDouble(), 0.01)
    assertEquals(8.46, lap5.speed!!.speedEnd.toDouble(), 0.01)
    assertEquals(0, lap5.altitude!!.ascent)
    assertEquals(0, lap5.altitude!!.descent)
    assertEquals(305, lap5.altitude!!.altitude.toInt())
    assertEquals(31, lap5.temperature!!.temperature.toInt())
    assertEquals(49.426330681890, lap5.positionSplit!!.latitude, 0.000001)
    assertEquals(11.115129310637, lap5.positionSplit!!.longitude, 0.000001)

    // check some sample data
    assertEquals(2392, activity.sampleList.size)
    assertEquals(0, activity.sampleList[0].timestamp!!.toInt())
    assertEquals(140, activity.sampleList[0].heartRate!!.toInt())
    assertEquals(0, activity.sampleList[0].distance!!)
    assertEquals(3.56, activity.sampleList[0].speed!!.toDouble(), 0.01)
    assertEquals(304, activity.sampleList[0].altitude!!.toInt())
    assertEquals(73, activity.sampleList[0].cadence!!.toInt())
    assertEquals(49.430309236049, activity.sampleList[0].position!!.latitude, 0.000001)
    assertEquals(11.1262008827179, activity.sampleList[0].position!!.longitude, 0.000001)
    assertEquals(32, activity.sampleList[0].temperature!!.toInt())

    assertEquals(500000, activity.sampleList[500].timestamp!!.toInt())
    assertEquals(166, activity.sampleList[500].heartRate!!.toInt())
    assertEquals(1395, activity.sampleList[500].distance!!)
    assertEquals(9.0, activity.sampleList[500].speed!!.toDouble(), 0.01)
    assertEquals(305, activity.sampleList[500].altitude!!.toInt())
    assertEquals(80, activity.sampleList[500].cadence!!.toInt())
    assertEquals(49.433980593457, activity.sampleList[500].position!!.latitude, 0.000001)
    assertEquals(11.1192220263183, activity.sampleList[500].position!!.longitude, 0.000001)
    assertEquals(32, activity.sampleList[500].temperature!!.toInt())
  }

  /**
   * This method tests the parser with an activity file with cycling data recorded by a Garmin Edge 820. It makes sure
   * that the parser supports the new protocol format 2.0.
   */
  @Test
  @Throws(AVException::class)
  fun testParseActivityEdge820Cycling() {
    val activity = parser.parseActivity("misc/testdata/garmin-fit/Garmin_Edge_820-Cycling.fit")

    // check activity data
    assertEquals(AVActivity.ActivityFileType.GARMIN_FIT, activity.fileType)
    assertEquals("GARMIN EDGE_820 (SW 7.0)", activity.deviceName)
    assertTrue(activity.recordingMode.isHeartRate)
    assertTrue(activity.recordingMode.isSpeed)
    assertTrue(activity.recordingMode.isLocation)
    assertTrue(activity.recordingMode.isAltitude)
    assertTrue(activity.recordingMode.isCadence)
    assertTrue(activity.recordingMode.isTemperature)

    assertEquals(LocalDateTime.of(2017, 5, 13, 8, 18, 55), activity.dateTime)
    assertEquals(70963, activity.duration!!)
    assertEquals(76472, activity.totalDuration!!)

    assertEquals(134, activity.heartRateAVG!!.toInt())
    assertEquals(173, activity.heartRateMax!!.toInt())
    assertEquals(910, activity.energy!!)

    assertEquals(51110, activity.speed!!.distance)
    assertEquals(25.93, activity.speed!!.speedAvg.toDouble(), 0.01)
    assertEquals(56.37, activity.speed!!.speedMax.toDouble(), 0.01)

    assertEquals(653, activity.altitude!!.ascent)
    assertEquals(663, activity.altitude!!.descent)
    assertEquals(35, activity.altitude!!.altitudeMin.toInt())
    assertEquals(130, activity.altitude!!.altitudeAvg.toInt())
    assertEquals(320, activity.altitude!!.altitudeMax.toInt())

    assertEquals(78, activity.cadence!!.cadenceAvg.toInt())
    assertEquals(98, activity.cadence!!.cadenceMax.toInt())
    assertEquals(8069L, activity.cadence!!.cyclesTotal)

    assertEquals(16, activity.temperature!!.temperatureMin.toInt())
    assertEquals(18, activity.temperature!!.temperatureAvg.toInt())
    assertEquals(20, activity.temperature!!.temperatureMax.toInt())

    assertEquals("Cycling / Road", activity.sportType)
    assertEquals(Sport.CYCLING.value.toInt(), activity.sportTypeFit!!.sportTypeId)
    assertEquals(SubSport.ROAD.value.toInt(), activity.sportTypeFit!!.sportSubTypeId)

    // check some lap data
    assertEquals(1, activity.lapList.size)

    val lap1 = activity.lapList[0]
    assertEquals(76472, lap1.timeSplit)
    assertEquals(107, lap1.heartRateSplit!!.toInt())
    assertEquals(51110, lap1.speed!!.distance)
    assertEquals(25.93, lap1.speed!!.speedAVG.toDouble(), 0.01)
    assertEquals(0.0, lap1.speed!!.speedEnd.toDouble(), 0.01)
    assertEquals(653, lap1.altitude!!.ascent)
    assertEquals(663, lap1.altitude!!.descent)
    assertEquals(126, lap1.altitude!!.altitude.toInt())
    assertEquals(19, lap1.temperature!!.temperature.toInt())
    assertEquals(41.467856112867, lap1.positionSplit!!.latitude, 0.000001)
    assertEquals(2.0811714045703, lap1.positionSplit!!.longitude, 0.000001)

    // check some sample data
    assertEquals(1932, activity.sampleList.size)
    assertEquals(0, activity.sampleList[0].timestamp!!.toInt())
    assertEquals(86, activity.sampleList[0].heartRate!!.toInt())
    assertEquals(2, activity.sampleList[0].distance!!)
    assertEquals(7.56, activity.sampleList[0].speed!!.toDouble(), 0.01)
    assertEquals(138, activity.sampleList[0].altitude!!.toInt())
    assertNull(activity.sampleList[0].cadence)
    assertEquals(41.467817220836, activity.sampleList[0].position!!.latitude, 0.000001)
    assertEquals(2.0810086280107, activity.sampleList[0].position!!.longitude, 0.000001)
    assertEquals(20, activity.sampleList[0].temperature!!.toInt())

    assertEquals(216000, activity.sampleList[50].timestamp!!.toInt())
    assertEquals(91, activity.sampleList[50].heartRate!!.toInt())
    assertEquals(1202, activity.sampleList[50].distance!!)
    assertEquals(26.81, activity.sampleList[50].speed!!.toDouble(), 0.01)
    assertEquals(127, activity.sampleList[50].altitude!!.toInt())
    assertEquals(73, activity.sampleList[50].cadence!!.toInt())
    assertEquals(41.471779597923, activity.sampleList[50].position!!.latitude, 0.000001)
    assertEquals(2.0914101507514, activity.sampleList[50].position!!.longitude, 0.000001)
    assertEquals(18, activity.sampleList[50].temperature!!.toInt())

    // check heartrate zone data
    // (heartrate zone boundaries are not available in Edge 820 FIT files, just the time in these zones)
    assertEquals(5, activity.heartRateLimits.size)
    assertEquals(0, activity.heartRateLimits[0].lowerHeartRate)
    assertEquals(0, activity.heartRateLimits[0].upperHeartRate)
    assertFalse(activity.heartRateLimits[0].isAbsoluteRange)
    assertEquals(1, activity.heartRateLimits[0].timeBelow)
    assertEquals(634, activity.heartRateLimits[0].timeWithin)
    assertNull(activity.heartRateLimits[0].timeAbove)

    assertEquals(0, activity.heartRateLimits[2].lowerHeartRate)
    assertEquals(0, activity.heartRateLimits[2].upperHeartRate)
    assertFalse(activity.heartRateLimits[2].isAbsoluteRange)
    assertNull(activity.heartRateLimits[2].timeBelow)
    assertEquals(1565, activity.heartRateLimits[2].timeWithin)
    assertNull(activity.heartRateLimits[2].timeAbove)

    assertEquals(0, activity.heartRateLimits[4].lowerHeartRate)
    assertEquals(0, activity.heartRateLimits[4].upperHeartRate)
    assertFalse(activity.heartRateLimits[4].isAbsoluteRange)
    assertNull(activity.heartRateLimits[4].timeBelow)
    assertEquals(0, activity.heartRateLimits[4].timeWithin)
    assertEquals(0, activity.heartRateLimits[4].timeAbove)
  }

  /**
   * This method tests the parser with an activity file with running data (incl. heartrate, altitude, cadence) recorded
   * by a Garmin Fenix 6 watch. The speed and altitude values in the sample data are stored differently since newer
   * Fenix devices.
   */
  @Test
  @Throws(AVException::class)
  fun testParseActivityFenix6Running() {
    val activity = parser.parseActivity("misc/testdata/garmin-fit/Garmin_Fenix_6-Running.fit")

    // check activity data
    assertEquals(AVActivity.ActivityFileType.GARMIN_FIT, activity.fileType)
    assertEquals("GARMIN FENIX6 (SW 5.0)", activity.deviceName)
    assertTrue(activity.recordingMode.isHeartRate)
    assertTrue(activity.recordingMode.isSpeed)
    assertTrue(activity.recordingMode.isLocation)
    assertTrue(activity.recordingMode.isAltitude)
    assertTrue(activity.recordingMode.isCadence)
    assertTrue(activity.recordingMode.isTemperature)

    assertEquals(LocalDateTime.of(2019, 12, 12, 20, 0, 1, 0), activity.dateTime)
    assertEquals(1238, activity.duration!!)
    assertEquals(1238, activity.totalDuration!!)

    assertEquals(120, activity.heartRateAVG!!.toInt())
    assertEquals(23, activity.energy!!)

    assertEquals(193, activity.speed!!.distance)
    assertEquals(5.6, activity.speed!!.speedAvg.toDouble(), 0.01)
    assertEquals(6.35, activity.speed!!.speedMax.toDouble(), 0.01)

    assertEquals(1, activity.altitude!!.ascent)
    assertEquals(3, activity.altitude!!.altitudeAvg.toInt())

    assertEquals("Generic / Generic", activity.sportType)
    assertEquals(Sport.GENERIC.value.toInt(), activity.sportTypeFit!!.sportTypeId)
    assertEquals(SubSport.GENERIC.value.toInt(), activity.sportTypeFit!!.sportSubTypeId)

    // check some lap data
    assertEquals(1, activity.lapList.size)
    assertEquals(4.7, activity.lapList[0].speed!!.speedEnd.toDouble(), 0.01)
    assertEquals(1, activity.lapList[0].altitude!!.ascent)
    assertEquals(2, activity.lapList[0].altitude!!.altitude.toInt())

    // check some sample data
    assertEquals(29, activity.sampleList.size)
    assertEquals(0, activity.sampleList[0].timestamp!!.toInt())
    assertEquals(5.81, activity.sampleList[0].speed!!.toDouble(), 0.01)
    assertEquals(5, activity.sampleList[0].altitude!!.toInt())

    assertEquals(30 * 1000, activity.sampleList[10].timestamp!!.toInt())
    assertEquals(5.34, activity.sampleList[10].speed!!.toDouble(), 0.01)
    assertEquals(3, activity.sampleList[10].altitude!!.toInt())

    assertEquals(87 * 1000, activity.sampleList[20].timestamp!!.toInt())
    assertEquals(6.15, activity.sampleList[20].speed!!.toDouble(), 0.01)
    assertEquals(2, activity.sampleList[20].altitude!!.toInt())
  }

  /**
   * This method tests the parser with an activity file with running data (incl. heartrate, altitude, cadence) recorded
   * by a Garmin Fenix 6S Pro watch. This test focuses on the heartrate zone data, as this is stored in a different way
   * on newer Garmin devices (e.g. Garmin Fenix 5 or later, Garmin Edge 530 or later)
   */
  @Test
  @Throws(AVException::class)
  fun testParseActivityFenix6SProRunningHeartrateZones() {
    val activity = parser.parseActivity("misc/testdata/garmin-fit/Garmin_Fenix_6S_Pro-Running.fit")

    // check activity data
    assertEquals(AVActivity.ActivityFileType.GARMIN_FIT, activity.fileType)
    assertEquals("GARMIN FENIX6S (SW 13.1)", activity.deviceName)
    assertTrue(activity.recordingMode.isHeartRate)

    // check some basic data
    assertEquals(LocalDateTime.of(2021, 2, 6, 12, 3, 55, 0), activity.dateTime)
    assertEquals(3140, activity.duration!!)
    assertEquals(3540, activity.totalDuration!!)

    assertEquals("Running / Generic", activity.sportType)
    assertEquals(Sport.RUNNING.value.toInt(), activity.sportTypeFit!!.sportTypeId)
    assertEquals(SubSport.GENERIC.value.toInt(), activity.sportTypeFit!!.sportSubTypeId)

    // check heartrate zone data
    assertEquals(5, activity.heartRateLimits.size)
    assertEquals(87, activity.heartRateLimits[0].lowerHeartRate)
    assertEquals(105, activity.heartRateLimits[0].upperHeartRate)
    assertTrue(activity.heartRateLimits[0].isAbsoluteRange)
    assertEquals(0, activity.heartRateLimits[0].timeBelow)
    assertEquals(21, activity.heartRateLimits[0].timeWithin)
    assertNull(activity.heartRateLimits[0].timeAbove)

    assertEquals(121, activity.heartRateLimits[2].lowerHeartRate)
    assertEquals(140, activity.heartRateLimits[2].upperHeartRate)
    assertNull(activity.heartRateLimits[2].timeBelow)
    assertEquals(239, activity.heartRateLimits[2].timeWithin)
    assertNull(activity.heartRateLimits[2].timeAbove)

    assertEquals(157, activity.heartRateLimits[4].lowerHeartRate)
    assertEquals(174, activity.heartRateLimits[4].upperHeartRate)
    assertNull(activity.heartRateLimits[4].timeBelow)
    assertEquals(0, activity.heartRateLimits[4].timeWithin)
    assertEquals(0, activity.heartRateLimits[4].timeAbove)
  }

  /**
   * This method tests the parser with an activity file with running data (incl. heartrate, altitude, cadence) recorded
   * by a Suunto Spartan Sport Wrist HR Baro watch. For Suunto watches is speial handling of the location data needed,
   * they don't store the start position of an activity (just the sample positions).
   */
  @Test
  @Throws(AVException::class)
  fun testParseActivitySuuntoSpartanSportWristHrBaro() {
    val activity = parser.parseActivity("misc/testdata/garmin-fit/Suunto_Spartan_Sport_Wrist_HR_Baro.fit")

    // check activity data
    assertEquals(AVActivity.ActivityFileType.GARMIN_FIT, activity.fileType)
    assertNull(activity.deviceName) // Suunto models are missing in the GarminProduct class (FIT SDK)
    assertTrue(activity.recordingMode.isHeartRate)
    assertTrue(activity.recordingMode.isSpeed)
    assertTrue(activity.recordingMode.isLocation)
    assertTrue(activity.recordingMode.isAltitude)
    assertFalse(activity.recordingMode.isCadence)
    assertTrue(activity.recordingMode.isTemperature)

    assertEquals(LocalDateTime.of(2020, 10, 23, 14, 34, 58, 0), activity.dateTime)
    assertEquals(22404, activity.duration!!)
    assertEquals(22404, activity.totalDuration!!)

    assertEquals(112, activity.heartRateAVG!!.toInt())
    assertEquals(282, activity.energy!!)

    assertEquals(5411, activity.speed!!.distance)
    assertEquals(8.69, activity.speed!!.speedAvg.toDouble(), 0.01)
    assertEquals(35.28, activity.speed!!.speedMax.toDouble(), 0.01)

    assertEquals(99, activity.altitude!!.ascent)
    assertEquals(73, activity.altitude!!.altitudeAvg.toInt())

    assertEquals("Cycling / Mountain", activity.sportType)
    assertEquals(Sport.CYCLING.value.toInt(), activity.sportTypeFit!!.sportTypeId)
    assertEquals(SubSport.MOUNTAIN.value.toInt(), activity.sportTypeFit!!.sportSubTypeId)

    // no lap data contained

    // check some sample data (on Suunto watches some samples may not contain all data)
    assertEquals(2235, activity.sampleList.size)
    assertEquals(0, activity.sampleList[0].timestamp!!.toInt())
    assertNull(activity.sampleList[0].speed)
    assertNull(activity.sampleList[0].altitude)
    assertNull(activity.sampleList[0].position)

    assertEquals(256 * 1000, activity.sampleList[250].timestamp!!.toInt())
    assertEquals(12.10, activity.sampleList[250].speed!!.toDouble(), 0.01)
    assertEquals(85, activity.sampleList[250].altitude!!.toInt())
    assertEquals(52.029409417882, activity.sampleList[250].position!!.latitude, 0.000001)
    assertEquals(6.0244788229465, activity.sampleList[250].position!!.longitude, 0.000001)

    assertEquals(506 * 1000, activity.sampleList[500].timestamp!!.toInt())
    assertEquals(15.98, activity.sampleList[500].speed!!.toDouble(), 0.01)
    assertEquals(69, activity.sampleList[500].altitude!!.toInt())
    assertEquals(52.028528228402, activity.sampleList[500].position!!.latitude, 0.000001)
    assertEquals(6.0391104407608, activity.sampleList[500].position!!.longitude, 0.000001)

    // check heartrate zone data
    // (heartrate zone boundaries are not available in Suunto Spartan FIT files, just the time in these zones)
    assertEquals(3, activity.heartRateLimits.size)
    assertEquals(0, activity.heartRateLimits[0].lowerHeartRate)
    assertEquals(0, activity.heartRateLimits[0].upperHeartRate)
    assertFalse(activity.heartRateLimits[0].isAbsoluteRange)
    assertEquals(1320, activity.heartRateLimits[0].timeBelow)
    assertEquals(191, activity.heartRateLimits[0].timeWithin)
    assertNull(activity.heartRateLimits[0].timeAbove)

    assertEquals(0, activity.heartRateLimits[1].lowerHeartRate)
    assertEquals(0, activity.heartRateLimits[1].upperHeartRate)
    assertFalse(activity.heartRateLimits[1].isAbsoluteRange)
    assertNull(activity.heartRateLimits[1].timeBelow)
    assertEquals(312, activity.heartRateLimits[1].timeWithin)
    assertNull(activity.heartRateLimits[1].timeAbove)

    assertEquals(0, activity.heartRateLimits[2].lowerHeartRate)
    assertEquals(0, activity.heartRateLimits[2].upperHeartRate)
    assertFalse(activity.heartRateLimits[2].isAbsoluteRange)
    assertNull(activity.heartRateLimits[2].timeBelow)
    assertEquals(254, activity.heartRateLimits[2].timeWithin)
    assertEquals(162, activity.heartRateLimits[2].timeAbove)
  }

  /**
   * Tests the parser with a FIT activity file with indoor cycling data recorded in Zwift, which contains data from
   * heartrate, powermeter and cadence sensors. The Zwift recording does not provide normalized power data.
   */
  @Test
  @Throws(AVException::class)
  fun testParseActivityIndoorCyclingPowermeterZwift() {
    val activity = parser.parseActivity("misc/testdata/garmin-fit/Zwift-Cycling_Indoor-Assioma_Uno.fit")

    // check activity data
    assertEquals(AVActivity.ActivityFileType.GARMIN_FIT, activity.fileType)
    assertEquals("ZWIFT (SW 5.62)", activity.deviceName)
    assertTrue(activity.recordingMode.isHeartRate)
    assertTrue(activity.recordingMode.isSpeed)
    assertTrue(activity.recordingMode.isCadence)
    assertTrue(activity.recordingMode.isPower)
    assertTrue(activity.recordingMode.isLocation)

    // check some basic data
    assertEquals(LocalDateTime.of(2021, 12, 12, 10, 15, 49, 0), activity.dateTime)
    assertEquals(3700, activity.duration!!)
    assertEquals(3690, activity.totalDuration!!)

    // check power and cadence data on activity level
    assertEquals(118, activity.power!!.powerAvg.toInt())
    assertEquals(248, activity.power!!.powerMax!!.toInt())
    assertNull(activity.power!!.powerNormalized)

    assertEquals(85, activity.cadence!!.cadenceAvg.toInt())
    assertEquals(100, activity.cadence!!.cadenceMax.toInt())
    assertEquals(0, activity.cadence!!.cyclesTotal)

    assertEquals("Cycling / Virtual Activity", activity.sportType)
    assertEquals(Sport.CYCLING.value.toInt(), activity.sportTypeFit!!.sportTypeId)
    assertEquals(SubSport.VIRTUAL_ACTIVITY.value.toInt(), activity.sportTypeFit!!.sportSubTypeId)

    // check power and cadence data on lap level (just one)
    assertEquals(1, activity.lapList.size)
    assertEquals(118, activity.lapList[0].power!!.powerAvg.toInt())
    assertEquals(248, activity.lapList[0].power!!.powerMax!!.toInt())
    assertNull(activity.lapList[0].power!!.powerNormalized)
    assertEquals(0, activity.lapList[0].speed!!.cadence!!.toInt())

    // check power and cadence data on sample level
    assertEquals(370, activity.sampleList.size)
    assertEquals(66, activity.sampleList[0].power!!.toInt())
    assertEquals(68, activity.sampleList[0].cadence!!.toInt())
    assertEquals(124, activity.sampleList[200].power!!.toInt())
    assertEquals(87, activity.sampleList[200].cadence!!.toInt())
    assertEquals(0, activity.sampleList[369].power!!.toInt())
    assertEquals(0, activity.sampleList[369].cadence!!.toInt())
  }

  /**
   * Tests the parser with a FIT activity file with indoor cycling data recorded on a Garmin Fenix 6S Pro, which
   * contains data from heartrate, powermeter and cadence sensors.
   */
  @Test
  @Throws(AVException::class)
  fun testParseActivityIndoorCyclingPowermeterFenix6() {
    val activity = parser.parseActivity("misc/testdata/garmin-fit/Garmin_Fenix_6S_Pro-Cycling-Indoor-Assioma_Uno.fit")

    // check activity data
    assertEquals(AVActivity.ActivityFileType.GARMIN_FIT, activity.fileType)
    assertEquals("GARMIN FENIX6S (SW 19.2)", activity.deviceName)
    assertTrue(activity.recordingMode.isHeartRate)
    assertTrue(activity.recordingMode.isSpeed)
    assertTrue(activity.recordingMode.isCadence)
    assertTrue(activity.recordingMode.isPower)
    assertFalse(activity.recordingMode.isLocation)

    // check some basic data
    assertEquals(LocalDateTime.of(2021, 12, 12, 10, 15, 53, 0), activity.dateTime)
    assertEquals(3548, activity.duration!!)
    assertEquals(3548, activity.totalDuration!!)

    // check power and cadence data on activity level
    assertEquals(122, activity.power!!.powerAvg.toInt())
    assertEquals(248, activity.power!!.powerMax!!.toInt())
    assertEquals(127, activity.power!!.powerNormalized!!.toInt())

    assertEquals(87, activity.cadence!!.cadenceAvg.toInt())
    assertEquals(101, activity.cadence!!.cadenceMax.toInt())
    assertEquals(517, activity.cadence!!.cyclesTotal!!.toInt())

    assertEquals("Cycling / Indoor Cycling", activity.sportType)
    assertEquals(Sport.CYCLING.value.toInt(), activity.sportTypeFit!!.sportTypeId)
    assertEquals(SubSport.INDOOR_CYCLING.value.toInt(), activity.sportTypeFit!!.sportSubTypeId)

    // check power data on lap level
    assertEquals(3, activity.lapList.size)
    assertEquals(113, activity.lapList[0].power!!.powerAvg.toInt())
    assertEquals(134, activity.lapList[0].power!!.powerMax!!.toInt())
    assertEquals(114, activity.lapList[0].power!!.powerNormalized!!.toInt())
    assertEquals(133, activity.lapList[1].power!!.powerAvg.toInt())
    assertEquals(248, activity.lapList[1].power!!.powerMax!!.toInt())
    assertEquals(136, activity.lapList[1].power!!.powerNormalized!!.toInt())

    // check power and cadence data on sample level
    assertEquals(356, activity.sampleList.size)
    assertEquals(45, activity.sampleList[0].power!!.toInt())
    assertEquals(69, activity.sampleList[0].cadence!!.toInt())
    assertEquals(123, activity.sampleList[100].power!!.toInt())
    assertEquals(91, activity.sampleList[100].cadence!!.toInt())
    assertEquals(60, activity.sampleList[355].power!!.toInt())
    assertEquals(79, activity.sampleList[355].cadence!!.toInt())
  }
}
