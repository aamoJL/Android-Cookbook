package com.aamo.utility.components.inputs.form.states

import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import com.aamo.utility.components.inputs.form.FormState

class FormStateList<T : FormState>(
  initStates: List<T>,
  validators: List<() -> Boolean> = emptyList(),
) : FormState {
  val states = mutableStateListOf<T>().apply { addAll(initStates) }

  override var enabled: Boolean = true
  override val isChanged: Boolean by derivedStateOf {
    states.size != initStates.size //
            || states.any { it.isChanged } //
            || !states.withIndex().all { it.value == initStates[it.index] }
  }
  override val isValid: Boolean by derivedStateOf {
    states.all { it.isValid } && validators.all { it.invoke() }
  }
  override val errors: List<@Composable (() -> String)> = emptyList()
}