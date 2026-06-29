package com.example.image_text_edit.meme_editor.presention

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.unit.IntSize
import com.example.image_text_edit.core.presention.MemeTemplate

sealed interface MemeEditorAction {

    data object OnGoBackClick : MemeEditorAction
    data object OnConfirmLeaveWithoutSaving : MemeEditorAction
    data object OnDismissLeaveWithoutSaving : MemeEditorAction

    data class OnSaveMemeClick(val memeTemplate: MemeTemplate) : MemeEditorAction
    data object OnTapOutSideSelectedText : MemeEditorAction

    data object OnAddTextClick : MemeEditorAction
    data class OnSelectMemeText(val id: String) : MemeEditorAction
    data class OnEditMemeText(val id: String) : MemeEditorAction
    data class OnMemeTextChange(val id: String, val t3ext: String) : MemeEditorAction
    data class OnDeleteMemeTextChange(val id: String) : MemeEditorAction


    data class OnMemeTextTransformChange(
        val id: String,
        val offSet: Offset,
        val rotation: Float,
        val scale: Float
    ) : MemeEditorAction

    data class OnContainerSize(val size: IntSize) : MemeEditorAction

}

/*| data object      | data class           |
| ---------------- | -------------------- |
| Singleton        | Multiple instances   |
| No data          | Holds data           |
| Memory efficient | New object banta hai |
| Event only       | Event + payload      |*/
