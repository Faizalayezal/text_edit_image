package com.example.image_text_edit.meme_editor.presention.components

import androidx.compose.foundation.gestures.rememberTransformableState
import androidx.compose.foundation.gestures.transformable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import com.example.image_text_edit.meme_editor.presention.MemeText
import com.example.image_text_edit.meme_editor.presention.TextBoxInteractionState
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun DraggableContainer(
    children: List<MemeText>,
    textBoxInteractionState: TextBoxInteractionState,
    onChildTransformChange: (id: String, offset: Offset, rotation: Float, scale: Float) -> Unit,
    onChildClick: (String) -> Unit,
    onChildDoubleClick: (String) -> Unit,
    onChildTextChange: (id: String, text: String) -> Unit,
    onChildDeleteClick: (String) -> Unit,
    modifier: Modifier = Modifier,
) {

    val density = LocalDensity.current

    BoxWithConstraints(modifier) {
        val parentWidth = constraints.maxWidth
        val parentHeight = constraints.maxHeight

        children.forEach { child ->
            var childWidth by remember(child.id) {
                mutableStateOf(0)

            }
            var childHeight by remember(child.id) {
                mutableStateOf(0)

            }
            val transFormableState =
                rememberTransformableState { zoomChange, panChange, rotationChange ->
                    val newRotation = child.rotation + rotationChange

                    val angle = newRotation * PI.toFloat() / 180f
                    val cos = cos(angle)
                    val sin = sin(angle)

                    val rotatedPanX = panChange.x * cos - panChange.y * sin
                    val rotatedPanY = panChange.x * sin + panChange.y * cos

                    val newScale = (child.scale * zoomChange).coerceIn(0.5f, 2f)

                    val scaleWidth = childWidth * child.scale
                    val scaleHeight = childHeight * child.scale

                    val visualWidth = abs(scaleWidth * cos) + abs(scaleHeight * sin)
                    val visualHeight = abs(scaleWidth * sin) + abs(scaleHeight * cos)

                    val scaleOffsetX = (scaleWidth - childWidth) / 2
                    val scaleOffsetY = (scaleHeight - childHeight) / 2

                    val rotationOffsetX = (visualWidth - scaleWidth) / 2
                    val rotationOffsetY = (visualHeight - scaleHeight) / 2

                    val minX = scaleOffsetX + rotationOffsetX
                    val maxX = parentWidth - childWidth - scaleOffsetX - rotationOffsetX

                    val minY = scaleOffsetY + rotationOffsetY
                    val maxY = parentHeight - childHeight - scaleOffsetY - rotationOffsetY


                    val newOffset = Offset(
                        x = (child.offsetRationX * parentWidth + child.scale * rotatedPanX).coerceIn(
                            minimumValue = minOf(minX, maxX),
                            maximumValue = minOf(minX, maxX)
                        ),
                        y = (child.offsetRationY * parentWidth + child.scale * rotatedPanY).coerceIn(
                            minimumValue = minOf(minY, maxY),
                            maximumValue = minOf(minY, maxY)
                        ),
                    )
                    onChildTransformChange(
                        child.id,
                        newOffset,
                        newRotation,
                        newScale
                    )

                }
            Box(
                modifier = Modifier
                    .onSizeChanged {
                        childWidth = it.width
                        childHeight = it.height
                    }
                    .graphicsLayer {
                        translationX = child.offsetRationX * parentWidth
                        translationY = child.offsetRationY * parentHeight
                        rotationZ = child.rotation
                        scaleX = child.scale
                        scaleY = child.scale
                    }
                    .transformable(transFormableState)
            ) {
                MemeTextBox(
                    memeText = child,
                    maxWidth = with(density) {
                        (parentWidth / child.scale).toDp()
                    },
                    maxHeight = with(density) {
                        (parentHeight/ child.scale).toDp()
                    },
                    textBoxInteractionState = textBoxInteractionState,
                    onDoubleClick = {

                        onChildDoubleClick.invoke(child.id)
                    },
                    onClick = {

                        onChildClick.invoke(child.id)
                    },
                    onDeleteClick = {

                        onChildDeleteClick.invoke(child.id)
                    },
                    onTextChange = {
                        onChildTextChange.invoke(child.id, child.text)
                    }
                )
            }

        }

    }
}