package com.example.image_text_edit.meme_editor.presention

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.image_text_edit.core.presention.MemeTemplate
import com.example.image_text_edit.core.theme.MemeCreatorTheme
import image_text_edit.composeapp.generated.resources.Res
import image_text_edit.composeapp.generated.resources.compose_multiplatform
import image_text_edit.composeapp.generated.resources.meme_template_01
import org.jetbrains.compose.resources.painterResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun MemeEditorRoot(
    templete: MemeTemplate,
    viewModel: MemeEditorViewModel = koinViewModel()
) {

    val state by viewModel.state.collectAsStateWithLifecycle()

    MemeEditorScreen(
        templete = templete,
        state = state,
        onAction = viewModel::onAction
    )
}

@Composable
fun MemeEditorScreen(
    templete: MemeTemplate,
    state: MemeEditorState,
    onAction: (MemeEditorAction) -> Unit
) {

    Box(
        modifier = Modifier
            .fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(templete.drawable),
            contentDescription = null,
            modifier = Modifier.fillMaxWidth(),
            contentScale = ContentScale.FillWidth
        )

    }


}

@Composable
@Preview
private fun Preview() {

    MemeCreatorTheme {
        MemeEditorScreen(
            templete = MemeTemplate(
                id = "meme tem",
                drawable = Res.drawable.meme_template_01
            ),
            state = MemeEditorState(),
            onAction = {}
        )
    }
}