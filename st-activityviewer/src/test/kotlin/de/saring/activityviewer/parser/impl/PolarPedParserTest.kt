package de.saring.activityviewer.parser.impl

import de.saring.activityviewer.core.AVException
import de.saring.activityviewer.data.AVActivity
import java.time.LocalDateTime
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test

/**
 * This class contains all unit tests for the PolarPedParser class.
 *
 * @author Stefan Saring (Kotlin port)
 * @author Philippe Marzouk
 */
class PolarPedParserTest {

  /** Instance to be tested. */
  private val parser = PolarPedParser()

  private val testActivityFilename = "misc/testdata/polarpersonaltrainer/polar-ped-sample.ped"

  /** This method must fail on parsing an exerise file which doesn't exists. */
  @Test
  fun testParseActivityMissingFile() {
    assertThrows(AVException::class.java) {
      parser.parseActivity("misc/testdata/missing-file.ped")
    }
  }

  /** This test parses a valid PED activity file and returns the first activity. */
  @Test
  fun testParseActivity() {
    val activity = parser.parseActivity(testActivityFilename)

    assertEquals(AVActivity.ActivityFileType.PED, activity.fileType)
    assertEquals("Polar PED", activity.deviceName)
    assertTrue(activity.recordingMode.isHeartRate)
    assertEquals(LocalDateTime.of(2010, 4, 2, 19, 19, 0), activity.dateTime)
    assertEquals(31560, activity.duration)
    assertEquals(12800, activity.speed!!.distance)
    assertEquals(14600, (activity.speed!!.speedAvg * 1000).toInt())

    assertEquals(367, activity.energy)

    assertEquals(127.toShort(), activity.heartRateAVG)
    assertEquals(141.toShort(), activity.heartRateMax)
  }
}
