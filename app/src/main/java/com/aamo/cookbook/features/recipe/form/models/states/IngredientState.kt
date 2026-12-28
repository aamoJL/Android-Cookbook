package com.aamo.cookbook.features.recipe.form.models.states

import com.aamo.cookbook.database.entities.Ingredient
import com.aamo.utility.components.inputs.form.Field
import com.aamo.utility.components.inputs.form.Form
import com.aamo.utility.components.inputs.form.states.DecimalFormFieldState
import com.aamo.utility.components.inputs.form.states.TextFormFieldState
import com.aamo.utility.components.inputs.form.transforms.hideZero
import com.aamo.utility.components.inputs.form.transforms.min
import com.aamo.utility.components.inputs.form.validators.TextValidator

class IngredientState(private val ingredient: Ingredient) : Form() {
  @Field val name = TextFormFieldState(
    initValue = ingredient.name,
    valueValidators = arrayOf(TextValidator.required()),
  )
  @Field val amount = DecimalFormFieldState(
    initValue = ingredient.amount,
    inputTransformation = min(0),
    outputTransformation = hideZero,
  )
  @Field val unit = TextFormFieldState(
    initValue = ingredient.unit,
  )

  fun getIngredient(): Ingredient {
    return ingredient.copy(
      name = name.value,
      amount = amount.value,
      unit = unit.value,
    )
  }
}