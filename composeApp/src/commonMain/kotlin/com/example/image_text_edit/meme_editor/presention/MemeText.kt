package com.example.image_text_edit.meme_editor.presention

data class MemeText(
    val id: String,
    val text: String,
    val fontSize: Float = 36f,
    val offsetRationX: Float = 0f,
    val offsetRationY: Float = 0f,
    val rotation: Float = 0f,
    val scale: Float = 1f,
)
