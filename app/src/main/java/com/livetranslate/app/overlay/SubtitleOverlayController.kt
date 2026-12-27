package com.livetranslate.app.overlay

import android.content.ComponentCallbacks
import android.content.Context
import android.content.res.Configuration
import com.livetranslate.app.data.UserSettings

/** Connects the subtitle session to the two-line floating window. */
class SubtitleOverlayController(
    private val context: Context,
    // The window saves its own position and width, and has no close button.
    @Suppress("unused")
    private val onGeometryChanged: (x: Int, y: Int, widthDp: Int, heightDp: Int) -> Unit,
    @Suppress("unused")
    private val onCloseRequested: () -> Unit = {},
) {
    private var window: CaptionOverlayView? = null

    private val configCallbacks = object : ComponentCallbacks {
        override fun onConfigurationChanged(newConfig: Configuration) {
            window?.onScreenChanged()
        }

        override fun onLowMemory() = Unit
    }

    fun show(initial: UserSettings) {
        if (window == null) {
            window = CaptionOverlayView(context).also { it.attach() }
            context.registerComponentCallbacks(configCallbacks)
        }
        updateSettings(initial)
    }

    fun updateSettings(value: UserSettings) {
        window?.applyStyle(value.fontSizeSp, value.backgroundAlpha)
    }

    /** The window has one pane; the service already sends the right line as output. */
    @Suppress("UNUSED_PARAMETER")
    fun setSameLanguageMode(enabled: Boolean) = Unit

    @Suppress("UNUSED_PARAMETER")
    fun updateTranscripts(input: String?, output: String?) {
        if (output != null) window?.setCaption(output)
    }

    fun hide() {
        val current = window ?: return
        context.unregisterComponentCallbacks(configCallbacks)
        runCatching { current.detach() }
        window = null
    }
}
