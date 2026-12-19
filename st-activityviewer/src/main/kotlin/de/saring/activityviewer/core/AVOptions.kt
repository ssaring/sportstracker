package de.saring.activityviewer.core

import de.saring.util.unitcalc.UnitSystem

/**
 * This interface defines all required options by the ActivityViewer application. The implementation must be done by the
 * application which uses ActivityViewer.
 *
 * @author Stefan Saring
 */
interface AVOptions {

  /** The unit system to be used in the GUI. */
  val unitSystem: UnitSystem

  /**
   * This flag is true, when the second chart should always be displayed in the diagram panel (data must be available).
   */
  val isDisplaySecondChart: Boolean

  /**
   * The flag for display smoothed charts for all value types (heartrate, speed, cadence) in the Activity Viewer diagram
   * panel. If set to true then a average filter will be used to smooth the charts and make the diagram more readable.
   */
  val isDisplaySmoothedCharts: Boolean
}
