package com.aamo.cookbook.features.recipe.form.screens

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.IconToggleButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.aamo.cookbook.R
import com.aamo.cookbook.database.entities.Chapter
import com.aamo.cookbook.database.entities.ChapterWithStepsAndIngredients
import com.aamo.cookbook.database.entities.Ingredient
import com.aamo.cookbook.database.entities.Step
import com.aamo.cookbook.database.entities.StepWithIngredients
import com.aamo.cookbook.features.recipe.form.models.states.ChapterState
import com.aamo.cookbook.features.recipe.form.models.states.IngredientState
import com.aamo.cookbook.features.recipe.form.models.states.StepState
import com.aamo.cookbook.features.recipe.view.components.NoteCard
import com.aamo.cookbook.ui.components.BackgroundSurface
import com.aamo.cookbook.ui.components.HorizontalDividerLabel
import com.aamo.cookbook.ui.components.inputs.text_field.borderlessTextFieldColors
import com.aamo.cookbook.ui.theme.CookbookTheme
import com.aamo.cookbook.ui.theme.delete
import com.aamo.cookbook.utility.extensions.general.asOptionalLabel
import com.aamo.cookbook.utility.extensions.general.toFractionFormattedString
import com.aamo.utility.components.dialogs.DeleteDialog
import com.aamo.utility.components.inputs.form.inputs.FormField
import com.aamo.utility.extensions.EMPTY
import com.aamo.utility.extensions.Zero
import java.util.Collections

enum class RecipeChapterScreenTags {
  CHAPTER_NAME,
  INGREDIENT_NAME
}

@Composable
fun RecipeChapterScreen(
  index: Int,
  formState: ChapterState,
  onDelete: () -> Unit,
  onMoveLeft: (() -> Unit)?,
  onMoveRight: (() -> Unit)?,
  modifier: Modifier = Modifier,
) {
  LazyColumn(
    horizontalAlignment = Alignment.CenterHorizontally,
    contentPadding = PaddingValues(bottom = 140.dp),
    modifier = modifier.fillMaxSize()
  ) {
    item {
      Column {
        HorizontalDividerLabel(
          label = stringResource(R.string.title_chapter_information, index + 1),
          modifier = Modifier.padding(12.dp)
        )
        ChapterForm(
          fields = formState.fields,
          onDelete = onDelete,
          onMoveLeft = onMoveLeft,
          onMoveRight = onMoveRight,
        )
        HorizontalDividerLabel(
          label = stringResource(R.string.title_steps), modifier = Modifier.padding(12.dp)
        )
      }
    }
    itemsIndexed(items = formState.steps.states, key = { _, x -> x.hashCode() }) { i, step ->
      if (formState.selectedStep == step) {
        StepForm(
          formState = step,
          onMoveUp = if (i == 0) null
          else {
            { Collections.swap(formState.steps.states, 1, 1 - 1) }
          },
          onMoveDown = if (i == formState.steps.states.size - 1) null
          else {
            { Collections.swap(formState.steps.states, 1, 1 + 1) }
          },
          onDelete = { formState.steps.states.removeAt(i) },
          onUnselect = { formState.selectedStep = null },
          modifier = Modifier
            .animateItem()
            .padding(bottom = 8.dp)
        )
      }
      else {
        StepDisplay(
          formState = step,
          onMoveUp = if (i == 0) null
          else {
            { Collections.swap(formState.steps.states, i, i - 1) }
          },
          onMoveDown = if (i == formState.steps.states.size - 1) null
          else {
            { Collections.swap(formState.steps.states, i, i + 1) }
          },
          modifier = Modifier
            .clickable { formState.selectedStep = step }
            .animateItem()
            .padding(bottom = 8.dp))
      }
    }
    item {
      Box(modifier = Modifier.padding(top = 8.dp)) {
        FilledIconButton(
          onClick = {
            formState.addStep().also {
              formState.selectedStep = it // Select the added step
            }
          },
          colors = IconButtonDefaults.filledIconButtonColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
          ),
          modifier = Modifier
            .size(48.dp)
            .shadow(elevation = 2.dp, shape = CircleShape),
        ) {
          Icon(
            painter = painterResource(R.drawable.rounded_add_24),
            contentDescription = stringResource(R.string.cd_add_step)
          )
        }
      }
    }
  }
}

@Composable
fun ChapterForm(
  fields: ChapterState.Fields,
  onDelete: () -> Unit,
  onMoveLeft: (() -> Unit)?,
  onMoveRight: (() -> Unit)?,
  modifier: Modifier = Modifier,
) {
  var openDeleteDialog by rememberSaveable { mutableStateOf(false) }
  var hadFocus by remember { mutableStateOf<Boolean?>(null) }

  DeleteDialog(
    open = openDeleteDialog,
    title = stringResource(R.string.dialog_title_delete_chapter),
    deleteText = stringResource(R.string.btn_delete),
    cancelText = stringResource(R.string.btn_cancel),
    onDismiss = { openDeleteDialog = false },
    onConfirm = {
      openDeleteDialog = false
      onDelete()
    },
  )

  ElevatedCard(
    shape = RoundedCornerShape(8.dp),
    colors = CardDefaults.elevatedCardColors(
      containerColor = MaterialTheme.colorScheme.surfaceContainer
    ),
    modifier = modifier,
  ) {
    Column {
      Column(
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier
          .animateContentSize()
          .padding(8.dp)
          .padding(bottom = 4.dp)
          .fillMaxWidth()
          .onFocusChanged {
            if (it.hasFocus) hadFocus = false
            else if (!it.hasFocus && hadFocus != null) hadFocus = true
          },
      ) {
        FormField(
          fieldState = fields.name,
          label = { Text(stringResource(R.string.label_name)) },
          shape = RectangleShape,
          colors = borderlessTextFieldColors(),
          modifier = Modifier
            .fillMaxWidth()
            .testTag(RecipeChapterScreenTags.CHAPTER_NAME.name)
        )
        if (fields.note.enabled) {
          FormField(
            fieldState = fields.note,
            label = { Text(stringResource(R.string.label_note).asOptionalLabel()) },
            shape = RectangleShape,
            colors = borderlessTextFieldColors(),
            imeAction = ImeAction.Done,
            modifier = Modifier.fillMaxWidth()
          )
        }
      }
      HorizontalDivider(thickness = Dp.Hairline)
      Surface(color = MaterialTheme.colorScheme.surfaceContainerLow) {
        Row(
          horizontalArrangement = Arrangement.SpaceBetween,
          modifier = Modifier.fillMaxWidth(),
        ) {
          IconButton(enabled = onMoveLeft != null, onClick = { onMoveLeft?.invoke() }) {
            Icon(
              painter = painterResource(R.drawable.keyboard_arrow_left_24px),
              contentDescription = stringResource(R.string.cd_move_left),
            )
          }
          Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            IconButton(onClick = { openDeleteDialog = true }) {
              Icon(
                painter = painterResource(R.drawable.rounded_delete_24),
                contentDescription = stringResource(R.string.cd_delete_chapter),
                tint = MaterialTheme.colorScheme.delete
              )
            }
            IconToggleButton(
              enabled = fields.note.value.isEmpty(),
              checked = fields.note.enabled,
              onCheckedChange = { fields.note.enabled = it },
              colors = IconButtonDefaults.iconToggleButtonColors(
                checkedContentColor = MaterialTheme.colorScheme.secondary,
                disabledContentColor = MaterialTheme.colorScheme.secondary.copy(alpha = 0.3f)
              )
            ) {
              Icon(
                painter = painterResource(R.drawable.sticky_note_2_24px),
                contentDescription = stringResource(R.string.cd_toggle_note_field),
              )
            }
          }
          IconButton(enabled = onMoveRight != null, onClick = { onMoveRight?.invoke() }) {
            Icon(
              painter = painterResource(R.drawable.keyboard_arrow_right_24px),
              contentDescription = stringResource(R.string.cd_move_right),
            )
          }
        }
      }
      if (!fields.isValid && hadFocus == true) {
        Surface(
          color = MaterialTheme.colorScheme.errorContainer,
          contentColor = MaterialTheme.colorScheme.onErrorContainer,
          modifier = Modifier.fillMaxWidth()
        ) {
          Text(
            text = stringResource(R.string.text_required_fields_are_not_filled),
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.padding(2.dp),
          )
        }
      }
    }
  }
}

@Composable
private fun StepDisplay(
  formState: StepState,
  onMoveUp: (() -> Unit)?,
  onMoveDown: (() -> Unit)?,
  modifier: Modifier = Modifier,
) {
  Box(modifier = modifier) {
    ElevatedCard(
      shape = MaterialTheme.shapes.small,
      colors = CardDefaults.elevatedCardColors(
        containerColor = MaterialTheme.colorScheme.surfaceContainer
      ),
    ) {
      Column(
        modifier = Modifier
          .animateContentSize()
          .height(intrinsicSize = IntrinsicSize.Max)
      ) {
        Row(modifier = Modifier.weight(1f)) {
          Surface(color = MaterialTheme.colorScheme.surfaceContainerLow) {
            Column(
              verticalArrangement = Arrangement.Center,
              modifier = Modifier.fillMaxHeight(),
            ) {
              if ((formState.fields.timer.value ?: 0) > 0) {
                Column(
                  horizontalAlignment = Alignment.CenterHorizontally,
                  modifier = Modifier.minimumInteractiveComponentSize(),
                ) {
                  Icon(
                    painter = painterResource(R.drawable.baseline_alarm_24),
                    contentDescription = stringResource(R.string.label_step_timer)
                  )
                  Text(
                    text = stringResource(
                      R.string.abbreviation_minutes, formState.fields.timer.value.toString()
                    ),
                    style = MaterialTheme.typography.labelSmall,
                  )
                }
              }
              else {
                Spacer(modifier = Modifier.minimumInteractiveComponentSize())
              }
            }
          }
          VerticalDivider(thickness = Dp.Hairline)
          Column(
            verticalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier
              .weight(1f)
              .padding(8.dp)
              .fillMaxWidth()
          ) {
            if (formState.fields.description.value.isEmpty()) {
              Text(
                text = stringResource(R.string.text_click_to_edit_step),
                fontStyle = FontStyle.Italic,
                style = MaterialTheme.typography.titleMedium,
              )
            }
            else {
              Text(
                text = formState.fields.description.value,
                style = MaterialTheme.typography.titleMedium
              )
            }
            if (formState.fields.note.value.isNotEmpty()) {
              NoteCard(
                text = formState.fields.note.value,
                label = String.EMPTY,
                modifier = Modifier.fillMaxWidth()
              )
            }
            if (formState.ingredients.states.isNotEmpty()) {
              Surface(
                color = MaterialTheme.colorScheme.primaryContainer,
                shape = MaterialTheme.shapes.extraSmall,
              ) {
                IngredientList(
                  ingredientStates = formState.ingredients.states,
                  textStyle = MaterialTheme.typography.bodyMedium,
                  modifier = Modifier
                    .padding(vertical = 8.dp, horizontal = 16.dp)
                    .fillMaxWidth()
                )
              }
            }
          }
          VerticalDivider(thickness = Dp.Hairline)
          Surface(color = MaterialTheme.colorScheme.surfaceContainerLow) {
            Column(
              verticalArrangement = Arrangement.SpaceBetween,
              modifier = Modifier.fillMaxHeight(),
            ) {
              IconButton(
                enabled = onMoveUp != null,
                onClick = { onMoveUp?.invoke() },
              ) {
                Icon(
                  painter = painterResource(R.drawable.rounded_keyboard_arrow_up_24),
                  contentDescription = stringResource(R.string.cd_move_up)
                )
              }
              IconButton(
                enabled = onMoveDown != null,
                onClick = { onMoveDown?.invoke() },
              ) {
                Icon(
                  painter = painterResource(R.drawable.rounded_keyboard_arrow_down_24),
                  contentDescription = stringResource(R.string.cd_move_down)
                )
              }
            }
          }
        }
        if (!formState.isValid) {
          Surface(
            color = MaterialTheme.colorScheme.errorContainer,
            contentColor = MaterialTheme.colorScheme.onErrorContainer,
            modifier = Modifier.fillMaxWidth()
          ) {
            Text(
              text = stringResource(R.string.text_required_fields_are_not_filled),
              textAlign = TextAlign.Center,
              style = MaterialTheme.typography.bodySmall,
              modifier = Modifier.padding(2.dp),
            )
          }
        }
      }
    }
  }
}

@Composable
private fun IngredientList(
  ingredientStates: List<IngredientState>,
  modifier: Modifier = Modifier,
  fontFamily: FontFamily = FontFamily.Default,
  textStyle: TextStyle = MaterialTheme.typography.titleMedium,
) {
  Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = modifier) {
    if (ingredientStates.any { it.amount.value != Double.Zero }) {
      Column(modifier = Modifier.width(IntrinsicSize.Max)) {
        ingredientStates.forEach {
          Text(
            text = if (it.amount.value == Double.Zero) String.EMPTY else it.amount.value.toFractionFormattedString(),
            style = textStyle,
            fontFamily = fontFamily,
            textAlign = TextAlign.End,
            modifier = Modifier.fillMaxWidth()
          )
        }
      }
    }
    if (ingredientStates.any { it.unit.value.isNotEmpty() }) {
      Column(modifier = Modifier.defaultMinSize(minWidth = 20.dp)) {
        ingredientStates.forEach {
          Text(text = it.unit.value, style = textStyle, fontFamily = fontFamily)
        }
      }
    }
    Column {
      ingredientStates.forEach {
        Text(text = it.name.value, style = textStyle, fontFamily = fontFamily)
      }
    }
  }
}

@Composable
private fun StepForm(
  formState: StepState,
  onMoveUp: (() -> Unit)?,
  onMoveDown: (() -> Unit)?,
  onDelete: () -> Unit,
  onUnselect: () -> Unit,
  modifier: Modifier = Modifier,
) {
  var openDeleteDialog by rememberSaveable { mutableStateOf(false) }

  DeleteDialog(
    open = openDeleteDialog,
    title = stringResource(R.string.dialog_title_delete_step),
    deleteText = stringResource(R.string.btn_delete),
    cancelText = stringResource(R.string.btn_cancel),
    onDismiss = { openDeleteDialog = false },
    onConfirm = {
      openDeleteDialog = false
      onDelete()
    },
  )

  Box(modifier = modifier) {
    ElevatedCard(
      shape = MaterialTheme.shapes.small,
      colors = CardDefaults.elevatedCardColors(
        containerColor = MaterialTheme.colorScheme.surfaceContainer
      ),
    ) {
      Column(
        modifier = Modifier
          .animateContentSize()
          .height(intrinsicSize = IntrinsicSize.Max)
      ) {
        Row(
          modifier = Modifier
            .animateContentSize()
            .weight(1f)
        ) {
          Surface(color = MaterialTheme.colorScheme.surfaceContainerLow) {
            Column(
              verticalArrangement = Arrangement.Top,
              modifier = Modifier.fillMaxHeight(),
            ) {
              IconToggleButton(
                enabled = formState.fields.timer.value == null,
                checked = formState.fields.timer.enabled,
                onCheckedChange = { formState.fields.timer.enabled = it },
                colors = IconButtonDefaults.iconToggleButtonColors(
                  checkedContentColor = MaterialTheme.colorScheme.secondary,
                  disabledContentColor = MaterialTheme.colorScheme.secondary.copy(alpha = 0.3f)
                )
              ) {
                Icon(
                  painter = painterResource(R.drawable.baseline_alarm_24),
                  contentDescription = stringResource(R.string.cd_toggle_timer_field)
                )
              }
              IconToggleButton(
                enabled = formState.fields.note.value.isEmpty(),
                checked = formState.fields.note.enabled,
                onCheckedChange = { formState.fields.note.enabled = it },
                colors = IconButtonDefaults.iconToggleButtonColors(
                  checkedContentColor = MaterialTheme.colorScheme.secondary,
                  disabledContentColor = MaterialTheme.colorScheme.secondary.copy(alpha = 0.3f)
                )
              ) {
                Icon(
                  painter = painterResource(R.drawable.sticky_note_2_24px),
                  contentDescription = stringResource(R.string.cd_toggle_note_field)
                )
              }
              IconButton(onClick = { openDeleteDialog = true }) {
                Icon(
                  painter = painterResource(R.drawable.rounded_delete_24),
                  contentDescription = stringResource(R.string.cd_delete_step),
                  tint = MaterialTheme.colorScheme.delete
                )
              }
            }
          }
          VerticalDivider(thickness = Dp.Hairline)
          Column(
            verticalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier
              .weight(1f)
              .padding(8.dp)
              .padding(bottom = 4.dp)
              .fillMaxWidth(),
          ) {
            FormField(
              fieldState = formState.fields.description,
              label = { Text(stringResource(R.string.label_description)) },
              shape = RectangleShape,
              colors = borderlessTextFieldColors(),
              modifier = Modifier.fillMaxWidth()
            )
            if (formState.fields.timer.enabled) {
              FormField(
                fieldState = formState.fields.timer,
                label = { Text(stringResource(R.string.label_step_timer).asOptionalLabel()) },
                shape = RectangleShape,
                suffix = { Text(text = stringResource(R.string.suffix_minutes)) },
                colors = borderlessTextFieldColors(),
                modifier = Modifier.fillMaxWidth()
              )
            }
            if (formState.fields.note.enabled) {
              FormField(
                fieldState = formState.fields.note,
                label = { Text(stringResource(R.string.label_note).asOptionalLabel()) },
                shape = RectangleShape,
                colors = borderlessTextFieldColors(),
                imeAction = ImeAction.Done,
                modifier = Modifier.fillMaxWidth()
              )
            }
          }
          VerticalDivider(thickness = Dp.Hairline)
          Surface(color = MaterialTheme.colorScheme.surfaceContainerLow) {
            Column(
              verticalArrangement = Arrangement.SpaceBetween,
              modifier = Modifier.fillMaxHeight(),
            ) {
              IconButton(
                enabled = onMoveUp != null,
                onClick = { onMoveUp?.invoke() },
              ) {
                Icon(
                  painter = painterResource(R.drawable.rounded_keyboard_arrow_up_24),
                  contentDescription = stringResource(R.string.cd_move_up)
                )
              }
              IconButton(onClick = onUnselect) {
                Icon(
                  painter = painterResource(R.drawable.rounded_check_24),
                  contentDescription = stringResource(R.string.cd_unselect)
                )
              }
              IconButton(
                enabled = onMoveDown != null,
                onClick = { onMoveDown?.invoke() },
              ) {
                Icon(
                  painter = painterResource(R.drawable.rounded_keyboard_arrow_down_24),
                  contentDescription = stringResource(R.string.cd_move_down)
                )
              }
            }
          }
        }
        HorizontalDivider(thickness = Dp.Hairline)
        Surface(color = MaterialTheme.colorScheme.surfaceContainer) {
          Column(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
              .fillMaxWidth()
              .padding(8.dp),
          ) {
            if (formState.ingredients.states.isNotEmpty()) {
              HorizontalDividerLabel(
                label = stringResource(R.string.title_ingredients),
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
              )
              Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                formState.ingredients.states.forEachIndexed { i, ingredient ->
                  IngredientFormFields(
                    formState = ingredient,
                    onDelete = { formState.ingredients.states.removeAt(i) },
                  )
                }
              }
            }
            Button(
              onClick = { formState.addIngredient() },
              colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer
              ),
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
              ) {
                Icon(
                  painter = painterResource(R.drawable.rounded_add_24),
                  contentDescription = stringResource(R.string.cd_add_ingredient)
                )
                Text(stringResource(R.string.btn_ingredient))
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun IngredientFormFields(
  formState: IngredientState,
  onDelete: () -> Unit,
) {
  Row(
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(4.dp),
    modifier = Modifier.fillMaxWidth()
  ) {
    FormField(
      fieldState = formState.name,
      label = {
        Text(
          text = stringResource(R.string.label_name),
          softWrap = false,
          fontSize = MaterialTheme.typography.bodyLarge.fontSize / 1.5
        )
      },
      shape = RectangleShape,
      colors = borderlessTextFieldColors(),
      textStyle = MaterialTheme.typography.bodyMedium,
      modifier = Modifier
        .weight(2f)
        .testTag(RecipeChapterScreenTags.INGREDIENT_NAME.name)
    )
    FormField(
      fieldState = formState.amount,
      label = {
        Text(
          text = stringResource(R.string.label_amount).asOptionalLabel(),
          softWrap = false,
          fontSize = MaterialTheme.typography.bodyLarge.fontSize / 1.5
        )
      },
      shape = RectangleShape,
      colors = borderlessTextFieldColors(),
      textStyle = MaterialTheme.typography.bodyMedium,
      modifier = Modifier.weight(1f)
    )
    FormField(
      fieldState = formState.unit,
      label = {
        Text(
          text = stringResource(R.string.label_unit).asOptionalLabel(),
          softWrap = false,
          fontSize = MaterialTheme.typography.bodyLarge.fontSize / 1.5
        )
      },
      shape = RectangleShape,
      colors = borderlessTextFieldColors(),
      imeAction = ImeAction.Done,
      capitalization = KeyboardCapitalization.None,
      textStyle = MaterialTheme.typography.bodyMedium,
      modifier = Modifier.weight(1f)
    )
    IconButton(onClick = onDelete) {
      Icon(
        painter = painterResource(R.drawable.rounded_delete_24),
        contentDescription = stringResource(R.string.cd_delete_ingredient),
        tint = MaterialTheme.colorScheme.delete
      )
    }
  }
}

@Suppress("HardCodedStringLiteral")
@PreviewLightDark
@Composable
private fun Preview() {
  CookbookTheme {
    BackgroundSurface {
      RecipeChapterScreen(
        index = 0,
        formState = ChapterState(
          chapter = ChapterWithStepsAndIngredients(
            chapter = Chapter(
              note = "This is a note"
            ),
            steps = listOf(
              StepWithIngredients(
                step = Step(
                  description = "This is a description",
                  timerMinutes = 4,
                  note = "This is a note",
                ),
                ingredients = listOf(
                  Ingredient(
                    name = "Ingredient 1",
                    amount = 20.0,
                    unit = "g",
                  ),
                  Ingredient(
                    name = "Ingredient 2",
                    amount = 200.0,
                    unit = "mg",
                  ),
                ),
              )
            ),
          )
        ).apply {
          selectedStep = this.steps.states.first()
        },
        onDelete = {},
        onMoveLeft = {},
        onMoveRight = {},
      )
    }
  }
}