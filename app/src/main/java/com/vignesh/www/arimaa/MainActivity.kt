package com.vignesh.www.arimaa

import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.material3.Button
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
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import kotlin.math.floor

class MainActivity : ComponentActivity() {
    var array = mutableListOf<MutableList<Int>>()
    var player = mutableStateOf(1)
    var error = mutableStateOf("")
    var board_history = mutableListOf<String>()//to store board history
    var selected_piece = mutableStateOf("")
    var old_x = mutableStateOf(-1)
    var old_y = mutableStateOf(-1)
    private var refresh = mutableStateOf(false)
    var pieces = mutableMapOf<String, String>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            Column {
                //create an instance of arimaa board
                Arimaa(game_state = array) { y, x ->
                    print("tap")
                    val piece = pieces["$x:$y"]
                    Log.d("TapGesture", "Tapped on cell on $piece at $x, $y")
                    if (!piece.isNullOrEmpty()){
                        old_x.value = x
                        old_y.value = y
                        selected_piece.value = piece.toString()
                    }
                    else if (old_x.value != -1)
                        movePiece(selected_piece.value, x, y)
                    
                    //to refresh canvas
                    refresh.value = true
                    refresh.value = false
                }
                Text(text = error.value)
                Button(onClick = { changePlayer() }) {
                    Text(text = "Finish")
                }
                Button(onClick = { resetMove() }) {
                    Text(text = "Reset Move")
                }
            }
        }
        addPieces()
    }

    private fun addPieces() {
        //add gold pieces
        pieces["0:0"] = "RG"
        pieces["0:1"] = "RG"
        pieces["0:2"] = "RG"
        pieces["0:3"] = "RG"
        pieces["0:4"] = "RG"
        pieces["0:5"] = "RG"
        pieces["0:6"] = "RG"
        pieces["0:7"] = "RG"
        pieces["1:0"] = "cG"
        pieces["1:1"] = "DG"
        pieces["1:2"] = "HG"
        pieces["1:3"] = "CG"
        pieces["1:4"] = "EG"
        pieces["1:5"] = "HG"
        pieces["1:6"] = "DG"
        pieces["1:7"] = "cG"

        //for silver
        pieces["7:0"] = "RS"
        pieces["7:1"] = "RS"
        pieces["7:2"] = "RS"
        pieces["7:3"] = "RS"
        pieces["7:4"] = "RS"
        pieces["7:5"] = "RS"
        pieces["7:6"] = "RS"
        pieces["7:7"] = "RS"
        pieces["6:0"] = "cS"
        pieces["6:1"] = "DS"
        pieces["6:2"] = "HS"
        pieces["6:3"] = "CS"
        pieces["6:4"] = "ES"
        pieces["6:5"] = "HS"
        pieces["6:6"] = "DS"
        pieces["6:7"] = "cS"
    }

    private fun movePiece(piece: String, x: Int, y: Int) {
        if ((((old_x.value == x - 1 && piece != "RS") || (old_x.value == x + 1 && piece != "RG")) && old_y.value == y) || ((old_y.value == y + 1 || old_y.value == y - 1) && old_x.value == x)) {
            pieces["$x:$y"] = piece
            pieces["${old_x.value}:${old_y.value}"] = ""
            old_x.value = -1
            old_x.value = -1
            error.value = ""
        }
        else error.value = "Can move only one step and rabbit cannot move backward"
    }


    @Composable
    fun Arimaa(
        game_state: MutableList<MutableList<Int>>,
        onAttemptMove: (x: Int, y: Int) -> Unit
    ) {
        var width by remember { mutableStateOf(0.0f) }
        var height by remember { mutableStateOf(0.0f) }
        var cell_width by remember { mutableStateOf(0.0f) }
        var cell_height by remember { mutableStateOf(0.0f) }
        val rabbit_gold_bitmap = ImageBitmap.imageResource(id = R.drawable.rabbit_gold)
        val cat_gold_bitmap = ImageBitmap.imageResource(id = R.drawable.cat_gold)
        val dog_gold_bitmap = ImageBitmap.imageResource(id = R.drawable.dog_gold)
        val horse_gold_bitmap = ImageBitmap.imageResource(id = R.drawable.horse_gold)
        val camel_gold_bitmap = ImageBitmap.imageResource(id = R.drawable.camel_gold)
        val elephant_gold_bitmap = ImageBitmap.imageResource(id = R.drawable.elephant_gold)
        val rabbit_silver_bitmap = ImageBitmap.imageResource(id = R.drawable.rabbit_silver)
        val cat_silver_bitmap = ImageBitmap.imageResource(id = R.drawable.cat_silver)
        val dog_silver_bitmap = ImageBitmap.imageResource(id = R.drawable.dog_silver)
        val horse_silver_bitmap = ImageBitmap.imageResource(id = R.drawable.horse_silver)
        val camel_silver_bitmap = ImageBitmap.imageResource(id = R.drawable.camel_silver)
        val elephant_silver_bitmap = ImageBitmap.imageResource(id = R.drawable.elephant_silver)

        Canvas(modifier = Modifier
            .aspectRatio(1.0f)
            .pointerInput(key1 = Unit) {
                detectTapGestures(
                    onTap = {
                        var cell_x = floor(it.x / cell_width).toInt()
                        var cell_y = floor(it.y / cell_height).toInt()
                        onAttemptMove(cell_x, cell_y)
                    }
                )
            }
        ) {
            if (refresh.value)
                Log.i("canvas", "refreshing")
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
                    drawLine(
                        color = Color.White,
                        start = Offset(0.0f, 0.0f),
                        end = Offset(width, 0.0f)
                    )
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

            for (piece in pieces){
                val j = piece.key.split(":")[0].toInt()
                val i = piece.key.split(":")[1].toInt()
                val value = piece.value
                if (value == "RG")
                    drawImage(
                        rabbit_gold_bitmap,
                        dstSize = IntSize(
                            width = cell_width.toInt(),
                            height = cell_height.toInt()
                        ),
                        dstOffset = IntOffset(i * cell_width.toInt(), j * cell_height.toInt())
                    )
                else if (value == "cG")
                    drawImage(
                        cat_gold_bitmap,
                        dstSize = IntSize(
                            width = cell_width.toInt(),
                            height = cell_height.toInt()
                        ),
                        dstOffset = IntOffset(i * cell_width.toInt(), j * cell_height.toInt())
                    )
                else if (value == "DG")
                    drawImage(
                        dog_gold_bitmap,
                        dstSize = IntSize(
                            width = cell_width.toInt(),
                            height = cell_height.toInt()
                        ),
                        dstOffset = IntOffset(i * cell_width.toInt(), j * cell_height.toInt())
                    )
                else if (value == "HG")
                    drawImage(
                        horse_gold_bitmap,
                        dstSize = IntSize(
                            width = cell_width.toInt(),
                            height = cell_height.toInt()
                        ),
                        dstOffset = IntOffset(i * cell_width.toInt(), j * cell_height.toInt())
                    )
                else if (value == "CG")
                    drawImage(
                        camel_gold_bitmap,
                        dstSize = IntSize(
                            width = cell_width.toInt(),
                            height = cell_height.toInt()
                        ),
                        dstOffset = IntOffset(i * cell_width.toInt(), j * cell_height.toInt())
                    )
                else if (value == "EG")
                    drawImage(
                        elephant_gold_bitmap,
                        dstSize = IntSize(
                            width = cell_width.toInt(),
                            height = cell_height.toInt()
                        ),
                        dstOffset = IntOffset(i * cell_width.toInt(), j * cell_height.toInt())
                    )
                else
                    if (value == "RS")
                        drawImage(
                            rabbit_silver_bitmap,
                            dstSize = IntSize(
                                width = cell_width.toInt(),
                                height = cell_height.toInt()
                            ),
                            dstOffset = IntOffset(i * cell_width.toInt(), j * cell_height.toInt())
                        )
                    else if (value == "cS")
                        drawImage(
                            cat_silver_bitmap,
                            dstSize = IntSize(
                                width = cell_width.toInt(),
                                height = cell_height.toInt()
                            ),
                            dstOffset = IntOffset(i * cell_width.toInt(), j * cell_height.toInt())
                        )
                    else if (value == "DS")
                        drawImage(
                            dog_silver_bitmap,
                            dstSize = IntSize(
                                width = cell_width.toInt(),
                                height = cell_height.toInt()
                            ),
                            dstOffset = IntOffset(i * cell_width.toInt(), j * cell_height.toInt())
                        )
                    else if (value == "HS")
                        drawImage(
                            horse_silver_bitmap,
                            dstSize = IntSize(
                                width = cell_width.toInt(),
                                height = cell_height.toInt()
                            ),
                            dstOffset = IntOffset(i * cell_width.toInt(), j * cell_height.toInt())
                        )
                    else if (value == "CS")
                        drawImage(
                            camel_silver_bitmap,
                            dstSize = IntSize(
                                width = cell_width.toInt(),
                                height = cell_height.toInt()
                            ),
                            dstOffset = IntOffset(i * cell_width.toInt(), j * cell_height.toInt())
                        )
                    else if (value == "ES")
                        drawImage(
                            elephant_silver_bitmap,
                            dstSize = IntSize(
                                width = cell_width.toInt(),
                                height = cell_height.toInt()
                            ),
                            dstOffset = IntOffset(i * cell_width.toInt(), j * cell_height.toInt())
                        )
            }

            //draw pieces
            /*for (i in 0 until 8) {
                for (j in 0 until 8) {
                    //draw rabbits
                    if (j == 0 || j == 7)
                        drawImage(
                            rabbit_bitmap,
                            dstSize = IntSize(
                                width = cell_width.toInt(),
                                height = cell_height.toInt()
                            ),
                            dstOffset = IntOffset(i * cell_width.toInt(), j * cell_height.toInt())
                        )
                    if (j == 1 && i == 0 || j == 6 && i == 0)
                        drawImage(
                            cat_bitmap,
                            dstSize = IntSize(
                                width = cell_width.toInt(),
                                height = cell_height.toInt()
                            ),
                            dstOffset = IntOffset(i * cell_width.toInt(), j * cell_height.toInt())
                        )
                    if (j == 1 && i == 1 || j == 6 && i == 1)
                        drawImage(
                            dog_bitmap,
                            dstSize = IntSize(
                                width = cell_width.toInt(),
                                height = cell_height.toInt()
                            ),
                            dstOffset = IntOffset(i * cell_width.toInt(), j * cell_height.toInt())
                        )
                    if (j == 1 && i == 2 || j == 6 && i == 2)
                        drawImage(
                            horse_bitmap,
                            dstSize = IntSize(
                                width = cell_width.toInt(),
                                height = cell_height.toInt()
                            ),
                            dstOffset = IntOffset(i * cell_width.toInt(), j * cell_height.toInt())
                        )
                    if (j == 1 && i == 3 || j == 6 && i == 3)
                        drawImage(
                            camel_bitmap,
                            dstSize = IntSize(
                                width = cell_width.toInt(),
                                height = cell_height.toInt()
                            ),
                            dstOffset = IntOffset(i * cell_width.toInt(), j * cell_height.toInt())
                        )
                    if (j == 1 && i == 4 || j == 6 && i == 4)
                        drawImage(
                            elephant_bitmap,
                            dstSize = IntSize(
                                width = cell_width.toInt(),
                                height = cell_height.toInt()
                            ),
                            dstOffset = IntOffset(i * cell_width.toInt(), j * cell_height.toInt())
                        )
                    if (j == 1 && i == 5 || j == 6 && i == 5)
                        drawImage(
                            horse_bitmap,
                            dstSize = IntSize(
                                width = cell_width.toInt(),
                                height = cell_height.toInt()
                            ),
                            dstOffset = IntOffset(i * cell_width.toInt(), j * cell_height.toInt())
                        )
                    if (j == 1 && i == 6 || j == 6 && i == 6)
                        drawImage(
                            dog_bitmap,
                            dstSize = IntSize(
                                width = cell_width.toInt(),
                                height = cell_height.toInt()
                            ),
                            dstOffset = IntOffset(i * cell_width.toInt(), j * cell_height.toInt())
                        )
                    if (j == 1 && i == 7 || j == 6 && i == 7)
                        drawImage(
                            cat_bitmap,
                            dstSize = IntSize(
                                width = cell_width.toInt(),
                                height = cell_height.toInt()
                            ),
                            dstOffset = IntOffset(i * cell_width.toInt(), j * cell_height.toInt())
                        )
                }
            }
             */
        }
    }

    private fun getPiece(cellX: Int, cellY: Int): String? {
        val piece = pieces["$cellX:$cellY"]
        return piece
    }

    fun resetMove() {

    }

    fun changePlayer() {

    }
}
