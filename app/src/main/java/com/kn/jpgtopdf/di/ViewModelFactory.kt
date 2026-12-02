package com.kn.jpgtopdf.di

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.kn.jpgtopdf.JpgToPdfApp
import com.kn.jpgtopdf.domain.usecase.LoadImagesUseCase
import com.kn.jpgtopdf.ui.SessionViewModel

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
                tempFiles = appContainer().tempFileRepository
            )
        }
    }

    override fun <T : ViewModel> create(modelClass: Class<T>, extras: CreationExtras): T =
        initializers.create(modelClass, extras)
}

private fun CreationExtras.appContainer(): AppContainer {
    val app = checkNotNull(this[APPLICATION_KEY]) { "CreationExtras has no Application" }
    return (app as JpgToPdfApp).container
}
