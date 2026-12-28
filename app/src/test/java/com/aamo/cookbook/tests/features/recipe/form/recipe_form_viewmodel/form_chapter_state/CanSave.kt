package com.aamo.cookbook.tests.features.recipe.form.recipe_form_viewmodel.form_chapter_state

import com.aamo.cookbook.database.entities.Chapter
import com.aamo.cookbook.database.entities.ChapterWithStepsAndIngredients
import com.aamo.cookbook.database.entities.Step
import com.aamo.cookbook.database.entities.StepWithIngredients
import com.aamo.cookbook.features.recipe.form.models.states.ChapterState
import com.aamo.cookbook.utility.extensions.general.EMPTY
import org.junit.Assert
import org.junit.Test

@Suppress("HardCodedStringLiteral")
class CanSave {
  val savableModel = {
    ChapterState(
      ChapterWithStepsAndIngredients(
        chapter = Chapter(
          name = "Name",
        ),
        steps = listOf(
          StepWithIngredients(
            step = Step(
              description = "Desc",
            ),
          )
        ),
      )
    )
  }

  @Test
  fun canSave() {
    Assert.assertTrue(savableModel().isValid)
    Assert.assertTrue(savableModel().apply { fields.note.update("Note") }.isValid)

    Assert.assertFalse(savableModel().apply { fields.name.update(String.EMPTY) }.isValid)
    Assert.assertFalse(savableModel().apply { steps.states.removeAt(0) }.isValid)
  }
}