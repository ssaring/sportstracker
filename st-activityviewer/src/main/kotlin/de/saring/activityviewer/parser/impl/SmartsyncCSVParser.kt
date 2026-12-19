package de.saring.activityviewer.parser.impl

import de.saring.activityviewer.core.AVException
import de.saring.activityviewer.data.AVActivity
import de.saring.activityviewer.data.ActivitySample
import de.saring.activityviewer.parser.AbstractActivityParser
import de.saring.activityviewer.parser.ActivityParserInfo
import java.io.File
import java.time.LocalDateTime

/**
 * This implementation of an ActivityParser is for reading the CSV files exported from Oregon Scientific's Smartsync
 * software, as supplied with the inexpensive WM-100 heartrate logger. These files have the extension ".csv".
 *
 * Some parts taken from Stefan Saring's PolarHRMParser.groovy (1.0).
 *
 * @author Stefan Saring (Kotlin port without refactoring)
 * @author Kai Pastor
 */
class SmartsyncCSVParser : AbstractActivityParser() {

  override val info = ActivityParserInfo("Smartsync CSV", listOf("csv", "CSV"))

  override fun parseActivity(filename: String): AVActivity {

    try {
      val fileContent = File(filename).readLines()
      return parseActivityFromContent(fileContent)
    } catch (e: Exception) {
      throw AVException("Failed to read the Smartsync CSV activity file '$filename'!", e)
    }
  }

  private fun parseActivityFromContent(fileContent: List<String>): AVActivity {

    // parse basic activity data
    val activity = AVActivity(AVActivity.ActivityFileType.SSCSV) // FIXME
    activity.deviceName = "Oregon Scientific Smartsync"
    activity.recordingMode.isHeartRate = true

    val now = LocalDateTime.now()
    var activityYear = now.year
    var activityMonth = now.monthValue
    var activityDay = now.dayOfMonth
    var activityHour = 12
    var activityMinute = 0
    var activitySecond = 0

    for (line in fileContent) {
      // most frequent element first
      if (line.startsWith(",")) {
        val activitySample = ActivitySample()
        activitySample.heartRate = line.substring(1).toShort()
        activity.sampleList.add(activitySample)
      } else if (line.startsWith("Name,")) {
        // not supported in AVActivity
      } else if (line.startsWith("Description,")) {
        // not supported in AVActivity
      } else if (line.startsWith("Date,")) {
        // parse activity dateTime (mm/dd/yyyy)
        activityMonth = line.substring(5, 7).toInt()
        activityDay = line.substring(8, 10).toInt()
        activityYear = line.substring(11, 15).toInt()
      } else if (line.startsWith("Time,")) {
        // parse activity start time (can be either h:mm:ss or hh:mm:ss !)
        val startTimeSplitted = line.substring(5).split(":")
        if (startTimeSplitted.size != 3) {
          throw AVException("Failed to read CSV file, can't parse activity start time (wrong format) ...")
        }

        // parse start time
        activityHour = startTimeSplitted[0].toInt()
        activityMinute = startTimeSplitted[1].toInt()
        activitySecond = startTimeSplitted[2].toInt()
      } else if (line.startsWith("SamplingRate,")) {
        activity.recordingInterval = line.substring(13).toShort()
      } else if (line == "HeartRate") {
        // no value
      }
    }

    activity.dateTime =
        LocalDateTime.of(activityYear, activityMonth, activityDay, activityHour, activityMinute, activitySecond)

    activity.duration = (activity.sampleList.size - 1) * activity.recordingInterval!! * 10

    // compute average/maximum heartrate of activity (not in HRM file)
    activity.heartRateAVG =
        Math.round(
                activity.sampleList.map { it.heartRate ?: 0 }.average(),
            )
            .toShort()

    activity.heartRateMax = activity.sampleList.map { it.heartRate ?: 0 }.maxOrNull() ?: 0

    // compute timestamps for all recorded activity samples
    for (i in 0..activity.sampleList.size - 1) {
      activity.sampleList[i].timestamp = i * activity.recordingInterval!! * 1000L
    }

    // done :-)
    return activity
  }
}
