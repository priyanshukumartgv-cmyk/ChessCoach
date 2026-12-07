package com.chesscoach.app

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import com.github.bhlangonijr.chesslib.Board
import com.github.bhlangonijr.chesslib.Piece
import com.github.bhlangonijr.chesslib.PieceType
import com.github.bhlangonijr.chesslib.Side
import com.github.bhlangonijr.chesslib.Square

private val glyphs = mapOf(
    "K" to "\u2654", "Q" to "\u2655", "R" to "\u2656",
    "B" to "\u2657", "N" to "\u2658", "P" to "\u2659",
    "k" to "\u265A", "q" to "\u265B", "r" to "\u265C",
    "b" to "\u265D", "n" to "\u265E", "p" to "\u265F\uFE0E"
)

private val lightSquare = Color(0xFFF0D9B5)
private val darkSquare = Color(0xFFB58863)
private val selectedSquare = Color(0xFF7FB069)

@Composable
fun ChessScreen() {
    val board = remember { Board() }
    var tick by remember { mutableIntStateOf(0) }
    var selected by remember { mutableStateOf<Square?>(null) }

    // Reading tick makes the screen redraw after every change to the board.
    @Suppress("UNUSED_VARIABLE")
    val refresh = tick

    val targets: List<Square> = selected?.let { sel ->
        board.legalMoves().filter { it.from == sel }.map { it.to }
    } ?: emptyList()

    val turn = if (board.sideToMove == Side.WHITE) "White" else "Black"
    val status = when {
        board.isMated ->
            "Checkmate - " + (if (board.sideToMove == Side.WHITE) "Black" else "White") + " wins"
        board.isDraw -> "Draw"
        board.isKingAttacked -> "$turn to move - check!"
        else -> "$turn to move"
    }

    fun onTap(sq: Square) {
        if (board.isMated || board.isDraw) return
        val sel = selected
        if (sel != null) {
            val move = board.legalMoves().firstOrNull {
                it.from == sel && it.to == sq &&
                    (it.promotion == Piece.NONE || it.promotion.pieceType == PieceType.QUEEN)
            }
            if (move != null) {
                board.doMove(move)
                selected = null
                tick++
                return
            }
        }
        val piece = board.getPiece(sq)
        selected = if (piece != Piece.NONE && piece.pieceSide == board.sideToMove) sq else null
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("ChessCoach - 2 Player")
        Spacer(Modifier.height(12.dp))

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 480.dp)
                .aspectRatio(1f)
        ) {
            val cell = maxWidth / 8
            val fontSize = with(LocalDensity.current) { (cell * 0.75f).toSp() }

            Column(Modifier.fillMaxSize()) {
                for (rank in 7 downTo 0) {
                    Row(Modifier.weight(1f).fillMaxWidth()) {
                        for (file in 0..7) {
                            val sq = Square.squareAt(rank * 8 + file)
                            val isLight = (file + rank) % 2 == 1
                            val bg = when {
                                sq == selected -> selectedSquare
                                isLight -> lightSquare
                                else -> darkSquare
                            }
                            val piece = board.getPiece(sq)
                            val glyph = if (piece == Piece.NONE) "" else glyphs[piece.fenSymbol] ?: ""
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .background(bg)
                                    .clickable { onTap(sq) },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(text = glyph, fontSize = fontSize, color = Color.Black)
                                if (sq in targets) {
                                    Box(
                                        Modifier
                                            .size(cell * 0.3f)
                                            .background(Color(0x8836A24A), CircleShape)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(12.dp))
        Text(status)
        Spacer(Modifier.height(12.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Button(onClick = {
                if (board.backup.isNotEmpty()) {
                    board.undoMove()
                    selected = null
                    tick++
                }
            }) { Text("Undo") }
            Button(onClick = {
                board.loadFromFen(Board().fen)
                selected = null
                tick++
            }) { Text("New game") }
        }
    }
}
