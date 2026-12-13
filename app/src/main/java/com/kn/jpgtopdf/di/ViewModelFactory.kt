package com.kn.jpgtopdf.di

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.kn.jpgtopdf.JpgToPdfApp
import com.kn.jpgtopdf.domain.usecase.GeneratePdfUseCase
import com.kn.jpgtopdf.domain.usecase.GeneratePreviewUseCase
import com.kn.jpgtopdf.domain.usecase.LoadImagesUseCase
import com.kn.jpgtopdf.domain.usecase.SaveExportUseCase
import com.kn.jpgtopdf.ui.SessionViewModel
import com.kn.jpgtopdf.ui.export.ExportViewModel
import com.kn.jpgtopdf.ui.settings.SettingsViewModel

/**
 * Single factory for every ViewModel in the app.
 *
 * Dependencies are read from [CreationExtras], which Fragment, Activity and
 * NavBackStackEntry fill in automatically:
 * - [AppContainer] through [appContainer],
 * - `SavedStateHandle` through `createSavedStateHandle()`.
 *
 * Usage: `by viewModels { ViewModelFactory }` or
 * `by navGraphViewModels(R.id.nav_graph) { ViewModelFactory }`.
 *
 * Requesting a ViewModel that has no initializer throws [IllegalArgumentException].
 */
object ViewModelFactory : ViewModelProvider.Factory {

    private val initializers = viewModelFactory {
        initializer {
            SessionViewModel(
                savedStateHandle = createSavedStateHandle(),
                loadImages = LoadImagesUseCase(appContainer().imageRepository),
                tempFiles = appContainer().tempFileRepository,
                settingsRepository = appContainer().settingsRepository,
                draftRepository = appContainer().draftRepository,
                cleanStaleTempFiles = appContainer().claimStartupCleanup(),
                uriPermissions = appContainer().uriPermissionReleaser
            )
        }
        initializer {
            SettingsViewModel(
                session = checkNotNull(this[SESSION_KEY]) { "SettingsViewModel needs SESSION_KEY" },
                generatePreview = GeneratePreviewUseCase(appContainer().pdfRepository)
            )
        }
        initializer {
            ExportViewModel(
                session = checkNotNull(this[SESSION_KEY]) { "ExportViewModel needs SESSION_KEY" },
                generatePdf = GeneratePdfUseCase(appContainer().pdfRepository, appContainer().exportRepository),
                saveExport = SaveExportUseCase(appContainer().exportRepository),
                savedStateHandle = createSavedStateHandle()
            )
        }
    }

    /**
     * The nav-graph scoped [SessionViewModel], for screen ViewModels that work on the session
     * (e.g. [SettingsViewModel]). The session outlives them, so holding it does not leak.
     * Pass it with `viewModels(extrasProducer = { MutableCreationExtras(defaultViewModelCreationExtras)
     * .apply { set(SESSION_KEY, session) } }) { ViewModelFactory }`.
     */
    val SESSION_KEY = object : CreationExtras.Key<SessionViewModel> {}

    override fun <T : ViewModel> create(modelClass: Class<T>, extras: CreationExtras): T =
        initializers.create(modelClass, extras)
}

private fun CreationExtras.appContainer(): AppContainer {
    val app = checkNotNull(this[APPLICATION_KEY]) { "CreationExtras has no Application" }
    return (app as JpgToPdfApp).container
}
