package dev.pteropod.verification

import android.graphics.Bitmap
import androidx.test.platform.app.InstrumentationRegistry
import java.io.File

/** Call after the requested screen is visible and Compose has settled. */
fun captureScreen(id: String = "target") {
    require(id.matches(Regex("[a-zA-Z0-9]+")))
    val instrumentation = InstrumentationRegistry.getInstrumentation()
    val bitmap = checkNotNull(instrumentation.uiAutomation.takeScreenshot())
    try {
        File(instrumentation.targetContext.filesDir, "pteropod-$id.png").outputStream().use {
            check(bitmap.compress(Bitmap.CompressFormat.PNG, 100, it))
        }
    } finally {
        bitmap.recycle()
    }
}
