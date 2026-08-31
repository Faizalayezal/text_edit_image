package com.example.image_text_edit.meme_editor.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.compose.ui.unit.IntSize
import androidx.core.content.res.ResourcesCompat
import androidx.core.graphics.withTranslation
import coil3.Canvas
import com.example.image_text_edit.R
import com.example.image_text_edit.meme_editor.domain.MemeExporter
import com.example.image_text_edit.meme_editor.domain.SaveToStorageStrategy
import com.example.image_text_edit.meme_editor.presention.MemeText
import com.example.image_text_edit.meme_editor.presention.util.MemeRenderCalculator
import com.example.image_text_edit.meme_editor.presention.util.ScaledMemeText
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import org.jetbrains.compose.resources.Resource
import java.io.File
import java.io.FileOutputStream

@Suppress(names = ["EXPECT_ACTUAL_CLASSIFIERS_ARE_IN_BETA_WARNING"])
actual class PlatformMemeExporter(
    private val context: Context
) : MemeExporter {
    private val memeRenderCalculator = MemeRenderCalculator(
        density = context.resources.displayMetrics.density

    )

    actual override suspend fun exportMeme(
        backgroundImageBytes: ByteArray,
        memeTexts: List<MemeText>,
        templateSize: IntSize,
        saveToStorageStrategy: SaveToStorageStrategy,
        fileName: String
    ) = withContext(Dispatchers.IO) {

        var bitmap: Bitmap? = null
        var outputBitmap: Bitmap? = null

        try {
            bitmap = BitmapFactory.decodeByteArray(
                backgroundImageBytes,
                0,
                backgroundImageBytes.size
            )

            outputBitmap = renderMeme(
                background = bitmap,
                memeText = memeTexts,
                templateSize = templateSize
            )
            val filePath = saveToStorageStrategy.getFilePath(fileName)
            val file = File(filePath)
            FileOutputStream(file).use { out ->
                outputBitmap.compress(
                    Bitmap.CompressFormat.JPEG,
                    90,
                    out
                )
            }

            Result.success(file.absolutePath)

        } catch (e: Exception) {
            coroutineContext.ensureActive()
            Result.failure(e)
        } finally {
            bitmap?.recycle()
            outputBitmap?.recycle()

        }

    }


    private suspend fun renderMeme(
        background: Bitmap,
        memeText: List<MemeText>,
        templateSize: IntSize
    ): Bitmap = withContext(Dispatchers.Default) {

        val output = background.copy(
            Bitmap.Config.ARGB_8888,
            true
        )
        val canvas = coil3.Canvas(output)

        val scaleFactors = memeRenderCalculator.calculateScaleFactors(
            bitmapWidth = background.width,
            bitmapHeight = background.height,
            templateSize = templateSize
        )

        val scaledMemeTexts = memeText.map { memeText ->
            memeRenderCalculator.calculateScaledMemeText(
                memeText = memeText,
                scaleFactors = scaleFactors,
                templateSize = templateSize


            )
        }

        scaledMemeTexts.forEach { scaledMemeText ->

            drawText(canvas, scaledMemeText)

        }

        output

    }

    private fun drawText(canvas: Canvas, memeText: ScaledMemeText) {

        val impactTypeface = ResourcesCompat.getFont(
            context,
            R.font.impact

        ) ?: Typeface.DEFAULT_BOLD

        val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = memeText.strokeWidth
            textSize = memeText.scaledFontSizePx
            typeface = impactTypeface
            color = Color.BLACK
        }

        val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.FILL
            strokeWidth = memeText.strokeWidth
            textSize = memeText.scaledFontSizePx
            typeface = impactTypeface
            color = Color.WHITE
        }

        val strokeLayout = StaticLayout.Builder.obtain(
            memeText.text,
            0,
            memeText.text.length,
            TextPaint(strokePaint),
            memeText.constraintsWidth
        )
            .setAlignment(Layout.Alignment.ALIGN_CENTER)
            .setIncludePad(false)
            .build()

        val fillLayout = StaticLayout.Builder.obtain(
            memeText.text,
            0,
            memeText.text.length,
            TextPaint(fillPaint),
            memeText.constraintsWidth
        )
            .setAlignment(Layout.Alignment.ALIGN_CENTER)
            .setIncludePad(false)
            .build()

        val textHeight = strokeLayout.height.toFloat()

        val textWidth = (0 until strokeLayout.lineCount)
            .maxOfOrNull { strokeLayout.getLineWidth(it) }
            ?: 0f

        val boxWidth = textWidth + memeText.textPaddingX * 2
        val boxHeight = textHeight + memeText.textPaddingY * 2

        val centerX = memeText.scaledOffset.x + boxWidth / 2f
        val centerY = memeText.scaledOffset.y + boxHeight / 2f

        canvas.withTranslation(centerX, centerY) {
            scale(memeText.scale, memeText.scale)
            rotate(memeText.rotation)

            val textCenteringOffset = (memeText.constraintsWidth - textWidth) / 2f
            translate(
                -boxWidth / 2f + memeText.textPaddingX - textCenteringOffset,
                -boxHeight / 2f + memeText.textPaddingY
            )

            strokeLayout.draw(this)
            fillLayout.draw(this)
        }


    }

}