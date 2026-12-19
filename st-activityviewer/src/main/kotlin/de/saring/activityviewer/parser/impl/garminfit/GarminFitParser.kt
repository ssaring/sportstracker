package de.saring.activityviewer.parser.impl.garminfit

import com.garmin.fit.Decode
import com.garmin.fit.MesgListener
import de.saring.activityviewer.core.AVException
import de.saring.activityviewer.data.AVActivity
import de.saring.activityviewer.parser.AbstractActivityParser
import de.saring.activityviewer.parser.ActivityParserInfo
import java.io.File
import java.io.FileInputStream
import java.io.IOException

/**
 * This ActivityParser implementation is for reading Garmin FIT files (binary format) which contain activity (activity)
 * data. The parser should support all devices which store their data in FIT format, it's tested with a lot of different
 * models (see README.txt)<br/> The parser uses the Java library "fit.jar" from the official Garmin FIT SDK (open
 * source) for accessing the FIT file content.<br/> There's many more interesting data in FIT files (e.g. device
 * information, user information, heartrate zones, events), but it can't be stored in AVActivities (not yet).
 *
 * @author Stefan Saring
 * @version 1.0
 */
class GarminFitParser : AbstractActivityParser() {

  override val info = ActivityParserInfo("Garmin FIT", listOf("fit", "FIT"))

  override fun parseActivity(filename: String): AVActivity {
    val mesgListener = FitMessageListener()
    readFitFile(filename, mesgListener)
    return mesgListener.getActivity()
  }

  /**
   * Reads the specified FIT file and creates the appropriate AVActivity.
   *
   * @param filename name of ther FIT file
   * @param mesgListener listener for creating the activity from the messages
   */
  private fun readFitFile(filename: String, mesgListener: MesgListener) {

    try {
      FileInputStream(File(filename)).use { fis -> Decode().read(fis, mesgListener) }
    } catch (ioe: IOException) {
      throw AVException("Failed to read FIT file '$filename'...", ioe)
    }
  }
}
