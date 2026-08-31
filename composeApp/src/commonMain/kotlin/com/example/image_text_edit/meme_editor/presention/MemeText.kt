package com.example.image_text_edit.meme_editor.presention

import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp

data class MemeText(
    val id: String,
    val text: String,
    val fontSize: TextUnit = 36.sp,
    val offsetRationX: Float = 0f,
    val offsetRationY: Float = 0f,
    val rotation: Float = 0f,
    val scale: Float = 1f,
)
