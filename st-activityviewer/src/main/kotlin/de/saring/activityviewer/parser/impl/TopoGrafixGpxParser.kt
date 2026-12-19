package de.saring.activityviewer.parser.impl

import de.saring.activityviewer.core.AVException
import de.saring.activityviewer.data.AVActivity
import de.saring.activityviewer.data.ActivityAltitude
import de.saring.activityviewer.data.ActivitySample
import de.saring.activityviewer.data.ActivitySpeed
import de.saring.activityviewer.data.Position
import de.saring.activityviewer.data.RecordingMode
import de.saring.activityviewer.parser.AbstractActivityParser
import de.saring.activityviewer.parser.ActivityParserInfo
import de.saring.util.Date310Utils
import de.saring.util.unitcalc.CalculationUtils
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import kotlin.math.roundToInt
import org.jdom2.Element
import org.jdom2.Namespace
import org.jdom2.input.SAXBuilder

/**
 * ActivityParser implementation for reading TopoGrafix GPX v1.1 activity files (XML-based). Documentation about the
 * format can be found at the TopoGrafix website ( http://www.topografix.com/gpx.asp ).
 *
 * @author Stefan Saring
 * @author Alex Wulms
 */
class TopoGrafixGpxParser : AbstractActivityParser() {

  private val degreeToRadianDivider: Double = 57.29577951
  private val earthRadiosInMeter: Double = 6371000.0

  private val namespace = Namespace.getNamespace("http://www.topografix.com/GPX/1/1")
  private val namespaceExtV1 = Namespace.getNamespace("http://www.garmin.com/xmlschemas/TrackPointExtension/v1")
  private val namespaceExtV2 = Namespace.getNamespace("http://www.garmin.com/xmlschemas/TrackPointExtension/v2")

  override val info = ActivityParserInfo("TopoGrafix GPX", listOf("gpx", "GPX"))

  override fun parseActivity(filename: String): AVActivity {

    try {
      // create a File of the filename string to avoid URL problems when filename contains spaces or umlauts
      val document = SAXBuilder().build(java.io.File(filename))
      return parseActivityElement(document.rootElement)
    } catch (e: Exception) {
      throw AVException("Failed to read the TopoGrafix GPX activity file '$filename'!", e)
    }
  }

  /** Parses the activity data from the specified gpx (root) element. */
  private fun parseActivityElement(eGpx: Element): AVActivity {

    val activity = createActivity(eGpx)
    activity.sampleList = parseSampleTrackpoints(eGpx, activity)
    calculateDistanceAndSpeedPerPoint(activity)
    activity.speed = null
    if (activity.recordingMode.isAltitude) {
      calculateAltitudeSummary(activity)
    }
    if (activity.dateTime != null) {
      calculateDuration(activity)
    }
    if (activity.recordingMode.isSpeed) {
      calculateSpeedSummary(activity)
    }
    if (activity.recordingMode.isHeartRate) {
      calculateHeartRateSummary(activity)
    }

    return activity
  }

  /** Creates the AVActivity with basic activity data. */
  private fun createActivity(eGpx: Element): AVActivity {

    val activity = AVActivity(AVActivity.ActivityFileType.GPX)
    activity.deviceName = "Garmin GPX"
    activity.recordingInterval = AVActivity.DYNAMIC_RECORDING_INTERVAL
    activity.recordingMode = RecordingMode()
    activity.recordingMode.isLocation = true

    // get dateTime and time (optional)
    val strTime = eGpx.getChild("metadata")?.getChildText("time")
    if (strTime != null) {
      activity.dateTime = parseDateTime(strTime)
    }

    return activity
  }

  /**
   * Parses all trackpoints in all tracks and track segments under the "gpx" element and returns the activity samples.
   */
  private fun parseSampleTrackpoints(eGpx: Element, activity: AVActivity): MutableList<ActivitySample> {
    val samples = mutableListOf<ActivitySample>()

    for (eTrk in eGpx.getChildren("trk", namespace)) {
      for (eTrkSeg in eTrk.getChildren("trkseg", namespace)) {
        for (eTrkPt in eTrkSeg.getChildren("trkpt", namespace)) {

          val sample = ActivitySample()
          samples.add(sample)

          // get position
          sample.position =
              Position(eTrkPt.getAttributeValue("lat").toDouble(), eTrkPt.getAttributeValue("lon").toDouble())

          // get altitude (optional)
          val strElevation = eTrkPt.getChildText("ele", namespace)
          if (strElevation != null) {
            activity.recordingMode.isAltitude = true
            sample.altitude = Math.round(strElevation.toDouble()).toShort()
          }

          // get timestamp and calculate sample time offset (optional)
          val strTime = eTrkPt.getChildText("time", namespace)
          if (strTime != null) {
            val timestampSample = parseDateTime(strTime)

            // store first timestamp as activity start time when missing
            // or when activity timestamp larger then (first) track time stamp
            // (In some GPX files track metadata is missing, while in some other
            //  GPX file, the time stamp in the meta data is the time the track
            //  was saved -thus after the activity- and not the time the track
            //  was started)
            if (activity.dateTime == null || activity.dateTime!!.isAfter(timestampSample)) {
              activity.dateTime = timestampSample
            }
            sample.timestamp =
                Date310Utils.getMilliseconds(timestampSample) - Date310Utils.getMilliseconds(activity.dateTime!!)
          }

          // try to get heartrate in Garmin Oregon format if present
          var strHeartrate =
              eTrkPt
                  .getChild("extensions", namespace)
                  ?.getChild("TrackPointExtension", namespaceExtV1)
                  ?.getChildText("hr", namespaceExtV1)
          // if not present, try to get heartrate by using the TrackPointExtension/v2 schema namespace
          if (strHeartrate == null) {
            strHeartrate =
                eTrkPt
                    .getChild("extensions", namespace)
                    ?.getChild("TrackPointExtension", namespaceExtV2)
                    ?.getChildText("hr", namespaceExtV2)
          }
          // if not present, try to get heartrate in Holux FunTrek 130 pro format if present
          if (strHeartrate == null) {
            strHeartrate = eTrkPt.getChild("extensions", namespace)?.getChildText("bpm", namespace)
          }
          // if not present, try to get heartrate in GatdetBridge format if present (Android Bridge App)
          if (strHeartrate == null) {
            strHeartrate = eTrkPt.getChild("extensions", namespace)?.getChildText("hr", namespace)
          }

          if (strHeartrate != null) {
            activity.recordingMode.isHeartRate = true
            sample.heartRate = strHeartrate.toShort()
          }
        }
      }
    }

    return samples
  }

  /**
   * Calculates the distance and speed for each sample point, based on the GPS coordinates and timestamp. Speed and
   * distance tags do not seem to be part of GPX standard. Some GPS devices do log for example the speed but they don't
   * indicate the unit used, like km/h our mile/hour and as such, those speed data are useless anyway.
   */
  private fun calculateDistanceAndSpeedPerPoint(activity: AVActivity) {
    var totalDistanceInMeter = 0.0
    var prevPosition: Position? = null
    var prevTimestamp: Long? = null

    for (sample in activity.sampleList) {
      var distanceInMeter = 0.0
      if (prevPosition != null) {
        // Calculate distance based on GPS coordinates, using haversine formula
        val dLat = (sample.position!!.latitude - prevPosition.latitude) / degreeToRadianDivider
        val dLon = (sample.position!!.longitude - prevPosition.longitude) / degreeToRadianDivider
        val prevLat = prevPosition.latitude / degreeToRadianDivider
        val currLat = sample.position!!.latitude / degreeToRadianDivider
        val a =
            Math.sin(dLat / 2) * Math.sin(dLat / 2) +
                Math.sin(dLon / 2) * Math.sin(dLon / 2) * Math.cos(prevLat) * Math.cos(currLat)
        distanceInMeter = earthRadiosInMeter * 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a))
        totalDistanceInMeter += distanceInMeter
      }
      sample.distance = Math.round(totalDistanceInMeter).toInt()
      prevPosition = sample.position

      if (prevTimestamp != null) {
        // Calculate speed. Don't use CalculateUtils.calculateAvgSpeed, because
        // that one gives 'infinity' when rounded time-difference is 0
        // (e.g. when two timestamps are less then 500 milliseconds apart)
        // Note that timestamps are in milliseconds
        // Note that speed is in km/h
        val deltaTime = sample.timestamp!! - prevTimestamp
        // Note that deltaTime can be 0, either when GPX file contains two
        // consecutive points with same timestamp or when it does not contain
        // any timestamps at all. In both cases, speed will be set to 0 for
        // the sample
        if (deltaTime != 0L) {
          activity.recordingMode.isSpeed = true
          sample.speed = (3600 * distanceInMeter / deltaTime).toFloat()
        } else {
          sample.speed = 0f
        }
      } else {
        // First sample point; speed not known yet. Assume person did not start
        // the training yet and is standing still
        sample.speed = 0f
      }
      prevTimestamp = sample.timestamp
    }

    // speed and distance data in samples will be 0 if no timestamps were available => set them to null
    if (!activity.recordingMode.isSpeed) {
      activity.sampleList.forEach {
        it.speed = null
        it.distance = null
      }
    }
  }

  /** Calculates the min, avg and max altitude and the ascent of the activity. */
  private fun calculateAltitudeSummary(activity: AVActivity) {

    var altitudeMin = Int.MAX_VALUE
    var altitudeMax = Int.MIN_VALUE
    var ascent = 0
    var altitudeSum = 0L

    val samplesWithAltitude = activity.sampleList.filter { it.altitude != null }.toList()
    var previousAltitude: Short = samplesWithAltitude[0].altitude!!

    for (sample in samplesWithAltitude) {
      val sampleAltitude = sample.altitude!!

      altitudeMin = Math.min(sampleAltitude.toInt(), altitudeMin)
      altitudeMax = Math.max(sampleAltitude.toInt(), altitudeMax)
      altitudeSum += sample.altitude!!

      if (previousAltitude < sampleAltitude) {
        ascent += sampleAltitude - previousAltitude
      }
      previousAltitude = sampleAltitude
    }

    activity.altitude =
        ActivityAltitude(
            altitudeMin = altitudeMin.toShort(),
            altitudeAvg = Math.round(altitudeSum / samplesWithAltitude.size.toDouble()).toShort(),
            altitudeMax = altitudeMax.toShort(),
            ascent = ascent,
            descent = 0,
        )
  }

  /** Calculates the activity duration (only when samples contain timestamps). */
  private fun calculateDuration(activity: AVActivity) {
    val sampleCount = activity.sampleList.size

    if (sampleCount > 0) {
      val lastSampleTimestamp = activity.sampleList[sampleCount - 1].timestamp!!
      if (lastSampleTimestamp > 0) {
        activity.duration = (lastSampleTimestamp / 100).toInt()
      }
    }
  }

  /** Calculates the speed summary (only when samples contain timestamps, from which speed is derived). */
  private fun calculateSpeedSummary(activity: AVActivity) {
    if (activity.sampleList.isNotEmpty()) {

      val speedMax = activity.sampleList.map { it.speed!! }.maxOrNull()!!

      val lastSample = activity.sampleList[activity.sampleList.size - 1]
      val distance = lastSample.distance!!
      val speedAvg =
          CalculationUtils.calculateAvgSpeed(
                  distance / 1000.0,
                  Math.round(lastSample.timestamp!! / 1000f),
              )
              .toFloat()

      activity.speed = ActivitySpeed(speedAvg, speedMax, distance)
    }
  }

  /** Calculates heart rate summary data of the activity (only when samples contain heart rate data). */
  private fun calculateHeartRateSummary(activity: AVActivity) {

    val sampleHeartrates: List<Short> = activity.sampleList.mapNotNull { it.heartRate }

    if (sampleHeartrates.isNotEmpty()) {
      activity.heartRateAVG = sampleHeartrates.average().roundToInt().toShort()
      activity.heartRateMax = sampleHeartrates.maxOrNull()
    }
  }

  /** Parses the specified date time in ISO format and returns the appropriate LocalDateTime. */
  private fun parseDateTime(dateTimeText: String): LocalDateTime {
    return LocalDateTime.parse(dateTimeText, DateTimeFormatter.ISO_DATE_TIME)
  }
}
