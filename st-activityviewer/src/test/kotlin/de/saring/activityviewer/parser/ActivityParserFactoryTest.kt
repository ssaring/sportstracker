package de.saring.activityviewer.parser

import de.saring.activityviewer.core.AVException
import de.saring.activityviewer.parser.impl.PolarSRawParser
import de.saring.activityviewer.parser.impl.TimexPwxParser
import de.saring.activityviewer.parser.impl.garminfit.GarminFitParser
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

/**
 * This class contains all unit tests for the ActivityParserFactory class.
 *
 * @author Stefan Saring
 */
class ActivityParserFactoryTest {

  /** Tests of getParser() method. */
  @Test
  fun testGetParser() {

    // tests for SRD parser
    var parser = ActivityParserFactory.getParser("activities/activity1.srd")
    assertTrue(parser is PolarSRawParser)

    parser = ActivityParserFactory.getParser("C:\\Test 123\\Activity2.SRD")
    assertTrue(parser is PolarSRawParser)

    parser = ActivityParserFactory.getParser("activities/shouldtherebeafile.pwx")
    assertTrue(parser is TimexPwxParser)

    parser = ActivityParserFactory.getParser("C:\\Test 123\\Activity3.fit")
    assertTrue(parser is GarminFitParser)

    // tests for RS200SD parser (implemented in Kotlin)
    parser = ActivityParserFactory.getParser("activities/activity1.xml")
    assertEquals("de.saring.activityviewer.parser.impl.PolarRS200SDParser", parser.javaClass.name)

    parser = ActivityParserFactory.getParser("C:\\Test 123\\Activity2.XML")
    assertEquals("de.saring.activityviewer.parser.impl.PolarRS200SDParser", parser.javaClass.name)

    parser = ActivityParserFactory.getParser("activity1.ped")
    assertEquals("de.saring.activityviewer.parser.impl.PolarPedParser", parser.javaClass.name)

    assertThrows(AVException::class.java) {
      ActivityParserFactory.getParser("activities/activity1.xyz")
    }
  }
}
