package com.aamo.cookbook.features.recipe.form.screens

import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.IconToggleButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.exifinterface.media.ExifInterface
import coil.compose.rememberAsyncImagePainter
import com.aamo.cookbook.R
import com.aamo.cookbook.database.entities.Recipe
import com.aamo.cookbook.features.recipe.form.models.states.InfoState
import com.aamo.cookbook.service.IOService
import com.aamo.cookbook.service.PhotoService
import com.aamo.cookbook.ui.components.BackgroundSurface
import com.aamo.cookbook.ui.components.HorizontalDividerLabel
import com.aamo.cookbook.ui.components.inputs.text_field.borderlessTextFieldColors
import com.aamo.cookbook.ui.theme.CookbookTheme
import com.aamo.cookbook.ui.theme.delete
import com.aamo.cookbook.utility.extensions.general.asOptionalLabel
import com.aamo.cookbook.utility.extensions.general.correctBitmapOrientation
import com.aamo.utility.components.dialogs.DeleteDialog
import com.aamo.utility.components.inputs.form.FieldState
import com.aamo.utility.components.inputs.form.inputs.FormComboBoxField
import com.aamo.utility.components.inputs.form.inputs.FormField
import com.aamo.utility.extensions.EMPTY

@Composable
fun RecipeInfoScreen(
  formState: InfoState,
  thumbnailState: FieldState<String>,
  categorySuggestions: Map<String, List<String>>,
  onDelete: (() -> Unit)?,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current

  Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = modifier) {
    HorizontalDividerLabel(
      label = stringResource(R.string.title_recipe_info),
      modifier = Modifier.padding(12.dp),
    )
    RecipeForm(
      fields = formState,
      categorySuggestions = categorySuggestions,
      onDelete = onDelete,
    )
    HorizontalDividerLabel(
      label = stringResource(R.string.label_thumbnail),
      modifier = Modifier.padding(12.dp),
    )
    ThumbnailPicker(
      fileName = thumbnailState.value,
      onThumbnailChange = { uri ->
        thumbnailState.value = IOService(context = context).getFileNameWithSuffixFromUri(uri)
      },
      modifier = Modifier.size(200.dp),
    )
  }
}

@Composable
fun RecipeForm(
  fields: InfoState,
  categorySuggestions: Map<String, List<String>>,
  onDelete: (() -> Unit)?,
  modifier: Modifier = Modifier
) {
  var openDeleteDialog by rememberSaveable { mutableStateOf(false) }
  var hadFocus by remember { mutableStateOf<Boolean?>(null) }

  DeleteDialog(
    open = openDeleteDialog,
    title = stringResource(R.string.dialog_title_delete_recipe),
    deleteText = stringResource(R.string.btn_delete),
    cancelText = stringResource(R.string.btn_cancel),
    onDismiss = { openDeleteDialog = false },
    onConfirm = {
      openDeleteDialog = false
      onDelete?.invoke()
    },
  )

  ElevatedCard(
    shape = MaterialTheme.shapes.small,
    colors = CardDefaults.elevatedCardColors(
      containerColor = MaterialTheme.colorScheme.surfaceContainer,
    ),
    modifier = modifier,
  ) {
    Column {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .animateContentSize()
          .height(intrinsicSize = IntrinsicSize.Max)
      ) {
        Surface(color = MaterialTheme.colorScheme.surfaceContainerLow) {
          Column(modifier = Modifier.fillMaxHeight()) {
            IconToggleButton(
              enabled = fields.note.value.isEmpty(),
              checked = fields.note.enabled,
              onCheckedChange = { fields.note.enabled = it },
              colors = IconButtonDefaults.iconToggleButtonColors(
                checkedContentColor = MaterialTheme.colorScheme.secondary,
                disabledContentColor = MaterialTheme.colorScheme.secondary.copy(alpha = 0.3f)
              ),
            ) {
              Icon(
                painter = painterResource(R.drawable.sticky_note_2_24px),
                contentDescription = stringResource(R.string.cd_toggle_note_field)
              )
            }
            if (onDelete != null) {
              IconButton(onClick = { openDeleteDialog = true }) {
                Icon(
                  painter = painterResource(R.drawable.rounded_delete_24),
                  contentDescription = stringResource(R.string.cd_delete_recipe),
                  tint = MaterialTheme.colorScheme.delete
                )
              }
            }
          }
        }
        VerticalDivider(thickness = Dp.Hairline)
        Box(modifier = Modifier.weight(1f)) {
          RecipeFormFields(
            formState = fields,
            categorySuggestions = categorySuggestions,
            modifier = modifier
              .padding(8.dp)
              .padding(bottom = 4.dp)
              .onFocusChanged {
                if (it.hasFocus) hadFocus = false
                else if (!it.hasFocus && hadFocus != null) hadFocus = true
              },
          )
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
private fun RecipeFormFields(
  formState: InfoState,
  categorySuggestions: Map<String, List<String>>,
  modifier: Modifier = Modifier,
) {
  Column(verticalArrangement = Arrangement.spacedBy(4.dp), modifier = modifier) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      FormField(
        fieldState = formState.name,
        label = { Text(stringResource(R.string.label_name)) },
        shape = RectangleShape,
        colors = borderlessTextFieldColors(),
        modifier = Modifier.weight(2f, true)
      )
      FormField(
        fieldState = formState.servings,
        label = { Text(stringResource(R.string.label_servings)) },
        shape = RectangleShape,
        colors = borderlessTextFieldColors(),
        modifier = Modifier.weight(1f, true)
      )
    }
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
      FormComboBoxField(
        fieldState = formState.category,
        suggestions = categorySuggestions.keys.filter {
          it.contains(formState.category.value, ignoreCase = true)
        }.sorted(),
        label = { Text(stringResource(R.string.label_category), softWrap = false) },
        shape = RectangleShape,
        colors = borderlessTextFieldColors(),
        modifier = Modifier.weight(1f)
      )
      FormComboBoxField(
        fieldState = formState.subCategory,
        suggestions = categorySuggestions[formState.category.value]?.filter {
          it.contains(formState.subCategory.value, ignoreCase = true)
        }?.sorted() ?: emptyList(),
        label = {
          Text(
            text = stringResource(R.string.label_subcategory).asOptionalLabel(),
            softWrap = false,
          )
        },
        shape = RectangleShape,
        colors = borderlessTextFieldColors(),
        imeAction = if (formState.note.enabled) ImeAction.Next else ImeAction.Done,
        modifier = Modifier.weight(1f)
      )
    }
    if (formState.note.enabled) {
      FormField(
        fieldState = formState.note,
        label = { Text(stringResource(R.string.label_note).asOptionalLabel()) },
        shape = RectangleShape,
        colors = borderlessTextFieldColors(),
        imeAction = ImeAction.Done,
        modifier = Modifier.fillMaxWidth()
      )
    }
  }
}

@Composable
private fun ThumbnailPicker(
  fileName: String,
  onThumbnailChange: (Uri) -> Unit,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  var openDeleteDialog by rememberSaveable { mutableStateOf(false) }

  DeleteDialog(
    open = openDeleteDialog,
    title = stringResource(R.string.dialog_title_delete_thumbnail),
    deleteText = stringResource(R.string.btn_delete),
    cancelText = stringResource(R.string.btn_cancel),
    onDismiss = { openDeleteDialog = false },
    onConfirm = {
      openDeleteDialog = false
      onThumbnailChange(Uri.EMPTY)
    })

  ElevatedCard(
    colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
    modifier = modifier
  ) {
    if (fileName.isNotEmpty()) {
      Box(modifier = Modifier.fillMaxSize()) {
        Image(
          painter = rememberAsyncImagePainter(model = PhotoService(context).get(fileName)),
          contentDescription = null,
          contentScale = ContentScale.Crop,
          modifier = Modifier.fillMaxSize()
        )
        IconButton(
          onClick = { openDeleteDialog = true },
          colors = IconButtonDefaults.iconButtonColors(
            contentColor = MaterialTheme.colorScheme.error,
            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = .8f),
          ),
          modifier = Modifier
            .align(Alignment.BottomEnd)
            .padding(4.dp),
        ) {
          Icon(
            painter = painterResource(R.drawable.rounded_delete_24),
            contentDescription = stringResource(R.string.cd_delete_photo),
          )
        }
      }
    }
    else {
      Box(modifier = Modifier.fillMaxSize()) {
        CameraButton(
          onCapture = { onThumbnailChange(it) },
          modifier = Modifier.align(Alignment.Center),
        )
      }
    }
  }
}

@Composable
private fun CameraButton(
  onCapture: (Uri) -> Unit,
  modifier: Modifier = Modifier,
) {
  var fileUri by remember { mutableStateOf(Uri.EMPTY) }
  val context = LocalContext.current

  val cameraLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.TakePicture(),
    onResult = { success ->
      if (success) {
        runCatching {
          val orientation = context.contentResolver.openInputStream(fileUri).use { input ->
            checkNotNull(input)
            ExifInterface(input).getAttributeInt(
              ExifInterface.TAG_ORIENTATION,
              ExifInterface.ORIENTATION_UNDEFINED,
            )
          }

          val bitmap = checkNotNull(
            correctBitmapOrientation(
              bitmap = context.contentResolver.openInputStream(fileUri).use { input ->
                checkNotNull(input)
                BitmapFactory.decodeStream(input)
              },
              orientation = orientation,
            )
          )

          // compress image
          context.contentResolver.openOutputStream(fileUri).also {
            if (it == null || !bitmap.compress(
                PhotoService.THUMBNAIL_FILE_COMPRESS_FORMAT, 20, it
              )) {
              @Suppress("HardCodedStringLiteral") Log.d("error", "Compression failed")
            }
          }?.close()

          bitmap.recycle()
        }.onFailure {
          @Suppress("HardCodedStringLiteral") Log.d("error", it.message.toString())
        }.onSuccess {
          @Suppress("HardCodedStringLiteral") Log.d("debug", "Captured")
          onCapture(fileUri)
        }
      }
      else {
        @Suppress("HardCodedStringLiteral") Log.d("error", "Capture failed")
      }
    },
  )

  IconButton(
    onClick = {
      runCatching {
        fileUri = PhotoService(context = context).getTemp()
        cameraLauncher.launch(fileUri)
      }.onFailure {
        @Suppress("HardCodedStringLiteral") Log.d("error", it.message.toString())
      }
    },
    modifier = modifier,
  ) {
    Icon(
      painter = painterResource(R.drawable.baseline_add_a_photo_24),
      contentDescription = stringResource(R.string.cd_take_a_photo),
    )
  }
}

@Suppress("HardCodedStringLiteral")
@PreviewLightDark
@Composable
private fun Preview() {
  CookbookTheme {
    BackgroundSurface {
      RecipeInfoScreen(
        formState = InfoState(
          recipe = Recipe(
            name = "Recipe 1",
            subCategory = "Sub 1",
            note = "This is a note",
          )
        ),
        thumbnailState = FieldState(String.EMPTY),
        categorySuggestions = emptyMap(),
        onDelete = {},
        modifier = Modifier.fillMaxSize(),
      )
    }
  }
}