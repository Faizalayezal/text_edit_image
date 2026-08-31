package com.example.image_text_edit.meme_editor.presention.util

import android.content.res.Resources
import android.util.TypedValue
import androidx.compose.ui.unit.TextUnit

actual fun TextUnit.toPx(): Float {
    val metrics= Resources.getSystem().displayMetrics
    return TypedValue.applyDimension(
        TypedValue.COMPLEX_UNIT_SP,
        this.value,
        metrics
    )
}