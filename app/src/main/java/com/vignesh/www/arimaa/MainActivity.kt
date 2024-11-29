package com.vignesh.www.arimaa

import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import android.graphics.Paint
import androidx.compose.material3.AlertDialog
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.window.Dialog
import kotlin.math.floor

class MainActivity : ComponentActivity() {
    var player = mutableStateOf("G")
    var error = mutableStateOf("")
    var move_history = mutableStateListOf<String>()//to store board history
    var selected_piece = mutableStateOf("")
    var old_x = mutableStateOf(-1)
    var old_y = mutableStateOf(-1)
    var pull_x = mutableStateOf(-1)
    var pull_y = mutableStateOf(-1)
    private var confirm_pull = mutableStateOf(false)
    private var pull = mutableStateOf(false)
    private var refresh = mutableStateOf(false)
    private var game_ended = mutableStateOf(false)
    var pieces = mutableMapOf<String, String>()
    var board_state = mutableStateOf("")
    var board_history = mutableStateListOf("")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            Column {
                //create an instance of arimaa board
                Arimaa { y, x ->
                    val piece = pieces["$x:$y"]
                    Log.d("TapGesture", "Tapped on cell on $piece at $x, $y")
                    if (!piece.isNullOrEmpty()) {
                        if (!piece.contains(player.value) && !canPush(x, y, piece))
                            error.value = "This is not your piece"
                        else if (isImmobile(x, y, piece) && !canPush(x, y, piece))
                            error.value = "This piece is immobile"
                        else {
                            if (canPull(x, y, piece))//ask user to pull the piece
                                confirm_pull.value = true

                            old_x.value = x
                            old_y.value = y
                            selected_piece.value = piece.toString()
                        }
                    } else if (selected_piece.value != "") {
                        if (move_history.size >= 4)
                            error.value = "Move limit exceeded"
                        else
                            movePiece(x, y)
                    }
                    //to refresh canvas
                    refresh()
                }
                Text(text = error.value)
                Row {
                    if (player.value == "G") {
                        Text(text = "Current Player: Gold   ")
                    } else Text(text = "Current Player: Silver   ")

                    Button(onClick = { changePlayer() }) {
                        Text(text = "Finish Turn")
                    }
                }
                Button(onClick = {
                    if (move_history.size > 0) undoMove()
                }) {
                    Text(text = "Undo Move")
                }

                Button(onClick = { resetGame() }) {
                    Text(text = "Reset Game")
                }
                if (confirm_pull.value)
                    AskToPull()
            }
        }
        addPieces()
    }

    @Composable
    private fun AskToPull() {
        AlertDialog(
            onDismissRequest = {
                confirm_pull.value = false
                pull.value = false
            },

            title = { Text(text = "Alert!!") },
            text = { Text(text = "Do you want to make pull move?") },
            confirmButton = {
                Button(
                    onClick = {
                        confirm_pull.value = false
                        pull.value = true
                    }
                ) {
                    Text(
                        text = "Yes",
                        color = Color.White
                    )
                }
            },
            dismissButton = {
                Button(
                    onClick = {
                        confirm_pull.value = false
                        pull.value = false
                    }
                ) {
                    Text(
                        text = "NO",
                        color = Color.White
                    )
                }
            }
        )
    }

    private fun isImmobile(x: Int, y: Int, piece: String): Boolean {
        val top_piece = pieces["${x-1}:$y"]
        val bottom_piece = pieces["${x+1}:$y"]
        val left_piece = pieces["${x}:${y-1}"]
        val right_piece = pieces["${x}:${y+1}"]
        var immobile = false
        if (top_piece != null) {
            if (top_piece != "" && piece.contains(player.value) && !top_piece.contains(player.value) && top_piece.split(":").get(1).toInt() > piece.split(":")[1].toInt())
                immobile = true
        }
        if (bottom_piece != null) {
            if (bottom_piece != "" && piece.contains(player.value) && !bottom_piece.contains(player.value) && bottom_piece.split(":").get(1).toInt() > piece.split(":")[1].toInt())
                immobile = true
        }
        if (left_piece != null) {
            if (left_piece != "" && piece.contains(player.value) && !left_piece.contains(player.value) && left_piece.split(":").get(1).toInt() > piece.split(":")[1].toInt())
                immobile = true
        }
        if (right_piece != null) {
            if (right_piece != "" && piece.contains(player.value) && !right_piece.contains(player.value) && right_piece.split(":").get(1).toInt() > piece.split(":")[1].toInt())
                immobile = true
        }
        return immobile
    }

    private fun canPull(x: Int, y: Int, piece: String): Boolean {
        val top_piece = pieces["${x-1}:$y"]
        val bottom_piece = pieces["${x+1}:$y"]
        val left_piece = pieces["${x}:${y-1}"]
        val right_piece = pieces["${x}:${y+1}"]
        var pullAvailable = false
        if (top_piece != null) {
            if (top_piece != "" && piece.contains(player.value) && !top_piece.contains(player.value) && top_piece.split(":").get(1).toInt() < piece.split(":")[1].toInt()) {
                pullAvailable = true
                pull_x.value = x-1
                pull_y.value = y
            }
        }
        if (bottom_piece != null) {
            if (bottom_piece != "" && piece.contains(player.value) && !bottom_piece.contains(player.value) && bottom_piece.split(":").get(1).toInt() < piece.split(":")[1].toInt()) {
                pullAvailable = true
                pull_x.value = x+1
                pull_y.value = y
            }
        }
        if (left_piece != null) {
            if (left_piece != "" && piece.contains(player.value) && !left_piece.contains(player.value) && left_piece.split(":").get(1).toInt() < piece.split(":")[1].toInt()) {
                pullAvailable = true
                pull_x.value = x
                pull_y.value = y-1
            }
        }
        if (right_piece != null) {
            if (right_piece != "" && piece.contains(player.value) && !right_piece.contains(player.value) && right_piece.split(":").get(1).toInt() < piece.split(":")[1].toInt()) {
                pullAvailable = true
                pull_x.value = x
                pull_y.value = y+1
            }
        }
        return pullAvailable
    }

    private fun canPush(x: Int, y: Int, piece: String): Boolean {
        val top_piece = pieces["${x-1}:$y"]
        val bottom_piece = pieces["${x+1}:$y"]
        val left_piece = pieces["${x}:${y-1}"]
        val right_piece = pieces["${x}:${y+1}"]
        var push = false
        if (top_piece != null) {
            if (top_piece != "" && !piece.contains(player.value) && top_piece.contains(player.value) && top_piece.split(":").get(1).toInt() > piece.split(":")[1].toInt())
                push = true
        }
        if (bottom_piece != null) {
            if (bottom_piece != "" && !piece.contains(player.value) && bottom_piece.contains(player.value) && bottom_piece.split(":").get(1).toInt() > piece.split(":")[1].toInt())
                push = true
        }
        if (left_piece != null) {
            if (left_piece != "" && !piece.contains(player.value) && left_piece.contains(player.value) && left_piece.split(":").get(1).toInt() > piece.split(":")[1].toInt())
                push = true
        }
        if (right_piece != null) {
            if (right_piece != "" && !piece.contains(player.value) && right_piece.contains(player.value) && right_piece.split(":").get(1).toInt() > piece.split(":")[1].toInt())
                push = true
        }
        return push
    }

    private fun removeTrapPieces() {
        for (i in 0 until 4) {
            var x = -1
            var y = -1
            if (i == 0){
                x = 2
                y =2
            }
            else if (i == 1){
                x = 2
                y = 5
            }
            else if (i == 2){
                x = 5
                y = 5
            }
            else if (i == 3){
                x = 5
                y = 2
            }
            val top_piece = pieces["${x - 1}:$y"]
            val bottom_piece = pieces["${x + 1}:$y"]
            val left_piece = pieces["${x}:${y - 1}"]
            val right_piece = pieces["${x}:${y + 1}"]
            var remove = true
            if (top_piece != null) {
                if (top_piece != "" && top_piece.contains(player.value))
                    remove = false
            }
            if (bottom_piece != null) {
                if (bottom_piece != "" && bottom_piece.contains(player.value))
                    remove = false
            }
            if (left_piece != null) {
                if (left_piece != "" && left_piece.contains(player.value))
                    remove = false
            }
            if (right_piece != null) {
                if (right_piece != "" && right_piece.contains(player.value))
                    remove = false
            }
            if (remove)
                pieces["$x:$y"] = ""//remove piece if no friendly piece found
        }
    }

    fun resetGame(){
        game_ended.value = false
        board_state.value = ""
        board_history.clear()
        player.value = "G"
        error.value = ""
        move_history.clear()
        selected_piece.value = ""
        old_x.value = -1
        old_y.value = -1
        addPieces()
        refresh()
    }

    fun changePlayer() {
        if (!(board_state.value in board_history)) {
            if (player.value == "G")
                player.value = "S"
            else player.value = "G"
            move_history.clear()
            saveBoardHistory()
        }
        else error.value = "Board state not changed"
    }

    private fun undoMove() {
        val from = move_history[move_history.size - 1].split("-")[0]
        val to = move_history[move_history.size - 1].split("-")[1]
        val move_from = from.split("=")[0]
        val move_from_piece = from.split("=")[1]
        val move_to = to.split("=")[0]
        val move_to_piece = to.split("=")[1]
        val mfx = move_from.split(":")[0]
        val mfy = move_from.split(":")[1]
        val mtx = move_to.split(":")[0]
        val mty = move_to.split(":")[1]
        pieces["${mfx}:${mfy}"] = move_from_piece
        pieces["$mtx:$mty"] = move_to_piece
        move_history.removeAt(move_history.size - 1)
        Log.d("pos","$move_from_piece:$move_to_piece")
        refresh()
    }

    private fun refresh(){
        refresh.value = true
        refresh.value = false
    }

    private fun addPieces() {
        pieces.clear()
        //populate blank board and then add piece
        for (i in 0 until 7)
            for (j in 0 until 7)
                pieces["$i:$j"] = ""
        //add gold pieces
        pieces["0:0"] = "RG:1"
        pieces["0:1"] = "RG:1"
        pieces["0:2"] = "RG:1"
        pieces["0:3"] = "RG:1"
        pieces["0:4"] = "RG:1"
        pieces["0:5"] = "RG:1"
        pieces["0:6"] = "RG:1"
        pieces["0:7"] = "RG:1"
        pieces["1:0"] = "cG:2"
        pieces["1:1"] = "DG:3"
        pieces["1:2"] = "HG:4"
        pieces["1:3"] = "CG:5"
        pieces["1:4"] = "EG:6"
        pieces["1:5"] = "HG:4"
        pieces["1:6"] = "DG:3"
        pieces["1:7"] = "cG:2"

        //for silver
        pieces["7:0"] = "RS:1"
        pieces["7:1"] = "RS:1"
        pieces["7:2"] = "RS:1"
        pieces["7:3"] = "RS:1"
        pieces["7:4"] = "RS:1"
        pieces["7:5"] = "RS:1"
        pieces["7:6"] = "RS:1"
        pieces["7:7"] = "RS:1"
        pieces["6:0"] = "cS:2"
        pieces["6:1"] = "DS:3"
        pieces["6:2"] = "HS:4"
        pieces["6:3"] = "CS:5"
        pieces["6:4"] = "ES:6"
        pieces["6:5"] = "HS:4"
        pieces["6:6"] = "DS:3"
        pieces["6:7"] = "cS:2"
        saveBoardState()
        saveBoardHistory()
    }

    private fun saveBoardState() {
        board_state.value = ""
        for (piece in pieces){
            val position = piece.key
            val value = piece.value
            board_state.value += "$position:$value"//append data
        }
    }

    private fun saveBoardHistory() {
        board_history.add(board_state.value)
    }

    private fun movePiece(x: Int, y: Int) {
        if ((((old_x.value == x - 1 && selected_piece.value.split(":")[0] != "RS") || (old_x.value == x + 1 && selected_piece.value.split(
                ":"
            )[0] != "RG")) && old_y.value == y) || ((old_y.value == y + 1 || old_y.value == y - 1) && old_x.value == x)
        ) {
            pieces["$x:$y"] = selected_piece.value
            pieces["${old_x.value}:${old_y.value}"] = ""
            if (pull.value){//if user want to pull then
                val pull_piece = pieces["${pull_x.value}:${pull_y.value}"]
                pieces["${old_x.value}:${old_y.value}"] = pull_piece.toString()
                pieces["${pull_x.value}:${pull_y.value}"] = ""
                move_history.add("${old_x.value}:${old_y.value}=-${pull_x.value}:${pull_y.value}=${pull_piece.toString()}")
                pull_x.value = -1
                pull_y.value = -1
            }

            removeTrapPieces()
            endGame(x, y, selected_piece.value)
            //save move history
            move_history.add("$x:$y=-${old_x.value}:${old_y.value}=${selected_piece.value}")
            selected_piece.value = ""
            error.value = ""
            old_x.value = x
            old_y.value = y
            saveBoardState()
        } else error.value = "Can move only one step and rabbit cannot move backward"
    }

    private fun endGame(x: Int, y: Int, piece: String) {
        if (x == 0 && player.value == "S" && piece == "RS:1" || x == 7 && player.value == "G" && piece == "RG:1")
            game_ended.value = true
    }


    @Composable
    fun Arimaa(onAttemptMove: (x: Int, y: Int) -> Unit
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
                        if (game_ended.value)
                            Toast.makeText(this@MainActivity, "Game has ended please restart", Toast.LENGTH_SHORT).show()
                        else {
                            var cell_x = floor(it.x / cell_width).toInt()
                            var cell_y = floor(it.y / cell_height).toInt()
                            onAttemptMove(cell_x, cell_y)
                        }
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

            for (piece in pieces) {
                val j = piece.key.split(":")[0].toInt()
                val i = piece.key.split(":")[1].toInt()
                val value = piece.value
                if (value.split(":")[0] == "RG")
                    drawImage(
                        rabbit_gold_bitmap,
                        dstSize = IntSize(
                            width = cell_width.toInt(),
                            height = cell_height.toInt()
                        ),
                        dstOffset = IntOffset(i * cell_width.toInt(), j * cell_height.toInt())
                    )
                else if (value.split(":")[0] == "cG")
                    drawImage(
                        cat_gold_bitmap,
                        dstSize = IntSize(
                            width = cell_width.toInt(),
                            height = cell_height.toInt()
                        ),
                        dstOffset = IntOffset(i * cell_width.toInt(), j * cell_height.toInt())
                    )
                else if (value.split(":")[0] == "DG")
                    drawImage(
                        dog_gold_bitmap,
                        dstSize = IntSize(
                            width = cell_width.toInt(),
                            height = cell_height.toInt()
                        ),
                        dstOffset = IntOffset(i * cell_width.toInt(), j * cell_height.toInt())
                    )
                else if (value.split(":")[0] == "HG")
                    drawImage(
                        horse_gold_bitmap,
                        dstSize = IntSize(
                            width = cell_width.toInt(),
                            height = cell_height.toInt()
                        ),
                        dstOffset = IntOffset(i * cell_width.toInt(), j * cell_height.toInt())
                    )
                else if (value.split(":")[0] == "CG")
                    drawImage(
                        camel_gold_bitmap,
                        dstSize = IntSize(
                            width = cell_width.toInt(),
                            height = cell_height.toInt()
                        ),
                        dstOffset = IntOffset(i * cell_width.toInt(), j * cell_height.toInt())
                    )
                else if (value.split(":")[0] == "EG")
                    drawImage(
                        elephant_gold_bitmap,
                        dstSize = IntSize(
                            width = cell_width.toInt(),
                            height = cell_height.toInt()
                        ),
                        dstOffset = IntOffset(i * cell_width.toInt(), j * cell_height.toInt())
                    )
                else
                    if (value.split(":")[0] == "RS")
                        drawImage(
                            rabbit_silver_bitmap,
                            dstSize = IntSize(
                                width = cell_width.toInt(),
                                height = cell_height.toInt()
                            ),
                            dstOffset = IntOffset(
                                i * cell_width.toInt(),
                                j * cell_height.toInt()
                            )
                        )
                    else if (value.split(":")[0] == "cS")
                        drawImage(
                            cat_silver_bitmap,
                            dstSize = IntSize(
                                width = cell_width.toInt(),
                                height = cell_height.toInt()
                            ),
                            dstOffset = IntOffset(
                                i * cell_width.toInt(),
                                j * cell_height.toInt()
                            )
                        )
                    else if (value.split(":")[0] == "DS")
                        drawImage(
                            dog_silver_bitmap,
                            dstSize = IntSize(
                                width = cell_width.toInt(),
                                height = cell_height.toInt()
                            ),
                            dstOffset = IntOffset(
                                i * cell_width.toInt(),
                                j * cell_height.toInt()
                            )
                        )
                    else if (value.split(":")[0] == "HS")
                        drawImage(
                            horse_silver_bitmap,
                            dstSize = IntSize(
                                width = cell_width.toInt(),
                                height = cell_height.toInt()
                            ),
                            dstOffset = IntOffset(
                                i * cell_width.toInt(),
                                j * cell_height.toInt()
                            )
                        )
                    else if (value.split(":")[0] == "CS")
                        drawImage(
                            camel_silver_bitmap,
                            dstSize = IntSize(
                                width = cell_width.toInt(),
                                height = cell_height.toInt()
                            ),
                            dstOffset = IntOffset(
                                i * cell_width.toInt(),
                                j * cell_height.toInt()
                            )
                        )
                    else if (value.split(":")[0] == "ES")
                        drawImage(
                            elephant_silver_bitmap,
                            dstSize = IntSize(
                                width = cell_width.toInt(),
                                height = cell_height.toInt()
                            ),
                            dstOffset = IntOffset(
                                i * cell_width.toInt(),
                                j * cell_height.toInt()
                            )
                        )
            }
            if (game_ended.value)
            {
                val paint = Paint().apply {
                    color = android.graphics.Color.RED
                    textSize = 100f
                    textAlign = Paint.Align.CENTER
                }

                drawRect(
                    color = Color.Red,
                    topLeft = Offset(cell_width/2f, cell_height/2f),
                    size = Size(cell_width, cell_height/10f)
                )
                // Draw the text at the center of the canvas
                drawContext.canvas.nativeCanvas.drawText(
                    "Game Over", size.width / 2f, size.height / 2f, paint
                )
            }
        }
    }
}
