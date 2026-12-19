package de.saring.activityviewer.parser

import de.saring.activityviewer.core.AVException
import de.saring.activityviewer.data.AVActivity
import de.saring.util.unitcalc.CalculationUtils
import java.io.File

/**
 * This abstract ActivityParser implementation class contains the basic functionality which can be used by all
 * ActivityParser implementations.
 *
 * @author Stefan Saring
 */
abstract class AbstractActivityParser : ActivityParser {

  /**
   * Helper method for reading the specified binary activity file into an Int array. The reason for integers is: byte
   * values are -128 to 127, int values are converted to 0 to 255, this makes parsing much easier.
   *
   * @param filename filename of activity file to read
   * @return int buffer with the file content (one int for each byte)
   * @throws AVException thrown on read problems
   */
  @Throws(AVException::class)
  protected fun readFileToByteArray(filename: String): IntArray {

    try {
      return File(filename).readBytes().map { unsignedByteToInt(it) }.toIntArray()
    } catch (e: Exception) {
      throw AVException("Failed to read binary content from activity file '$filename' ...", e)
    }
  }

  /**
   * Helper method for reading the specified text-based activity file into a list of strings, one for each line.
   *
   * @param filename filename of activity file to read
   * @return String array with the file content
   * @throws AVException thrown on read problems
   */
  @Throws(AVException::class)
  protected fun readFileToStringList(filename: String): List<String> {

    try {
      return File(filename).readLines()
    } catch (e: Exception) {
      throw AVException("Failed to read text content from activity file '$filename' ...", e)
    }
  }

  /**
   * Converts the unsigned Byte value (0..255) to the appropriate Int value.
   *
   * @param value unsigned Byte value
   * @return appropriate Int value
   */
  private fun unsignedByteToInt(value: Byte): Int = value.toInt().and(0xff)

  /**
   * Calculates the average speed for all laps of the specified activity. This needs to be done for many models because
   * the average lap speed is not part of the recorded data.
   *
   * @param activity the activity for calculation
   */
  protected fun calculateAverageLapSpeed(activity: AVActivity) {

    if (activity.recordingMode.isSpeed) {
      var distanceBefore = 0
      var timeSplitBefore = 0

      activity.lapList.forEach { lap ->
        val lapDistance = lap.speed!!.distance - distanceBefore
        val lapDuration = lap.timeSplit - timeSplitBefore

        distanceBefore = lap.speed!!.distance
        timeSplitBefore = lap.timeSplit

        lap.speed!!.speedAVG =
            CalculationUtils.calculateAvgSpeed(
                    lapDistance / 1000.0,
                    Math.round(lapDuration / 10.0f),
                )
                .toFloat()
      }
    }
  }
}
