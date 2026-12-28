package com.aamo.cookbook.features.recipe.form

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import com.aamo.cookbook.R
import com.aamo.cookbook.database.RecipeDatabase
import com.aamo.cookbook.database.entities.Chapter
import com.aamo.cookbook.database.entities.ChapterWithStepsAndIngredients
import com.aamo.cookbook.database.entities.Recipe
import com.aamo.cookbook.database.entities.RecipeWithChaptersStepsAndIngredients
import com.aamo.cookbook.features.recipe.form.models.states.ChapterState
import com.aamo.cookbook.features.recipe.form.models.states.InfoState
import com.aamo.cookbook.features.recipe.form.screens.RecipeChapterScreen
import com.aamo.cookbook.features.recipe.form.screens.RecipeInfoScreen
import com.aamo.cookbook.features.recipe.form.use_cases.copyRecipe
import com.aamo.cookbook.features.recipe.form.use_cases.deleteRecipe
import com.aamo.cookbook.features.recipe.form.use_cases.deleteThumbnail
import com.aamo.cookbook.features.recipe.form.use_cases.fetchCategorySuggestions
import com.aamo.cookbook.features.recipe.form.use_cases.fetchRecipe
import com.aamo.cookbook.features.recipe.form.use_cases.saveRecipe
import com.aamo.cookbook.features.recipe.form.use_cases.saveThumbnail
import com.aamo.cookbook.service.IOService
import com.aamo.cookbook.service.PhotoService
import com.aamo.cookbook.ui.components.BackgroundSurface
import com.aamo.cookbook.ui.components.PrimaryTopAppBar
import com.aamo.cookbook.ui.components.modals.UnsavedDialog
import com.aamo.cookbook.ui.theme.CookbookTheme
import com.aamo.cookbook.utility.SnackbarProperties
import com.aamo.cookbook.utility.extensions.general.letIf
import com.aamo.cookbook.utility.extensions.general.onTrue
import com.aamo.utility.components.containers.LoadingScreen
import com.aamo.utility.components.inputs.form.Field
import com.aamo.utility.components.inputs.form.FieldState
import com.aamo.utility.components.inputs.form.Form
import com.aamo.utility.components.inputs.form.states.FormStateList
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable
import java.util.Collections

@Serializable
data class RecipeFormPage(val id: Long, val asCopy: Boolean = false)

class RecipeFormViewModel(
  private val fetchData: suspend () -> RecipeWithChaptersStepsAndIngredients,
  private val saveData: suspend (RecipeWithChaptersStepsAndIngredients) -> Unit,
  private val deleteData: suspend (Recipe) -> Boolean,
  private val deleteThumbnail: (String) -> Unit,
  private val saveThumbnail: (String) -> String?,
  private val fetchCategorySuggestions: suspend () -> Map<String, List<String>>,
) : ViewModel() {
  class RecipeForm(private val recipe: RecipeWithChaptersStepsAndIngredients) : Form() {
    @Field val info: InfoState = InfoState(recipe.recipe)
    @Field val chapters: FormStateList<ChapterState> = FormStateList(
      initStates = recipe.chapters.map { ChapterState(it) },
      validators = listOf { chapters.states.isNotEmpty() },
    )
    @Field val thumbnail = FieldState(recipe.recipe.thumbnailUri)

    val isNew = recipe.recipe.id == 0L

    fun addChapter() {
      chapters.states.add(
        ChapterState(ChapterWithStepsAndIngredients(Chapter(recipeId = recipe.recipe.id)))
      )
    }

    fun getRecipe(): RecipeWithChaptersStepsAndIngredients {
      return RecipeWithChaptersStepsAndIngredients(
        recipe = info.getRecipe(thumbnailUri = thumbnail.value),
        chapters = chapters.states.mapIndexed { index, state -> state.getChapter(index + 1) },
      )
    }
  }

  val categorySuggestions = flow { emit(fetchCategorySuggestions()) }.stateIn(
    scope = viewModelScope, started = SharingStarted.Lazily, initialValue = emptyMap()
  )

  val form = flow { emit(RecipeForm(fetchData())) }.stateIn(
    scope = viewModelScope, started = SharingStarted.Lazily, initialValue = null
  )

  fun deleteRecipe() {
    val form = form.value ?: return
    if (form.isNew) return

    viewModelScope.launch {
      runCatching {
        val recipe = form.info.getRecipe(form.thumbnail.value)

        deleteData(recipe).onTrue {
          if (recipe.thumbnailUri.isNotEmpty()) {
            deleteThumbnail(recipe.thumbnailUri)
          }
        }
      }
    }
  }

  fun saveRecipe() {
    val form = form.value ?: return
    if (!form.isValid) return

    if (form.thumbnail.isChanged) {
      val oldThumbnail = form.thumbnail.initValue
      val newThumbnail = form.thumbnail.value

      if (oldThumbnail.isNotBlank()) {
        // delete old thumbnail
        runCatching { deleteThumbnail(oldThumbnail) }
      }
      if (newThumbnail.endsWith(PhotoService.TEMP_FILE_EXTENSION)) {
        // save new thumbnail
        runCatching {
          saveThumbnail(newThumbnail)?.also {
            form.thumbnail.value = it
          }
        }
      }
    }

    viewModelScope.launch {
      form.submit {
        saveData(form.getRecipe())
      }
    }
  }

  override fun onCleared() {
    val form = form.value ?: return

    runCatching {
      if (form.thumbnail.value.endsWith(PhotoService.TEMP_FILE_EXTENSION)) {
        deleteThumbnail(form.thumbnail.value)
      }
    }
  }
}

fun NavGraphBuilder.recipeFormPage(
  onOpenRecipe: (id: Long) -> Unit,
  onOpenCategories: () -> Unit,
  onSnackbar: (SnackbarProperties) -> Unit,
  onBack: () -> Unit
) {
  composable<RecipeFormPage> { navStack ->
    val (id, asCopy) = navStack.toRoute<RecipeFormPage>()
    val recipeDeletedMessage = stringResource(R.string.snackbar_recipe_deleted_successfully)
    val appContext = LocalContext.current.applicationContext
    val dao = RecipeDatabase.getDatabase(appContext).recipeDao()
    val viewmodel: RecipeFormViewModel = viewModel(factory = viewModelFactory {
      initializer {
        RecipeFormViewModel(
          fetchData = {
            fetchRecipe(dao = dao, recipeId = id).letIf(asCopy) {
              copyRecipe(recipe = it, context = appContext)
            }
          },
          saveData = { recipe ->
            saveRecipe(dao = dao, recipe = recipe).also { result -> onOpenRecipe(result) }
          },
          deleteData = { recipe ->
            deleteRecipe(dao = dao, recipe = recipe).onTrue {
              onSnackbar(SnackbarProperties(recipeDeletedMessage))
              onOpenCategories()
            }
          },
          deleteThumbnail = { fileName ->
            deleteThumbnail(fileName = fileName, photoService = PhotoService(context = appContext))
          },
          saveThumbnail = { tempFile ->
            saveThumbnail(
              tempName = tempFile,
              photoService = PhotoService(context = appContext),
              ioService = IOService(context = appContext),
            )
          },
          fetchCategorySuggestions = { fetchCategorySuggestions(recipeDao = dao) },
        )
      }
    })

    val form by viewmodel.form.collectAsStateWithLifecycle()
    val categorySuggestions by viewmodel.categorySuggestions.collectAsStateWithLifecycle()

    LoadingScreen(form) { form ->
      RecipeFormContent(
        form = form,
        categorySuggestions = categorySuggestions,
        onBack = onBack,
        onSubmit = { viewmodel.saveRecipe() },
        onDelete = { viewmodel.deleteRecipe() },
      )
    }
  }
}

@Composable
private fun RecipeFormContent(
  form: RecipeFormViewModel.RecipeForm,
  categorySuggestions: Map<String, List<String>>,
  onBack: () -> Unit,
  onSubmit: () -> Unit,
  onDelete: () -> Unit,
  modifier: Modifier = Modifier,
  initialPage: Int = 0,
) {
  val pagerState = rememberPagerState(
    initialPage = initialPage, pageCount = { 1 + form.chapters.states.size })

  var animateToPageTarget by remember { mutableStateOf<Int?>(null) }
  var openUnsavedDialog by rememberSaveable { mutableStateOf(false) }

  LaunchedEffect(animateToPageTarget) {
    val target = animateToPageTarget
    if (target != null) pagerState.animateScrollToPage(page = target)
    animateToPageTarget = null
  }

  UnsavedDialog(
    open = openUnsavedDialog,
    onDismiss = { openUnsavedDialog = false },
    onConfirm = {
      openUnsavedDialog = false
      onBack()
    },
  )

  BackHandler(enabled = form.isChanged) {
    openUnsavedDialog = true
  }

  Scaffold(
    topBar = {
      PrimaryTopAppBar(
        title = when (form.isNew) {
          true -> stringResource(R.string.screen_title_new_recipe)
          else -> stringResource(R.string.screen_title_edit_recipe)
        },
        onBack = {
          if (form.isChanged) openUnsavedDialog = true
          else onBack()
        },
        actions = {
          IconButton(onClick = onSubmit, enabled = form.isValid) {
            Icon(
              painter = painterResource(R.drawable.rounded_check_24),
              contentDescription = stringResource(R.string.cd_save)
            )
          }
        },
      )
    },
    floatingActionButton = {
      ExtendedFloatingActionButton(
        onClick = {
          form.addChapter()
          animateToPageTarget = pagerState.pageCount + 1
        },
        icon = {
          Icon(
            painter = painterResource(R.drawable.rounded_add_24),
            contentDescription = stringResource(R.string.cd_add_new_chapter)
          )
        },
        text = { Text(text = stringResource(R.string.btn_add_chapter)) },
        modifier = Modifier.padding(bottom = 24.dp),
      )
    },
  ) { paddingValues ->
    BackgroundSurface(
      modifier
        .padding(paddingValues)
        .fillMaxSize()
    ) {
      HorizontalPager(
        state = pagerState,
        beyondViewportPageCount = 3,
        verticalAlignment = Alignment.Top,
        modifier = Modifier.fillMaxSize(),
      ) { pageIndex ->
        when (pageIndex) {
          0 -> RecipeInfoScreen(
            formState = form.info,
            thumbnailState = form.thumbnail,
            categorySuggestions = categorySuggestions,
            onDelete = if (form.isNew) null else onDelete,
            modifier = Modifier.padding(8.dp),
          )

          else -> {
            val index = pageIndex - 1
            val formState = form.chapters.states.elementAtOrNull(index)

            if (formState != null) {
              RecipeChapterScreen(
                index = index,
                formState = formState,
                onDelete = {
                  form.chapters.states.removeAt(index)
                  animateToPageTarget = pageIndex - 1
                },
                onMoveLeft = if (index != 0) {
                  {
                    Collections.swap(form.chapters.states, index, index - 1)
                    animateToPageTarget = pageIndex - 1
                  }
                }
                else null,
                onMoveRight = if (index != form.chapters.states.size - 1) {
                  {
                    Collections.swap(form.chapters.states, index, index + 1)
                    animateToPageTarget = pageIndex + 1
                  }
                }
                else null,
                modifier = Modifier.padding(horizontal = 8.dp),
              )
            }
          }
        }
      }
      Row(
        horizontalArrangement = Arrangement.Center,
        modifier = Modifier
          .wrapContentHeight()
          .fillMaxWidth()
          .align(Alignment.BottomCenter)
          .padding(bottom = 8.dp),
      ) {
        repeat(pagerState.pageCount) { i ->
          Box(
            modifier = Modifier
              .padding(2.dp)
              .clip(CircleShape)
              .background(
                if (pagerState.currentPage == i) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.surfaceVariant
              )
              .size(16.dp)
              .clickable { animateToPageTarget = i })
        }
      }
    }
  }
}

@Suppress("HardCodedStringLiteral")
@PreviewLightDark
@Composable
private fun Preview() {
  CookbookTheme {
    RecipeFormContent(
      form = RecipeFormViewModel.RecipeForm(
        recipe = RecipeWithChaptersStepsAndIngredients(
          recipe = Recipe(
            id = 0L,
            name = "Recipe 1",
            category = "Cat 1",
            subCategory = "Sub 1",
            servings = 1,
            note = "This is a note",
          ),
        )
      ),
      categorySuggestions = emptyMap(),
      onBack = {},
      onSubmit = {},
      onDelete = {},
      initialPage = 0,
    )
  }
}