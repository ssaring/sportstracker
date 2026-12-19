package de.saring.activityviewer.parser.impl

import de.saring.activityviewer.core.AVException
import de.saring.activityviewer.data.AVActivity
import de.saring.activityviewer.parser.ActivityParser
import java.time.LocalDateTime
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test

/**
 * This class contains all unit tests for the PolarRS200SDParser class.
 *
 * @author Stefan Saring
 */
class PolarRS200SDParserTest {

  /** Instance to be tested. */
  private val parser: ActivityParser = PolarRS200SDParser()

  /** This method must fail on parsing an activity file which doesn't exists. */
  @Test
  fun testParseActivityMissingFile() {
    assertThrows(AVException::class.java) {
      parser.parseActivity("misc/testdata/rs200sd-sample-123.xml")
    }
  }

  /** This test method parses an RS200SD activity file with speed data. */
  @Test
  fun testParseActivityWithSpeedData() {

    // parse activity file
    val activity = parser.parseActivity("misc/testdata/rs200sd-sample.xml")

    // check activity data
    assertEquals(AVActivity.ActivityFileType.RS200SDRAW, activity.fileType)
    assertEquals("Polar RS200", activity.deviceName)
    assertTrue(activity.recordingMode.isHeartRate)

    assertEquals(LocalDateTime.of(2006, 2, 20, 16, 54, 11), activity.dateTime)
    assertEquals(28 * 60 * 10 + 51 * 10 + 6, activity.duration)

    // heart rates
    assertEquals(161.toShort(), activity.heartRateAVG)
    assertEquals(181.toShort(), activity.heartRateMax)

    // energy
    assertEquals(404, activity.energy)

    // heartrate limits
    assertEquals(5, activity.heartRateLimits.size)
    assertEquals(100.toShort(), activity.heartRateLimits[0].lowerHeartRate)
    assertEquals(118.toShort(), activity.heartRateLimits[0].upperHeartRate)
    assertEquals(25, activity.heartRateLimits[0].timeWithin)
    assertEquals(140.toShort(), activity.heartRateLimits[2].lowerHeartRate)
    assertEquals(158.toShort(), activity.heartRateLimits[2].upperHeartRate)
    assertEquals(485, activity.heartRateLimits[2].timeWithin)

    // distance & speed & odometer
    assertEquals(5680, activity.speed!!.distance)
    assertEquals(13745, (activity.speed!!.speedMax * 1000).toInt())
    assertEquals(11811, (activity.speed!!.speedAvg * 1000).toInt())

    // lap data
    assertEquals(6, activity.lapList.size)

    assertEquals(173.toShort(), activity.lapList[0].heartRateSplit)
    assertEquals(151.toShort(), activity.lapList[0].heartRateAVG)
    assertEquals(173.toShort(), activity.lapList[0].heartRateMax)
    assertEquals(1000, activity.lapList[0].speed!!.distance)
    assertEquals(11428, (activity.lapList[0].speed!!.speedAVG * 1000).toInt())
    assertEquals(12756, (activity.lapList[0].speed!!.speedEnd * 1000).toInt())

    assertEquals(165.toShort(), activity.lapList[2].heartRateSplit)
    assertEquals(165.toShort(), activity.lapList[2].heartRateAVG)
    assertEquals(174.toShort(), activity.lapList[2].heartRateMax)
    assertEquals(3000, activity.lapList[2].speed!!.distance)
    assertEquals(11842, (activity.lapList[2].speed!!.speedAVG * 1000).toInt())
    assertEquals(13249, (activity.lapList[2].speed!!.speedEnd * 1000).toInt())

    assertEquals(181.toShort(), activity.lapList[5].heartRateSplit)
    assertEquals(172.toShort(), activity.lapList[5].heartRateAVG)
    assertEquals(181.toShort(), activity.lapList[5].heartRateMax)
    assertEquals(5680, activity.lapList[5].speed!!.distance)
    assertEquals(11780, (activity.lapList[5].speed!!.speedAVG * 1000).toInt())
    assertEquals(12829, (activity.lapList[5].speed!!.speedEnd * 1000).toInt())
  }
}
