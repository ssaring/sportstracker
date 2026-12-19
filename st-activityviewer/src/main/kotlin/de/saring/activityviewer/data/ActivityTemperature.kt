package de.saring.activityviewer.data

/**
 * This class stores the temperature summary of a recorded activity.
 *
 * @property temperatureMin Minimum temperature of an activity (in celsius degrees).
 * @property temperatureAvg Average temperature of an activity (in celsius degrees).
 * @property temperatureMax Maximum temperature of an activity (in celsius degrees).
 * @author Stefan Saring
 */
data class ActivityTemperature(
    var temperatureMin: Short,
    var temperatureAvg: Short,
    var temperatureMax: Short,
)
