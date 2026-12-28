package com.aamo.cookbook.tests.features.recipe.form.recipe_form_viewmodel.form_ingredient_state

import com.aamo.cookbook.database.entities.Ingredient
import com.aamo.cookbook.features.recipe.form.models.states.IngredientState
import com.aamo.cookbook.utility.extensions.general.EMPTY
import org.junit.Assert
import org.junit.Test

@Suppress("HardCodedStringLiteral")
class CanSave {
  val savableModel = {
    IngredientState(
      ingredient = Ingredient(name = "Name")
    )
  }

  @Test
  fun canSave() {
    Assert.assertTrue(savableModel().isValid)
    Assert.assertTrue(savableModel().apply { amount.update(3.3) }.isValid)
    Assert.assertTrue(savableModel().apply { unit.update("Unit") }.isValid)

    Assert.assertFalse(savableModel().apply { name.update(String.EMPTY) }.isValid)
  }
}