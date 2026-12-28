package com.aamo.cookbook.features.recipe.form.models.states

import com.aamo.cookbook.database.entities.Recipe
import com.aamo.utility.components.inputs.form.Field
import com.aamo.utility.components.inputs.form.Form
import com.aamo.utility.components.inputs.form.states.NumberFormFieldState
import com.aamo.utility.components.inputs.form.states.TextFormFieldState
import com.aamo.utility.components.inputs.form.transforms.hideZero
import com.aamo.utility.components.inputs.form.validators.IntValidator
import com.aamo.utility.components.inputs.form.validators.TextValidator

class InfoState(private val recipe: Recipe) : Form() {
  @Field val name = TextFormFieldState(
    initValue = recipe.name,
    valueValidators = arrayOf(TextValidator.required()),
  )
  @Field val category = TextFormFieldState(
    initValue = recipe.category,
    valueValidators = arrayOf(TextValidator.required()),
  )
  @Field val subCategory = TextFormFieldState(
    initValue = recipe.subCategory,
  )
  @Field val servings = NumberFormFieldState(
    initValue = recipe.servings,
    valueValidators = arrayOf(IntValidator.required()),
    outputTransformation = hideZero,
  )
  @Field val note = TextFormFieldState(
    initEnabled = recipe.note.isNotBlank(),
    initValue = recipe.note,
  )

  fun getRecipe(thumbnailUri: String): Recipe {
    return recipe.copy(
      name = name.value,
      category = category.value,
      subCategory = subCategory.value,
      servings = servings.value,
      note = note.value,
      thumbnailUri = thumbnailUri,
    )
  }
}