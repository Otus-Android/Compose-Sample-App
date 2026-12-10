# Otus Jetpack Compose Sample App

A sample project for the Otus Online School course "Android Developer. Professional".
It shows Jetpack Compose and modern Android development tools on a small but complete app:
a browser for the characters and episodes of **Rick and Morty**.

- Paged list of characters with pull-to-refresh
- Character details with a shared element image transition
- Episodes of a character, and the characters of an episode
- Light/dark theme toggle with a circular reveal animation, saved between launches
- Adaptive layout: on tablets and unfolded foldables the list and the details are shown side by side

## API

Data comes from the free [Rick and Morty API](https://rickandmortyapi.com/documentation).
**No API keys or registration needed**: clone the project and run it.

The API is rate limited: scrolling very fast may return `HTTP 429`. The app shows the error with
a "Try again" button.

## Tech stack

- [Jetpack Compose](https://developer.android.com/compose) + Material 3
- [Navigation 3](https://developer.android.com/guide/navigation/navigation-3) with
  `ListDetailSceneStrategy` from `material3-adaptive-navigation3`
- ViewModel + Kotlin Coroutines/Flow (`StateFlow`, unidirectional data flow)
- [Hilt](https://developer.android.com/training/dependency-injection/hilt-android), including
  assisted injection for ViewModel arguments
- [Paging 3](https://developer.android.com/topic/libraries/architecture/paging/v3-overview)
- Retrofit + OkHttp + kotlinx.serialization
- [Coil 3](https://coil-kt.github.io/coil/) for images
- DataStore Preferences for the theme setting
- SplashScreen API, edge-to-edge
- Gradle version catalog + convention plugins (`build-logic`), Spotless/ktlint
- Tests: JUnit 4, Truth, Turbine, kotlinx-coroutines-test; Compose UI tests of the screens run on the JVM
  with [Robolectric](https://robolectric.org/) (no emulator needed)

## Modules

```
                         :app
          ┌───────────────┼────────────────┐
          ▼               ▼                │
 :feature:characters  :feature:episodes    │      features never depend on each other
          │               │                │
          └───────┬───────┘                │
                  ▼                        ▼
   :core:data, :core:designsystem    (all :core modules)

 :core:data ──► :core:network ──► :core:model
     │                                  ▲
     ├──► :core:common                  │
     └──────────────────────────────────┘

 :core:testing ──► :core:data (fakes for tests)
```

| Module | What's inside |
|---|---|
| `:app` | `App` (Hilt, Coil image loader), `MainActivity` (splash, edge-to-edge, theme), `ComposeSampleApp` (`NavDisplay`, wires the features together) |
| `:feature:characters` | Characters list (Paging) and character details |
| `:feature:episodes` | Episodes of a character and episode details |
| `:core:designsystem` | Theme, shared components (`LoadingView`, `ErrorView`, `NetworkImage`, ...), icons, `CircularReveal`, shared element helpers, preview annotations |
| `:core:data` | Repositories (`CharactersRepository`, `EpisodesRepository`, `UserPreferencesRepository`) and the `PagingSource` |
| `:core:network` | Retrofit API, DTOs and their mapping to the models, OkHttp/Coil setup |
| `:core:model` | Plain Kotlin models: `Character`, `Episode` |
| `:core:common` | Coroutine dispatchers for Hilt, `Result` + `asResult()` |
| `:core:testing` | Fake repositories, test data, `MainDispatcherRule` |
| `build-logic` | Convention plugins: shared Gradle setup of the modules (`composesample.android.feature`, ...) |

## Architecture

The app follows the [official architecture guide](https://developer.android.com/topic/architecture):

```
UI (Compose screens) ──events──► ViewModel ──► Repository ──► Network data source
        ▲                            │
        └──────── UiState ◄──────────┘
```

- **Data layer** (`:core:data`, `:core:network`): repositories expose `Flow`s of the app's own models.
  The network DTOs never leave `:core:network`.
- **ViewModels** turn repository flows into a single `StateFlow<XUiState>`:

  ```kotlin
  val uiState: StateFlow<CharacterDetailUiState> = loadTrigger          // emits on start and on "retry"
      .flatMapLatest { charactersRepository.character(characterId).asResult() }
      .map { result -> /* Result.Loading/Success/Error -> UiState */ }
      .stateIn(viewModelScope, SharingStarted.Lazily, CharacterDetailUiState.Loading)
  ```

  `UiState` is a sealed interface: `Loading`, `Success(...)`, `Error(exception)`.
  `SharingStarted.Lazily` loads once and keeps the result while the ViewModel lives: these are one-shot
  network requests. (`WhileSubscribed(5_000)`, used for endless flows from a database or DataStore,
  would download everything again when the user returns to the screen after 5 seconds.)
- **Errors** are shown with a message for the user, not the exception text: `Throwable.errorMessageRes()`
  in the design system maps "no connection", HTTP errors (incl. 429 "too many requests") and unknown errors
  to string resources. It is used by all screens and the paging footer.
- **Screens** are split in two:
  - `XRoute` is stateful: gets the ViewModel and collects its state with `collectAsStateWithLifecycle()`;
  - `XScreen` is stateless: it only gets data and callbacks. Previews and UI tests use it directly.
- **Navigation arguments** go to the ViewModel constructor with Hilt assisted injection:

  ```kotlin
  @HiltViewModel(assistedFactory = CharacterDetailViewModel.Factory::class)
  class CharacterDetailViewModel @AssistedInject constructor(
      @Assisted private val characterId: Int,
      private val charactersRepository: CharactersRepository,
  ) : ViewModel()

  // in the navigation entry:
  hiltViewModel<CharacterDetailViewModel, CharacterDetailViewModel.Factory>(
      creationCallback = { factory -> factory.create(key.id) },
  )
  ```

### Navigation 3

- Every screen has a `NavKey` (`CharactersKey`, `CharacterDetailKey(id, imageUrl)`, `EpisodesKey(characterId)`,
  `EpisodeDetailKey(episodeId)`).
- The back stack is a plain list owned by the app: `rememberNavBackStack(CharactersKey)`.
  Navigating means adding a key, going back means removing the last one (system Back and the toolbar arrow
  behave the same on phones and tablets: `BackNavigationBehavior.PopLatest`).
- Each feature exposes `EntryProviderScope<NavKey>.charactersEntries(...)` / `episodesEntries(...)` with callbacks;
  `:app` connects the features in `ComposeSampleApp.kt`.
- Entry decorators give each entry its own saved state and its own ViewModels.
- **Adaptive layout**: list screens are marked with `ListDetailSceneStrategy.listPane()` and detail screens with
  `detailPane()`. `rememberListDetailSceneStrategy()` shows one pane on phones and two panes on wide screens.
  In two-pane mode a click in the list *replaces* the details next to it (instead of adding one more key for
  every clicked item), and the selected item is highlighted in the list.
- **Shared elements**: `NavDisplay` is placed inside `SharedTransitionLayout`; screens use
  `Modifier.sharedImage("image-$id")` from the design system (a no-op in two-pane mode, where the list and the
  details are visible at the same time).

## Build and run

Requirements: Android Studio (latest stable), JDK 17 or newer (JDK 21 recommended for Gradle).

```bash
./gradlew :app:assembleDebug        # build the app
./gradlew :app:installDebug         # install it on a connected device/emulator
./gradlew testDebugUnitTest         # unit tests and Robolectric Compose UI tests of all modules
./gradlew lint                      # Android lint
./gradlew spotlessApply             # format the code (spotlessCheck to only verify)
```
