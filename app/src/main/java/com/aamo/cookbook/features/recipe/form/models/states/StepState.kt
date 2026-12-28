package com.aamo.cookbook.features.recipe.form.models.states

import com.aamo.cookbook.database.entities.Ingredient
import com.aamo.cookbook.database.entities.StepWithIngredients
import com.aamo.utility.components.inputs.form.Field
import com.aamo.utility.components.inputs.form.Form
import com.aamo.utility.components.inputs.form.states.FormStateList
import com.aamo.utility.components.inputs.form.states.NullableNumberFormFieldState
import com.aamo.utility.components.inputs.form.states.TextFormFieldState
import com.aamo.utility.components.inputs.form.transforms.zeroAsNull
import com.aamo.utility.components.inputs.form.validators.TextValidator

class StepState(private val step: StepWithIngredients) : Form() {
  inner class Fields : Form() {
    @Field val description = TextFormFieldState(
      initValue = step.step.description,
      valueValidators = arrayOf(TextValidator.required()),
    )
    @Field val note = TextFormFieldState(
      initEnabled = step.step.note.isNotBlank(),
      initValue = step.step.note,
    )
    @Field val timer = NullableNumberFormFieldState(
      initEnabled = step.step.timerMinutes != null,
      initValue = step.step.timerMinutes,
      inputTransformation = zeroAsNull,
    )
  }

  @Field val fields = Fields()
  @Field val ingredients = FormStateList(step.ingredients.map { IngredientState(it) })

  fun addIngredient() {
    ingredients.states.add(IngredientState(Ingredient(stepId = step.step.id)))
  }

  fun getStep(orderNumber: Int): StepWithIngredients {
    return step.copy(
      step = step.step.copy(
        orderNumber = orderNumber,
        description = fields.description.value,
        timerMinutes = if (!fields.timer.enabled || (fields.timer.value ?: 0) <= 0) {
          null
        }
        else {
          fields.timer.value
        },
        note = fields.note.value,
      ),
      ingredients = ingredients.states.map { it.getIngredient() },
    )
  }
}