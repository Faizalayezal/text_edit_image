package com.example.image_text_edit

import android.app.Application
import com.example.image_text_edit.di.initKoin
import org.koin.android.ext.koin.androidContext


class MemeCreatorApplication : Application() {

    override fun onCreate() {
        super.onCreate()

        initKoin {
            androidContext(this@MemeCreatorApplication)
        }

    }
}