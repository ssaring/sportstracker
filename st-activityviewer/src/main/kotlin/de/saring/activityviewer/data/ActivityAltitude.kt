package de.saring.activityviewer.data

/**
 * This class stores the altitude summary of a recorded activity.
 *
 * @property altitudeMin Minimum altitude of activity.
 * @property altitudeAvg Average altitude of activity.
 * @property altitudeMax Maximum altitude of activity.
 * @property ascent Ascent of activity (climbed height meters).
 * @property descent Descent data of activity (height meters).
 * @author Stefan Saring
 */
data class ActivityAltitude(
    var altitudeMin: Short,
    var altitudeAvg: Short,
    var altitudeMax: Short,
    var ascent: Int,
    var descent: Int,
)
