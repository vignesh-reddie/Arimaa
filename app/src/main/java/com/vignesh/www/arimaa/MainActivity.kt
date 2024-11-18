package com.vignesh.www.arimaa

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.core.app.NotificationCompat.Style

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            Arimaa()//create an instance of arimaa board
        }
    }
}

@Preview(showBackground = true)
@Composable
fun Arimaa() {
    var width by remember { mutableStateOf(0.0f) }
    var height by remember { mutableStateOf(0.0f) }
    var cell_width by remember { mutableStateOf(0.0f) }
    var cell_height by remember { mutableStateOf(0.0f) }
    val rabbit_bitmap = ImageBitmap.imageResource(id = R.drawable.rabbit)
    val cat_bitmap = ImageBitmap.imageResource(id = R.drawable.cat)
    val dog_bitmap = ImageBitmap.imageResource(id = R.drawable.dog)
    val horse_bitmap = ImageBitmap.imageResource(id = R.drawable.horse)
    val camel_bitmap = ImageBitmap.imageResource(id = R.drawable.camel)
    val elephant_bitmap = ImageBitmap.imageResource(id = R.drawable.elephant)
    Canvas(modifier = Modifier.aspectRatio(1.0f)) {
        width = size.width
        height = size.height

        cell_width = width / 8.0f
        cell_height = height / 8.0f
        drawRect(color = Color.Black, size = Size(width, height))

        //draw each horizontal divider line
        for (i in 1 until 8) {
            withTransform({
                translate(i * cell_width, 0.0f)
            }) {
                drawLine(
                    color = Color.White,
                    start = Offset(0.0f, 0.0f),
                    end = Offset(0.0f, height)
                )
            }
        }
        //draw each vertical divider line
        for (i in 1 until 8) {
            withTransform({
                translate(0.0f, i * cell_height)
            }) {
                drawLine(color = Color.White, start = Offset(0.0f, 0.0f), end = Offset(width, 0.0f))
            }
        }

        //draw trap
        for (i in 1 until 8) {
            for (j in 1 until 8) {
                if (i == 2 && j == 2 || i == 2 && j == 5 || i == 5 && j == 5 || i == 5 && j == 2)
                    drawRect(
                        color = Color.Red,
                        topLeft = Offset(i * cell_width, j * cell_height),
                        size = Size(cell_width, cell_height)
                    )
            }
        }

        //draw pieces
        for (i in 0 until 8) {
            for (j in 0 until 8) {
                //draw rabbits
                if (j == 0 || j==7)
                    drawImage(rabbit_bitmap, dstSize = IntSize(width = cell_width.toInt(), height = cell_height.toInt()), dstOffset = IntOffset(i * cell_width.toInt(), j * cell_height.toInt()))
                if (j == 1 && i == 0 || j == 6 && i == 0)
                    drawImage(cat_bitmap, dstSize = IntSize(width = cell_width.toInt(), height = cell_height.toInt()), dstOffset = IntOffset(i * cell_width.toInt(), j * cell_height.toInt()))
                if (j == 1 && i == 1 || j == 6 && i == 1)
                    drawImage(dog_bitmap, dstSize = IntSize(width = cell_width.toInt(), height = cell_height.toInt()), dstOffset = IntOffset(i * cell_width.toInt(), j * cell_height.toInt()))
                if (j == 1 && i == 2 || j == 6 && i == 2)
                    drawImage(horse_bitmap, dstSize = IntSize(width = cell_width.toInt(), height = cell_height.toInt()), dstOffset = IntOffset(i * cell_width.toInt(), j * cell_height.toInt()))
                if (j == 1 && i == 3 || j == 6 && i == 3)
                    drawImage(camel_bitmap, dstSize = IntSize(width = cell_width.toInt(), height = cell_height.toInt()), dstOffset = IntOffset(i * cell_width.toInt(), j * cell_height.toInt()))
                if (j == 1 && i == 4 || j == 6 && i == 4)
                    drawImage(elephant_bitmap, dstSize = IntSize(width = cell_width.toInt(), height = cell_height.toInt()), dstOffset = IntOffset(i * cell_width.toInt(), j * cell_height.toInt()))
                if (j == 1 && i == 5 || j == 6 && i == 5)
                    drawImage(horse_bitmap, dstSize = IntSize(width = cell_width.toInt(), height = cell_height.toInt()), dstOffset = IntOffset(i * cell_width.toInt(), j * cell_height.toInt()))
                if (j == 1 && i == 6 || j == 6 && i == 6)
                    drawImage(dog_bitmap, dstSize = IntSize(width = cell_width.toInt(), height = cell_height.toInt()), dstOffset = IntOffset(i * cell_width.toInt(), j * cell_height.toInt()))
                if (j == 1 && i == 7 || j == 6 && i == 7)
                    drawImage(cat_bitmap, dstSize = IntSize(width = cell_width.toInt(), height = cell_height.toInt()), dstOffset = IntOffset(i * cell_width.toInt(), j * cell_height.toInt()))
            }
        }
    }
}