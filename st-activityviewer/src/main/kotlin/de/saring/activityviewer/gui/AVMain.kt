package de.saring.activityviewer.gui

import de.saring.activityviewer.core.AVOptions
import de.saring.util.gui.javafx.WindowBoundsPersistence
import de.saring.util.unitcalc.SpeedMode
import jakarta.inject.Inject
import java.util.logging.Level
import java.util.logging.Logger
import javafx.scene.control.Alert
import javafx.stage.Modality
import javafx.stage.Stage

/**
 * This is the main class of the ActivityViewer "sub-application" (is a child-dialog of the parent frame). It creates
 * all the components via Guice dependency injection and starts the ActivityViewer for the passed activity.
 *
 * @property context the ActivityViewer UI context
 * @param options the options to be used in ActivityViewer
 * @constructor constructor for dependency injection
 * @author Stefan Saring
 */
class AVMain
@Inject
constructor(
    private val context: AVContext,
    options: AVOptions,
) {

  private val logger = Logger.getLogger(AVMain::class.java.name)
  private val dialogName = "ActivityViewer"

  // create ActivityViewer components by using manual dependency injection
  // => Guice can't be used here, it does not provide a scope for dialogs
  // => Guice-Workaround would be the use of a new Injector per EV window,
  // but this costs performance and can cause memory leaks
  private val document = AVDocument(options)
  private val controller = AVController(context, document)

  /**
   * Displays the activity specified by the filename in the ActivityViewer dialog.
   *
   * @param activityFilename activity file to display
   * @param parent parent stage/window of this dialog
   * @param modal pass true when the dialog must be modal
   * @param speedMode the speed mode to be used for showing speed values
   */
  fun showActivity(activityFilename: String, parent: Stage, modal: Boolean, speedMode: SpeedMode) {

    // load activity file
    try {
      document.openActivityFile(activityFilename, speedMode)
    } catch (e: Exception) {
      logger.log(Level.SEVERE, "Failed to open activity file $activityFilename!", e)
      context.showMessageDialog(
          parent,
          Alert.AlertType.ERROR, //
          "common.error",
          "pv.error.read_activity_console",
          activityFilename,
      )
      return
    }

    // create stage
    val stage = Stage()
    stage.initOwner(parent)
    stage.initModality(if (modal) Modality.APPLICATION_MODAL else Modality.NONE)
    stage.title = "$dialogName - ${document.activityFilename}"
    stage.icons.setAll(parent.icons)
    WindowBoundsPersistence.addWindowBoundsPersistence(stage, dialogName)

    // init controller and show dialog
    controller.show(stage)
  }
}
