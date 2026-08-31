package com.example.image_text_edit.di

import com.example.image_text_edit.meme_editor.data.CacheStorageStrategy
import com.example.image_text_edit.meme_editor.data.PlatformMemeExporter
import com.example.image_text_edit.meme_editor.domain.MemeExporter
import com.example.image_text_edit.meme_editor.domain.SaveToStorageStrategy
import com.example.image_text_edit.meme_editor.presention.util.PlatformShareSheet
import org.koin.core.module.Module
import org.koin.core.module.dsl.factoryOf
import org.koin.dsl.bind
import org.koin.dsl.module

actual val platformAppModule = module {
    factoryOf(::PlatformMemeExporter) bind MemeExporter::class
    factoryOf(::CacheStorageStrategy) bind SaveToStorageStrategy::class
    factoryOf(::PlatformShareSheet)
}