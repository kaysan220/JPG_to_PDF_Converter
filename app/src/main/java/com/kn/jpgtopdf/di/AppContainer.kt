package com.kn.jpgtopdf.di

import android.content.Context
import com.kn.jpgtopdf.core.DefaultDispatcherProvider
import com.kn.jpgtopdf.core.DispatcherProvider

/**
 * Manual dependency container (no Hilt, see DECISIONS D19). One instance per process,
 * owned by [com.kn.jpgtopdf.JpgToPdfApp].
 *
 * Repositories and use cases are wired here as they are added.
 */
class AppContainer(context: Context) {

    // Only the application context is kept, never an Activity context.
    private val appContext: Context = context.applicationContext

    val dispatchers: DispatcherProvider = DefaultDispatcherProvider
}
