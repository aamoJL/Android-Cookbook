package com.aamo.cookbook.tests.features.recipe.form.recipe_form_viewmodel

import com.aamo.cookbook.features.recipe.form.RecipeFormViewModel
import com.aamo.cookbook.test_utility.RecipeMocker
import com.aamo.cookbook.test_utility.extensions.load
import kotlinx.coroutines.test.runTest
import org.junit.Assert
import org.junit.Assert.assertEquals
import org.junit.Assert.fail
import org.junit.Test
import kotlin.time.Duration.Companion.seconds

class Init {
  @Test
  fun `is new`() = runTest {
    val model = RecipeMocker.getFullMocker().mock()
    val viewmodel = RecipeFormViewModel(
      fetchData = { model },
      saveData = { _ -> fail() },
      deleteData = { fail(); false },
      fetchCategorySuggestions = { emptyMap() },
      deleteThumbnail = { fail() },
      saveThumbnail = { fail(); null },
    )

    viewmodel.form.load()

    Assert.assertTrue(checkNotNull(viewmodel.form.value).isNew)
  }

  @Test
  fun `is not new`() = runTest {
    val model = RecipeMocker.getFullMocker().modify { it.copy(id = 1L) }.mock()
    val viewmodel = RecipeFormViewModel(
      fetchData = { model },
      saveData = { _ -> fail() },
      deleteData = { fail(); false },
      fetchCategorySuggestions = { emptyMap() },
      deleteThumbnail = { fail() },
      saveThumbnail = { fail(); null },
    )

    viewmodel.form.load()

    Assert.assertFalse(checkNotNull(viewmodel.form.value).isNew)
  }

  @Suppress("HardCodedStringLiteral")
  @Test
  fun `category suggestions`() = runTest(timeout = 10.seconds) {
    val expected = mapOf("Cat" to listOf("Sub 1", "Sub 2"))
    val viewmodel = RecipeFormViewModel(
      fetchData = { RecipeMocker.getFullMocker().mock() },
      saveData = { _ -> fail() },
      deleteData = { fail(); false },
      fetchCategorySuggestions = { expected },
      deleteThumbnail = { fail() },
      saveThumbnail = { fail(); null },
    )

    Assert.assertTrue(viewmodel.categorySuggestions.value.isEmpty())

    viewmodel.categorySuggestions.load()

    assertEquals(expected, viewmodel.categorySuggestions.value)
  }

  @Test
  fun `form recipe state`() = runTest {
    val model = RecipeMocker.getFullMocker().mock()
    val viewmodel = RecipeFormViewModel(
      fetchData = { model },
      saveData = { _ -> fail() },
      deleteData = { fail(); false },
      fetchCategorySuggestions = { emptyMap() },
      deleteThumbnail = { fail() },
      saveThumbnail = { fail(); null },
    )

    viewmodel.form.load()

    val form = checkNotNull(viewmodel.form.value)

    assertEquals(model.recipe.name, form.info.name.value)
    assertEquals(model.recipe.category, form.info.category.value)
    assertEquals(model.recipe.subCategory, form.info.subCategory.value)
    assertEquals(model.recipe.servings, form.info.servings.value)
    assertEquals(model.recipe.note, form.info.note.value)
  }

  @Test
  fun `form chapter state`() = runTest {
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

    val form = checkNotNull(viewmodel.form.value)

    assertEquals(3, form.chapters.states.size)

    form.chapters.states.forEachIndexed { i, chapter ->
      assertEquals(recipe.chapters[i].chapter.name, chapter.fields.name.value)
      assertEquals(recipe.chapters[i].chapter.note, chapter.fields.note.value)
    }
  }

  @Test
  fun `form step state`() = runTest {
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

    val form = checkNotNull(viewmodel.form.value)

    val steps = recipe.chapters.flatMap { it.steps }
    val stepStates = form.chapters.states.flatMap { it.steps.states }

    assertEquals(4, stepStates.size)

    stepStates.forEachIndexed { i, step ->
      assertEquals(steps[i].step.description, step.fields.description.value)
      assertEquals(steps[i].step.timerMinutes, step.fields.timer.value)
      assertEquals(steps[i].step.note, step.fields.note.value)
    }
  }

  @Test
  fun `form ingredient state`() = runTest {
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

    val form = checkNotNull(viewmodel.form.value)

    val ingredients = recipe.chapters.flatMap { it.steps }.flatMap { it.ingredients }
    val ingredientStates =
      form.chapters.states.flatMap { it.steps.states }.flatMap { it.ingredients.states }

    assertEquals(6, ingredientStates.size)

    ingredientStates.forEachIndexed { i, ingredient ->
      assertEquals(ingredients[i].name, ingredient.name.value)
      assertEquals(ingredients[i].amount, ingredient.amount.value, 0.0)
      assertEquals(ingredients[i].unit, ingredient.unit.value)
    }
  }
}