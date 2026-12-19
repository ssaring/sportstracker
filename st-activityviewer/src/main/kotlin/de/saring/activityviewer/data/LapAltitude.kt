package de.saring.activityviewer.data

/**
 * This class contains all altitude data of a lap of an activity.
 *
 * @property altitude Altitude at lap end.
 * @property ascent Ascent (climbed height meters) of lap.
 * @property descent Descent (height meters) of lap.
 * @author Stefan Saring
 */
data class LapAltitude(
    var altitude: Short,
    var ascent: Int,
    var descent: Int,
)
