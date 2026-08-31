package com.example.image_text_edit.meme_editor.domain

//sendBox
interface SaveToStorageStrategy {

    fun getFilePath(fileName: String):String
}