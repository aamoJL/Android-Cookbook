package com.aamo.utility.components.inputs.form

import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

@Retention(AnnotationRetention.RUNTIME)
@Target(AnnotationTarget.FIELD)
annotation class Field

interface FormState {
  var enabled: Boolean

  val isChanged: Boolean
  val isValid: Boolean
  val errors: List<@Composable () -> String>
}

open class FieldState<T>(
  val initValue: T,
  initEnabled: Boolean = true,
) : FormState {
  open var value: T by mutableStateOf(initValue)

  override var enabled by mutableStateOf(initEnabled)
  override val errors: List<@Composable (() -> String)> = emptyList()
  override val isValid: Boolean = true
  override val isChanged: Boolean by derivedStateOf { value != initValue || enabled != initEnabled }
}

abstract class DerivedFieldState<T>(
  val initValue: T,
  initEnabled: Boolean = true,
) : FormState {
  abstract val value: T

  override var enabled by mutableStateOf(initEnabled)
  override val errors: List<@Composable (() -> String)> = emptyList()
  override val isValid: Boolean = true
  override val isChanged: Boolean by derivedStateOf { value != initValue || enabled != initEnabled }
}

abstract class Form : FormState {
  override var enabled: Boolean = true
  override var errors by mutableStateOf<List<@Composable () -> String>>(emptyList())
  var isSubmitting by mutableStateOf(false)

  private val fields: List<FormState> by lazy {
    val form = this::class.java
    val states = mutableListOf<FormState>()

    try {
      form.declaredFields.forEach { field ->
        field.getAnnotation(Field::class.java)?.also {
          field.isAccessible = true
          field.get(this).also { state ->
            if (state is FormState) states.add(state)
            else throw Exception()
          }
        }
      }
    }
    catch (_: Exception) {
    }

    return@lazy states
  }

  override val isChanged by derivedStateOf {
    fields.any { it.isChanged }
  }

  override val isValid by derivedStateOf {
    !isSubmitting && fields.all { !it.enabled || it.isValid }
  }

  suspend fun submit(function: suspend () -> Unit) {
    isSubmitting = true
    errors = emptyList()

    runCatching { function() } //
      .onSuccess { isSubmitting = false } //
      .onFailure { error ->
        isSubmitting = false
        error.message?.also { errors = listOf({ it }) }
      }
  }
}