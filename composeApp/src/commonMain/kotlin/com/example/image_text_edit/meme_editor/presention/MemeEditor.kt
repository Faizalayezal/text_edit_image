package com.example.image_text_edit.meme_editor.presention

import androidx.compose.foundation.Image
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.backhandler.BackHandler
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.image_text_edit.core.presention.MemeTemplate
import com.example.image_text_edit.core.theme.MemeCreatorTheme
import com.example.image_text_edit.meme_editor.presention.components.BottomBar
import com.example.image_text_edit.meme_editor.presention.components.ConfirmationDialog
import com.example.image_text_edit.meme_editor.presention.components.ConfirmationDialogConfig
import com.example.image_text_edit.meme_editor.presention.components.DraggableContainer
import com.example.image_text_edit.meme_editor.presention.components.MemeTextBox
import image_text_edit.composeapp.generated.resources.Res
import image_text_edit.composeapp.generated.resources.cancel
import image_text_edit.composeapp.generated.resources.compose_multiplatform
import image_text_edit.composeapp.generated.resources.leave
import image_text_edit.composeapp.generated.resources.leave_editor_message
import image_text_edit.composeapp.generated.resources.leave_editor_title
import image_text_edit.composeapp.generated.resources.meme_template_01
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun MemeEditorRoot(
    template: MemeTemplate,
    onBackClick: () -> Unit,
    viewModel: MemeEditorViewModel = koinViewModel()
) {

    val state by viewModel.state.collectAsStateWithLifecycle()
    LaunchedEffect(state.hasLeftEditor) {

        if (state.hasLeftEditor) {

            onBackClick()
        }
    }

    MemeEditorScreen(
        template = template,
        state = state,
        onAction = viewModel::onAction

    )
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun MemeEditorScreen(
    template: MemeTemplate,
    state: MemeEditorState,
    onAction: (MemeEditorAction) -> Unit
) {

    BackHandler(enabled = !state.isLeavingWithoutSaving) {


        onAction(MemeEditorAction.OnGoBackClick)
    }
    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                detectTapGestures {
                    onAction(MemeEditorAction.OnTapOutSideSelectedText)
                }
            },
        bottomBar = {
            BottomBar(
                onSaveClick = {
                    onAction(MemeEditorAction.OnSaveMemeClick(template))

                },
                onAddTextClick = {
                    onAction(MemeEditorAction.OnAddTextClick)

                }
            )
        }
    ) { innerPadding ->

        Box(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Box {

                Image(
                    painter = painterResource(template.drawable),
                    contentDescription = null,
                    modifier = Modifier.fillMaxWidth().onSizeChanged {
                        onAction(MemeEditorAction.OnContainerSize(it))
                    },
                    contentScale = ContentScale.FillWidth
                )
                DraggableContainer(
                    children = state.memeText,
                    textBoxInteractionState = state.textBoxInteractionState,
                    onChildTransformChange = { id, offset, rotation, scale ->
                        onAction(
                            MemeEditorAction.OnMemeTextTransformChange(
                                id,
                                offset,
                                rotation,
                                scale
                            )
                        )
                    },
                    onChildClick = { id ->
                        onAction(MemeEditorAction.OnSelectMemeText(id))
                    },
                    onChildDoubleClick = { id ->
                        onAction(MemeEditorAction.OnEditMemeText(id))
                    },
                    onChildTextChange = { id, text ->
                        onAction(MemeEditorAction.OnMemeTextChange(id, text))
                    },
                    onChildDeleteClick = { id ->
                        onAction(MemeEditorAction.OnDeleteMemeTextChange(id))
                    },
                    modifier = Modifier.matchParentSize()
                )
            }

            IconButton(
                onClick = {

                    onAction(MemeEditorAction.OnGoBackClick)
                },
                modifier = Modifier.align(Alignment.TopStart)

            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back"
                )
            }


        }
    }
    if (state.isLeavingWithoutSaving) {
        ConfirmationDialog(
            config = ConfirmationDialogConfig(
                title = stringResource(Res.string.leave_editor_title),
                message = stringResource(Res.string.leave_editor_message),
                confirmButtonText = stringResource(Res.string.leave),
                cancelButtonText = stringResource(Res.string.cancel),
                confirmButtonColor = MaterialTheme.colorScheme.secondary

            ),
            onDismiss = {
                onAction(MemeEditorAction.OnDismissLeaveWithoutSaving)

            },
            onConfirm = {

                onAction(MemeEditorAction.OnConfirmLeaveWithoutSaving)
            },
        )
    }


}

@Composable
@Preview
private fun Preview() {

    MemeCreatorTheme {
        MemeEditorScreen(
            template = MemeTemplate(
                id = "meme tem",
                drawable = Res.drawable.meme_template_01
            ),
            state = MemeEditorState(),
            onAction = {}
        )
    }
}