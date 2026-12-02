package com.kn.jpgtopdf

import android.app.Application
import com.google.android.material.color.DynamicColors
import com.kn.jpgtopdf.di.AppContainer

class JpgToPdfApp : Application() {

    /** Created on first use, after the Application is fully attached. */
    val container: AppContainer by lazy { AppContainer(this) }

    override fun onCreate() {
        super.onCreate()
        // API 31+: use wallpaper-based colors. Older versions keep the app palette.
        DynamicColors.applyToActivitiesIfAvailable(this)
    }
}
