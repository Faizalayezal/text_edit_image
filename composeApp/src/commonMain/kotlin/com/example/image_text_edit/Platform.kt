package com.example.image_text_edit

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform