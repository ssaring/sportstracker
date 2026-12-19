package de.saring.activityviewer.data

/**
 * This class stores the power data summary of a recorded activity.
 *
 * @property powerAvg Average power of an activity (in watts).
 * @property powerMax Maximum power of an activity (in watts, optional).
 * @property powerNormalized Normalized power of an activity (in watts, optional). More info:
 *   https://help.trainingpeaks.com/hc/en-us/articles/204071804-Normalized-Power
 * @author Stefan Saring
 */
data class ActivityPower(
    var powerAvg: Short,
    var powerMax: Short? = null,
    var powerNormalized: Short? = null,
)
