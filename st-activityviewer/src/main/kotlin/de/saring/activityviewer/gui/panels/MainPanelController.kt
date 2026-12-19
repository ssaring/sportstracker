package de.saring.activityviewer.gui.panels

import de.saring.activityviewer.data.HeartRateLimit
import de.saring.activityviewer.gui.AVContext
import de.saring.activityviewer.gui.AVDocument
import de.saring.util.StringUtils
import de.saring.util.unitcalc.TimeUtils
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import javafx.event.ActionEvent
import javafx.fxml.FXML
import javafx.scene.control.ChoiceBox
import javafx.scene.control.Label
import javafx.util.StringConverter

/**
 * Controller (MVC) class of the "Main" panel, which displays all the main activity data.
 *
 * @param context the ActivityViewer UI context
 * @param document the ActivityViewer document / model
 * @constructor constructor for dependency injection
 * @author Stefan Saring
 */
class MainPanelController(
    context: AVContext,
    document: AVDocument,
) : AbstractPanelController(context, document) {

  lateinit var diagramPanelController: DiagramPanelController

  @FXML private lateinit var laDateTimeValue: Label
  @FXML private lateinit var laDurationValue: Label
  @FXML private lateinit var laTotalDurationValue: Label
  @FXML private lateinit var laEnergyValue: Label
  @FXML private lateinit var laDeviceValue: Label
  @FXML private lateinit var laSportTypeValue: Label

  @FXML private lateinit var laHeartrateAvgValue: Label
  @FXML private lateinit var laHeartrateMaxValue: Label

  @FXML private lateinit var cbHeartrateRanges: ChoiceBox<HeartRateZone>
  @FXML private lateinit var laTimeBelowValue: Label
  @FXML private lateinit var laTimeWithinValue: Label
  @FXML private lateinit var laTimeAboveValue: Label

  @FXML private lateinit var laModeHeartrateValue: Label
  @FXML private lateinit var laModeSpeedValue: Label
  @FXML private lateinit var laModeAltitudeValue: Label
  @FXML private lateinit var laModeCadendeValue: Label
  @FXML private lateinit var laModePowerValue: Label

  @FXML private lateinit var laTotalActivityTimeValue: Label
  @FXML private lateinit var laTotalRidingTimeValue: Label
  @FXML private lateinit var laTotalEnergyValue: Label
  @FXML private lateinit var laOdometerValue: Label

  override val fxmlFilename: String = "/fxml/panels/MainPanel.fxml"

  override fun setupPanel() {
    showActivityData()
    setupHeartrateRangeSelection()
  }

  private fun showActivityData() {
    val activity = document.activity
    val formatUtils = context.formatUtils

    // fill energy data
    activity.energy?.let {
      laEnergyValue.text = formatUtils.caloriesToString(it)
    }

    // fill statistics data
    activity.sumActivityTime?.let {
      laTotalActivityTimeValue.text = TimeUtils.minutes2TimeString(it)
    }
    // fill total riding time (available only in S710 activities)
    activity.sumRideTime?.let {
      laTotalRidingTimeValue.text = TimeUtils.minutes2TimeString(it)
    }
    activity.energyTotal?.let {
      laTotalEnergyValue.text = formatUtils.caloriesToString(it)
    }
    // fill odometer data (if available, e.g. not on Polar S410 or S610)
    activity.odometer?.let {
      laOdometerValue.text = formatUtils.distanceToString(it.toDouble(), 2)
    }

    // fill device and type data
    if (!StringUtils.isNullOrEmpty(activity.deviceName)) {
      laDeviceValue.text = activity.deviceName
    }
    activity.sportType?.let {
      laSportTypeValue.text = it
    }

    // fill time data
    activity.dateTime?.let {
      laDateTimeValue.text = it.format(DateTimeFormatter.ofLocalizedDateTime(FormatStyle.MEDIUM))
    }

    activity.duration?.let {
      laDurationValue.text = TimeUtils.tenthSeconds2TimeString(it)
    }

    activity.totalDuration?.let { totalDuration ->
      laTotalDurationValue.text = TimeUtils.tenthSeconds2TimeString(totalDuration)

      // display pause duration time if total and active duration are available
      activity.duration?.let { duration ->
        // for some activities (e.g. in Zwift) the total duration might be shorter => prevent a negative pause
        val pauses = Math.max(0, Math.round((totalDuration - duration) / 10.0))
        val pausesLabel = context.resources.getString("pv.main.pauses.text")
        val pausesTimeString = TimeUtils.seconds2TimeString(pauses.toInt())
        laTotalDurationValue.text += "   ($pausesLabel  $pausesTimeString)"
      }
    }

    // fill heartrate data
    activity.heartRateAVG?.let {
      laHeartrateAvgValue.text = formatUtils.heartRateToString(it.toInt())
    }
    activity.heartRateMax?.let {
      laHeartrateMaxValue.text = formatUtils.heartRateToString(it.toInt())
    }

    // fill recording mode data
    laModeHeartrateValue.text = boolean2EnabledString(activity.recordingMode.isHeartRate)
    laModeSpeedValue.text = boolean2EnabledString(activity.recordingMode.isSpeed)
    laModeAltitudeValue.text = boolean2EnabledString(activity.recordingMode.isAltitude)
    laModeCadendeValue.text = boolean2EnabledString(activity.recordingMode.isCadence)
    laModePowerValue.text = boolean2EnabledString(activity.recordingMode.isPower)
  }

  /**
   * Fills the heartrate range selection choicebox with the ranges stored in the activity and selects the first one.
   * When no ranges are available, the selection will be disabled.
   */
  private fun setupHeartrateRangeSelection() {

    cbHeartrateRanges.addEventHandler(ActionEvent.ACTION) { _ -> updateHeartRateRangeTimes() }

    val activity = document.activity
    if (activity.heartRateLimits.isNotEmpty()) {

      cbHeartrateRanges.converter =
          object : StringConverter<HeartRateZone>() {
            override fun toString(hrZone: HeartRateZone): String {
              val hrLimit = hrZone.heartRateLimit
              // display the zone name when the hr zone boundaries are not available
              if (
                  !hrLimit.isAbsoluteRange && hrLimit.lowerHeartRate.toInt() == 0 && hrLimit.upperHeartRate.toInt() == 0
              ) {
                return hrZone.name
              }
              val unitName = if (hrLimit.isAbsoluteRange) "bpm" else "%"
              return "${hrLimit.lowerHeartRate} - ${hrLimit.upperHeartRate} $unitName"
            }

            override fun fromString(string: String): HeartRateZone = throw UnsupportedOperationException()
          }

      val zonePrefix = context.resources.getString("pv.main.zone_prefix")
      activity.heartRateLimits.forEachIndexed { index, limit ->
        cbHeartrateRanges.items.add(HeartRateZone(limit, "$zonePrefix ${index + 1}"))
      }
      cbHeartrateRanges.selectionModel.select(0)
    } else {
      cbHeartrateRanges.setDisable(true)
    }
  }

  /** Updates the heartrate time value labels with the values of the current selected range. */
  private fun updateHeartRateRangeTimes() {

    val limit = cbHeartrateRanges.value.heartRateLimit

    // calculate percentages of times below, within and above
    document.activity.duration?.let { duration ->
      displayHeartRateRangeTime(limit.timeBelow, duration, laTimeBelowValue)
      displayHeartRateRangeTime(limit.timeWithin, duration, laTimeWithinValue)
      displayHeartRateRangeTime(limit.timeAbove, duration, laTimeAboveValue)
    }

    // update heartrate range in diagram
    diagramPanelController.displayDiagramForHeartrateRange(limit)
  }

  private fun displayHeartRateRangeTime(time: Int?, duration: Int, label: Label) {

    if (time != null) {
      val percents = Math.round(time / duration.toDouble() * 10.0 * 100.0).toInt()
      label.text = TimeUtils.seconds2TimeString(time) + "   ($percents %)"
    } else {
      label.text = context.resources.getString("common.n_a_")
    }
  }

  private fun boolean2EnabledString(enabled: Boolean) =
      context.resources.getString(if (enabled) "common.enabled" else "common.disabled")

  /** Container class for storing the heartrate zone intems in the choicebox. */
  private class HeartRateZone(
      val heartRateLimit: HeartRateLimit,
      val name: String,
  )
}
