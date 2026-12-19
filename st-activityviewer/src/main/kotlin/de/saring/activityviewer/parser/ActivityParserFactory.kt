package de.saring.activityviewer.parser

import de.saring.activityviewer.core.AVException
import java.util.ServiceLoader

/**
 * This factory will always returns the proper ActivityParser implementation for the specified filename.
 *
 * New parsers can be added just by implementing the ActivityParser interfaces and registering them in the
 * META-INF/service directory. New parsers must not be part of the SportsTracker Jar file(s),the parser Jar file just
 * needs to be added to the application classpath.
 *
 * @author Stefan Saring
 */
object ActivityParserFactory {

  /** The ServiceLoader instance for all ActivityParser implementations. */
  private val activityParserLoader: ServiceLoader<ActivityParser> = ServiceLoader.load(ActivityParser::class.java)

  /**
   * Returns the instance of the appropriate activity parser for the specified activity filename. The proper parser will
   * be assigned by using the filename suffix.
   *
   * @param filename name of the activity file to parse
   * @return instance of the appropriate activity parser
   * @throws AVException when no proper parser has been found
   */
  @Throws(AVException::class)
  fun getParser(filename: String): ActivityParser =
      activityParserLoader.find { isFileSupportedByParser(it, filename) }
          ?: throw AVException("No parser has been found for filename '$filename'!")

  /**
   * Returns the list of all ActivityParserInfo objects for all available parser implementations (useful e.g. for File
   * Open dialogs for list of suffixes).
   *
   * @return list of ActivityParserInfo objects for all parser implementations
   */
  val activityParserInfos: List<ActivityParserInfo> = activityParserLoader.map { parser -> parser.info }.toList()

  private fun isFileSupportedByParser(parser: ActivityParser, filename: String): Boolean =
      parser.info.suffixes.any { filename.endsWith(".$it") }
}
