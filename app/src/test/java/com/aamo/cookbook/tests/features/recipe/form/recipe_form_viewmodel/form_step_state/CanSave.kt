package com.aamo.cookbook.tests.features.recipe.form.recipe_form_viewmodel.form_step_state

import com.aamo.cookbook.database.entities.Ingredient
import com.aamo.cookbook.database.entities.Step
import com.aamo.cookbook.database.entities.StepWithIngredients
import com.aamo.cookbook.features.recipe.form.models.states.StepState
import com.aamo.cookbook.utility.extensions.general.EMPTY
import org.junit.Assert
import org.junit.Test

@Suppress("HardCodedStringLiteral")
class CanSave {
  val savableModel = {
    StepState(
      step = StepWithIngredients(
        step = Step(
          description = "Desc",
        ),
        ingredients = listOf(
          Ingredient(name = "Name"),
        ),
      )
    )
  }

  @Test
  fun canSave() {
    Assert.assertTrue(savableModel().isValid)
    Assert.assertTrue(savableModel().apply { fields.timer.update(3) }.isValid)
    Assert.assertTrue(savableModel().apply { fields.note.update("Note") }.isValid)
    Assert.assertTrue(savableModel().apply { ingredients.states.removeAt(0) }.isValid)

    Assert.assertFalse(savableModel().apply { fields.description.update(String.EMPTY) }.isValid)
  }
}