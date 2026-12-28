package com.aamo.utility.tests.extensions.double_extensions

import com.aamo.utility.extensions.toStringTrimmed
import org.junit.Test

class ToStringTrimmed {
  @Test
  fun toStringTrimmed() {
    val one = listOf(
      1.0, 01.0, 1.0, 1.00, 01.00
    )
    val zero = listOf(
      0.0, 00.0, 0.0, 0.00, 00.00
    )
    val ten = listOf(
      10.0, 010.0, 10.0
    )

    one.forEach { assert(it.toStringTrimmed() == "1") }
    zero.forEach { assert(it.toStringTrimmed() == "0") }
    ten.forEach { assert(it.toStringTrimmed() == "10") }
    assert(010.01.toStringTrimmed() == "10.01")
  }
}