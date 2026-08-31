package com.example.image_text_edit.meme_editor.data

import com.example.image_text_edit.meme_editor.domain.SaveToStorageStrategy

expect class CacheStorageStrategy: SaveToStorageStrategy {
    override fun getFilePath(fileName: String): String
}