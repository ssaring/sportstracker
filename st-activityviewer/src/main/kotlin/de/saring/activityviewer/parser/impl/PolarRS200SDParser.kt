package de.saring.activityviewer.parser.impl

import de.saring.activityviewer.core.AVException
import de.saring.activityviewer.data.AVActivity
import de.saring.activityviewer.data.ActivitySpeed
import de.saring.activityviewer.data.HeartRateLimit
import de.saring.activityviewer.data.Lap
import de.saring.activityviewer.data.LapSpeed
import de.saring.activityviewer.parser.AbstractActivityParser
import de.saring.activityviewer.parser.ActivityParserInfo
import java.time.LocalDateTime
import org.jdom2.Element
import org.jdom2.input.SAXBuilder

/**
 * This implementation of an ActivityParser is for reading the XML-based activity files of the Polar RS200SD devices.
 *
 * @author Stefan Saring (the C# version was done by Jacob Ilsoe Christensen)
 */
class PolarRS200SDParser : AbstractActivityParser() {

  override val info = ActivityParserInfo("Polar RS200", listOf("xml", "XML"))

  override fun parseActivity(filename: String): AVActivity {

    try {
      // create a File of the filename string to avoid URL problems when filename contains spaces or umlauts
      val document = SAXBuilder().build(java.io.File(filename))
      return parseActivityElement(document.rootElement)
    } catch (e: Exception) {
      throw AVException("Failed to read the RS200SD activity file '$filename'!", e)
    }
  }

  /** Parses the activity data from the specified rs200_session element. */
  private fun parseActivityElement(eSession: Element): AVActivity {

    // parse basic activity data
    val activity = AVActivity(AVActivity.ActivityFileType.RS200SDRAW)
    activity.deviceName = "Polar RS200"
    activity.recordingMode.isHeartRate = true

    val eSessionData = eSession.getChild("session_data")
    activity.dateTime =
        LocalDateTime.of(
            eSessionData.getChildText("year").toInt(),
            eSessionData.getChildText("month").toInt(),
            eSessionData.getChildText("day").toInt(),
            eSessionData.getChildText("start_hour").toInt(),
            eSessionData.getChildText("start_minute").toInt(),
            eSessionData.getChildText("start_second").toInt(),
        )

    val eSummary = eSessionData.getChild("summary")
    activity.duration = (eSummary.getChildText("length").toDouble() * 10.0).toInt()
    activity.heartRateAVG = eSummary.getChildText("avg_hr").toShort()
    activity.heartRateMax = eSummary.getChildText("max_hr").toShort()
    activity.energy = eSummary.getChildText("calories").toInt()
    val maxSetHr = eSummary.getChildText("max_set_hr").toInt()

    // parse heartrate limits
    val eSortzoneList = eSessionData.getChild("sportzones").getChildren("sportzone")

    for (eSortzone in eSortzoneList) {
      val lowerHeartRate = (eSortzone.getChildText("low_percent").toInt() * maxSetHr / 100).toShort()
      val upperHeartRate = (eSortzone.getChildText("high_percent").toInt() * maxSetHr / 100).toShort()
      val timeWithin = eSortzone.getChildText("time_on").toDouble().toInt()

      activity.heartRateLimits.add(HeartRateLimit(lowerHeartRate, upperHeartRate, null, timeWithin, null))
    }

    // parse speed data when available
    val hasSpeedData = eSessionData.getChildText("has_pace_data").toBoolean()
    val distance = eSummary.getChildText("total_distance").toInt()

    // "has_pace_data" can also be true, when no speed data was recorded and "total_distance" is 0
    // => then the speed needs to be disabled in activity, ActivityViewer will have problems to display
    //    the inconsistent data (see SourceForge bug #1524834)
    if (hasSpeedData && distance > 0) {
      activity.speed =
          ActivitySpeed(
              speedAvg = convertSpeed(eSummary.getChildText("avg_pace").toFloat()),
              speedMax = convertSpeed(eSummary.getChildText("max_pace").toFloat()),
              distance = distance,
          )
      activity.recordingMode.isSpeed = true
    } else {
      activity.recordingMode.isSpeed = false
    }

    // parse laps (they are in reverse order in XML)
    val eLapList = eSessionData.getChild("laps").getChildren("lap")

    for (eLap in eLapList) {
      val lap = Lap()
      activity.lapList.add(lap)

      lap.timeSplit = (eLap.getChildText("lap_end_time").toDouble() * 10.0).toInt()
      lap.heartRateSplit = eLap.getChildText("end_hr").toShort()
      lap.heartRateAVG = eLap.getChildText("avg_hr").toShort()
      lap.heartRateMax = eLap.getChildText("max_hr").toShort()

      if (hasSpeedData) {
        val lapSpeedDistance = eLap.getChildText("lap_length").toInt()
        val lapSpeedEnd = convertSpeed(eLap.getChildText("end_pace").toFloat())
        val lapSpeedAVG = convertSpeed(eLap.getChildText("avg_pace").toFloat())
        lap.speed = LapSpeed(lapSpeedEnd, lapSpeedAVG, lapSpeedDistance)
      }
    }

    activity.lapList.reverse()

    // calculate distance for all laps
    if (hasSpeedData) {
      var accumulatedSpeed = 0

      for (lap in activity.lapList) {
        lap.speed!!.distance += accumulatedSpeed
        accumulatedSpeed = lap.speed!!.distance
      }
    }

    return activity
  }

  /** Helper method for converting parsed speed to km/h. */
  private fun convertSpeed(speed: Float): Float {
    return if (speed > 0) 3600 / speed else 0f
  }
}
