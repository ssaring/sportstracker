package de.saring.activityviewer.gui

import de.saring.activityviewer.core.AVException
import de.saring.activityviewer.core.AVOptions
import de.saring.activityviewer.data.AVActivity
import de.saring.activityviewer.parser.ActivityParserFactory
import de.saring.util.unitcalc.SpeedMode

/**
 * This class contains all model / document (MVC) related data and functionality of the ActivityViewer application.
 *
 * @property options The ActivityViewer options.
 * @author Stefan Saring
 */
class AVDocument(val options: AVOptions) {

  /** The current activity to be displayed. */
  lateinit var activity: AVActivity

  /** The filename of the current activity. */
  lateinit var activityFilename: String

  /** The speed mode to be used for showing the speed values of the current activity. */
  lateinit var speedMode: SpeedMode

  /**
   * Reads the specified activity file and stores it in the document.
   *
   * @param filename activity filename
   * @param speedMode the speed mode to be used for showing speed values
   * @throws AVException on parsing problems
   */
  fun openActivityFile(filename: String, speedMode: SpeedMode) {

    val parser = ActivityParserFactory.getParser(filename)
    activity = parser.parseActivity(filename)
    activityFilename = filename
    this.speedMode = speedMode
  }
}
