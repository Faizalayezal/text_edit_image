package com.example.image_text_edit

import androidx.compose.runtime.*
import androidx.compose.ui.tooling.preview.Preview
import com.example.image_text_edit.core.presention.NavigationRoot
import com.example.image_text_edit.core.theme.MemeCreatorTheme

@Composable
@Preview
fun App() {
    MemeCreatorTheme {
        NavigationRoot()

    }
}