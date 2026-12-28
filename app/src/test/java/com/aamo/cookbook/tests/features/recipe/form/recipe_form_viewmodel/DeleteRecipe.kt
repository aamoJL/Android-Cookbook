package com.aamo.cookbook.tests.features.recipe.form.recipe_form_viewmodel

import com.aamo.cookbook.database.entities.Recipe
import com.aamo.cookbook.features.recipe.form.RecipeFormViewModel
import com.aamo.cookbook.test_utility.RecipeMocker
import com.aamo.cookbook.test_utility.ui.rules.UnconfinedTest
import com.aamo.cookbook.utility.extensions.general.EMPTY
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test

class DeleteRecipe : UnconfinedTest() {
  @OptIn(ExperimentalCoroutinesApi::class)
  @Test
  fun `deleteData called`() = runTest(UnconfinedTestDispatcher()) {
    var called = false
    val viewmodel = RecipeFormViewModel(
      fetchData = { RecipeMocker.getFullMocker().modify { it.copy(id = 1L) }.mock() },
      saveData = { _ -> fail() },
      deleteData = { called = true; true },
      fetchCategorySuggestions = { emptyMap() },
      deleteThumbnail = { fail() },
      saveThumbnail = { fail(); null },
    )

    backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
      viewmodel.form.collect()
    }

    viewmodel.deleteRecipe()

    assertTrue(called)
  }

  @OptIn(ExperimentalCoroutinesApi::class)
  @Test
  fun `returns correct value from deleteData`() = runTest(UnconfinedTestDispatcher()) {
    val recipe = RecipeMocker.getFullMocker().modify { it.copy(id = 1L) }.mock()
    var value: Recipe? = null
    val viewmodel = RecipeFormViewModel(
      fetchData = { recipe },
      saveData = { _ -> fail() },
      deleteData = { value = it; true },
      fetchCategorySuggestions = { emptyMap() },
      deleteThumbnail = { fail() },
      saveThumbnail = { fail(); null },
    )

    backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
      viewmodel.form.collect()
    }

    viewmodel.deleteRecipe()

    assertEquals(recipe.recipe, value)
  }

  @Test
  fun `does not crash when error`() = runTest {
    val viewmodel = RecipeFormViewModel(
      fetchData = { RecipeMocker.getFullMocker().modify { it.copy(id = 1L) }.mock() },
      saveData = { _ -> fail() },
      deleteData = { error(String.EMPTY) },
      fetchCategorySuggestions = { emptyMap() },
      deleteThumbnail = { fail() },
      saveThumbnail = { fail(); null },
    )

    viewmodel.deleteRecipe()
  }
}