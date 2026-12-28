package com.aamo.cookbook.features.recipe.form.models.states

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.aamo.cookbook.database.entities.ChapterWithStepsAndIngredients
import com.aamo.cookbook.database.entities.Step
import com.aamo.cookbook.database.entities.StepWithIngredients
import com.aamo.utility.components.inputs.form.Field
import com.aamo.utility.components.inputs.form.Form
import com.aamo.utility.components.inputs.form.states.FormStateList
import com.aamo.utility.components.inputs.form.states.TextFormFieldState
import com.aamo.utility.components.inputs.form.validators.TextValidator

class ChapterState(private val chapter: ChapterWithStepsAndIngredients) : Form() {
  inner class Fields : Form() {
    @Field val name = TextFormFieldState(
      initValue = chapter.chapter.name,
      valueValidators = arrayOf(TextValidator.required()),
    )
    @Field val note = TextFormFieldState(
      initEnabled = chapter.chapter.note.isNotBlank(),
      initValue = chapter.chapter.note,
    )
  }

  @Field val fields = Fields()
  @Field val steps: FormStateList<StepState> = FormStateList(
    initStates = chapter.steps.map { StepState(it) },
    validators = listOf { steps.states.isNotEmpty() },
  )

  var selectedStep by mutableStateOf<StepState?>(null)

  fun addStep(): StepState {
    val state = StepState(StepWithIngredients(step = Step(chapterId = chapter.chapter.id)))
    steps.states.add(state)
    return state
  }

  fun getChapter(orderNumber: Int): ChapterWithStepsAndIngredients {
    return chapter.copy(
      chapter = chapter.chapter.copy(
        orderNumber = orderNumber,
        name = fields.name.value,
        note = fields.note.value,
      ),
      steps = steps.states.mapIndexed { index, state ->
        state.getStep(index + 1)
      },
    )
  }
}