package com.example.image_text_edit.meme_editor.presention

import androidx.compose.material3.Text
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.unit.IntSize
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.image_text_edit.core.presention.MemeTemplate
import com.example.image_text_edit.meme_editor.domain.MemeExporter
import com.example.image_text_edit.meme_editor.domain.SaveToStorageStrategy
import com.example.image_text_edit.meme_editor.presention.util.PlatformShareSheet
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.getDrawableResourceBytes
import org.jetbrains.compose.resources.getSystemResourceEnvironment
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

class MemeEditorViewModel(
    private val memeExporter: MemeExporter,
    private val storageStrategy: SaveToStorageStrategy,
    private val shareSheet: PlatformShareSheet
) : ViewModel() {

    private var hasLoadedInitialData = false

    private val _state = MutableStateFlow(MemeEditorState())
    val state = _state
        .onStart {
            if (!hasLoadedInitialData) {
                hasLoadedInitialData = true
            }

        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(
                stopTimeoutMillis = 5000
                /*collector gaya
                5 sec wait karo
                fir stop karo*/
            ),
            initialValue = MemeEditorState()
        )


    fun onAction(action: MemeEditorAction) {
        when (action) {
            MemeEditorAction.OnAddTextClick -> addText()
            MemeEditorAction.OnConfirmLeaveWithoutSaving -> confirmLeave()
            is MemeEditorAction.OnContainerSize -> updateContainerSize(action.size)
            is MemeEditorAction.OnDeleteMemeTextChange -> deleteMemeText(action.id)
            MemeEditorAction.OnDismissLeaveWithoutSaving -> dismissLeaveConfirmDialog()
            is MemeEditorAction.OnEditMemeText -> editMemeText(action.id)
            MemeEditorAction.OnGoBackClick -> attemptToGoBack()
            is MemeEditorAction.OnMemeTextChange -> updateMemeText(action.id, action.text)
            is MemeEditorAction.OnMemeTextTransformChange -> transFormMemeText(
                id = action.id,
                scale = action.scale,
                rotation = action.rotation,
                offSet = action.offSet
            )

            is MemeEditorAction.OnSaveMemeClick -> saveMeme(action.memeTemplate)
            is MemeEditorAction.OnSelectMemeText -> selectMemeText(action.id)
            MemeEditorAction.OnTapOutSideSelectedText -> unSelectMemText()
        }
    }

    private fun saveMeme(memeTemplate: MemeTemplate) {
        viewModelScope.launch {
            memeExporter
                .exportMeme(
                    backgroundImageBytes = getDrawableResourceBytes(
                        environment = getSystemResourceEnvironment(),
                        resource = memeTemplate.drawable
                    ),
                    memeTexts = state.value.memeText,
                    templateSize = state.value.templateSize,
                    saveToStorageStrategy = storageStrategy
                )
                .onSuccess {
                    shareSheet.shareFile(it)
                }
                .onFailure {
                    it.printStackTrace()
                }
        }
    }

    private fun dismissLeaveConfirmDialog() {
        _state.update {
            it.copy(
                isLeavingWithoutSaving = false
            )
        }
    }

    private fun confirmLeave() {
        _state.update {
            it.copy(
                hasLeftEditor = true
            )
        }
    }

    private fun attemptToGoBack() {

        if (state.value.memeText.isEmpty()) {

            _state.update {
                it.copy(
                    hasLeftEditor = true
                )
            }

        } else {
            _state.update {
                it.copy(
                    isLeavingWithoutSaving = true
                )
            }
        }
    }

    private fun transFormMemeText(
        id: String,
        scale: Float,
        rotation: Float,
        offSet: Offset
    ) {

        _state.update {
            val (width, height) = it.templateSize
            it.copy(
                memeText = it.memeText.map { memeText ->
                    if (memeText.id == id) {
                        memeText.copy(
                            offsetRationX = offSet.x / width,
                            offsetRationY = offSet.y / height,
                            scale = scale,
                            rotation = rotation
                        )
                    } else memeText


                }
            )
        }
    }

    private fun unSelectMemText() {
        _state.update {
            it.copy(
                textBoxInteractionState = TextBoxInteractionState.None
            )

        }

    }

    @OptIn(ExperimentalUuidApi::class)
    private fun addText() {
        val id = Uuid.random().toString()

      //  val templateSize = state.value.templateSize
        /*val position = if (templateSize != IntSize.Zero) {
            Offset(
                x = templateSize.width * 0.25f,
                y = templateSize.height * 0.25f
            )
        } else {
            Offset(100f, 100f)

        }*/
        val memText = MemeText(
            id = id,
            text = "TAP TO EDIT",
            offsetRationX = 0.25f,//position.x,
            offsetRationY = 0.25f//position.y //
        )

        _state.update {
            it.copy(
                memeText = it.memeText + memText,
                textBoxInteractionState = TextBoxInteractionState.Selected(id)
            )
        }


    }

    private fun deleteMemeText(id: String) {
        _state.update {
            it.copy(
                memeText = it.memeText.filter { memeText ->

                    memeText.id != id

                }
            )

        }
    }

    private fun selectMemeText(id: String) {
        _state.update {
            it.copy(
                textBoxInteractionState = TextBoxInteractionState.Selected(id)
            )

        }
    }

    private fun updateMemeText(id: String, text: String) {

        _state.update {
            it.copy(
                memeText = it.memeText.map { memeText ->
                    if (memeText.id == id) {
                        memeText.copy(text = text)
                    } else memeText
                }
            )

        }
    }

    private fun editMemeText(id: String) {
        _state.update {
            it.copy(
                textBoxInteractionState = TextBoxInteractionState.Editing(id)
            )

        }
    }

    private fun updateContainerSize(size: IntSize) {
        _state.update {
            it.copy(
                templateSize = size
            )
        }
    }

}