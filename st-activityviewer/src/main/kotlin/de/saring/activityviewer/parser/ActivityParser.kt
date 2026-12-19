package de.saring.activityviewer.parser

import de.saring.activityviewer.core.AVException
import de.saring.activityviewer.data.AVActivity

/**
 * This interface defines the functionality of any parser implementation, which reads activity files of heart rate
 * monitor devices from a file.
 *
 * @author Stefan Saring
 */
interface ActivityParser {

  /**
   * Returns the activity parser information.
   *
   * @return the parser information
   */
  val info: ActivityParserInfo

  /**
   * This method parses the specified activity file and creates an AVActivity object from it.
   *
   * @param filename name of activity file to parse
   * @return the parsed PVActivity object
   * @throws AVException thrown on read/parse problems
   */
  @Throws(AVException::class) fun parseActivity(filename: String): AVActivity
}
