package de.saring.activityviewer.parser.impl

import de.saring.activityviewer.core.AVException
import de.saring.activityviewer.data.AVActivity
import de.saring.activityviewer.parser.ActivityParser
import java.time.LocalDateTime
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test

/**
 * This class contains all unit tests for the SmartsyncCSVParser class.
 *
 * @author Stefan Saring (Kotlin port)
 * @author Kai Pastor
 */
class SmartsyncCSVParserTest {

  /** Instance to be tested. */
  private val parser: ActivityParser = SmartsyncCSVParser()

  /** This method must fail on parsing an exerise file which doesn't exists. */
  @Test
  fun testParseActivityMissingFile() {
    assertThrows(AVException::class.java) {
      parser.parseActivity("misc/testdata/sample-123.csv")
    }
  }

  /** This test parses a valid Smartsync CSV file which contains heartrate data only. */
  @Test
  fun testParseSuccess() {

    val activity = parser.parseActivity("misc/testdata/smartsync-sample.csv")

    // check activity data
    assertEquals(AVActivity.ActivityFileType.SSCSV, activity.fileType)
    assertEquals("Oregon Scientific Smartsync", activity.deviceName)

    assertTrue(activity.recordingMode.isHeartRate)
    assertFalse(activity.recordingMode.isAltitude)
    assertFalse(activity.recordingMode.isSpeed)
    assertFalse(activity.recordingMode.isCadence)
    assertFalse(activity.recordingMode.isPower)
    assertEquals(LocalDateTime.of(2008, 4, 19, 12, 45, 19), activity.dateTime)
    assertEquals((294 - 1) * 2 * 10, activity.duration)
    assertEquals(2.toShort(), activity.recordingInterval)

    assertEquals(147.toShort(), activity.heartRateAVG)
    assertEquals(180.toShort(), activity.heartRateMax)

    // check lap data (first, one from middle and last lap only)
    assertEquals(0, activity.lapList.size)

    // check sample data (first, two from middle and last only)
    assertEquals(294, activity.sampleList.size)
    assertEquals(0L, activity.sampleList[0].timestamp)
    assertEquals(71.toShort(), activity.sampleList[0].heartRate)

    assertEquals(100 * 2 * 1000L, activity.sampleList[100].timestamp)
    assertEquals(152.toShort(), activity.sampleList[100].heartRate)

    assertEquals(200 * 2 * 1000L, activity.sampleList[200].timestamp)
    assertEquals(156.toShort(), activity.sampleList[200].heartRate)

    assertEquals(293 * 2 * 1000L, activity.sampleList[293].timestamp)
    assertEquals(163.toShort(), activity.sampleList[293].heartRate)
  }
}
