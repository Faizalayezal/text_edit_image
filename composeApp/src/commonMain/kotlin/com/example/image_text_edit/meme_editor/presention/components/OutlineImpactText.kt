package com.example.image_text_edit.meme_editor.presention.components

import androidx.compose.foundation.layout.Box
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.tooling.preview.Preview
import com.example.image_text_edit.core.theme.MemeCreatorTheme
import com.example.image_text_edit.meme_editor.presention.util.rememberFillTextStyle
import com.example.image_text_edit.meme_editor.presention.util.rememberStrokeTextStyle


@Composable
fun OutlineImpactText(
    text: String,
    strokeTextStyle: TextStyle=TextStyle.Default,
    fillTextStyle: TextStyle= TextStyle.Default,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
    ) {
        Text(
            text = text,
            style = strokeTextStyle
        )
        Text(
            text = text,
            style = fillTextStyle
        )

    }
}

@Preview(showBackground = false)
@Composable
fun OutlineImpactTextPreview() {
    MemeCreatorTheme {
        OutlineImpactText(
            text = "hello",
            fillTextStyle = rememberFillTextStyle(),
            strokeTextStyle = rememberStrokeTextStyle()

        )
    }

}