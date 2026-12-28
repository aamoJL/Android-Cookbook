package com.aamo.cookbook.tests.utility.extensions.general

import com.aamo.cookbook.utility.extensions.general.toFractionFormattedString
import junit.framework.TestCase.assertEquals
import org.junit.Test

class DoubleExtensions {
  @Test
  fun toFractionFormattedString_RoundToNearestFraction() {
    assertEquals("0", 0.0.toFractionFormattedString(roundToNearestFraction = true))
    assertEquals("¼", 0.1.toFractionFormattedString(roundToNearestFraction = true))
    assertEquals("1 ½", 1.5.toFractionFormattedString(roundToNearestFraction = true))
    assertEquals("3 ¼", 3.25.toFractionFormattedString(roundToNearestFraction = true))
    assertEquals("¾", 0.75.toFractionFormattedString(roundToNearestFraction = true))
    assertEquals("½", 0.4.toFractionFormattedString(roundToNearestFraction = true))
    assertEquals("6", 6.0.toFractionFormattedString(roundToNearestFraction = true))
    assertEquals("1", .99.toFractionFormattedString(roundToNearestFraction = true))
    assertEquals("1", 1.0.toFractionFormattedString(roundToNearestFraction = true))
  }

  @Test
  fun toFractionFormattedString() {
    assertEquals("1 ½", 1.5.toFractionFormattedString(roundToNearestFraction = false))
    assertEquals("3 ¼", 3.25.toFractionFormattedString(roundToNearestFraction = false))
    assertEquals("¾", 0.75.toFractionFormattedString(roundToNearestFraction = false))
    assertEquals("0.4", 0.4.toFractionFormattedString(roundToNearestFraction = false))
    assertEquals("6", 6.0.toFractionFormattedString(roundToNearestFraction = false))
    assertEquals("0.99", .99.toFractionFormattedString(roundToNearestFraction = false))
  }
}