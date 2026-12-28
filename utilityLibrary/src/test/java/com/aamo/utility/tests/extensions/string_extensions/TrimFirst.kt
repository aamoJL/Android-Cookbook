package com.aamo.utility.tests.extensions.string_extensions

import com.aamo.utility.extensions.trimFirst
import org.junit.Test

class TrimFirst {
  @Test
  fun trimFirst() {
    val string = "abc"

    assert(string.trimFirst('a') == "bc")
    assert(string.trimFirst('c') == "abc")
    assert(string.trimFirst('a', 'b') == "bc")
  }
}