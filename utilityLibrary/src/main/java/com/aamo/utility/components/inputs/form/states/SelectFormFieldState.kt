package com.aamo.utility.components.inputs.form.states

import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.aamo.utility.components.inputs.form.DerivedFieldState
import com.aamo.utility.components.inputs.form.validators.Validator

open class SelectFormFieldState<T>(
  initValue: T,
  private val valueValidators: Array<Validator<T>> = emptyArray(),
) : DerivedFieldState<T>(initValue = initValue) {
  override var value by mutableStateOf(initValue)

  override val isValid by derivedStateOf { valueValidators.all { it.validate(value) } }
  override val errors: List<@Composable (() -> String)> by derivedStateOf {
    valueValidators.filter { it.validate(value) }.map { it.error }
  }
}