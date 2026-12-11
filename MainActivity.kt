package com.chesshint.next

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Bg = Color(0xFF090D12)
private val Panel = Color(0xFF121A23)
private val Panel2 = Color(0xFF192431)
private val Mint = Color(0xFF70E0C0)
private val Gold = Color(0xFFF0C674)
private val Muted = Color(0xFF8C9AAA)
private val LightSquare = Color(0xFFE7E5DF)
private val DarkSquare = Color(0xFF82918F)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { ChessHintApp() }
    }
}

@Composable
fun ChessHintApp() {
    var selectedTab by remember { mutableStateOf(0) }
    var selectedSquare by remember { mutableStateOf<Int?>(null) }
    var flipped by remember { mutableStateOf(false) }
    var notice by remember { mutableStateOf("Выберите фигуру, затем клетку назначения") }
    val board = remember { mutableStateListOf<Char>().apply { addAll(startPosition()) } }

    fun resetBoard() {
        board.clear()
        board.addAll(startPosition())
        selectedSquare = null
        notice = "Начальная позиция восстановлена"
    }

    fun tapSquare(index: Int) {
        val current = selectedSquare
        if (current == null) {
            if (board[index] != '.') {
                selectedSquare = index
                notice = "Выбрана клетка ${squareName(index)}"
            }
        } else if (current == index) {
            selectedSquare = null
            notice = "Выбор отменён"
        } else {
            if (board[index] != '.' && board[current].isUpperCase() == board[index].isUpperCase()) {
                selectedSquare = index
                notice = "Выбрана другая фигура: ${squareName(index)}"
            } else {
                board[index] = board[current]
                board[current] = '.'
                selectedSquare = null
                notice = "Позиция изменена. Проверьте расстановку перед анализом."
            }
        }
    }

    MaterialTheme(
        colorScheme = darkColorScheme(
            background = Bg, surface = Panel, primary = Mint,
            secondary = Gold, onBackground = Color(0xFFF1F4F7),
            onSurface = Color(0xFFF1F4F7)
        )
    ) {
        Column(
            Modifier.fillMaxSize().background(Bg).statusBarsPadding().navigationBarsPadding()
                .padding(horizontal = 18.dp)
        ) {
            Header()
            Spacer(Modifier.height(18.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TabPill("Доска", selectedTab == 0) { selectedTab = 0 }
                TabPill("Анализ", selectedTab == 1) { selectedTab = 1 }
                TabPill("Настройки", selectedTab == 2) { selectedTab = 2 }
            }
            Spacer(Modifier.height(16.dp))
            when (selectedTab) {
                0 -> {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("Тренировочная позиция", fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                            Text("Редактор шахматной доски", color = Muted, fontSize = 12.sp)
                        }
                        IconButton(onClick = { flipped = !flipped }) {
                            Icon(Icons.Default.ScreenRotation, "Повернуть доску", tint = Mint)
                        }
                        IconButton(onClick = { resetBoard() }) {
                            Icon(Icons.Default.RestartAlt, "Сбросить", tint = Muted)
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    ChessBoard(board, selectedSquare, flipped, ::tapSquare)
                    Spacer(Modifier.height(12.dp))
                    Text(notice, color = Muted, fontSize = 12.sp, modifier = Modifier.padding(vertical = 3.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        ActionButton("Очистить", Modifier.weight(1f), outlined = true) {
                            board.indices.forEach { board[it] = '.' }
                            selectedSquare = null
                            notice = "Доска очищена"
                        }
                        ActionButton("Начальная позиция", Modifier.weight(1.5f)) { resetBoard() }
                    }
                    Spacer(Modifier.height(14.dp))
                    InfoCard(
                        icon = "◎",
                        title = "Распознавание экрана",
                        body = "Автопоиск доски и чтение фигур пока не подключены. Сейчас можно вручную выставить позицию."
                    )
                }
                1 -> {
                    Text("Анализ позиции", fontSize = 22.sp, fontWeight = FontWeight.Bold)
                    Text("Локальная подготовка к подключению шахматного движка", color = Muted, fontSize = 13.sp)
                    Spacer(Modifier.height(18.dp))
                    EngineCard()
                    Spacer(Modifier.height(12.dp))
                    InfoCard("↗", "Варианты продолжения", "После подключения Stockfish здесь появятся лучший ход, альтернативы, оценка и ответы на выбранный ход.")
                    Spacer(Modifier.height(12.dp))
                    InfoCard("⌁", "Проверка позиции", "Перед анализом нужно подтвердить, что все фигуры распознаны правильно и очередь хода указана верно.")
                }
                else -> {
                    Text("Настройки", fontSize = 22.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(16.dp))
                    InfoCard("◈", "Тема оформления", "Тёмная тема с контрастной доской и бирюзовыми акцентами.")
                    Spacer(Modifier.height(10.dp))
                    InfoCard("♟", "Движок", "Stockfish не включён в эту стартовую сборку. Его подключение будет отдельным следующим этапом.")
                    Spacer(Modifier.height(10.dp))
                    InfoCard("ⓘ", "Версия 2.0.0", "Chess Hint — основа нового проекта. Некоторые функции ещё находятся в разработке.")
                }
            }
            Spacer(Modifier.weight(1f))
            Row(
                Modifier.fillMaxWidth().padding(vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("CHESS HINT", color = Muted, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
                Text("BUILD 02.0", color = Muted, fontSize = 10.sp)
            }
        }
    }
}

@Composable
private fun Header() {
    Row(Modifier.fillMaxWidth().padding(top = 12.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(42.dp).clip(RoundedCornerShape(14.dp)).background(Panel2), contentAlignment = Alignment.Center) {
            Text("♞", color = Mint, fontSize = 27.sp)
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text("Chess Hint", fontSize = 22.sp, fontWeight = FontWeight.Bold, letterSpacing = (-0.5).sp)
            Text("SMART CHESS WORKSPACE", color = Muted, fontSize = 9.sp, letterSpacing = 1.7.sp)
        }
        Box(Modifier.clip(CircleShape).background(Color(0xFF17382F)).padding(horizontal = 11.dp, vertical = 7.dp)) {
            Text("BETA", color = Mint, fontSize = 10.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun TabPill(label: String, active: Boolean, onClick: () -> Unit) {
    Box(
        Modifier.clip(RoundedCornerShape(12.dp))
            .background(if (active) Color(0xFF1C3B35) else Panel)
            .border(1.dp, if (active) Color(0xFF32695C) else Color(0xFF263341), RoundedCornerShape(12.dp))
            .clickable(onClick = onClick).padding(horizontal = 16.dp, vertical = 10.dp)
    ) {
        Text(label, color = if (active) Mint else Muted, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun ChessBoard(
    pieces: List<Char>, selected: Int?, flipped: Boolean, onTap: (Int) -> Unit
) {
    Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).border(1.dp, Color(0xFF34424D), RoundedCornerShape(12.dp))) {
        for (row in 0..7) {
            Row(Modifier.fillMaxWidth()) {
                for (col in 0..7) {
                    val displayRow = if (flipped) 7 - row else row
                    val displayCol = if (flipped) 7 - col else col
                    val index = displayRow * 8 + displayCol
                    val piece = pieces[index]
                    val isLight = (displayRow + displayCol) % 2 == 0
                    val bg = when {
                        selected == index -> Color(0xFFB8C96A)
                        isLight -> LightSquare
                        else -> DarkSquare
                    }
                    Box(
                        Modifier.weight(1f).aspectRatio(1f).background(bg).clickable { onTap(index) },
                        contentAlignment = Alignment.Center
                    ) {
                        if (piece != '.') {
                            Text(
                                pieceGlyph(piece),
                                color = if (piece.isUpperCase()) Color(0xFFF9F8F2) else Color(0xFF111820),
                                fontSize = 31.sp,
                                lineHeight = 34.sp
                            )
                        }
                        if (col == 0) {
                            Text(
                                (8 - displayRow).toString(),
                                Modifier.align(Alignment.TopStart).padding(start = 3.dp, top = 1.dp),
                                color = if (isLight) DarkSquare else LightSquare,
                                fontSize = 8.sp, fontWeight = FontWeight.Bold
                            )
                        }
                        if (row == 7) {
                            Text(
                                "abcdefgh"[displayCol].toString(),
                                Modifier.align(Alignment.BottomEnd).padding(end = 3.dp, bottom = 1.dp),
                                color = if (isLight) DarkSquare else LightSquare,
                                fontSize = 8.sp, fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EngineCard() {
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(Panel).border(1.dp, Color(0xFF2A3947), RoundedCornerShape(16.dp)).padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.size(42.dp).clip(CircleShape).background(Color(0xFF26352F)), contentAlignment = Alignment.Center) {
            Icon(Icons.Default.Memory, null, tint = Mint)
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text("Stockfish", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            Text("Движок пока не подключён", color = Muted, fontSize = 12.sp)
        }
        Text("OFFLINE", color = Gold, fontSize = 10.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun InfoCard(icon: String, title: String, body: String) {
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(15.dp)).background(Panel).border(1.dp, Color(0xFF263441), RoundedCornerShape(15.dp)).padding(14.dp),
        verticalAlignment = Alignment.Top
    ) {
        Box(Modifier.size(34.dp).clip(RoundedCornerShape(10.dp)).background(Panel2), contentAlignment = Alignment.Center) {
            Text(icon, color = Mint, fontSize = 19.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.width(11.dp))
        Column {
            Text(title, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
            Spacer(Modifier.height(4.dp))
            Text(body, color = Muted, fontSize = 12.sp, lineHeight = 17.sp)
        }
    }
}

@Composable
private fun ActionButton(label: String, modifier: Modifier = Modifier, outlined: Boolean = false, onClick: () -> Unit) {
    Box(
        modifier.clip(RoundedCornerShape(12.dp))
            .background(if (outlined) Color.Transparent else Color(0xFF1B3C35))
            .border(1.dp, if (outlined) Color(0xFF34434F) else Color(0xFF32695C), RoundedCornerShape(12.dp))
            .clickable(onClick = onClick).padding(vertical = 12.dp, horizontal = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(label, color = if (outlined) Muted else Mint, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center)
    }
}

private fun startPosition(): List<Char> {
    val back = "rnbqkbnr"
    return buildList {
        addAll(back.map { it })
        repeat(8) { add('p') }
        repeat(32) { add('.') }
        repeat(8) { add('P') }
        addAll(back.uppercase().map { it })
    }
}

private fun pieceGlyph(piece: Char): String = when (piece.lowercaseChar()) {
    'k' -> "♚"; 'q' -> "♛"; 'r' -> "♜"; 'b' -> "♝"; 'n' -> "♞"; 'p' -> "♟"; else -> ""
}

private fun squareName(index: Int): String {
    val file = "abcdefgh"[index % 8]
    val rank = 8 - index / 8
    return "$file$rank"
}
