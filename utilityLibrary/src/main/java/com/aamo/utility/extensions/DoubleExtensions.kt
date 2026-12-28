package com.aamo.utility.extensions

import java.math.RoundingMode

val Double.Companion.Zero: Double get() = 0.0

fun Double.toStringTrimmed(
  decimalCount: Int = 2,
  roundingMode: RoundingMode = RoundingMode.HALF_UP,
): String {
  // Without converting to big decimal the string could be converted
  // to scientific notation (e.g. "1.2E8")
  return this.toBigDecimal().setScale(decimalCount, roundingMode).toPlainString().trimEnd('0')
    .trimEnd('.').trimEnd(',')
}