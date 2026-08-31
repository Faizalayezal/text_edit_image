package com.example.image_text_edit.meme_editor.presention.util

import androidx.compose.ui.unit.TextUnit
import platform.UIKit.UIScene
import platform.UIKit.UIScreen

actual fun TextUnit.toPx(): Float {
    return this.value * UIScreen.mainScreen.scale.toFloat()
}