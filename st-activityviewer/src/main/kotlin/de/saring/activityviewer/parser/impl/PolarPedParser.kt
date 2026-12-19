package de.saring.activityviewer.parser.impl

import de.saring.activityviewer.core.AVException
import de.saring.activityviewer.data.AVActivity
import de.saring.activityviewer.data.ActivitySpeed
import de.saring.activityviewer.parser.AbstractActivityParser
import de.saring.activityviewer.parser.ActivityParserInfo
import de.saring.util.unitcalc.CalculationUtils
import de.saring.util.unitcalc.FormatUtils
import de.saring.util.unitcalc.TimeUtils
import de.saring.util.unitcalc.UnitSystem
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import org.jdom2.Element
import org.jdom2.Namespace
import org.jdom2.input.SAXBuilder

/**
 * This implementation of an ActivityParser is for reading XML files from polarpersonaltrainer.com. Currently only the
 * FT60 data was validated. The files are in XML format with an XSD available at:
 * http://www.polarpersonaltrainer.com/schemas/ped-1.0.xsd The extension of the files should be .ped.
 *
 * @author Stefan Saring (Kotlin port with some refactoring)
 * @author Philippe Marzouk
 */
class PolarPedParser : AbstractActivityParser() {

  private val formatUtils = FormatUtils(UnitSystem.METRIC)

  private val namespace = Namespace.getNamespace("http://www.polarpersonaltrainer.com")

  override val info = ActivityParserInfo("Polar Personal Trainer Export Data", listOf("ped", "PED"))

  override fun parseActivity(filename: String): AVActivity {

    val eRoot = readPedFile(filename)
    val eCalendarItems = eRoot.getChild("calendar-items", namespace)

    val activity = parseFirstActivitiesElement(eCalendarItems)
    return activity ?: throw AVException("No activity found in file '$filename'!")
  }

  private fun readPedFile(filename: String): Element {
    try {
      // create a File of the filename string to avoid URL problems when filename contains spaces or umlauts
      val document = SAXBuilder().build(java.io.File(filename))
      return document.rootElement
    } catch (e: Exception) {
      throw AVException("Failed to parse the Polar Personal Trainer activity file '$filename' ...", e)
    }
  }

  private fun parseFirstActivitiesElement(eCalendarItems: Element): AVActivity? {

    val eActivity = eCalendarItems.getChild("exercise", namespace)
    if (eActivity == null) {
      return null
    }

    // parse basic activity data
    val activity = AVActivity(AVActivity.ActivityFileType.PED)
    activity.deviceName = "Polar PED"

    // Activity Date
    val eResult = eActivity.getChild("result", namespace)
    val dateTime = eActivity.getChildText("time", namespace)
    activity.dateTime = LocalDateTime.parse(dateTime, DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.S"))

    activity.recordingMode.isHeartRate = true
    activity.recordingMode.isSpeed = true
    activity.recordingMode.isCadence = false
    activity.recordingMode.isAltitude = false
    activity.recordingMode.isPower = false

    // Activity Duration
    val duration = formatDuration(eResult.getChildText("duration", namespace))
    val activityDuration = TimeUtils.timeString2TotalSeconds(duration)
    activity.duration = activityDuration * 10

    // Distance
    val distance = eResult.getChildText("distance", namespace).toDouble().toInt()

    // calculate average speed
    val speedAvg =
        if (activityDuration > 0) {
          CalculationUtils.calculateAvgSpeed(distance / 1000.0, activityDuration).toFloat()
        } else 0f

    activity.speed = ActivitySpeed(speedAvg, 0f, distance)

    // Wasted Energy
    activity.energy = eResult.getChildText("calories", namespace)?.toInt() ?: 0

    // Heart rate average
    activity.heartRateAVG =
        eResult.getChild("heart-rate", namespace)?.getChildText("average", namespace)?.toShort() ?: 0

    // Heart rate maximum
    activity.heartRateMax =
        eResult.getChild("heart-rate", namespace)?.getChildText("maximum", namespace)?.toShort() ?: 0

    return activity
  }

  private fun formatDuration(duration: String): String {
    return if (duration.length <= 2) {
      duration + ":00:00"
    } else if (duration.length == 5) {
      duration + ":00"
    } else {
      duration
    }
  }
}
