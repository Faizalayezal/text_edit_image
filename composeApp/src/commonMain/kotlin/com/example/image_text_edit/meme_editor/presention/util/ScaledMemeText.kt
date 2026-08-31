package com.example.image_text_edit.meme_editor.presention.util

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.unit.Constraints
import com.example.image_text_edit.meme_editor.presention.MemeText

data class ScaledMemeText(
    val text: String,
    val scaledOffset: Offset,
    val scaledFontSizePx: Float,
    val strokeWidth: Float,
    val constraintsWidth: Int,
    val textPaddingX: Float,
    val textPaddingY: Float,
    val rotation: Float,
    val scale: Float,
    val originalText: MemeText

)
