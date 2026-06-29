package com.example.image_text_edit.di

import com.example.image_text_edit.meme_editor.presention.MemeEditorViewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val appModule = module {
    viewModelOf(::MemeEditorViewModel)
}