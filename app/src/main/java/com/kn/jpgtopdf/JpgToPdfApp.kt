package com.kn.jpgtopdf

import android.app.Application
import com.google.android.material.color.DynamicColors

class JpgToPdfApp : Application() {

    override fun onCreate() {
        super.onCreate()
        // API 31+: use wallpaper-based colors. Older versions keep the app palette.
        DynamicColors.applyToActivitiesIfAvailable(this)
    }
}
