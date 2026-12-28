package com.aamo.cookbook.tests.features.recipe.form.recipe_form_viewmodel.form_info_state

import com.aamo.cookbook.database.entities.Chapter
import com.aamo.cookbook.database.entities.ChapterWithStepsAndIngredients
import com.aamo.cookbook.database.entities.Recipe
import com.aamo.cookbook.database.entities.RecipeWithChaptersStepsAndIngredients
import com.aamo.cookbook.database.entities.Step
import com.aamo.cookbook.database.entities.StepWithIngredients
import com.aamo.cookbook.features.recipe.form.RecipeFormViewModel
import com.aamo.cookbook.utility.extensions.general.EMPTY
import org.junit.Assert
import org.junit.Test

@Suppress("HardCodedStringLiteral")
class CanSave {
  val savableModel = {
    RecipeFormViewModel.RecipeForm(
      recipe = RecipeWithChaptersStepsAndIngredients(
        recipe = Recipe(
          name = "Name",
          category = "Cat",
          servings = 3,
        ),
        chapters = listOf(
          ChapterWithStepsAndIngredients(
            chapter = Chapter(
              name = "Name"
            ),
            steps = listOf(
              StepWithIngredients(
                step = Step(description = "Desc")
              )
            ),
          )
        ),
      )
    )
  }

  @Test
  fun canSave() {
    Assert.assertTrue(savableModel().isValid)
    Assert.assertTrue(savableModel().apply { this.info.subCategory.update("Sub") }.isValid)
    Assert.assertTrue(savableModel().apply { this.info.note.update("Note") }.isValid)

    Assert.assertFalse(savableModel().apply { this.info.name.update(String.EMPTY) }.isValid)
    Assert.assertFalse(savableModel().apply { this.info.category.update(String.EMPTY) }.isValid)
    Assert.assertFalse(savableModel().apply { this.info.servings.update(0) }.isValid)
    Assert.assertFalse(savableModel().apply { this.info.servings.update(-1) }.isValid)
  }
}