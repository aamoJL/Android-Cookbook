package com.aamo.cookbook.tests.features.recipe.form.recipe_form_viewmodel

import com.aamo.cookbook.features.recipe.form.RecipeFormViewModel
import com.aamo.cookbook.test_utility.ChapterMocker
import com.aamo.cookbook.test_utility.IngredientMocker
import com.aamo.cookbook.test_utility.RecipeMocker
import com.aamo.cookbook.test_utility.StepMocker
import com.aamo.cookbook.test_utility.extensions.load
import com.aamo.cookbook.utility.extensions.general.EMPTY
import kotlinx.coroutines.test.runTest
import org.junit.Assert
import org.junit.Assert.fail
import org.junit.Test

@Suppress("HardCodedStringLiteral")
class CanSave {
  @Test
  fun `form info state`() = runTest {
    val recipe = RecipeMocker.getFullMocker().mock()
    val viewmodel = RecipeFormViewModel(
      fetchData = { recipe },
      saveData = { _ -> fail() },
      deleteData = { fail(); false },
      fetchCategorySuggestions = { emptyMap() },
      deleteThumbnail = { fail() },
      saveThumbnail = { fail(); null },
    )

    viewmodel.form.load()

    val form = viewmodel.form.value
    checkNotNull(form)

    Assert.assertTrue(form.isValid)

    form.info.name.update(String.EMPTY)
    Assert.assertFalse(form.isValid)

    form.info.name.update("Name")
    Assert.assertTrue(form.isValid)
  }

  @Test
  fun `chapters size`() = runTest {
    val recipe = RecipeMocker.getFullMocker().mock()
    val viewmodel = RecipeFormViewModel(
      fetchData = { recipe },
      saveData = { _ -> fail() },
      deleteData = { fail(); false },
      fetchCategorySuggestions = { emptyMap() },
      deleteThumbnail = { fail() },
      saveThumbnail = { fail(); null },
    )

    viewmodel.form.load()

    val form = viewmodel.form.value
    checkNotNull(form)

    Assert.assertTrue(form.isValid)

    form.chapters.states.clear()
    Assert.assertFalse(form.isValid)
  }

  @Test
  fun `form chapter states`() = runTest {
    val recipe = RecipeMocker().add(ChapterMocker().add(StepMocker())).mock()
    val viewmodel = RecipeFormViewModel(
      fetchData = { recipe },
      saveData = { _ -> fail() },
      deleteData = { fail(); false },
      fetchCategorySuggestions = { emptyMap() },
      deleteThumbnail = { fail() },
      saveThumbnail = { fail(); null },
    )

    viewmodel.form.load()

    val form = viewmodel.form.value
    checkNotNull(form)

    Assert.assertTrue(form.isValid)

    form.chapters.states.first().fields.name.update(String.EMPTY)
    Assert.assertFalse(form.isValid)
  }

  @Test
  fun `form step states`() = runTest {
    val recipe = RecipeMocker().add(ChapterMocker().add(StepMocker())).mock()
    val viewmodel = RecipeFormViewModel(
      fetchData = { recipe },
      saveData = { _ -> fail() },
      deleteData = { fail(); false },
      fetchCategorySuggestions = { emptyMap() },
      deleteThumbnail = { fail() },
      saveThumbnail = { fail(); null },
    )

    viewmodel.form.load()

    val form = viewmodel.form.value
    checkNotNull(form)

    Assert.assertTrue(form.isValid)

    form.chapters.states.first().steps.states.first().fields.description.update(String.EMPTY)
    Assert.assertFalse(form.isValid)
  }

  @Test
  fun `form ingredient states`() = runTest {
    val recipe =
      RecipeMocker().add(ChapterMocker().add(StepMocker().add(IngredientMocker()))).mock()
    val viewmodel = RecipeFormViewModel(
      fetchData = { recipe },
      saveData = { _ -> fail() },
      deleteData = { fail(); false },
      fetchCategorySuggestions = { emptyMap() },
      deleteThumbnail = { fail() },
      saveThumbnail = { fail(); null },
    )

    viewmodel.form.load()

    val form = viewmodel.form.value
    checkNotNull(form)

    Assert.assertTrue(form.isValid)

    form.chapters.states.first().steps.states.first().ingredients.states.first().name.update(
      String.EMPTY
    )
    Assert.assertFalse(form.isValid)
  }
}