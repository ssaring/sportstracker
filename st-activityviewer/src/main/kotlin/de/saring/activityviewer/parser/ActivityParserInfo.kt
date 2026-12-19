package de.saring.activityviewer.parser

/**
 * This class contains the name and the supported files of an ActivityParser.
 *
 * @property name The name of the parser.
 * @property suffixes List of activity file suffixes which can be read by this parser.
 * @author Stefan Saring
 */
class ActivityParserInfo(
    val name: String,
    val suffixes: List<String>,
)
