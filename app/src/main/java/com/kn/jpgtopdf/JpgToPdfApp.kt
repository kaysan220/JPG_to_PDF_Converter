package com.kn.jpgtopdf

import android.app.Application
import coil3.ImageLoader
import coil3.PlatformContext
import coil3.SingletonImageLoader
import coil3.bitmapFactoryExifOrientationStrategy
import coil3.decode.ExifOrientationStrategy
import com.google.android.material.color.DynamicColors
import com.kn.jpgtopdf.di.AppContainer

class JpgToPdfApp : Application(), SingletonImageLoader.Factory {

    /** Created on first use, after the Application is fully attached. */
    val container: AppContainer by lazy { AppContainer(this) }

    override fun onCreate() {
        super.onCreate()
        // API 31+: use wallpaper-based colors. Older versions keep the app palette.
        DynamicColors.applyToActivitiesIfAvailable(this)
    }

    /**
     * Coil must not apply EXIF orientation itself: images are displayed with
     * `ImageItem.totalRotation` (EXIF + user rotation from the session metadata), so the
     * screen always matches the PDF. Applying EXIF here too would rotate photos twice.
     */
    override fun newImageLoader(context: PlatformContext): ImageLoader =
        ImageLoader.Builder(context)
            .bitmapFactoryExifOrientationStrategy(ExifOrientationStrategy.IGNORE)
            .build()
}
